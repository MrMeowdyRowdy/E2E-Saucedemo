# E2E-Saucedemo

UI end-to-end tests for [saucedemo.com](https://www.saucedemo.com), written with Serenity BDD (Screenplay pattern) and Cucumber.

[![E2E](https://github.com/MrMeowdyRowdy/E2E-Saucedemo/actions/workflows/e2e.yml/badge.svg)](https://github.com/MrMeowdyRowdy/E2E-Saucedemo/actions/workflows/e2e.yml)
[Latest report](https://mrmeowdyrowdy.github.io/E2E-Saucedemo/)

## What it tests

Core flows of the Sauce Demo shop: login, cart, sorting, checkout and logout. Failures assert the exact error text; sorting asserts the whole displayed order; checkout asserts that the overview adds up (sum of item prices = item total, item total + tax = total).

| Feature | Scenarios | Tags |
|---|---|---|
| `purchase_flow` : log in, add two items, check out, see the confirmation | 1 | `@smoke` `@regression` |
| `login` : locked-out user | 1 | `@smoke` `@regression` |
| `login` : wrong password, empty username, empty password | 3 | `@regression` |
| `cart` : add items, badge count, cart contents, remove, badge hides | 3 | `@regression` |
| `sorting` : price low to high, name Z to A | 2 | `@regression` |
| `checkout` : missing first name, missing postal code, price arithmetic | 3 | `@regression` |
| `logout` : back to the login page | 1 | `@regression` |
| `known_issues` : `problem_user` bugs (below) | 3 | `@known-issue` |

Totals: 2 `@smoke`, 14 `@regression`, 3 `@known-issue` (not part of the default run).

## Design choices

- **Screenplay instead of page objects.** Tests describe what an actor does (tasks) and what the actor checks (questions); the page details live in separate UI targets. Steps stay readable and tasks are reusable.
- **Layers** (all under `src/test/java/org/example/`):
  - `ui/` : targets (locators) per page.
  - `tasks/` : `OpenLoginPage`, `LoginWithCredentials`, `AddProductToCart`, `RemoveProductFromCart`, `SortProducts`, `OpenCart`, `EnterCheckoutDetails`, `CompleteCheckout`, `Logout`.
  - `questions/` : `ShownError`, `CartBadge`, `CartContents`, `ProductList`, `OrderSummary`, `PurchaseSuccess` (and `Money`, which parses prices with `BigDecimal`, never floating point).
  - `steps/` : Cucumber step definitions (`SauceDemoSteps`) that only call tasks and questions.
  - `runners/` : `CucumberTestSuite`, the JUnit Platform suite; tags, glue and parallelism are in `src/test/resources/junit-platform.properties`.
- **Features** are in `src/test/resources/features/`, one file per area.
- **Tags.** `@smoke` is the fast core (a valid purchase and one login failure). `@regression` is everything that must stay green. `@known-issue` is kept apart on purpose.
- **Known-issue policy.** The `problem_user` account has planted bugs. Those scenarios assert the buggy behaviour as it is today, so they pass while the bug exists and fail the day the site is fixed. The suite excludes `@known-issue` by default, so a deliberate site bug never turns the main build red.
  - Every product shows the same image.
  - Sorting by name (Z to A) does not reorder the list.
  - The last name cannot be entered at checkout, so the form fails with "Last Name is required".
- **Browser config lives in `serenity.conf`**, not in the pom or the workflow, so local runs and CI behave the same: headless Chrome at 1440x900, `--no-sandbox --disable-dev-shm-usage` for CI containers, and Chrome prefs plus `--disable-features=PasswordLeakDetection` that stop the leaked-password popup (the shared demo password would otherwise block clicks). The `headed` environment turns headless off for debugging.
- **Four scenarios at a time**, each in its own browser. Saucedemo keeps its state in the browser, so scenarios share nothing. Starting browsers and loading pages is most of the run time, which is why this cuts the suite to less than half; the screenshots cost nothing measurable and stay.
- **Waits follow the page, not the clock.** Lookups wait up to 5 s for an element. A check that something is *absent* asks without that wait and repeats until it holds, so it does not cost 5 s each time it passes.
- **Reports** come from the Serenity Maven plugin, with a screenshot after each action. The suite runs in Maven's `integration-test` phase, the report is written next, and `verify` judges the result last, so a red run still has a report. Failsafe is the judge, with `serenity:check` beside it: an undefined step fails the build.

## Run it

Prerequisites: Java 17 or newer, Google Chrome, internet access. Maven is not needed; the wrapper downloads it.

```bash
./mvnw verify                                   # default run: everything except @known-issue, headless
./mvnw verify -Dcucumber.filter.tags="@smoke"   # fast core only
./mvnw verify -Dcucumber.filter.tags="@known-issue"   # the problem_user bugs
./mvnw verify -Denvironment=headed              # visible browsers for debugging
./mvnw verify -Dcucumber.execution.parallel.enabled=false   # one scenario at a time
```

On Windows use `mvnw.cmd`. The report is written to `target/site/serenity/index.html`.

## CI

`.github/workflows/e2e.yml` runs `./mvnw -B verify` on GitHub Actions on every push and pull request to `master`, nightly at 05:00 UTC, and on demand (`workflow_dispatch`). On `master` the Serenity report is published to GitHub Pages, even when tests failed: [mrmeowdyrowdy.github.io/E2E-Saucedemo](https://mrmeowdyrowdy.github.io/E2E-Saucedemo/). On pull requests it is a build artifact, kept for 7 days.

## Findings

- Saucedemo's shared demo password triggers Chrome's leaked-password popup, which can block clicks. The Chrome prefs in `serenity.conf` disable it.
- Serenity 4.x needs the matching `serenity-cucumber` and `serenity-maven-plugin` versions; they all use the single `serenity.version` property in `pom.xml`.
- Chrome can reload its certificate verifier shortly after a fresh start and cancels the requests in flight (`net::ERR_CERT_VERIFIER_CHANGED`). When that hits the app's only script, the login page stays blank. With four browsers starting at once it hit about one scenario per run. `OpenLoginPage` loads the page again for that one browser error and for nothing else.
- The side menu hides itself 500 ms after the products page appears (a timer in react-burger-menu). If the menu button is clicked at that very moment, the menu is open but stays invisible. `Logout` waits until the menu has finished closing.
