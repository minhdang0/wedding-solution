package com.invitation.web.response;

import com.invitation.common.constant.UserRole;
import com.invitation.common.constant.UserStatus;
import com.invitation.repository.UsersEntity;

/** Thông tin người đang đăng nhập. Không bao giờ chứa password_hash. */
@lombok.Getter
@lombok.AllArgsConstructor
public class MeResponse {
    private final Long id;
    private final String email;
    private final String fullName;
    private final String phone;
    private final UserRole role;
    private final UserStatus status;


    public static MeResponse from(UsersEntity e) {
        return new MeResponse(e.getId(), e.getEmail(), e.getFullName(), e.getPhone(), e.getRole(), e.getStatus());
    }
}
