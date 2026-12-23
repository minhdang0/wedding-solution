package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO media_assets. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface MediaAssetsDao {
    MediaAssetsEntity findById(Long id) throws NotFoundException;
    MediaAssetsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<MediaAssetsEntity> query(String whereClause, Map<String, ?> params);
    List<MediaAssetsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(MediaAssetsEntity entity) throws DuplicateException;
    MediaAssetsEntity update(MediaAssetsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
