package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO plans. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface PlansDao {
    PlansEntity findById(Long id) throws NotFoundException;
    PlansEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<PlansEntity> query(String whereClause, Map<String, ?> params);
    List<PlansEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(PlansEntity entity) throws DuplicateException;
    PlansEntity update(PlansEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
