# Unified UI tests: directions

How this project's tests are set up and run with the
[Unified API for Vaadin UI tests](https://github.com/parttio/unified-testing-tool) (`0.1.0-alpha8`).
The plan is in [PLAN.md](PLAN.md). This file is completed as the work goes on.

## Existing tests: migration dry run

The tool ships OpenRewrite recipes that convert TestBench, Browserless and Dramafinder UI tests. Before writing anything, its dry run
lists the test classes a migration would touch:

```bash
./mvnw -U org.openrewrite.maven:rewrite-maven-plugin:6.46.1:dryRun \
  -Drewrite.recipeArtifactCoordinates=org.vaadin.addons:unified-test-rewrite:0.1.0-alpha8 \
  -Drewrite.activeRecipes=org.vaadin.addons.unified.rewrite.FindTestClassesToMigrate \
  -Drewrite.exportDatatables=true
```

Result on this project:

```
[INFO] Applying recipes would make no changes. No patch file generated.
```

There is no `FindTestClassesToMigrate$TestClasses.csv`: none of the five existing test classes is a UI test. They are plain JUnit unit
tests of utilities and services, so they stay plain JUnit tests:

- They run on JUnit 6 (Jupiter 6.0.3, managed by Spring Boot 4.1) without any code change.
- `vaadin-testbench-junit5` (TestBench, Selenium-based) was declared but never used. It is removed.
- `FmiServiceTest` calls the live FMI web service. It is tagged `network` and excluded by default:

```bash
./mvnw test                                           # unit tests, no network
./mvnw test -Dtest.excludedGroups= -Dgroups=network   # only the live-network test
```

## Unified UI tests

### Setup

- `pom.xml` imports `org.vaadin.addons:unified-test-bom:${unified.version}` and adds, at test scope:
  `unified-test-spring`, `browserless-test-spring`, `unified-test-browserless`, `unified-test-playwright` and
  `unified-test-archunit`. No Selenium adapter.
- Every UI test extends `LiukuriUiTest` (`src/test/java/com/vesanieminen/froniusvisualizer/ui`), which holds
  `@UnifiedSpringBootTest`, `@ActiveProfiles("test")` and `@Import(OfflinePriceData.class)`. All test classes share one
  Spring context, which starts the application on a random port, on Browserless too.
- `OfflinePriceData` and `application-test.properties` keep the application offline: H2 instead of Postgres, fixed
  spot prices ending tomorrow, no calls to the price APIs.
- `src/test/resources/junit-platform.properties` holds the Unified settings. It lets two known console errors through
  `hasNoErrors()`: the Ko-fi image from an external CDN, and the 504 Vite answers for outdated pre-bundled deps on the
  first page load in development mode.
- `UnifiedStyleTest` checks the tests against the tool's style rules (ArchUnit).

### Running

```bash
./mvnw test                                   # unit tests + UI tests on Browserless (no browser)
./mvnw test -Pplaywright                      # the same UI tests in Chromium, through Playwright
./mvnw test -Pplaywright -Dtest=NavigationTest
```

Playwright downloads its Chromium on the first run. Where a Chromium is installed already, or where the download is
blocked (as in the sandbox this was written in), point to it:

```bash
./mvnw test -Pplaywright -Dvaadin.testing.playwright.executable=/opt/pw-browsers/chromium-1243/chrome-linux64/chrome
```

Browser runs start Vite in development mode. Stop any `spring-boot:run` of the application first: a second Vite for
the same project fails to start.

### Reading the results

Every run writes its evidence to `target/surefire-reports/unified-evidence/`:

- `summary.md`: the run in a few lines, with its To-dos (failing tests, tests without a check, unnamed controls)
- `<TestClass>/<test>/user-steps.txt`: the scenario as it ran, one User Step per line, with what each action changed
- `report.html`: the Unified Report, one offline page. `./mvnw unified:review` serves it on 127.0.0.1 with working
  Recheck, Replay and "Did you mean" buttons.

### The tests

| Class | Scenario | Browserless | Playwright |
|---|---|---|---|
| `NavigationTest` | Every side navigation entry opens its view, with no error logged (11 runs) | ✔ | ✔ |
| `PriceListTest` | Today's and tomorrow's prices, the current quarter hour marked, its price with VAT | ✔ | ✔ |
| `HourlyPricesTest` | The last week's average per hour; narrowing the period to today | ✔ | ✔ |
| `DailyHourlyPricesTest` | Hourly averages by weekday, with weekday and weekend columns | ✔ | ✔ |
| `MonthlyPricesTest` | This month's average next to the same month last year | ✔ | ✔ |
| `PriceCalculatorTest` | Upload a Datahub consumption export, calculate, see the monthly consumption | ✔ | ✔ |
| `LanguageTest` | Switch to Finnish and back (`@RequiresBrowser`: cookie + page reload) | skipped | ✔ |

Expected values come from the data, not from today's numbers pasted into the test: prices from the services that
`OfflinePriceData` filled, consumption summed from the uploaded CSV file itself.

Not covered: the Notifications view. Its form shows only once the browser grants a Web Push subscription (a service
worker and a push service), which neither Browserless nor a headless browser gives. The chart views are only opened by
`NavigationTest`: what a Highcharts chart draws is not something the Unified API reads.
