package com.invitation.repository;

import java.time.*;
import java.util.*;
import com.invitation.base.exception.*;

/** DAO contact_messages. whereClause/orderBy chỉ nhận SQL cố định từ mã nguồn. */
public interface ContactMessagesDao {
    ContactMessagesEntity findById(Long id) throws NotFoundException;
    ContactMessagesEntity findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
    List<ContactMessagesEntity> query(String whereClause, Map<String, ?> params);
    List<ContactMessagesEntity> query(String whereClause, String orderBy, Map<String, ?> params);
    long count(String whereClause, Map<String, ?> params);
    Long insert(ContactMessagesEntity entity) throws DuplicateException;
    ContactMessagesEntity update(ContactMessagesEntity entity) throws NotFoundException, LockFailureException, DuplicateException;
    void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException;
}
