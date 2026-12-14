package com.college.electricity.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.college.electricity.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

class ConsumerTest {

    @Test
    void validConsumerIsCreatedAndTrimmed() {
        Consumer c = new Consumer("  Asha Rao ", " DOM-1001 ", ConnectionType.DOMESTIC);
        assertEquals("Asha Rao", c.getName());
        assertEquals("DOM-1001", c.getConsumerId());
        assertEquals(ConnectionType.DOMESTIC, c.getConnectionType());
    }

    @Test
    void overloadedConstructorDefaultsToDomestic() {
        assertEquals(ConnectionType.DOMESTIC, new Consumer("Asha", "A1").getConnectionType());
    }

    @Test
    void emptyNameIsRejected() {
        InvalidInputException e = assertThrows(InvalidInputException.class,
                () -> new Consumer("   ", "A1", ConnectionType.DOMESTIC));
        assertEquals("Consumer name cannot be empty.", e.getMessage());
    }

    @Test
    void nullNameIsRejected() {
        assertThrows(InvalidInputException.class, () -> new Consumer(null, "A1", ConnectionType.DOMESTIC));
    }

    @Test
    void tooLongNameIsRejected() {
        String longName = "x".repeat(61);
        assertThrows(InvalidInputException.class, () -> new Consumer(longName, "A1", ConnectionType.DOMESTIC));
    }

    @Test
    void emptyIdIsRejected() {
        InvalidInputException e = assertThrows(InvalidInputException.class,
                () -> new Consumer("Asha", "", ConnectionType.DOMESTIC));
        assertEquals("Consumer ID cannot be empty.", e.getMessage());
    }

    @Test
    void idWithSpecialCharactersIsRejected() {
        assertThrows(InvalidInputException.class, () -> new Consumer("Asha", "A1; DROP", ConnectionType.DOMESTIC));
    }

    @Test
    void missingConnectionTypeIsRejected() {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> new Consumer("Asha", "A1", null));
        assertEquals("Please select a connection type.", e.getMessage());
    }
}
