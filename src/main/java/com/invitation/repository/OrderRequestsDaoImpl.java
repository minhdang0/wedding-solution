package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho order_requests. */
@Repository
public class OrderRequestsDaoImpl extends SchemaDaoBase<OrderRequestsEntity> implements OrderRequestsDao {
    public OrderRequestsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "order_requests", List.of("id"),
            Set.of("id","code","template_id","plan_id","groom_name","bride_name","wedding_date","ceremony_time","feast_time","venue","contact_name","phone","email","note","status","order_id","created_at","updated_at","deleted_flag","update_count","user_id","template_version_id","draft_data","requested_subdomain"),
            Set.of("code","template_id","plan_id","groom_name","bride_name","wedding_date","ceremony_time","feast_time","venue","contact_name","phone","email","note","status","order_id","user_id","template_version_id","draft_data","requested_subdomain"), Set.of("code","template_id","plan_id","groom_name","bride_name","wedding_date","ceremony_time","feast_time","venue","contact_name","phone","email","note","status","order_id","user_id","template_version_id","draft_data","requested_subdomain"),
            Set.of("draft_data"), Set.of(),
            "id", OrderRequestsDaoImpl::mapRow);
    }

    private static OrderRequestsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new OrderRequestsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setCode(rs.getString("code"));
        e.setTemplateId(rs.getObject("template_id", Long.class));
        e.setPlanId(rs.getObject("plan_id", Long.class));
        e.setGroomName(rs.getString("groom_name"));
        e.setBrideName(rs.getString("bride_name"));
        e.setWeddingDate(rs.getObject("wedding_date", LocalDate.class));
        e.setCeremonyTime(rs.getObject("ceremony_time", LocalTime.class));
        e.setFeastTime(rs.getObject("feast_time", LocalTime.class));
        e.setVenue(rs.getString("venue"));
        e.setContactName(rs.getString("contact_name"));
        e.setPhone(rs.getString("phone"));
        e.setEmail(rs.getString("email"));
        e.setNote(rs.getString("note"));
        e.setStatus(rs.getString("status"));
        e.setOrderId(rs.getObject("order_id", Long.class));
        e.setUserId(rs.getObject("user_id", Long.class));
        e.setTemplateVersionId(rs.getObject("template_version_id", Long.class));
        e.setDraftData(rs.getString("draft_data"));
        e.setRequestedSubdomain(rs.getString("requested_subdomain"));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public OrderRequestsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public OrderRequestsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(OrderRequestsEntity entity) throws DuplicateException { return insertRow(entity); }
    public OrderRequestsEntity update(OrderRequestsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
