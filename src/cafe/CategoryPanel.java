package cafe;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Category management panel — CRUD operations for categories.
 * Embedded inside MainApp via CardLayout.
 */
public class CategoryPanel extends JPanel {

    private JTextField txtName, txtDesc, txtSearch;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch;
    private JTable table;
    private DefaultTableModel model;
    private int selectedId = -1;

    public CategoryPanel() {
        initUI();
        loadTable("");
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(255, 248, 240));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // Title
        JLabel title = new JLabel("Category Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(62, 39, 35));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 248, 240));
        formPanel.setBorder(BorderFactory.createTitledBorder("Category Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; formPanel.add(new JLabel("Category Name:"), g);
        g.gridx = 1; txtName = new JTextField(20); formPanel.add(txtName, g);
        g.gridx = 0; g.gridy = 1; formPanel.add(new JLabel("Description:"), g);
        g.gridx = 1; txtDesc = new JTextField(20); formPanel.add(txtDesc, g);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setBackground(new Color(255, 248, 240));
        btnAdd    = makeBtn("Add",    new Color(76, 175, 80));
        btnUpdate = makeBtn("Update", new Color(33, 150, 243));
        btnDelete = makeBtn("Delete", new Color(244, 67, 54));
        btnClear  = makeBtn("Clear",  new Color(158, 158, 158));
        btnRow.add(btnAdd); btnRow.add(btnUpdate); btnRow.add(btnDelete); btnRow.add(btnClear);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; formPanel.add(btnRow, g);

        // Search
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(new Color(255, 248, 240));
        txtSearch = new JTextField(20);
        btnSearch = makeBtn("Search", new Color(0, 150, 136));
        JButton btnRefresh = makeBtn("Refresh", new Color(158, 158, 158));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "Category Name", "Description"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        JScrollPane scroll = new JScrollPane(table);

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.setBackground(new Color(255, 248, 240));
        bottom.add(searchPanel, BorderLayout.NORTH);
        bottom.add(scroll, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(255, 248, 240));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(bottom, BorderLayout.CENTER);

        // Listeners
        btnAdd.addActionListener(e -> addCategory());
        btnUpdate.addActionListener(e -> updateCategory());
        btnDelete.addActionListener(e -> deleteCategory());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadTable(txtSearch.getText().trim()));
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadTable(""); });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { selectRow(); }
        });
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void loadTable(String search) {
        model.setRowCount(0);
        Connection conn = DBConnection.getConnection(); if (conn == null) return;
        try {
            String sql = search.isEmpty()
                ? "SELECT * FROM categories ORDER BY category_id"
                : "SELECT * FROM categories WHERE category_name LIKE ? ORDER BY category_id";
            PreparedStatement ps = conn.prepareStatement(sql);
            if (!search.isEmpty()) ps.setString(1, "%" + search + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                model.addRow(new Object[]{rs.getInt("category_id"), rs.getString("category_name"), rs.getString("description")});
        } catch (SQLException e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
        finally { DBConnection.closeConnection(conn); }
    }

    private void selectRow() {
        int row = table.getSelectedRow(); if (row < 0) return;
        selectedId = (int) model.getValueAt(row, 0);
        txtName.setText((String) model.getValueAt(row, 1));
        txtDesc.setText((String) model.getValueAt(row, 2));
    }

    private void addCategory() {
        if (txtName.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Category name required!"); return; }
        Connection conn = DBConnection.getConnection(); if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO categories (category_name, description) VALUES (?,?)");
            ps.setString(1, txtName.getText().trim()); ps.setString(2, txtDesc.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Category added!"); clearForm(); loadTable("");
        } catch (SQLException e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
        finally { DBConnection.closeConnection(conn); }
    }

    private void updateCategory() {
        if (selectedId < 0) { JOptionPane.showMessageDialog(this, "Select a row first!"); return; }
        Connection conn = DBConnection.getConnection(); if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement("UPDATE categories SET category_name=?, description=? WHERE category_id=?");
            ps.setString(1, txtName.getText().trim()); ps.setString(2, txtDesc.getText().trim()); ps.setInt(3, selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Category updated!"); clearForm(); loadTable("");
        } catch (SQLException e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
        finally { DBConnection.closeConnection(conn); }
    }

    private void deleteCategory() {
        if (selectedId < 0) { JOptionPane.showMessageDialog(this, "Select a row first!"); return; }
        int c = JOptionPane.showConfirmDialog(this, "Delete this category?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (c != JOptionPane.YES_OPTION) return;
        Connection conn = DBConnection.getConnection(); if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM categories WHERE category_id=?");
            ps.setInt(1, selectedId); ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Deleted!"); clearForm(); loadTable("");
        } catch (SQLException e) { JOptionPane.showMessageDialog(this, "Cannot delete — has menu items linked!"); }
        finally { DBConnection.closeConnection(conn); }
    }

    private void clearForm() { txtName.setText(""); txtDesc.setText(""); selectedId = -1; table.clearSelection(); }
}
