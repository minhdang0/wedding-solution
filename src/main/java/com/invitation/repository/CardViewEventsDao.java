package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO card_view_events. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface CardViewEventsDao {
    CardViewEventsEntity findById(Long id) throws NotFoundException;
    CardViewEventsEntity findByIdForUpdate(Long id) throws NotFoundException, LockFailureException;
    List<CardViewEventsEntity> query(String whereClause, Map<String, ?> params);
    List<CardViewEventsEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(CardViewEventsEntity entity) throws DuplicateException;
}
