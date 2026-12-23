package com.invitation.common.business;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.invitation.repository.TemplateFavoritesEntity;
import com.invitation.base.exception.LogicException;

/** Nghiệp vụ dữ liệu cho mẫu yêu thích. Transaction nhiều bảng được quản lý tại Facade. */
public interface TemplateFavoritesBusiness {
    TemplateFavoritesEntity getById(Long userId, Long templateId) throws LogicException;
    /** Gọi trong transaction của Facade để giữ khóa đến hết use case. */
    TemplateFavoritesEntity getLock(Long userId, Long templateId) throws LogicException;
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<TemplateFavoritesEntity> query(String whereClause, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    List<TemplateFavoritesEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    /** SQL lọc/sắp xếp từ mã nguồn. Bind giá trị request bằng named parameter. */
    long count(String whereClause, Map<String, ?> params);
    void insert(TemplateFavoritesEntity entity) throws LogicException;
    void remove(Long userId, Long templateId) throws LogicException;
}
