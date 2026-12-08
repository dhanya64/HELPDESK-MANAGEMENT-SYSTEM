package com.technova.helpdesk.exception;

/**
 * Custom application exception representing business rule violations
 * or failures occurring within the Service layer.
 * <p>
 * Ensures that low-level database details, passwords, and sensitive
 * credentials are never propagated to the presentation layer.
 * </p>
 */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
