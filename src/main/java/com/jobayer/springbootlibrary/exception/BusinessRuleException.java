package com.jobayer.springbootlibrary.exception;

/** A request that is well-formed but breaks a library rule (loan limit, fees owed, ...). */
public class BusinessRuleException extends RuntimeException {

    private final String error;

    public BusinessRuleException(String error, String message) {
        super(message);
        this.error = error;
    }

    public String getError() {
        return error;
    }
}
