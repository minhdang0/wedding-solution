package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho templates. */
@Repository
public class TemplatesDaoImpl extends SchemaDaoBase<TemplatesEntity> implements TemplatesDao {
    public TemplatesDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "templates", List.of("id"),
            Set.of("id","code","name","description","category","thumbnail_url","base_price","current_version_id","status","created_at","updated_at","deleted_flag","update_count","tagline","tags","colors","features","badge","view_count"),
            Set.of("code","name","description","category","thumbnail_url","base_price","current_version_id","status","tagline","tags","colors","features","badge","view_count"), Set.of("code","name","description","category","thumbnail_url","base_price","current_version_id","status","tagline","tags","colors","features","badge","view_count"),
            Set.of(), Set.of("tags","colors","features"),
            "id", TemplatesDaoImpl::mapRow);
    }

    private static TemplatesEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new TemplatesEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setCode(rs.getString("code"));
        e.setName(rs.getString("name"));
        e.setDescription(rs.getString("description"));
        e.setCategory(rs.getString("category"));
        e.setThumbnailUrl(rs.getString("thumbnail_url"));
        e.setBasePrice(rs.getBigDecimal("base_price"));
        e.setCurrentVersionId(rs.getObject("current_version_id", Long.class));
        e.setStatus(TemplateStatus.valueOf(rs.getString("status")));
        e.setTagline(rs.getString("tagline"));
        e.setTags(readTextArray(rs, "tags"));
        e.setColors(readTextArray(rs, "colors"));
        e.setFeatures(readTextArray(rs, "features"));
        e.setBadge(rs.getString("badge"));
        e.setViewCount(rs.getObject("view_count", Long.class));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public TemplatesEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public TemplatesEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(TemplatesEntity entity) throws DuplicateException { return insertRow(entity); }
    public TemplatesEntity update(TemplatesEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
