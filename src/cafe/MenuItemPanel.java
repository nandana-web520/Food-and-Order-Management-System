package cafe;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Menu Item management panel — CRUD operations for menu items.
 * Embedded inside MainApp via CardLayout.
 */
public class MenuItemPanel extends JPanel {

    private JTextField txtName, txtPrice;
    private JComboBox<String> cmbCategory;
    private JCheckBox chkAvailable;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private JTable table;
    private DefaultTableModel model;
    private int selectedId = -1;
    private int[] categoryIds;

    public MenuItemPanel() {
        initUI();
        loadCategories();
        loadTable();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(255, 248, 240));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // Title
        JLabel title = new JLabel("Menu Item Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(62, 39, 35));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 248, 240));
        formPanel.setBorder(BorderFactory.createTitledBorder("Menu Item Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0;
        g.gridy = 0;
        formPanel.add(new JLabel("Item Name:"), g);
        g.gridx = 1;
        txtName = new JTextField(18);
        formPanel.add(txtName, g);
        g.gridx = 2;
        formPanel.add(new JLabel("Price ($):"), g);
        g.gridx = 3;
        txtPrice = new JTextField(10);
        formPanel.add(txtPrice, g);

        g.gridx = 0;
        g.gridy = 1;
        formPanel.add(new JLabel("Category:"), g);
        g.gridx = 1;
        cmbCategory = new JComboBox<>();
        formPanel.add(cmbCategory, g);
        g.gridx = 2;
        formPanel.add(new JLabel("Available:"), g);
        g.gridx = 3;
        chkAvailable = new JCheckBox();
        chkAvailable.setBackground(new Color(255, 248, 240));
        chkAvailable.setSelected(true);
        formPanel.add(chkAvailable, g);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setBackground(new Color(255, 248, 240));
        btnAdd = makeBtn("Add", new Color(76, 175, 80));
        btnUpdate = makeBtn("Update", new Color(33, 150, 243));
        btnDelete = makeBtn("Delete", new Color(244, 67, 54));
        btnClear = makeBtn("Clear", new Color(158, 158, 158));
        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnClear);
        g.gridx = 0;
        g.gridy = 2;
        g.gridwidth = 4;
        formPanel.add(btnRow, g);

        // Table
        model = new DefaultTableModel(new String[] { "ID", "Item Name", "Price", "Category", "Available" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        JScrollPane scroll = new JScrollPane(table);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(255, 248, 240));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // Listeners
        btnAdd.addActionListener(e -> addItem());
        btnUpdate.addActionListener(e -> updateItem());
        btnDelete.addActionListener(e -> deleteItem());
        btnClear.addActionListener(e -> clearForm());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectRow();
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

    private void loadCategories() {
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        try {
            ResultSet rs = conn.prepareStatement("SELECT * FROM categories ORDER BY category_name").executeQuery();
            java.util.List<Integer> ids = new java.util.ArrayList<>();
            while (rs.next()) {
                cmbCategory.addItem(rs.getString("category_name"));
                ids.add(rs.getInt("category_id"));
            }
            categoryIds = ids.stream().mapToInt(i -> i).toArray();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private void loadTable() {
        model.setRowCount(0);
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        try {
            String sql = "SELECT m.item_id, m.item_name, m.price, c.category_name, m.available FROM menu_items m JOIN categories c ON m.category_id=c.category_id ORDER BY m.item_id";
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next())
                model.addRow(new Object[] { rs.getInt(1), rs.getString(2), String.format("%.2f", rs.getDouble(3)),
                        rs.getString(4), rs.getBoolean(5) ? "Yes" : "No" });
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private void selectRow() {
        int row = table.getSelectedRow();
        if (row < 0)
            return;
        selectedId = (int) model.getValueAt(row, 0);
        txtName.setText((String) model.getValueAt(row, 1));
        txtPrice.setText(model.getValueAt(row, 2).toString());
        String cat = (String) model.getValueAt(row, 3);
        for (int i = 0; i < cmbCategory.getItemCount(); i++)
            if (cmbCategory.getItemAt(i).equals(cat)) {
                cmbCategory.setSelectedIndex(i);
                break;
            }
        chkAvailable.setSelected("Yes".equals(model.getValueAt(row, 4)));
    }

    private void addItem() {
        if (txtName.getText().trim().isEmpty() || txtPrice.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Price required!");
            return;
        }
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO menu_items (item_name, price, category_id, available) VALUES (?,?,?,?)");
            ps.setString(1, txtName.getText().trim());
            ps.setDouble(2, Double.parseDouble(txtPrice.getText().trim()));
            ps.setInt(3, categoryIds[cmbCategory.getSelectedIndex()]);
            ps.setBoolean(4, chkAvailable.isSelected());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Item added!");
            clearForm();
            loadTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private void updateItem() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first!");
            return;
        }
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE menu_items SET item_name=?, price=?, category_id=?, available=? WHERE item_id=?");
            ps.setString(1, txtName.getText().trim());
            ps.setDouble(2, Double.parseDouble(txtPrice.getText().trim()));
            ps.setInt(3, categoryIds[cmbCategory.getSelectedIndex()]);
            ps.setBoolean(4, chkAvailable.isSelected());
            ps.setInt(5, selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Item updated!");
            clearForm();
            loadTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private void deleteItem() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first!");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Delete this item?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (c != JOptionPane.YES_OPTION)
            return;
        Connection conn = DBConnection.getConnection();
        if (conn == null)
            return;
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM menu_items WHERE item_id=?");
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Deleted!");
            clearForm();
            loadTable();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtPrice.setText("");
        chkAvailable.setSelected(true);
        selectedId = -1;
        table.clearSelection();
    }
}
