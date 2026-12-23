package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho cards. */
@Repository
public class CardsDaoImpl extends SchemaDaoBase<CardsEntity> implements CardsDao {
    public CardsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "cards", List.of("id"),
            Set.of("id","public_id","owner_id","template_id","template_version_id","title","subdomain","wedding_data","status","published_at","created_at","updated_at","deleted_flag","update_count"),
            Set.of("public_id","owner_id","template_id","template_version_id","title","subdomain","wedding_data","status","published_at"), Set.of("public_id","owner_id","template_id","template_version_id","title","subdomain","wedding_data","status","published_at"),
            Set.of("wedding_data"), Set.of(),
            "id", CardsDaoImpl::mapRow);
    }

    private static CardsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new CardsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setPublicId(rs.getObject("public_id", UUID.class));
        e.setOwnerId(rs.getObject("owner_id", Long.class));
        e.setTemplateId(rs.getObject("template_id", Long.class));
        e.setTemplateVersionId(rs.getObject("template_version_id", Long.class));
        e.setTitle(rs.getString("title"));
        e.setSubdomain(rs.getString("subdomain"));
        e.setWeddingData(rs.getString("wedding_data"));
        e.setStatus(rs.getString("status"));
        e.setPublishedAt(rs.getObject("published_at", OffsetDateTime.class));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public CardsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public CardsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(CardsEntity entity) throws DuplicateException { return insertRow(entity); }
    public CardsEntity update(CardsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
