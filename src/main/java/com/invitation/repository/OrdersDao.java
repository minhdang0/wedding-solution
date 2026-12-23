package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO orders. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface OrdersDao {
    OrdersEntity findById(Long id) throws NotFoundException;
    OrdersEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<OrdersEntity> query(String whereClause, Map<String, ?> params);
    List<OrdersEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(OrdersEntity entity) throws DuplicateException;
    OrdersEntity update(OrdersEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
}
