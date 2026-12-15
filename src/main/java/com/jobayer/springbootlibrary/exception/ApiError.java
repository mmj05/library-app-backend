package com.jobayer.springbootlibrary.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(String error, String message, Map<String, String> fieldErrors) {

    public ApiError(String error, String message) {
        this(error, message, null);
    }
}
