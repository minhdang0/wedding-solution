package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng card_daily_stats, khớp schema V7. */
public class CardDailyStatsEntity extends JdbcEntityBase {
    private Long cardId;
    public Long getCardId() { return cardId; }
    public void setCardId(Long value) {
        this.cardId = value;
        markChanged("card_id", value);
    }

    private LocalDate statDate;
    public LocalDate getStatDate() { return statDate; }
    public void setStatDate(LocalDate value) {
        this.statDate = value;
        markChanged("stat_date", value);
    }

    private Long views;
    public Long getViews() { return views; }
    public void setViews(Long value) {
        this.views = value;
        markChanged("views", value);
    }

    private Long uniqueVisitors;
    public Long getUniqueVisitors() { return uniqueVisitors; }
    public void setUniqueVisitors(Long value) {
        this.uniqueVisitors = value;
        markChanged("unique_visitors", value);
    }

    private OffsetDateTime updatedAt;
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    void setUpdatedAt(OffsetDateTime value) {
        this.updatedAt = value;
    }

    private Boolean deletedFlag;
    public Boolean getDeletedFlag() { return deletedFlag; }
    void setDeletedFlag(Boolean value) {
        this.deletedFlag = value;
    }

    private Integer updateCount;
    public Integer getUpdateCount() { return updateCount; }
    void setUpdateCount(Integer value) {
        this.updateCount = value;
    }

}
