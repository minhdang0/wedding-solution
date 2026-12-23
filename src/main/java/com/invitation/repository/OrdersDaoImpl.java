package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho orders. */
@Repository
public class OrdersDaoImpl extends SchemaDaoBase<OrdersEntity> implements OrdersDao {
    public OrdersDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "orders", List.of("id"),
            Set.of("id","order_code","user_id","card_id","plan_id","amount","discount","coupon_id","coupon_code","status","paid_at","created_at","updated_at","update_count"),
            Set.of("order_code","user_id","card_id","plan_id","amount","discount","coupon_id","coupon_code","status","paid_at"), Set.of("order_code","user_id","card_id","plan_id","amount","discount","coupon_id","coupon_code","status","paid_at"),
            Set.of(), Set.of(),
            "id", OrdersDaoImpl::mapRow);
    }

    private static OrdersEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new OrdersEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setOrderCode(rs.getString("order_code"));
        e.setUserId(rs.getObject("user_id", Long.class));
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setPlanId(rs.getObject("plan_id", Long.class));
        e.setAmount(rs.getBigDecimal("amount"));
        e.setDiscount(rs.getBigDecimal("discount"));
        e.setCouponId(rs.getObject("coupon_id", Long.class));
        e.setCouponCode(rs.getString("coupon_code"));
        e.setStatus(rs.getString("status"));
        e.setPaidAt(rs.getObject("paid_at", OffsetDateTime.class));
        e.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        e.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        e.setUpdateCount(rs.getObject("update_count", Integer.class));
        e.clearChanged();
        return e;
    }
    public OrdersEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public OrdersEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(OrdersEntity entity) throws DuplicateException { return insertRow(entity); }
    public OrdersEntity update(OrdersEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
        updateRow(entity, Map.of("id", entity.getId()), entity.getUpdateCount());
        var saved = readKey(Map.of("id", entity.getId()));
        entity.setUpdateCount(saved.getUpdateCount());
        entity.setUpdatedAt(saved.getUpdatedAt());
        return saved;
    }
}
