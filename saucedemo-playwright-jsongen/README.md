# Saucedemo Playwright JSON Auto Code Generator (Java)

This is a runnable Maven project demonstrating:
- JSON-driven **auto code generation** of Playwright Java Page Objects
- Pre-generated Page Objects & utility classes for `https://www.saucedemo.com/v1/`
- A **LoginValidationTest** covering positive and negative login flows

## Requirements
- Java 11+
- Maven 3.8+
- Internet access (Playwright will download browsers on first run)

## Project layout
```
src/main/resources/ui-map.json        # JSON spec for generator
src/main/java/com/tools/UiGenerator  # Generator (reads JSON, writes PO/util/test)
src/main/java/com/demo/sauce/pages   # Pre-generated Page Objects
src/main/java/com/demo/sauce/pages/util  # Pre-generated Utils
src/main/java/com/demo/sauce/tests   # LoginValidationTest
```

## How to run (CLI)
```bash
# From the project root
mvn -q -Dexec.mainClass=com.demo.sauce.tests.LoginValidationTest     org.codehaus.mojo:exec-maven-plugin:3.3.0:java
```

> On first execution Playwright downloads browser binaries; this can take a minute.

## Regenerate code from JSON
If you change `ui-map.json`, re-run the generator to re-create Page Objects, utilities, and a test stub:
```bash
mvn -q -Dexec.mainClass=com.tools.UiGenerator     -Dexec.args="src/main/resources/ui-map.json src/main/java"     org.codehaus.mojo:exec-maven-plugin:3.3.0:java
```

Then run the test again (as above).

## Import into Eclipse
1. *File → Import → Existing Maven Projects* → select this folder.
2. Right-click project → *Run As → Java Application* → pick `LoginValidationTest`.
