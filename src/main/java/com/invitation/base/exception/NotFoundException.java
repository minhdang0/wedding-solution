package com.invitation.base.exception;

/** Exception kỹ thuật tầng DAO: Không tìm thấy bản ghi. Tầng Business phải bắt và đổi thành LogicException. */
public class NotFoundException extends Exception {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String table, Object key) {
        super(String.format("%s: table=%s, key=%s", "Không tìm thấy bản ghi", table, key));
    }

    public NotFoundException(String table, Throwable cause) {
        super(String.format("%s: table=%s", "Không tìm thấy bản ghi", table), cause);
    }
}
