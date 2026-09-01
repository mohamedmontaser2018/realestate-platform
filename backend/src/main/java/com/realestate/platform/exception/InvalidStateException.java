package com.realestate.platform.exception;

/** Generic 409/422-style exception for business-rule/state violations. */
public class InvalidStateException extends RuntimeException {
    public InvalidStateException(String message) {
        super(message);
    }
}
