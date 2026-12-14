# Test report (status at the end of Phase 3)

## What has been run, and where

| Check | How it was run | Result |
|---|---|---|
| Calculation scenarios (28 checks) | `src/test/.../ManualVerification.java`, plain Java | 28 passed |
| Independent calculation check | `verification/crosscheck.py` re-prices every unit one by one; compared with the Java output for 0-1000 units, both connection types | Identical in all 2002 cases |
| Controller + service flow (39 checks) | `verification/FlowCheck.java` with stand-in Spring classes | 39 passed |
| JUnit test classes (38 test methods in 5 classes) | Run with a small stand-in for JUnit 5 (`verification/MiniJUnitRunner.java`) | 38 passed |
| Template HTML structure and property names | Scripted check | All 5 templates well-formed; every property used exists in Java |
| `pom.xml`, `render.yaml`, GitHub workflow | Parsed | Valid |
| Secrets scan | Searched all code and config for passwords, keys, tokens | None found |

The sandbox used to build this project had no Maven, no internet and no Spring or JUnit libraries.
So the checks above use stand-ins for the libraries. They prove the project's own Java logic. They do **not** prove the real framework wiring.

## The eight required scenarios

| # | Scenario | Covered by | Example result |
|---|---|---|---|
| 1 | Normal domestic | `TariffCalculatorTest`, `ManualVerification`, `FlowCheck` | 250 units = Rs. 1487.50 |
| 2 | Normal commercial | same | 600 units = Rs. 6684.75 |
| 3 | Zero consumption | same | Domestic Rs. 60.00; commercial Rs. 500.00 (minimum bill) |
| 4 | Invalid meter readings | `MeterReadingTest`, `BillCalculationServiceTest` | "Previous meter reading cannot be negative." |
| 5 | Current lower than previous | same | "Current reading (50) cannot be lower than previous reading (100)." |
| 6 | Empty consumer details | `ConsumerTest`, `BillCalculationServiceTest` | "Consumer name cannot be empty." |
| 7 | Different slabs | boundary tests at 100/101/200/300/301 (domestic), 43/44/50/51/200/500/501 (commercial) | e.g. 101 units = Rs. 511.03 |
| 8 | Multiple calculations | `multipleBillsInARow`, `repeatedCalculationsAreIndependent` | Same input always gives same result |

## Worked example (domestic, 250 units)

- 100 x 4.00 = 400.00; 100 x 5.50 = 550.00; 50 x 7.00 = 350.00 -> **energy 1300.00**
- Fixed charge 60.00
- Fuel adjustment 250 x 0.25 = 62.50; duty 5% of 1300 = 65.00 -> **other 127.50**
- **Total = 1300.00 + 60.00 + 127.50 = Rs. 1487.50**

## Still to be verified (needs Maven and a browser)

1. `mvn clean package` succeeds and runs the JUnit tests (the GitHub Actions run does this).
2. The JAR starts and the pages render (home, calculator, tariff rates, error page).
3. Page appearance on desktop and phone, and the print preview showing only the bill.
4. The public Render URL, and a bill calculated online.
5. The `.bat` launcher on a real Windows PC.

A web-layer integration test (MockMvc) was deliberately **not** added yet. If it were wrong, it could stop your JAR from building. We will add it after the first real build works.
