package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho comments. */
@Repository
public class CommentsDaoImpl extends SchemaDaoBase<CommentsEntity> implements CommentsDao {
    public CommentsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "comments", List.of("id"),
            Set.of("id","card_id","guest_name","content","status","ip_hash","created_at","updated_at","deleted_flag","update_count"),
            Set.of("card_id","guest_name","content","status","ip_hash"), Set.of("card_id","guest_name","content","status","ip_hash"),
            Set.of(), Set.of(),
            "id", CommentsDaoImpl::mapRow);
    }

    private static CommentsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new CommentsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setGuestName(rs.getString("guest_name"));
        e.setContent(rs.getString("content"));
        e.setStatus(rs.getString("status"));
        e.setIpHash(rs.getString("ip_hash"));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public CommentsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public CommentsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(CommentsEntity entity) throws DuplicateException { return insertRow(entity); }
    public CommentsEntity update(CommentsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
