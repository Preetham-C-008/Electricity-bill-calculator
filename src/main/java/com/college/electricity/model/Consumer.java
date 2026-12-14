package com.college.electricity.model;

import com.college.electricity.exception.InvalidInputException;

/**
 * Represents the person (or shop/office) who uses electricity.
 * Encapsulation: fields are private, set once in the constructor after validation,
 * and can only be read through getters.
 */
public class Consumer {

    private static final int MAX_NAME_LENGTH = 60;
    private static final int MAX_ID_LENGTH = 30;

    private final String name;
    private final String consumerId;
    private final ConnectionType connectionType;

    /** Main constructor: validates every value before the object is created. */
    public Consumer(String name, String consumerId, ConnectionType connectionType) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Consumer name cannot be empty.");
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            throw new InvalidInputException("Consumer name cannot be longer than " + MAX_NAME_LENGTH + " characters.");
        }
        if (consumerId == null || consumerId.trim().isEmpty()) {
            throw new InvalidInputException("Consumer ID cannot be empty.");
        }
        if (consumerId.trim().length() > MAX_ID_LENGTH
                || !consumerId.trim().matches("[A-Za-z0-9\\-_/]+")) {
            throw new InvalidInputException(
                    "Consumer ID may contain only letters, digits, '-', '_' and '/' (maximum "
                            + MAX_ID_LENGTH + " characters).");
        }
        if (connectionType == null) {
            throw new InvalidInputException("Please select a connection type.");
        }
        this.name = name.trim();
        this.consumerId = consumerId.trim();
        this.connectionType = connectionType;
    }

    /** Overloaded constructor: a connection type is optional and defaults to Domestic. */
    public Consumer(String name, String consumerId) {
        this(name, consumerId, ConnectionType.DOMESTIC);
    }

    public String getName() {
        return name;
    }

    public String getConsumerId() {
        return consumerId;
    }

    public ConnectionType getConnectionType() {
        return connectionType;
    }
}
