package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng template_favorites, khớp schema V7. */
public class TemplateFavoritesEntity extends JdbcEntityBase {
    private Long userId;
    public Long getUserId() { return userId; }
    public void setUserId(Long value) {
        this.userId = value;
        markChanged("user_id", value);
    }

    private Long templateId;
    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long value) {
        this.templateId = value;
        markChanged("template_id", value);
    }

    private OffsetDateTime createdAt;
    public OffsetDateTime getCreatedAt() { return createdAt; }
    void setCreatedAt(OffsetDateTime value) {
        this.createdAt = value;
    }

}
