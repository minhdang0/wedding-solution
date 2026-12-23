package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.CardCountersEntity;
import com.invitation.base.exception.LogicException;

/** Nghiệp vụ dữ liệu cho bộ đếm thiệp. Transaction nhiều bảng được quản lý tại Facade. */
public interface CardCountersBusiness {
    CardCountersEntity getById(Long cardId) throws LogicException;
    /** Gọi trong transaction của Facade để giữ khóa đến hết use case. */
    CardCountersEntity getLock(Long cardId, int expectedUpdateCount) throws LogicException;
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<CardCountersEntity> query(String whereClause, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<CardCountersEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    long count(String whereClause, Map<String, ?> params);
    void insert(CardCountersEntity entity) throws LogicException;
    /** Entity phải được đọc từ Business trước khi sửa. Trả bản đã lưu với phiên bản mới. */
    CardCountersEntity save(CardCountersEntity entity) throws LogicException;
    void deleteLogical(Long cardId, int expectedUpdateCount) throws LogicException;
}
