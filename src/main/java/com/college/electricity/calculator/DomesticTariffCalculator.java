package com.college.electricity.calculator;

import com.college.electricity.model.ConnectionType;
import com.college.electricity.model.Tariff;
import com.college.electricity.model.TariffSlab;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * INHERITANCE: extends TariffCalculator.
 * SAMPLE domestic tariff for this project (NOT an official electricity board tariff).
 * Change the numbers below to change the rates - no other code needs to change.
 */
public class DomesticTariffCalculator extends TariffCalculator {

    private static final Tariff TARIFF = new Tariff(
            "Domestic Sample Tariff",
            Arrays.asList(
                    new TariffSlab(1, 100, new BigDecimal("4.00")),
                    new TariffSlab(101, 200, new BigDecimal("5.50")),
                    new TariffSlab(201, 300, new BigDecimal("7.00")),
                    new TariffSlab(301, TariffSlab.OPEN_ENDED, new BigDecimal("8.50"))),
            new BigDecimal("60.00"),   // fixed charge per month
            new BigDecimal("0.25"),    // fuel adjustment per unit
            new BigDecimal("5"));      // electricity duty, % of energy charges

    @Override
    public Tariff getTariff() {
        return TARIFF;
    }

    @Override
    public ConnectionType getConnectionType() {
        return ConnectionType.DOMESTIC;
    }
}
