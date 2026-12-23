package com.fintual.portfolio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TradeTest {
    @Test
    void constructorRejectsNonPositiveQuantities() {
        Stock stock = new Stock("AAPL", BigDecimal.ONE);

        assertThrows(IllegalArgumentException.class,
                () -> new Trade(stock, Trade.Side.BUY, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new Trade(stock, Trade.Side.SELL, new BigDecimal("-1")));
    }

    @Test
    void allowsSellingTheFullCurrentPosition() {
        Stock stock = new Stock("AAPL", new BigDecimal("10"));

        assertDoesNotThrow(() -> new Trade(stock, Trade.Side.SELL, new BigDecimal("10")));
    }

    @Test
    void rejectsSellingMoreThanTheCurrentPosition() {
        Stock stock = new Stock("AAPL", new BigDecimal("10"));

        assertThrows(IllegalArgumentException.class,
                () -> new Trade(stock, Trade.Side.SELL, new BigDecimal("10.00000001")));
    }
}
