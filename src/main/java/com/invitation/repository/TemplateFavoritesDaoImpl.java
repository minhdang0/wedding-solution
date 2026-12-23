package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho template_favorites. */
@Repository
public class TemplateFavoritesDaoImpl extends SchemaDaoBase<TemplateFavoritesEntity> implements TemplateFavoritesDao {
    public TemplateFavoritesDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "template_favorites", List.of("user_id","template_id"),
            Set.of("user_id","template_id","created_at"),
            Set.of("user_id","template_id"), Set.of(),
            Set.of(), Set.of(),
            null, TemplateFavoritesDaoImpl::mapRow);
    }

    private static TemplateFavoritesEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new TemplateFavoritesEntity();
        e.setUserId(rs.getObject("user_id", Long.class));
        e.setTemplateId(rs.getObject("template_id", Long.class));
        e.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        e.clearChanged();
        return e;
    }
    public TemplateFavoritesEntity findById(Long userId, Long templateId) throws NotFoundException { return readKey(Map.of("user_id", userId, "template_id", templateId)); }
    public TemplateFavoritesEntity findByIdForUpdate(Long userId, Long templateId) throws NotFoundException, LockFailureException {
        return findKey(Map.of("user_id", userId, "template_id", templateId), true, null);
    }
    public void insert(TemplateFavoritesEntity entity) throws DuplicateException { insertRow(entity); }
    public void remove(Long userId, Long templateId) throws NotFoundException { removeKey(Map.of("user_id", userId, "template_id", templateId)); }
}
