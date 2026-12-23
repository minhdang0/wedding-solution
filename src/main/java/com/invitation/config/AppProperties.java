package com.invitation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Cấu hình riêng của ứng dụng (tiền tố "app" trong application.yml).
 *
 * @param admin tài khoản ADMIN tạo tự động khi khởi động nếu chưa tồn tại (để trống = không tạo)
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Admin admin) {

    public record Admin(String email, String password, String fullName) {

        public boolean isConfigured() {
            return email != null && !email.isBlank() && password != null && !password.isBlank();
        }
    }
}
