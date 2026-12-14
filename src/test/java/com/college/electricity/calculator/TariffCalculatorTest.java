package com.college.electricity.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.college.electricity.model.ConnectionType;
import com.college.electricity.model.Consumer;
import com.college.electricity.model.ElectricityBill;
import org.junit.jupiter.api.Test;

/** Expected values were worked out by hand and cross-checked with an independent Python calculator. */
class TariffCalculatorTest {

    private final TariffCalculator domestic = new DomesticTariffCalculator();
    private final TariffCalculator commercial = new CommercialTariffCalculator();
    private final Consumer home = new Consumer("Asha Rao", "DOM-1001", ConnectionType.DOMESTIC);
    private final Consumer shop = new Consumer("City Traders", "COM-2001", ConnectionType.COMMERCIAL);

    private static void assertMoney(String expected, java.math.BigDecimal actual) {
        assertEquals(expected, actual.toPlainString());
    }

    @Test
    void normalDomesticConsumption() {
        ElectricityBill bill = domestic.calculate(home, 1000, 1250);
        assertEquals(250, bill.getMeterReading().getUnitsConsumed());
        assertMoney("1300.00", bill.getEnergyCharges());   // 400 + 550 + 350
        assertMoney("60.00", bill.getFixedCharges());
        assertMoney("127.50", bill.getOtherChargesTotal()); // fuel 62.50 + duty 65.00
        assertMoney("1487.50", bill.getTotalPayable());
    }

    @Test
    void domesticBillListsOneRowPerUsedSlab() {
        ElectricityBill bill = domestic.calculate(home, 0, 250);
        assertEquals(3, bill.getSlabCharges().size());
        assertMoney("400.00", bill.getSlabCharges().get(0).getAmount());
        assertMoney("550.00", bill.getSlabCharges().get(1).getAmount());
        assertMoney("350.00", bill.getSlabCharges().get(2).getAmount());
    }

    @Test
    void normalCommercialConsumption() {
        ElectricityBill bill = commercial.calculate(shop, 0, 600);
        assertMoney("5775.00", bill.getEnergyCharges());    // 350 + 1275 + 3000 + 1150
        assertMoney("150.00", bill.getFixedCharges());
        assertMoney("759.75", bill.getOtherChargesTotal()); // fuel 240 + duty 519.75
        assertMoney("6684.75", bill.getTotalPayable());
    }

    @Test
    void zeroConsumptionDomesticPaysOnlyFixedCharge() {
        ElectricityBill bill = domestic.calculate(home, 500, 500);
        assertTrue(bill.getSlabCharges().isEmpty());
        assertMoney("0.00", bill.getEnergyCharges());
        assertMoney("60.00", bill.getTotalPayable());
    }

    @Test
    void zeroConsumptionCommercialPaysMinimumBill() {
        assertMoney("500.00", commercial.calculate(shop, 70, 70).getTotalPayable());
    }

    @Test
    void domesticSlabBoundaries() {
        assertMoney("505.00", domestic.calculate(home, 0, 100).getTotalPayable());
        assertMoney("511.03", domestic.calculate(home, 0, 101).getTotalPayable());
        assertMoney("1107.50", domestic.calculate(home, 0, 200).getTotalPayable());
        assertMoney("1867.50", domestic.calculate(home, 0, 300).getTotalPayable());
        assertMoney("1876.68", domestic.calculate(home, 0, 301).getTotalPayable());
    }

    @Test
    void commercialSlabBoundaries() {
        assertMoney("551.50", commercial.calculate(shop, 0, 50).getTotalPayable());
        assertMoney("561.17", commercial.calculate(shop, 0, 51).getTotalPayable());
        assertMoney("2001.25", commercial.calculate(shop, 0, 200).getTotalPayable());
        assertMoney("5391.25", commercial.calculate(shop, 0, 500).getTotalPayable());
        assertMoney("5404.19", commercial.calculate(shop, 0, 501).getTotalPayable());
    }

    @Test
    void commercialMinimumBillAdjustmentIsAddedOnlyWhenNeeded() {
        ElectricityBill small = commercial.calculate(shop, 0, 10);   // 230.30 before adjustment
        assertEquals(3, small.getOtherCharges().size());
        assertMoney("269.70", small.getOtherCharges().get(2).getAmount());
        assertMoney("500.00", small.getTotalPayable());

        ElectricityBill large = commercial.calculate(shop, 0, 100);
        assertEquals(2, large.getOtherCharges().size());
        assertMoney("1034.75", large.getTotalPayable());

        assertMoney("500.00", commercial.calculate(shop, 0, 43).getTotalPayable());
        assertMoney("503.32", commercial.calculate(shop, 0, 44).getTotalPayable());
    }

    @Test
    void overloadedCalculateGivesSameResultAsMeterReadingVersion() {
        ElectricityBill a = domestic.calculate(home, 100, 400);
        ElectricityBill b = domestic.calculate(home, new com.college.electricity.model.MeterReading(100, 400));
        assertEquals(a.getTotalPayable(), b.getTotalPayable());
    }

    @Test
    void polymorphismSameCallDifferentBehaviour() {
        TariffCalculator[] calculators = {domestic, commercial};
        Consumer[] consumers = {home, shop};
        String[] expected = {"104.50", "500.00"}; // 10 units
        for (int i = 0; i < calculators.length; i++) {
            assertMoney(expected[i], calculators[i].calculate(consumers[i], 0, 10).getTotalPayable());
        }
    }

    @Test
    void repeatedCalculationsAreIndependent() {
        String first = domestic.calculate(home, 0, 100).getTotalPayable().toPlainString();
        domestic.calculate(home, 0, 900);
        assertEquals(first, domestic.calculate(home, 0, 100).getTotalPayable().toPlainString());
    }

    @Test
    void calculatorRejectsConsumerOfOtherConnectionType() {
        assertThrows(IllegalArgumentException.class, () -> domestic.calculate(shop, 0, 10));
    }

    @Test
    void specialRuleNoteOnlyForCommercial() {
        assertNull(domestic.getSpecialRuleNote());
        assertTrue(commercial.getSpecialRuleNote().contains("500.00"));
    }
}
