# Portfolio Rebalancer

Small Java 21/Maven solution for calculating the stock purchases and sales required to reach target portfolio allocations.

## Domain model

- `Stock` is an immutable stock position containing a symbol and current share quantity. It does not store market data. Its `currentPrice(latestAvailablePrice)` method validates and returns the price supplied externally for the current calculation.
- `Portfolio` owns the stock positions and a target allocation ratio for each symbol. It is immutable and does not change when `rebalance` is called.
- `Trade` is an immutable `BUY` or `SELL` recommendation containing a stock and a positive share quantity.

Cash, fees, taxes, slippage, order execution, and external market-data services are intentionally outside the model.

## Algorithm

For every stock, the portfolio calculates current value as `quantity * latest price`. It sums those values, calculates each target value as `total value * target allocation`, and converts the difference between target and current value into shares using the latest price. Positive differences produce buys; negative differences produce sells. Trades are returned sorted by stock symbol. A portfolio whose total current value is zero produces no trades because cash is not modeled.

Allocations are ratios between `0` and `1` and must sum exactly to `1.00`. Every stock must have a matching allocation and latest price.

## Precision policy

All financial values use `BigDecimal`. Intermediate calculations are not rounded. Stock quantities must be representable with at most eight decimal places, and final trade quantities are rounded to eight decimal places with `RoundingMode.HALF_EVEN`; quantities that round to zero are omitted. This prevents a rounded sell from exceeding the held position. Fractional shares are allowed, so the policy may leave a minimal residual allocation difference.

## Running tests

```bash
./mvnw test
```

The project uses JUnit 5 and has no runtime dependencies or framework requirements beyond Java 21. The wrapper downloads Maven 3.9.11 into the local Maven cache when needed.

To verify the environment and run the complete suite from a clean checkout:

```bash
java -version
./mvnw -version
./mvnw clean test
```

The project targets Java 21 and requires a JDK 21 or newer. On Windows, use `mvnw.cmd clean test` instead.
