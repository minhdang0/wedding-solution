package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO payments. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface PaymentsDao {
    PaymentsEntity findById(Long id) throws NotFoundException;
    PaymentsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<PaymentsEntity> query(String whereClause, Map<String, ?> params);
    List<PaymentsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(PaymentsEntity entity) throws DuplicateException;
    PaymentsEntity update(PaymentsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
}
