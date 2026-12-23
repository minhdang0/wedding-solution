package com.invitation.base.exception;

/** Exception kỹ thuật tầng DAO: Trùng khóa duy nhất. Tầng Business phải bắt và đổi thành LogicException. */
public class DuplicateException extends Exception {

    private static final long serialVersionUID = 1L;

    public DuplicateException(String table, Object key) {
        super(String.format("%s: table=%s, key=%s", "Trùng khóa duy nhất", table, key));
    }

    public DuplicateException(String table, Throwable cause) {
        super(String.format("%s: table=%s", "Trùng khóa duy nhất", table), cause);
    }
}
