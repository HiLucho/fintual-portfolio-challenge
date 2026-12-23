package com.fintual.portfolio;

import java.math.BigDecimal;

/**
 * An immutable recommendation to buy or sell a positive quantity of a stock.
 */
public final class Trade {
    public enum Side {
        BUY,
        SELL
    }

    private final Stock stock;
    private final Side side;
    private final BigDecimal quantity;

    public Trade(Stock stock, Side side, BigDecimal quantity) {
        this.stock = requireNonNull(stock, "Trade stock must not be null");
        this.side = requireNonNull(side, "Trade side must not be null");
        if (quantity == null || quantity.signum() <= 0) {
            throw new IllegalArgumentException("Trade quantity must be positive");
        }
        if (side == Side.SELL && quantity.compareTo(stock.currentQuantity()) > 0) {
            throw new IllegalArgumentException("Sell quantity cannot exceed current quantity held for stock '"
                    + stock.symbol() + "'");
        }
        this.quantity = quantity;
    }

    public Stock stock() {
        return stock;
    }

    public Side side() {
        return side;
    }

    public BigDecimal quantity() {
        return quantity;
    }

    private static <T> T requireNonNull(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
