package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng card_counters, khớp schema V7. */
public class CardCountersEntity extends JdbcEntityBase {
    private Long cardId;
    public Long getCardId() { return cardId; }
    public void setCardId(Long value) {
        this.cardId = value;
        markChanged("card_id", value);
    }

    private Long viewCount;
    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long value) {
        this.viewCount = value;
        markChanged("view_count", value);
    }

    private Long commentCount;
    public Long getCommentCount() { return commentCount; }
    public void setCommentCount(Long value) {
        this.commentCount = value;
        markChanged("comment_count", value);
    }

    private Long rsvpCount;
    public Long getRsvpCount() { return rsvpCount; }
    public void setRsvpCount(Long value) {
        this.rsvpCount = value;
        markChanged("rsvp_count", value);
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
