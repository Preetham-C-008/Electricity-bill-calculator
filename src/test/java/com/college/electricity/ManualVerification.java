package com.college.electricity;

import com.college.electricity.calculator.CommercialTariffCalculator;
import com.college.electricity.calculator.DomesticTariffCalculator;
import com.college.electricity.calculator.TariffCalculator;
import com.college.electricity.exception.InvalidInputException;
import com.college.electricity.model.ConnectionType;
import com.college.electricity.model.Consumer;
import com.college.electricity.model.ElectricityBill;
import com.college.electricity.model.MeterReading;

import java.math.BigDecimal;

/**
 * Plain-Java checks (no test library needed).
 *   java ManualVerification        -> runs the scenario checks
 *   java ManualVerification dump   -> prints a CSV used to cross-check against verification/crosscheck.py
 */
public class ManualVerification {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("dump")) {
            dump();
            return;
        }
        TariffCalculator domestic = new DomesticTariffCalculator();
        TariffCalculator commercial = new CommercialTariffCalculator();
        Consumer home = new Consumer("Asha Rao", "DOM-1001", ConnectionType.DOMESTIC);
        Consumer shop = new Consumer("City Traders", "COM-2001", ConnectionType.COMMERCIAL);

        // 1. Normal domestic (hand calculated: 400 + 550 + 350 = 1300 energy; 60 fixed; 62.50 fuel; 65 duty)
        check("1  Domestic 250 units total", "1487.50", domestic.calculate(home, 1000, 1250).getTotalPayable());
        check("1  Domestic 250 units energy", "1300.00", domestic.calculate(home, 1000, 1250).getEnergyCharges());

        // 2. Normal commercial (350 + 1275 + 3000 + 1150 = 5775; 150 fixed; 240 fuel; 519.75 duty)
        check("2  Commercial 600 units total", "6684.75", commercial.calculate(shop, 0, 600).getTotalPayable());

        // 3. Zero consumption
        ElectricityBill zeroHome = domestic.calculate(home, 500, 500);
        check("3  Domestic 0 units total (fixed charge only)", "60.00", zeroHome.getTotalPayable());
        check("3  Domestic 0 units has no slab rows", "0", BigDecimal.valueOf(zeroHome.getSlabCharges().size()));
        check("3  Commercial 0 units total (minimum bill)", "500.00", commercial.calculate(shop, 70, 70).getTotalPayable());

        // 7. Slab boundaries (domestic)
        check("7  Domestic 100 units", "505.00", domestic.calculate(home, 0, 100).getTotalPayable());
        check("7  Domestic 101 units", "511.03", domestic.calculate(home, 0, 101).getTotalPayable());
        check("7  Domestic 200 units", "1107.50", domestic.calculate(home, 0, 200).getTotalPayable());
        check("7  Domestic 301 units", "1876.68", domestic.calculate(home, 0, 301).getTotalPayable());
        check("7  Commercial 50 units", "551.50", commercial.calculate(shop, 0, 50).getTotalPayable());
        check("7  Commercial 51 units", "561.17", commercial.calculate(shop, 0, 51).getTotalPayable());

        // Commercial minimum bill boundary: 43 units still below 500, 44 units is the first above it
        check("7  Commercial 43 units (still minimum bill)", "500.00", commercial.calculate(shop, 0, 43).getTotalPayable());
        check("7  Commercial 44 units (first above minimum)", "503.32", commercial.calculate(shop, 0, 44).getTotalPayable());
        check("7  Commercial 500 units", "5391.25", commercial.calculate(shop, 0, 500).getTotalPayable());
        check("7  Commercial 501 units", "5404.19", commercial.calculate(shop, 0, 501).getTotalPayable());

        // 8. Multiple calculations with the same calculator objects give independent results
        BigDecimal first = domestic.calculate(home, 0, 100).getTotalPayable();
        domestic.calculate(home, 0, 400);
        BigDecimal again = domestic.calculate(home, 0, 100).getTotalPayable();
        check("8  Repeated calculation gives same answer", first.toPlainString(), again);

        // Polymorphism: same call, different behaviour depending on the object
        TariffCalculator[] all = {domestic, commercial};
        check("8  Polymorphism: domestic 10 units", "104.50", all[0].calculate(home, 0, 10).getTotalPayable());
        check("8  Polymorphism: commercial 10 units", "500.00", all[1].calculate(shop, 0, 10).getTotalPayable());

        // 4, 5, 6. Invalid input
        expectError("4  Negative previous reading", "Previous meter reading cannot be negative.",
                () -> new MeterReading(-1, 10));
        expectError("4  Negative current reading", "Current meter reading cannot be negative.",
                () -> new MeterReading(0, -5));
        expectError("5  Current lower than previous", "Current reading (50) cannot be lower than previous reading (100).",
                () -> new MeterReading(100, 50));
        expectError("6  Empty name", "Consumer name cannot be empty.",
                () -> new Consumer("   ", "A1", ConnectionType.DOMESTIC));
        expectError("6  Null name", "Consumer name cannot be empty.",
                () -> new Consumer(null, "A1", ConnectionType.DOMESTIC));
        expectError("6  Empty consumer ID", "Consumer ID cannot be empty.",
                () -> new Consumer("Asha", "", ConnectionType.DOMESTIC));
        expectError("6  Missing connection type", "Please select a connection type.",
                () -> new Consumer("Asha", "A1", null));
        expectError("6  Bad characters in ID",
                "Consumer ID may contain only letters, digits, '-', '_' and '/' (maximum 30 characters).",
                () -> new Consumer("Asha", "A1; DROP", ConnectionType.DOMESTIC));

        // Overloaded constructor defaults to Domestic
        check("   Overloaded constructor default type", "Domestic",
                new Consumer("Asha", "A1").getConnectionType().getDisplayName());

        System.out.println();
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, String expected, Object actual) {
        String actualText = actual instanceof BigDecimal ? ((BigDecimal) actual).toPlainString() : String.valueOf(actual);
        if (expected.equals(actualText)) {
            passed++;
            System.out.println("PASS  " + name + " = " + actualText);
        } else {
            failed++;
            System.out.println("FAIL  " + name + " expected " + expected + " but got " + actualText);
        }
    }

    private static void expectError(String name, String expectedMessage, Runnable action) {
        try {
            action.run();
            failed++;
            System.out.println("FAIL  " + name + " (no exception thrown)");
        } catch (InvalidInputException e) {
            check(name, expectedMessage, e.getMessage());
        }
    }

    private static void dump() {
        TariffCalculator[] calculators = {new DomesticTariffCalculator(), new CommercialTariffCalculator()};
        for (TariffCalculator calc : calculators) {
            Consumer c = new Consumer("Test", "T1", calc.getConnectionType());
            for (int units = 0; units <= 1000; units++) {
                ElectricityBill b = calc.calculate(c, 0, units);
                System.out.println(calc.getConnectionType() + "," + units + ","
                        + b.getEnergyCharges().toPlainString() + "," + b.getFixedCharges().toPlainString() + ","
                        + b.getOtherChargesTotal().toPlainString() + "," + b.getTotalPayable().toPlainString());
            }
        }
    }
}
