package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho rsvps. */
@Repository
public class RsvpsDaoImpl extends SchemaDaoBase<RsvpsEntity> implements RsvpsDao {
    public RsvpsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "rsvps", List.of("id"),
            Set.of("id","card_id","guest_name","phone","attending","guest_count","side","note","created_at","updated_at","deleted_flag","update_count","guest_id"),
            Set.of("card_id","guest_name","phone","attending","guest_count","side","note","guest_id"), Set.of("card_id","guest_name","phone","attending","guest_count","side","note","guest_id"),
            Set.of(), Set.of(),
            "id", RsvpsDaoImpl::mapRow);
    }

    private static RsvpsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new RsvpsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setGuestName(rs.getString("guest_name"));
        e.setPhone(rs.getString("phone"));
        e.setAttending(rs.getObject("attending", Boolean.class));
        e.setGuestCount(rs.getObject("guest_count", Integer.class));
        e.setSide(rs.getString("side"));
        e.setNote(rs.getString("note"));
        e.setGuestId(rs.getObject("guest_id", Long.class));
        mapConventionColumns(rs, e);
        e.clearChanged();
        return e;
    }
    public RsvpsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public RsvpsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, expectedUpdateCount);
    }
    public Long insert(RsvpsEntity entity) throws DuplicateException { return insertRow(entity); }
    public RsvpsEntity update(RsvpsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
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
