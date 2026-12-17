# Plan: Unified UI tests for Liukuri (ElectricityCostDashboard)

Status: **draft, waiting for review**. Nothing has been implemented yet.

This is a sandbox experiment. The goal is to try the
[Unified API for Vaadin UI tests](https://github.com/parttio/unified-testing-tool) (`org.vaadin.addons:unified-test-*`,
latest release `0.1.0-alpha8`) on a real application. Nothing is pushed to the original repository and no pull request is opened.

## What we start from

| Area | Today |
|---|---|
| Stack | Java 21, Vaadin **24.9.8**, Spring Boot **3.5.9**, Postgres (Spring Data JDBC), Vaadin Charts, add-ons `viritin 2.8.26` and `superfields 0.19.2` |
| Tests | 5 plain JUnit 5 classes in `src/test/java/com/vesanieminen/electricitydashboard`. **None of them touch the UI.** `UtilsTest` has real assertions. `FmiServiceTest` calls the live FMI web service. `NordpoolSpotServiceTest`, `PakastinSpotServiceTest` and `PriceCalculatorServiceTest` are empty or commented out. |
| Test dependencies | `spring-boot-starter-test`, `vaadin-testbench-junit5` (Selenium-based, **unused**) and an `it` Maven profile with Failsafe, but no `*IT` classes |
| Runtime needs | Postgres on `localhost:5456`. External price APIs (Nord Pool, Fingrid, pakastin.fi, sahkotin.fi, spot-hinta.fi), fetched at startup by `Executor`. None of them can be reached from this sandbox. |

### What "migrate the existing tests" means here

The tool's OpenRewrite recipes migrate **UI tests** written for TestBench, Browserless or Dramafinder. This project has none.
Its tests are service and utility unit tests, so there is nothing for the recipes to rewrite. The plan therefore:

1. Runs the tool's dry run (`FindTestClassesToMigrate`) to confirm it, and records the output in the directions document.
2. Keeps the unit tests as plain JUnit tests, moved to JUnit 6 with Spring Boot 4. They are not UI tests, and wrapping them in the Unified API would add nothing.
3. Removes the unused Selenium-based `vaadin-testbench-junit5` dependency (no Selenium, as requested).
4. Writes **new** Unified UI Tests covering the application's main views. This is the real "migration": the project gets UI tests on the unified tool.

## Hard prerequisite: upgrade the application

The tool needs **Vaadin 25.3** and, for `@UnifiedSpringBootTest`, **Spring Boot 4.1**. On an older Vaadin every Unified UI Test fails at
once. So the first real change is the upgrade:

- Vaadin `24.9.8` → `25.3.10`, Spring Boot `3.5.9` → `4.1.3`
- `viritin` 2.8.26 → 3.x and `superfields` 0.19.2 → 0.21.x (the lines built for Vaadin 25)
- Jackson: Spring Boot 4 defaults to Jackson 3. The app uses `com.fasterxml.jackson` (Jackson 2) in a few places, so either keep Jackson 2 explicitly or port those few calls. The smallest change wins.
- Fix whatever else Vaadin 25 breaks (theme loading, `vcf-nav`, `@PWA`, Charts and so on).

**Risk:** Vaadin Charts is a commercial component. Without a license key, dev mode may show a license notice or refuse the chart. If that
blocks the browser tests, the tests will check the non-chart parts of the views and the directions document will say so. No license is
needed for the tests themselves: Browserless and Playwright are free, and Selenium/TestBench is not used.

## Testing tools used

- **Playwright** is the main target: `-Dvaadin.testing.tool=playwright`, using the Chromium already installed in this sandbox (`vaadin.testing.playwright.executable`).
- **Browserless** is the tool's default and runs the *same* tests in the JVM. It is used as a fast first check. A test that only makes sense in a browser gets `@RequiresBrowser`.
- **Selenium is not used**, and `unified-test-selenium` is not added.

## Test environment (deterministic, offline)

