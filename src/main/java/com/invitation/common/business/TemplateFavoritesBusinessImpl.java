package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.TemplateFavoritesEntity;
import com.invitation.base.exception.LogicException;
import com.invitation.repository.TemplateFavoritesDao;
import com.invitation.base.annotation.Business;
import com.invitation.base.annotation.ReadOnlyTransaction;
import com.invitation.base.exception.NotFoundException;
import com.invitation.base.exception.LockFailureException;
import com.invitation.base.exception.DuplicateException;
import com.invitation.common.constant.MessageIdEnum;

/** Chuyển lỗi kỹ thuật DAO thành lỗi nghiệp vụ của mẫu yêu thích. */
@Business
public class TemplateFavoritesBusinessImpl implements TemplateFavoritesBusiness {
    private static final String ENTITY_NAME = "mẫu yêu thích";
    private final TemplateFavoritesDao dao;

    public TemplateFavoritesBusinessImpl(TemplateFavoritesDao dao) {
        this.dao = dao;
    }

    @Override
    @ReadOnlyTransaction
    public TemplateFavoritesEntity getById(Long userId, Long templateId) throws LogicException {
        try {
            return dao.findById(userId, templateId);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        }
    }

    @Override
    public TemplateFavoritesEntity getLock(Long userId, Long templateId) throws LogicException {
        try {
            return dao.findByIdForUpdate(userId, templateId);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        }
    }

    @Override
    @ReadOnlyTransaction
    public List<TemplateFavoritesEntity> query(String whereClause, Map<String, ?> params) {
        return dao.query(whereClause, params);
    }

    @Override
    @ReadOnlyTransaction
    public List<TemplateFavoritesEntity> query(String whereClause, String orderBy, Map<String, ?> params) {
        return dao.query(whereClause, orderBy, params);
    }

    @Override
    @ReadOnlyTransaction
    public long count(String whereClause, Map<String, ?> params) {
        return dao.count(whereClause, params);
    }

    @Override
    public void insert(TemplateFavoritesEntity entity) throws LogicException {
        try {
            dao.insert(entity);
        } catch (DuplicateException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_DUPLICATE, e, ENTITY_NAME);
        }
    }

    @Override
    public void remove(Long userId, Long templateId) throws LogicException {
        try {
            dao.remove(userId, templateId);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        }
    }
}
