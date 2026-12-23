package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho contact_messages. */
@Repository
public class ContactMessagesDaoImpl extends SchemaDaoBase<ContactMessagesEntity> implements ContactMessagesDao {
    public ContactMessagesDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "contact_messages", List.of("id"),
            Set.of("id","name","phone","message","status","created_at","updated_at","deleted_flag","update_count"),
            Set.of("name","phone","message","status"), Set.of("name","phone","message","status"),
            Set.of(), Set.of(),
            "id", ContactMessagesDaoImpl::mapRow);
    }

    private static ContactMessagesEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new ContactMessagesEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setName(rs.getString("name"));
        e.setPhone(rs.getString("phone"));
        e.setMessage(rs.getString("message"));
        e.setStatus(rs.getString("status"));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public ContactMessagesEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public ContactMessagesEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(ContactMessagesEntity entity) throws DuplicateException { return insertRow(entity); }
    public ContactMessagesEntity update(ContactMessagesEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
