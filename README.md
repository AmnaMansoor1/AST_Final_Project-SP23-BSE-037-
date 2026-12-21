# AST Final Project — Part A: Cucumber Shopping Cart

## Project overview

This repository contains the Part A Cucumber project for the Automated Software Testing course. It tests the business rules of a Java shopping-cart application using Behaviour-Driven Development (BDD), Gherkin feature files, Cucumber, JUnit 5, and Maven.

The application logic is implemented separately from the Cucumber step definitions. This keeps the shopping-cart rules independent of the test scenarios.

## Project location

The Maven project is located at:

```text
part-a-cucumber/shopping-cart-cucumber/
```

## Technologies

- Java (compiled with Java 17 language/API compatibility)
- Maven
- Cucumber JVM 7
- JUnit 5 / JUnit Platform
- PicoContainer for scenario-scoped shared state
- Gherkin

## Shopping-cart rules covered

The cart contains the following products:

| Product | Unit price |
|---|---:|
| Pen | $2.00 |
| Notebook | $5.00 |
| Backpack | $40.00 |
| Headphones | $60.00 |

The tests cover adding products, increasing quantities when the same product is added again, removing products, subtotal and total calculations, quantity validation, discount codes, and shipping calculations. A maximum quantity of 10 is allowed for each product.

Discount and shipping rules covered by the scenarios:

- `SAVE10` applies a 10% discount.
- `SAVE20` applies a 20% discount when the subtotal meets the $100 minimum.
- An unsupported discount code produces the error `Invalid code`.
- Shipping costs $5.00 when the discounted subtotal is below $50.00 and is free when it is $50.00 or more.

## Project structure

```text
shopping-cart-cucumber/
├── reports/
│   ├── cucumber.html
│   └── cucumber.json
├── src/
│   ├── main/java/shop/
│   │   └── Cart.java
│   └── test/
│       ├── java/shop/
│       │   ├── RunCucumberTest.java
│       │   └── steps/
│       │       ├── CartSteps.java
│       │       ├── Hooks.java
│       │       └── World.java
│       └── resources/
│           ├── features/
│           │   └── cart.feature
│           └── junit-platform.properties
└── pom.xml
```

## Requirements

Install:

1. Java 17 or later.
2. Apache Maven 3.9 or later.

Check that Java and Maven are available in a terminal:

```powershell
java -version
mvn -version
```

## Run the tests

Open a terminal at the repository root, then enter the Maven project directory:

```powershell
cd part-a-cucumber/shopping-cart-cucumber
```

Run the complete Cucumber test suite:

```powershell
mvn clean test
```

The current completed suite contains 18 scenario executions, including the seven examples in the Scenario Outline. The latest full run completed successfully with 18 tests, zero failures, zero errors, and zero skipped scenarios.

## Run selected scenarios using tags

Tags are defined in `cart.feature`. The `@regression` tag is applied at Feature level, so all scenarios in this feature inherit it. Individual scenarios also carry `@smoke` or `@negative` where appropriate.

Run smoke scenarios:

```powershell
mvn test "-Dcucumber.filter.tags=@smoke"
```

Run regression scenarios:

```powershell
mvn test "-Dcucumber.filter.tags=@regression"
```

Run negative scenarios:

```powershell
mvn test "-Dcucumber.filter.tags=@negative"
```

Run regression scenarios while excluding negative scenarios:

```powershell
mvn test "-Dcucumber.filter.tags=@regression and not @negative"
```

## Test design features demonstrated

- **Background:** common cart setup is shared by scenarios in the feature.
- **Scenario Outline and Examples:** the discount/shipping scenario is executed with seven sets of example data.
- **DataTable:** multiple products and quantities are supplied in a table and read using `DataTable.asMaps()`.
- **Custom ParameterType:** a custom `{money}` parameter converts dollar-formatted values such as `$49.00` into `BigDecimal` values.
- **Hooks:** `@Before`, `@After`, and `@AfterStep` initialize and clean up scenario state and log failure details.
- **PicoContainer / World:** a scenario-scoped `World` object shares the cart and scenario data between step definitions and hooks.
- **Tags:** `@smoke`, `@regression`, and `@negative` allow selected scenarios to be run.

## Test reports

Cucumber report plugins are configured in:

```text
src/test/resources/junit-platform.properties
```

After running `mvn clean test`, the reports are generated at:

```text
reports/cucumber.html
reports/cucumber.json
```

Open the HTML report in a browser from the Maven project directory:

```powershell
start .\reports\cucumber.html
```

The HTML report provides a visual view of feature and scenario results. The JSON report stores the execution data in a structured format.

## Screenshots

Add the required assignment evidence screenshots to the repository's `screenshots/` folder. These should include the undefined-step output, successful test execution, tag-filtered test runs, and the generated HTML report.

## Notes

The report files are generated when the test suite runs. The `target/` directory is Maven build output and does not need to be committed. This README documents the completed Part A Cucumber work; other assignment parts should be documented when they are completed.
