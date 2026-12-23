package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho card_guests. */
@Repository
public class CardGuestsDaoImpl extends SchemaDaoBase<CardGuestsEntity> implements CardGuestsDao {
    public CardGuestsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "card_guests", List.of("id"),
            Set.of("id","card_id","public_id","guest_name","created_at","updated_at","deleted_flag","update_count"),
            Set.of("card_id","public_id","guest_name"), Set.of("card_id","public_id","guest_name"),
            Set.of(), Set.of(),
            "id", CardGuestsDaoImpl::mapRow);
    }

    private static CardGuestsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new CardGuestsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setPublicId(rs.getObject("public_id", UUID.class));
        e.setGuestName(rs.getString("guest_name"));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public CardGuestsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public CardGuestsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(CardGuestsEntity entity) throws DuplicateException { return insertRow(entity); }
    public CardGuestsEntity update(CardGuestsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
