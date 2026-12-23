package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng payments, khớp schema V7. */
public class PaymentsEntity extends JdbcEntityBase {
    private Long id;
    public Long getId() { return id; }
    void setId(Long value) {
        this.id = value;
    }

    private Long orderId;
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long value) {
        this.orderId = value;
        markChanged("order_id", value);
    }

    private Integer attemptNo;
    public Integer getAttemptNo() { return attemptNo; }
    public void setAttemptNo(Integer value) {
        this.attemptNo = value;
        markChanged("attempt_no", value);
    }

    private String paymentRef;
    public String getPaymentRef() { return paymentRef; }
    public void setPaymentRef(String value) {
        this.paymentRef = value;
        markChanged("payment_ref", value);
    }

    private String provider;
    public String getProvider() { return provider; }
    public void setProvider(String value) {
        this.provider = value;
        markChanged("provider", value);
    }

    private String providerTxnId;
    public String getProviderTxnId() { return providerTxnId; }
    public void setProviderTxnId(String value) {
        this.providerTxnId = value;
        markChanged("provider_txn_id", value);
    }

    private BigDecimal amount;
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal value) {
        this.amount = value;
        markChanged("amount", value);
    }

    private String status;
    public String getStatus() { return status; }
    public void setStatus(String value) {
        this.status = value;
        markChanged("status", value);
    }

    private OffsetDateTime processedAt;
    public OffsetDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(OffsetDateTime value) {
        this.processedAt = value;
        markChanged("processed_at", value);
    }

    private String rawPayload;
    public String getRawPayload() { return rawPayload; }
    public void setRawPayload(String value) {
        this.rawPayload = value;
        markChanged("raw_payload", value);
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
