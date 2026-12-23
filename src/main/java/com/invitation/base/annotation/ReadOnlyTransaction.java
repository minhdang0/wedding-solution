package com.invitation.base.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.transaction.annotation.Transactional;

/**
 * Transaction chỉ đọc cho method của Facade/Business.
 * Đặt ở method sẽ ghi đè @Transactional cấp class của @Facade / @Business.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Transactional(readOnly = true, rollbackFor = Exception.class)
public @interface ReadOnlyTransaction {

}
