package com.college.electricity.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.college.electricity.calculator.CommercialTariffCalculator;
import com.college.electricity.calculator.DomesticTariffCalculator;
import com.college.electricity.exception.InvalidInputException;
import com.college.electricity.form.BillForm;
import com.college.electricity.model.ElectricityBill;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class BillCalculationServiceTest {

    private final BillCalculationService service = new BillCalculationService(
            Arrays.asList(new DomesticTariffCalculator(), new CommercialTariffCalculator()));

    private static BillForm form(String name, String id, String type, String prev, String cur) {
        BillForm f = new BillForm();
        f.setConsumerName(name);
        f.setConsumerId(id);
        f.setConnectionType(type);
        f.setPreviousReading(prev);
        f.setCurrentReading(cur);
        return f;
    }

    private static void assertError(String expectedMessage, BillForm f, BillCalculationService s) {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> s.generateBill(f));
        assertEquals(expectedMessage, e.getMessage());
    }

    @Test
    void domesticFormProducesCorrectBill() {
        ElectricityBill bill = service.generateBill(form("Asha Rao", "DOM-1001", "DOMESTIC", "1000", "1250"));
        assertEquals("1487.50", bill.getTotalPayable().toPlainString());
    }

    @Test
    void commercialFormProducesCorrectBill() {
        ElectricityBill bill = service.generateBill(form("City Traders", "COM-2001", "COMMERCIAL", "0", "600"));
        assertEquals("6684.75", bill.getTotalPayable().toPlainString());
    }

    @Test
    void multipleBillsInARow() {
        for (int i = 0; i < 5; i++) {
            ElectricityBill bill = service.generateBill(form("U" + i, "ID" + i, "DOMESTIC", "0", "100"));
            assertEquals("505.00", bill.getTotalPayable().toPlainString());
        }
    }

    @Test
    void emptyDetailsGiveFriendlyMessages() {
        assertError("Consumer name cannot be empty.", form("", "ID1", "DOMESTIC", "0", "10"), service);
        assertError("Consumer ID cannot be empty.", form("Asha", " ", "DOMESTIC", "0", "10"), service);
        assertError("Please select a connection type.", form("Asha", "ID1", "HACKER", "0", "10"), service);
        assertError("Please select a connection type.", form("Asha", "ID1", null, "0", "10"), service);
    }

    @Test
    void badMeterReadingsGiveFriendlyMessages() {
        assertError("Previous meter reading is required.", form("Asha", "ID1", "DOMESTIC", "", "10"), service);
        assertError("Current meter reading must be a whole number (up to 9 digits).",
                form("Asha", "ID1", "DOMESTIC", "0", "abc"), service);
        assertError("Previous meter reading must be a whole number (up to 9 digits).",
                form("Asha", "ID1", "DOMESTIC", "12.5", "20"), service);
        assertError("Previous meter reading must be a whole number (up to 9 digits).",
                form("Asha", "ID1", "DOMESTIC", "99999999999999", "20"), service);
        assertError("Previous meter reading cannot be negative.", form("Asha", "ID1", "DOMESTIC", "-5", "20"), service);
        assertError("Current reading (50) cannot be lower than previous reading (100).",
                form("Asha", "ID1", "DOMESTIC", "100", "50"), service);
    }

    @Test
    void nullFieldsDoNotCrash() {
        assertError("Consumer name cannot be empty.", form(null, null, null, null, null), service);
    }

    @Test
    void tariffsAreListedForBothConnectionTypes() {
        assertEquals(2, service.getAllTariffs().size());
    }
}
