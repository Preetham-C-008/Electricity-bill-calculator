# OOP Concepts: where each one is used and why

Every concept below has a real job in the project.

| # | Concept | Where | Why it is needed |
|---|---|---|---|
| 1 | **Classes and objects** | `Consumer`, `MeterReading`, `Tariff`, `TariffSlab`, `ChargeLine`, `ElectricityBill` | Each real-world thing (a consumer, a meter reading, a bill) is a class. A new object is created for every bill request |
| 2 | **Encapsulation** | All `model` classes | Fields are `private final`; the only way to set them is through a constructor that validates them; lists are unmodifiable (`Collections.unmodifiableList`). So an invalid `Consumer` or `MeterReading` can never exist |
| 3 | **Inheritance** | `DomesticTariffCalculator` and `CommercialTariffCalculator` extend `TariffCalculator` | Both share the same slab-calculation code. Each subclass adds only what is different |
| 4 | **Polymorphism** | `BillCalculationService.generateBill()` | It holds a `TariffCalculator` reference and calls `calculate()`. At run time Java runs the Domestic or Commercial version of `calculateOtherCharges()`. A third connection type needs no change in the service |
| 5 | **Abstraction** | `TariffCalculator` is `abstract` with abstract `getTariff()` and `getConnectionType()` | It describes *what* a calculator does and hides *which* tariff it uses. `calculate()` is `final`, so the order of steps (slabs, fixed, other, total) cannot be broken by a subclass |
| 6 | **Constructors** | `Consumer(name, id, type)` and `Consumer(name, id)` (uses `this(...)`); `MeterReading(prev, cur)`; `Tariff(...)`; `BillCalculationService(List<TariffCalculator>)` | Constructors validate input and set up objects. The service uses constructor injection from Spring |
| 7 | **Method overloading** | `calculate(Consumer, MeterReading)` and `calculate(Consumer, int, int)`; the two `Consumer` constructors | Same action, different inputs. The `int` version is a convenience that builds the `MeterReading` and calls the main one |
| 8 | **Method overriding** | `getTariff()` and `getConnectionType()` in both subclasses; `CommercialTariffCalculator.calculateOtherCharges()` and `getSpecialRuleNote()` | Commercial overrides `calculateOtherCharges()` to call `super` first and then add the minimum bill adjustment |
| 9 | **Exception handling** | `InvalidInputException` (custom, unchecked); thrown in `Consumer`, `MeterReading`, `BillCalculationService`; caught in `BillController` | Bad input becomes a clear message on the page instead of a crash. Unexpected errors are logged and a safe message is shown. `IllegalArgumentException` is used for programmer mistakes such as a broken tariff (gaps in slabs) |

Other good Java practices used: `enum` (`ConnectionType`), composition (a bill *has a* consumer), collections (`List`, `EnumMap`), `BigDecimal` for money, and the Template Method idea (`calculate()` fixes the steps, subclasses fill in details).

## Likely viva questions and short answers

1. **Why is `TariffCalculator` abstract?** A calculator without a tariff makes no sense, so it should not be created directly. Abstract also forces each subclass to supply its tariff.
2. **Why is `calculate()` final?** To keep the billing steps in the same order for every connection type. Subclasses customise only the small steps.
3. **Show polymorphism in your project.** `BillCalculationService` calls `calculator.calculate(...)` on a `TariffCalculator` variable. The same line runs domestic or commercial rules depending on the real object.
4. **Overloading vs overriding?** Overloading: same method name, different parameters, in the same class (`calculate`). Overriding: a subclass replaces a parent method with the same signature (`calculateOtherCharges` in Commercial). Overloading is decided at compile time, overriding at run time.
5. **How is encapsulation shown?** Private final fields, validation in constructors, getters only, unmodifiable lists.
6. **Why `BigDecimal` and not `double`?** `double` cannot store values like 0.1 exactly, so money can be off by a paisa. `BigDecimal` is exact.
7. **Why a custom exception?** To separate user mistakes (show message) from real bugs (log and show a safe message).
8. **Where is `this(...)` used?** `Consumer(name, id)` calls `this(name, id, ConnectionType.DOMESTIC)` so validation is written once.
9. **How can you add an "Industrial" connection?** Add `INDUSTRIAL` to `ConnectionType`, create `IndustrialTariffCalculator extends TariffCalculator`, register it with one `@Bean` in `TariffConfig`. No other class changes.
10. **Where do calculations happen?** Only in Java (`TariffCalculator` and subclasses). JavaScript only shows a live "units consumed" hint.
11. **Why no database?** The project requirement says not to store consumer details. Each bill is calculated and shown, then forgotten.
12. **What does `super.calculateOtherCharges(...)` do in Commercial?** It reuses the parent's fuel-adjustment and duty lines, then the subclass adds the minimum bill adjustment on top.
