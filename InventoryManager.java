package inventory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryManager {
    private Connection connection;
    private final boolean useDatabase;
    private final List<Product> memoryProducts = new ArrayList<>();
    private int nextProductId = 1;

    public InventoryManager() {
        Connection con = null;
        boolean connected = false;
        try {
            con = DBConnection.getConnection();
            connected = true;
        } catch (SQLException e) {
            System.err.println("Database unavailable, using in-memory inventory fallback. " + e.getMessage());
        }

        this.connection = con;
        this.useDatabase = connected;

        if (!useDatabase) {
            memoryProducts.add(new Product(nextProductId++, "Laptop", 10, 55000, 3));
            memoryProducts.add(new Product(nextProductId++, "Mouse", 50, 500, 10));
            memoryProducts.add(new Product(nextProductId++, "Keyboard", 20, 1200, 5));
        }
    }

    public boolean isUsingDatabase() {
        return useDatabase;
    }

    public void close() {
        if (!useDatabase) {
            return;
        }
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Unable to close connection: " + e.getMessage());
        }
    }

    public int addProduct(Product product) throws SQLException {
        if (useDatabase) {
            String query = "INSERT INTO products(product_name, quantity, price, minimum_stock) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                pst.setString(1, product.getProductName());
                pst.setInt(2, product.getQuantity());
                pst.setDouble(3, product.getPrice());
                pst.setInt(4, product.getMinimumStock());
                pst.executeUpdate();

                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        product.setProductId(id);
                        return id;
                    }
                }
            }
            return -1;
        }

        if (product.getProductId() == 0) {
            product.setProductId(nextProductId++);
        }
        memoryProducts.add(product);
        return product.getProductId();
    }

    public boolean updateStock(int productId, int quantityChange) throws SQLException {
        if (useDatabase) {
            String query = "UPDATE products SET quantity = quantity + ? WHERE product_id = ?";
            try (PreparedStatement pst = connection.prepareStatement(query)) {
                pst.setInt(1, quantityChange);
                pst.setInt(2, productId);
                return pst.executeUpdate() == 1;
            }
        }

        Product product = getProductById(productId);
        if (product == null) {
            return false;
        }
        product.setQuantity(product.getQuantity() + quantityChange);
        return true;
    }

    public boolean removeStock(int productId, int quantity) throws SQLException {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity to remove must be positive.");
        }
        return updateStock(productId, -quantity);
    }

    public boolean deleteProduct(int productId) throws SQLException {
        if (useDatabase) {
            String query = "DELETE FROM products WHERE product_id = ?";
            try (PreparedStatement pst = connection.prepareStatement(query)) {
                pst.setInt(1, productId);
                return pst.executeUpdate() == 1;
            }
        }
        return memoryProducts.removeIf(product -> product.getProductId() == productId);
    }

    public boolean updateProductDetails(Product product) throws SQLException {
        if (useDatabase) {
            String query = "UPDATE products SET product_name = ?, quantity = ?, price = ?, minimum_stock = ? WHERE product_id = ?";
            try (PreparedStatement pst = connection.prepareStatement(query)) {
                pst.setString(1, product.getProductName());
                pst.setInt(2, product.getQuantity());
                pst.setDouble(3, product.getPrice());
                pst.setInt(4, product.getMinimumStock());
                pst.setInt(5, product.getProductId());
                return pst.executeUpdate() == 1;
            }
        }

        Product existing = getProductById(product.getProductId());
        if (existing == null) {
            return false;
        }
        existing.setProductName(product.getProductName());
        existing.setQuantity(product.getQuantity());
        existing.setPrice(product.getPrice());
        existing.setMinimumStock(product.getMinimumStock());
        return true;
    }

    public Product getProductById(int productId) throws SQLException {
        if (useDatabase) {
            String query = "SELECT * FROM products WHERE product_id = ?";
            try (PreparedStatement pst = connection.prepareStatement(query)) {
                pst.setInt(1, productId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        return new Product(
                                rs.getInt("product_id"),
                                rs.getString("product_name"),
                                rs.getInt("quantity"),
                                rs.getDouble("price"),
                                rs.getInt("minimum_stock")
                        );
                    }
                }
            }
            return null;
        }

        for (Product product : memoryProducts) {
            if (product.getProductId() == productId) {
                return product;
            }
        }
        return null;
    }

    public List<Product> getAllProducts() throws SQLException {
        if (useDatabase) {
            String query = "SELECT * FROM products ORDER BY product_id";
            List<Product> products = new ArrayList<>();
            try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(query)) {
                while (rs.next()) {
                    products.add(new Product(
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getInt("quantity"),
                            rs.getDouble("price"),
                            rs.getInt("minimum_stock")
                    ));
                }
            }
            return products;
        }

        return new ArrayList<>(memoryProducts);
    }

    public List<Product> getLowStockProducts() throws SQLException {
        if (useDatabase) {
            String query = "SELECT * FROM products WHERE quantity <= minimum_stock ORDER BY product_id";
            List<Product> products = new ArrayList<>();
            try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(query)) {
                while (rs.next()) {
                    products.add(new Product(
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getInt("quantity"),
                            rs.getDouble("price"),
                            rs.getInt("minimum_stock")
                    ));
                }
            }
            return products;
        }

        List<Product> lowStock = new ArrayList<>();
        for (Product product : memoryProducts) {
            if (product.isLowStock()) {
                lowStock.add(product);
            }
        }
        return lowStock;
    }
}
