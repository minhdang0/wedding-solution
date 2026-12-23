package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng card_view_events, khớp schema V7. */
public class CardViewEventsEntity extends JdbcEntityBase {
    private Long id;
    public Long getId() { return id; }
    void setId(Long value) {
        this.id = value;
    }

    private Long cardId;
    public Long getCardId() { return cardId; }
    public void setCardId(Long value) {
        this.cardId = value;
        markChanged("card_id", value);
    }

    private String visitorHash;
    public String getVisitorHash() { return visitorHash; }
    public void setVisitorHash(String value) {
        this.visitorHash = value;
        markChanged("visitor_hash", value);
    }

    private String referrer;
    public String getReferrer() { return referrer; }
    public void setReferrer(String value) {
        this.referrer = value;
        markChanged("referrer", value);
    }

    private String userAgent;
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String value) {
        this.userAgent = value;
        markChanged("user_agent", value);
    }

    private String country;
    public String getCountry() { return country; }
    public void setCountry(String value) {
        this.country = value;
        markChanged("country", value);
    }

    private OffsetDateTime viewedAt;
    public OffsetDateTime getViewedAt() { return viewedAt; }
    public void setViewedAt(OffsetDateTime value) {
        this.viewedAt = value;
        markChanged("viewed_at", value);
    }

}
