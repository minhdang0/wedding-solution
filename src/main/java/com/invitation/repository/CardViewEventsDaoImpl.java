package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho card_view_events. */
@Repository
public class CardViewEventsDaoImpl extends SchemaDaoBase<CardViewEventsEntity> implements CardViewEventsDao {
    public CardViewEventsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "card_view_events", List.of("id"),
            Set.of("id","card_id","visitor_hash","referrer","user_agent","country","viewed_at"),
            Set.of("card_id","visitor_hash","referrer","user_agent","country","viewed_at"), Set.of(),
            Set.of(), Set.of(),
            "id", CardViewEventsDaoImpl::mapRow);
    }

    private static CardViewEventsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new CardViewEventsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setVisitorHash(rs.getString("visitor_hash"));
        e.setReferrer(rs.getString("referrer"));
        e.setUserAgent(rs.getString("user_agent"));
        e.setCountry(rs.getString("country"));
        e.setViewedAt(rs.getObject("viewed_at", OffsetDateTime.class));
        e.clearChanged();
        return e;
    }
    public CardViewEventsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public CardViewEventsEntity findByIdForUpdate(Long id) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, null);
    }
    public Long insert(CardViewEventsEntity entity) throws DuplicateException { return insertRow(entity); }
}
