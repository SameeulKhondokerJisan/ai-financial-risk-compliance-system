package com.enterprise.risk.exception;

/** A request that fails a rule the validation annotations cannot express (HTTP 400). */
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
