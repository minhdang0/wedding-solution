package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng deployments, khớp schema V7. */
public class DeploymentsEntity extends JdbcEntityBase {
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

    private Long orderId;
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long value) {
        this.orderId = value;
        markChanged("order_id", value);
    }

    private String url;
    public String getUrl() { return url; }
    public void setUrl(String value) {
        this.url = value;
        markChanged("url", value);
    }

    private String status;
    public String getStatus() { return status; }
    public void setStatus(String value) {
        this.status = value;
        markChanged("status", value);
    }

    private OffsetDateTime deployedAt;
    public OffsetDateTime getDeployedAt() { return deployedAt; }
    public void setDeployedAt(OffsetDateTime value) {
        this.deployedAt = value;
        markChanged("deployed_at", value);
    }

    private OffsetDateTime expiresAt;
    public OffsetDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(OffsetDateTime value) {
        this.expiresAt = value;
        markChanged("expires_at", value);
    }

    private String suspendedReason;
    public String getSuspendedReason() { return suspendedReason; }
    public void setSuspendedReason(String value) {
        this.suspendedReason = value;
        markChanged("suspended_reason", value);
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
