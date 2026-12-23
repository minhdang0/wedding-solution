package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho order_cards. */
@Repository
public class OrderCardsDaoImpl extends SchemaDaoBase<OrderCardsEntity> implements OrderCardsDao {
    public OrderCardsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "order_cards", List.of("order_id","card_id"),
            Set.of("order_id","user_id","card_id","slot"),
            Set.of("order_id","user_id","card_id","slot"), Set.of(),
            Set.of(), Set.of(),
            null, OrderCardsDaoImpl::mapRow);
    }

    private static OrderCardsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new OrderCardsEntity();
        e.setOrderId(rs.getObject("order_id", Long.class));
        e.setUserId(rs.getObject("user_id", Long.class));
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setSlot(rs.getObject("slot", Short.class));
        e.clearChanged();
        return e;
    }
    public OrderCardsEntity findById(Long orderId, Long cardId) throws NotFoundException { return readKey(Map.of("order_id", orderId, "card_id", cardId)); }
    public OrderCardsEntity findByIdForUpdate(Long orderId, Long cardId) throws NotFoundException, LockFailureException {
        return findKey(Map.of("order_id", orderId, "card_id", cardId), true, null);
    }
    public void insert(OrderCardsEntity entity) throws DuplicateException { insertRow(entity); }
}
