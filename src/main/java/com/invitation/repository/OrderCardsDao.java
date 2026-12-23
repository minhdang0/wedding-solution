package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO order_cards. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface OrderCardsDao {
    OrderCardsEntity findById(Long orderId, Long cardId) throws NotFoundException;
    OrderCardsEntity findByIdForUpdate(Long orderId, Long cardId) throws NotFoundException, LockFailureException;
    List<OrderCardsEntity> query(String whereClause, Map<String, ?> params);
    List<OrderCardsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    void insert(OrderCardsEntity entity) throws DuplicateException;
}
