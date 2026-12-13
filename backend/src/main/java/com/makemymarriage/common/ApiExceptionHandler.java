package com.makemymarriage.common;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.ErrorResponse;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

/** Turns exceptions from controllers into the API's error body. */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ApiError> api(ApiException e) {
        return ResponseEntity.status(e.status()).body(new ApiError(e.code(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validation(MethodArgumentNotValidException e) {
        Map<String, String> fields = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> fields.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .body(new ApiError("VALIDATION_FAILED", "Some fields need fixing.", fields));
    }

    @ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class })
    ResponseEntity<ApiError> badRequest() {
        return ResponseEntity.badRequest().body(new ApiError("BAD_REQUEST", "The request could not be read."));
    }

    /**
     * Method validation: constraints on @RequestParam or @PathVariable values, and
     * on a @Valid body in the same method. Body errors are keyed by field name.
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    ResponseEntity<ApiError> parameterValidation(HandlerMethodValidationException e) {
        Map<String, String> fields = new LinkedHashMap<>();
        e.getParameterValidationResults().forEach(result -> {
            if (result instanceof ParameterErrors errors) {
                errors.getFieldErrors().forEach(f -> fields.putIfAbsent(f.getField(), f.getDefaultMessage()));
            } else {
                result.getResolvableErrors().forEach(error -> fields.putIfAbsent(
                        result.getMethodParameter().getParameterName(), error.getDefaultMessage()));
            }
        });
        return ResponseEntity.badRequest()
                .body(new ApiError("VALIDATION_FAILED", "Some fields need fixing.", fields));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    ResponseEntity<ApiError> missingParameter(MissingServletRequestParameterException e) {
        return ResponseEntity.badRequest().body(new ApiError("VALIDATION_FAILED", "Some fields need fixing.",
                Map.of(e.getParameterName(), "is required")));
    }

    /**
     * Spring MVC's own errors (no such route, wrong method, wrong content type)
     * keep their status code and headers, such as Allow on a 405. Server-side ones
     * are logged like any unexpected error. App code throws ApiException, with its
     * own code, rather than ResponseStatusException.
     */
    @ExceptionHandler({ ServletException.class, ErrorResponseException.class })
    ResponseEntity<ApiError> framework(Exception e, HttpServletRequest request) {
        if (!(e instanceof ErrorResponse errorResponse)) {
            return unexpected(e, request);
        }
        HttpStatus status = HttpStatus.resolve(errorResponse.getStatusCode().value());
        if (status == null || status.is5xxServerError()) {
            return unexpected(e, request);
        }
        ApiError body = switch (status) {
            case NOT_FOUND -> new ApiError("NOT_FOUND", "Not found.");
            case UNAUTHORIZED -> new ApiError("NOT_SIGNED_IN", "Please sign in.");
            case FORBIDDEN -> new ApiError("FORBIDDEN", "You do not have access to this.");
            default -> new ApiError("BAD_REQUEST", "The request could not be handled.");
        };
        return ResponseEntity.status(status).headers(errorResponse.getHeaders()).body(body);
    }

    /** A @PreAuthorize rule refused the caller's role. */
    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiError> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiError("FORBIDDEN", "You do not have access to this."));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> unexpected(Exception e, HttpServletRequest request) {
        // Method and path only: never request bodies, emails or signed URLs.
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiError("INTERNAL_ERROR", "Something went wrong. Please try again."));
    }
}
