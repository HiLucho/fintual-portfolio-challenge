package com.fintual.portfolio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PortfolioTest {
    @Test
    void balancedPortfolioGeneratesNoTrades() {
        Stock apple = new Stock("AAPL", new BigDecimal("10"));
        Stock microsoft = new Stock("MSFT", new BigDecimal("10"));
        Portfolio portfolio = portfolioOf(List.of(apple, microsoft), "0.50", "0.50");

        assertEquals(List.of(), portfolio.rebalance(prices("AAPL", "10", "MSFT", "10")));
    }

    @Test
    void rebalanceGeneratesBuyAndSellTrades() {
        Stock apple = new Stock("AAPL", new BigDecimal("10"));
        Stock microsoft = new Stock("MSFT", new BigDecimal("10"));
        Portfolio portfolio = portfolioOf(List.of(apple, microsoft), "0.75", "0.25");

        List<Trade> trades = portfolio.rebalance(prices("AAPL", "10", "MSFT", "10"));

        assertEquals(2, trades.size());
        assertTrade(trades.get(0), "AAPL", Trade.Side.BUY, "5.00000000");
        assertTrade(trades.get(1), "MSFT", Trade.Side.SELL, "5.00000000");
    }

    @Test
    void convertsValueDifferencesToQuantitiesUsingEachStockPrice() {
        Stock apple = new Stock("AAPL", new BigDecimal("10"));
        Stock microsoft = new Stock("MSFT", new BigDecimal("20"));
        Portfolio portfolio = portfolioOf(List.of(apple, microsoft), "0.50", "0.50");

        List<Trade> trades = portfolio.rebalance(prices("AAPL", "20", "MSFT", "5"));

        assertTrade(trades.get(0), "AAPL", Trade.Side.SELL, "2.50000000");
        assertTrade(trades.get(1), "MSFT", Trade.Side.BUY, "10.00000000");
    }

    @Test
    void returnsTradesInSymbolOrderRegardlessOfInputOrder() {
        Stock microsoft = new Stock("MSFT", new BigDecimal("10"));
        Stock apple = new Stock("AAPL", new BigDecimal("10"));
        Portfolio portfolio = new Portfolio(List.of(microsoft, apple),
                Map.of("AAPL", new BigDecimal("0.75"), "MSFT", new BigDecimal("0.25")));

        List<Trade> trades = portfolio.rebalance(prices("AAPL", "10", "MSFT", "10"));

        assertTrade(trades.get(0), "AAPL", Trade.Side.BUY, "5.00000000");
        assertTrade(trades.get(1), "MSFT", Trade.Side.SELL, "5.00000000");
    }

    @Test
    void zeroCurrentHoldingsWithPositiveTargetAllocationGeneratesBuy() {
        Stock apple = new Stock("AAPL", BigDecimal.ZERO);
        Stock microsoft = new Stock("MSFT", new BigDecimal("10"));
        Portfolio portfolio = portfolioOf(List.of(apple, microsoft), "0.50", "0.50");

        List<Trade> trades = portfolio.rebalance(prices("AAPL", "10", "MSFT", "10"));

        assertEquals(2, trades.size());
        assertTrade(trades.get(0), "AAPL", Trade.Side.BUY, "5.00000000");
        assertTrade(trades.get(1), "MSFT", Trade.Side.SELL, "5.00000000");
    }

    @Test
    void zeroTargetAllocationGeneratesSellForEntirePosition() {
        Stock apple = new Stock("AAPL", new BigDecimal("10"));
        Stock microsoft = new Stock("MSFT", new BigDecimal("10"));
        Portfolio portfolio = portfolioOf(List.of(apple, microsoft), "0", "1");

        List<Trade> trades = portfolio.rebalance(prices("AAPL", "10", "MSFT", "10"));

        assertEquals(2, trades.size());
        assertTrade(trades.get(0), "AAPL", Trade.Side.SELL, "10.00000000");
        assertTrade(trades.get(1), "MSFT", Trade.Side.BUY, "10.00000000");
    }

    @Test
    void zeroTotalValuePortfolioGeneratesNoTrades() {
        Stock apple = new Stock("AAPL", BigDecimal.ZERO);
        Stock microsoft = new Stock("MSFT", BigDecimal.ZERO);
        Portfolio portfolio = portfolioOf(List.of(apple, microsoft), "0.50", "0.50");

        assertEquals(List.of(), portfolio.rebalance(prices("AAPL", "10", "MSFT", "10")));
    }

    @Test
    void roundsOnlyFinalTradeQuantityToEightDecimalsUsingHalfEven() {
        Stock apple = new Stock("AAPL", BigDecimal.ZERO);
        Stock microsoft = new Stock("MSFT", new BigDecimal("2.469135690"));
        Portfolio portfolio = portfolioOf(List.of(apple, microsoft), "0.50", "0.50");

        List<Trade> trades = portfolio.rebalance(prices("AAPL", "1", "MSFT", "1"));

        assertTrade(trades.get(0), "AAPL", Trade.Side.BUY, "1.23456784");
        assertTrade(trades.get(1), "MSFT", Trade.Side.SELL, "1.23456784");
    }

    @Test
    void halfEvenRoundsUpWhenTheRetainedDigitIsOdd() {
        Stock apple = new Stock("AAPL", BigDecimal.ZERO);
        Stock microsoft = new Stock("MSFT", new BigDecimal("2.469135710"));
        Portfolio portfolio = portfolioOf(List.of(apple, microsoft), "0.50", "0.50");

        List<Trade> trades = portfolio.rebalance(prices("AAPL", "1", "MSFT", "1"));

        assertTrade(trades.get(0), "AAPL", Trade.Side.BUY, "1.23456786");
        assertTrade(trades.get(1), "MSFT", Trade.Side.SELL, "1.23456786");
    }

    @Test
    void portfolioAndRebalanceInputsAreNotMutated() {
        Stock apple = new Stock("AAPL", new BigDecimal("10"));
        Stock microsoft = new Stock("MSFT", new BigDecimal("10"));
        List<Stock> stocks = new java.util.ArrayList<>(List.of(apple, microsoft));
        Map<String, BigDecimal> allocations = new java.util.HashMap<>(Map.of("AAPL", new BigDecimal("0.50"),
                "MSFT", new BigDecimal("0.50")));
        Portfolio portfolio = new Portfolio(stocks, allocations);

        stocks.clear();
        allocations.clear();

        assertEquals(2, portfolio.stocks().size());
        assertEquals(2, portfolio.targetAllocations().size());
        assertThrows(UnsupportedOperationException.class, () -> portfolio.rebalance(
                prices("AAPL", "10", "MSFT", "10")).add(null));
    }

    @Test
    void constructorRejectsInvalidAllocationsAndDuplicateStocks() {
        Stock apple = new Stock("AAPL", BigDecimal.ONE);

        assertThrows(IllegalArgumentException.class,
                () -> new Portfolio(List.of(apple), Map.of("AAPL", new BigDecimal("0.90"))));
        assertThrows(IllegalArgumentException.class,
                () -> new Portfolio(List.of(apple, new Stock("AAPL", BigDecimal.ONE)),
                        Map.of("AAPL", BigDecimal.ONE)));
        assertThrows(IllegalArgumentException.class,
                () -> new Portfolio(List.of(apple), Map.of("AAPL", new BigDecimal("1.01"))));
        assertThrows(IllegalArgumentException.class,
                () -> new Portfolio(List.of(apple), Map.of("OTHER", BigDecimal.ONE)));
    }

    @Test
    void rebalanceRejectsMissingUnknownAndInvalidPrices() {
        Stock apple = new Stock("AAPL", BigDecimal.ONE);
        Portfolio portfolio = portfolioOf(List.of(apple), "1");

        assertThrows(IllegalArgumentException.class, () -> portfolio.rebalance(Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> portfolio.rebalance(Map.of("OTHER", BigDecimal.ONE)));
        assertThrows(IllegalArgumentException.class,
                () -> portfolio.rebalance(Map.of("AAPL", BigDecimal.ZERO)));
    }

    @Test
    void portfolioExposesImmutableCollections() {
        Stock apple = new Stock("AAPL", BigDecimal.ONE);
        Portfolio portfolio = portfolioOf(List.of(apple), "1");

        assertThrows(UnsupportedOperationException.class,
                () -> portfolio.stocks().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> portfolio.targetAllocations().put("AAPL", BigDecimal.ZERO));
    }

    private static Portfolio portfolioOf(List<Stock> stocks, String firstAllocation, String secondAllocation) {
        return new Portfolio(stocks, Map.of(
                stocks.get(0).symbol(), new BigDecimal(firstAllocation),
                stocks.get(1).symbol(), new BigDecimal(secondAllocation)));
    }

    private static Portfolio portfolioOf(List<Stock> stocks, String allocation) {
        return new Portfolio(stocks, Map.of(stocks.get(0).symbol(), new BigDecimal(allocation)));
    }

    private static Map<String, BigDecimal> prices(String firstSymbol, String firstPrice,
                                                   String secondSymbol, String secondPrice) {
        return Map.of(firstSymbol, new BigDecimal(firstPrice), secondSymbol, new BigDecimal(secondPrice));
    }

    private static void assertTrade(Trade trade, String symbol, Trade.Side side, String quantity) {
        assertEquals(symbol, trade.stock().symbol());
        assertEquals(side, trade.side());
        assertEquals(0, trade.quantity().compareTo(new BigDecimal(quantity)));
    }
}
