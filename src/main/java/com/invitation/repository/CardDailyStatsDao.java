package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO card_daily_stats. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface CardDailyStatsDao {
    CardDailyStatsEntity findById(Long cardId, LocalDate statDate) throws NotFoundException;
    CardDailyStatsEntity findByIdForUpdate(Long cardId, LocalDate statDate, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<CardDailyStatsEntity> query(String whereClause, Map<String, ?> params);
    List<CardDailyStatsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    void insert(CardDailyStatsEntity entity) throws DuplicateException;
    CardDailyStatsEntity update(CardDailyStatsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long cardId, LocalDate statDate, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
