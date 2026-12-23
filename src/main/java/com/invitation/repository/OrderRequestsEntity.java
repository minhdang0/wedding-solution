package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng order_requests, khớp schema V7. */
public class OrderRequestsEntity extends TableEntityBase {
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

    private Long templateId;
    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long value) {
        this.templateId = value;
        markChanged("template_id", value);
    }

    private Long planId;
    public Long getPlanId() { return planId; }
    public void setPlanId(Long value) {
        this.planId = value;
        markChanged("plan_id", value);
    }

    private String groomName;
    public String getGroomName() { return groomName; }
    public void setGroomName(String value) {
        this.groomName = value;
        markChanged("groom_name", value);
    }

    private String brideName;
    public String getBrideName() { return brideName; }
    public void setBrideName(String value) {
        this.brideName = value;
        markChanged("bride_name", value);
    }

    private LocalDate weddingDate;
    public LocalDate getWeddingDate() { return weddingDate; }
    public void setWeddingDate(LocalDate value) {
        this.weddingDate = value;
        markChanged("wedding_date", value);
    }

    private LocalTime ceremonyTime;
    public LocalTime getCeremonyTime() { return ceremonyTime; }
    public void setCeremonyTime(LocalTime value) {
        this.ceremonyTime = value;
        markChanged("ceremony_time", value);
    }

    private LocalTime feastTime;
    public LocalTime getFeastTime() { return feastTime; }
    public void setFeastTime(LocalTime value) {
        this.feastTime = value;
        markChanged("feast_time", value);
    }

    private String venue;
    public String getVenue() { return venue; }
    public void setVenue(String value) {
        this.venue = value;
        markChanged("venue", value);
    }

    private String contactName;
    public String getContactName() { return contactName; }
    public void setContactName(String value) {
        this.contactName = value;
        markChanged("contact_name", value);
    }

    private String phone;
    public String getPhone() { return phone; }
    public void setPhone(String value) {
        this.phone = value;
        markChanged("phone", value);
    }

    private String email;
    public String getEmail() { return email; }
    public void setEmail(String value) {
        this.email = value;
        markChanged("email", value);
    }

    private String note;
    public String getNote() { return note; }
    public void setNote(String value) {
        this.note = value;
        markChanged("note", value);
    }

    private String status;
    public String getStatus() { return status; }
    public void setStatus(String value) {
        this.status = value;
        markChanged("status", value);
    }

    private Long orderId;
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long value) {
        this.orderId = value;
        markChanged("order_id", value);
    }

    private Long userId;
    public Long getUserId() { return userId; }
    public void setUserId(Long value) {
        this.userId = value;
        markChanged("user_id", value);
    }

    private Long templateVersionId;
    public Long getTemplateVersionId() { return templateVersionId; }
    public void setTemplateVersionId(Long value) {
        this.templateVersionId = value;
        markChanged("template_version_id", value);
    }

    private String draftData;
    public String getDraftData() { return draftData; }
    public void setDraftData(String value) {
        this.draftData = value;
        markChanged("draft_data", value);
    }

    private String requestedSubdomain;
    public String getRequestedSubdomain() { return requestedSubdomain; }
    public void setRequestedSubdomain(String value) {
        this.requestedSubdomain = value;
        markChanged("requested_subdomain", value);
    }

}
