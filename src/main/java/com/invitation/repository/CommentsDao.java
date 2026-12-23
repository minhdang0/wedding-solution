package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO comments. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface CommentsDao {
    CommentsEntity findById(Long id) throws NotFoundException;
    CommentsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<CommentsEntity> query(String whereClause, Map<String, ?> params);
    List<CommentsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(CommentsEntity entity) throws DuplicateException;
    CommentsEntity update(CommentsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
