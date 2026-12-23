package com.invitation.repository;

import java.time.OffsetDateTime;

/**
 * Lớp cha của mọi entity có 4 cột quy ước: created_at, updated_at, deleted_flag, update_count.
 *
 * Khác DTS: không dùng biến xxx_updateFlag + reflection. Setter của lớp con gọi markChanged(cột, giá trị),
 * DAO chỉ việc đọc changedValues để sinh SET/VALUES. Không reflection, không cần cache field.
 * 4 cột quy ước có setter package-private: chỉ DAO được gán (từ DB), Business không sửa trực tiếp.
 */
public abstract class TableEntityBase extends JdbcEntityBase {

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private Boolean deletedFlag;
    private Integer updateCount;

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getDeletedFlag() {
        return deletedFlag;
    }

    void setDeletedFlag(Boolean deletedFlag) {
        this.deletedFlag = deletedFlag;
    }

    public Integer getUpdateCount() {
        return updateCount;
    }

    void setUpdateCount(Integer updateCount) {
        this.updateCount = updateCount;
    }
}
