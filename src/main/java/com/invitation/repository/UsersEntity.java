package com.invitation.repository;

import com.invitation.common.constant.UserRole;
import com.invitation.common.constant.UserStatus;

/**
 * Entity của bảng users (tương đương MstUserEntity).
 * Mỗi setter gọi markChanged(tên cột, giá trị) thay cho biến xxx_updateFlag của DTS.
 * Không có setter công khai cho id (GENERATED ALWAYS) và 4 cột quy ước.
 */
public class UsersEntity extends TableEntityBase {

    private Long id;
    private String email;
    private String passwordHash;
    private String fullName;
    private String phone;
    private UserRole role;
    private UserStatus status;

    public Long getId() {
        return id;
    }

    /** Chỉ DAO gán (từ DB). Không markChanged vì id do DB sinh. */
    void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        markChanged("email", email);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        markChanged("password_hash", passwordHash);
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
        markChanged("full_name", fullName);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
        markChanged("phone", phone);
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
        markChanged("role", role == null ? null : role.name());
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
        markChanged("status", status == null ? null : status.name());
    }

    /** Không in password_hash ra log. */
    @Override
    public String toString() {
        return "UsersEntity[id=" + id + ", email=" + email + ", role=" + role + ", status=" + status
                + ", updateCount=" + getUpdateCount() + ", deleted=" + getDeletedFlag() + "]";
    }

    private long tokenVersion;

    public long getTokenVersion() { return tokenVersion; }

    void setTokenVersion(long version) {
        tokenVersion = version;
        markChanged("token_version", version);
    }
}
