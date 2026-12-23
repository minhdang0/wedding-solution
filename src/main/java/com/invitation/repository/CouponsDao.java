package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO coupons. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface CouponsDao {
    CouponsEntity findById(Long id) throws NotFoundException;
    CouponsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<CouponsEntity> query(String whereClause, Map<String, ?> params);
    List<CouponsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(CouponsEntity entity) throws DuplicateException;
    CouponsEntity update(CouponsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
