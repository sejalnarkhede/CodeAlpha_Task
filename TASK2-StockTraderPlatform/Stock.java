import java.util.Random;

/**
 * Stock class represents a tradable stock with symbol, name, and price
 */
public class Stock {
    private String symbol;
    private String name;
    private double currentPrice;
    private double previousPrice;
    private Random random;
    
    public Stock(String symbol, String name, double initialPrice) {
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = initialPrice;
        this.previousPrice = initialPrice;
        this.random = new Random();
    }
    
    /**
     * Simulates price fluctuation (market movement)
     */
    public void updatePrice() {
        previousPrice = currentPrice;
        // Random price change between -5% and +5%
        double changePercent = (random.nextDouble() * 10) - 5;
        double change = currentPrice * (changePercent / 100);
        currentPrice += change;
        
        // Ensure price doesn't go negative
        if (currentPrice < 0.01) {
            currentPrice = 0.01;
        }
    }
    
    public double getPriceChange() {
        return currentPrice - previousPrice;
    }
    
    public double getPriceChangePercent() {
        if (previousPrice == 0) return 0;
        return ((currentPrice - previousPrice) / previousPrice) * 100;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public String getName() {
        return name;
    }
    
    public double getCurrentPrice() {
        return currentPrice;
    }
    
    public void setCurrentPrice(double price) {
        this.previousPrice = this.currentPrice;
        this.currentPrice = price;
    }
    
    @Override
    public String toString() {
        String changeIndicator = getPriceChange() >= 0 ? "+" : "";
        return String.format("%s (%s) - $%.2f %s%.2f (%.2f%%)",
            name, symbol, currentPrice, 
            changeIndicator, getPriceChange(), 
            getPriceChangePercent());
    }
}