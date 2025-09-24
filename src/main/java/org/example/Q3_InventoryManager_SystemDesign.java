package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Q3_InventoryManager_SystemDesign {
    private final Connection connection;

    public Q3_InventoryManager_SystemDesign() throws SQLException {
        // Use in-memory SQLite database
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        initSchema();
    }

    // Create products and sales tables
    private void initSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(
                    "CREATE TABLE products (" +
                            " product_id INTEGER PRIMARY KEY," +
                            " name TEXT," +
                            " price REAL," +
                            " stock INTEGER)"
            );

            stmt.executeUpdate(
                    "CREATE TABLE sales (" +
                            " sale_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            " product_id INTEGER," +
                            " quantity_sold INTEGER," +
                            " FOREIGN KEY(product_id) REFERENCES products(product_id))"
            );
        }
    }

    // Add new product
    public void addProduct(int id, String name, double price, int stock) throws SQLException {
        String sql = "INSERT OR REPLACE INTO products(product_id, name, price, stock) VALUES(?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setDouble(3, price);
            ps.setInt(4, stock);
            ps.executeUpdate();
        }
    }

    // Record a sale if stock is enough
    public void recordSale(int productId, int qty) throws SQLException {
        String checkSql = "SELECT stock FROM products WHERE product_id=?";
        try (PreparedStatement ps = connection.prepareStatement(checkSql)) {
            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                System.out.println("Product not found.");
                return;
            }
            int currentStock = rs.getInt("stock");

            if (currentStock < qty) {
                System.out.println("Not enough stock for product " + productId);
                return;
            }

            // Deduct stock
            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE products SET stock = stock - ? WHERE product_id=?")) {
                update.setInt(1, qty);
                update.setInt(2, productId);
                update.executeUpdate();
            }

            // Insert into sales
            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO sales(product_id, quantity_sold) VALUES(?, ?)")) {
                insert.setInt(1, productId);
                insert.setInt(2, qty);
                insert.executeUpdate();
            }
        }
    }

    // Fetch top-selling products
    public List<String> topSellingProducts() throws SQLException {
        String sql =
                "SELECT p.name, SUM(s.quantity_sold) AS total " +
                        "FROM sales s JOIN products p ON s.product_id = p.product_id " +
                        "GROUP BY p.product_id " +
                        "ORDER BY total DESC, p.product_id ASC " +
                        "LIMIT 3";

        List<String> output = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                output.add(rs.getString("name") + "," + rs.getInt("total"));
            }
        }
        return output;
    }

    // Quick demo
    public static void main(String[] args) {
        try {
            Q3_InventoryManager_SystemDesign mgr = new Q3_InventoryManager_SystemDesign();

            mgr.addProduct(1, "Laptop", 1200, 10);
            mgr.addProduct(2, "Mouse", 25, 50);
            mgr.addProduct(3, "Keyboard", 45, 30);
            mgr.addProduct(4, "Monitor", 200, 15);

            mgr.recordSale(1, 2);
            mgr.recordSale(2, 12);
            mgr.recordSale(3, 5);
            mgr.recordSale(4, 3);
            mgr.recordSale(2, 15);

            for (String item : mgr.topSellingProducts()) {
                System.out.println(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

