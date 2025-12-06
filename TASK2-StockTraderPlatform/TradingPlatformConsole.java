import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console-based Stock Trading Platform
 */
public class TradingPlatformConsole {
    private User user;
    private MarketSimulator market;
    private Scanner scanner;
    private boolean running;
    
    public TradingPlatformConsole() {
        scanner = new Scanner(System.in);
        market = new MarketSimulator();
        running = true;
    }
    
    public void start() {
        displayWelcome();
        initializeUser();
        
        while (running) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    viewMarketData();
                    break;
                case 2:
                    buyStock();
                    break;
                case 3:
                    sellStock();
                    break;
                case 4:
                    viewPortfolio();
                    break;
                case 5:
                    viewTransactionHistory();
                    break;
                case 6:
                    updateMarket();
                    break;
                case 7:
                    saveAndExit();
                    break;
                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
        
        scanner.close();
    }
    
    private void displayWelcome() {
        System.out.println("═══════════════════════════════════════════════════");
        System.out.println("        STOCK TRADING PLATFORM SIMULATOR");
        System.out.println("═══════════════════════════════════════════════════\n");
    }
    
    private void initializeUser() {
        // Check if saved data exists
        if (FileManager.savedDataExists()) {
            System.out.print("Saved portfolio found. Load existing data? (y/n): ");
            String response = scanner.nextLine().trim().toLowerCase();
            
            if (response.equals("y")) {
                user = FileManager.loadPortfolio(market);
                if (user != null) {
                    System.out.println("Portfolio loaded successfully!");
                    System.out.println("Welcome back, " + user.getUsername() + "!");
                    return;
                }
            }
        }
        
        // Create new user
        System.out.print("Enter your username: ");
        String username = scanner.nextLine();
        
        double initialCash = getDoubleInput("Enter starting capital ($): ");
        user = new User(username, initialCash);
        
        System.out.println("\nAccount created successfully!");
        System.out.println("Starting Balance: $" + String.format("%.2f", initialCash));
    }
    
    private void displayMainMenu() {
        System.out.println("\n╔═══════════════════════════════════╗");
        System.out.println("║         MAIN MENU                 ║");
        System.out.println("╠═══════════════════════════════════╣");
        System.out.println("║ 1. View Market Data               ║");
        System.out.println("║ 2. Buy Stock                      ║");
        System.out.println("║ 3. Sell Stock                     ║");
        System.out.println("║ 4. View Portfolio                 ║");
        System.out.println("║ 5. Transaction History            ║");
        System.out.println("║ 6. Update Market (Simulate Time)  ║");
        System.out.println("║ 7. Save & Exit                    ║");
        System.out.println("╚═══════════════════════════════════╝");
    }
    
    private void viewMarketData() {
        System.out.println("\n═══════════════════════════════════════════════════════════════════");
        System.out.println("                        MARKET DATA");
        System.out.println("═══════════════════════════════════════════════════════════════════");
        System.out.printf("%-8s %-20s %12s %15s\n", "Symbol", "Company", "Price", "Change");
        System.out.println("───────────────────────────────────────────────────────────────────");
        
        for (Stock stock : market.getStockList()) {
            String changeStr = stock.getPriceChange() >= 0 ? "+" : "";
            changeStr += String.format("%.2f (%.2f%%)", 
                stock.getPriceChange(), stock.getPriceChangePercent());
            
            System.out.printf("%-8s %-20s $%11.2f %15s\n",
                stock.getSymbol(),
                stock.getName(),
                stock.getCurrentPrice(),
                changeStr);
        }
        System.out.println("═══════════════════════════════════════════════════════════════════");
        
        // Show top gainers and losers
        System.out.println("\n🔥 TOP GAINERS:");
        List<Stock> gainers = market.getTopGainers(3);
        for (int i = 0; i < gainers.size(); i++) {
            Stock s = gainers.get(i);
            System.out.printf("%d. %s (+%.2f%%)\n", i+1, s.getSymbol(), s.getPriceChangePercent());
        }
        
        System.out.println("\n📉 TOP LOSERS:");
        List<Stock> losers = market.getTopLosers(3);
        for (int i = 0; i < losers.size(); i++) {
            Stock s = losers.get(i);
            System.out.printf("%d. %s (%.2f%%)\n", i+1, s.getSymbol(), s.getPriceChangePercent());
        }
    }
    
