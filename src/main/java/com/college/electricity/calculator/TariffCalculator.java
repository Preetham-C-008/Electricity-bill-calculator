package com.college.electricity.calculator;

import com.college.electricity.model.ChargeLine;
import com.college.electricity.model.ConnectionType;
import com.college.electricity.model.Consumer;
import com.college.electricity.model.ElectricityBill;
import com.college.electricity.model.MeterReading;
import com.college.electricity.model.Tariff;
import com.college.electricity.model.TariffSlab;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * ABSTRACTION: describes WHAT every calculator must do, without fixing the tariff.
 * Subclasses (Domestic / Commercial) only supply their own tariff and special rules.
 *
 * The method calculate(...) is final: the steps are always the same
 * (slabs -> fixed charge -> other charges -> total), only the details differ.
 */
public abstract class TariffCalculator {

    /** Each subclass says which tariff (rate card) it uses. */
    public abstract Tariff getTariff();

    /** Each subclass says which connection type it handles. */
    public abstract ConnectionType getConnectionType();

    /**
     * Optional note about a special rule of this tariff (shown on the Tariff Rates page).
     * Returns null when there is no special rule. Subclasses may OVERRIDE it.
     */
    public String getSpecialRuleNote() {
        return null;
    }

    /** Main calculation. */
    public final ElectricityBill calculate(Consumer consumer, MeterReading reading) {
        if (consumer.getConnectionType() != getConnectionType()) {
            throw new IllegalArgumentException("This calculator is for "
                    + getConnectionType().getDisplayName() + " connections only.");
        }
        Tariff tariff = getTariff();
        int units = reading.getUnitsConsumed();

        List<ChargeLine> slabCharges = calculateSlabCharges(tariff, units);
        BigDecimal energy = BigDecimal.ZERO;
        for (ChargeLine line : slabCharges) {
            energy = energy.add(line.getAmount());
        }
        energy = round(energy);

        BigDecimal fixed = round(tariff.getFixedCharge());

        List<ChargeLine> otherCharges = calculateOtherCharges(units, energy, fixed);
        BigDecimal otherTotal = BigDecimal.ZERO;
        for (ChargeLine line : otherCharges) {
            otherTotal = otherTotal.add(line.getAmount());
        }
        otherTotal = round(otherTotal);

        BigDecimal total = energy.add(fixed).add(otherTotal);
        return new ElectricityBill(consumer, reading, tariff.getName(), slabCharges,
                energy, fixed, otherCharges, otherTotal, total);
    }

    /** METHOD OVERLOADING: same name, different parameters (plain numbers instead of a MeterReading). */
    public final ElectricityBill calculate(Consumer consumer, int previousReading, int currentReading) {
        return calculate(consumer, new MeterReading(previousReading, currentReading));
    }

    /** Slab-by-slab energy charges. Slabs with zero units are not listed on the bill. */
    protected List<ChargeLine> calculateSlabCharges(Tariff tariff, int units) {
        List<ChargeLine> lines = new ArrayList<>();
        for (TariffSlab slab : tariff.getSlabs()) {
            int slabUnits = slab.unitsInSlab(units);
            if (slabUnits > 0) {
                BigDecimal amount = round(slab.getRatePerUnit().multiply(BigDecimal.valueOf(slabUnits)));
                lines.add(new ChargeLine(slab.getLabel(),
                        slabUnits + " units x Rs. " + round(slab.getRatePerUnit()), amount));
            }
        }
        return lines;
    }

    /**
     * Fuel adjustment (per unit) and electricity duty (percentage of energy charges).
     * This is a hook that subclasses may OVERRIDE to add their own charges.
     */
    protected List<ChargeLine> calculateOtherCharges(int units, BigDecimal energyCharges, BigDecimal fixedCharges) {
        Tariff tariff = getTariff();
        List<ChargeLine> lines = new ArrayList<>();
        lines.add(new ChargeLine("Fuel adjustment charge",
                units + " units x Rs. " + round(tariff.getFuelAdjustmentPerUnit()),
                round(tariff.getFuelAdjustmentPerUnit().multiply(BigDecimal.valueOf(units)))));
        lines.add(new ChargeLine("Electricity duty",
                tariff.getDutyPercent().stripTrailingZeros().toPlainString() + "% of energy charges",
                round(energyCharges.multiply(tariff.getDutyPercent()).divide(BigDecimal.valueOf(100)))));
        return lines;
    }

    /** All money is rounded to 2 decimal places (paise), half-up. */
    protected static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
