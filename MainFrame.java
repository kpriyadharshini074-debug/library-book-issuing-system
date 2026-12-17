package library.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import library.util.UITheme;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final BookPanel bookPanel = new BookPanel();
    private final StudentPanel studentPanel = new StudentPanel();
    private final IssuePanel issuePanel = new IssuePanel();
    private final ReturnPanel returnPanel = new ReturnPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<String, JButton>();
    private String activeKey = "dashboard";

    public MainFrame(String username, String fullName) {
        setTitle("Library Book Issuing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        content.setBackground(UITheme.BG);
        content.setBorder(new EmptyBorder(18, 18, 18, 18));
        content.add(dashboardPanel, "dashboard");
        content.add(bookPanel, "books");
        content.add(studentPanel, "students");
        content.add(issuePanel, "issue");
        content.add(returnPanel, "return");

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(username, fullName), BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        showPage("dashboard");
    }

    private JPanel buildSidebar(String username, String fullName) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.NAVY);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(24, 0, 18, 0));

        JLabel brand = new JLabel("Library Desk");
        brand.setFont(UITheme.font(22, true));
        brand.setForeground(UITheme.WHITE);
        brand.setBorder(new EmptyBorder(0, 22, 0, 16));
        brand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tag = new JLabel("Book issuing");
        tag.setFont(UITheme.font(13, false));
        tag.setForeground(new java.awt.Color(176, 198, 222));
        tag.setBorder(new EmptyBorder(4, 22, 22, 16));
        tag.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(brand);
        sidebar.add(tag);
        addNav(sidebar, "dashboard", "Dashboard");
        addNav(sidebar, "books", "Book Management");
        addNav(sidebar, "students", "Student Management");
        addNav(sidebar, "issue", "Issue Book");
        addNav(sidebar, "return", "Return Book");
        sidebar.add(Box.createVerticalGlue());

        JLabel signedIn = new JLabel(fullName);
        signedIn.setFont(UITheme.font(13, true));
        signedIn.setForeground(UITheme.WHITE);
        signedIn.setBorder(new EmptyBorder(8, 22, 0, 16));
        signedIn.setAlignmentX(LEFT_ALIGNMENT);

        JLabel userLabel = new JLabel("@" + username);
        userLabel.setFont(UITheme.font(12, false));
        userLabel.setForeground(new java.awt.Color(176, 198, 222));
        userLabel.setBorder(new EmptyBorder(2, 22, 12, 16));
        userLabel.setAlignmentX(LEFT_ALIGNMENT);

        JButton logout = navButton("Log out");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        sidebar.add(signedIn);
        sidebar.add(userLabel);
        sidebar.add(logout);
        return sidebar;
    }

    private void addNav(JPanel sidebar, String key, String text) {
        JButton button = navButton(text);
        button.addActionListener(e -> showPage(key));
        navButtons.put(key, button);
        sidebar.add(button);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
    }

    private JButton navButton(String text) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(UITheme.font(14, false));
        button.setForeground(UITheme.WHITE);
        button.setBackground(UITheme.NAVY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(12, 22, 12, 12));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                if (button != navButtons.get(activeKey)) {
                    button.setBackground(UITheme.NAVY_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                if (button != navButtons.get(activeKey)) {
                    button.setBackground(UITheme.NAVY);
                }
            }
        });
        return button;
    }

    private void showPage(String key) {
        activeKey = key;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            entry.getValue().setBackground(active ? UITheme.ACCENT : UITheme.NAVY);
            entry.getValue().setFont(UITheme.font(14, active));
        }
        if ("dashboard".equals(key)) {
            dashboardPanel.refresh();
        } else if ("books".equals(key)) {
            bookPanel.refresh();
        } else if ("students".equals(key)) {
            studentPanel.refresh();
        } else if ("issue".equals(key)) {
            issuePanel.refresh();
        } else if ("return".equals(key)) {
            returnPanel.refresh();
        }
        cardLayout.show(content, key);
    }
}
