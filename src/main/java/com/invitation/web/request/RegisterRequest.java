package com.invitation.web.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Đăng ký tài khoản. Mật khẩu tối đa 72 ký tự vì bcrypt bỏ qua phần sau byte thứ 72. */
@lombok.Getter
@lombok.AllArgsConstructor
@lombok.Setter
@lombok.NoArgsConstructor
public class RegisterRequest {
    @NotBlank @Email @Size(max = 255)
    private String email;
    @NotBlank @Size(min = 8, max = 72)
    private String password;
    @NotBlank @Size(max = 100)
    private String fullName;
    @Pattern(regexp = "^[0-9+-]{8,15}$")
    private String phone;

    public void setEmail(String value) {
        email = value == null ? null : value.trim();
    }
}
