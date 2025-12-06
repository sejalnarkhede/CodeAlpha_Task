import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Transaction class records buy/sell operations
 */
public class Transaction {
    private String type; // "BUY" or "SELL"
    private String stockSymbol;
    private int quantity;
    private double pricePerShare;
    private LocalDateTime timestamp;
    
    public Transaction(String type, String stockSymbol, int quantity, double pricePerShare) {
        this.type = type;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.timestamp = LocalDateTime.now();
    }
    
    public double getTotalAmount() {
        return quantity * pricePerShare;
    }
    
    public String getType() {
        return type;
    }
    
    public String getStockSymbol() {
        return stockSymbol;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public double getPricePerShare() {
        return pricePerShare;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public String getFormattedTimestamp() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return timestamp.format(formatter);
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s %d shares of %s @ $%.2f (Total: $%.2f)",
            getFormattedTimestamp(), type, quantity, stockSymbol, 
            pricePerShare, getTotalAmount());
    }
    
    // For file I/O
    public String toCSV() {
        return String.format("%s,%s,%s,%d,%.2f",
            getFormattedTimestamp(), type, stockSymbol, quantity, pricePerShare);
    }
    
    public static Transaction fromCSV(String csv) {
        String[] parts = csv.split(",");
        if (parts.length == 5) {
            Transaction t = new Transaction(parts[1], parts[2], 
                Integer.parseInt(parts[3]), Double.parseDouble(parts[4]));
            // Note: timestamp is recreated, not preserved from CSV
            return t;
        }
        return null;
    }
}