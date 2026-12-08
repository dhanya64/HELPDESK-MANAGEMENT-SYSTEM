package com.technova.helpdesk.exception;

/**
 * Custom application exception representing Data Access Object (DAO) failures.
 * <p>
 * Wraps low-level JDBC {@link java.sql.SQLException} errors to maintain clean layer separation.
 * </p>
 */
public class DAOException extends RuntimeException {

    public DAOException(String message) {
        super(message);
    }

    public DAOException(String message, Throwable cause) {
        super(message, cause);
    }
}
