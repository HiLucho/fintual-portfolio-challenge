package com.fintual.portfolio;

import java.math.BigDecimal;

/**
 * An immutable stock position. Market prices are deliberately not stored here:
 * they are supplied by the caller when the portfolio is rebalanced.
 */
public final class Stock {
    private static final int MAX_QUANTITY_SCALE = 8;

    private final String symbol;
    private final BigDecimal currentQuantity;

    public Stock(String symbol, BigDecimal currentQuantity) {
        this.symbol = requireNonBlank(symbol, "Stock symbol must not be blank");
        this.currentQuantity = requireNonNegative(currentQuantity, "Stock quantity must not be negative");
    }

    public String symbol() {
        return symbol;
    }

    public BigDecimal currentQuantity() {
        return currentQuantity;
    }

    /**
     * Returns the latest externally supplied price after validating it.
     * A Stock has position data only; it does not fetch or cache market data.
     */
    public BigDecimal currentPrice(BigDecimal latestAvailablePrice) {
        if (latestAvailablePrice == null || latestAvailablePrice.signum() <= 0) {
            throw new IllegalArgumentException("Latest price for stock '" + symbol + "' must be positive");
        }
        return latestAvailablePrice;
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static BigDecimal requireNonNegative(BigDecimal value, String message) {
        if (value == null || value.signum() < 0) {
            throw new IllegalArgumentException(message);
        }
        if (value.stripTrailingZeros().scale() > MAX_QUANTITY_SCALE) {
            throw new IllegalArgumentException("Stock quantity must have at most 8 decimal places");
        }
        return value;
    }
}
