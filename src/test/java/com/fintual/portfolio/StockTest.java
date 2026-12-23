package com.fintual.portfolio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StockTest {
    @Test
    void currentPriceReturnsTheExternallySuppliedLatestPrice() {
        Stock stock = new Stock("AAPL", new BigDecimal("2"));

        assertEquals(new BigDecimal("185.25"), stock.currentPrice(new BigDecimal("185.25")));
    }

    @Test
    void currentPriceRejectsNullZeroAndNegativePrices() {
        Stock stock = new Stock("AAPL", BigDecimal.ONE);

        assertThrows(IllegalArgumentException.class, () -> stock.currentPrice(null));
        assertThrows(IllegalArgumentException.class, () -> stock.currentPrice(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> stock.currentPrice(new BigDecimal("-1")));
    }

    @Test
    void constructorRejectsBlankSymbolsAndNegativeQuantities() {
        assertThrows(IllegalArgumentException.class, () -> new Stock(" ", BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> new Stock("AAPL", new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class,
                () -> new Stock("AAPL", new BigDecimal("1.000000001")));
    }
}
