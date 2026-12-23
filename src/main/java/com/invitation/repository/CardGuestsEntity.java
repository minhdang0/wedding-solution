package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng card_guests, khớp schema V7. */
public class CardGuestsEntity extends TableEntityBase {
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

    private UUID publicId;
    public UUID getPublicId() { return publicId; }
    public void setPublicId(UUID value) {
        this.publicId = value;
        markChanged("public_id", value);
    }

    private String guestName;
    public String getGuestName() { return guestName; }
    public void setGuestName(String value) {
        this.guestName = value;
        markChanged("guest_name", value);
    }

}
