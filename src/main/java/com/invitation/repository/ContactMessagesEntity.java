package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng contact_messages, khớp schema V7. */
public class ContactMessagesEntity extends TableEntityBase {
    private Long id;
    public Long getId() { return id; }
    void setId(Long value) {
        this.id = value;
    }

    private String name;
    public String getName() { return name; }
    public void setName(String value) {
        this.name = value;
        markChanged("name", value);
    }

    private String phone;
    public String getPhone() { return phone; }
    public void setPhone(String value) {
        this.phone = value;
        markChanged("phone", value);
    }

    private String message;
    public String getMessage() { return message; }
    public void setMessage(String value) {
        this.message = value;
        markChanged("message", value);
    }

    private String status;
    public String getStatus() { return status; }
    public void setStatus(String value) {
        this.status = value;
        markChanged("status", value);
    }

}
