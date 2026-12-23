package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO order_requests. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface OrderRequestsDao {
    OrderRequestsEntity findById(Long id) throws NotFoundException;
    OrderRequestsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<OrderRequestsEntity> query(String whereClause, Map<String, ?> params);
    List<OrderRequestsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(OrderRequestsEntity entity) throws DuplicateException;
    OrderRequestsEntity update(OrderRequestsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
