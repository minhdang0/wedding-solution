package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho plans. */
@Repository
public class PlansDaoImpl extends SchemaDaoBase<PlansEntity> implements PlansDao {
    public PlansDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "plans", List.of("id"),
            Set.of("id","code","name","price","duration_days","features","status","created_at","updated_at","deleted_flag","update_count","card_limit"),
            Set.of("code","name","price","duration_days","features","status","card_limit"), Set.of("code","name","price","duration_days","features","status","card_limit"),
            Set.of("features"), Set.of(),
            "id", PlansDaoImpl::mapRow);
    }

    private static PlansEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new PlansEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setCode(rs.getString("code"));
        e.setName(rs.getString("name"));
        e.setPrice(rs.getBigDecimal("price"));
        e.setDurationDays(rs.getObject("duration_days", Integer.class));
        e.setFeatures(rs.getString("features"));
        e.setStatus(rs.getString("status"));
        e.setCardLimit(rs.getObject("card_limit", Short.class));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public PlansEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public PlansEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(PlansEntity entity) throws DuplicateException { return insertRow(entity); }
    public PlansEntity update(PlansEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
