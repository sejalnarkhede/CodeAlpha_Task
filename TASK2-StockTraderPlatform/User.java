import java.util.ArrayList;
import java.util.List;

/**
 * User class represents a trader with portfolio and transaction history
 */
public class User {
    private String username;
    private Portfolio portfolio;
    private List<Transaction> transactionHistory;
    
    public User(String username, double initialCash) {
        this.username = username;
        this.portfolio = new Portfolio(initialCash);
        this.transactionHistory = new ArrayList<>();
    }
    
    public boolean buyStock(Stock stock, int quantity) {
        boolean success = portfolio.buyStock(stock, quantity);
        
        if (success) {
            Transaction transaction = new Transaction("BUY", stock.getSymbol(), 
                quantity, stock.getCurrentPrice());
            transactionHistory.add(transaction);
        }
        
        return success;
    }
    
    public boolean sellStock(String symbol, int quantity, double currentPrice) {
        boolean success = portfolio.sellStock(symbol, quantity);
        
        if (success) {
            Transaction transaction = new Transaction("SELL", symbol, 
                quantity, currentPrice);
            transactionHistory.add(transaction);
        }
        
        return success;
    }
    
    public String getUsername() {
        return username;
    }
    
    public Portfolio getPortfolio() {
        return portfolio;
    }
    
    public List<Transaction> getTransactionHistory() {
        return transactionHistory;
    }
    
    public List<Transaction> getRecentTransactions(int count) {
        int size = transactionHistory.size();
        int start = Math.max(0, size - count);
        return new ArrayList<>(transactionHistory.subList(start, size));
    }
}