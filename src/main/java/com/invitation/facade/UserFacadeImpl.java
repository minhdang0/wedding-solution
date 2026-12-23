package com.invitation.facade;

import com.invitation.base.annotation.Facade;
import com.invitation.base.annotation.ReadOnlyTransaction;
import com.invitation.base.exception.LogicException;
import com.invitation.common.business.UserBusiness;
import com.invitation.common.constant.MessageIdEnum;
import com.invitation.common.constant.UserStatus;
import com.invitation.web.request.UserRequests.*;
import com.invitation.web.response.MeResponse;
import com.invitation.web.response.UserDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

@Facade
@RequiredArgsConstructor
public class UserFacadeImpl implements UserFacade {
    private final UserBusiness users;
    private final PasswordEncoder encoder;

    @Override
    public MeResponse create(Create input) throws LogicException {
        Long id = users.createUser(input.getEmail(), encoder.encode(input.getPassword()),
                input.getFullName().trim(), input.getPhone(), input.getRole());
        return MeResponse.from(users.getUserById(id));
    }

    @Override
    @ReadOnlyTransaction
    public UserDetail detail(Long id) throws LogicException {
        return new UserDetail(users.getUserById(id));
    }

    @Override
    public UserDetail edit(Edit input) throws LogicException {
        String hash = input.getPassword() == null ? null : encoder.encode(input.getPassword());
        return new UserDetail(users.edit(input.getId(), input.getUpdateCount(), input.getNewEmail(),
                hash, input.getFullName(), input.getPhone()));
    }

    @Override
    public UserDetail access(Long operator, Long id, Access input) throws LogicException {
        return new UserDetail(users.access(operator, id, input.getUpdateCount(), input.getRole(), input.getStatus()));
    }

    @Override
    public void delete(Long operator, Long id, int count) throws LogicException {
        users.delete(operator, id, count);
    }

    @Override
    public void password(Long id, Password input) throws LogicException {
        var user = users.getUserById(id);
        if (user.getStatus() != UserStatus.ACTIVE) throw new LogicException(MessageIdEnum.ERROR_USER_LOCKED);
        if (user.getPasswordHash() == null || !encoder.matches(input.getCurrentPassword(), user.getPasswordHash())) {
            throw new LogicException(MessageIdEnum.ERROR_INVALID_CREDENTIALS);
        }
        users.changePassword(id, user.getUpdateCount(), encoder.encode(input.getPassword()));
    }
}
