package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.CardPublicationsEntity;
import com.invitation.base.exception.LogicException;
import com.invitation.repository.CardPublicationsDao;
import com.invitation.base.annotation.Business;
import com.invitation.base.annotation.ReadOnlyTransaction;
import com.invitation.base.exception.NotFoundException;
import com.invitation.base.exception.LockFailureException;
import com.invitation.base.exception.DuplicateException;
import com.invitation.common.constant.MessageIdEnum;

/** Chuyển lỗi kỹ thuật DAO thành lỗi nghiệp vụ của bản xuất bản. */
@Business
public class CardPublicationsBusinessImpl implements CardPublicationsBusiness {
    private static final String ENTITY_NAME = "bản xuất bản";
    private final CardPublicationsDao dao;

    public CardPublicationsBusinessImpl(CardPublicationsDao dao) {
        this.dao = dao;
    }

    @Override
    @ReadOnlyTransaction
    public CardPublicationsEntity getById(Long id) throws LogicException {
        try {
            return dao.findById(id);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        }
    }

    @Override
    public CardPublicationsEntity getLock(Long id) throws LogicException {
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
    public List<CardPublicationsEntity> query(String whereClause, Map<String, ?> params) {
        return dao.query(whereClause, params);
    }

    @Override
    @ReadOnlyTransaction
    public List<CardPublicationsEntity> query(String whereClause, String orderBy, Map<String, ?> params) {
        return dao.query(whereClause, orderBy, params);
    }

    @Override
    @ReadOnlyTransaction
    public long count(String whereClause, Map<String, ?> params) {
        return dao.count(whereClause, params);
    }

    @Override
    public Long insert(CardPublicationsEntity entity) throws LogicException {
        try {
            return dao.insert(entity);
        } catch (DuplicateException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_DUPLICATE, e, ENTITY_NAME);
        }
    }

    @Override
    public CardPublicationsEntity save(CardPublicationsEntity entity) throws LogicException {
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
}
