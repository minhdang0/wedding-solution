import fs from 'node:fs/promises';
import path from 'node:path';
import {Workbook,SpreadsheetFile,FileBlob} from '@oai/artifact-tool';
import {screens,apis,sql,wrapped,commonNotes,fieldLabels} from './design-data.mjs';
const dir=new URL('.',import.meta.url).pathname;
await fs.mkdir(dir+'files',{recursive:true});
await fs.mkdir(dir+'previews',{recursive:true});
const report=[];
const snake=s=>s.normalize('NFD').replace(/[\u0300-\u036f]/g,'').replace(/đ/g,'d').replace(/Đ/g,'D').replace(/[^A-Za-z0-9]+/g,'_').replace(/_$/,'');
const col=n=>String.fromCharCode(65+n);
let tableNo=0;
function tab(wb,name,headers,rows,widths){
 const s=wb.worksheets.add(name),end=rows.length+1,last=col(headers.length-1);
 const all=s.getRange(`A1:${last}${end}`);
 all.values=[headers,...rows.map(r=>r.map(v=>v==null?'—':v))];
 all.format.font={name:'Helvetica Neue',size:10,color:'#263D4A'};
 all.format.numberFormat='@';
 all.format.wrapText=true;all.format.verticalAlignment='center';
 for(let i=0;i<widths.length;i++)s.getRange(`${col(i)}1:${col(i)}${end}`).format.columnWidth=widths[i];
 s.tables.add(`A1:${last}${end}`,true,'DesignTable'+(++tableNo)).showFilterButton=true;
 // Bảng tài liệu đọc theo dòng, tô nhạt để giữ phần nội dung rõ ràng.
 s.getRange(`A2:${last}${end}`).format.fill='#FFFFFF';
 for(let r=2;r<=end;r++)if(r%2===0)s.getRange(`A${r}:${last}${r}`).format.fill='#F3F6F8';
 s.getRange(`A1:${last}1`).format={fill:'#DDE8EF',font:{name:'Helvetica Neue',size:10,bold:true,color:'#183B50'},wrapText:true,horizontalAlignment:'center',rowHeight:32};
 for(let i=0;i<rows.length;i++){
  const lines=Math.max(...rows[i].map((v,j)=>String(v??'').split('\n').reduce((n,t)=>n+Math.max(1,Math.ceil(t.length/(widths[j]*0.90))),0)));
  s.getRange(`A${i+2}:${last}${i+2}`).format.rowHeight=Math.max(30,lines*15+10);
 }
 s.freezePanes.freezeRows(1);
 s.freezePanes.freezeColumns(1);
 return s;
}
const display=v=>v===null?'null':typeof v==='object'?JSON.stringify(v):typeof v==='string'&&/^\d{4}-\d{2}-\d{2}(T.*)?$/.test(v)?JSON.stringify(v):String(v);
function outputFields(value,prefix='',rows=[]){
 const name=prefix||'response';
 if(Array.isArray(value)){
  rows.push([name,'array',fieldLabels[name.split('.').at(-1)]||'Danh sách kết quả',`Ví dụ ${value.length} phần tử, số lượng thực tế có thể khác.`]);
  if(value.length)outputFields(value[0],name+'[]',rows);
 }else if(value!==null&&typeof value==='object'){
  if(prefix)rows.push([prefix,'object',fieldLabels[prefix.split('.').at(-1)]||'Cấu trúc dữ liệu', 'Xem các trường con bên dưới.']);
  for(const [k,v] of Object.entries(value))outputFields(v,prefix?prefix+'.'+k:k,rows);
 }else{
  let type=value===null?'nullable':typeof value==='number'?(Number.isInteger(value)?'integer / long':'number'):typeof value;
  if(typeof value==='string'&&/At$/.test(name))type='ISO-8601 datetime';
  if(/(weddingData|defaultData)$/.test(name))type='string chứa JSON';
  rows.push([name,type,fieldLabels[name.split('.').at(-1)]||'Giá trị theo JSON phiên bản mẫu',display(value)]);
 }
 return rows;
}
const errRows=(s)=>{
 const ids=s.apiIds.join(', ')||'Không có API riêng';
 const r=[['HTTP / Trạng thái','API liên quan','Điều kiện','Cách xử lý UI','Kỳ vọng kiểm thử']];
 r.push(['400',ids,'Sai định dạng/missing field/JSON không hợp lệ.','Hiện lỗi ở field, giữ dữ liệu đang nhập.','Không phát sinh bản ghi ghi dở.']);
 if(s.apiIds.some(id=>apis[id].auth.startsWith('Cookie')))r.push(['401',ids,'Phiên đăng nhập thiếu/hết hạn.','Thử refresh một lần khi phù hợp rồi về login.','Không retry lặp vô hạn.']);
 if(s.apiIds.some(id=>apis[id].method!=='GET'))r.push(['403',ids,'Thiếu CSRF hoặc không có quyền thao tác.','Lấy CSRF lại một lần nếu token cũ, vẫn lỗi thì thông báo.','Không dùng permitAll để bỏ qua CSRF của browser.']);
 r.push(['404',ids,'Mẫu/thiệp không có hoặc không thuộc tài khoản.','Hiện không tìm thấy, cho quay lại màn danh sách.','Không lộ dữ liệu chủ khác.']);
 if(s.apiIds.some(id=>apis[id].inputs.some(f=>f.name==='updateCount')||id==='M06'))r.push(['409',ids,'Sai updateCount, subdomain trùng hoặc trạng thái không cho ghi.','Tải lại phiên bản hiện tại và cho người dùng xử lý xung đột.','Không tự ghi đè dữ liệu mới hơn.']);
 if(s.apiIds.includes('M07'))r.push(['413 / 415','M07','File vượt giới hạn hoặc MIME không hỗ trợ.','Hiện lỗi tại ô ảnh/nhạc, giữ file cũ.','Không ghi metadata của upload thất bại.']);
 if(s.apiIds.some(id=>apis[id].method==='POST'))r.push(['429',ids,'Gửi quá tần suất cấu hình.','Thông báo chờ theo Retry-After nếu server có trả.','Không tự POST lại liên tục.']);
 r.push(['500 / lỗi mạng',ids,'Lỗi SQL, nguồn file hoặc kết nối.','Thông báo chung, có nút thử lại. Không hiện SQL stack trace.','Giữ form và transaction rollback khi ghi.']);
 s.tests.forEach((t,i)=>r.push(['TC-'+s.id+'-'+(i+1),'Màn '+s.id,t,'Thực hiện theo luồng màn hình.','Kết quả đúng mô tả tình huống.']));
 return r;
};
for(const s of screens){
 const wb=Workbook.create({defaultFont:'Helvetica Neue'});
 const items=s.apiIds.map(id=>apis[id]);
 if(items.some(x=>!x))throw Error('Missing API '+s.name);
 const summary=[
 ['Mã màn hình',s.id],['Tên màn hình',s.name],['Đường dẫn',s.route],['Mục tiêu',s.goal],['Hiện trạng source',s.current],['Nguồn đối chiếu',s.source],
 ['Phạm vi thiết kế','Đề xuất triển khai backend từ source hiện tại. Không xác nhận endpoint đề xuất đã hoạt động.'],
 ['Bố cục desktop','Các vùng bên dưới theo thứ tự từ trên xuống. Các bảng quản lý có phân trang.'],
 ['Bố cục mobile','Một cột, nút hành động đủ vùng chạm, không giấu lỗi field. Editor chuyển tab Chỉnh sửa / Xem trước.'],
 ...s.layout.map(([title,detail],i)=>['Vùng '+(i+1)+' '+title,detail]),
 ['Luồng mở màn',s.events[0]?.[3]||'Hiển thị trạng thái trang.'],
 ['Dữ liệu minh họa','ID, tên, ngày, số tiền và example.com trong các ví dụ chỉ minh họa hợp đồng API.'],
 ...s.notes.map((n,i)=>['Quyết định '+(i+1),n])];
 tab(wb,'Man hinh',['Hạng mục','Thiết kế'],summary,[31,116]);
 tab(wb,'Thanh phan',['Mã UI','Nội dung','Loại thành phần','Nguồn / Binding','Quy tắc hiển thị và nhập','Hành động'],s.ui,[15,28,23,40,72,33]);
 tab(wb,'Su kien',['Mã sự kiện','Khi nào','API','Thứ tự xử lý','Thành công','Thất bại'],s.events,[16,26,24,74,53,51]);
 const apiRows=items.length?items.map(a=>[a.id,a.method,a.url,a.title,a.auth,a.implemented?'Có trong source; kiểm tra quyền như ghi chú':'Đề xuất mới',String(a.status),a.sqlIds.join(', ')||'Không truy vấn DB trực tiếp',a.process||'Xem SQL và dữ liệu tương ứng.']):[['—','—','Không cần endpoint riêng','Điều hướng frontend','Công khai','Đã có UI','—','Không có','Xử lý local router.']];
 tab(wb,'API',['API ID','Method','Đường dẫn','Chức năng','Quyền / CSRF','Hiện trạng','HTTP thành công','SQL ID','Trình tự và ghi chú'],apiRows,[13,12,63,32,32,35,18,32,90]);
 const input=[],output=[],examples=[];
 for(const a of items){
  if(!a.inputs.length)input.push([a.id,'—','Không có field đầu vào','—','—','Cookie và CSRF theo cột Quyền trong tab API.','—']);
  for(const f of a.inputs)input.push([a.id,f.place,f.name,f.type,f.required?'Có':'Không',f.rule,display(f.example)]);
  if(a.auth.includes('CSRF'))input.push([a.id,'header','X-XSRF-TOKEN','string','Có','Lấy token qua GET /api/auth/csrf cùng origin. Với login công khai vẫn cần token theo source hiện tại.','<csrf-token>']);
  if(a.raw&&typeof a.response==='string')output.push([a.id,'body','HTML / provider format','Nội dung theo hợp đồng đặc biệt',a.response]);
  else for(const r of outputFields(wrapped(a)))output.push([a.id,...r]);
  const req={};for(const f of a.inputs){req[f.place]??={};req[f.place][f.name]=f.example;}
  if(a.auth.includes('CSRF'))req.headers={'X-XSRF-TOKEN':'<csrf-token>'};
  const response=a.raw?a.response:wrapped(a);
  const headers=a.id==='A02'?['Set-Cookie accessToken=<HttpOnly>; Path=/api; SameSite=Strict','Set-Cookie refreshToken=<HttpOnly>; Path=/api/auth; SameSite=Strict','Secure khi production HTTPS. Không có Domain wildcard.']:a.id==='M03'?['Location: /api/me/cards/21']:a.id==='A05'?['Set-Cookie accessToken=; Max-Age=0','Set-Cookie refreshToken=; Max-Age=0']:[];
  for(const [kind,obj] of [['Request',req],['Response',response],['Response headers',headers]]){
   const text=typeof obj==='string'?obj:JSON.stringify(obj,null,2);
   text.split('\n').forEach((line,i)=>examples.push([a.id,kind,i+1,line]));
  }
 }
 if(items.length){
  JSON.stringify({success:false,message:'Dữ liệu không hợp lệ',data:{phone:'Số điện thoại không đúng định dạng'}},null,2).split('\n').forEach((line,i)=>examples.push(['Chung','Response lỗi 400',i+1,line]));
 }
 if(!items.length){input.push(['—','—','Không có API','—','—','Màn này không cần dữ liệu server.','—']);output.push(['—','—','Không có response riêng','Hiển thị frontend','—']);examples.push(['—','UI',1,'Không cần HTTP request riêng cho route wildcard.']);}
 tab(wb,'Dau vao',['API ID','Vị trí','Tên trường','Kiểu','Bắt buộc','Validate / Quy tắc','Ví dụ'],input,[13,17,30,25,14,95,68]);
 tab(wb,'Dau ra',['API ID','Đường dẫn dữ liệu','Kiểu','Ý nghĩa','Ví dụ / Ghi chú'],output,[13,54,25,63,83]);
 tab(wb,'Vi du JSON',['API ID','Loại','Dòng','Nội dung'],examples,[13,23,10,125]);
 const sqlRows=[];
 for(const a of items)for(let i=0;i<a.sqlIds.length;i++){
  const q=sql[a.sqlIds[i]];if(!q)throw Error('Missing SQL '+a.sqlIds[i]);
  let text=q.text,note=q.note;
  if(q.id==='Q41'&&a.url.startsWith('/api/public/')){
   text=text.replace('WHERE subdomain=:subdomain','WHERE public_id=CAST(:publicId AS uuid)');
   note+=' API UUID dùng biến thể WHERE public_id, server lấy card_id từ kết quả.';
  }
  sqlRows.push([a.id,q.id,i+1,q.title,text,note||'Bind named parameters theo dữ liệu server đã kiểm tra.']);
 }
 if(s.id==='13')sqlRows.push(['Nghiệp vụ trước màn','Q30',0,sql.Q30.title,sql.Q30.text,sql.Q30.note]);
 if(!sqlRows.length)sqlRows.push(['—','—',0,'Không có SQL riêng','Không chạy truy vấn DB.','Luồng này chỉ dùng router, cấu hình hoặc Spring Security.']);
 tab(wb,'SQL',['API ID','SQL ID','Bước','Mục đích','SQL PostgreSQL','Điều kiện và transaction'],sqlRows,[18,13,9,34,121,95]);
 const errors=errRows(s);tab(wb,'Loi va kiem thu',errors[0],errors.slice(1),[23,33,75,73,63]);
 tab(wb,'Quy uoc',['Hạng mục','Nội dung'],commonNotes,[31,125]);
 wb.recalculate();
 const filename=s.id+'_'+snake(s.name)+'.xlsx';
 const finalPath=dir+'files/'+filename;
 await (await SpreadsheetFile.exportXlsx(wb)).save(finalPath);
 const reopened=await SpreadsheetFile.importXlsx(await FileBlob.load(finalPath));
 for(const sheet of wb.worksheets.items){
  const expected=sheet.getUsedRange().values,actual=reopened.worksheets.getItem(sheet.name).getUsedRange().values;
  if(expected.length!==actual.length)throw Error(filename+': row count mismatch '+sheet.name);
  // So toàn bộ giá trị, không chỉ số lượng dòng.
  for(let r=0;r<expected.length;r++)for(let c=0;c<expected[r].length;c++)if(actual[r]?.[c] instanceof Date ? Date.parse(expected[r][c])!==actual[r][c].getTime() : (expected[r][c]??'')!==(actual[r]?.[c]??''))throw Error(filename+': cell mismatch '+sheet.name+' '+r+','+c);
  const last=sheet.name==='API'?'E':sheet.name==='Man hinh'||sheet.name==='Quy uoc'?'B':sheet.name==='SQL'?'F':sheet.name==='Vi du JSON'?'D':sheet.name==='Dau ra'?'E':sheet.name==='Dau vao'?'G':'F';
  // Duyệt phần mở đầu của từng tab và SQL dài nhất trong mỗi file.
  const range=`A1:${last}${Math.min(3,expected.length)}`;
  const blob=await wb.render({sheetName:sheet.name,range,scale:1,format:'png'});
  await fs.writeFile(dir+'previews/'+s.id+'_'+snake(sheet.name)+'.png',new Uint8Array(await blob.arrayBuffer()));
 }
 const longRow=sqlRows.reduce((best,row,i)=>row[4].length>sqlRows[best][4].length?i:best,0)+2;
 const blob=await wb.render({sheetName:'SQL',range:`D${longRow}:F${longRow}`,scale:1,format:'png'});
 await fs.writeFile(dir+'previews/'+s.id+'_SQL_long.png',new Uint8Array(await blob.arrayBuffer()));
 report.push({screen:s.id,title:s.name,file:finalPath,sheets:wb.worksheets.items.length,apis:items.length,sqlSteps:sqlRows.length});
 console.log('Saved '+filename+' ('+items.length+' APIs)');
}
await fs.writeFile(dir+'report.json',JSON.stringify(report,null,2));
// Xuất SQL được tham chiếu để kiểm tra PREPARE độc lập trong PostgreSQL tạm.
const used=new Set(screens.flatMap(s=>s.apiIds.flatMap(id=>apis[id].sqlIds)));used.add('Q30');
await fs.writeFile(dir+'sql-checks.json',JSON.stringify([...used].map(id=>sql[id]),null,2));
console.log('Completed '+report.length+' workbooks.');
