import java.awt.*;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * GUI-based Stock Trading Platform using Swing
 */
public class TradingPlatformGUI extends JFrame {
    private User user;
    private MarketSimulator market;
    private DefaultTableModel marketTableModel;
    private DefaultTableModel portfolioTableModel;
    private DefaultTableModel transactionTableModel;
    private JLabel cashLabel, totalValueLabel, gainLossLabel;
    private Timer marketTimer;
    
    public TradingPlatformGUI() {
        market = new MarketSimulator();
        initializeUser();
        initializeUI();
        startMarketUpdates();
    }
    
    private void initializeUser() {
        // Try to load saved portfolio
        if (FileManager.savedDataExists()) {
            int response = JOptionPane.showConfirmDialog(null,
                "Saved portfolio found. Load existing data?",
                "Load Portfolio", JOptionPane.YES_NO_OPTION);
            
            if (response == JOptionPane.YES_OPTION) {
                user = FileManager.loadPortfolio(market);
                if (user != null) {
                    JOptionPane.showMessageDialog(null,
                        "Portfolio loaded successfully!\nWelcome back, " + user.getUsername() + "!");
                    return;
                }
            }
        }
        
        // Create new user
        String username = JOptionPane.showInputDialog(null,
            "Enter your username:", "Create Account", JOptionPane.QUESTION_MESSAGE);
        
        if (username == null || username.trim().isEmpty()) {
            username = "Trader";
        }
        
        String cashStr = JOptionPane.showInputDialog(null,
            "Enter starting capital ($):", "Initial Investment",
            JOptionPane.QUESTION_MESSAGE);
        
        double initialCash = 10000.0;
        try {
            initialCash = Double.parseDouble(cashStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null,
                "Invalid amount. Starting with $10,000");
        }
        
        user = new User(username, initialCash);
    }
    
