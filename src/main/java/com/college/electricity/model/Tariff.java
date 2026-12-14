package com.college.electricity.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A complete rate card: slabs, fixed charge, fuel adjustment and duty.
 * All values are SAMPLE rates for this college project, not official tariffs.
 */
public class Tariff {

    private final String name;
    private final List<TariffSlab> slabs;
    private final BigDecimal fixedCharge;
    private final BigDecimal fuelAdjustmentPerUnit;
    private final BigDecimal dutyPercent;

    public Tariff(String name, List<TariffSlab> slabs, BigDecimal fixedCharge,
                  BigDecimal fuelAdjustmentPerUnit, BigDecimal dutyPercent) {
        validateSlabs(slabs);
        this.name = name;
        this.slabs = Collections.unmodifiableList(new ArrayList<>(slabs));
        this.fixedCharge = fixedCharge;
        this.fuelAdjustmentPerUnit = fuelAdjustmentPerUnit;
        this.dutyPercent = dutyPercent;
    }

    /** Slabs must start at unit 1, follow each other without gaps, and the last must be open ended. */
    private static void validateSlabs(List<TariffSlab> slabs) {
        if (slabs == null || slabs.isEmpty()) {
            throw new IllegalArgumentException("A tariff needs at least one slab.");
        }
        int expectedStart = 1;
        for (int i = 0; i < slabs.size(); i++) {
            TariffSlab slab = slabs.get(i);
            boolean last = (i == slabs.size() - 1);
            if (slab.getFromUnit() != expectedStart) {
                throw new IllegalArgumentException("Slabs must be continuous. Expected a slab starting at unit " + expectedStart);
            }
            if (last != slab.isOpenEnded()) {
                throw new IllegalArgumentException("Only the last slab must be open ended.");
            }
            if (!last) {
                expectedStart = slab.getToUnit() + 1;
            }
        }
    }

    public String getName() {
        return name;
    }

    public List<TariffSlab> getSlabs() {
        return slabs;
    }

    public BigDecimal getFixedCharge() {
        return fixedCharge;
    }

    public BigDecimal getFuelAdjustmentPerUnit() {
        return fuelAdjustmentPerUnit;
    }

    public BigDecimal getDutyPercent() {
        return dutyPercent;
    }
}
