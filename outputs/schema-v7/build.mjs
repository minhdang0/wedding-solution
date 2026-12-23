import fs from 'node:fs/promises';
import {Workbook,SpreadsheetFile,FileBlob} from '@oai/artifact-tool';
const dir=new URL('.',import.meta.url).pathname;
const d=JSON.parse(await fs.readFile(dir+'catalog.json','utf8'));
const info={
users:['Tài khoản','Lưu khách hàng, quản trị viên và người thiết kế.','Xác định chủ thiệp, đăng nhập và kiểm soát quyền truy cập.'],
templates:['Mẫu thiệp','Danh mục các bộ source thiệp.','Cho khách chọn mẫu theo mã, giá, ảnh bìa và phong cách.'],
template_versions:['Mẫu thiệp','Mỗi phiên bản là một bộ HTML, CSS, JS và cấu hình JSON.','Khóa phiên bản khách đã mua để thay source mới không làm hỏng thiệp cũ.'],
template_files:['Mẫu thiệp','Danh sách file thuộc từng phiên bản source.','Kiểm tra file upload, vị trí lưu, dung lượng và nội dung không bị thay đổi.'],
cards:['Thiệp khách hàng','Mỗi dòng là một thiệp riêng với JSON và subdomain riêng.','Dùng chung source phiên bản, tách nội dung và chủ sở hữu của từng khách.'],
card_publications:['Xuất bản','Lưu ảnh chụp dữ liệu JSON tại mỗi lần xuất bản.','Khách mời xem bản đã phát hành trong lúc chủ thiệp tiếp tục sửa nháp.'],
deployments:['Xuất bản','Quyền hiển thị thiệp và thời hạn sử dụng.','Kích hoạt, gia hạn, hết hạn hoặc đình chỉ một thiệp.'],
media_assets:['Tài nguyên','Lưu thông tin ảnh, nhạc và file khách tải lên.','Quản lý file theo chủ sở hữu và thiệp, JSON chỉ cần chứa URL.'],
comments:['Khách mời','Các lời chúc gửi vào thiệp.','Hiển thị và kiểm duyệt nội dung do khách mời gửi.'],
rsvps:['Khách mời','Phản hồi có tham dự và số khách đi cùng.','Giúp cô dâu chú rể chuẩn bị số lượng khách và bàn tiệc.'],
card_guests:['Khách mời','Danh sách khách mời riêng cho từng thiệp.','Tạo link có UUID để cá nhân hóa lời mời và liên kết RSVP.'],
card_counters:['Thống kê','Tổng lượt xem, lời chúc và RSVP của thiệp.','Đọc tổng nhanh, tránh đếm lại bảng chi tiết mỗi lần mở dashboard.'],
card_view_events:['Thống kê','Mỗi dòng ghi nhận một lượt xem.','Phân tích nguồn truy cập và tổng hợp theo thời gian.'],
card_daily_stats:['Thống kê','Số lượt xem và khách riêng biệt theo ngày.','Vẽ biểu đồ mà không phải quét toàn bộ lịch sử lượt xem.'],
plans:['Bán hàng','Gói dịch vụ, giá và số thiệp được phép.','Xác định quyền lợi, thời hạn và số thiệp tối đa của đơn mua.'],
coupons:['Bán hàng','Mã giảm giá và điều kiện sử dụng.','Tính ưu đãi có kiểm soát hạn dùng và số lượt sử dụng.'],
orders:['Bán hàng','Đơn hàng tài chính sau khi đã xác định chủ và thiệp.','Lưu giá và giảm giá tại thời điểm mua, theo dõi doanh thu.'],
payments:['Bán hàng','Mỗi dòng là một lần thử thanh toán cho đơn hàng.','Đối soát kết quả cổng thanh toán và tránh xử lý giao dịch trùng.'],
order_cards:['Bán hàng','Liên kết một đơn với thiệp chính và thiệp phụ.','Hỗ trợ gói hai thiệp khác mẫu cùng chủ, doanh thu tính một lần theo đơn.'],
order_requests:['Tiếp nhận','Yêu cầu đặt thiệp, có thể gửi trước khi có tài khoản.','Giữ liên hệ, mẫu đã chọn và JSON khách chỉnh trước khi chuyển thành đơn.'],
contact_messages:['Tiếp nhận','Tin nhắn liên hệ và trạng thái tư vấn.','Theo dõi yêu cầu khách từ website đến khi xử lý xong.'],
template_favorites:['Mẫu thiệp','Các mẫu được tài khoản đánh dấu yêu thích.','Đồng bộ lựa chọn qua nhiều thiết bị khi khách đăng nhập.']};
const meaning={
id:'Mã nội bộ tự tăng của bản ghi.',created_at:'Thời điểm tạo bản ghi.',updated_at:'Thời điểm cập nhật gần nhất, ứng dụng cần cập nhật khi ghi dữ liệu.',deleted_flag:'Đánh dấu xóa mềm. true là đã xóa, false là đang sử dụng.',update_count:'Số phiên bản dùng khóa lạc quan. So khớp giá trị cũ và tăng khi cập nhật.',
card_id:'Thiệp liên quan.',owner_id:'Tài khoản sở hữu thiệp hoặc tài nguyên.',user_id:'Tài khoản liên quan.',template_id:'Mẫu source được chọn.',template_version_id:'Phiên bản source được cố định cho dữ liệu này.',version_id:'Phiên bản source chứa file.',order_id:'Đơn hàng liên quan.',plan_id:'Gói dịch vụ được chọn.',created_by:'Tài khoản thực hiện tạo phiên bản hoặc xuất bản.',
email:'Địa chỉ email liên hệ hoặc đăng nhập.',password_hash:'Mật khẩu đã băm. Không lưu mật khẩu gốc.',full_name:'Họ tên tài khoản.',phone:'Số điện thoại liên hệ.',role:'Vai trò USER, ADMIN hoặc DESIGNER.',token_version:'Phiên bản thu hồi refresh token. Token phải khớp giá trị hiện tại.',
name:'Tên hiển thị.',code:'Mã định danh nghiệp vụ.',title:'Tiêu đề thiệp do người dùng đặt.',description:'Mô tả chi tiết mẫu.',category:'Nhóm phân loại chính của mẫu.',thumbnail_url:'URL ảnh bìa mẫu.',base_price:'Giá niêm yết riêng của mẫu, đơn vị VND.',current_version_id:'Phiên bản READY đang được cung cấp cho khách chọn.',tagline:'Câu mô tả ngắn trên thẻ mẫu.',tags:'Danh sách nhãn phong cách để lọc mẫu.',colors:'Danh sách mã màu chủ đạo.',features:'Danh sách hoặc cấu hình tính năng của mẫu/gói.',badge:'Nhãn nổi bật như Mới, Bán chạy, Cao cấp.',view_count:'Tổng lượt xem đã tích lũy.',
version_no:'Số phiên bản trong cùng một mẫu, lớn hơn 0.',version_label:'Tên phiên bản dễ đọc.',storage_prefix:'Thư mục gốc chứa source phiên bản trên kho file.',public_base_url:'URL gốc để tải asset của phiên bản.',entry_file:'File HTML dùng để mở thiệp, mặc định index.html.',manifest:'JSON cấu hình source, preview và editor.',data_schema:'JSON mô tả cấu trúc dữ liệu để ứng dụng kiểm tra nội dung thiệp.',default_data:'JSON mặc định dùng khởi tạo dữ liệu thiệp mới.',demo_comments:'Lời chúc mẫu dùng cho trang demo.',mock_prefix:'Tiền tố tài nguyên mẫu để nhận biết ảnh cần thay.',source_zip_key:'Khóa lưu file ZIP source đã tải lên.',checksum:'Giá trị kiểm tra nội dung file hoặc phiên bản.',file_count:'Số file trong phiên bản.',total_size_bytes:'Tổng dung lượng source tính bằng byte.',error_message:'Chi tiết lỗi xử lý source.',
path:'Đường dẫn tương đối của file trong phiên bản.',storage_key:'Khóa file trong kho lưu trữ.',file_type:'Nhóm file HTML, CSS, JS, ảnh, nhạc hoặc loại khác.',mime_type:'Kiểu nội dung MIME của file.',size_bytes:'Dung lượng file tính bằng byte.',public_url:'URL truy cập file.',original_name:'Tên file gốc lúc tải lên.',width:'Chiều rộng ảnh tính bằng pixel nếu có.',height:'Chiều cao ảnh tính bằng pixel nếu có.',
public_id:'UUID dùng định danh công khai.',subdomain:'Tên miền con duy nhất của thiệp. Bản nháp chưa xuất bản được để NULL.',wedding_data:'Toàn bộ JSON riêng của thiệp. PostgreSQL JSONB, Java đọc/ghi String qua JDBC. Giữ JSON object, không bọc thành chuỗi JSON lần hai.',published_at:'Thời điểm xuất bản.',publication_no:'Số lần xuất bản của thiệp, bắt đầu từ 1.',data_snapshot:'Bản sao wedding_data khi xuất bản. Nội dung bất biến sau khi tạo.',is_current:'Đánh dấu phiên bản công khai hiện tại, tối đa một bản cho mỗi thiệp.',
guest_name:'Họ tên khách mời.',content:'Nội dung lời chúc.',ip_hash:'Giá trị băm địa chỉ IP phục vụ chống spam.',attending:'true là tham dự, false là không tham dự.',guest_count:'Số người đi cùng nhóm phản hồi. Schema yêu cầu ít nhất 1.',side:'Khách bên nhà trai GROOM hoặc nhà gái BRIDE.',note:'Ghi chú bổ sung.',guest_id:'Khách mời được liên kết, phải thuộc cùng thiệp.',comment_count:'Tổng số lời chúc được hệ thống tính.',rsvp_count:'Tổng số phản hồi RSVP được hệ thống tính.',visitor_hash:'Mã băm nhận diện lượt khách để tổng hợp thống kê.',referrer:'Trang đã dẫn khách tới thiệp.',user_agent:'Thông tin trình duyệt gửi trong request.',country:'Mã quốc gia hai ký tự nếu xác định được.',viewed_at:'Thời điểm ghi nhận lượt xem.',stat_date:'Ngày thống kê.',views:'Số lượt xem trong ngày.',unique_visitors:'Số khách riêng biệt trong ngày theo quy tắc nhận diện của ứng dụng.',
price:'Giá gói dịch vụ, đơn vị VND.',duration_days:'Thời hạn gói theo ngày. NULL được dùng cho gói trọn đời.',card_limit:'Số thiệp của gói, 1 hoặc 2.',discount_type:'PERCENT giảm theo phần trăm, FIXED giảm số tiền cố định.',value:'Mức giảm theo discount_type.',max_uses:'Giới hạn tổng lượt sử dụng mã, NULL là không đặt giới hạn.',used_count:'Số lượt mã đã được sử dụng.',valid_from:'Thời điểm bắt đầu áp dụng mã.',valid_to:'Thời điểm kết thúc áp dụng mã.',order_code:'Mã đơn hàng duy nhất.',amount:'Số tiền của bản ghi, đơn vị VND.',discount:'Số tiền giảm của đơn. Số phải trả bằng amount trừ discount.',coupon_id:'Mã giảm giá đã áp dụng.',coupon_code:'Mã giảm giá được chụp lại tại thời điểm mua.',paid_at:'Thời điểm đơn được xác nhận thanh toán.',attempt_no:'Số lần thử thanh toán trong một đơn.',payment_ref:'Mã tham chiếu duy nhất gửi cổng thanh toán.',provider:'Cổng thanh toán VNPAY, MOMO, PAYOS hoặc BANK.',provider_txn_id:'Mã giao dịch do nhà cung cấp trả về.',processed_at:'Thời điểm xử lý xong thông báo thanh toán, dùng chống xử lý lặp.',raw_payload:'JSON phản hồi gốc phục vụ đối soát.',url:'URL triển khai công khai của thiệp.',deployed_at:'Thời điểm kích hoạt lượt triển khai.',expires_at:'Hạn dùng chính thức của thiệp. NULL nghĩa là không giới hạn thời gian.',suspended_reason:'Lý do đình chỉ hiển thị thiệp.',slot:'Vị trí 1 là thiệp chính, vị trí 2 là thiệp phụ nếu gói hỗ trợ.',
groom_name:'Tên chú rể trong yêu cầu đặt thiệp.',bride_name:'Tên cô dâu trong yêu cầu đặt thiệp.',wedding_date:'Ngày cưới khách cung cấp.',ceremony_time:'Giờ cử hành nghi lễ.',feast_time:'Giờ khai tiệc.',venue:'Địa điểm tổ chức.',contact_name:'Tên người để nhân viên liên hệ xác nhận.',message:'Nội dung yêu cầu tư vấn.',draft_data:'JSON khách chỉnh tại thời điểm gửi yêu cầu. Nếu có JSON thì phải có template_version_id.',requested_subdomain:'Subdomain khách đề xuất. Trường này chưa giữ chỗ tên miền.'};
const overrides={
'orders.amount':'Giá gốc của đơn tại thời điểm mua, đơn vị VND.',
'payments.amount':'Số tiền của lần thanh toán, ứng dụng cần đối chiếu với số tiền phải trả của đơn.',
'orders.card_id':'Thiệp chính của đơn, phải thuộc tài khoản mua.',
'order_requests.user_id':'Tài khoản gửi yêu cầu nếu đã đăng nhập. Có thể NULL.',
'card_guests.public_id':'UUID của link khách mời được cá nhân hóa.',
'cards.published_at':'Thời điểm xuất bản đầu tiên, dùng khóa việc đổi subdomain.',
'templates.features':'Danh sách điểm nổi bật của mẫu dưới dạng text[].',
'plans.features':'JSON chứa quyền lợi gói và highlight.',
'order_requests.code':'Mã yêu cầu duy nhất, mặc định chuỗi UUID.',
'template_favorites.created_at':'Thời điểm tài khoản đánh dấu yêu thích mẫu.'};
const statuses={users:'ACTIVE đang hoạt động, LOCKED bị khóa.',templates:'DRAFT bản nháp mẫu, ACTIVE đang bán, HIDDEN ẩn.',template_versions:'PROCESSING xử lý source, READY sẵn sàng, FAILED thất bại, RETIRED ngừng cung cấp mới.',cards:'DRAFT bản nháp, PENDING_PAYMENT chờ thanh toán, PUBLISHED đã xuất bản, EXPIRED hết hạn, SUSPENDED đình chỉ.',comments:'VISIBLE hiển thị, HIDDEN bị ẩn, SPAM nội dung rác.',plans:'ACTIVE đang bán, HIDDEN bị ẩn.',coupons:'ACTIVE sử dụng được, INACTIVE ngừng sử dụng.',orders:'PENDING chờ xử lý, PAID đã trả tiền, FAILED thất bại, CANCELLED đã hủy, REFUNDED đã hoàn tiền.',payments:'PENDING đang chờ, SUCCESS thành công, FAILED thất bại, CANCELLED đã hủy, REFUNDED đã hoàn tiền.',deployments:'ACTIVE hiệu lực, EXPIRED hết hạn, SUSPENDED đình chỉ, REVOKED thu hồi, SUPERSEDED thay thế.',contact_messages:'NEW mới gửi, PROCESSING đang xử lý, DONE hoàn tất, SPAM nội dung rác.',order_requests:'NEW mới gửi, PROCESSING xác nhận, CONVERTED chuyển thành đơn, CANCELLED đã hủy.'};
const tables=Object.keys(info);const unknown=[];
const wb=Workbook.create({defaultFont:'Helvetica Neue'});
function letter(n){let s='';for(n++;n;n=Math.floor((n-1)/26))s=String.fromCharCode(65+(n-1)%26)+s;return s;}
let seq=0;
function sheet(name,headers,rows,widths){
 const s=wb.worksheets.add(name);let last=letter(headers.length-1),end=rows.length+1;
 s.getRange(`A1:${last}${end}`).values=[headers,...rows];
 const all=s.getRange(`A1:${last}${end}`);all.format.font={name:'Helvetica Neue',size:10,color:'#253342'};all.format.wrapText=true;all.format.verticalAlignment='center';
 widths.forEach((v,i)=>s.getRange(`${letter(i)}1:${letter(i)}${end}`).format.columnWidth=v);
 s.tables.add(`A1:${last}${end}`,true,`Dictionary${++seq}`).showFilterButton=true;
 s.getRange(`A1:${last}1`).format={fill:'#E8EDF2',font:{bold:true,color:'#17374B',size:10},horizontalAlignment:'center',wrapText:true,rowHeight:30};
 for(let i=0;i<rows.length;i++){
  const lines=Math.max(...rows[i].map((v,k)=>Math.ceil(String(v??'').length/(widths[k]*0.95))));
  s.getRange(`A${i+2}:${last}${i+2}`).format.rowHeight=Math.max(32,lines*15+12);
 }
 s.freezePanes.freezeRows(1);s.freezePanes.freezeColumns(name==='Cac truong'?2:1);
 return s;
}
sheet('Tong quan',['Bảng','Nhóm chức năng','Bảng lưu gì','Cần để làm gì','Số trường'],tables.map(t=>[t,...info[t],d.columns.filter(c=>c.table_name===t).length]),[26,22,53,65,12]);
const colrows=[];
for(const t of tables)for(const c of d.columns.filter(x=>x.table_name===t)){
 const key=t+'.'+c.column_name;const desc=overrides[key]||(c.column_name==='status'?statuses[t]:meaning[c.column_name]);if(!desc)unknown.push(key);
 const cons=d.constraints.filter(x=>x.table===t&&new RegExp('\\b'+c.column_name+'\\b').test(x.definition));
 const links=cons.filter(x=>x.kind==='f').map(x=>x.definition).join('\n');
 const keys=cons.filter(x=>['p','u'].includes(x.kind)).map(x=>x.definition).join('\n');
 colrows.push([t,c.column_name,desc||'Chưa mô tả',c.type,c.is_nullable==='YES'?'Có thể NULL':'Không NULL',c.is_identity==='YES'?'Tự tăng IDENTITY':c.column_default||'Không đặt mặc định',keys||'—',links||'—']);
}
if(unknown.length)throw Error(unknown.join(','));
sheet('Cac truong',['Bảng','Trường','Ý nghĩa và cách dùng','Kiểu PostgreSQL','Cho phép NULL','Giá trị mặc định','Khóa chính / duy nhất','Khóa ngoại'],colrows,[25,26,76,24,18,34,43,64]);
const kinds={p:'Khóa chính',f:'Khóa ngoại',u:'Duy nhất',c:'Kiểm tra dữ liệu'};
sheet('Rang buoc',['Bảng','Loại','Tên ràng buộc','Định nghĩa SQL'],d.constraints.map(c=>[c.table,kinds[c.kind]||c.kind,c.name,c.definition]),[26,22,43,135]);
sheet('Chi muc',['Bảng','Tên chỉ mục','Định nghĩa SQL'],d.indexes.map(i=>[i.tablename,i.indexname,i.indexdef]),[26,44,135]);
const flows=[
['Phạm vi tài liệu','Cấu trúc cuối V7','22 bảng, 259 trường. Mô tả cấu trúc thiết kế, không thống kê dữ liệu khách hàng.'],
['Nguồn SQL','V4__wedding.sql; V5__storefront.sql; V6__catalog.sql; V7__wedding_data.sql','Đường dẫn trong dự án là src/main/resources/db/migration. Metadata được đọc từ bản PostgreSQL tạm đã áp dụng V7.'],
['Chọn mẫu','templates / template_versions','Một mẫu có nhiều phiên bản source. Một phiên bản có thể phục vụ nhiều thiệp khách hàng.'],
['Tiếp nhận','order_requests','Giữ liên hệ, draft_data và phiên bản. requested_subdomain chỉ là đề xuất, chưa giữ chỗ.'],
['Lưu nháp','cards.wedding_data','Lưu toàn bộ JSON object của từng thiệp. JSONB được map vào Java String bằng rs.getString và ghi bằng CAST(:weddingData AS jsonb).'],
['Chọn subdomain','cards.subdomain','Duy nhất trên cả bản ghi xóa mềm. Được NULL chỉ khi DRAFT và chưa từng xuất bản. Không đổi sau khi đã xuất bản.'],
['Thanh toán','orders / payments / order_cards','orders là doanh thu một đơn. payments theo từng lần thử. order_cards chứa thiệp chính và thiệp phụ của gói hai thiệp.'],
['Xuất bản','card_publications / deployments','Sao chép wedding_data vào data_snapshot, chuyển bản cũ is_current=false và kích hoạt deployment trong một transaction.'],
['Hiển thị công khai','v_public_card','View ghép thiệp, bản công khai, phiên bản source, tài khoản và quyền hiển thị còn hạn. Tra cứu theo subdomain.'],
['Quy tắc ứng dụng','JSON theo từng mẫu','DB chỉ ép wedding_data là JSON object. Backend cần kiểm tra nội dung theo data_schema, quyền owner và phiên bản source.'],
['Quy tắc ứng dụng','Đồng bộ thống kê','Trigger V4 tạo dòng card_counters khi tạo thiệp. Tổng lượt xem, lời chúc, RSVP và số liệu ngày cần logic cập nhật riêng.'],
['Quy tắc ứng dụng','Thanh toán và mã giảm giá','Đối chiếu số tiền thanh toán, xử lý callback một lần, tăng used_count có khóa giao dịch. SQL chưa tự triển khai toàn bộ quy trình này.'],
['Lưu file','media_assets / template_files','DB lưu metadata và khóa file. Source HTML/CSS/JS, ảnh và nhạc nằm trong kho file hoặc CDN.'],
['Giới hạn FK','card_view_events.card_id','V4 không khai báo FK cho trường này. Ứng dụng cần kiểm tra thiệp khi ghi lượt xem.'],
['Các kiểu dữ liệu','JSONB / timestamptz / numeric','JSONB có thể thay đổi thứ tự khóa và khoảng trắng khi đọc. timestamptz là thời điểm có múi giờ. numeric tiền trong thiết kế này dùng VND.'],
['Tra cứu','PK / FK / UNIQUE / CHECK','PK định danh dòng. FK liên kết bảng. UNIQUE chặn trùng. CHECK kiểm tra điều kiện. Xem tab Ràng buộc và Chỉ mục để biết phạm vi đầy đủ.'],
...d.views.map(v=>['View',v.viewname,v.definition])];
sheet('Luong va ghi chu',['Nội dung','Đối tượng','Giải thích'],flows,[25,48,115]);
wb.recalculate();
for(const s of wb.worksheets.items){const p=await wb.render({sheetName:s.name,range:s.name==='Cac truong'?'A1:F4':s.name==='Tong quan'?'A1:E6':s.name==='Rang buoc'?'A1:D3':s.name==='Chi muc'?'A1:C3':'A1:C4',scale:1,format:'png'});await fs.writeFile(dir+s.name+'.png',new Uint8Array(await p.arrayBuffer()));}
await (await SpreadsheetFile.exportXlsx(wb)).save(dir+'Thong_tin_database_V7.xlsx');
const saved=await SpreadsheetFile.importXlsx(await FileBlob.load(dir+'Thong_tin_database_V7.xlsx'));
for(const [name,count] of [['Tong quan',22],['Cac truong',259],['Rang buoc',d.constraints.length],['Chi muc',d.indexes.length],['Luong va ghi chu',flows.length]]){
 const s=saved.worksheets.getItem(name);if(s.getUsedRange().values.length!==count+1)throw Error('Row mismatch '+name);
}
console.log(JSON.stringify({tables:tables.length,columns:colrows.length,constraints:d.constraints.length,indexes:d.indexes.length,saved:dir+'Thong_tin_database_V7.xlsx'}));
