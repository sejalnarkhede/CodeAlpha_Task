import java.util.HashMap;
import java.util.Map;

/**
 * Portfolio class represents a user's stock holdings
 */
public class Portfolio {
    private Map<String, StockHolding> holdings;
    private double cashBalance;
    private double initialInvestment;
    
    public Portfolio(double initialCash) {
        this.holdings = new HashMap<>();
        this.cashBalance = initialCash;
        this.initialInvestment = initialCash;
    }
    
    /**
     * Buy shares of a stock
     */
    public boolean buyStock(Stock stock, int quantity) {
        double totalCost = stock.getCurrentPrice() * quantity;
        
        if (totalCost > cashBalance) {
            return false; // Insufficient funds
        }
        
        cashBalance -= totalCost;
        
        String symbol = stock.getSymbol();
        if (holdings.containsKey(symbol)) {
            StockHolding holding = holdings.get(symbol);
            holding.addShares(quantity, stock.getCurrentPrice());
        } else {
            holdings.put(symbol, new StockHolding(stock, quantity, stock.getCurrentPrice()));
        }
        
        return true;
    }
    
    /**
     * Sell shares of a stock
     */
    public boolean sellStock(String symbol, int quantity) {
        if (!holdings.containsKey(symbol)) {
            return false; // Don't own this stock
        }
        
        StockHolding holding = holdings.get(symbol);
        if (holding.getQuantity() < quantity) {
            return false; // Not enough shares
        }
        
        double salePrice = holding.getStock().getCurrentPrice() * quantity;
        cashBalance += salePrice;
        
        holding.removeShares(quantity);
        
        if (holding.getQuantity() == 0) {
            holdings.remove(symbol);
        }
        
        return true;
    }
    
    public double getTotalValue(Map<String, Stock> marketStocks) {
        double stockValue = 0;
        
        for (StockHolding holding : holdings.values()) {
            Stock stock = marketStocks.get(holding.getStock().getSymbol());
            if (stock != null) {
                stockValue += stock.getCurrentPrice() * holding.getQuantity();
            }
        }
        
        return cashBalance + stockValue;
    }
    
    public double getStockValue(Map<String, Stock> marketStocks) {
        double stockValue = 0;
        
        for (StockHolding holding : holdings.values()) {
            Stock stock = marketStocks.get(holding.getStock().getSymbol());
            if (stock != null) {
                stockValue += stock.getCurrentPrice() * holding.getQuantity();
            }
        }
        
        return stockValue;
    }
    
    public double getTotalGainLoss(Map<String, Stock> marketStocks) {
        return getTotalValue(marketStocks) - initialInvestment;
    }
    
    public double getTotalGainLossPercent(Map<String, Stock> marketStocks) {
        if (initialInvestment == 0) return 0;
        return (getTotalGainLoss(marketStocks) / initialInvestment) * 100;
    }
    
    public double getCashBalance() {
        return cashBalance;
    }
    
    public Map<String, StockHolding> getHoldings() {
        return holdings;
    }
    
    public StockHolding getHolding(String symbol) {
        return holdings.get(symbol);
    }
    
    public boolean hasStock(String symbol) {
        return holdings.containsKey(symbol);
    }
}

/**
 * Inner class to track individual stock holdings
 */
class StockHolding {
    private Stock stock;
    private int quantity;
    private double averageCost;
    
    public StockHolding(Stock stock, int quantity, double purchasePrice) {
        this.stock = stock;
        this.quantity = quantity;
        this.averageCost = purchasePrice;
    }
    
    public void addShares(int qty, double price) {
        double totalCost = (averageCost * quantity) + (price * qty);
        quantity += qty;
        averageCost = totalCost / quantity;
    }
    
    public void removeShares(int qty) {
        quantity -= qty;
    }
    
    public double getCurrentValue() {
        return stock.getCurrentPrice() * quantity;
    }
    
    public double getTotalCost() {
        return averageCost * quantity;
    }
    
    public double getGainLoss() {
        return getCurrentValue() - getTotalCost();
    }
    
    public double getGainLossPercent() {
        if (getTotalCost() == 0) return 0;
        return (getGainLoss() / getTotalCost()) * 100;
    }
    
    public Stock getStock() {
        return stock;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public double getAverageCost() {
        return averageCost;
    }
}