import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MarketSimulator manages all available stocks and market updates
 */
public class MarketSimulator {
    private Map<String, Stock> stocks;
    
    public MarketSimulator() {
        stocks = new HashMap<>();
        initializeMarket();
    }
    
    /**
     * Initialize market with sample stocks
     */
    private void initializeMarket() {
        addStock(new Stock("AAPL", "Apple Inc.", 175.50));
        addStock(new Stock("GOOGL", "Alphabet Inc.", 140.25));
        addStock(new Stock("MSFT", "Microsoft Corp.", 380.75));
        addStock(new Stock("AMZN", "Amazon.com Inc.", 145.80));
        addStock(new Stock("TSLA", "Tesla Inc.", 245.30));
        addStock(new Stock("META", "Meta Platforms", 485.60));
        addStock(new Stock("NVDA", "NVIDIA Corp.", 495.20));
        addStock(new Stock("NFLX", "Netflix Inc.", 490.75));
        addStock(new Stock("JPM", "JPMorgan Chase", 195.40));
        addStock(new Stock("V", "Visa Inc.", 270.90));
    }
    
    public void addStock(Stock stock) {
        stocks.put(stock.getSymbol(), stock);
    }
    
    public Stock getStock(String symbol) {
        return stocks.get(symbol);
    }
    
    public Map<String, Stock> getAllStocks() {
        return stocks;
    }
    
    public List<Stock> getStockList() {
        return new ArrayList<>(stocks.values());
    }
    
    /**
     * Simulate market movement - updates all stock prices
     */
    public void updateMarket() {
        for (Stock stock : stocks.values()) {
            stock.updatePrice();
        }
    }
    
    public boolean stockExists(String symbol) {
        return stocks.containsKey(symbol.toUpperCase());
    }
    
    /**
     * Get top gainers
     */
    public List<Stock> getTopGainers(int count) {
        List<Stock> stockList = new ArrayList<>(stocks.values());
        stockList.sort((s1, s2) -> Double.compare(
            s2.getPriceChangePercent(), s1.getPriceChangePercent()));
        
        return stockList.subList(0, Math.min(count, stockList.size()));
    }
    
    /**
     * Get top losers
     */
    public List<Stock> getTopLosers(int count) {
        List<Stock> stockList = new ArrayList<>(stocks.values());
        stockList.sort((s1, s2) -> Double.compare(
            s1.getPriceChangePercent(), s2.getPriceChangePercent()));
        
        return stockList.subList(0, Math.min(count, stockList.size()));
    }
}