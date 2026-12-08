package com.technova.helpdesk.exception;

/**
 * Exception thrown when authentication or credential verification fails.
 * <p>
 * Does not leak specific details about whether the email or password was invalid.
 * </p>
 */
public class AuthenticationException extends ServiceException {

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
