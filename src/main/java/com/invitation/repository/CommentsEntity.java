package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng comments, khớp schema V7. */
public class CommentsEntity extends TableEntityBase {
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

    private String guestName;
    public String getGuestName() { return guestName; }
    public void setGuestName(String value) {
        this.guestName = value;
        markChanged("guest_name", value);
    }

    private String content;
    public String getContent() { return content; }
    public void setContent(String value) {
        this.content = value;
        markChanged("content", value);
    }

    private String status;
    public String getStatus() { return status; }
    public void setStatus(String value) {
        this.status = value;
        markChanged("status", value);
    }

    private String ipHash;
    public String getIpHash() { return ipHash; }
    public void setIpHash(String value) {
        this.ipHash = value;
        markChanged("ip_hash", value);
    }

}
