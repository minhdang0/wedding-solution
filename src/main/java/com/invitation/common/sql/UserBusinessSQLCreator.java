package com.invitation.common.sql;

/**
 * Nơi duy nhất chứa mệnh đề WHERE cho bảng users.
 * Chỉ trả về HẰNG SỐ; giá trị luôn là named parameter. Không bao giờ nối input người dùng vào đây.
 */
public final class UserBusinessSQLCreator {

    /** Khớp index uq_users_email_active ON users(lower(email)). Tham số: email */
    public String byEmailWhere() {
        return "lower(email) = lower(:email)";
    }
}
