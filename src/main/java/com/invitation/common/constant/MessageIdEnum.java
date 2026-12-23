package com.invitation.common.constant;

import org.springframework.http.HttpStatus;

/** Mã lỗi nghiệp vụ. Mỗi mã gắn sẵn HTTP status trả về. */
public enum MessageIdEnum {

    ERROR_DB_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy %s."),
    ERROR_DB_DUPLICATE(HttpStatus.CONFLICT, "Dữ liệu %s đã tồn tại."),
    ERROR_EMAIL_ALREADY_USED(HttpStatus.CONFLICT, "Email %s đã được sử dụng."),
    ERROR_INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng."),
    ERROR_USER_LOCKED(HttpStatus.FORBIDDEN, "Tài khoản đã bị khóa."),
    ERROR_VALIDATION(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ."),
    ERROR_UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Chưa đăng nhập hoặc token không hợp lệ."),
    ERROR_ACCESS_DENIED(HttpStatus.FORBIDDEN, "Bạn không có quyền thực hiện thao tác này."),
    ERROR_INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "Refresh token không hợp lệ hoặc đã hết hạn."),
    ERROR_STALE(HttpStatus.CONFLICT, "Dữ liệu đã thay đổi. Hãy tải lại."),
    ERROR_CANNOT_OPERATE_SELF(HttpStatus.BAD_REQUEST, "Không thể xóa, khóa hoặc hạ quyền chính mình."),
    ERROR_SYSTEM(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống, vui lòng thử lại sau.");

    private final HttpStatus httpStatus;
    private final String pattern;

    MessageIdEnum(HttpStatus httpStatus, String pattern) {
        this.httpStatus = httpStatus;
        this.pattern = pattern;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String format(Object... args) {
        return (args == null || args.length == 0) ? pattern : String.format(pattern, args);
    }
}
