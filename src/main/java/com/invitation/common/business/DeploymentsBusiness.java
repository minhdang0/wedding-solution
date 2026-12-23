package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.DeploymentsEntity;
import com.invitation.base.exception.LogicException;

/** Nghiệp vụ dữ liệu cho lượt triển khai. Transaction nhiều bảng được quản lý tại Facade. */
public interface DeploymentsBusiness {
    DeploymentsEntity getById(Long id) throws LogicException;
    /** Gọi trong transaction của Facade để giữ khóa đến hết use case. */
    DeploymentsEntity getLock(Long id, int expectedUpdateCount) throws LogicException;
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<DeploymentsEntity> query(String whereClause, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<DeploymentsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    long count(String whereClause, Map<String, ?> params);
    Long insert(DeploymentsEntity entity) throws LogicException;
    /** Entity phải được đọc từ Business trước khi sửa. Trả bản đã lưu với phiên bản mới. */
    DeploymentsEntity save(DeploymentsEntity entity) throws LogicException;
    void deleteLogical(Long id, int expectedUpdateCount) throws LogicException;
}
