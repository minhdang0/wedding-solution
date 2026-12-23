package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho card_counters. */
@Repository
public class CardCountersDaoImpl extends SchemaDaoBase<CardCountersEntity> implements CardCountersDao {
    public CardCountersDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "card_counters", List.of("card_id"),
            Set.of("card_id","view_count","comment_count","rsvp_count","updated_at","deleted_flag","update_count"),
            Set.of("card_id","view_count","comment_count","rsvp_count"), Set.of("view_count","comment_count","rsvp_count"),
            Set.of(), Set.of(),
            null, CardCountersDaoImpl::mapRow);
    }

    private static CardCountersEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new CardCountersEntity();
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setViewCount(rs.getObject("view_count", Long.class));
        e.setCommentCount(rs.getObject("comment_count", Long.class));
        e.setRsvpCount(rs.getObject("rsvp_count", Long.class));
        e.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        e.setDeletedFlag(rs.getObject("deleted_flag", Boolean.class));
        e.setUpdateCount(rs.getObject("update_count", Integer.class));
        e.clearChanged();
        return e;
    }
    public CardCountersEntity findById(Long cardId) throws NotFoundException { return readKey(Map.of("card_id", cardId)); }
    public CardCountersEntity findByIdForUpdate(Long cardId, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("card_id", cardId), true, expectedUpdateCount);
    }
    public void insert(CardCountersEntity entity) throws DuplicateException { insertRow(entity); }
    public CardCountersEntity update(CardCountersEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
        updateRow(entity, Map.of("card_id", entity.getCardId()), entity.getUpdateCount());
        var saved = readKey(Map.of("card_id", entity.getCardId()));
        entity.setUpdateCount(saved.getUpdateCount());
        entity.setUpdatedAt(saved.getUpdatedAt());
        return saved;
    }
    public void deleteLogical(Long cardId, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        deleteKey(Map.of("card_id", cardId), expectedUpdateCount);
    }
}
