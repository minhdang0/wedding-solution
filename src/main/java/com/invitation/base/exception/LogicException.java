package com.invitation.base.exception;

import com.invitation.common.constant.MessageIdEnum;

/** Exception nghiệp vụ: mang mã message để Controller trả về cho client. */
public class LogicException extends Exception {

    private static final long serialVersionUID = 1L;

    private final MessageIdEnum messageId;
    private final transient Object[] args;

    public LogicException(MessageIdEnum messageId, Object... args) {
        this(messageId, null, args);
    }

    public LogicException(MessageIdEnum messageId, Throwable cause, Object... args) {
        super(messageId.format(args), cause);
        this.messageId = messageId;
        this.args = args == null ? new Object[0] : args;
    }

    public MessageIdEnum getMessageId() {
        return messageId;
    }

    public Object[] getArgs() {
        return args.clone();
    }
}
