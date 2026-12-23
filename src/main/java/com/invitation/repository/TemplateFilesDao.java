package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO template_files. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface TemplateFilesDao {
    TemplateFilesEntity findById(Long id) throws NotFoundException;
    TemplateFilesEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<TemplateFilesEntity> query(String whereClause, Map<String, ?> params);
    List<TemplateFilesEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(TemplateFilesEntity entity) throws DuplicateException;
    TemplateFilesEntity update(TemplateFilesEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
