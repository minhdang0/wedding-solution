package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO card_publications. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface CardPublicationsDao {
    CardPublicationsEntity findById(Long id) throws NotFoundException;
    CardPublicationsEntity findByIdForUpdate(Long id) throws NotFoundException, LockFailureException;
    List<CardPublicationsEntity> query(String whereClause, Map<String, ?> params);
    List<CardPublicationsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(CardPublicationsEntity entity) throws DuplicateException;
    CardPublicationsEntity update(CardPublicationsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
}
