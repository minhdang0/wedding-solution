package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng coupons, khớp schema V7. */
public class CouponsEntity extends TableEntityBase {
    private Long id;
    public Long getId() { return id; }
    void setId(Long value) {
        this.id = value;
    }

    private String code;
    public String getCode() { return code; }
    public void setCode(String value) {
        this.code = value;
        markChanged("code", value);
    }

    private String discountType;
    public String getDiscountType() { return discountType; }
    public void setDiscountType(String value) {
        this.discountType = value;
        markChanged("discount_type", value);
    }

    private BigDecimal value;
    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) {
        this.value = value;
        markChanged("value", value);
    }

    private Integer maxUses;
    public Integer getMaxUses() { return maxUses; }
    public void setMaxUses(Integer value) {
        this.maxUses = value;
        markChanged("max_uses", value);
    }

    private Integer usedCount;
    public Integer getUsedCount() { return usedCount; }
    public void setUsedCount(Integer value) {
        this.usedCount = value;
        markChanged("used_count", value);
    }

    private OffsetDateTime validFrom;
    public OffsetDateTime getValidFrom() { return validFrom; }
    public void setValidFrom(OffsetDateTime value) {
        this.validFrom = value;
        markChanged("valid_from", value);
    }

    private OffsetDateTime validTo;
    public OffsetDateTime getValidTo() { return validTo; }
    public void setValidTo(OffsetDateTime value) {
        this.validTo = value;
        markChanged("valid_to", value);
    }

    private String status;
    public String getStatus() { return status; }
    public void setStatus(String value) {
        this.status = value;
        markChanged("status", value);
    }

}
