package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng card_publications, khớp schema V7. */
public class CardPublicationsEntity extends JdbcEntityBase {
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

    private Integer publicationNo;
    public Integer getPublicationNo() { return publicationNo; }
    public void setPublicationNo(Integer value) {
        this.publicationNo = value;
        markChanged("publication_no", value);
    }

    private String dataSnapshot;
    public String getDataSnapshot() { return dataSnapshot; }
    public void setDataSnapshot(String value) {
        this.dataSnapshot = value;
        markChanged("data_snapshot", value);
    }

    private OffsetDateTime publishedAt;
    public OffsetDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(OffsetDateTime value) {
        this.publishedAt = value;
        markChanged("published_at", value);
    }

    private Boolean isCurrent;
    public Boolean getIsCurrent() { return isCurrent; }
    public void setIsCurrent(Boolean value) {
        this.isCurrent = value;
        markChanged("is_current", value);
    }

    private Long createdBy;
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long value) {
        this.createdBy = value;
        markChanged("created_by", value);
    }

    private OffsetDateTime createdAt;
    public OffsetDateTime getCreatedAt() { return createdAt; }
    void setCreatedAt(OffsetDateTime value) {
        this.createdAt = value;
    }

}
