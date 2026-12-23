package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO templates. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface TemplatesDao {
    TemplatesEntity findById(Long id) throws NotFoundException;
    TemplatesEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<TemplatesEntity> query(String whereClause, Map<String, ?> params);
    List<TemplatesEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(TemplatesEntity entity) throws DuplicateException;
    TemplatesEntity update(TemplatesEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
