package com.fintual.portfolio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An immutable collection of stock positions and their target allocations.
 */
public final class Portfolio {
    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final int TRADE_QUANTITY_SCALE = 8;
    private static final RoundingMode TRADE_QUANTITY_ROUNDING = RoundingMode.HALF_EVEN;

    private final List<Stock> stocks;
    private final Map<String, BigDecimal> targetAllocations;

    public Portfolio(Collection<Stock> stocks, Map<String, BigDecimal> targetAllocations) {
        if (stocks == null || stocks.isEmpty()) {
            throw new IllegalArgumentException("Portfolio must contain at least one stock");
        }
        if (targetAllocations == null) {
            throw new IllegalArgumentException("Target allocations must not be null");
        }

        List<Stock> copiedStocks = new ArrayList<>(stocks);
        Set<String> symbols = new HashSet<>();
        for (Stock stock : copiedStocks) {
            if (stock == null) {
                throw new IllegalArgumentException("Portfolio stocks must not contain null values");
            }
            if (!symbols.add(stock.symbol())) {
                throw new IllegalArgumentException("Duplicate stock symbol: " + stock.symbol());
            }
        }
        copiedStocks.sort(Comparator.comparing(Stock::symbol));

        Map<String, BigDecimal> copiedAllocations = new HashMap<>(targetAllocations);
        if (!symbols.equals(copiedAllocations.keySet())) {
            throw new IllegalArgumentException("Target allocations must match portfolio stock symbols exactly");
        }

        BigDecimal allocationSum = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> entry : copiedAllocations.entrySet()) {
            BigDecimal allocation = entry.getValue();
            if (allocation == null || allocation.signum() < 0 || allocation.compareTo(ONE) > 0) {
                throw new IllegalArgumentException(
                        "Target allocation for stock '" + entry.getKey() + "' must be between 0 and 1");
            }
            allocationSum = allocationSum.add(allocation);
        }
        if (allocationSum.compareTo(ONE) != 0) {
            throw new IllegalArgumentException("Target allocations must sum exactly to 1.00");
        }

        this.stocks = List.copyOf(copiedStocks);
        this.targetAllocations = Map.copyOf(copiedAllocations);
    }

    public List<Stock> stocks() {
        return stocks;
    }

    public Map<String, BigDecimal> targetAllocations() {
        return targetAllocations;
    }

    /**
     * Calculates rebalance recommendations from externally supplied latest prices.
     * The portfolio itself is never mutated.
     */
    public List<Trade> rebalance(Map<String, BigDecimal> latestPrices) {
        validateLatestPrices(latestPrices);

        BigDecimal totalValue = BigDecimal.ZERO;
        Map<String, BigDecimal> pricesBySymbol = new HashMap<>();
        for (Stock stock : stocks) {
            BigDecimal price = stock.currentPrice(latestPrices.get(stock.symbol()));
            pricesBySymbol.put(stock.symbol(), price);
            totalValue = totalValue.add(stock.currentQuantity().multiply(price));
        }

        // With no current value there is no value to rebalance. Cash is out of scope.
        if (totalValue.signum() == 0) {
            return List.of();
        }

        List<Trade> trades = new ArrayList<>();
        for (Stock stock : stocks) {
            BigDecimal price = pricesBySymbol.get(stock.symbol());
            BigDecimal currentValue = stock.currentQuantity().multiply(price);
            BigDecimal targetValue = totalValue.multiply(targetAllocations.get(stock.symbol()));
            BigDecimal valueDifference = targetValue.subtract(currentValue);

            if (valueDifference.signum() == 0) {
                continue;
            }

            BigDecimal tradeQuantity = valueDifference.abs()
                    .divide(price, TRADE_QUANTITY_SCALE, TRADE_QUANTITY_ROUNDING);
            if (tradeQuantity.signum() == 0) {
                continue;
            }

            Trade.Side side = valueDifference.signum() > 0 ? Trade.Side.BUY : Trade.Side.SELL;
            trades.add(new Trade(stock, side, tradeQuantity));
        }
        return List.copyOf(trades);
    }

    private void validateLatestPrices(Map<String, BigDecimal> latestPrices) {
        if (latestPrices == null) {
            throw new IllegalArgumentException("Latest prices must not be null");
        }
        Set<String> expectedSymbols = targetAllocations.keySet();
        if (!expectedSymbols.equals(latestPrices.keySet())) {
            throw new IllegalArgumentException("Latest prices must match portfolio stock symbols exactly");
        }
    }
}
