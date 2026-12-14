import com.college.electricity.calculator.*;
import com.college.electricity.controller.BillController;
import com.college.electricity.config.TariffConfig;
import com.college.electricity.form.BillForm;
import com.college.electricity.model.ElectricityBill;
import com.college.electricity.service.BillCalculationService;
import org.springframework.ui.Model;
import java.math.BigDecimal;
import java.util.*;

/** Runs the controller + service flow without a web server (uses stand-in Spring classes). */
public class FlowCheck {
    static int pass = 0, fail = 0;
    static class FakeModel implements Model {
        final Map<String, Object> map = new HashMap<>();
        public Model addAttribute(String n, Object v) { map.put(n, v); return this; }
    }
    static BillForm form(String name, String id, String type, String prev, String cur) {
        BillForm f = new BillForm();
        f.setConsumerName(name); f.setConsumerId(id); f.setConnectionType(type);
        f.setPreviousReading(prev); f.setCurrentReading(cur);
        return f;
    }
    static void expect(String label, Object expected, Object actual) {
        boolean ok = Objects.equals(String.valueOf(expected), String.valueOf(actual));
        System.out.println((ok ? "PASS  " : "FAIL  ") + label + " -> " + actual);
        if (ok) pass++; else fail++;
    }
    public static void main(String[] a) {
        TariffConfig cfg = new TariffConfig();
        BillCalculationService svc = new BillCalculationService(
                Arrays.asList(cfg.domesticTariffCalculator(), cfg.commercialTariffCalculator()));
        BillController c = new BillController(svc);

        FakeModel m = new FakeModel();
        expect("GET /calculator view", "calculator", c.calculatorPage(m));
        expect("GET /calculator has form + 2 connection types", 2, ((Object[]) m.map.get("connectionTypes")).length);
        expect("GET / view", "home", c.home(new FakeModel()));

        m = new FakeModel();
        c.calculate(form("Asha Rao", "DOM-1001", "DOMESTIC", "1000", "1250"), m);
        expect("Domestic 250 units total", "1487.50", ((ElectricityBill) m.map.get("bill")).getTotalPayable());
        expect("Domestic: no error shown", null, m.map.get("error"));

        m = new FakeModel();
        expect("Commercial view", "calculator", c.calculate(form(" City Traders ", " COM-2001 ", "COMMERCIAL", "0", "600"), m));
        expect("Commercial 600 units total", "6684.75", ((ElectricityBill) m.map.get("bill")).getTotalPayable());
        expect("Name is trimmed", "City Traders", ((ElectricityBill) m.map.get("bill")).getConsumer().getName());

        m = new FakeModel(); c.calculate(form("A", "B1", "DOMESTIC", "500", "500"), m);
        expect("Zero consumption total", "60.00", ((ElectricityBill) m.map.get("bill")).getTotalPayable());

        String[][] bad = {
            {"", "ID1", "DOMESTIC", "0", "10", "Consumer name cannot be empty."},
            {"Asha", "  ", "DOMESTIC", "0", "10", "Consumer ID cannot be empty."},
            {"Asha", "ID1", "HACKER", "0", "10", "Please select a connection type."},
            {"Asha", "ID1", null, "0", "10", "Please select a connection type."},
            {"Asha", "ID1", "DOMESTIC", "", "10", "Previous meter reading is required."},
            {"Asha", "ID1", "DOMESTIC", "0", "abc", "Current meter reading must be a whole number (up to 9 digits)."},
            {"Asha", "ID1", "DOMESTIC", "12.5", "20", "Previous meter reading must be a whole number (up to 9 digits)."},
            {"Asha", "ID1", "DOMESTIC", "99999999999999", "20", "Previous meter reading must be a whole number (up to 9 digits)."},
            {"Asha", "ID1", "DOMESTIC", "-5", "20", "Previous meter reading cannot be negative."},
            {"Asha", "ID1", "DOMESTIC", "0", "-20", "Current meter reading cannot be negative."},
            {"Asha", "ID1", "DOMESTIC", "100", "50", "Current reading (50) cannot be lower than previous reading (100)."},
            {null, null, null, null, null, "Consumer name cannot be empty."},
        };
        for (String[] b : bad) {
            m = new FakeModel();
            String view = c.calculate(form(b[0], b[1], b[2], b[3], b[4]), m);
            expect("Invalid input -> " + b[5], b[5], m.map.get("error"));
            expect("   page still renders, no bill", "calculator/null", view + "/" + m.map.get("bill"));
        }

        // multiple calculations in a row, different types
        for (int i = 1; i <= 3; i++) {
            m = new FakeModel(); c.calculate(form("U" + i, "ID" + i, i % 2 == 0 ? "COMMERCIAL" : "DOMESTIC", "0", "100"), m);
            expect("Repeated calculation " + i, i % 2 == 0 ? "1034.75" : "505.00", ((ElectricityBill) m.map.get("bill")).getTotalPayable());
        }

        m = new FakeModel(); c.tariffs(m);
        expect("Tariffs page lists 2 calculators", 2, ((List<?>) m.map.get("calculators")).size());
        TariffCalculator comm = ((List<TariffCalculator>) m.map.get("calculators")).get(1);
        expect("Commercial special rule note present", true, comm.getSpecialRuleNote() != null);
        expect("Domestic special rule note absent", null, ((List<TariffCalculator>) m.map.get("calculators")).get(0).getSpecialRuleNote());

        System.out.println("\nPassed: " + pass + "   Failed: " + fail);
        if (fail > 0) System.exit(1);
    }
}
