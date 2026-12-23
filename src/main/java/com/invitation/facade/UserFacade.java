package com.invitation.facade;

import com.invitation.base.exception.LogicException;
import com.invitation.web.request.UserRequests.*;
import com.invitation.web.response.MeResponse;
import com.invitation.web.response.UserDetail;

public interface UserFacade {
    MeResponse create(Create input) throws LogicException;
    UserDetail detail(Long id) throws LogicException;
    UserDetail edit(Edit input) throws LogicException;
    UserDetail access(Long operator, Long id, Access input) throws LogicException;
    void delete(Long operator, Long id, int count) throws LogicException;
    void password(Long id, Password input) throws LogicException;
}
