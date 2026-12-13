package com.makemymarriage.common;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * The body of every error response: { code, message, fields? }. The React app
 * branches on {@code code}; {@code message} is safe to show to the user.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(String code, String message, Map<String, String> fields) {

    public ApiError(String code, String message) {
        this(code, message, null);
    }
}
