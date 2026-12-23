package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho template_files. */
@Repository
public class TemplateFilesDaoImpl extends SchemaDaoBase<TemplateFilesEntity> implements TemplateFilesDao {
    public TemplateFilesDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "template_files", List.of("id"),
            Set.of("id","version_id","path","storage_key","file_type","mime_type","size_bytes","checksum","created_at","updated_at","deleted_flag","update_count"),
            Set.of("version_id","path","storage_key","file_type","mime_type","size_bytes","checksum"), Set.of("version_id","path","storage_key","file_type","mime_type","size_bytes","checksum"),
            Set.of(), Set.of(),
            "id", TemplateFilesDaoImpl::mapRow);
    }

    private static TemplateFilesEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new TemplateFilesEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setVersionId(rs.getObject("version_id", Long.class));
        e.setPath(rs.getString("path"));
        e.setStorageKey(rs.getString("storage_key"));
        e.setFileType(rs.getString("file_type"));
        e.setMimeType(rs.getString("mime_type"));
        e.setSizeBytes(rs.getObject("size_bytes", Long.class));
        e.setChecksum(rs.getString("checksum"));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public TemplateFilesEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public TemplateFilesEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(TemplateFilesEntity entity) throws DuplicateException { return insertRow(entity); }
    public TemplateFilesEntity update(TemplateFilesEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
