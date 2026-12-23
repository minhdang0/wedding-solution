package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng order_cards, khớp schema V7. */
public class OrderCardsEntity extends JdbcEntityBase {
    private Long orderId;
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long value) {
        this.orderId = value;
        markChanged("order_id", value);
    }

    private Long userId;
    public Long getUserId() { return userId; }
    public void setUserId(Long value) {
        this.userId = value;
        markChanged("user_id", value);
    }

    private Long cardId;
    public Long getCardId() { return cardId; }
    public void setCardId(Long value) {
        this.cardId = value;
        markChanged("card_id", value);
    }

    private Short slot;
    public Short getSlot() { return slot; }
    public void setSlot(Short value) {
        this.slot = value;
        markChanged("slot", value);
    }

}
