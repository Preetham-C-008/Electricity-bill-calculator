package com.college.electricity.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class TariffTest {

    private static final BigDecimal RATE = new BigDecimal("5.00");

    @Test
    void slabCountsOnlyUnitsInsideItsRange() {
        TariffSlab slab = new TariffSlab(101, 200, RATE);
        assertEquals(0, slab.unitsInSlab(100));
        assertEquals(1, slab.unitsInSlab(101));
        assertEquals(100, slab.unitsInSlab(200));
        assertEquals(100, slab.unitsInSlab(5000));
    }

    @Test
    void openEndedSlabTakesEverythingAboveItsStart() {
        TariffSlab slab = new TariffSlab(301, TariffSlab.OPEN_ENDED, RATE);
        assertEquals(0, slab.unitsInSlab(300));
        assertEquals(50, slab.unitsInSlab(350));
        assertEquals("301 units and above", slab.getLabel());
    }

    @Test
    void slabLabelShowsRange() {
        assertEquals("1 - 100 units", new TariffSlab(1, 100, RATE).getLabel());
    }

    @Test
    void tariffWithGapBetweenSlabsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Tariff("Bad",
                Arrays.asList(new TariffSlab(1, 100, RATE), new TariffSlab(150, TariffSlab.OPEN_ENDED, RATE)),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
    }

    @Test
    void tariffWithoutOpenEndedLastSlabIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Tariff("Bad",
                Arrays.asList(new TariffSlab(1, 100, RATE), new TariffSlab(101, 200, RATE)),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
    }
}
