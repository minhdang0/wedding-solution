package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.OrderCardsEntity;
import com.invitation.base.exception.LogicException;
import com.invitation.repository.OrderCardsDao;
import com.invitation.base.annotation.Business;
import com.invitation.base.annotation.ReadOnlyTransaction;
import com.invitation.base.exception.NotFoundException;
import com.invitation.base.exception.LockFailureException;
import com.invitation.base.exception.DuplicateException;
import com.invitation.common.constant.MessageIdEnum;

/** Chuyển lỗi kỹ thuật DAO thành lỗi nghiệp vụ của thiệp trong đơn hàng. */
@Business
public class OrderCardsBusinessImpl implements OrderCardsBusiness {
    private static final String ENTITY_NAME = "thiệp trong đơn hàng";
    private final OrderCardsDao dao;

    public OrderCardsBusinessImpl(OrderCardsDao dao) {
        this.dao = dao;
    }

    @Override
    @ReadOnlyTransaction
    public OrderCardsEntity getById(Long orderId, Long cardId) throws LogicException {
        try {
            return dao.findById(orderId, cardId);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        }
    }

    @Override
    public OrderCardsEntity getLock(Long orderId, Long cardId) throws LogicException {
        try {
            return dao.findByIdForUpdate(orderId, cardId);
        } catch (NotFoundException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_NOT_FOUND, e, ENTITY_NAME);
        } catch (LockFailureException e) {
            throw new LogicException(MessageIdEnum.ERROR_STALE, e);
        }
    }

    @Override
    @ReadOnlyTransaction
    public List<OrderCardsEntity> query(String whereClause, Map<String, ?> params) {
        return dao.query(whereClause, params);
    }

    @Override
    @ReadOnlyTransaction
    public List<OrderCardsEntity> query(String whereClause, String orderBy, Map<String, ?> params) {
        return dao.query(whereClause, orderBy, params);
    }

    @Override
    @ReadOnlyTransaction
    public long count(String whereClause, Map<String, ?> params) {
        return dao.count(whereClause, params);
    }

    @Override
    public void insert(OrderCardsEntity entity) throws LogicException {
        try {
            dao.insert(entity);
        } catch (DuplicateException e) {
            throw new LogicException(MessageIdEnum.ERROR_DB_DUPLICATE, e, ENTITY_NAME);
        }
    }
}
