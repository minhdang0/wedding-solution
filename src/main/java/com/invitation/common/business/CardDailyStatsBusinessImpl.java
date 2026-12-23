package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.CardDailyStatsEntity;
import com.invitation.base.exception.LogicException;
import com.invitation.repository.CardDailyStatsDao;
import com.invitation.base.annotation.Business;
import com.invitation.base.annotation.ReadOnlyTransaction;
import com.invitation.base.exception.NotFoundException;
import com.invitation.base.exception.LockFailureException;
import com.invitation.base.exception.DuplicateException;
import com.invitation.common.constant.MessageIdEnum;

/** Chuyển lỗi kỹ thuật DAO thành lỗi nghiệp vụ của thống kê ngày. */
@Business
public class CardDailyStatsBusinessImpl implements CardDailyStatsBusiness {
    private static final String ENTITY_NAME = "thống kê ngày";
    private final CardDailyStatsDao dao;

    public CardDailyStatsBusinessImpl(CardDailyStatsDao dao) {
        this.dao = dao;
    }

    @Override
    @ReadOnlyTransaction
    public CardDailyStatsEntity getById(Long cardId, LocalDate statDate) throws LogicException {
        try {
            return dao.findById(cardId, statDate);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        }
    }

    @Override
    public CardDailyStatsEntity getLock(Long cardId, LocalDate statDate, int expectedUpdateCount) throws LogicException {
        try {
            return dao.findByIdForUpdate(cardId, statDate, expectedUpdateCount);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        }
    }

    @Override
    @ReadOnlyTransaction
    public List<CardDailyStatsEntity> query(String whereClause, Map<String, ?> params) {
        return dao.query(whereClause, params);
    }

    @Override
    @ReadOnlyTransaction
    public List<CardDailyStatsEntity> query(String whereClause, String orderBy, Map<String, ?> params) {
        return dao.query(whereClause, orderBy, params);
    }

    @Override
    @ReadOnlyTransaction
    public long count(String whereClause, Map<String, ?> params) {
        return dao.count(whereClause, params);
    }

    @Override
    public void insert(CardDailyStatsEntity entity) throws LogicException {
        try {
            dao.insert(entity);
        } catch (DuplicateException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_DUPLICATE, e, ENTITY_NAME);
        }
    }

    @Override
    public CardDailyStatsEntity save(CardDailyStatsEntity entity) throws LogicException {
        try {
            return dao.update(entity);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        } catch (DuplicateException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_DUPLICATE, e, ENTITY_NAME);
        }
    }

    @Override
    public void deleteLogical(Long cardId, LocalDate statDate, int expectedUpdateCount) throws LogicException {
        try {
            dao.deleteLogical(cardId, statDate, expectedUpdateCount);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        }
    }
}
