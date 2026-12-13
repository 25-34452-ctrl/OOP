package Main;

import java.awt.*;
import java.awt.geom.Path2D;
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

        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(BACKGROUND);
        contentPane.setPreferredSize(new Dimension(991, 557)); 
        setContentPane(contentPane);

        // ---------- Left side ------------
        JPanel sidePanel = new BackgroundPanel();
        sidePanel.setLayout(new BorderLayout());
        sidePanel.setPreferredSize(new Dimension(390, 557));
        contentPane.add(sidePanel, BorderLayout.WEST);

        JPanel sideTop = new JPanel(null);
        sideTop.setOpaque(false);
        sideTop.setPreferredSize(new Dimension(390, 64));
        sidePanel.add(sideTop, BorderLayout.NORTH);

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
        sideTop.add(backButton);

        // bottom part (title + text)
        JPanel sideBottom = new JPanel(null);
        sideBottom.setOpaque(false);
        sideBottom.setPreferredSize(new Dimension(390, 142));
        sidePanel.add(sideBottom, BorderLayout.SOUTH);

        JLabel sideTitleLabel = new JLabel("Staff Login");
        sideTitleLabel.setBounds(21, 0, 300, 32);
        sideTitleLabel.setFont(new Font("Poppins", Font.BOLD, 22));
        sideTitleLabel.setForeground(Color.WHITE);
        sideBottom.add(sideTitleLabel);

        JLabel sideTextLabel = new JLabel(
                "<html>Manage reservations,<br>accounts, and system<br>settings securely.</html>");
        sideTextLabel.setBounds(21, 44, 250, 56);
        sideTextLabel.setVerticalAlignment(SwingConstants.TOP);
        sideTextLabel.setFont(new Font("Poppins", Font.PLAIN, 12));
        sideTextLabel.setForeground(SIDE_TEXT);
        sideBottom.add(sideTextLabel);

        // ----------- Right side ----------
        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setOpaque(false);
        contentPane.add(formWrapper, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(null) {
            @Override
            public boolean isOptimizedDrawingEnabled() {
                return false;
            }
        };
        formPanel.setOpaque(false);
        formPanel.setPreferredSize(new Dimension(601, 557));
        formWrapper.add(formPanel); 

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
                BorderFactory.createEmptyBorder(0, 10, 0, 40)));
        passwordLabel.setLabelFor(passwordField);

        // ---------- show/hide password button -------------
        final char hiddenEchoChar = passwordField.getEchoChar();

        JToggleButton eyeButton = new JToggleButton();
        eyeButton.setIcon(new EyeIcon(false));         
        eyeButton.setSelectedIcon(new EyeIcon(true)); 
        eyeButton.setBounds(55 + FORM_WIDTH - 36, 318 + 5, 30, 30);
        eyeButton.setBorder(BorderFactory.createEmptyBorder());
        eyeButton.setContentAreaFilled(false);
        eyeButton.setFocusPainted(false);
        eyeButton.setFocusable(false); 
        eyeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eyeButton.setToolTipText("Show / hide password");
        eyeButton.addActionListener(e -> {
            if (eyeButton.isSelected()) {
                passwordField.setEchoChar((char) 0);  
            } else {
                passwordField.setEchoChar(hiddenEchoChar); 
            }
            passwordField.requestFocusInWindow();
        });

        formPanel.add(eyeButton);
        formPanel.add(passwordField);

        JButton loginButton = new RoundedButton("LOGIN");
        loginButton.setBounds(55, 386, FORM_WIDTH, 40);
        loginButton.setFont(new Font("Poppins", Font.BOLD, 11));
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(e -> handleLogin());
        formPanel.add(loginButton);

        getRootPane().setDefaultButton(loginButton); 

        pack();
        setMinimumSize(getSize());                 
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);   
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
        Arrays.fill(password, '\0'); 

        if (correct) {
            new Admin().setVisible(true);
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
        new MainMenu().setVisible(true);
        dispose();
    }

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

    private static class EyeIcon implements Icon {
        private final boolean visible;

        EyeIcon(boolean visible) {
            this.visible = visible;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(GRAY_TEXT);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // eye outline
            Path2D eye = new Path2D.Float();
            eye.moveTo(x + 1, y + 10);
            eye.quadTo(x + 10, y - 1, x + 19, y + 10);
            eye.quadTo(x + 10, y + 21, x + 1, y + 10);
            g2.draw(eye);
            g2.fillOval(x + 7, y + 7, 6, 6);

            // slash when the password is hidden
            if (!visible) {
                g2.setColor(DARK_TEXT);
                g2.drawLine(x + 3, y + 18, x + 17, y + 2);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 20;
        }

        @Override
        public int getIconHeight() {
            return 20;
        }
    }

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
