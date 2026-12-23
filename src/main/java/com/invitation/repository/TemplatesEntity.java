package com.invitation.repository;

import java.math.BigDecimal;

import com.invitation.common.constant.TemplateStatus;

/**
 * Entity JDBC của bảng templates theo schema V7.
 * Các cột created_at, updated_at, deleted_flag và update_count nằm ở lớp cha.
 */
public class TemplatesEntity extends TableEntityBase {

    private Long id;
    private String code;
    private String name;
    private String description;
    private String category;
    private String thumbnailUrl;
    private BigDecimal basePrice;
    private Long currentVersionId;
    private TemplateStatus status;
    private String tagline;
    private String[] tags;
    private String[] colors;
    private String[] features;
    private String badge;
    private Long viewCount;

    public Long getId() {
        return id;
    }

    /** Chỉ DAO gán ID do database sinh. */
    void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
        markChanged("code", code);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        markChanged("name", name);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        markChanged("description", description);
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
        markChanged("category", category);
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
        markChanged("thumbnail_url", thumbnailUrl);
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
        markChanged("base_price", basePrice);
    }

    public Long getCurrentVersionId() {
        return currentVersionId;
    }

    public void setCurrentVersionId(Long currentVersionId) {
        this.currentVersionId = currentVersionId;
        markChanged("current_version_id", currentVersionId);
    }

    public TemplateStatus getStatus() {
        return status;
    }

    public void setStatus(TemplateStatus status) {
        this.status = status;
        markChanged("status", status == null ? null : status.name());
    }

    public String getTagline() {
        return tagline;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
        markChanged("tagline", tagline);
    }

    public String[] getTags() {
        return copy(tags);
    }

    public void setTags(String[] tags) {
        this.tags = copy(tags);
        markChanged("tags", copy(tags));
    }

    public String[] getColors() {
        return copy(colors);
    }

    public void setColors(String[] colors) {
        this.colors = copy(colors);
        markChanged("colors", copy(colors));
    }

    public String[] getFeatures() {
        return copy(features);
    }

    public void setFeatures(String[] features) {
        this.features = copy(features);
        markChanged("features", copy(features));
    }

    public String getBadge() {
        return badge;
    }

    public void setBadge(String badge) {
        this.badge = badge;
        markChanged("badge", badge);
    }

    public Long getViewCount() {
        return viewCount;
    }

    public void setViewCount(Long viewCount) {
        this.viewCount = viewCount;
        markChanged("view_count", viewCount);
    }

    private static String[] copy(String[] values) {
        return values == null ? null : values.clone();
    }
}
