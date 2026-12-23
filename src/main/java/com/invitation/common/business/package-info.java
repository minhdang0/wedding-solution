/**
 * Business dữ liệu cho 22 bảng, kèm JwtBusiness phục vụ xác thực.
 * UserBusiness giữ nghiệp vụ tài khoản hiện có. Các bảng còn lại có interface và
 * implementation tương ứng tên DAO, ví dụ CardsBusiness và CardsBusinessImpl.
 *
 * <p>getById đọc bản ghi, getLock khóa bản ghi, insert tạo dữ liệu, save lưu Entity
 * đã đọc trước đó, deleteLogical xóa mềm khi bảng hỗ trợ. query/count chỉ nhận SQL
 * cố định từ mã nguồn và named parameter. Không chuyển chuỗi SQL từ request vào đây.</p>
 *
 * <p>Facade mở transaction cho toàn bộ use case rồi gọi các Business. getLock phải
 * nằm trong transaction bao quanh cả bước kiểm tra và ghi. Method chỉ đọc có
 * ReadOnlyTransaction. DuplicateException, NotFoundException và LockFailureException
 * được đổi thành LogicException tương ứng. Lỗi kết nối, SQL hoặc hệ thống đi ra
 * ngoài để xử lý tập trung, không chuyển thành lỗi nghiệp vụ.</p>
 *
 * <p>Đây là các thao tác dữ liệu dùng chung. Facade và Business nghiệp vụ chuyên biệt
 * vẫn cần kiểm tra quyền sở hữu, dữ liệu request, số tiền, trạng thái và luồng
 * xuất bản nhiều bảng. Các interface không cung cấp thao tác mà DAO không hỗ trợ,
 * ví dụ xóa thanh toán hoặc sửa lịch sử lượt xem.</p>
 */
package com.invitation.common.business;
