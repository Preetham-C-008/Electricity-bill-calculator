package com.college.electricity.exception;

/**
 * Thrown when the user gives invalid data (empty name, negative reading, etc.).
 * The message is written so it can be shown directly to the user on the web page.
 */
public class InvalidInputException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
