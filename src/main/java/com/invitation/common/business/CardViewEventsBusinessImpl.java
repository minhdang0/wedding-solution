package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.CardViewEventsEntity;
import com.invitation.base.exception.LogicException;
import com.invitation.repository.CardViewEventsDao;
import com.invitation.base.annotation.Business;
import com.invitation.base.annotation.ReadOnlyTransaction;
import com.invitation.base.exception.NotFoundException;
import com.invitation.base.exception.LockFailureException;
import com.invitation.base.exception.DuplicateException;
import com.invitation.common.constant.MessageIdEnum;

/** Chuyển lỗi kỹ thuật DAO thành lỗi nghiệp vụ của lượt xem. */
@Business
public class CardViewEventsBusinessImpl implements CardViewEventsBusiness {
    private static final String ENTITY_NAME = "lượt xem";
    private final CardViewEventsDao dao;

    public CardViewEventsBusinessImpl(CardViewEventsDao dao) {
        this.dao = dao;
    }

    @Override
    @ReadOnlyTransaction
    public CardViewEventsEntity getById(Long id) throws LogicException {
        try {
            return dao.findById(id);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        }
    }

    @Override
    public CardViewEventsEntity getLock(Long id) throws LogicException {
        try {
            return dao.findByIdForUpdate(id);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        }
    }

    @Override
    @ReadOnlyTransaction
    public List<CardViewEventsEntity> query(String whereClause, Map<String, ?> params) {
        return dao.query(whereClause, params);
    }

    @Override
    @ReadOnlyTransaction
    public List<CardViewEventsEntity> query(String whereClause, String orderBy, Map<String, ?> params) {
        return dao.query(whereClause, orderBy, params);
    }

    @Override
    @ReadOnlyTransaction
    public long count(String whereClause, Map<String, ?> params) {
        return dao.count(whereClause, params);
    }

    @Override
    public Long insert(CardViewEventsEntity entity) throws LogicException {
        try {
            return dao.insert(entity);
        } catch (DuplicateException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_DUPLICATE, e, ENTITY_NAME);
        }
    }
}
