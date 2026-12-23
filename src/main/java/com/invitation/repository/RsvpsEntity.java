package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng rsvps, khớp schema V7. */
public class RsvpsEntity extends TableEntityBase {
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

    private String phone;
    public String getPhone() { return phone; }
    public void setPhone(String value) {
        this.phone = value;
        markChanged("phone", value);
    }

    private Boolean attending;
    public Boolean getAttending() { return attending; }
    public void setAttending(Boolean value) {
        this.attending = value;
        markChanged("attending", value);
    }

    private Integer guestCount;
    public Integer getGuestCount() { return guestCount; }
    public void setGuestCount(Integer value) {
        this.guestCount = value;
        markChanged("guest_count", value);
    }

    private String side;
    public String getSide() { return side; }
    public void setSide(String value) {
        this.side = value;
        markChanged("side", value);
    }

    private String note;
    public String getNote() { return note; }
    public void setNote(String value) {
        this.note = value;
        markChanged("note", value);
    }

    private Long guestId;
    public Long getGuestId() { return guestId; }
    public void setGuestId(Long value) {
        this.guestId = value;
        markChanged("guest_id", value);
    }

}
