# Electricity Bill Calculator

A web-based electricity bill calculator built with **Java, Spring Boot, Spring MVC, Maven and Thymeleaf**.
Mini project for *Object-Oriented Programming with Java*.

All billing calculations are done in Java using object-oriented design. There is **no database**: nothing about the consumer or the bill is stored.

> **Sample tariffs only.** The rates are invented for this project. They are not official electricity board tariffs.

## Features
- Domestic and Commercial connections
- Slab-based energy charges, fixed charge, fuel adjustment, electricity duty, and a commercial minimum bill rule
- Clear validation messages (empty name or ID, negative readings, current lower than previous, non-numeric input)
- Zero consumption handled
- Bill with full breakdown; **Print Bill** prints only the bill
- Buttons: Calculate Bill, Reset, Print Bill, Generate New Bill
- Tariff Rates page
- Responsive design for computer and phone

## Requirements
- **Java 17 or newer** to run
- Maven 3.9+ only if you want to build it yourself (the GitHub Actions workflow can build it for you)

## Run it
**From the JAR (Windows):** see [docs/WINDOWS_AND_PENDRIVE.md](docs/WINDOWS_AND_PENDRIVE.md). Double-click `scripts/run-electricity-bill.bat` next to the JAR.

**Any system:**
```
java -jar electricity-bill-calculator.jar
```
Open http://localhost:8080 . To use another port: `java -jar electricity-bill-calculator.jar --server.port=9090`

**Build from source:**
```
mvn clean package
java -jar target/electricity-bill-calculator.jar
```

## Documentation
| File | Content |
|---|---|
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Layers, diagrams, request flow, sample tariffs |
| [docs/OOP_CONCEPTS.md](docs/OOP_CONCEPTS.md) | Where each OOP concept is used, plus viva questions |
| [docs/WINDOWS_AND_PENDRIVE.md](docs/WINDOWS_AND_PENDRIVE.md) | Running on Windows and from a pen drive |
| [docs/DEPLOYMENT_GUIDE.md](docs/DEPLOYMENT_GUIDE.md) | GitHub and Render steps for beginners |
| [docs/TEST_REPORT.md](docs/TEST_REPORT.md) | What was tested, results, what is still to verify |

## Project structure
```
src/main/java/com/college/electricity/
  ElectricityApplication.java        starts the app
  controller/BillController.java     web requests -> pages
  service/BillCalculationService.java  validates form, picks calculator
  form/BillForm.java                 raw form text
  calculator/                        TariffCalculator (abstract), Domestic..., Commercial...
  model/                             Consumer, MeterReading, Tariff, TariffSlab, ChargeLine, ElectricityBill, ConnectionType
  exception/InvalidInputException.java
  config/TariffConfig.java
src/main/resources/
  templates/                         home, calculator, tariffs, error, fragments/layout
  static/css/style.css, static/js/app.js
  application.properties
src/test/java/...                    JUnit tests (+ ManualVerification, plain Java)
verification/                        extra checks used during development (Python cross-check, flow test, stand-ins)
Dockerfile, render.yaml              deployment on Render
.github/workflows/build.yml          builds, tests and saves the JAR on GitHub
scripts/run-electricity-bill.bat     Windows launcher
```

## Tests
```
mvn test
```
38 JUnit test methods cover the eight required scenarios. See [docs/TEST_REPORT.md](docs/TEST_REPORT.md).

## Deployment
Uses Docker on Render (`Dockerfile`, `render.yaml`). The app listens on the port in the `PORT` environment variable. Follow [docs/DEPLOYMENT_GUIDE.md](docs/DEPLOYMENT_GUIDE.md).

## Changing the tariff
Edit the constants at the top of `DomesticTariffCalculator.java` or `CommercialTariffCalculator.java`. The Tariff Rates page and the bills update automatically.
