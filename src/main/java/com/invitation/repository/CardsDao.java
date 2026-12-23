package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO cards. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface CardsDao {
    CardsEntity findById(Long id) throws NotFoundException;
    CardsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<CardsEntity> query(String whereClause, Map<String, ?> params);
    List<CardsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(CardsEntity entity) throws DuplicateException;
    CardsEntity update(CardsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
