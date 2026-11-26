package Main;

import java.awt.*;
import java.net.URL;
import java.util.Arrays;
import javax.swing.*;

public class StaffLogin extends JFrame {

    private static final Color BACKGROUND = new Color(0xF8F9FB);
    private static final Color DARK_TEXT = new Color(0x111827);
    private static final Color GRAY_TEXT = new Color(0x6B7280);
    private static final Color LABEL_TEXT = new Color(0x374151);
    private static final Color FIELD_BORDER = new Color(0xD1D5DB);
    private static final Color TEAL = new Color(0x0E6E91);
    private static final Color TEAL_HOVER = new Color(0x0B5A77);
    private static final Color SIDE_TEXT = new Color(0xD5E3EA);

    private static final int FORM_WIDTH = 496;

    private JTextField usernameField;
    private JPasswordField passwordField;

    public StaffLogin() {
        setTitle("Ticket Portal - Staff Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(BACKGROUND);
        contentPane.setPreferredSize(new Dimension(991, 557));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ---------- Left side ----------
        JPanel sidePanel = new BackgroundPanel();
        sidePanel.setBounds(0, 0, 390, 557);
        sidePanel.setLayout(null); // fixed positions over the picture
        contentPane.add(sidePanel);

        JButton backButton = new JButton("Back to Attendee Login");
        backButton.setIcon(new ArrowIcon());
        backButton.setIconTextGap(5);
        backButton.setBounds(21, 21, 240, 22);
        backButton.setFont(new Font("Poppins", Font.PLAIN, 12));
        backButton.setForeground(Color.WHITE);
        backButton.setHorizontalAlignment(SwingConstants.LEFT);
        backButton.setBorder(BorderFactory.createEmptyBorder());
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> handleBack());
        sidePanel.add(backButton);

        JLabel sideTitleLabel = new JLabel("Staff Login");
        sideTitleLabel.setBounds(21, 415, 300, 32);
        sideTitleLabel.setFont(new Font("Poppins", Font.BOLD, 22));
        sideTitleLabel.setForeground(Color.WHITE);
        sidePanel.add(sideTitleLabel);

        JLabel sideTextLabel = new JLabel(
                "<html>Manage reservations,<br>accounts, and system<br>settings securely.</html>");
        sideTextLabel.setBounds(21, 459, 250, 56);
        sideTextLabel.setVerticalAlignment(SwingConstants.TOP);
        sideTextLabel.setFont(new Font("Poppins", Font.PLAIN, 12));
        sideTextLabel.setForeground(SIDE_TEXT);
        sidePanel.add(sideTextLabel);
        
        JLabel lblNewLabel = new JLabel("New label");
        lblNewLabel.setBounds(0, 0, 390, 557);
        sidePanel.add(lblNewLabel);
        lblNewLabel.setIcon(new ImageIcon("C:\\Users\\Gerard\\Downloads\\staff_bg.png"));

        // ---------- Right side ----------
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setBounds(390, 0, 601, 557);
        formPanel.setLayout(null);
        contentPane.add(formPanel);

        JLabel titleLabel = new JLabel("STAFF LOGIN");
        titleLabel.setBounds(55, 124, FORM_WIDTH, 44);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 33));
        titleLabel.setForeground(DARK_TEXT);
        formPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Enter your credentials to access the staff panel");
        subtitleLabel.setBounds(55, 168, FORM_WIDTH, 22);
        subtitleLabel.setFont(new Font("Poppins", Font.PLAIN, 15));
        subtitleLabel.setForeground(GRAY_TEXT);
        formPanel.add(subtitleLabel);

        JLabel usernameLabel = new JLabel("Enter Username");
        usernameLabel.setBounds(55, 217, FORM_WIDTH, 17);
        usernameLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        usernameLabel.setForeground(LABEL_TEXT);
        formPanel.add(usernameLabel);

        usernameField = new JTextField();
        usernameField.setBounds(55, 238, FORM_WIDTH, 40);
        usernameField.setFont(new Font("Poppins", Font.PLAIN, 13));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        usernameLabel.setLabelFor(usernameField);
        formPanel.add(usernameField);

        JLabel passwordLabel = new JLabel("Enter Password");
        passwordLabel.setBounds(55, 297, FORM_WIDTH, 17);
        passwordLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        passwordLabel.setForeground(LABEL_TEXT);
        formPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(55, 318, FORM_WIDTH, 40);
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        passwordLabel.setLabelFor(passwordField);
        formPanel.add(passwordField);

        JButton loginButton = new RoundedButton("LOGIN");
        loginButton.setBounds(55, 386, FORM_WIDTH, 40);
        loginButton.setFont(new Font("Poppins", Font.BOLD, 11));
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(e -> handleLogin());
        formPanel.add(loginButton);

        getRootPane().setDefaultButton(loginButton); // Enter key logs in
        pack();
        setLocationRelativeTo(null);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your username and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean correct = username.equals("admin")
                && Arrays.equals(password, "admin123".toCharArray());
        Arrays.fill(password, '\0'); // clear the password from memory

        if (correct) {
            new StaffLoginOption().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Incorrect username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }

    private void handleBack() {
        new AttendeeWindow().setVisible(true);
        dispose();
    }

    /** Draws staff_bg.png, or a teal gradient if the picture is not found. */
    private static class BackgroundPanel extends JPanel {
        private final Image picture;

        BackgroundPanel() {
            URL url = StaffLogin.class.getResource("staff_bg.png");
            picture = (url == null) ? null : new ImageIcon(url).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (picture != null) {
                g.drawImage(picture, 0, 0, getWidth(), getHeight(), this);
            } else {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x0B2740),
                        0, getHeight(), new Color(0x155563)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        }
    }

    /** Small left arrow drawn in code, because some fonts have no arrow symbol. */
    private static class ArrowIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawLine(x + 1, y + 6, x + 11, y + 6);
            g2.drawLine(x + 1, y + 6, x + 6, y + 1);
            g2.drawLine(x + 1, y + 6, x + 6, y + 11);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 12;
        }

        @Override
        public int getIconHeight() {
            return 13;
        }
    }

    /** Flat teal button with rounded corners. */
    private static class RoundedButton extends JButton {
        RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover() ? TEAL_HOVER : TEAL);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StaffLogin().setVisible(true));
    }
}
