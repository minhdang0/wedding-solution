package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng plans, khớp schema V7. */
public class PlansEntity extends TableEntityBase {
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

    private String name;
    public String getName() { return name; }
    public void setName(String value) {
        this.name = value;
        markChanged("name", value);
    }

    private BigDecimal price;
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal value) {
        this.price = value;
        markChanged("price", value);
    }

    private Integer durationDays;
    public Integer getDurationDays() { return durationDays; }
    public void setDurationDays(Integer value) {
        this.durationDays = value;
        markChanged("duration_days", value);
    }

    private String features;
    public String getFeatures() { return features; }
    public void setFeatures(String value) {
        this.features = value;
        markChanged("features", value);
    }

    private String status;
    public String getStatus() { return status; }
    public void setStatus(String value) {
        this.status = value;
        markChanged("status", value);
    }

    private Short cardLimit;
    public Short getCardLimit() { return cardLimit; }
    public void setCardLimit(Short value) {
        this.cardLimit = value;
        markChanged("card_limit", value);
    }

}
