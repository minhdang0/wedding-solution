package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO card_counters. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface CardCountersDao {
    CardCountersEntity findById(Long cardId) throws NotFoundException;
    CardCountersEntity findByIdForUpdate(Long cardId, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<CardCountersEntity> query(String whereClause, Map<String, ?> params);
    List<CardCountersEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    void insert(CardCountersEntity entity) throws DuplicateException;
    CardCountersEntity update(CardCountersEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long cardId, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
