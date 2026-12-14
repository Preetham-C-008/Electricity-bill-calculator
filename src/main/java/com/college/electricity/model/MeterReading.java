package com.college.electricity.model;

import com.college.electricity.exception.InvalidInputException;

/** Previous and current meter readings. Units consumed = current - previous. */
public class MeterReading {

    private final int previousReading;
    private final int currentReading;

    public MeterReading(int previousReading, int currentReading) {
        if (previousReading < 0) {
            throw new InvalidInputException("Previous meter reading cannot be negative.");
        }
        if (currentReading < 0) {
            throw new InvalidInputException("Current meter reading cannot be negative.");
        }
        if (currentReading < previousReading) {
            throw new InvalidInputException(
                    "Current reading (" + currentReading + ") cannot be lower than previous reading ("
                            + previousReading + ").");
        }
        this.previousReading = previousReading;
        this.currentReading = currentReading;
    }

    public int getPreviousReading() {
        return previousReading;
    }

    public int getCurrentReading() {
        return currentReading;
    }

    public int getUnitsConsumed() {
        return currentReading - previousReading;
    }

    public boolean isZeroConsumption() {
        return getUnitsConsumed() == 0;
    }
}
