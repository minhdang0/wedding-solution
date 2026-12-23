package com.invitation.common.business;
import com.invitation.common.constant.UserStatus;

import com.invitation.base.exception.LogicException;
import com.invitation.common.constant.UserRole;
import com.invitation.repository.UsersEntity;

/** Nghiệp vụ người dùng phục vụ luồng xác thực. */
public interface UserBusiness {

    /** @throws LogicException ERROR_DB_NOT_FOUND */
    UsersEntity getUserById(Long userId) throws LogicException;

    /** Trả null nếu không có. */
    UsersEntity findUserByEmail(String email);

    /**
     * Đăng ký tài khoản USER mới.
     *
     * @param passwordHash đã băm bằng PasswordEncoder ở tầng gọi
     * @throws LogicException ERROR_EMAIL_ALREADY_USED
     */
    Long registerUser(String email, String passwordHash, String fullName, String phone) throws LogicException;

    /**
     * Tạo tài khoản với vai trò chỉ định (AdminInitializer lúc khởi động).
     *
     * @throws LogicException ERROR_EMAIL_ALREADY_USED
     */
    Long createUser(String email, String passwordHash, String fullName, String phone, UserRole role)
            throws LogicException;

    UsersEntity refreshUser(Long id, long version) throws LogicException;
    void revoke(Long id, long version) throws LogicException;

    UsersEntity edit(Long id, int count, String email, String hash, String name, String phone) throws LogicException;
    UsersEntity access(Long operator, Long id, int count, UserRole role, UserStatus status) throws LogicException;
    void delete(Long operator, Long id, int count) throws LogicException;
    void changePassword(Long id, int count, String hash) throws LogicException;
}
