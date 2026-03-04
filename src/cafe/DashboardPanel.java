package cafe;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Dashboard / Home panel showing summary cards with live data from the
 * database.
 */
public class DashboardPanel extends JPanel {

    private JLabel lblCustomers, lblCategories, lblMenuItems, lblOrders, lblRevenue;

    public DashboardPanel() {
        initUI();
        loadStats();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(255, 248, 240));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Welcome section
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(new Color(255, 248, 240));
        welcomePanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel lblWelcome = new JLabel("Welcome to Food and Order Management System");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblWelcome.setForeground(new Color(62, 39, 35));

        JLabel lblSubtitle = new JLabel("Here's a quick overview of your cafe");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(120, 100, 90));

        welcomePanel.add(lblWelcome, BorderLayout.NORTH);
        welcomePanel.add(lblSubtitle, BorderLayout.SOUTH);

        // Summary cards
        JPanel cardsRow = new JPanel(new GridLayout(1, 5, 18, 0));
        cardsRow.setBackground(new Color(255, 248, 240));

        lblCustomers = new JLabel("...", JLabel.CENTER);
        lblCategories = new JLabel("...", JLabel.CENTER);
        lblMenuItems = new JLabel("...", JLabel.CENTER);
        lblOrders = new JLabel("...", JLabel.CENTER);
        lblRevenue = new JLabel("...", JLabel.CENTER);

        cardsRow.add(createCard("", "Customers", lblCustomers, new Color(33, 150, 243)));
        cardsRow.add(createCard("", "Categories", lblCategories, new Color(76, 175, 80)));
        cardsRow.add(createCard("", "Menu Items", lblMenuItems, new Color(255, 152, 0)));
        cardsRow.add(createCard("", "Orders", lblOrders, new Color(156, 39, 176)));
        cardsRow.add(createCard("", "Revenue", lblRevenue, new Color(0, 150, 136)));

        // Refresh button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(new Color(255, 248, 240));
        JButton btnRefresh = new JButton("Refresh Stats");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRefresh.setBackground(new Color(62, 39, 35));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> loadStats());
        bottomPanel.add(btnRefresh);

        // Center area — cards + spacer
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(255, 248, 240));
        centerPanel.add(cardsRow, BorderLayout.NORTH);
        centerPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(welcomePanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createCard(String icon, String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 220, 210), 1),
                new EmptyBorder(20, 15, 20, 15)));

        JLabel lblIcon = new JLabel(icon, JLabel.CENTER);
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 30));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel(title, JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(new Color(100, 90, 80));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(lblIcon);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(lblTitle);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(valueLabel);

        return card;
    }

    private void loadStats() {
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        try {
            lblCustomers.setText(String.valueOf(getCount(conn, "SELECT COUNT(*) FROM customers")));
            lblCategories.setText(String.valueOf(getCount(conn, "SELECT COUNT(*) FROM categories")));
            lblMenuItems.setText(String.valueOf(getCount(conn, "SELECT COUNT(*) FROM menu_items")));
            lblOrders.setText(String.valueOf(getCount(conn, "SELECT COUNT(*) FROM orders")));
            double revenue = getSum(conn,
                    "SELECT COALESCE(SUM(total_amount),0) FROM orders WHERE status != 'Cancelled'");
            lblRevenue.setText("$" + String.format("%.0f", revenue));
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private int getCount(Connection conn, String sql) throws SQLException {
        ResultSet rs = conn.prepareStatement(sql).executeQuery();
        rs.next();
        return rs.getInt(1);
    }

    private double getSum(Connection conn, String sql) throws SQLException {
        ResultSet rs = conn.prepareStatement(sql).executeQuery();
        rs.next();
        return rs.getDouble(1);
    }
}
