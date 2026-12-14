package com.college.electricity.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.college.electricity.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

class MeterReadingTest {

    @Test
    void unitsConsumedIsCurrentMinusPrevious() {
        MeterReading r = new MeterReading(1000, 1250);
        assertEquals(250, r.getUnitsConsumed());
        assertFalse(r.isZeroConsumption());
    }

    @Test
    void equalReadingsMeanZeroConsumption() {
        MeterReading r = new MeterReading(500, 500);
        assertEquals(0, r.getUnitsConsumed());
        assertTrue(r.isZeroConsumption());
    }

    @Test
    void negativePreviousReadingIsRejected() {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> new MeterReading(-1, 10));
        assertEquals("Previous meter reading cannot be negative.", e.getMessage());
    }

    @Test
    void negativeCurrentReadingIsRejected() {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> new MeterReading(0, -5));
        assertEquals("Current meter reading cannot be negative.", e.getMessage());
    }

    @Test
    void currentLowerThanPreviousIsRejected() {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> new MeterReading(100, 50));
        assertEquals("Current reading (50) cannot be lower than previous reading (100).", e.getMessage());
    }
}
