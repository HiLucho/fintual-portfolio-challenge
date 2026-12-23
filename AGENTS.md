# Repository Guidelines

## Project Structure & Module Organization

Use a conventional Maven layout:

- `src/main/java/`: production code, organized around the portfolio domain.
- `src/test/java/`: JUnit 5 unit tests mirroring production packages.
- `pom.xml`: Java 21, Maven, JUnit 5, and the minimal dependency set.

Keep the domain model small. Prefer packages such as `portfolio.domain` for `Portfolio`, `Stock`, and `Trade`; avoid framework or infrastructure layers until the assignment requires them.

## Build, Test, and Development Commands

- `./mvnw test` — compiles the project and runs all tests using the project wrapper.
- `./mvnw package` — creates the build artifact after tests pass.
- `./mvnw -q test` — runs the same test suite with reduced Maven output.

Do not add Spring Boot or other unnecessary dependencies. The repository should build with Java 21 and a standard Maven installation.

## Coding Style & Naming Conventions

Use four-space indentation, clear Java names, and small cohesive methods. Classes and enums use `PascalCase`; methods, fields, and local variables use `camelCase`; constants use `UPPER_SNAKE_CASE`. Use `BigDecimal` for money and percentages—never `double` or `float` for financial calculations. Make value objects immutable where practical and validate constructor inputs at the boundary.

## Domain and Algorithm Guidelines

`Portfolio` owns stock positions, target allocations, and rebalancing. `Stock` represents a position (symbol and current quantity) and exposes its current price from the latest supplied price. `Trade` is an immutable recommendation containing stock, side (`BUY`/`SELL`), and quantity. Keep market prices external to `Stock`; cash and execution are outside the model.

Rebalancing should compare each holding's current value with its target value, then produce the minimum clear set of purchases and sales needed to close those differences. Fractional shares are allowed, stock quantities use at most eight decimal places, prices are supplied externally, and cash or execution are outside the model. Target allocations must be valid and sum to 100% according to the chosen precision and rounding policy.

## Testing Guidelines

Write deterministic JUnit 5 tests for balanced portfolios, buys, sells, unchanged holdings, zero holdings, invalid allocations, missing prices, rounding, and zero-total-value portfolios. Assert exact `BigDecimal` results using explicit scales or `compareTo`, not binary floating-point comparisons. Keep test names descriptive, for example `rebalance_generatesBuyTradeWhenHoldingIsUnderAllocated`.

## Commit & Pull Request Guidelines

Use concise imperative commit messages, such as `Add portfolio rebalancing model`. Pull requests should explain the domain decisions and rounding assumptions, include the test command used, and call out any unresolved assignment ambiguity. Do not submit implementation before the design proposal is reviewed and approved.
