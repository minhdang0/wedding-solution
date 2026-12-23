package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.MediaAssetsEntity;
import com.invitation.base.exception.LogicException;
import com.invitation.repository.MediaAssetsDao;
import com.invitation.base.annotation.Business;
import com.invitation.base.annotation.ReadOnlyTransaction;
import com.invitation.base.exception.NotFoundException;
import com.invitation.base.exception.LockFailureException;
import com.invitation.base.exception.DuplicateException;
import com.invitation.common.constant.MessageIdEnum;

/** Chuyển lỗi kỹ thuật DAO thành lỗi nghiệp vụ của tài nguyên. */
@Business
public class MediaAssetsBusinessImpl implements MediaAssetsBusiness {
    private static final String ENTITY_NAME = "tài nguyên";
    private final MediaAssetsDao dao;

    public MediaAssetsBusinessImpl(MediaAssetsDao dao) {
        this.dao = dao;
    }

    @Override
    @ReadOnlyTransaction
    public MediaAssetsEntity getById(Long id) throws LogicException {
        try {
            return dao.findById(id);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        }
    }

    @Override
    public MediaAssetsEntity getLock(Long id, int expectedUpdateCount) throws LogicException {
        try {
            return dao.findByIdForUpdate(id, expectedUpdateCount);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        }
    }

    @Override
    @ReadOnlyTransaction
    public List<MediaAssetsEntity> query(String whereClause, Map<String, ?> params) {
        return dao.query(whereClause, params);
    }

    @Override
    @ReadOnlyTransaction
    public List<MediaAssetsEntity> query(String whereClause, String orderBy, Map<String, ?> params) {
        return dao.query(whereClause, orderBy, params);
    }

    @Override
    @ReadOnlyTransaction
    public long count(String whereClause, Map<String, ?> params) {
        return dao.count(whereClause, params);
    }

    @Override
    public Long insert(MediaAssetsEntity entity) throws LogicException {
        try {
            return dao.insert(entity);
        } catch (DuplicateException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_DUPLICATE, e, ENTITY_NAME);
        }
    }

    @Override
    public MediaAssetsEntity save(MediaAssetsEntity entity) throws LogicException {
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
    public void deleteLogical(Long id, int expectedUpdateCount) throws LogicException {
        try {
            dao.deleteLogical(id, expectedUpdateCount);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        }
    }
}
