package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.CardsEntity;
import com.invitation.base.exception.LogicException;

/** Nghiệp vụ dữ liệu cho thiệp. Transaction nhiều bảng được quản lý tại Facade. */
public interface CardsBusiness {
    CardsEntity getById(Long id) throws LogicException;
    /** Gọi trong transaction của Facade để giữ khóa đến hết use case. */
    CardsEntity getLock(Long id, int expectedUpdateCount) throws LogicException;
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<CardsEntity> query(String whereClause, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<CardsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    long count(String whereClause, Map<String, ?> params);
    Long insert(CardsEntity entity) throws LogicException;
    /** Entity phải được đọc từ Business trước khi sửa. Trả bản đã lưu với phiên bản mới. */
    CardsEntity save(CardsEntity entity) throws LogicException;
    void deleteLogical(Long id, int expectedUpdateCount) throws LogicException;
}
