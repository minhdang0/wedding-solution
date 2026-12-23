package com.invitation.web.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Đăng nhập. toString() không in mật khẩu. */
@lombok.Getter
@lombok.AllArgsConstructor
@lombok.Setter
@lombok.NoArgsConstructor
public class LoginRequest {
    @NotBlank @Email @Size(max = 255)
    private String email;
    @NotBlank @Size(max = 72)
    private String password;

    public void setEmail(String value) {
        email = value == null ? null : value.trim();
    }
}
