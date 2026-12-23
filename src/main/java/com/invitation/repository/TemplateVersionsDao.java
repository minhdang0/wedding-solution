package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO template_versions. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface TemplateVersionsDao {
    TemplateVersionsEntity findById(Long id) throws NotFoundException;
    TemplateVersionsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<TemplateVersionsEntity> query(String whereClause, Map<String, ?> params);
    List<TemplateVersionsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(TemplateVersionsEntity entity) throws DuplicateException;
    TemplateVersionsEntity update(TemplateVersionsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