    private void initializeUI() {
        setTitle("Stock Trading Platform - " + user.getUsername());
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                saveAndExit();
            }
        });
        
        setLayout(new BorderLayout(10, 10));
        
        // Header Panel
        add(createHeaderPanel(), BorderLayout.NORTH);
        
        // Main Content with Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("📊 Market", createMarketPanel());
        tabbedPane.addTab("💼 Portfolio", createPortfolioPanel());
        tabbedPane.addTab("📜 Transactions", createTransactionsPanel());
        add(tabbedPane, BorderLayout.CENTER);
        
        setLocationRelativeTo(null);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(25, 118, 210));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("STOCK TRADING PLATFORM");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        
        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 5, 2));
        statsPanel.setOpaque(false);
        
        cashLabel = new JLabel();
        totalValueLabel = new JLabel();
        gainLossLabel = new JLabel();
        
        for (JLabel label : new JLabel[]{cashLabel, totalValueLabel, gainLossLabel}) {
            label.setFont(new Font("Arial", Font.BOLD, 14));
            label.setForeground(Color.WHITE);
            statsPanel.add(label);
        }
        
        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(statsPanel, BorderLayout.EAST);
        
        updateHeaderStats();
        return panel;
    }
    
    private JPanel createMarketPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Market Table
        String[] columns = {"Symbol", "Company", "Price", "Change", "Change %"};
        marketTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(marketTableModel);
        styleTable(table);
        updateMarketTable();
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Control Panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton refreshBtn = createStyledButton("🔄 Refresh Market", new Color(33, 150, 243));
        refreshBtn.addActionListener(e -> {
            market.updateMarket();
            updateMarketTable();
            updatePortfolioTable();
            updateHeaderStats();
        });
        
        JButton buyBtn = createStyledButton("💰 Buy Stock", new Color(76, 175, 80));
        buyBtn.addActionListener(e -> showBuyDialog());
        
        JButton sellBtn = createStyledButton("💸 Sell Stock", new Color(244, 67, 54));
        sellBtn.addActionListener(e -> showSellDialog());
        
        controlPanel.add(refreshBtn);
        controlPanel.add(buyBtn);
        controlPanel.add(sellBtn);
        
        panel.add(controlPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createPortfolioPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Portfolio Table
        String[] columns = {"Symbol", "Quantity", "Avg Cost", "Current Price", "Value", "Gain/Loss", "G/L %"};
        portfolioTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(portfolioTableModel);
        styleTable(table);
        updatePortfolioTable();
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Transaction Table
        String[] columns = {"Time", "Type", "Symbol", "Quantity", "Price", "Total"};
        transactionTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(transactionTableModel);
        styleTable(table);
        updateTransactionTable();
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void showBuyDialog() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        
        JTextField symbolField = new JTextField();
        JTextField quantityField = new JTextField();
        
        panel.add(new JLabel("Stock Symbol:"));
        panel.add(symbolField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        
        int result = JOptionPane.showConfirmDialog(this, panel,
            "Buy Stock", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String symbol = symbolField.getText().toUpperCase().trim();
                int quantity = Integer.parseInt(quantityField.getText());
                
                Stock stock = market.getStock(symbol);
                if (stock == null) {
                    JOptionPane.showMessageDialog(this,
                        "Stock not found!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                double totalCost = stock.getCurrentPrice() * quantity;
                int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("Buy %d shares of %s at $%.2f each?\nTotal Cost: $%.2f",
                        quantity, symbol, stock.getCurrentPrice(), totalCost),
                    "Confirm Purchase", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (user.buyStock(stock, quantity)) {
                        JOptionPane.showMessageDialog(this,
                            "Purchase successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        updatePortfolioTable();
                        updateTransactionTable();
                        updateHeaderStats();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Insufficient funds!", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showSellDialog() {
        if (user.getPortfolio().getHoldings().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "You don't own any stocks!", "No Holdings", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        
        JTextField symbolField = new JTextField();
        JTextField quantityField = new JTextField();
        
        panel.add(new JLabel("Stock Symbol:"));
        panel.add(symbolField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        
        int result = JOptionPane.showConfirmDialog(this, panel,
            "Sell Stock", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String symbol = symbolField.getText().toUpperCase().trim();
                int quantity = Integer.parseInt(quantityField.getText());
                
                if (!user.getPortfolio().hasStock(symbol)) {
                    JOptionPane.showMessageDialog(this,
                        "You don't own this stock!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Stock stock = market.getStock(symbol);
                double totalRevenue = stock.getCurrentPrice() * quantity;
                
                int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("Sell %d shares of %s at $%.2f each?\nTotal Revenue: $%.2f",
                        quantity, symbol, stock.getCurrentPrice(), totalRevenue),
                    "Confirm Sale", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (user.sellStock(symbol, quantity, stock.getCurrentPrice())) {
                        JOptionPane.showMessageDialog(this,
                            "Sale successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        updatePortfolioTable();
                        updateTransactionTable();
                        updateHeaderStats();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Sale failed! Check quantity.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void updateMarketTable() {
        marketTableModel.setRowCount(0);
        
        for (Stock stock : market.getStockList()) {
            String changeStr = stock.getPriceChange() >= 0 ? "+" : "";
            changeStr += String.format("%.2f", stock.getPriceChange());
            
            String changePercentStr = stock.getPriceChangePercent() >= 0 ? "+" : "";
            changePercentStr += String.format("%.2f%%", stock.getPriceChangePercent());
            
            marketTableModel.addRow(new Object[]{
                stock.getSymbol(),
                stock.getName(),
                String.format("$%.2f", stock.getCurrentPrice()),
                changeStr,
                changePercentStr
            });
        }
    }
    
    private void updatePortfolioTable() {
        portfolioTableModel.setRowCount(0);
        Map<String, Stock> marketStocks = market.getAllStocks();
        
        for (StockHolding holding : user.getPortfolio().getHoldings().values()) {
            Stock stock = marketStocks.get(holding.getStock().getSymbol());
            
            String glStr = holding.getGainLoss() >= 0 ? "+" : "";
            glStr += String.format("%.2f", holding.getGainLoss());
            
            String glPercentStr = holding.getGainLossPercent() >= 0 ? "+" : "";
            glPercentStr += String.format("%.2f%%", holding.getGainLossPercent());
            
            portfolioTableModel.addRow(new Object[]{
                stock.getSymbol(),
                holding.getQuantity(),
                String.format("$%.2f", holding.getAverageCost()),
                String.format("$%.2f", stock.getCurrentPrice()),
                String.format("$%.2f", holding.getCurrentValue()),
                glStr,
                glPercentStr
            });
        }
    }
    
    private void updateTransactionTable() {
        transactionTableModel.setRowCount(0);
        List<Transaction> recent = user.getRecentTransactions(50);
        
        for (Transaction t : recent) {
            transactionTableModel.addRow(new Object[]{
                t.getFormattedTimestamp(),
                t.getType(),
                t.getStockSymbol(),
                t.getQuantity(),
                String.format("$%.2f", t.getPricePerShare()),
                String.format("$%.2f", t.getTotalAmount())
            });
        }
    }
    
    private void updateHeaderStats() {
        Portfolio portfolio = user.getPortfolio();
        Map<String, Stock> marketStocks = market.getAllStocks();
        
        cashLabel.setText(String.format("💵 Cash: $%.2f", portfolio.getCashBalance()));
        totalValueLabel.setText(String.format("💼 Total Value: $%.2f", 
            portfolio.getTotalValue(marketStocks)));
        
        double gl = portfolio.getTotalGainLoss(marketStocks);
        String glStr = gl >= 0 ? "+" : "";
        gainLossLabel.setText(String.format("📈 G/L: %s$%.2f (%.2f%%)", 
            glStr, gl, portfolio.getTotalGainLossPercent(marketStocks)));
    }
    
    private void startMarketUpdates() {
        // Auto-update market every 10 seconds
        marketTimer = new Timer(10000, e -> {
            market.updateMarket();
            updateMarketTable();
            updatePortfolioTable();
            updateHeaderStats();
        });
        marketTimer.start();
    }
    
    private void saveAndExit() {
        marketTimer.stop();
        
        int response = JOptionPane.showConfirmDialog(this,
            "Save your portfolio before exiting?",
            "Exit Confirmation", JOptionPane.YES_NO_CANCEL_OPTION);
        
        if (response == JOptionPane.CANCEL_OPTION) {
            return;
        }
        
        if (response == JOptionPane.YES_OPTION) {
            FileManager.savePortfolio(user, market);
            FileManager.saveTransactions(user.getTransactionHistory());
            JOptionPane.showMessageDialog(this,
                "Portfolio saved successfully!", "Saved", JOptionPane.INFORMATION_MESSAGE);
        }
        
        System.exit(0);
    }
    
    private void styleTable(JTable table) {
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(25, 118, 210));
        table.getTableHeader().setForeground(Color.WHITE);
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TradingPlatformGUI gui = new TradingPlatformGUI();
            gui.setVisible(true);
        });
    }
}