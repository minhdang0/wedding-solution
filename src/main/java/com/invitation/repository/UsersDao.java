package com.invitation.repository;
import com.invitation.base.exception.LockFailureException;

import java.util.List;
import java.util.Map;

import com.invitation.base.exception.DuplicateException;
import com.invitation.base.exception.NotFoundException;

/** DAO bảng users. Mọi phương thức đọc đều bỏ qua bản ghi đã xóa mềm. */
public interface UsersDao {

    UsersEntity findById(Long id) throws NotFoundException;

    List<UsersEntity> query(String whereClause, Map<String, ?> params);

    Long insert(UsersEntity entity) throws DuplicateException;

    boolean revokeRefresh(Long id, long version);
    UsersEntity findByIdForUpdate(Long id, int count) throws NotFoundException, LockFailureException;
    void update(UsersEntity user) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int count) throws NotFoundException, LockFailureException;

    boolean emailTaken(String email, long exceptId);
}
