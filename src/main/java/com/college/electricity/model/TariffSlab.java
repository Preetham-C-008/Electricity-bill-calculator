package com.college.electricity.model;

import java.math.BigDecimal;

/**
 * One slab of a tariff, for example "units 101 to 200 cost Rs. 5.50 each".
 * fromUnit and toUnit are both inclusive. The last slab uses OPEN_ENDED as toUnit.
 */
public class TariffSlab {

    public static final int OPEN_ENDED = Integer.MAX_VALUE;

    private final int fromUnit;
    private final int toUnit;
    private final BigDecimal ratePerUnit;

    public TariffSlab(int fromUnit, int toUnit, BigDecimal ratePerUnit) {
        if (fromUnit < 1 || toUnit < fromUnit) {
            throw new IllegalArgumentException("Invalid slab range: " + fromUnit + " to " + toUnit);
        }
        if (ratePerUnit == null || ratePerUnit.signum() < 0) {
            throw new IllegalArgumentException("Slab rate cannot be negative.");
        }
        this.fromUnit = fromUnit;
        this.toUnit = toUnit;
        this.ratePerUnit = ratePerUnit;
    }

    /** How many of the consumed units fall inside this slab. */
    public int unitsInSlab(int totalUnits) {
        int upper = Math.min(totalUnits, toUnit);
        return Math.max(0, upper - (fromUnit - 1));
    }

    public boolean isOpenEnded() {
        return toUnit == OPEN_ENDED;
    }

    public String getLabel() {
        return isOpenEnded() ? fromUnit + " units and above" : fromUnit + " - " + toUnit + " units";
    }

    public int getFromUnit() {
        return fromUnit;
    }

    public int getToUnit() {
        return toUnit;
    }

    public BigDecimal getRatePerUnit() {
        return ratePerUnit;
    }
}
