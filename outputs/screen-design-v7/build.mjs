import fs from 'node:fs/promises';
import {Workbook,SpreadsheetFile,FileBlob} from '@oai/artifact-tool';
import {screens,apis,sql,fieldLabels} from './design-data.mjs';
const dir=new URL('.',import.meta.url).pathname;
const catalog=JSON.parse(await fs.readFile(dir+'../schema-v7/catalog.json','utf8'));
await fs.mkdir(dir+'previews-v2',{recursive:true});
const report=[];
sql.Q01.text=sql.Q01.text.replace('t.tagline,t.description,','t.tagline,').replace(",tv.manifest->'editor' AS editor",'');
sql.Q01.note='Các cột SELECT khớp HomeTemplateDto. Trả tối đa 6 mẫu ACTIVE có phiên bản READY.';
const snake=s=>s.normalize('NFD').replace(/[\u0300-\u036f]/g,'').replace(/đ/g,'d').replace(/Đ/g,'D').replace(/[^A-Za-z0-9]+/g,'_').replace(/_$/,'');
const widths={A:2,B:27,C:23,D:34,E:42,F:3,G:94};
const fmt=v=>v===null?'null':typeof v==='object'?JSON.stringify(v):String(v);
const sourceFor=(a,path)=>{
 const key=path.replace(/\[\]/g,'').split('.').at(-1);
 const shared={templateCode:'templates.code',packageCode:'plans.code',planCode:'plans.code',planName:'plans.name',publicBaseUrl:'template_versions.public_base_url',entryFile:'template_versions.entry_file',dataSchema:'template_versions.data_schema',editor:'template_versions.manifest',preview:'template_versions.manifest'};
 if(shared[key])return shared[key];
 if(a.id==='T05')return ({id:'templates.id',code:'templates.code',templateId:'templates.id',versionId:'template_versions.id',defaultData:'template_versions.default_data'})[key]||'template_versions.manifest';
 if(['T04','F02','F03'].includes(a.id)&&key==='code')return 'templates.code';
 const templateApis=['H01','T01','T02','T03','F01'];
 const templateMap={id:'templates.id',code:'templates.code',name:'templates.name',tagline:'templates.tagline',description:'templates.description',poster:'templates.thumbnail_url',price:'templates.base_price',tags:'templates.tags',colors:'templates.colors',features:'templates.features',badge:'templates.badge',views:'templates.view_count',publicBaseUrl:'template_versions.public_base_url',entryFile:'template_versions.entry_file',preview:'template_versions.manifest',editor:'template_versions.manifest',versionId:'template_versions.id'};
 if(templateApis.includes(a.id)&&templateMap[key])return templateMap[key];
 if(a.id==='H02')return ({templateCount:'COUNT(templates.id)',totalViews:'SUM(templates.view_count)',minPrice:'MIN(templates.base_price)',maxPrice:'MAX(templates.base_price)',tag:'unnest(templates.tags)',count:'COUNT theo tag'})[key]||'Server tổng hợp';
 if(a.id==='P01')return ({code:'plans.code',name:'plans.name',price:'plans.price',durationDays:'plans.duration_days',cardLimit:'plans.card_limit',features:'plans.features',perks:'plans.features',highlight:'plans.features'})[key]||'plans.features';
 const table=a.id==='O01'?'order_requests':a.id==='C01'?'contact_messages':a.id.startsWith('A')?'users':a.id.startsWith('Y')?(key==='paymentRef'||key==='provider'||key==='paymentUrl'?'payments':'orders'):a.id==='G03'||a.id==='U05'?'rsvps':a.id==='G04'||a.id==='G05'||a.id==='U03'||a.id==='U04'?'comments':a.id==='G06'||a.id==='G07'?'card_guests':a.id==='M07'?'media_assets':'cards';
 const names={publicId:'public_id',weddingData:'wedding_data',draftData:'draft_data',templateId:'template_id',templateCode:'template_id',versionId:'template_version_id',packageCode:'plan_id',groomName:'groom_name',brideName:'bride_name',weddingDate:'wedding_date',ceremonyTime:'ceremony_time',feastTime:'feast_time',contactName:'contact_name',requestedSubdomain:'requested_subdomain',createdAt:'created_at',updatedAt:'updated_at',updateCount:'update_count',fullName:'full_name',paymentRef:'payment_ref',orderCode:'order_code',planCode:'plan_id',paidAt:'paid_at',guestName:'guest_name',guestCount:'guest_count',guestToken:'public_id',mimeType:'mime_type',sizeBytes:'size_bytes',publicUrl:'public_url'};
 const column=names[key]||key;
 if(catalog.columns.some(c=>c.table_name===table&&c.column_name===column))return table+'.'+column;
 if(a.id==='T05')return ({templateId:'templates.id',templateCode:'templates.code',versionId:'template_versions.id',defaultData:'template_versions.default_data',dataSchema:'template_versions.data_schema',editor:'template_versions.manifest',publicBaseUrl:'template_versions.public_base_url',entryFile:'template_versions.entry_file'})[key]||'template_versions.manifest';
 if(key==='expiresAt')return 'deployments.expires_at';
 if(key==='publicationNo')return 'card_publications.publication_no';
 if(key==='cardId')return 'cards.id';
 if(key==='commentId')return 'comments.id';
 if(key==='guestName'&&a.id==='U01')return 'card_guests.guest_name';
 if(['q','tag','sort','page','size','total','limit','offset'].includes(key))return 'Bộ lọc / phân trang';
 if(['token','headerName','password','paymentUrl','providerPayload','available','received','recorded','favorite','url','acknowledged'].includes(key))return 'Ứng dụng / nhà cung cấp';
 if(['templateName','poster'].includes(key))return key==='templateName'?'templates.name':'templates.thumbnail_url';
 if(key==='views')return 'card_counters.view_count';
 if(key==='comments')return 'card_counters.comment_count';
 if(key==='rsvps')return 'card_counters.rsvp_count';
 if(key==='attendingGuests')return 'SUM(rsvps.guest_count)';
 if(key==='payable')return 'orders.amount - orders.discount';
 if(a.id==='U02')return 'card_publications.data_snapshot';
 if(['items','editor','preview','dataSchema'].includes(key))return 'DTO / JSON cấu trúc';
 return 'Dữ liệu dẫn xuất / xem SQL';
};
function javaType(a,path,v,declared){
 const source=sourceFor(a,path),c=catalog.columns.find(c=>c.table_name+'.'+c.column_name===source);
 if(!declared&&['weddingData','defaultData','draftData'].includes(path.split('.').at(-1)))return 'String\njsonb';
 if(declared){
  const t=declared;
  const j=t.includes('string')?'String':t==='long'?'Long':t==='integer'?'Integer':t==='UUID'?'UUID':t==='date'?'LocalDate':t==='time'?'LocalTime':t==='boolean'?'Boolean':t==='binary multipart'?'MultipartFile':t==='enum'?'String / Enum':t==='object'?'JsonNode':t==='hostname'?'String':t;
  return j+(c?'\n'+c.type:t.includes('JSON')?'\njsonb sau parse':'');
 }
 if(Array.isArray(v))return v.every(x=>typeof x==='string')?'String[]\ntext[]':'List<DTO>\nJSON array';
 if(v&&typeof v==='object')return 'JsonNode / DTO\nJSON object';
 if(c){const j=c.type.startsWith('numeric')?'BigDecimal':c.type==='bigint'?'Long':c.type==='integer'?'Integer':c.type==='boolean'?'Boolean':c.type==='uuid'?'UUID':c.type==='timestamp with time zone'?'OffsetDateTime':c.type==='date'?'LocalDate':c.type==='time without time zone'?'LocalTime':c.type==='jsonb'?'String / JsonNode':'String';return j+'\n'+c.type;}
 if(v===null)return /At$/.test(path)?'OffsetDateTime\nnullable':'nullable';
 return typeof v==='number'?/rice|mount|iscount|ayable/.test(path)?'BigDecimal\nVND':'Long / Integer':typeof v==='boolean'?'Boolean':'String';
}
function output(a,value,prefix='',rows=[]){
 if(Array.isArray(value)){
  if(!prefix&&value.length)return output(a,value[0],'',rows);
  rows.push([prefix,javaType(a,prefix,value),sourceFor(a,prefix),fieldLabels[prefix.split('.').at(-1)]||'Danh sách kết quả']);
  if(value[0]&&typeof value[0]==='object')output(a,value[0],prefix+'[]',rows);
 }else if(value!==null&&typeof value==='object'){
  for(const [k,v] of Object.entries(value)){
   const p=prefix?prefix+'.'+k:k;
   if(v!==null&&typeof v==='object'&&!Array.isArray(v)){
    rows.push([p,javaType(a,p,v),sourceFor(a,p),fieldLabels[k]||'Đối tượng JSON']);
    // JSON thay đổi theo mẫu nên giữ nguyên object, không trải mọi thuộc tính trang trí.
   }else if(Array.isArray(v))output(a,v,p,rows);
   else rows.push([p,javaType(a,p,v),sourceFor(a,p),(fieldLabels[k]||'Giá trị trả về')+'\nVí dụ '+fmt(v)]);
  }
 }else rows.push(['data',a.raw?'HTML / JSON thuần':value===null?'null':javaType(a,'data',value),'Ứng dụng',value===null?'Không có dữ liệu nghiệp vụ, data=null.':fmt(value)]);
 return rows;
}
for(const screen of screens){
 const wb=Workbook.create({defaultFont:'Helvetica Neue'}),s=wb.worksheets.add('Thiet ke');
 const cells=[],bands=[],mergeRows=[],vertical=[];
 const put=(r,c,value)=>cells.push({r,c,value});
 const merge=(r,first,last,text,fill)=>{put(r,first,text);mergeRows.push({r,first,last});if(fill)bands.push({r,first,last,fill});};
 merge(2,'B','G',screen.id+' '+screen.name);put(3,'B','Thiet ke');merge(3,'C','G',screen.route);
 merge(5,'B','E','MÀN HÌNH\n'+screen.goal,'#DDE8EF');merge(5,'G','G','CÁCH ĐỌC\nTrái là các trường và kiểu. Phải là SQL đầy đủ của chính API đó.','#DDE8EF');
 merge(6,'B','E','Bố cục từ trên xuống\n'+screen.layout.map((l,i)=>(i+1)+'. '+l[0]+' — '+l[1]).join('\n'));
 merge(6,'G','G','Hiện trạng\n'+screen.current+'\n\nCookie HttpOnly theo source. API ghi của browser cần CSRF.\nMỗi khối dưới đây là một API độc lập.');
 merge(7,'B','E','API trả JSON chuẩn {success, message, data}. Bảng đầu ra bên dưới mô tả các trường bên trong data.');
 merge(7,'G','G','SQL dùng named parameters. :userId lấy từ tài khoản đã xác thực. :limit/:offset tính từ page và size.');
 let row=9;
 const index=[];
 for(const aid of screen.apiIds){
  const a=apis[aid],start=row;
  merge(row,'B','G',a.method+' '+a.url+'    |    '+a.title,'#254D63');row++;
  merge(row,'B','E','Quyền    '+a.auth+'\nThành công    HTTP '+a.status+'\n'+(a.implemented?'Đã có trong source, xem lưu ý về quyền.':'API đề xuất cần triển khai.'));
  merge(row,'G','G',a.process||'Thực hiện theo SQL và trả DTO ở bảng bên trái.');row+=2;
  const left=[],right=[];
  left.push({heading:'NHẬN VÀO'});
  left.push({header:true,values:['Trường / Vị trí','Kiểu Java / PostgreSQL','Cột DB / Nguồn','Bắt buộc và kiểm tra']});
  if(!a.inputs.length)left.push({values:['Không có body','—','—','Dùng cookie/header theo quyền của API.']});
  for(const f of a.inputs)left.push({values:[f.name+'\n('+f.place+')',javaType(a,f.name,f.example,f.type),sourceFor(a,f.name),(f.required?'Bắt buộc. ':'Tùy chọn. ')+f.rule+'\nVí dụ '+fmt(f.example).slice(0,160)]});
  if(a.auth.includes('CSRF'))left.push({values:['X-XSRF-TOKEN\n(header)','String','GET /api/auth/csrf','Bắt buộc cho thao tác ghi của trình duyệt.']});
  left.push({heading:'TRẢ RA TRONG data'});
  left.push({header:true,values:['Tên trường','Kiểu Java / PostgreSQL','Cột DB / Nguồn','Ý nghĩa và ví dụ']});
  for(const v of output(a,a.response))left.push({values:v});
  const qs=a.sqlIds.map(id=>sql[id]);
  if(screen.id==='13'&&aid==='Y01')qs.unshift({...sql.Q30,title:'Bước trước màn thanh toán — '+sql.Q30.title});
  if(!qs.length)right.push({heading:'Không cần SQL trực tiếp',text:'Xử lý bằng Spring Security hoặc code ứng dụng.'});
  for(let i=0;i<qs.length;i++){
   const q=qs[i];
   right.push({heading:(i+1)+'. '+q.title});
   let text=q.text;
   if(q.id==='Q41'&&a.url.startsWith('/api/public/'))text=text.replace('WHERE subdomain=:subdomain','WHERE public_id=CAST(:publicId AS uuid)');
   // Giữ một block SQL liền mạch, xuống dòng projection để đọc dễ ở 100% zoom.
   text=text.replace(/,t\./g,',\n    t.').replace(/,tv\./g,',\n    tv.');
   const span=Math.max(2,Math.ceil(text.split('\n').reduce((n,line)=>n+Math.max(1,Math.ceil(line.length/82)),0)*15/24)+1);
   right.push({block:text,span});
   for(let k=1;k<span;k++)right.push({reserved:true});
   if(q.note)right.push({text:'Lưu ý    '+q.note});
   right.push({text:''});
  }
  const count=Math.max(left.length,right.length);
  for(let i=0;i<count;i++){
   const l=left[i],r=right[i];
   if(l?.heading)merge(row+i,'B','E',l.heading,'#DDE8EF');
   else if(l?.values){l.values.forEach((v,j)=>put(row+i,String.fromCharCode(66+j),v));if(l.header)bands.push({r:row+i,first:'B',last:'E',fill:'#EDF1F4'});}
   if(r?.heading)merge(row+i,'G','G',r.heading,'#DDE8EF');
   else if(r?.block!==undefined){put(row+i,'G',r.block);vertical.push({r:row+i,end:row+i+r.span-1});}
   else if(r?.text)put(row+i,'G',r.text);
  }
  row+=count+1;
  merge(row,'B','E','KHI LỖI\n400 sai dữ liệu. 401 thiếu đăng nhập. 403 thiếu quyền/CSRF. 404 không có hoặc không thuộc chủ. 409 trùng dữ liệu/sai phiên bản.');
  merge(row,'G','G','UI\n'+screen.events.filter(e=>e[2].split(',').includes(aid)).map(e=>e[1]+' → '+e[4]+'; lỗi → '+e[5]).join('\n'));
  index.push({api:aid,endpoint:a.method+' '+a.url,row:start});
  row+=3;
 }
 if(!screen.apiIds.length){merge(row,'B','G','Màn này không cần API hoặc SQL riêng. Angular router hiển thị nội dung và nút quay lại.','#DDE8EF');row+=2;}
 merge(row,'B','G','LƯU Ý VÀ NGHIỆP VỤ CỦA MÀN HÌNH','#DDE8EF');row++;
 for(const note of screen.notes){merge(row,'B','G',note);row++;}
 merge(row,'B','G','CÁC TÌNH HUỐNG CẦN KIỂM THỬ','#DDE8EF');row++;
 for(const t of screen.tests){merge(row,'B','G',t);row++;}
 merge(row,'B','G','Thiết kế dựa trên source frontend và schema V7. Endpoint mới và giới hạn đề xuất chưa đồng nghĩa đã được code.');row++;
 merge(row,'B','G','Nguồn đối chiếu    '+screen.source+'; src/main/resources/db/migration/V4–V7; AuthController; SecurityConfig; QueryDao.');row++;
 const all=s.getRange('B2:G'+row);
 all.format.font={name:'Helvetica Neue',size:10,color:'#263D4A'};all.format.wrapText=true;all.format.verticalAlignment='top';all.format.numberFormat='@';
 for(const [c,width]of Object.entries(widths))s.getRange(c+'1:'+c+row).format.columnWidth=width;
 for(const c of cells)s.getRange(c.c+c.r).values=[[c.value]];
 for(const m of mergeRows)if(m.first!==m.last)s.mergeCells(m.first+m.r+':'+m.last+m.r);
 for(const v of vertical){s.mergeCells('G'+v.r+':G'+v.end);s.getRange('G'+v.r).format.font.name='Consolas';}
 for(const b of bands){const r=s.getRange(b.first+b.r+':'+b.last+b.r);r.format.fill=b.fill;r.format.font.bold=true;if(b.fill==='#254D63')r.format.font.color='#FFFFFF';}
 s.getRange('B2:G2').format.font={size:15,bold:true,color:'#173B50'};
 s.getRange('B2:G2').format.borders={bottom:{style:'thin',color:'#B8CAD5'}};
 // Tính chiều cao theo từng vùng ghép và từng ô độc lập, giữ SQL cùng hàng không bị cắt.
 const grouped=new Map();for(const c of cells){if(!grouped.has(c.r))grouped.set(c.r,[]);grouped.get(c.r).push(c);}
 for(const [r,entries]of grouped){
  let h=24;
  for(const c of entries){if(c.c==='G'&&vertical.some(v=>v.r===r))continue;const m=mergeRows.find(m=>m.r===r&&m.first===c.c);let width=widths[c.c];if(m){width=0;for(let k=m.first.charCodeAt(0);k<=m.last.charCodeAt(0);k++)width+=widths[String.fromCharCode(k)]||0;}
   const lines=String(c.value).split('\n').reduce((sum,line)=>sum+Math.max(1,Math.ceil(line.length/(width*0.88))),0);
   h=Math.max(h,lines*15+10);
  }
  s.getRange('B'+r+':G'+r).format.rowHeight=h;
 }
 for(const idx of index)s.getRange('B'+idx.row+':G'+idx.row).format.rowHeight=30;
 s.showGridLines=false;s.freezePanes.freezeRows(3);
 wb.recalculate();
 const filename=screen.id+'_'+snake(screen.name)+'.xlsx',filepath=dir+'files/'+filename;
 await (await SpreadsheetFile.exportXlsx(wb)).save(filepath);
 const reopened=await SpreadsheetFile.importXlsx(await FileBlob.load(filepath));
 if(reopened.worksheets.items.length!==1)throw Error('Expected one sheet');
 const saved=reopened.worksheets.getItem('Thiet ke');
 for(const c of cells){const v=saved.getRange(c.c+c.r).values[0][0];if(String(v??'')!==String(c.value??''))throw Error(filename+' value mismatch '+c.c+c.r);}
 const apiStart=index[0]?.row||9;
 for(const [name,range]of [['tongquan','B2:G8'],['api','B'+apiStart+':G'+Math.min(row,apiStart+27)]]){
  const blob=await wb.render({sheetName:'Thiet ke',range,scale:1,format:'png'});
  await fs.writeFile(dir+'previews-v2/'+screen.id+'_'+name+'.png',new Uint8Array(await blob.arrayBuffer()));
 }
 report.push({screen:screen.id,file:filepath,sheets:1,rows:row,apis:index});
 console.log('Saved '+filename+' / 1 sheet');
}
await fs.writeFile(dir+'report-v2.json',JSON.stringify(report,null,2));
console.log('Done '+report.length+' redesigned workbooks');
