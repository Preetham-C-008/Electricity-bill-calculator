package com.college.electricity.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The finished bill. It is only a data holder: all calculation is done by a TariffCalculator. */
public class ElectricityBill {

    private final Consumer consumer;
    private final MeterReading meterReading;
    private final String tariffName;
    private final List<ChargeLine> slabCharges;
    private final BigDecimal energyCharges;
    private final BigDecimal fixedCharges;
    private final List<ChargeLine> otherCharges;
    private final BigDecimal otherChargesTotal;
    private final BigDecimal totalPayable;
    private final LocalDate billDate;

    public ElectricityBill(Consumer consumer, MeterReading meterReading, String tariffName,
                           List<ChargeLine> slabCharges, BigDecimal energyCharges,
                           BigDecimal fixedCharges, List<ChargeLine> otherCharges,
                           BigDecimal otherChargesTotal, BigDecimal totalPayable) {
        this.consumer = consumer;
        this.meterReading = meterReading;
        this.tariffName = tariffName;
        this.slabCharges = Collections.unmodifiableList(new ArrayList<>(slabCharges));
        this.energyCharges = energyCharges;
        this.fixedCharges = fixedCharges;
        this.otherCharges = Collections.unmodifiableList(new ArrayList<>(otherCharges));
        this.otherChargesTotal = otherChargesTotal;
        this.totalPayable = totalPayable;
        this.billDate = LocalDate.now();
    }

    public Consumer getConsumer() { return consumer; }
    public MeterReading getMeterReading() { return meterReading; }
    public String getTariffName() { return tariffName; }
    public List<ChargeLine> getSlabCharges() { return slabCharges; }
    public BigDecimal getEnergyCharges() { return energyCharges; }
    public BigDecimal getFixedCharges() { return fixedCharges; }
    public List<ChargeLine> getOtherCharges() { return otherCharges; }
    public BigDecimal getOtherChargesTotal() { return otherChargesTotal; }
    public BigDecimal getTotalPayable() { return totalPayable; }
    public LocalDate getBillDate() { return billDate; }

    /** Bill date as text, for example 14 Dec 2026. */
    public String getBillDateText() {
        return billDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
    }
}
