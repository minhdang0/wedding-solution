package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO template_favorites. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface TemplateFavoritesDao {
    TemplateFavoritesEntity findById(Long userId, Long templateId) throws NotFoundException;
    TemplateFavoritesEntity findByIdForUpdate(Long userId, Long templateId) throws NotFoundException, LockFailureException;
    List<TemplateFavoritesEntity> query(String whereClause, Map<String, ?> params);
    List<TemplateFavoritesEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    void insert(TemplateFavoritesEntity entity) throws DuplicateException;
    void remove(Long userId, Long templateId) throws NotFoundException;
}
