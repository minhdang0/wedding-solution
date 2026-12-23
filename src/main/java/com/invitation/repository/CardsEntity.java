package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng cards, khớp schema V7. */
public class CardsEntity extends TableEntityBase {
    private Long id;
    public Long getId() { return id; }
    void setId(Long value) {
        this.id = value;
    }

    private UUID publicId;
    public UUID getPublicId() { return publicId; }
    public void setPublicId(UUID value) {
        this.publicId = value;
        markChanged("public_id", value);
    }

    private Long ownerId;
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long value) {
        this.ownerId = value;
        markChanged("owner_id", value);
    }

    private Long templateId;
    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long value) {
        this.templateId = value;
        markChanged("template_id", value);
    }

    private Long templateVersionId;
    public Long getTemplateVersionId() { return templateVersionId; }
    public void setTemplateVersionId(Long value) {
        this.templateVersionId = value;
        markChanged("template_version_id", value);
    }

    private String title;
    public String getTitle() { return title; }
    public void setTitle(String value) {
        this.title = value;
        markChanged("title", value);
    }

    private String subdomain;
    public String getSubdomain() { return subdomain; }
    public void setSubdomain(String value) {
        this.subdomain = value;
        markChanged("subdomain", value);
    }

    private String weddingData;
    public String getWeddingData() { return weddingData; }
    public void setWeddingData(String value) {
        this.weddingData = value;
        markChanged("wedding_data", value);
    }

    private String status;
    public String getStatus() { return status; }
    public void setStatus(String value) {
        this.status = value;
        markChanged("status", value);
    }

    private OffsetDateTime publishedAt;
    public OffsetDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(OffsetDateTime value) {
        this.publishedAt = value;
        markChanged("published_at", value);
    }

}
