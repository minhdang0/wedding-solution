package com.invitation.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

/** Entity JDBC của bảng template_versions, khớp schema V7. */
public class TemplateVersionsEntity extends TableEntityBase {
    private Long id;
    public Long getId() { return id; }
    void setId(Long value) {
        this.id = value;
    }

    private Long templateId;
    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long value) {
        this.templateId = value;
        markChanged("template_id", value);
    }

    private Integer versionNo;
    public Integer getVersionNo() { return versionNo; }
    public void setVersionNo(Integer value) {
        this.versionNo = value;
        markChanged("version_no", value);
    }

    private String versionLabel;
    public String getVersionLabel() { return versionLabel; }
    public void setVersionLabel(String value) {
        this.versionLabel = value;
        markChanged("version_label", value);
    }

    private String storagePrefix;
    public String getStoragePrefix() { return storagePrefix; }
    public void setStoragePrefix(String value) {
        this.storagePrefix = value;
        markChanged("storage_prefix", value);
    }

    private String publicBaseUrl;
    public String getPublicBaseUrl() { return publicBaseUrl; }
    public void setPublicBaseUrl(String value) {
        this.publicBaseUrl = value;
        markChanged("public_base_url", value);
    }

    private String entryFile;
    public String getEntryFile() { return entryFile; }
    public void setEntryFile(String value) {
        this.entryFile = value;
        markChanged("entry_file", value);
    }

    private String manifest;
    public String getManifest() { return manifest; }
    public void setManifest(String value) {
        this.manifest = value;
        markChanged("manifest", value);
    }

    private String dataSchema;
    public String getDataSchema() { return dataSchema; }
    public void setDataSchema(String value) {
        this.dataSchema = value;
        markChanged("data_schema", value);
    }

    private String defaultData;
    public String getDefaultData() { return defaultData; }
    public void setDefaultData(String value) {
        this.defaultData = value;
        markChanged("default_data", value);
    }

    private String demoComments;
    public String getDemoComments() { return demoComments; }
    public void setDemoComments(String value) {
        this.demoComments = value;
        markChanged("demo_comments", value);
    }

    private String mockPrefix;
    public String getMockPrefix() { return mockPrefix; }
    public void setMockPrefix(String value) {
        this.mockPrefix = value;
        markChanged("mock_prefix", value);
    }

    private String sourceZipKey;
    public String getSourceZipKey() { return sourceZipKey; }
    public void setSourceZipKey(String value) {
        this.sourceZipKey = value;
        markChanged("source_zip_key", value);
    }

    private String checksum;
    public String getChecksum() { return checksum; }
    public void setChecksum(String value) {
        this.checksum = value;
        markChanged("checksum", value);
    }

    private Integer fileCount;
    public Integer getFileCount() { return fileCount; }
    public void setFileCount(Integer value) {
        this.fileCount = value;
        markChanged("file_count", value);
    }

    private Long totalSizeBytes;
    public Long getTotalSizeBytes() { return totalSizeBytes; }
    public void setTotalSizeBytes(Long value) {
        this.totalSizeBytes = value;
        markChanged("total_size_bytes", value);
    }

    private String status;
    public String getStatus() { return status; }
    public void setStatus(String value) {
        this.status = value;
        markChanged("status", value);
    }

    private String errorMessage;
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String value) {
        this.errorMessage = value;
        markChanged("error_message", value);
    }

    private Long createdBy;
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long value) {
        this.createdBy = value;
        markChanged("created_by", value);
    }

}
