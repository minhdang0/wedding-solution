package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho template_versions. */
@Repository
public class TemplateVersionsDaoImpl extends SchemaDaoBase<TemplateVersionsEntity> implements TemplateVersionsDao {
    public TemplateVersionsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "template_versions", List.of("id"),
            Set.of("id","template_id","version_no","version_label","storage_prefix","public_base_url","entry_file","manifest","data_schema","default_data","demo_comments","mock_prefix","source_zip_key","checksum","file_count","total_size_bytes","status","error_message","created_by","created_at","updated_at","deleted_flag","update_count"),
            Set.of("template_id","version_no","version_label","storage_prefix","public_base_url","entry_file","manifest","data_schema","default_data","demo_comments","mock_prefix","source_zip_key","checksum","file_count","total_size_bytes","status","error_message","created_by"), Set.of("template_id","version_no","version_label","storage_prefix","public_base_url","entry_file","manifest","data_schema","default_data","demo_comments","mock_prefix","source_zip_key","checksum","file_count","total_size_bytes","status","error_message","created_by"),
            Set.of("manifest","data_schema","default_data","demo_comments"), Set.of(),
            "id", TemplateVersionsDaoImpl::mapRow);
    }

    private static TemplateVersionsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new TemplateVersionsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setTemplateId(rs.getObject("template_id", Long.class));
        e.setVersionNo(rs.getObject("version_no", Integer.class));
        e.setVersionLabel(rs.getString("version_label"));
        e.setStoragePrefix(rs.getString("storage_prefix"));
        e.setPublicBaseUrl(rs.getString("public_base_url"));
        e.setEntryFile(rs.getString("entry_file"));
        e.setManifest(rs.getString("manifest"));
        e.setDataSchema(rs.getString("data_schema"));
        e.setDefaultData(rs.getString("default_data"));
        e.setDemoComments(rs.getString("demo_comments"));
        e.setMockPrefix(rs.getString("mock_prefix"));
        e.setSourceZipKey(rs.getString("source_zip_key"));
        e.setChecksum(rs.getString("checksum"));
        e.setFileCount(rs.getObject("file_count", Integer.class));
        e.setTotalSizeBytes(rs.getObject("total_size_bytes", Long.class));
        e.setStatus(rs.getString("status"));
        e.setErrorMessage(rs.getString("error_message"));
        e.setCreatedBy(rs.getObject("created_by", Long.class));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public TemplateVersionsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public TemplateVersionsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(TemplateVersionsEntity entity) throws DuplicateException { return insertRow(entity); }
    public TemplateVersionsEntity update(TemplateVersionsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
