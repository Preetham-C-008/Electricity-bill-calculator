# Project Architecture

## 1. Big picture

The browser only shows pages. **All bill calculation happens in Java on the server.**

```mermaid
flowchart LR
    B[Browser<br/>HTML + CSS + JS] -- "POST /calculator" --> C[BillController]
    C --> S[BillCalculationService]
    S --> M[Model classes<br/>Consumer, MeterReading]
    S --> T[TariffCalculator<br/>Domestic or Commercial]
    T --> R[ElectricityBill]
    R --> C
    C -- "Thymeleaf template<br/>calculator.html" --> B
```

No database is used. A bill exists only while the response is being created. Nothing is stored.

## 2. Layers (packages under `com.college.electricity`)

| Package | Classes | Job |
|---|---|---|
| (root) | `ElectricityApplication` | Starts Spring Boot and the built-in web server |
| `controller` | `BillController` | Receives web requests, picks the page to show. No maths here |
| `form` | `BillForm` | Holds the raw text typed in the form |
| `service` | `BillCalculationService` | Checks the form, builds model objects, selects the right calculator |
| `calculator` | `TariffCalculator` (abstract), `DomesticTariffCalculator`, `CommercialTariffCalculator` | The billing rules and slab maths |
| `model` | `Consumer`, `MeterReading`, `Tariff`, `TariffSlab`, `ChargeLine`, `ElectricityBill`, `ConnectionType` | The data of the problem, with their own validation |
| `exception` | `InvalidInputException` | Error type whose message is safe to show the user |
| `config` | `TariffConfig` | Registers the two calculators with Spring |

Why layers? Each class has one job, so it is easy to explain, test and change.
The `model` and `calculator` packages use **no Spring code at all**, so they can be tested as plain Java.

## 3. Class diagram

```mermaid
classDiagram
    class TariffCalculator {
        <<abstract>>
        +getTariff()* Tariff
        +getConnectionType()* ConnectionType
        +getSpecialRuleNote() String
        +calculate(Consumer, MeterReading) ElectricityBill
        +calculate(Consumer, int, int) ElectricityBill
        #calculateSlabCharges(Tariff, int) List
        #calculateOtherCharges(int, BigDecimal, BigDecimal) List
    }
    class DomesticTariffCalculator
    class CommercialTariffCalculator {
        +getSpecialRuleNote() String
        #calculateOtherCharges(...) List
    }
    TariffCalculator <|-- DomesticTariffCalculator
    TariffCalculator <|-- CommercialTariffCalculator
    TariffCalculator --> Tariff
    Tariff "1" o-- "many" TariffSlab
    TariffCalculator ..> ElectricityBill : creates
    ElectricityBill --> Consumer
    ElectricityBill --> MeterReading
    ElectricityBill "1" o-- "many" ChargeLine
    BillCalculationService --> TariffCalculator : picks by ConnectionType
    BillController --> BillCalculationService
```

## 4. How one bill is calculated

1. Browser sends the form (`POST /calculator`).
2. `BillController` passes the `BillForm` to `BillCalculationService.generateBill()`.
3. The service creates a `Consumer` (checks name, ID, type) and a `MeterReading` (checks readings).
   Any mistake throws `InvalidInputException` with a clear message.
4. The service looks up the calculator for the connection type and calls `calculate()`.
5. `calculate()` (in `TariffCalculator`):
   1. units = current - previous
   2. split units into slabs and price each slab (`calculateSlabCharges`)
   3. add the fixed charge
   4. add other charges: fuel adjustment and electricity duty (`calculateOtherCharges`).
      Commercial overrides this step to add the minimum bill adjustment.
   5. total payable = energy + fixed + other
6. The finished `ElectricityBill` goes to the template `calculator.html`, which shows it.
   If an exception was thrown, the controller shows the message instead and keeps what the user typed.

## 5. Sample tariffs (not official)

| | Domestic | Commercial |
|---|---|---|
| Slab 1 | 1-100 units @ Rs. 4.00 | 1-50 units @ Rs. 7.00 |
| Slab 2 | 101-200 @ Rs. 5.50 | 51-200 @ Rs. 8.50 |
| Slab 3 | 201-300 @ Rs. 7.00 | 201-500 @ Rs. 10.00 |
| Slab 4 | above 300 @ Rs. 8.50 | above 500 @ Rs. 11.50 |
| Fixed charge | Rs. 60.00 | Rs. 150.00 |
| Fuel adjustment | Rs. 0.25 per unit | Rs. 0.40 per unit |
| Electricity duty | 5% of energy charges | 9% of energy charges |
| Special rule | none | minimum monthly bill Rs. 500.00 |

These numbers are made up for this college project. They are **not** official tariffs of any electricity board.
To change them, edit the constants at the top of `DomesticTariffCalculator.java` or `CommercialTariffCalculator.java`.

Design decisions to mention in your viva:
- Money uses `BigDecimal` (not `double`) so there are no floating-point rounding errors. Each amount is rounded to 2 decimals (half-up).
- Zero consumption is allowed. The fixed charge (and, for commercial, the minimum bill) is still charged.
- Duty is calculated on energy charges only.

## 6. Technology choices

- **Spring Boot + Spring MVC**: ready-made web server and request handling.
- **Thymeleaf**: server-side HTML templates, so Java stays in charge of the content.
- **Maven**: builds the project and produces one runnable JAR.
- **No database**: the assignment forbids storing consumer details.
- **Plain CSS + a little JavaScript**: JavaScript only handles the menu, the Reset button, a live "units consumed" hint and printing. It never calculates the bill.
