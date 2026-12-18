# Unified UI tests: directions

How this project's tests are set up and run with the
[Unified API for Vaadin UI tests](https://github.com/parttio/unified-testing-tool) (`0.1.0-alpha8`).
The plan is in [PLAN.md](PLAN.md). The trial's outcome is under [Findings](#findings).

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

## Prerequisite: Vaadin 25.3 and Spring Boot 4.1

The Unified API needs Vaadin 25.3 and Spring Boot 4.1; the project was on Vaadin 24.9 and Spring Boot 3.5. The
upgrade, in its own commit, took:

- Vaadin 25.3.10, Spring Boot parent 4.1.3, superfields 0.21.2, viritin 3.9.1.
- `spring-boot-jackson2`: the code uses Jackson 2 (`com.fasterxml`), and Spring Boot 4 defaults to Jackson 3.
- `org.jetbrains:annotations` (provided): it no longer comes transitively.
- `MainLayout`: `AppLayout.afterNavigation()` is gone; it implements `AfterNavigationObserver`.
- `DailyHourlyPricesView`: Grid's `setClassNameGenerator` is now `setPartNameGenerator`.
- Lumo: `@StyleSheet(Lumo.UTILITY_STYLESHEET)` on `Application` in place of `lumoImports` in `theme.json`, and the
  `themeComponentStyles` feature flag for the theme's component styles.
- Highcharts' removed `useUTC` option, and a `process` declaration in `sw.ts`, for the TypeScript check of the
  frontend build.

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
| `LiukuriProductVideoTest` | The product video: chart, column charts, list, then the calculator with fixed, transfer and locked prices (`@RequiresTestingTool(PLAYWRIGHT)`) | skipped | ✔ |

Expected values come from the data, not from today's numbers pasted into the test: prices from the services that
`OfflinePriceData` filled, consumption summed from the uploaded CSV file itself.

Not covered: the Notifications view. Its form shows only once the browser grants a Web Push subscription (a service
worker and a push service), which neither Browserless nor a headless browser gives. The chart views are only opened by
`NavigationTest`: what a Highcharts chart draws is not something the Unified API reads.

## Continuous integration

`.github/workflows/ui-tests.yml` runs on every pull request and every push to `main`:

| Job | What it runs |
|---|---|
| Browserless | `./mvnw test`: the unit tests and the UI tests, without a browser |
| Playwright desktop / tablet / phone | The UI tests in Chromium at `1280x720`, `768x1024` and `375x667`, with the layout checks and their screenshots on |
| Compare the runs | `CompareRuns` on the four runs: Playwright against Browserless, and tablet and phone against desktop |
| Product video | Records `LiukuriProductVideoTest` and voices it with Piper's public-domain "ljspeech" voice, through the tool's `voice-product-video` action |

Each job puts its summary on the run's page, and uploads its evidence: `unified-evidence-*`, `unified-comparison`
(open `comparison/report.html`, with `evidence/` beside it) and `product-video`. In a pull request the summaries also
diff each changed scenario's User Steps against the last run on `main`, once `main` has one.

The tool's guide runs the Viewport Comparison weekly rather than on every build. Here it runs on every pull request,
for the trial; for day-to-day use, move the tablet and phone runs to a `schedule:` trigger.

### Viewport Comparison

The same tests at every size, with no `@Viewport` in them:

- On a phone the side navigation is in a closed overlay drawer. `LiukuriUiTest.menuItem(page, label)` opens it as a
  user does, with `page.find(UnifiedAppLayout.class).openDrawer()`, which does nothing where the drawer is open.
- On a phone and a tablet the opened drawer covers the navbar's language button: the tool says so (`Found behind the
  AppLayout drawer`), and `LanguageTest` closes the drawer first when it is an overlay. The comparison shows that
  extra step as where the runs part.
- The layout checks report one finding: on a phone the Calculator page scrolls sideways by 136 px.

`NotificationService`'s hourly job made a test fail when it ran at the top of the hour, on H2. Its cron is now the
`notifications.cron` property, with the same default, and the test profile turns it off (`-`).

## Product video

`LiukuriProductVideoTest` records [`product-video-script.md`](product-video-script.md), the English script made
from the Finnish talk *Liukuri Live 26.1.2024*: title cards, narration lines drawn as captions, callouts on the
components each line talks about, and a closing card. It is also a test: it checks every view it opens and the
calculator's results, and without video it runs as a plain test of the same journey.

It runs on Playwright only (`@RequiresTestingTool(TestingTool.PLAYWRIGHT)`): it types into the calculator's price
fields and clicks the chart's zoom buttons through Playwright, and on Browserless the calculator's options cannot be
ticked (see the findings). The CI's viewport matrix leaves it out: at phone size the chart's zoom buttons fold into a
menu, and the video is a desktop story; the "Product video" job records it at 1280 × 720.

Record it in Chromium:

```bash
./mvnw test -Pplaywright -Dvaadin.testing.video=on -Dtest=LiukuriProductVideoTest
```

It writes `target/product-videos/liukuri.webm` and its captions, `liukuri.vtt`, besides the test's
`video.webm` in its evidence directory. Check that the test passed before using the video: a failing run's video ends
on the failure.

A voice can be added from the captions with the tool's script, which speaks each line at its time with a local
speech engine and joins it with ffmpeg:

```bash
sudo apt-get install -y espeak-ng ffmpeg
python3 <unified-testing-tool>/scripts/voice_product_video.py target/product-videos/liukuri.webm --voice en-us
# -> target/product-videos/liukuri.voiced.webm
```

`--engine piper --voice <model>.onnx` gives a natural voice, with a Piper model downloaded beforehand (the sandbox
could not reach the models' host, so the delivered video uses eSpeak NG). To share it where WebM does not play:
`ffmpeg -i liukuri.voiced.webm -c:v libx264 -pix_fmt yuv420p -c:a aac liukuri.mp4`.

Writing it, what made the difference:

- `annotate(component, text, Duration.ZERO)` followed by `narrate(...)`: the callout and its caption appear
  together. With the default hold, the callout is held alone first, under the previous caption.
- Captions at the bottom (the default). At the top they cover the chart view's price figures and their callouts.
- A callout does not scroll: the grid of results and the upload sit below the fold, so the test scrolls them into
  view through the Playwright escape hatch, `component.tryUnwrap(Locator.class).ifPresent(Locator::scrollIntoViewIfNeeded)`,
  which does nothing on Browserless.
- `page.findComponent(Chart.class)` puts a callout on a component that has no Unified wrapper; so do
  `findComponent(BarChartTemplate.class)` for the Lit column charts and `findComponent(CheckboxGroup.class)`.
- Pacing for a voice: `narrate(text)` holds a line for its reading time, and a synthetic voice takes longer,
  more so with numbers. Consecutive lines then pile up behind each other (`voice_product_video.py` reported 18 of 41
  lines running past their cue). The test's `say(video, text)` holds each line a third longer, and the one line made
  of numbers holds 7 s: then every line fits.
- What the Unified API does not reach goes through the escape hatch, in a named `page.step(...)` so it still reads
  as a user step: the superfields price inputs (`page.unwrap(Page.class).getByRole(TEXTBOX, name)`, `fill`, Tab) and
  the Highcharts zoom buttons (`chart.unwrap(Locator.class).locator(".highcharts-range-selector-buttons ...")`).
- The calculator's help embeds Fingrid Datahub screenshots, so the Datahub steps of the talk are shown by scrolling
  to the help's step texts, without leaving the application.
- `OfflinePriceData` also seeds Fingrid production data (the bundled October 2022 sample, shifted to this week), so
  the chart shows production instead of "Fingrid API is down currently".

## Findings

What the trial showed, for this application:

**Worked well**

- The same tests run on Browserless and on Playwright, without code differences: 37 of 39 tests on both
  (`./mvnw test`: 39 run, 3 skipped: `LanguageTest`, `LiukuriProductVideoTest` and an existing `@Disabled` unit test;
  `-Pplaywright`: 39 run, 1 skipped, the `@Disabled` one).
- Browserless runs are fast (the whole UI suite in seconds after Spring starts), so they suit the everyday loop;
  Playwright covers what needs a browser.
- `@ParameterizedTest` with a `UnifiedPage` parameter: `NavigationTest` checks the 11 menu entries in one method.
- When a finder misses, the "Did you mean" and View Diff suggestions name the near matches and what the view holds,
  which made each fix quick (for example the price list's "Current" marker, which only has an aria-label).
- The evidence (`user-steps.txt`, `summary.md`, `report.html`) reads as the scenario a user ran.
- The product video comes out of a passing test, so it stays in step with the application.

**Limits met**

All of them are filed in the tool's tracker under
[parttio/unified-testing-tool#1198](https://github.com/parttio/unified-testing-tool/issues/1198), one sub-issue each.

- Migration: the OpenRewrite recipes had nothing to convert. The project had no UI tests, only plain unit tests, and
  an unused TestBench dependency. The dry run also logged 134 recipe warnings unrelated to this project.
- Version floor: the tool needs Vaadin 25.3 and Spring Boot 4.1, so trying it first meant a framework upgrade.
- Changing language sets a cookie and reloads the page, which Browserless does not support: `LanguageTest` is
  `@RequiresBrowser`.
- The superfields `SuperDoubleField` ("Spot margin", the calculator's price inputs) is not a component the Unified
  finders know: it passes its label to the `SuperTextField` inside it, so `UnifiedCustomField.withLabel(...)` and
  `findComponent(SuperDoubleField.class).withLabel(...)` find nothing, while
  `findComponent(SuperTextField.class).withLabel("Fixed price")` works on both tools. The product video types into
  them through Playwright. ([#1203](https://github.com/parttio/unified-testing-tool/issues/1203))
- Tool bug, Browserless: `UnifiedCheckbox.withLabel("Fixed price").check()` on an option of a `CheckboxGroup` ticks
  the checkbox but leaves the group's value unchanged (the calculator's options stayed `[SPOT]`), and reports no
  error; the calculation then leaves the ticked options out. On Playwright the same code works.
  ([#1199](https://github.com/parttio/unified-testing-tool/issues/1199))
- `findComponent(Image.class).withAccessibleName("Liukuri")` finds no image with `alt="Liukuri"`, and the Findable
  View does not list images; `withAttribute("alt", "Liukuri")` finds it.
  ([#1200](https://github.com/parttio/unified-testing-tool/issues/1200))
- `ArchUnit`'s Unified style rule (`UnifiedStyleTest`) caught the product video using Playwright under
  `@RequiresBrowser`: a test that unwraps a tool's types must say so with `@RequiresTestingTool`.
- Accessibility findings: the date pickers inside a `DateTimePicker` are reported as unnamed controls. Browserless
  also reports an unnamed combo box on the About view, while Playwright does not.
- Locale: the UI follows the request locale, which is en-US in both tools. Expected dates and numbers are formatted
  in that locale.
- Development mode: the first browser page load can log Vite 504 errors for outdated pre-bundled dependencies, and
  the external Ko-fi image fails offline. Both are let through `hasNoErrors()` in `junit-platform.properties`.
- At phone size the Calculator page scrolls sideways by 136 px (a Layout Finding of the Viewport Comparison).
- Chart contents (Highcharts) are not read by the Unified API: the chart views are only checked for opening without
  errors.
