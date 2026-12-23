package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO card_guests. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface CardGuestsDao {
    CardGuestsEntity findById(Long id) throws NotFoundException;
    CardGuestsEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<CardGuestsEntity> query(String whereClause, Map<String, ?> params);
    List<CardGuestsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(CardGuestsEntity entity) throws DuplicateException;
    CardGuestsEntity update(CardGuestsEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
