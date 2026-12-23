package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO deployments. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface DeploymentsDao {
    DeploymentsEntity findById(Long id) throws NotFoundException;
    DeploymentsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<DeploymentsEntity> query(String whereClause, Map<String, ?> params);
    List<DeploymentsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(DeploymentsEntity entity) throws DuplicateException;
    DeploymentsEntity update(DeploymentsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
