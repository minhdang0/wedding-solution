package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho media_assets. */
@Repository
public class MediaAssetsDaoImpl extends SchemaDaoBase<MediaAssetsEntity> implements MediaAssetsDao {
    public MediaAssetsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "media_assets", List.of("id"),
            Set.of("id","owner_id","card_id","storage_key","public_url","original_name","mime_type","size_bytes","width","height","created_at","updated_at","deleted_flag","update_count"),
            Set.of("owner_id","card_id","storage_key","public_url","original_name","mime_type","size_bytes","width","height"), Set.of("owner_id","card_id","storage_key","public_url","original_name","mime_type","size_bytes","width","height"),
            Set.of(), Set.of(),
            "id", MediaAssetsDaoImpl::mapRow);
    }

    private static MediaAssetsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new MediaAssetsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setOwnerId(rs.getObject("owner_id", Long.class));
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setStorageKey(rs.getString("storage_key"));
        e.setPublicUrl(rs.getString("public_url"));
        e.setOriginalName(rs.getString("original_name"));
        e.setMimeType(rs.getString("mime_type"));
        e.setSizeBytes(rs.getObject("size_bytes", Long.class));
        e.setWidth(rs.getObject("width", Integer.class));
        e.setHeight(rs.getObject("height", Integer.class));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public MediaAssetsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public MediaAssetsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(MediaAssetsEntity entity) throws DuplicateException { return insertRow(entity); }
    public MediaAssetsEntity update(MediaAssetsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
