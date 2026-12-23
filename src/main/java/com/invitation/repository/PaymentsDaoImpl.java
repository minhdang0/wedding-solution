package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho payments. */
@Repository
public class PaymentsDaoImpl extends SchemaDaoBase<PaymentsEntity> implements PaymentsDao {
    public PaymentsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "payments", List.of("id"),
            Set.of("id","order_id","attempt_no","payment_ref","provider","provider_txn_id","amount","status","processed_at","raw_payload","created_at","updated_at","update_count"),
            Set.of("order_id","attempt_no","payment_ref","provider","provider_txn_id","amount","status","processed_at","raw_payload"), Set.of("order_id","attempt_no","payment_ref","provider","provider_txn_id","amount","status","processed_at","raw_payload"),
            Set.of("raw_payload"), Set.of(),
            "id", PaymentsDaoImpl::mapRow);
    }

    private static PaymentsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new PaymentsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setOrderId(rs.getObject("order_id", Long.class));
        e.setAttemptNo(rs.getObject("attempt_no", Integer.class));
        e.setPaymentRef(rs.getString("payment_ref"));
        e.setProvider(rs.getString("provider"));
        e.setProviderTxnId(rs.getString("provider_txn_id"));
        e.setAmount(rs.getBigDecimal("amount"));
        e.setStatus(rs.getString("status"));
        e.setProcessedAt(rs.getObject("processed_at", OffsetDateTime.class));
        e.setRawPayload(rs.getString("raw_payload"));
        e.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        e.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        e.setUpdateCount(rs.getObject("update_count", Integer.class));
        e.clearChanged();
        return e;
    }
    public PaymentsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public PaymentsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(PaymentsEntity entity) throws DuplicateException { return insertRow(entity); }
    public PaymentsEntity update(PaymentsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
        updateRow(entity, Map.of("id", entity.getId()), entity.getUpdateCount());
        var saved = readKey(Map.of("id", entity.getId()));
        entity.setUpdateCount(saved.getUpdateCount());
        entity.setUpdatedAt(saved.getUpdatedAt());
        return saved;
    }
}
