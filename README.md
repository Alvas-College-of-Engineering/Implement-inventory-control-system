# Smart Inventory Control System

A Java desktop inventory management system using MySQL and JDBC. The app supports product addition, stock updates, removals, low-stock alerts, inventory display, and a Swing GUI.

## Project Structure

- `src/inventory/Product.java` - Product entity class
- `src/inventory/DBConnection.java` - JDBC connection helper
- `src/inventory/InventoryManager.java` - Database CRUD and inventory operations
- `src/inventory/InventoryGUI.java` - Swing UI with inventory controls
- `src/inventory/Main.java` - Application entry point
- `database/inventory_db.sql` - MySQL schema and sample data

## Prerequisites

- Java JDK 11 or newer
- MySQL server
- MySQL Connector/J driver
- IDE such as IntelliJ IDEA, Eclipse, or NetBeans

## Setup

1. Import the project into your IDE or use the command line.
2. Run the SQL script in `database/inventory_db.sql` to create the database and sample data.
3. Update the database credentials in `src/inventory/DBConnection.java` if needed.

    private static final String URL = "jdbc:mysql://localhost:3306/inventory_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

4. Add the MySQL Connector/J JAR to the project classpath.

If the JDBC driver is unavailable, the application will still start in an in-memory fallback mode so you can use the Swing interface without a database connection.

## Running the Application

### From an IDE

- Compile and run `inventory.Main`.
- The Swing GUI should start and show the current inventory.

### From the command line

1. Compile the sources:

```powershell
javac -d out src\inventory\*.java
```

2. Run the app (replace `mysql-connector-java-x.x.x.jar` with your connector jar file name):

```powershell
java -cp out;path\to\mysql-connector-java-x.x.x.jar inventory.Main
```

## Features

- Add new products
- Update stock quantities
- Remove stock quantities
- Delete products
- Display current inventory
- Low stock alerts
- JDBC database persistence
- Swing-based desktop interface

## Future Enhancements

- Add a login screen
- Export inventory reports to Excel or PDF
- Barcode scanner integration
- REST API backend with Spring Boot
- Use a proper configuration file for credentials
