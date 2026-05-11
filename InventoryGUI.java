package inventory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;

public class InventoryGUI extends JFrame {
    private final InventoryManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel alertLabel;
    private final JLabel modeLabel;

    public InventoryGUI() {
        super("Smart Inventory Control System");
        manager = new InventoryManager();

        String[] columnNames = {"ID", "Product Name", "Quantity", "Price", "Min Stock"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton addButton = new JButton("Add Product");
        JButton updateButton = new JButton("Update Stock");
        JButton removeStockButton = new JButton("Remove Stock");
        JButton deleteButton = new JButton("Delete Product");
        JButton refreshButton = new JButton("Refresh Inventory");
        JButton alertButton = new JButton("Show Low Stock Alerts");

        alertLabel = new JLabel(" ");
        alertLabel.setForeground(Color.RED);

        String modeText = manager.isUsingDatabase()
                ? "Connected to MySQL database."
                : "Database unavailable. Running in in-memory mode.";
        modeLabel = new JLabel(modeText);

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> changeStock(true));
        removeStockButton.addActionListener(e -> changeStock(false));
        deleteButton.addActionListener(e -> deleteProduct());
        refreshButton.addActionListener(e -> refreshTable());
        alertButton.addActionListener(e -> refreshLowStockAlerts());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(removeStockButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(alertButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(modeLabel, BorderLayout.WEST);
        bottomPanel.add(alertLabel, BorderLayout.CENTER);

        setLayout(new BorderLayout(10, 10));
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.SOUTH);

        setSize(900, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        refreshTable();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                manager.close();
            }
        });
    }

    private void refreshTable() {
        try {
            List<Product> products = manager.getAllProducts();
            tableModel.setRowCount(0);
            for (Product product : products) {
                tableModel.addRow(new Object[] {
                        product.getProductId(),
                        product.getProductName(),
                        product.getQuantity(),
                        product.getPrice(),
                        product.getMinimumStock()
                });
            }
            refreshLowStockAlerts();
        } catch (SQLException e) {
            showError("Unable to refresh inventory: " + e.getMessage());
        }
    }

    private void refreshLowStockAlerts() {
        try {
            List<Product> lowStock = manager.getLowStockProducts();
            if (lowStock.isEmpty()) {
                alertLabel.setText("All products are above the minimum stock level.");
            } else {
                StringBuilder sb = new StringBuilder("Low stock: ");
                for (Product product : lowStock) {
                    sb.append(product.getProductName()).append(" (Qty: ")
                      .append(product.getQuantity()).append("), ");
                }
                alertLabel.setText(sb.substring(0, sb.length() - 2));
            }
        } catch (SQLException e) {
            showError("Unable to check low stock: " + e.getMessage());
        }
    }

    private void addProduct() {
        try {
            String name = askString("Enter product name:");
            if (name == null) return;

            int quantity = askInt("Enter initial quantity:");
            double price = askDouble("Enter price:");
            int minStock = askInt("Enter minimum stock threshold:");

            Product product = new Product(name, quantity, price, minStock);
            int productId = manager.addProduct(product);
            if (productId > 0) {
                showInfo("Product added successfully with ID " + productId);
                refreshTable();
            }
        } catch (SQLException e) {
            showError("Unable to add product: " + e.getMessage());
        }
    }

    private void changeStock(boolean add) {
        int productId = askInt("Enter product ID:");
        int quantity = askInt(add ? "Enter quantity to add:" : "Enter quantity to remove:");
        try {
            boolean updated = add ? manager.updateStock(productId, quantity)
                                  : manager.removeStock(productId, quantity);
            if (updated) {
                showInfo("Stock updated successfully.");
                refreshTable();
            } else {
                showError("No product found with ID " + productId);
            }
        } catch (SQLException | IllegalArgumentException e) {
            showError("Unable to update stock: " + e.getMessage());
        }
    }

    private void deleteProduct() {
        int productId = askInt("Enter product ID to delete:");
        try {
            boolean removed = manager.deleteProduct(productId);
            if (removed) {
                showInfo("Product deleted successfully.");
                refreshTable();
            } else {
                showError("No product found with ID " + productId);
            }
        } catch (SQLException e) {
            showError("Unable to delete product: " + e.getMessage());
        }
    }

    private String askString(String message) {
        String input = JOptionPane.showInputDialog(this, message);
        if (input == null || input.trim().isEmpty()) {
            return null;
        }
        return input.trim();
    }

    private int askInt(String message) {
        while (true) {
            String input = JOptionPane.showInputDialog(this, message);
            if (input == null) {
                throw new IllegalArgumentException("Operation cancelled.");
            }
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid integer.", "Invalid input", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private double askDouble(String message) {
        while (true) {
            String input = JOptionPane.showInputDialog(this, message);
            if (input == null) {
                throw new IllegalArgumentException("Operation cancelled.");
            }
            try {
                return Double.parseDouble(input.trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number.", "Invalid input", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
