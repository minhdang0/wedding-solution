package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho deployments. */
@Repository
public class DeploymentsDaoImpl extends SchemaDaoBase<DeploymentsEntity> implements DeploymentsDao {
    public DeploymentsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "deployments", List.of("id"),
            Set.of("id","card_id","order_id","url","status","deployed_at","expires_at","suspended_reason","updated_at","deleted_flag","update_count"),
            Set.of("card_id","order_id","url","status","deployed_at","expires_at","suspended_reason"), Set.of("card_id","order_id","url","status","deployed_at","expires_at","suspended_reason"),
            Set.of(), Set.of(),
            "id", DeploymentsDaoImpl::mapRow);
    }

    private static DeploymentsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new DeploymentsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setOrderId(rs.getObject("order_id", Long.class));
        e.setUrl(rs.getString("url"));
        e.setStatus(rs.getString("status"));
        e.setDeployedAt(rs.getObject("deployed_at", OffsetDateTime.class));
        e.setExpiresAt(rs.getObject("expires_at", OffsetDateTime.class));
        e.setSuspendedReason(rs.getString("suspended_reason"));
        e.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        e.setDeletedFlag(rs.getObject("deleted_flag", Boolean.class));
        e.setUpdateCount(rs.getObject("update_count", Integer.class));
        e.clearChanged();
        return e;
    }
    public DeploymentsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public DeploymentsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(DeploymentsEntity entity) throws DuplicateException { return insertRow(entity); }
    public DeploymentsEntity update(DeploymentsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
