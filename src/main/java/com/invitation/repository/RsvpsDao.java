package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO rsvps. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface RsvpsDao {
    RsvpsEntity findById(Long id) throws NotFoundException;
    RsvpsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<RsvpsEntity> query(String whereClause, Map<String, ?> params);
    List<RsvpsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(RsvpsEntity entity) throws DuplicateException;
    RsvpsEntity update(RsvpsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
