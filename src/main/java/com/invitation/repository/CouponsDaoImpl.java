package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho coupons. */
@Repository
public class CouponsDaoImpl extends SchemaDaoBase<CouponsEntity> implements CouponsDao {
    public CouponsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "coupons", List.of("id"),
            Set.of("id","code","discount_type","value","max_uses","used_count","valid_from","valid_to","status","created_at","updated_at","deleted_flag","update_count"),
            Set.of("code","discount_type","value","max_uses","used_count","valid_from","valid_to","status"), Set.of("code","discount_type","value","max_uses","used_count","valid_from","valid_to","status"),
            Set.of(), Set.of(),
            "id", CouponsDaoImpl::mapRow);
    }

    private static CouponsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new CouponsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setCode(rs.getString("code"));
        e.setDiscountType(rs.getString("discount_type"));
        e.setValue(rs.getBigDecimal("value"));
        e.setMaxUses(rs.getObject("max_uses", Integer.class));
        e.setUsedCount(rs.getObject("used_count", Integer.class));
        e.setValidFrom(rs.getObject("valid_from", OffsetDateTime.class));
        e.setValidTo(rs.getObject("valid_to", OffsetDateTime.class));
        e.setStatus(rs.getString("status"));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public CouponsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public CouponsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(CouponsEntity entity) throws DuplicateException { return insertRow(entity); }
    public CouponsEntity update(CouponsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
        updateRow(entity, Map.of("id", entity.getId()), entity.getUpdateCount());
        var saved = readKey(Map.of("id", entity.getId()));
        entity.setUpdateCount(saved.getUpdateCount());
        entity.setUpdatedAt(saved.getUpdatedAt());
        return saved;
    }
    public void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        deleteKey(Map.of("id", id), expectedUpdateCount);
    }
}
