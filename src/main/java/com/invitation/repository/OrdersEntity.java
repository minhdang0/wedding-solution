package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng orders, khớp schema V7. */
public class OrdersEntity extends JdbcEntityBase {
    private Long id;
    public Long getId() { return id; }
    void setId(Long value) {
        this.id = value;
    }

    private String orderCode;
    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String value) {
        this.orderCode = value;
        markChanged("order_code", value);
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

    private Long planId;
    public Long getPlanId() { return planId; }
    public void setPlanId(Long value) {
        this.planId = value;
        markChanged("plan_id", value);
    }

    private BigDecimal amount;
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal value) {
        this.amount = value;
        markChanged("amount", value);
    }

    private BigDecimal discount;
    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal value) {
        this.discount = value;
        markChanged("discount", value);
    }

    private Long couponId;
    public Long getCouponId() { return couponId; }
    public void setCouponId(Long value) {
        this.couponId = value;
        markChanged("coupon_id", value);
    }

    private String couponCode;
    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String value) {
        this.couponCode = value;
        markChanged("coupon_code", value);
    }

    private String status;
    public String getStatus() { return status; }
    public void setStatus(String value) {
        this.status = value;
        markChanged("status", value);
    }

    private OffsetDateTime paidAt;
    public OffsetDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(OffsetDateTime value) {
        this.paidAt = value;
        markChanged("paid_at", value);
    }

    private OffsetDateTime createdAt;
    public OffsetDateTime getCreatedAt() { return createdAt; }
    void setCreatedAt(OffsetDateTime value) {
        this.createdAt = value;
    }

    private OffsetDateTime updatedAt;
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    void setUpdatedAt(OffsetDateTime value) {
        this.updatedAt = value;
    }

    private Integer updateCount;
    public Integer getUpdateCount() { return updateCount; }
    void setUpdateCount(Integer value) {
        this.updateCount = value;
    }

}
