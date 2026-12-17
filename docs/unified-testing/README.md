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
