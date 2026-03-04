package cafe;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Single-window main application frame with sidebar navigation and CardLayout
 * content area.
 * Replaces the old multi-window Dashboard approach.
 */
public class MainApp extends JFrame {

    private final String loggedUser;
    private final String role;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton activeButton;

    // Panel name constants
    private static final String DASHBOARD = "Dashboard";
    private static final String CUSTOMERS = "Customers";
    private static final String CATEGORIES = "Categories";
    private static final String MENU_ITEMS = "Menu Items";
    private static final String ORDERS = "Orders";
    private static final String REPORTS = "Reports";

    public MainApp(String username, String role) {
        this.loggedUser = username;
        this.role = role;
        initComponents();
    }

    private void initComponents() {
        setTitle("Food and Order Management System");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 550));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(255, 248, 240));

        // ── Header ──────────────────────────────────────────────────────
        JPanel header = createHeader();
        root.add(header, BorderLayout.NORTH);

        // ── Sidebar ─────────────────────────────────────────────────────
        JPanel sidebar = createSidebar();
        root.add(sidebar, BorderLayout.WEST);

        // ── Content Area (CardLayout) ───────────────────────────────────
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(255, 248, 240));

        contentPanel.add(new DashboardPanel(), DASHBOARD);
        contentPanel.add(new CustomerPanel(), CUSTOMERS);
        contentPanel.add(new CategoryPanel(), CATEGORIES);
        contentPanel.add(new MenuItemPanel(), MENU_ITEMS);
        contentPanel.add(new OrderPanel(), ORDERS);
        contentPanel.add(new ReportPanel(), REPORTS);

        root.add(contentPanel, BorderLayout.CENTER);

        // ── Footer ──────────────────────────────────────────────────────
        JLabel footer = new JLabel("Food and Order Management System v1.0  •  Java Swing & MySQL", JLabel.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(150, 150, 150));
        footer.setBorder(new EmptyBorder(6, 0, 8, 0));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ── Header ──────────────────────────────────────────────────────────
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(62, 39, 35));
        header.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel lblTitle = new JLabel("Food and Order Management System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(255, 204, 128));

        JLabel lblUser = new JLabel(loggedUser + "  (" + role + ")");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setForeground(new Color(220, 220, 220));

        header.add(lblTitle, BorderLayout.WEST);
        header.add(lblUser, BorderLayout.EAST);
        return header;
    }

    // ── Sidebar ─────────────────────────────────────────────────────────
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(46, 28, 24));
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(new EmptyBorder(15, 0, 15, 0));

        JButton btnDashboard = createNavButton("Dashboard", DASHBOARD);
        JButton btnCustomers = createNavButton("Customers", CUSTOMERS);
        JButton btnCategories = createNavButton("Categories", CATEGORIES);
        JButton btnMenuItems = createNavButton("Menu Items", MENU_ITEMS);
        JButton btnOrders = createNavButton("Orders", ORDERS);
        JButton btnReports = createNavButton("Reports", REPORTS);
        JButton btnLogout = createNavButton("Logout", "LOGOUT");

        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnDashboard);
        sidebar.add(btnCustomers);
        sidebar.add(btnCategories);
        sidebar.add(btnMenuItems);
        sidebar.add(btnOrders);
        sidebar.add(btnReports);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));

        // Mark Dashboard as active initially
        activeButton = btnDashboard;
        btnDashboard.setBackground(new Color(93, 64, 55));

        return sidebar;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(new Color(230, 220, 210));
        btn.setBackground(new Color(46, 28, 24));
        btn.setBorder(new EmptyBorder(14, 20, 14, 10));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        Color normalBg = new Color(46, 28, 24);
        Color hoverBg = new Color(72, 48, 40);
        Color activeBg = new Color(93, 64, 55);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != activeButton)
                    btn.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != activeButton)
                    btn.setBackground(normalBg);
            }
        });

        btn.addActionListener(e -> {
            if ("LOGOUT".equals(cardName)) {
                int c = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
                if (c == JOptionPane.YES_OPTION) {
                    new LoginForm().setVisible(true);
                    dispose();
                }
                return;
            }
            // Switch active state
            if (activeButton != null)
                activeButton.setBackground(normalBg);
            activeButton = btn;
            btn.setBackground(activeBg);
            cardLayout.show(contentPanel, cardName);
        });

        return btn;
    }
}
