package com.invitation.common.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.invitation.base.exception.LogicException;
import com.invitation.common.constant.MessageIdEnum;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {

    /** Lỗi nghiệp vụ. */
    @ExceptionHandler(LogicException.class)
    public ResponseEntity<ApiResponse<Void>> handleLogic(LogicException e) {
        log.warn("Logic error: {}", e.getMessage());
        return ResponseEntity.status(resolveStatus(e)).body(ApiResponse.error(e.getMessage()));
    }

    /** @Valid sai trên @RequestBody. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> errors.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(ApiResponse.error("Dữ liệu không hợp lệ", errors));
    }

    /** JSON sai cú pháp, thiếu body, sai kiểu enum (ví dụ role không tồn tại). */
    @ExceptionHandler({HttpMessageNotReadableException.class, org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiResponse<Void>> handleUnreadable(Exception e) {
        return ResponseEntity.badRequest().body(ApiResponse.error("Request body không hợp lệ"));
    }

    /** Sai quyền (@PreAuthorize). */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("Không có quyền truy cập"));
    }

    /** Mọi lỗi còn lại. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleOther(Exception e) {
        // 404, 405, 415... của Spring MVC: giữ đúng mã, không biến thành 500
        if (e instanceof ErrorResponse er) {
            HttpStatus status = HttpStatus.resolve(er.getStatusCode().value());
            String message = status != null ? status.getReasonPhrase() : "Error";
            return ResponseEntity.status(er.getStatusCode()).body(ApiResponse.error(message));
        }
        log.error("Unexpected error", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Lỗi hệ thống, vui lòng thử lại sau"));
    }

    /** HTTP status đã gắn sẵn trong từng MessageIdEnum (vd ERROR_EMAIL_ALREADY_USED -> 409). */
    private HttpStatus resolveStatus(LogicException e) {
        MessageIdEnum id = e.getMessageId();
        return id == null ? HttpStatus.BAD_REQUEST : id.getHttpStatus();
    }
}
