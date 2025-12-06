import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * FileManager handles saving and loading portfolio data
 */
public class FileManager {
    private static final String PORTFOLIO_FILE = "portfolio_data.txt";
    private static final String TRANSACTIONS_FILE = "transactions_data.txt";
    
    /**
     * Save portfolio data to file
     */
    public static boolean savePortfolio(User user, MarketSimulator market) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(PORTFOLIO_FILE))) {
            // Save username and cash balance
            writer.println("USERNAME:" + user.getUsername());
            writer.println("CASH:" + user.getPortfolio().getCashBalance());
            
            // Save holdings
            writer.println("HOLDINGS:");
            for (StockHolding holding : user.getPortfolio().getHoldings().values()) {
                writer.println(String.format("%s,%d,%.2f",
                    holding.getStock().getSymbol(),
                    holding.getQuantity(),
                    holding.getAverageCost()));
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("Error saving portfolio: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Load portfolio data from file
     */
    public static User loadPortfolio(MarketSimulator market) {
        File file = new File(PORTFOLIO_FILE);
        if (!file.exists()) {
            return null;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String username = reader.readLine().split(":")[1];
            double cash = Double.parseDouble(reader.readLine().split(":")[1]);
            
            User user = new User(username, cash);
            
            reader.readLine(); // Skip "HOLDINGS:" line
            
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String symbol = parts[0];
                    int quantity = Integer.parseInt(parts[1]);
                    double avgCost = Double.parseDouble(parts[2]);
                    
                    Stock stock = market.getStock(symbol);
                    if (stock != null) {
                        // Manually reconstruct the holding
                        StockHolding holding = new StockHolding(stock, quantity, avgCost);
                        user.getPortfolio().getHoldings().put(symbol, holding);
                    }
                }
            }
            
            return user;
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading portfolio: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Save transaction history
     */
    public static boolean saveTransactions(List<Transaction> transactions) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TRANSACTIONS_FILE))) {
            for (Transaction t : transactions) {
                writer.println(t.toCSV());
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error saving transactions: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Load transaction history
     */
    public static List<Transaction> loadTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        File file = new File(TRANSACTIONS_FILE);
        
        if (!file.exists()) {
            return transactions;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Transaction t = Transaction.fromCSV(line);
                if (t != null) {
                    transactions.add(t);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading transactions: " + e.getMessage());
        }
        
        return transactions;
    }
    
    /**
     * Check if saved data exists
     */
    public static boolean savedDataExists() {
        return new File(PORTFOLIO_FILE).exists();
    }
}