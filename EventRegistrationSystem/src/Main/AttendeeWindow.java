package Main;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;

public class AttendeeWindow extends JFrame {

    private static final Color BACKGROUND = new Color(0xF8FAFC);
    private static final Color NAVY = new Color(0x172554);
    private static final Color GRAY_TEXT = new Color(0x64748B);
    private static final Color LABEL_TEXT = new Color(0x334155);
    private static final Color FIELD_BORDER = new Color(0xCBD5E1);
    private static final Color TEAL = new Color(0x0E6E8A);
    private static final Color TEAL_HOVER = new Color(0x0B5A71);
    private static final Color LOCK_GRAY = new Color(0xBDBDBD);

    private static final int FORM_WIDTH = 332;

    private JTextField fullNameField;
    private JTextField attendeePassField;

    public AttendeeWindow() {
        setTitle("Ticket Portal - Attendee Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(BACKGROUND);
        contentPane.setPreferredSize(new Dimension(996, 553));
        contentPane.setLayout(new BorderLayout(0, 0));
        setContentPane(contentPane);

        // ---------- Top bar ----------
        JPanel topBar = new JPanel();
        topBar.setOpaque(false);
        topBar.setLayout(new FlowLayout(FlowLayout.RIGHT, 20, 18));
        contentPane.add(topBar, BorderLayout.NORTH);

        JButton staffLoginButton = new JButton("Staff Login");
        staffLoginButton.setIcon(new LockIcon());
        staffLoginButton.setFont(appFont(Font.PLAIN, 16));
        staffLoginButton.setForeground(GRAY_TEXT);
        staffLoginButton.setIconTextGap(6);
        staffLoginButton.setBorder(BorderFactory.createEmptyBorder());
        staffLoginButton.setContentAreaFilled(false);
        staffLoginButton.setFocusPainted(false);
        staffLoginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        staffLoginButton.addActionListener(e -> handleStaffLogin());
        topBar.add(staffLoginButton);

        // ---------- Center ----------
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new GridBagLayout());
        contentPane.add(centerPanel, BorderLayout.CENTER);

        JLabel titleLabel = new JLabel("ATTENDEE LOGIN");
        titleLabel.setFont(appFont(Font.BOLD, 52));
        titleLabel.setForeground(NAVY);
        GridBagConstraints gbc_titleLabel = new GridBagConstraints();
        gbc_titleLabel.gridx = 0;
        gbc_titleLabel.gridy = 0;
        centerPanel.add(titleLabel, gbc_titleLabel);

        JLabel subtitleLabel = new JLabel("Enter your ticket ID and Information to proceed");
        subtitleLabel.setFont(appFont(Font.PLAIN, 16));
        subtitleLabel.setForeground(GRAY_TEXT);
        GridBagConstraints gbc_subtitleLabel = new GridBagConstraints();
        gbc_subtitleLabel.gridx = 0;
        gbc_subtitleLabel.gridy = 1;
        gbc_subtitleLabel.insets = new Insets(0, 0, 8, 0);
        centerPanel.add(subtitleLabel, gbc_subtitleLabel);

        JPanel fullNamePanel = new JPanel();
        fullNamePanel.setLayout(new BorderLayout(0, 4));
        fullNamePanel.setOpaque(false);
        GridBagConstraints gbc_fullNamePanel = new GridBagConstraints();
        gbc_fullNamePanel.gridx = 0;
        gbc_fullNamePanel.gridy = 2;
        centerPanel.add(fullNamePanel, gbc_fullNamePanel);

        JLabel fullNameLabel = new JLabel("Full Name");
        fullNameLabel.setFont(appFont(Font.PLAIN, 11));
        fullNameLabel.setForeground(LABEL_TEXT);
        fullNamePanel.add(fullNameLabel, BorderLayout.NORTH);

        fullNameField = new JTextField();
        fullNameField.setPreferredSize(new Dimension(FORM_WIDTH, 37));
        fullNameField.setFont(appFont(Font.PLAIN, 13));
        fullNameField.setForeground(LABEL_TEXT);
        fullNameField.setBackground(Color.WHITE);
        fullNameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        fullNamePanel.add(fullNameField, BorderLayout.CENTER);
        fullNameLabel.setLabelFor(fullNameField);

        JPanel attendeePassPanel = new JPanel();
        attendeePassPanel.setLayout(new BorderLayout(0, 4));
        attendeePassPanel.setOpaque(false);
        GridBagConstraints gbc_attendeePassPanel = new GridBagConstraints();
        gbc_attendeePassPanel.gridx = 0;
        gbc_attendeePassPanel.gridy = 3;
        gbc_attendeePassPanel.insets = new Insets(18, 0, 0, 0);
        centerPanel.add(attendeePassPanel, gbc_attendeePassPanel);

        JLabel attendeePassLabel = new JLabel("Attendee Pass");
        attendeePassLabel.setFont(appFont(Font.PLAIN, 11));
        attendeePassLabel.setForeground(LABEL_TEXT);
        attendeePassPanel.add(attendeePassLabel, BorderLayout.NORTH);

        attendeePassField = new JTextField();
        attendeePassField.setPreferredSize(new Dimension(FORM_WIDTH, 37));
        attendeePassField.setFont(appFont(Font.PLAIN, 13));
        attendeePassField.setForeground(LABEL_TEXT);
        attendeePassField.setBackground(Color.WHITE);
        attendeePassField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        attendeePassPanel.add(attendeePassField, BorderLayout.CENTER);
        attendeePassLabel.setLabelFor(attendeePassField);

        JButton signInButton = new JButton("SIGN IN");
        signInButton.setPreferredSize(new Dimension(FORM_WIDTH, 38));
        signInButton.setFont(appFont(Font.BOLD, 12));
        signInButton.setForeground(Color.WHITE);
        // These lines keep the flat teal color on every operating system
        signInButton.setContentAreaFilled(false);
        signInButton.setOpaque(true);
        signInButton.setBackground(TEAL);
        signInButton.setBorderPainted(false);
        signInButton.setFocusPainted(false);
        signInButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signInButton.addChangeListener(e -> signInButton.setBackground(
                signInButton.getModel().isRollover() ? TEAL_HOVER : TEAL));
        signInButton.addActionListener(e -> handleSignIn());
        GridBagConstraints gbc_signInButton = new GridBagConstraints();
        gbc_signInButton.gridx = 0;
        gbc_signInButton.gridy = 4;
        gbc_signInButton.insets = new Insets(22, 0, 0, 0);
        centerPanel.add(signInButton, gbc_signInButton);

        // Pushes the content upward so it sits like the mockup
        Component bottomSpace = Box.createVerticalStrut(100);
        GridBagConstraints gbc_bottomSpace = new GridBagConstraints();
        gbc_bottomSpace.gridx = 0;
        gbc_bottomSpace.gridy = 5;
        centerPanel.add(bottomSpace, gbc_bottomSpace);

        getRootPane().setDefaultButton(signInButton); // Enter key signs in
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void handleSignIn() {
        String fullName = fullNameField.getText().trim();
        String attendeePass = attendeePassField.getText().trim();

        if (fullName.isEmpty() || attendeePass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your Full Name and Attendee Pass.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // TODO: check the pass against your ticket records, then open the next screen.
        JOptionPane.showMessageDialog(this,
                "Details received. Pass verification is not connected yet.",
                "Sign In",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleStaffLogin() {
        // TODO: open your staff login window here, for example:
        // new StaffWindow().setVisible(true);
        // dispose();
        StaffLogin sl = new StaffLogin();
        sl.setVisible(true);
        dispose();
    }

    /** Uses Poppins (as in the mockup) if installed, otherwise the default sans-serif. */
    private static Font appFont(int style, int size) {
        List<String> installed = Arrays.asList(GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames());
        String family = installed.contains("Poppins") ? "Poppins" : Font.SANS_SERIF;
        return new Font(family, style, size);
    }

    /** Small padlock drawn in code, so no image file is needed. */
    private static class LockIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(LOCK_GRAY);
            g2.setStroke(new BasicStroke(2f));
            g2.drawArc(x + 3, y + 1, 8, 10, 0, 180);
            g2.drawLine(x + 3, y + 6, x + 3, y + 8);
            g2.drawLine(x + 11, y + 6, x + 11, y + 8);
            g2.fillRoundRect(x + 1, y + 7, 13, 10, 3, 3);
            g2.setColor(Color.WHITE);
            g2.fillRect(x + 7, y + 10, 2, 4);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 15;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AttendeeWindow().setVisible(true));
    }
}
