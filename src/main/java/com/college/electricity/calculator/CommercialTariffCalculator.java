package com.college.electricity.calculator;

import com.college.electricity.model.ChargeLine;
import com.college.electricity.model.ConnectionType;
import com.college.electricity.model.Tariff;
import com.college.electricity.model.TariffSlab;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * INHERITANCE + METHOD OVERRIDING.
 * SAMPLE commercial tariff for this project (NOT an official electricity board tariff).
 * Commercial connections have a minimum monthly bill, so this class overrides
 * calculateOtherCharges() to add a "minimum bill adjustment" when needed.
 */
public class CommercialTariffCalculator extends TariffCalculator {

    private static final BigDecimal MINIMUM_MONTHLY_BILL = new BigDecimal("500.00");

    private static final Tariff TARIFF = new Tariff(
            "Commercial Sample Tariff",
            Arrays.asList(
                    new TariffSlab(1, 50, new BigDecimal("7.00")),
                    new TariffSlab(51, 200, new BigDecimal("8.50")),
                    new TariffSlab(201, 500, new BigDecimal("10.00")),
                    new TariffSlab(501, TariffSlab.OPEN_ENDED, new BigDecimal("11.50"))),
            new BigDecimal("150.00"),  // fixed charge per month
            new BigDecimal("0.40"),    // fuel adjustment per unit
            new BigDecimal("9"));      // electricity duty, % of energy charges

    @Override
    public Tariff getTariff() {
        return TARIFF;
    }

    @Override
    public ConnectionType getConnectionType() {
        return ConnectionType.COMMERCIAL;
    }

    @Override
    public String getSpecialRuleNote() {
        return "Minimum monthly bill: Rs. " + MINIMUM_MONTHLY_BILL
                + ". If the total is lower, the difference is added as a minimum bill adjustment.";
    }

    @Override
    protected List<ChargeLine> calculateOtherCharges(int units, BigDecimal energyCharges, BigDecimal fixedCharges) {
        // First do the normal work from the parent class...
        List<ChargeLine> lines = super.calculateOtherCharges(units, energyCharges, fixedCharges);

        // ...then add the commercial-only rule.
        BigDecimal subtotal = energyCharges.add(fixedCharges);
        for (ChargeLine line : lines) {
            subtotal = subtotal.add(line.getAmount());
        }
        if (subtotal.compareTo(MINIMUM_MONTHLY_BILL) < 0) {
            lines.add(new ChargeLine("Minimum bill adjustment",
                    "Minimum monthly bill Rs. " + MINIMUM_MONTHLY_BILL,
                    round(MINIMUM_MONTHLY_BILL.subtract(subtotal))));
        }
        return lines;
    }
}
