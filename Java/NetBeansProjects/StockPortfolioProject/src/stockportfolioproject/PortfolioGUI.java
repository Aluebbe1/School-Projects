package stockportfolioproject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class PortfolioGUI extends JFrame {

    private static final String PORTFOLIO_FILE = "portfolio.txt";

    private ArrayList<Asset> portfolio = new ArrayList<>();

    private JComboBox<String> assetTypeCombo;
    private JTextField symbolField;
    private JTextField sharesField;
    private JTextField paidPriceField;
    private JTextField currentPriceField;
    private JTextField dividendField;
    private JLabel dividendLabel;

    private DefaultTableModel tableModel;
    private JTable portfolioTable;
    private JLabel totalValueLabel;
    private JLabel totalNetLabel;

    public PortfolioGUI() {
        setTitle("Stock & Mutual Fund Portfolio Tracker");
        setSize(950, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initComponents();
        updateDividendFieldState();
        refreshTableAndTotals();
    }

    private void initComponents() {
        JPanel inputPanel = new JPanel(new GridLayout(3, 4, 8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Asset"));

        assetTypeCombo = new JComboBox<>(new String[]{
                "Stock",
                "Dividend Stock",
                "Mutual Fund"
        });
        assetTypeCombo.addActionListener(e -> updateDividendFieldState());

        symbolField = new JTextField();
        sharesField = new JTextField();
        paidPriceField = new JTextField();
        currentPriceField = new JTextField();
        dividendField = new JTextField("0.0");
        dividendLabel = new JLabel("Dividend Paid:");

        inputPanel.add(new JLabel("Asset Type:"));
        inputPanel.add(assetTypeCombo);
        inputPanel.add(new JLabel("Symbol:"));
        inputPanel.add(symbolField);

        inputPanel.add(new JLabel("Shares Owned:"));
        inputPanel.add(sharesField);
        inputPanel.add(new JLabel("Price Paid / Share:"));
        inputPanel.add(paidPriceField);

        inputPanel.add(new JLabel("Current Price / Share:"));
        inputPanel.add(currentPriceField);
        inputPanel.add(dividendLabel);
        inputPanel.add(dividendField);

        JButton addButton = new JButton("Add Asset");
        addButton.addActionListener(e -> addAssetFromForm());

        JButton saveButton = new JButton("Save Portfolio");
        saveButton.addActionListener(e -> savePortfolioToFile());

        JButton loadButton = new JButton("Load Portfolio");
        loadButton.addActionListener(e -> loadPortfolioFromFile());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttonPanel.add(addButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(loadButton);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(inputPanel, BorderLayout.CENTER);
        topContainer.add(buttonPanel, BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        String[] columns = {
                "Type",
                "Symbol",
                "Shares",
                "Paid / Share",
                "Current Price",
                "Dividend",
                "Market Value",
                "Profit / Loss"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        portfolioTable = new JTable(tableModel);
        add(new JScrollPane(portfolioTable), BorderLayout.CENTER);

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        totalValueLabel = new JLabel("Total Market Value: $0.00");
        totalNetLabel = new JLabel("Total Profit / Loss: $0.00");
        summaryPanel.add(totalValueLabel);
        summaryPanel.add(totalNetLabel);
        add(summaryPanel, BorderLayout.SOUTH);
    }

    private void updateDividendFieldState() {
        boolean isDividendStock = "Dividend Stock".equals(assetTypeCombo.getSelectedItem());
        dividendField.setEnabled(isDividendStock);
        dividendLabel.setEnabled(isDividendStock);
        if (!isDividendStock) {
            dividendField.setText("0.0");
        }
    }

    private void addAssetFromForm() {
        try {
            String type = (String) assetTypeCombo.getSelectedItem();
            String symbol = symbolField.getText().trim().toUpperCase();
            if (symbol.isEmpty()) {
                throw new IllegalArgumentException("Symbol cannot be empty.");
            }

            String sharesText = sharesField.getText().trim();
            double pricePaid = Double.parseDouble(paidPriceField.getText().trim());
            double currentPrice = Double.parseDouble(currentPriceField.getText().trim());

            Asset newAsset;
            if ("Stock".equals(type)) {
                int shares = parseWholeShares(sharesText);
                newAsset = new Stock(symbol, shares, pricePaid, currentPrice);
            } else if ("Dividend Stock".equals(type)) {
                int shares = parseWholeShares(sharesText);
                double dividend = Double.parseDouble(dividendField.getText().trim());
                newAsset = new DividendStock(symbol, shares, pricePaid, currentPrice, dividend);
            } else if ("Mutual Fund".equals(type)) {
                double shares = Double.parseDouble(sharesText);
                newAsset = new MutualFund(symbol, shares, pricePaid, currentPrice);
            } else {
                throw new IllegalArgumentException("Unsupported asset type.");
            }

            portfolio.add(newAsset);
            refreshTableAndTotals();
            clearInputFields();
        } catch (NumberFormatException ex) {
            showError("Please enter valid numeric values for shares, prices, and dividends.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private int parseWholeShares(String sharesText) {
        if (sharesText.contains(".")) {
            throw new IllegalArgumentException(
                    "Stock and dividend stock shares must be whole numbers.");
        }
        return Integer.parseInt(sharesText);
    }

    private void savePortfolioToFile() {
        File file = new File(PORTFOLIO_FILE);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Asset asset : portfolio) {
                writer.write(asset.toFileString());
                writer.newLine();
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Portfolio saved to " + file.getPath(),
                    "Save Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            showError("Error saving portfolio: " + ex.getMessage());
        }
    }

    private void loadPortfolioFromFile() {
        File file = new File(PORTFOLIO_FILE);
        if (!file.exists()) {
            showError("File not found: " + file.getPath());
            return;
        }

        ArrayList<Asset> loadedAssets = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                String[] parts = trimmed.split(",");
                String recordType = parts[0].trim();

                if ("STOCK".equals(recordType) && parts.length == 5) {
                    String symbol = parts[1].trim();
                    int shares = Integer.parseInt(parts[2].trim());
                    double paid = Double.parseDouble(parts[3].trim());
                    double current = Double.parseDouble(parts[4].trim());
                    loadedAssets.add(new Stock(symbol, shares, paid, current));
                } else if ("DIVIDEND_STOCK".equals(recordType) && parts.length == 6) {
                    String symbol = parts[1].trim();
                    int shares = Integer.parseInt(parts[2].trim());
                    double paid = Double.parseDouble(parts[3].trim());
                    double current = Double.parseDouble(parts[4].trim());
                    double dividend = Double.parseDouble(parts[5].trim());
                    loadedAssets.add(new DividendStock(symbol, shares, paid, current, dividend));
                } else if ("MUTUAL_FUND".equals(recordType) && parts.length == 5) {
                    String symbol = parts[1].trim();
                    double shares = Double.parseDouble(parts[2].trim());
                    double paid = Double.parseDouble(parts[3].trim());
                    double current = Double.parseDouble(parts[4].trim());
                    loadedAssets.add(new MutualFund(symbol, shares, paid, current));
                } else {
                    throw new IllegalArgumentException(
                            "Invalid portfolio record on line " + lineNumber + ".");
                }
            }

            portfolio = loadedAssets;
            refreshTableAndTotals();
            JOptionPane.showMessageDialog(
                    this,
                    "Portfolio loaded from " + file.getPath(),
                    "Load Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException | IllegalArgumentException ex) {
            showError("Error loading portfolio: " + ex.getMessage());
        }
    }

    private void refreshTableAndTotals() {
        tableModel.setRowCount(0);

        double totalMarketValue = 0.0;
        double totalNetValue = 0.0;

        for (Asset asset : portfolio) {
            double marketValue = asset.getCurrentMarketValue();
            double netValue = asset.getNetValue();
            totalMarketValue += marketValue;
            totalNetValue += netValue;

            String sharesDisplay;
            String dividendDisplay;

            if (asset instanceof DividendStock) {
                DividendStock divStock = (DividendStock) asset;
                sharesDisplay = String.valueOf((int) divStock.getSharesOwned());
                dividendDisplay = String.format("$%.2f", divStock.getDividendAmount());
            } else if (asset instanceof Stock) {
                sharesDisplay = String.valueOf((int) asset.getSharesOwned());
                dividendDisplay = "N/A";
            } else {
                sharesDisplay = String.format("%.4f", asset.getSharesOwned());
                dividendDisplay = "N/A";
            }

            tableModel.addRow(new Object[]{
                    asset.getAssetType(),
                    asset.getSymbol(),
                    sharesDisplay,
                    String.format("$%.2f", asset.getPricePaidPerShare()),
                    String.format("$%.2f", asset.getCurrentPrice()),
                    dividendDisplay,
                    String.format("$%.2f", marketValue),
                    String.format("%+.2f", netValue)
            });
        }

        totalValueLabel.setText(String.format("Total Market Value: $%.2f", totalMarketValue));
        totalNetLabel.setText(String.format("Total Profit / Loss: $%.2f", totalNetValue));
    }

    private void clearInputFields() {
        symbolField.setText("");
        sharesField.setText("");
        paidPriceField.setText("");
        currentPriceField.setText("");
        if (dividendField.isEnabled()) {
            dividendField.setText("0.0");
        }
        symbolField.requestFocusInWindow();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Input / File Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}