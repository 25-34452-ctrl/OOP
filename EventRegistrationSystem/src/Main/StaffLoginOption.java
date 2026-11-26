package Main;

import java.awt.*;
import java.net.URL;
import javax.swing.*;

public class StaffLoginOption extends JFrame {

    private static final Color BACKGROUND = new Color(0xF8F9FB);
    private static final Color DARK_TEXT = new Color(0x111827);
    private static final Color GRAY_TEXT = new Color(0x6B7280);
    private static final Color SIDE_TEXT = new Color(0xD5E3EA);
    private static final Color BLUE_TEAL = new Color(0x0D6E8A);
    private static final Color GREEN_TEAL = new Color(0x238E7E);

    public StaffLoginOption() {
        setTitle("Ticket Portal - Staff Login Options");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(BACKGROUND);
        contentPane.setPreferredSize(new Dimension(914, 515));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ---------- Left side ----------
        JPanel sidePanel = new BackgroundPanel();
        sidePanel.setBounds(0, 0, 362, 515);
        sidePanel.setLayout(null);
        contentPane.add(sidePanel);

        JButton logoutButton = new JButton("LOGOUT");
        logoutButton.setBounds(32, 24, 76, 26);
        logoutButton.setIcon(new LogoutIcon());
        logoutButton.setIconTextGap(4);
        logoutButton.setMargin(new Insets(0, 0, 0, 0));
        logoutButton.setFont(new Font("Poppins", Font.BOLD, 10));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
        logoutButton.setContentAreaFilled(false);
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> handleLogout());
        sidePanel.add(logoutButton);

        JLabel sideTitleLabel = new JLabel("Staff Login");
        sideTitleLabel.setBounds(32, 399, 300, 30);
        sideTitleLabel.setFont(new Font("Poppins", Font.BOLD, 20));
        sideTitleLabel.setForeground(Color.WHITE);
        sidePanel.add(sideTitleLabel);

        JLabel sideTextLabel = new JLabel(
                "<html>Manage your reservation<br>system efficiently.</html>");
        sideTextLabel.setBounds(32, 428, 250, 38);
        sideTextLabel.setVerticalAlignment(SwingConstants.TOP);
        sideTextLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        sideTextLabel.setForeground(SIDE_TEXT);
        sidePanel.add(sideTextLabel);
        
        JLabel lblNewLabel = new JLabel("New label");
        lblNewLabel.setIcon(new ImageIcon("C:\\Users\\Gerard\\Downloads\\staff_option_bg (1).png"));
        lblNewLabel.setBounds(0, 0, 362, 515);
        sidePanel.add(lblNewLabel);

        // ---------- Right side ----------
        JLabel titleLabel = new JLabel("STAFF LOGIN OPTIONS");
        titleLabel.setBounds(457, 114, 440, 42);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 30));
        titleLabel.setForeground(DARK_TEXT);
        contentPane.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Select your role");
        subtitleLabel.setBounds(457, 158, 336, 22);
        subtitleLabel.setFont(new Font("Poppins", Font.PLAIN, 14));
        subtitleLabel.setForeground(GRAY_TEXT);
        contentPane.add(subtitleLabel);

        JButton frontDeskButton = new JButton(
                "<html><center><b>Front Desk</b><br>"
                + "<span style='color:#C5DDE3'>(Add Reservation)</span></center></html>");
        frontDeskButton.setBounds(457, 207, 336, 72);
        frontDeskButton.setFont(new Font("Poppins", Font.PLAIN, 12));
        frontDeskButton.setForeground(Color.WHITE);
        frontDeskButton.setBackground(BLUE_TEAL);
        frontDeskButton.setContentAreaFilled(false);
        frontDeskButton.setOpaque(true);
        frontDeskButton.setBorderPainted(false);
        frontDeskButton.setFocusPainted(false);
        frontDeskButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        frontDeskButton.addChangeListener(e -> frontDeskButton.setBackground(
                frontDeskButton.getModel().isRollover() ? BLUE_TEAL.darker() : BLUE_TEAL));
        frontDeskButton.addActionListener(e -> handleFrontDesk());
        contentPane.add(frontDeskButton);

        JButton adminButton = new JButton(
                "<html><center><b>Admin</b><br>"
                + "<span style='color:#C8E3DE'>(Manage Events)</span></center></html>");
        adminButton.setBounds(457, 305, 336, 72);
        adminButton.setFont(new Font("Poppins", Font.PLAIN, 12));
        adminButton.setForeground(Color.WHITE);
        adminButton.setBackground(GREEN_TEAL);
        adminButton.setContentAreaFilled(false);
        adminButton.setOpaque(true);
        adminButton.setBorderPainted(false);
        adminButton.setFocusPainted(false);
        adminButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        adminButton.addChangeListener(e -> adminButton.setBackground(
                adminButton.getModel().isRollover() ? GREEN_TEAL.darker() : GREEN_TEAL));
        adminButton.addActionListener(e -> handleAdmin());
        contentPane.add(adminButton);

        pack();
        setLocationRelativeTo(null);
    }

    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?",
                "Logout",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            new AttendeeWindow().setVisible(true);
            dispose();
        }
    }

    private void handleFrontDesk() {
       new FrontDesk().setVisible(true);
        dispose();
    }

    private void handleAdmin() {
        new Admin().setVisible(true);
        dispose();
    }

    /** Draws staff_option_bg.png, or a teal gradient if the picture is not found. */
    private static class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            URL url = StaffLoginOption.class.getResource("staff_option_bg.png");
            if (url != null) {
                g.drawImage(new ImageIcon(url).getImage(), 0, 0, getWidth(), getHeight(), this);
            } else {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x0B2740),
                        0, getHeight(), new Color(0x155563)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        }
    }

    /** Logout symbol (door and arrow) drawn in code. */
    private static class LogoutIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawPolyline(new int[] {x + 9, x + 9, x + 1, x + 1, x + 9, x + 9},
                    new int[] {y + 4, y + 1, y + 1, y + 13, y + 13, y + 10}, 6);
            g2.drawLine(x + 5, y + 7, x + 13, y + 7);
            g2.drawLine(x + 10, y + 4, x + 13, y + 7);
            g2.drawLine(x + 10, y + 10, x + 13, y + 7);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 15;
        }

        @Override
        public int getIconHeight() {
            return 15;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StaffLoginOption().setVisible(true));
    }
}
