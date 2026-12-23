package com.invitation.repository;

import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;

/** RowMapper tường minh và whitelist cột cho card_daily_stats. */
@Repository
public class CardDailyStatsDaoImpl extends SchemaDaoBase<CardDailyStatsEntity> implements CardDailyStatsDao {
    public CardDailyStatsDaoImpl(NamedParameterJdbcTemplate jdbc) {
        super(jdbc, "card_daily_stats", List.of("card_id","stat_date"),
            Set.of("card_id","stat_date","views","unique_visitors","updated_at","deleted_flag","update_count"),
            Set.of("card_id","stat_date","views","unique_visitors"), Set.of("views","unique_visitors"),
            Set.of(), Set.of(),
            null, CardDailyStatsDaoImpl::mapRow);
    }

    private static CardDailyStatsEntity mapRow(ResultSet rs, int row) throws SQLException {
        var e = new CardDailyStatsEntity();
        e.setCardId(rs.getObject("card_id", Long.class));
        e.setStatDate(rs.getObject("stat_date", LocalDate.class));
        e.setViews(rs.getObject("views", Long.class));
        e.setUniqueVisitors(rs.getObject("unique_visitors", Long.class));
        e.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        e.setDeletedFlag(rs.getObject("deleted_flag", Boolean.class));
        e.setUpdateCount(rs.getObject("update_count", Integer.class));
        e.clearChanged();
        return e;
    }
    public CardDailyStatsEntity findById(Long cardId, LocalDate statDate) throws NotFoundException { return readKey(Map.of("card_id", cardId, "stat_date", statDate)); }
    public CardDailyStatsEntity findByIdForUpdate(Long cardId, LocalDate statDate, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        return findKey(Map.of("card_id", cardId, "stat_date", statDate), true, expectedUpdateCount);
    }
    public void insert(CardDailyStatsEntity entity) throws DuplicateException { insertRow(entity); }
    public CardDailyStatsEntity update(CardDailyStatsEntity entity) throws NotFoundException, LockFailureException, DuplicateException {
        updateRow(entity, Map.of("card_id", entity.getCardId(), "stat_date", entity.getStatDate()), entity.getUpdateCount());
        var saved = readKey(Map.of("card_id", entity.getCardId(), "stat_date", entity.getStatDate()));
        entity.setUpdateCount(saved.getUpdateCount());
        entity.setUpdatedAt(saved.getUpdatedAt());
        return saved;
    }
    public void deleteLogical(Long cardId, LocalDate statDate, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        deleteKey(Map.of("card_id", cardId, "stat_date", statDate), expectedUpdateCount);
    }
}
