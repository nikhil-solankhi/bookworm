package com.bookworm.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessException(BusinessException ex, HttpServletRequest request) {
        log.warn("Business exception [{}]: {}", ex.getErrorCode(), ex.getMessage());
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
        detail.setTitle(ex.getStatus().getReasonPhrase());
        detail.setType(URI.create("https://api.bookworm.example.com/errors/" + ex.getErrorCode().toLowerCase()));
        detail.setInstance(URI.create(request.getRequestURI()));
        detail.setProperty("errorCode", ex.getErrorCode());
        detail.setProperty("timestamp", OffsetDateTime.now());
        return detail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request validation failed");
        detail.setTitle("Validation Error");
        detail.setType(URI.create("https://api.bookworm.example.com/errors/validation"));
        detail.setInstance(URI.create(request.getRequestURI()));
        detail.setProperty("errorCode", "VALIDATION_ERROR");
        detail.setProperty("timestamp", OffsetDateTime.now());
        detail.setProperty("errors", fieldErrors);
        return detail;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationException(AuthenticationException ex, HttpServletRequest request) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        detail.setTitle("Unauthorized");
        detail.setType(URI.create("https://api.bookworm.example.com/errors/unauthorized"));
        detail.setInstance(URI.create(request.getRequestURI()));
        detail.setProperty("errorCode", "UNAUTHORIZED");
        detail.setProperty("timestamp", OffsetDateTime.now());
        return detail;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDeniedException(AccessDeniedException ex, HttpServletRequest request) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "You do not have permission to perform this action");
        detail.setTitle("Forbidden");
        detail.setType(URI.create("https://api.bookworm.example.com/errors/forbidden"));
        detail.setInstance(URI.create(request.getRequestURI()));
        detail.setProperty("errorCode", "FORBIDDEN");
        detail.setProperty("timestamp", OffsetDateTime.now());
        return detail;
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "The resource was modified concurrently. Please retry.");
        detail.setTitle("Concurrent Modification");
        detail.setType(URI.create("https://api.bookworm.example.com/errors/concurrent-modification"));
        detail.setInstance(URI.create(request.getRequestURI()));
        detail.setProperty("errorCode", "CONCURRENT_MODIFICATION");
        detail.setProperty("timestamp", OffsetDateTime.now());
        return detail;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected internal error occurred");
        detail.setTitle("Internal Server Error");
        detail.setType(URI.create("https://api.bookworm.example.com/errors/internal-error"));
        detail.setInstance(URI.create(request.getRequestURI()));
        detail.setProperty("errorCode", "INTERNAL_ERROR");
        detail.setProperty("timestamp", OffsetDateTime.now());
        return detail;
    }
}
