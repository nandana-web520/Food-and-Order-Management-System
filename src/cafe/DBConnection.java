/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafe;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/cafe_db";
    private static final String USER = "root";        // Change to your MySQL username
    private static final String PASSWORD = "root";    // Change to your MySQL password
    private static boolean migrated = false;

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            if (!migrated) {
                runMigrations(conn);
                migrated = true;
            }
            return conn;
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "MySQL Driver not found!\nAdd mysql-connector-java.jar to your project libraries.", "Driver Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database Connection Failed!\n" + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    /**
     * Ensures all required columns exist in the database tables.
     * Safely adds missing columns without affecting existing data.
     */
    private static void runMigrations(Connection conn) {
        try {
            Statement stmt = conn.createStatement();
            // Orders table — add missing columns if they don't exist
            safeAlterTable(stmt, "ALTER TABLE orders ADD COLUMN status VARCHAR(30) DEFAULT 'Pending'");
            safeAlterTable(stmt, "ALTER TABLE orders ADD COLUMN order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
            // Customers table — add missing columns if they don't exist
            safeAlterTable(stmt, "ALTER TABLE customers ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
            stmt.close();
        } catch (Exception e) {
            // Migration errors are non-fatal, app can still run
            System.err.println("Migration note: " + e.getMessage());
        }
    }

    private static void safeAlterTable(Statement stmt, String sql) {
        try {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            // Error code 1060 = "Duplicate column name" = column already exists, which is fine
            if (e.getErrorCode() != 1060) {
                System.err.println("Migration note: " + e.getMessage());
            }
        }
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {}
        }
    }
}