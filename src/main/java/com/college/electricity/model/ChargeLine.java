package com.college.electricity.model;

import java.math.BigDecimal;

/** One printed row of the bill: a description, how it was worked out, and the amount. */
public class ChargeLine {

    private final String description;
    private final String basis;
    private final BigDecimal amount;

    public ChargeLine(String description, String basis, BigDecimal amount) {
        this.description = description;
        this.basis = basis;
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public String getBasis() {
        return basis;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
