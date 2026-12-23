package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho card_publications. */
@Repository
public class CardPublicationsDaoImpl extends SchemaDaoBase<CardPublicationsEntity> implements CardPublicationsDao {
    public CardPublicationsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "card_publications", List.of("id"),
            Set.of("id","card_id","template_id","template_version_id","publication_no","data_snapshot","published_at","is_current","created_by","created_at"),
            Set.of("card_id","template_id","template_version_id","publication_no","data_snapshot","published_at","is_current","created_by"), Set.of("is_current"),
            Set.of("data_snapshot"), Set.of(),
            "id", CardPublicationsDaoImpl::mapRow);
    }

    private static CardPublicationsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new CardPublicationsEntity();
        e.setId(rs.getObject("id", Long.class));
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setTemplateId(rs.getObject("template_id", Long.class));
        e.setTemplateVersionId(rs.getObject("template_version_id", Long.class));
        e.setPublicationNo(rs.getObject("publication_no", Integer.class));
        e.setDataSnapshot(rs.getString("data_snapshot"));
        e.setPublishedAt(rs.getObject("published_at", OffsetDateTime.class));
        e.setIsCurrent(rs.getObject("is_current", Boolean.class));
        e.setCreatedBy(rs.getObject("created_by", Long.class));
        e.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        e.clearChanged();
        return e;
    }
    public CardPublicationsEntity findById(Long id) throws NotFoundException { return readKey(Map.of("id", id)); }
    public CardPublicationsEntity findByIdForUpdate(Long id) throws NotFoundException, LockFailureException {
        return findKey(Map.of("id", id), true, null);
    }
    public Long insert(CardPublicationsEntity entity) throws DuplicateException { return insertRow(entity); }
    public CardPublicationsEntity update(CardPublicationsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
        updateRow(entity, Map.of("id", entity.getId()), null);
        var saved = readKey(Map.of("id", entity.getId()));
        return saved;
    }
}
