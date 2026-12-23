package com.invitation.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.invitation.base.exception.LogicException;
import com.invitation.common.business.UserBusiness;
import com.invitation.common.constant.UserRole;

/** Tạo tài khoản ADMIN đầu tiên khi khởi động (nếu cấu hình app.admin.* và email chưa tồn tại). */
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final AppProperties props;
    private final UserBusiness userBusiness;
    private final PasswordEncoder passwordEncoder;

    public AdminInitializer(AppProperties props, UserBusiness userBusiness, PasswordEncoder passwordEncoder) {
        this.props = props;
        this.userBusiness = userBusiness;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        AppProperties.Admin admin = props.admin();
        if (admin == null || !admin.isConfigured()) {
            return;
        }
        if (userBusiness.findUserByEmail(admin.email()) != null) {
            return;
        }
        String fullName = (admin.fullName() == null || admin.fullName().isBlank()) ? "Quản trị viên" : admin.fullName();
        try {
            Long id = userBusiness.createUser(admin.email(), passwordEncoder.encode(admin.password()),
                    fullName, null, UserRole.ADMIN);
            log.info("Đã tạo tài khoản ADMIN {} (id={})", admin.email(), id);
        } catch (LogicException e) {
            // Instance khác vừa tạo cùng lúc: bỏ qua.
            log.warn("Không tạo được ADMIN {}: {}", admin.email(), e.getMessage());
        }
    }
}
