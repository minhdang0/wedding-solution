package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng media_assets, khớp schema V7. */
public class MediaAssetsEntity extends TableEntityBase {
    private Long id;
    public Long getId() { return id; }
    void setId(Long value) {
        this.id = value;
    }

    private Long ownerId;
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long value) {
        this.ownerId = value;
        markChanged("owner_id", value);
    }

    private Long cardId;
    public Long getCardId() { return cardId; }
    public void setCardId(Long value) {
        this.cardId = value;
        markChanged("card_id", value);
    }

    private String storageKey;
    public String getStorageKey() { return storageKey; }
    public void setStorageKey(String value) {
        this.storageKey = value;
        markChanged("storage_key", value);
    }

    private String publicUrl;
    public String getPublicUrl() { return publicUrl; }
    public void setPublicUrl(String value) {
        this.publicUrl = value;
        markChanged("public_url", value);
    }

    private String originalName;
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String value) {
        this.originalName = value;
        markChanged("original_name", value);
    }

    private String mimeType;
    public String getMimeType() { return mimeType; }
    public void setMimeType(String value) {
        this.mimeType = value;
        markChanged("mime_type", value);
    }

    private Long sizeBytes;
    public Long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(Long value) {
        this.sizeBytes = value;
        markChanged("size_bytes", value);
    }

    private Integer width;
    public Integer getWidth() { return width; }
    public void setWidth(Integer value) {
        this.width = value;
        markChanged("width", value);
    }

    private Integer height;
    public Integer getHeight() { return height; }
    public void setHeight(Integer value) {
        this.height = value;
        markChanged("height", value);
    }

}
