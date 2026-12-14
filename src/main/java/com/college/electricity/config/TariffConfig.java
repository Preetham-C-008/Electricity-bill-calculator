package com.college.electricity.config;

import com.college.electricity.calculator.CommercialTariffCalculator;
import com.college.electricity.calculator.DomesticTariffCalculator;
import com.college.electricity.calculator.TariffCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the calculators with Spring. The calculator classes themselves stay plain Java,
 * so they can be tested without Spring. To support a new connection type, add one more @Bean here.
 */
@Configuration
public class TariffConfig {

    @Bean
    public TariffCalculator domesticTariffCalculator() {
        return new DomesticTariffCalculator();
    }

    @Bean
    public TariffCalculator commercialTariffCalculator() {
        return new CommercialTariffCalculator();
    }
}
