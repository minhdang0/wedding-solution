package com.invitation.common.business;
import com.invitation.base.exception.LockFailureException;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.invitation.base.annotation.Business;
import com.invitation.base.exception.DuplicateException;
import com.invitation.base.exception.LogicException;
import com.invitation.base.exception.NotFoundException;
import com.invitation.common.constant.MessageIdEnum;
import com.invitation.common.constant.UserRole;
import com.invitation.common.constant.UserStatus;
import com.invitation.common.sql.UserBusinessSQLCreator;
import com.invitation.repository.UsersDao;
import com.invitation.repository.UsersEntity;

/**
 * Cài đặt nghiệp vụ người dùng.
 * Bắt exception kỹ thuật của DAO, đổi thành LogicException có mã message.
 */
@Business
public class UserBusinessImpl implements UserBusiness {

    private static final String ENTITY_NAME = "người dùng";

    private final UserBusinessSQLCreator sqlCreator = new UserBusinessSQLCreator();

    private final UsersDao usersDao;

    public UserBusinessImpl(UsersDao usersDao) {
        this.usersDao = usersDao;
    }

    @Override
    public UsersEntity getUserById(Long userId) throws LogicException {
        try {
            return usersDao.findById(userId);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        }
    }

    @Override
    public UsersEntity findUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        List<UsersEntity> list = usersDao.query(sqlCreator.byEmailWhere(), Map.of("email", email.trim()));
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public Long registerUser(String email, String passwordHash, String fullName, String phone) throws LogicException {
        return createUser(email, passwordHash, fullName, phone, UserRole.USER);
    }

    @Override
    public Long createUser(String email, String passwordHash, String fullName, String phone, UserRole role)
            throws LogicException {
        String normalized = email.trim().toLowerCase(Locale.ROOT);

        // Kiểm tra trước để báo lỗi thân thiện; unique index vẫn là chốt chặn cuối khi 2 request đồng thời.
        if (usersDao.emailTaken(normalized, 0)) {
            throw new LogicException(MessageIdEnum.ERROR_EMAIL_ALREADY_USED, normalized);
        }

        UsersEntity entity = new UsersEntity();
        entity.setEmail(normalized);
        entity.setPasswordHash(passwordHash);
        entity.setFullName(fullName);
        entity.setPhone(phone);
        entity.setRole(role);
        entity.setStatus(UserStatus.ACTIVE);

        try {
            return usersDao.insert(entity);
        } catch (DuplicateException e) {
            throw new LogicException(MessageIdEnum.ERROR_EMAIL_ALREADY_USED, e, normalized);
        }
    }

    @Override
    public UsersEntity refreshUser(Long id, long version) throws LogicException {
        try {
            UsersEntity user = usersDao.findById(id);
            if (user.getTokenVersion() != version) {
                throw new LogicException(MessageIdEnum.ERROR_INVALID_REFRESH_TOKEN);
            }
            if (user.getStatus() != UserStatus.ACTIVE) {
                throw new LogicException(MessageIdEnum.ERROR_USER_LOCKED);
            }
            return user;
        } catch (NotFoundException ex) {
            throw new LogicException(MessageIdEnum.ERROR_INVALID_REFRESH_TOKEN, ex);
        }
    }

    @Override
    public void revoke(Long id, long version) throws LogicException {
        if (!usersDao.revokeRefresh(id, version)) {
            throw new LogicException(MessageIdEnum.ERROR_INVALID_REFRESH_TOKEN);
        }
    }

    private UsersEntity lock(Long id, int count) throws LogicException {
        try {
            return usersDao.findByIdForUpdate(id, count);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        }
    }

    private UsersEntity save(UsersEntity user, boolean invalidate) throws LogicException {
        try {
            usersDao.update(user);
            if (invalidate) revoke(user.getId(), user.getTokenVersion());
            return getUserById(user.getId());
        } catch (DuplicateException e) {
            throw new LogicException(MessageIdEnum.ERROR_EMAIL_ALREADY_USED, e, user.getEmail());
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        }
    }

    @Override
    public UsersEntity edit(Long id, int count, String email, String hash, String name, String phone)
            throws LogicException {
        var user = lock(id, count);
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        boolean changed = !normalized.equals(user.getEmail());
        if (changed && usersDao.emailTaken(normalized, id)) {
            throw new LogicException(MessageIdEnum.ERROR_EMAIL_ALREADY_USED, normalized);
        }
        user.setEmail(normalized);
        user.setFullName(name.trim());
        user.setPhone(phone);
        if (hash != null) user.setPasswordHash(hash);
        return save(user, changed || hash != null);
    }

    @Override
    public UsersEntity access(Long operator, Long id, int count, UserRole role, UserStatus status)
            throws LogicException {
        if (operator.equals(id) && (role != UserRole.ADMIN || status != UserStatus.ACTIVE)) {
            throw new LogicException(MessageIdEnum.ERROR_CANNOT_OPERATE_SELF);
        }
        var user = lock(id, count);
        user.setRole(role);
        user.setStatus(status);
        return save(user, true);
    }

    @Override
    public void delete(Long operator, Long id, int count) throws LogicException {
        if (operator.equals(id)) throw new LogicException(MessageIdEnum.ERROR_CANNOT_OPERATE_SELF);
        try {
            usersDao.deleteLogical(id, count);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        }
    }

    @Override
    public void changePassword(Long id, int count, String hash) throws LogicException {
        var user = lock(id, count);
        user.setPasswordHash(hash);
        save(user, true);
    }
}
