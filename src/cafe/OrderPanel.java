package cafe;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Order management panel — place new orders, manage cart, update order status.
 * Embedded inside MainApp via CardLayout.
 */
public class OrderPanel extends JPanel {

    private JComboBox<String> cmbCustomer, cmbItem, cmbStatus;
    private JTextField txtQty, txtTotalDisplay;
    private JButton btnAddItem, btnRemoveItem, btnPlaceOrder, btnClear, btnDeleteOrder;
    private JTable cartTable, ordersTable;
    private DefaultTableModel cartModel, ordersModel;
    private int[] customerIds, itemIds;
    private double[] itemPrices;
    private double total = 0;
    private int selectedOrderId = -1;

    public OrderPanel() {
        initUI();
        loadCustomers();
        loadItems();
        loadOrders();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(255, 248, 240));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // Title
        JLabel title = new JLabel("Order Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(62, 39, 35));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));

        // ── Left: New Order ─────────────────────────────────────────────
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBackground(new Color(255, 248, 240));
        leftPanel.setBorder(BorderFactory.createTitledBorder("New Order"));
        leftPanel.setPreferredSize(new Dimension(420, 0));

        JPanel topForm = new JPanel(new GridBagLayout());
        topForm.setBackground(new Color(255, 248, 240));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0;
        g.gridy = 0;
        topForm.add(new JLabel("Customer:"), g);
        g.gridx = 1;
        cmbCustomer = new JComboBox<>();
        cmbCustomer.setPreferredSize(new Dimension(180, 25));
        topForm.add(cmbCustomer, g);

        g.gridx = 0;
        g.gridy = 1;
        topForm.add(new JLabel("Menu Item:"), g);
        g.gridx = 1;
        cmbItem = new JComboBox<>();
        topForm.add(cmbItem, g);

        g.gridx = 0;
        g.gridy = 2;
        topForm.add(new JLabel("Quantity:"), g);
        g.gridx = 1;
        txtQty = new JTextField("1");
        topForm.add(txtQty, g);

        JPanel addBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        addBtnRow.setBackground(new Color(255, 248, 240));
        btnAddItem = makeBtn("+ Add to Cart", new Color(76, 175, 80));
        btnRemoveItem = makeBtn("Remove Selected", new Color(244, 67, 54));
        addBtnRow.add(btnAddItem);
        addBtnRow.add(btnRemoveItem);
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 2;
        topForm.add(addBtnRow, g);

        // Cart table
        cartModel = new DefaultTableModel(new String[] { "Item", "Qty", "Unit Price", "Subtotal" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(24);

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.setBackground(new Color(255, 248, 240));
        totalPanel.add(new JLabel("Total: $"));
        txtTotalDisplay = new JTextField("0.00", 8);
        txtTotalDisplay.setEditable(false);
        txtTotalDisplay.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalPanel.add(txtTotalDisplay);

        JPanel orderBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        orderBtnRow.setBackground(new Color(255, 248, 240));
        btnPlaceOrder = makeBtn("Place Order", new Color(33, 150, 243));
        btnClear = makeBtn("Clear", new Color(158, 158, 158));
        orderBtnRow.add(btnPlaceOrder);
        orderBtnRow.add(btnClear);

        JPanel cartBottom = new JPanel(new BorderLayout());
        cartBottom.setBackground(new Color(255, 248, 240));
        cartBottom.add(totalPanel, BorderLayout.NORTH);
        cartBottom.add(orderBtnRow, BorderLayout.SOUTH);

        leftPanel.add(topForm, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        leftPanel.add(cartBottom, BorderLayout.SOUTH);

        // ── Right: Orders list ──────────────────────────────────────────
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBackground(new Color(255, 248, 240));
        rightPanel.setBorder(BorderFactory.createTitledBorder("All Orders"));

        ordersModel = new DefaultTableModel(new String[] { "Order ID", "Customer", "Date", "Total", "Status" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        ordersTable = new JTable(ordersModel);
        ordersTable.setRowHeight(25);
        ordersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        statusPanel.setBackground(new Color(255, 248, 240));
        statusPanel.add(new JLabel("Change Status:"));
        cmbStatus = new JComboBox<>(new String[] { "Pending", "Preparing", "Ready", "Served", "Cancelled" });
        JButton btnUpdateStatus = makeBtn("Update Status", new Color(255, 152, 0));
        btnDeleteOrder = makeBtn("Delete Order", new Color(244, 67, 54));
        statusPanel.add(cmbStatus);
        statusPanel.add(btnUpdateStatus);
        statusPanel.add(btnDeleteOrder);

        rightPanel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);
        rightPanel.add(statusPanel, BorderLayout.SOUTH);

        // Combine left and right
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(new Color(255, 248, 240));
        contentPanel.add(leftPanel, BorderLayout.WEST);
        contentPanel.add(rightPanel, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(255, 248, 240));
        topPanel.add(title, BorderLayout.NORTH);

        add(topPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        // Listeners
        btnAddItem.addActionListener(e -> addToCart());
        btnRemoveItem.addActionListener(e -> removeFromCart());
        btnPlaceOrder.addActionListener(e -> placeOrder());
        btnClear.addActionListener(e -> clearCart());
        btnUpdateStatus.addActionListener(e -> updateOrderStatus());
        btnDeleteOrder.addActionListener(e -> deleteOrder());
        ordersTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = ordersTable.getSelectedRow();
                if (row >= 0)
                    selectedOrderId = (int) ordersModel.getValueAt(row, 0);
            }
        });
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void loadCustomers() {
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        cmbCustomer.addItem("-- Walk-in Customer --");
        java.util.List<Integer> ids = new java.util.ArrayList<>();
        ids.add(-1);
        try {
            ResultSet rs = conn.prepareStatement("SELECT customer_id, name FROM customers ORDER BY name")
                    .executeQuery();
            while (rs.next()) {
                cmbCustomer.addItem(rs.getString("name"));
                ids.add(rs.getInt("customer_id"));
            }
            customerIds = ids.stream().mapToInt(i -> i).toArray();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private void loadItems() {
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        java.util.List<Integer> ids = new java.util.ArrayList<>();
        java.util.List<Double> prices = new java.util.ArrayList<>();
        try {
            ResultSet rs = conn
                    .prepareStatement(
                            "SELECT item_id, item_name, price FROM menu_items WHERE available=1 ORDER BY item_name")
                    .executeQuery();
            while (rs.next()) {
                cmbItem.addItem(rs.getString("item_name") + " ($" + String.format("%.2f", rs.getDouble("price")) + ")");
                ids.add(rs.getInt("item_id"));
                prices.add(rs.getDouble("price"));
            }
            itemIds = ids.stream().mapToInt(i -> i).toArray();
            itemPrices = prices.stream().mapToDouble(d -> d).toArray();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private void addToCart() {
        if (cmbItem.getItemCount() == 0)
            return;
        int idx = cmbItem.getSelectedIndex();
        int qty;
        try {
            qty = Integer.parseInt(txtQty.getText().trim());
            if (qty <= 0)
                throw new Exception();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter valid quantity!");
            return;
        }
        String itemName = cmbItem.getItemAt(idx).toString().split(" \\(")[0];
        double price = itemPrices[idx];
        double subtotal = price * qty;
        cartModel.addRow(new Object[] { itemName, qty, String.format("%.2f", price), String.format("%.2f", subtotal) });
        total += subtotal;
        txtTotalDisplay.setText(String.format("%.2f", total));
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select item in cart!");
            return;
        }
        total -= Double.parseDouble(cartModel.getValueAt(row, 3).toString());
        cartModel.removeRow(row);
        txtTotalDisplay.setText(String.format("%.2f", total));
    }

    private void clearCart() {
        cartModel.setRowCount(0);
        total = 0;
        txtTotalDisplay.setText("0.00");
    }

    private void placeOrder() {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        try {
            conn.setAutoCommit(false);
            Integer custId = customerIds[cmbCustomer.getSelectedIndex()];
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO orders (customer_id, order_date, total_amount) VALUES (?, NOW(), ?)",
                    Statement.RETURN_GENERATED_KEYS);
            if (custId == -1)
                ps.setNull(1, Types.INTEGER);
            else
                ps.setInt(1, custId);
            ps.setDouble(2, total);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int orderId = keys.getInt(1);

            PreparedStatement ps2 = conn.prepareStatement(
                    "INSERT INTO order_items (order_id, item_id, quantity, unit_price) VALUES (?,?,?,?)");
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String itemName = cartModel.getValueAt(i, 0).toString();
                int qty = (int) cartModel.getValueAt(i, 1);
                double unitPrice = Double.parseDouble(cartModel.getValueAt(i, 2).toString());
                int iIdx = -1;
                for (int j = 0; j < cmbItem.getItemCount(); j++)
                    if (cmbItem.getItemAt(j).toString().startsWith(itemName)) {
                        iIdx = j;
                        break;
                    }
                ps2.setInt(1, orderId);
                ps2.setInt(2, itemIds[iIdx]);
                ps2.setInt(3, qty);
                ps2.setDouble(4, unitPrice);
                ps2.addBatch();
            }
            ps2.executeBatch();
            conn.commit();
            JOptionPane.showMessageDialog(this,
                    "Order #" + orderId + " placed! Total: $" + String.format("%.2f", total));
            clearCart();
            loadOrders();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(this, e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            DBConnection.closeConnection(conn);
        }
    }

    private void loadOrders() {
        ordersModel.setRowCount(0);
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        try {
            // Fix any existing rows where order_date is NULL
            conn.prepareStatement("UPDATE orders SET order_date = NOW() WHERE order_date IS NULL").executeUpdate();

            // Use DATE_FORMAT server-side — avoids all JDBC Timestamp issues
            String sql = "SELECT o.order_id, "
                    + "COALESCE(c.name, 'Walk-in') AS customer_name, "
                    + "DATE_FORMAT(o.order_date, '%d-%b-%Y %H:%i') AS fmt_date, "
                    + "o.total_amount, o.status "
                    + "FROM orders o "
                    + "LEFT JOIN customers c ON o.customer_id = c.customer_id "
                    + "ORDER BY o.order_id DESC LIMIT 100";
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next()) {
                String dateStr = rs.getString("fmt_date");
                if (dateStr == null || dateStr.isEmpty())
                    dateStr = "-";
                ordersModel.addRow(new Object[] {
                        rs.getInt("order_id"),
                        rs.getString("customer_name"),
                        dateStr,
                        String.format("$%.2f", rs.getDouble("total_amount")),
                        rs.getString("status")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Load Orders Error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private void updateOrderStatus() {
        if (selectedOrderId < 0) {
            JOptionPane.showMessageDialog(this, "Select an order first!");
            return;
        }
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        try {
            PreparedStatement ps = conn.prepareStatement("UPDATE orders SET status=? WHERE order_id=?");
            ps.setString(1, cmbStatus.getSelectedItem().toString());
            ps.setInt(2, selectedOrderId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Status updated!");
            loadOrders();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private void deleteOrder() {
        if (selectedOrderId < 0) {
            JOptionPane.showMessageDialog(this, "Select an order!");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Delete order #" + selectedOrderId + "?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (c != JOptionPane.YES_OPTION)
            return;
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM orders WHERE order_id=?");
            ps.setInt(1, selectedOrderId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Order deleted!");
            selectedOrderId = -1;
            loadOrders();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
    }
}
