package com.invitation.common.security;

import com.invitation.common.constant.UserRole;

/**
 * Người dùng đã xác thực, dạng thuần Java để Facade/Business không phụ thuộc kiểu của Spring Security.
 */
@lombok.Getter
@lombok.AllArgsConstructor
public class LoginUser {
    private final Long userId;
    private final String email;
    private final String fullName;
    private final UserRole role;
}
