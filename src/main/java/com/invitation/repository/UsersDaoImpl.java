package com.invitation.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.invitation.common.constant.UserRole;
import com.invitation.common.constant.UserStatus;

/**
 * Cài đặt DAO bảng users (tương đương MstUserDaoImpl).
 * Phần riêng của bảng chỉ gồm: tên bảng, khóa chính, whitelist cột và RowMapper.
 * Mọi logic SQL dùng chung nằm ở TableDaoBase.
 */
@Repository
public class UsersDaoImpl extends TableDaoBase<UsersEntity> implements UsersDao {

    private static final Set<String> INSERTABLE = Set.of(
            "email", "password_hash", "full_name", "phone", "role", "status");

    private static final Set<String> UPDATABLE = INSERTABLE;

    public UsersDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "users", "id", INSERTABLE, UPDATABLE, UsersDaoImpl::mapRow);
    }

    @Override
    protected Long getPrimaryKey(UsersEntity entity) {
        return entity.getId();
    }

    /** Map tường minh, không dùng BeanPropertyRowMapper (nó gọi setter -> làm bẩn changedValues). */
    private static UsersEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
        UsersEntity e = new UsersEntity();
        e.setId(rs.getLong("id"));
        e.setEmail(rs.getString("email"));
        e.setPasswordHash(rs.getString("password_hash"));
        e.setFullName(rs.getString("full_name"));
        e.setPhone(rs.getString("phone"));
        e.setRole(UserRole.valueOf(rs.getString("role")));
        e.setStatus(UserStatus.valueOf(rs.getString("status")));
        mapConventionColumns(rs, e);
        e.setTokenVersion(rs.getLong("token_version"));
        e.clearChanged();
        return e;
    }

    @Override
    public boolean revokeRefresh(Long id, long version) {
        return jdbc.update("""
                UPDATE users SET token_version=token_version+1, updated_at=now()
                WHERE id=:id AND token_version=:version AND NOT deleted_flag
                """, java.util.Map.of("id", id, "version", version)) == 1;
    }

    @Override
    public boolean emailTaken(String email, long exceptId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM users
                 WHERE lower(email)=:email AND id<>:exceptId AND NOT deleted_flag)
                """, java.util.Map.of("email", email, "exceptId", exceptId), Boolean.class));
    }
}
