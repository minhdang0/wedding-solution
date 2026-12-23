package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.CardViewEventsEntity;
import com.invitation.base.exception.LogicException;

/** Nghiệp vụ dữ liệu cho lượt xem. Transaction nhiều bảng được quản lý tại Facade. */
public interface CardViewEventsBusiness {
    CardViewEventsEntity getById(Long id) throws LogicException;
    /** Gọi trong transaction của Facade để giữ khóa đến hết use case. */
    CardViewEventsEntity getLock(Long id) throws LogicException;
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<CardViewEventsEntity> query(String whereClause, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<CardViewEventsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    long count(String whereClause, Map<String, ?> params);
    Long insert(CardViewEventsEntity entity) throws LogicException;
}
