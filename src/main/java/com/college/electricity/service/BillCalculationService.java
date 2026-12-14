package com.college.electricity.service;

import com.college.electricity.calculator.TariffCalculator;
import com.college.electricity.exception.InvalidInputException;
import com.college.electricity.form.BillForm;
import com.college.electricity.model.ConnectionType;
import com.college.electricity.model.Consumer;
import com.college.electricity.model.ElectricityBill;
import com.college.electricity.model.MeterReading;
import com.college.electricity.model.Tariff;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Connects the web form to the Java calculation classes.
 * POLYMORPHISM: the service picks a TariffCalculator by connection type and just calls
 * calculate(); it does not need to know which kind of calculator it got.
 */
@Service
public class BillCalculationService {

    private static final String NUMBER_RULE = " meter reading must be a whole number (up to 9 digits).";

    private final Map<ConnectionType, TariffCalculator> calculators = new EnumMap<>(ConnectionType.class);

    /** Spring gives us every TariffCalculator registered in TariffConfig. */
    public BillCalculationService(List<TariffCalculator> availableCalculators) {
        for (TariffCalculator calculator : availableCalculators) {
            calculators.put(calculator.getConnectionType(), calculator);
        }
    }

    /** Validates the form, builds the model objects and returns the finished bill. */
    public ElectricityBill generateBill(BillForm form) {
        // Consumer's constructor checks name, then ID, then connection type, in that order.
        Consumer consumer = new Consumer(form.getConsumerName(), form.getConsumerId(),
                parseConnectionType(form.getConnectionType()));
        int previous = parseReading(form.getPreviousReading(), "Previous");
        int current = parseReading(form.getCurrentReading(), "Current");
        MeterReading reading = new MeterReading(previous, current);

        TariffCalculator calculator = calculators.get(consumer.getConnectionType());
        return calculator.calculate(consumer, reading);
    }

    /** The tariffs in a fixed order (Domestic, then Commercial) for the Tariff Rates page. */
    public List<Tariff> getAllTariffs() {
        List<Tariff> tariffs = new ArrayList<>();
        for (TariffCalculator calculator : calculators.values()) {
            tariffs.add(calculator.getTariff());
        }
        return tariffs;
    }

    public List<TariffCalculator> getAllCalculators() {
        return new ArrayList<>(calculators.values());
    }

    private ConnectionType parseConnectionType(String text) {
        if (text == null) {
            return null;
        }
        try {
            return ConnectionType.valueOf(text.trim());
        } catch (IllegalArgumentException e) {
            return null; // Consumer will report "Please select a connection type."
        }
    }

    private int parseReading(String text, String label) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            throw new InvalidInputException(label + " meter reading is required.");
        }
        if (!value.matches("-?\\d{1,9}")) {
            throw new InvalidInputException(label + NUMBER_RULE);
        }
        return Integer.parseInt(value);
    }
}
