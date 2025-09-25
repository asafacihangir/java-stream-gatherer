package org.phoenix.gatherer._04_gatherer_windowsliding;

import java.util.*;
import java.util.stream.*;
import java.time.LocalDate;

public class StockTechnicalAnalysis {
    
    record PriceData(
        LocalDate date,
        String symbol,
        double open,
        double close,
        double low,
        double high,
        long volume
    ) {}
    
    record TechnicalIndicator(
        LocalDate date,
        double price,
        double ma5,  // 5-day moving average
        double volatility,
        String signal,
        double potentialProfit
    ) {}
    
    public static void main(String[] args) {
        // Simulate 30 days of stock price data
        List<PriceData> prices = generatePriceData("GARAN", 30, 45.50);
        
        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║              GARAN STOCK TECHNICAL ANALYSIS REPORT             ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
        
        // Calculate moving average with 5-day sliding window
        List<TechnicalIndicator> indicators = prices.stream()
            .gather(Gatherers.windowSliding(5))
            .map(window -> {
                PriceData lastDay = window.get(window.size() - 1);
                
                // 5-day average
                double average = window.stream()
                    .mapToDouble(p -> p.close)
                    .average()
                    .orElse(0);
                
                // Volatility (standard deviation)
                double volatility = calculateVolatility(window);
                
                // Buy/Sell signal
                String signal = generateSignal(lastDay.close, average, volatility);
                
                // Potential profit/loss
                double potentialProfit = ((average - lastDay.close) / lastDay.close) * 100;
                
                return new TechnicalIndicator(
                    lastDay.date,
                    lastDay.close,
                    average,
                    volatility,
                    signal,
                    potentialProfit
                );
            })
            .toList();
        
        // Table headers
        System.out.printf("%-12s │ %8s │ %8s │ %8s │ %-12s │ %8s\n",
            "Date", "Close", "MA(5)", "Vol.", "Signal", "Pot.%");
        System.out.println("─".repeat(72));
        
        // Display results
        for (TechnicalIndicator ind : indicators) {
            String signalEmoji = switch(ind.signal) {
                case "STRONG BUY" -> "🟢🟢";
                case "BUY" -> "🟢";
                case "HOLD" -> "⚪";
                case "SELL" -> "🔴";
                case "STRONG SELL" -> "🔴🔴";
                default -> "❓";
            };
            
            System.out.printf("%-12s │ %8.2f │ %8.2f │ %8.2f │ %-12s │ %+8.2f\n",
                ind.date,
                ind.price,
                ind.ma5,
                ind.volatility,
                signalEmoji + " " + ind.signal,
                ind.potentialProfit
            );
        }
        
        // Summary statistics
        System.out.println("\n" + "═".repeat(72));
        System.out.println("📊 SUMMARY ANALYSIS:");
        
        long buySignals = indicators.stream()
            .filter(i -> i.signal.contains("BUY") && !i.signal.contains("SELL"))
            .count();
        long sellSignals = indicators.stream()
            .filter(i -> i.signal.contains("SELL"))
            .count();
        
        double avgVolatility = indicators.stream()
            .mapToDouble(i -> i.volatility)
            .average()
            .orElse(0);
        
        System.out.printf("• Buy Signals: %d\n", buySignals);
        System.out.printf("• Sell Signals: %d\n", sellSignals);
        System.out.printf("• Average Volatility: %.2f\n", avgVolatility);
        System.out.printf("• Risk Level: %s\n", 
            avgVolatility > 2 ? "HIGH ⚠️" : avgVolatility > 1 ? "MEDIUM ⚡" : "LOW ✅");
        
        // Last signal
        TechnicalIndicator lastIndicator = indicators.get(indicators.size() - 1);
        System.out.printf("\n🎯 LATEST RECOMMENDATION: %s\n", lastIndicator.signal);
    }
    
    static List<PriceData> generatePriceData(String symbol, int days, double startPrice) {
        List<PriceData> data = new ArrayList<>();
        Random random = new Random(42); // Fixed seed for reproducibility
        LocalDate date = LocalDate.now().minusDays(days);
        double price = startPrice;
        
        for (int i = 0; i < days; i++) {
            // Daily change: between -3% and +3%
            double change = (random.nextDouble() - 0.5) * 0.06;
            price = price * (1 + change);
            
            double open = price * (1 + (random.nextDouble() - 0.5) * 0.02);
            double close = price;
            double low = Math.min(open, close) * (1 - random.nextDouble() * 0.01);
            double high = Math.max(open, close) * (1 + random.nextDouble() * 0.01);
            long volume = 1000000 + random.nextInt(5000000);
            
            data.add(new PriceData(
                date.plusDays(i),
                symbol,
                open,
                close,
                low,
                high,
                volume
            ));
        }
        
        return data;
    }
    
    static double calculateVolatility(List<PriceData> window) {
        double average = window.stream()
            .mapToDouble(p -> p.close)
            .average()
            .orElse(0);
        
        double variance = window.stream()
            .mapToDouble(p -> Math.pow(p.close - average, 2))
            .average()
            .orElse(0);
        
        return Math.sqrt(variance);
    }
    
    static String generateSignal(double price, double average, double volatility) {
        double difference = ((price - average) / average) * 100;
        
        if (difference < -2 && volatility < 2) return "STRONG BUY";
        if (difference < -1) return "BUY";
        if (difference > 2 && volatility < 2) return "STRONG SELL";
        if (difference > 1) return "SELL";
        return "HOLD";
    }
}