    private void buyStock() {
        System.out.println("\n─────── BUY STOCK ───────");
        System.out.print("Enter stock symbol: ");
        String symbol = scanner.nextLine().toUpperCase();
        
        Stock stock = market.getStock(symbol);
        if (stock == null) {
            System.out.println("Stock not found!");
            return;
        }
        
        System.out.println("\n" + stock.toString());
        System.out.println("Your Cash Balance: $" + 
            String.format("%.2f", user.getPortfolio().getCashBalance()));
        
        int quantity = getIntInput("Enter quantity to buy: ");
        if (quantity <= 0) {
            System.out.println("Invalid quantity!");
            return;
        }
        
        double totalCost = stock.getCurrentPrice() * quantity;
        System.out.printf("\nTotal Cost: $%.2f\n", totalCost);
        System.out.print("Confirm purchase? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y")) {
            if (user.buyStock(stock, quantity)) {
                System.out.println("\n✓ Purchase successful!");
                System.out.printf("Bought %d shares of %s at $%.2f each\n", 
                    quantity, symbol, stock.getCurrentPrice());
                System.out.printf("New Balance: $%.2f\n", 
                    user.getPortfolio().getCashBalance());
            } else {
                System.out.println("\n✗ Purchase failed: Insufficient funds!");
            }
        } else {
            System.out.println("Purchase cancelled.");
        }
    }
    
    private void sellStock() {
        System.out.println("\n─────── SELL STOCK ───────");
        
        if (user.getPortfolio().getHoldings().isEmpty()) {
            System.out.println("You don't own any stocks!");
            return;
        }
        
        System.out.print("Enter stock symbol: ");
        String symbol = scanner.nextLine().toUpperCase();
        
        if (!user.getPortfolio().hasStock(symbol)) {
            System.out.println("You don't own this stock!");
            return;
        }
        
        Stock stock = market.getStock(symbol);
        StockHolding holding = user.getPortfolio().getHolding(symbol);
        
        System.out.println("\nYour Holdings:");
        System.out.printf("Quantity: %d shares\n", holding.getQuantity());
        System.out.printf("Average Cost: $%.2f\n", holding.getAverageCost());
        System.out.printf("Current Price: $%.2f\n", stock.getCurrentPrice());
        System.out.printf("Current Value: $%.2f\n", holding.getCurrentValue());
        System.out.printf("Gain/Loss: $%.2f (%.2f%%)\n", 
            holding.getGainLoss(), holding.getGainLossPercent());
        
        int quantity = getIntInput("\nEnter quantity to sell: ");
        if (quantity <= 0 || quantity > holding.getQuantity()) {
            System.out.println("Invalid quantity!");
            return;
        }
        
        double totalRevenue = stock.getCurrentPrice() * quantity;
        System.out.printf("\nTotal Revenue: $%.2f\n", totalRevenue);
        System.out.print("Confirm sale? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y")) {
            if (user.sellStock(symbol, quantity, stock.getCurrentPrice())) {
                System.out.println("\n✓ Sale successful!");
                System.out.printf("Sold %d shares of %s at $%.2f each\n", 
                    quantity, symbol, stock.getCurrentPrice());
                System.out.printf("New Balance: $%.2f\n", 
                    user.getPortfolio().getCashBalance());
            } else {
                System.out.println("\n✗ Sale failed!");
            }
        } else {
            System.out.println("Sale cancelled.");
        }
    }
    
    private void viewPortfolio() {
        Portfolio portfolio = user.getPortfolio();
        Map<String, Stock> marketStocks = market.getAllStocks();
        
        System.out.println("\n═══════════════════════════════════════════════════════════════════");
        System.out.println("                   YOUR PORTFOLIO - " + user.getUsername());
        System.out.println("═══════════════════════════════════════════════════════════════════");
        System.out.printf("Cash Balance: $%.2f\n", portfolio.getCashBalance());
        System.out.printf("Stock Value:  $%.2f\n", portfolio.getStockValue(marketStocks));
        System.out.printf("Total Value:  $%.2f\n", portfolio.getTotalValue(marketStocks));
        
        double gainLoss = portfolio.getTotalGainLoss(marketStocks);
        String gainLossStr = gainLoss >= 0 ? "+" : "";
        System.out.printf("Total Gain/Loss: %s$%.2f (%.2f%%)\n", 
            gainLossStr, gainLoss, portfolio.getTotalGainLossPercent(marketStocks));
        
        if (!portfolio.getHoldings().isEmpty()) {
            System.out.println("\n───────────────────────── HOLDINGS ──────────────────────────");
            System.out.printf("%-8s %-12s %-12s %-12s %-12s\n", 
                "Symbol", "Quantity", "Avg Cost", "Current", "Gain/Loss");
            System.out.println("─────────────────────────────────────────────────────────────");
            
            for (StockHolding holding : portfolio.getHoldings().values()) {
                Stock stock = marketStocks.get(holding.getStock().getSymbol());
                String glStr = holding.getGainLoss() >= 0 ? "+" : "";
                
                System.out.printf("%-8s %-12d $%-11.2f $%-11.2f %s$%.2f\n",
                    stock.getSymbol(),
                    holding.getQuantity(),
                    holding.getAverageCost(),
                    stock.getCurrentPrice(),
                    glStr,
                    holding.getGainLoss());
            }
        } else {
            System.out.println("\nNo stock holdings.");
        }
        System.out.println("═══════════════════════════════════════════════════════════════════");
    }
    
    private void viewTransactionHistory() {
        List<Transaction> history = user.getTransactionHistory();
        
        System.out.println("\n═══════════════════════════════════════════════════════════════════");
        System.out.println("                    TRANSACTION HISTORY");
        System.out.println("═══════════════════════════════════════════════════════════════════");
        
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            int displayCount = Math.min(15, history.size());
            List<Transaction> recent = user.getRecentTransactions(displayCount);
            
            for (Transaction t : recent) {
                System.out.println(t.toString());
            }
            
            if (history.size() > displayCount) {
                System.out.println("\n... (showing last " + displayCount + " of " 
                    + history.size() + " transactions)");
            }
        }
        System.out.println("═══════════════════════════════════════════════════════════════════");
    }
    
    private void updateMarket() {
        System.out.println("\n⏰ Updating market prices...");
        market.updateMarket();
        System.out.println("✓ Market updated!");
        
        // Show quick summary
        List<Stock> gainers = market.getTopGainers(1);
        List<Stock> losers = market.getTopLosers(1);
        
        if (!gainers.isEmpty()) {
            Stock top = gainers.get(0);
            System.out.printf("📈 Top Gainer: %s (+%.2f%%)\n", 
                top.getSymbol(), top.getPriceChangePercent());
        }
        if (!losers.isEmpty()) {
            Stock bottom = losers.get(0);
            System.out.printf("📉 Top Loser: %s (%.2f%%)\n", 
                bottom.getSymbol(), bottom.getPriceChangePercent());
        }
    }
    
    private void saveAndExit() {
        System.out.println("\n💾 Saving your portfolio...");
        
        boolean saved = FileManager.savePortfolio(user, market);
        FileManager.saveTransactions(user.getTransactionHistory());
        
        if (saved) {
            System.out.println("✓ Portfolio saved successfully!");
        } else {
            System.out.println("⚠ Warning: Failed to save portfolio.");
        }
        
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("         Thank you for using our platform!");
        System.out.println("              Happy Trading! 📈");
        System.out.println("═══════════════════════════════════════════════════");
        
        running = false;
    }
    
    private int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            scanner.nextLine();
            System.out.print("Invalid input. " + prompt);
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }
    
    private double getDoubleInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextDouble()) {
            scanner.nextLine();
            System.out.print("Invalid input. " + prompt);
        }
        double value = scanner.nextDouble();
        scanner.nextLine();
        return value;
    }
    
    public static void main(String[] args) {
        TradingPlatformConsole platform = new TradingPlatformConsole();
        platform.start();
    }
}