package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.CardDailyStatsEntity;
import com.invitation.base.exception.LogicException;

/** Nghiệp vụ dữ liệu cho thống kê ngày. Transaction nhiều bảng được quản lý tại Facade. */
public interface CardDailyStatsBusiness {
    CardDailyStatsEntity getById(Long cardId, LocalDate statDate) throws LogicException;
    /** Gọi trong transaction của Facade để giữ khóa đến hết use case. */
    CardDailyStatsEntity getLock(Long cardId, LocalDate statDate, int expectedUpdateCount) throws LogicException;
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<CardDailyStatsEntity> query(String whereClause, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<CardDailyStatsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    long count(String whereClause, Map<String, ?> params);
    void insert(CardDailyStatsEntity entity) throws LogicException;
    /** Entity phải được đọc từ Business trước khi sửa. Trả bản đã lưu với phiên bản mới. */
    CardDailyStatsEntity save(CardDailyStatsEntity entity) throws LogicException;
    void deleteLogical(Long cardId, LocalDate statDate, int expectedUpdateCount) throws LogicException;
}
