package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.OrderCardsEntity;
import com.invitation.base.exception.LogicException;

/** Nghiệp vụ dữ liệu cho thiệp trong đơn hàng. Transaction nhiều bảng được quản lý tại Facade. */
public interface OrderCardsBusiness {
    OrderCardsEntity getById(Long orderId, Long cardId) throws LogicException;
    /** Gọi trong transaction của Facade để giữ khóa đến hết use case. */
    OrderCardsEntity getLock(Long orderId, Long cardId) throws LogicException;
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<OrderCardsEntity> query(String whereClause, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<OrderCardsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    long count(String whereClause, Map<String, ?> params);
    void insert(OrderCardsEntity entity) throws LogicException;
}
