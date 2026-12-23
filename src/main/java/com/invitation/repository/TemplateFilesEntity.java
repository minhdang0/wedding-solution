package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng template_files, khớp schema V7. */
public class TemplateFilesEntity extends TableEntityBase {
    private Long id;
    public Long getId() { return id; }
    void setId(Long value) {
        this.id = value;
    }

    private Long versionId;
    public Long getVersionId() { return versionId; }
    public void setVersionId(Long value) {
        this.versionId = value;
        markChanged("version_id", value);
    }

    private String path;
    public String getPath() { return path; }
    public void setPath(String value) {
        this.path = value;
        markChanged("path", value);
    }

    private String storageKey;
    public String getStorageKey() { return storageKey; }
    public void setStorageKey(String value) {
        this.storageKey = value;
        markChanged("storage_key", value);
    }

    private String fileType;
    public String getFileType() { return fileType; }
    public void setFileType(String value) {
        this.fileType = value;
        markChanged("file_type", value);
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

    private String checksum;
    public String getChecksum() { return checksum; }
    public void setChecksum(String value) {
        this.checksum = value;
        markChanged("checksum", value);
    }

}
