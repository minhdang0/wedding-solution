package com.invitation.base.exception;

/** Exception kỹ thuật tầng DAO: Bản ghi đã bị người khác cập nhật. Tầng Business phải bắt và đổi thành LogicException. */
public class LockFailureException extends Exception {

    private static final long serialVersionUID = 1L;

    public LockFailureException(String table, Object key) {
        super(String.format("%s: table=%s, key=%s", "Bản ghi đã bị người khác cập nhật", table, key));
    }

    public LockFailureException(String table, Throwable cause) {
        super(String.format("%s: table=%s", "Bản ghi đã bị người khác cập nhật", table), cause);
    }
}
