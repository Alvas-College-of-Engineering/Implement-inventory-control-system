package inventory;

public class Product {
    private int productId;
    private String productName;
    private int quantity;
    private double price;
    private int minimumStock;

    public Product(int productId, String productName, int quantity, double price, int minimumStock) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.minimumStock = minimumStock;
    }

    public Product(String productName, int quantity, double price, int minimumStock) {
        this(0, productName, quantity, price, minimumStock);
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public int getMinimumStock() {
        return minimumStock;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setMinimumStock(int minimumStock) {
        this.minimumStock = minimumStock;
    }

    public boolean isLowStock() {
        return quantity <= minimumStock;
    }

    @Override
    public String toString() {
        return String.format("%d | %s | %d | %.2f | %d", productId, productName, quantity, price, minimumStock);
    }
}