- A `test` Spring profile: in-memory H2 in PostgreSQL mode instead of Postgres (`schema.sql` runs on it), `task-scheduling.enabled=false`, and the startup fetches from external APIs turned off.
- A small test-only fixture loads price data from files already in the repository (`src/main/resources/data/nordpool/data.json`, `pakastin/spot.json`, `fingrid/consumption.csv`) into the services' in-memory caches. That way every run shows the same prices.
- If a view reads "now" and the fixture data is old, the fixture shifts the timestamps to today rather than mocking the clock. To be confirmed during implementation.

## Commits (each one reviewable on its own)

| # | Commit | What to review |
|---|---|---|
| 1 | **docs: plan and directions for the unified testing trial** | This file, plus `docs/unified-testing/README.md` (how to run everything, filled in as we go) |
| 2 | **build: upgrade to Vaadin 25.3 and Spring Boot 4.1** | `pom.xml`, add-on versions, compile fixes in `src/main`. No test changes. The app starts with `mvn spring-boot:run`. |
| 3 | **test: move unit tests to JUnit 6 and drop the TestBench (Selenium) dependency** | Removes `vaadin-testbench-junit5`. `FmiServiceTest` (live network) gets `@Tag("network")` and is excluded by default. Adds the dry-run output of `FindTestClassesToMigrate` to the docs. |
| 4 | **test: offline test profile and price-data fixture** | `application-test.properties`, the H2 test dependency, the fixture class, and any small hook needed in `src/main` to turn off startup fetches |
| 5 | **test: add the Unified API and a first smoke test** | BOM `unified-test-bom:0.1.0-alpha8`, `unified-test-spring`, `browserless-test-spring`, `unified-test-browserless`, `unified-test-playwright`, plus the Review Server plugin. A `playwright` Maven profile. One `NavigationTest` that opens each menu entry of `MainLayout` and checks its heading. It runs green on Browserless **and** Playwright. |
| 6 | **test: Unified UI tests for the main views** | One test class per view, scenarios written as User Steps: <br>• **Price list** (`/lista`): today's prices are listed and the current hour is highlighted <br>• **Hourly prices / Daily hourly / Monthly** (`/tuntihinnat`, `/paivatuntihinnat`, `/kuukausihinnat`): the grid is filled, and changing a date or month updates it <br>• **Price calculator** (`/laskuri`): upload the bundled Fingrid `consumption.csv`, enter a spot margin and a fixed price, calculate, and see the cost comparison <br>• **Settings dialog / language**: switch Finnish and English and see the labels change <br>• **Notifications** (`/notifications`): the form validates a price threshold <br>Each test runs on Browserless and Playwright, with `@RequiresBrowser` only where needed (upload or chart rendering, if Browserless can't do it). |
| 7 | **test: product video of the application** | `LiukuriProductVideoTest` using `unified-test-product-video`: a title card, a narrated walk through the chart, the price list and the calculator with callouts, and an outro. Recorded with `-Dvaadin.testing.tool=playwright -Dvaadin.testing.video=on`, with WebVTT captions. If eSpeak NG and ffmpeg can be installed here, a voiced version too. The video file is sent to you in the chat, not committed. |
| 8 | **docs: directions and findings** | `docs/unified-testing/README.md` completed: prerequisites, the commands for each tool, how to read the Unified Report (`mvn unified:review`), how to re-record the video, plus a **findings** section: what worked, rough edges, Browserless vs Playwright differences, bugs worth reporting upstream |

Commits 2 and 6 are the largest. If commit 6 grows, it is split into one commit per view.

## Commands (target state)

```bash
mvn test                                                 # unit tests + Unified UI tests on Browserless
mvn test -Pplaywright                                    # same UI tests in Chromium via Playwright
mvn test -Pplaywright -Dtest=LiukuriProductVideoTest -Dvaadin.testing.video=on   # record the product video
mvn unified:review                                       # browse the last run's Unified Report
```

## Out of scope

- Selenium/TestBench runs, CI workflow files, visual (screenshot) regression.
- Changes to application behaviour beyond what the upgrade and offline testing need.
- Pushing to the original repository, or opening a pull request.
