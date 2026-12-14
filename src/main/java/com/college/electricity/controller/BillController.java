package com.college.electricity.controller;

import com.college.electricity.calculator.TariffCalculator;
import com.college.electricity.exception.InvalidInputException;
import com.college.electricity.form.BillForm;
import com.college.electricity.model.ConnectionType;
import com.college.electricity.model.ElectricityBill;
import com.college.electricity.service.BillCalculationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/** Receives browser requests and chooses which HTML page (template) to show. No calculation happens here. */
@Controller
public class BillController {

    private static final Logger log = LoggerFactory.getLogger(BillController.class);

    private final BillCalculationService billService;

    public BillController(BillCalculationService billService) {
        this.billService = billService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("activePage", "home");
        return "home";
    }

    @GetMapping("/calculator")
    public String calculatorPage(Model model) {
        prepareCalculatorPage(model, new BillForm());
        return "calculator";
    }

    @PostMapping("/calculator")
    public String calculate(@ModelAttribute("form") BillForm form, Model model) {
        prepareCalculatorPage(model, form);
        try {
            ElectricityBill bill = billService.generateBill(form);
            model.addAttribute("bill", bill);
        } catch (InvalidInputException e) {
            // Expected mistake by the user: show the message and keep what they typed.
            model.addAttribute("error", e.getMessage());
        } catch (RuntimeException e) {
            // Anything unexpected: log it for the developer, show a safe message to the user.
            log.error("Unexpected error while calculating a bill", e);
            model.addAttribute("error",
                    "Something went wrong while calculating the bill. Please check your entries and try again.");
        }
        return "calculator";
    }

    @GetMapping("/tariffs")
    public String tariffs(Model model) {
        model.addAttribute("activePage", "tariffs");
        model.addAttribute("calculators", billService.getAllCalculators());
        return "tariffs";
    }

    private void prepareCalculatorPage(Model model, BillForm form) {
        model.addAttribute("activePage", "calculator");
        model.addAttribute("form", form);
        model.addAttribute("connectionTypes", ConnectionType.values());
    }
}
