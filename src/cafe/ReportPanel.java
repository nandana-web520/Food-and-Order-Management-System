package cafe;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Reports panel — tabbed view with sales summary, top items, order details,
 * customer orders.
 * Embedded inside MainApp via CardLayout.
 */
public class ReportPanel extends JPanel {

    private JTabbedPane tabs;

    public ReportPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(255, 248, 240));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // Title
        JLabel title = new JLabel("Reports & Summary");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(62, 39, 35));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));

        tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("Sales Summary", buildSalesPanel());
        tabs.addTab("Top Selling Items", buildTopItemsPanel());
        tabs.addTab("Order Details", buildOrderDetailsPanel());
        tabs.addTab("Customer Orders", buildCustomerOrdersPanel());

        add(title, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildSalesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(255, 248, 240));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        DefaultTableModel model = new DefaultTableModel(new String[] { "Date", "Orders Count", "Total Sales ($)" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        loadSalesData(model);

        JButton refresh = new JButton("Refresh");
        refresh.setBackground(new Color(0, 150, 136));
        refresh.setForeground(Color.WHITE);
        refresh.setFocusPainted(false);
        refresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refresh.addActionListener(e -> {
            model.setRowCount(0);
            loadSalesData(model);
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(new Color(255, 248, 240));
        top.add(new JLabel("Daily Sales (Last 30 days):"));
        top.add(refresh);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadSalesData(DefaultTableModel model) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                String sql = "SELECT DATE(order_date) as day, COUNT(*) as cnt, SUM(total_amount) as total FROM orders WHERE status != 'Cancelled' GROUP BY DATE(order_date) ORDER BY day DESC LIMIT 30";
                ResultSet rs = conn.prepareStatement(sql).executeQuery();
                while (rs.next())
                    model.addRow(
                            new Object[] { rs.getString(1), rs.getInt(2), String.format("%.2f", rs.getDouble(3)) });
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
    }

    private JPanel buildTopItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(255, 248, 240));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        DefaultTableModel model = new DefaultTableModel(
                new String[] { "Item Name", "Category", "Total Qty Sold", "Total Revenue ($)" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                String sql = "SELECT m.item_name, c.category_name, SUM(oi.quantity) as qty, SUM(oi.quantity * oi.unit_price) as revenue "
                        +
                        "FROM order_items oi JOIN menu_items m ON oi.item_id=m.item_id JOIN categories c ON m.category_id=c.category_id "
                        +
                        "GROUP BY m.item_id ORDER BY qty DESC LIMIT 20";
                ResultSet rs = conn.prepareStatement(sql).executeQuery();
                while (rs.next())
                    model.addRow(new Object[] { rs.getString(1), rs.getString(2), rs.getInt(3),
                            String.format("%.2f", rs.getDouble(4)) });
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        panel.add(new JLabel("Top Selling Items:"), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildOrderDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(255, 248, 240));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        DefaultTableModel model = new DefaultTableModel(
                new String[] { "Order ID", "Customer", "Item", "Qty", "Price", "Subtotal", "Status" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                String sql = "SELECT o.order_id, COALESCE(c.name,'Walk-in'), m.item_name, oi.quantity, oi.unit_price, (oi.quantity*oi.unit_price), o.status "
                        +
                        "FROM order_items oi JOIN orders o ON oi.order_id=o.order_id JOIN menu_items m ON oi.item_id=m.item_id "
                        +
                        "LEFT JOIN customers c ON o.customer_id=c.customer_id ORDER BY o.order_id DESC LIMIT 100";
                ResultSet rs = conn.prepareStatement(sql).executeQuery();
                while (rs.next())
                    model.addRow(new Object[] { rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4),
                            String.format("%.2f", rs.getDouble(5)), String.format("%.2f", rs.getDouble(6)),
                            rs.getString(7) });
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        panel.add(new JLabel("Detailed Order Items (Last 100):"), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCustomerOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(255, 248, 240));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        DefaultTableModel model = new DefaultTableModel(
                new String[] { "Customer Name", "Phone", "Total Orders", "Total Spent ($)" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                String sql = "SELECT c.name, c.phone, COUNT(o.order_id), SUM(o.total_amount) FROM customers c LEFT JOIN orders o ON c.customer_id=o.customer_id GROUP BY c.customer_id ORDER BY SUM(o.total_amount) DESC";
                ResultSet rs = conn.prepareStatement(sql).executeQuery();
                while (rs.next())
                    model.addRow(new Object[] { rs.getString(1), rs.getString(2), rs.getInt(3),
                            String.format("%.2f", rs.getDouble(4)) });
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        panel.add(new JLabel("Customer Purchase Summary:"), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }
}
