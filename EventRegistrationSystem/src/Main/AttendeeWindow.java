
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

    private static final int FORM_WIDTH = 415;

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField attendeePassField;

    public AttendeeWindow() {

        setTitle("Ticket Portal - Attendee Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(BACKGROUND);
        contentPane.setPreferredSize(new Dimension(996, 553));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // TOP BAR
        JPanel topBar = new JPanel();
        topBar.setBounds(0, 0, 996, 49);
        topBar.setOpaque(false);
        topBar.setLayout(new FlowLayout(FlowLayout.RIGHT, 20, 18));
        contentPane.add(topBar);

        JButton preRegistrationLoginButton =
                new JButton("Pre-Registration");

        preRegistrationLoginButton.setIcon(new LockIcon());
        preRegistrationLoginButton.setFont(appFont(Font.PLAIN, 16));
        preRegistrationLoginButton.setForeground(GRAY_TEXT);
        preRegistrationLoginButton.setIconTextGap(6);
        preRegistrationLoginButton.setBorder(
                BorderFactory.createEmptyBorder());
        preRegistrationLoginButton.setContentAreaFilled(false);
        preRegistrationLoginButton.setFocusPainted(false);
        preRegistrationLoginButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        preRegistrationLoginButton.addActionListener(
                e -> handlePreRegistration());

        topBar.add(preRegistrationLoginButton);

        // CENTER PANEL
        JPanel centerPanel = new JPanel();
        centerPanel.setBounds(10, 49, 996, 504);
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new GridBagLayout());
        contentPane.add(centerPanel);

        // TITLE
        JLabel titleLabel = new JLabel("ATTENDEE LOGIN");
        titleLabel.setFont(appFont(Font.BOLD, 52));
        titleLabel.setForeground(NAVY);

        GridBagConstraints gbc_titleLabel = new GridBagConstraints();
        gbc_titleLabel.gridx = 0;
        gbc_titleLabel.gridy = 0;

        centerPanel.add(titleLabel, gbc_titleLabel);

        // SUBTITLE
        JLabel subtitleLabel = new JLabel(
                "Enter Information to Proceed");

        subtitleLabel.setFont(appFont(Font.PLAIN, 16));
        subtitleLabel.setForeground(GRAY_TEXT);

        GridBagConstraints gbc_subtitleLabel =
                new GridBagConstraints();

        gbc_subtitleLabel.gridx = 0;
        gbc_subtitleLabel.gridy = 1;
        gbc_subtitleLabel.insets = new Insets(0, 0, 8, 0);

        centerPanel.add(subtitleLabel, gbc_subtitleLabel);

        // FIRST NAME AND LAST NAME CONTAINER
        JPanel nameFieldsPanel = new JPanel(
                new GridLayout(1, 2, 12, 0));

        nameFieldsPanel.setOpaque(false);
        nameFieldsPanel.setPreferredSize(
                new Dimension(FORM_WIDTH, 57));

        GridBagConstraints gbc_nameFieldsPanel =
                new GridBagConstraints();

        gbc_nameFieldsPanel.gridx = 0;
        gbc_nameFieldsPanel.gridy = 2;

        centerPanel.add(nameFieldsPanel, gbc_nameFieldsPanel);

        // FIRST NAME
        JPanel firstNamePanel = new JPanel(
                new BorderLayout(0, 4));

        firstNamePanel.setOpaque(false);

        JLabel firstNameLabel = new JLabel("First Name");
        firstNameLabel.setFont(appFont(Font.PLAIN, 11));
        firstNameLabel.setForeground(LABEL_TEXT);

        firstNamePanel.add(firstNameLabel, BorderLayout.NORTH);

        firstNameField = new JTextField();
        firstNameField.setPreferredSize(
                new Dimension(190, 37));

        firstNameField.setFont(appFont(Font.PLAIN, 13));
        firstNameField.setForeground(LABEL_TEXT);
        firstNameField.setBackground(Color.WHITE);

        firstNameField.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(FIELD_BORDER),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)));

        firstNamePanel.add(firstNameField, BorderLayout.CENTER);

        nameFieldsPanel.add(firstNamePanel);

        // LAST NAME
        JPanel lastNamePanel = new JPanel(
                new BorderLayout(0, 4));

        lastNamePanel.setOpaque(false);

        JLabel lastNameLabel = new JLabel("Last Name");
        lastNameLabel.setFont(appFont(Font.PLAIN, 11));
        lastNameLabel.setForeground(LABEL_TEXT);

        lastNamePanel.add(lastNameLabel, BorderLayout.NORTH);

        lastNameField = new JTextField();
        lastNameField.setPreferredSize(
                new Dimension(190, 37));

        lastNameField.setFont(appFont(Font.PLAIN, 13));
        lastNameField.setForeground(LABEL_TEXT);
        lastNameField.setBackground(Color.WHITE);

        lastNameField.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(FIELD_BORDER),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)));

        lastNamePanel.add(lastNameField, BorderLayout.CENTER);

        nameFieldsPanel.add(lastNamePanel);

        // ATTENDEE PASS PANEL
        JPanel attendeePassPanel = new JPanel();
        attendeePassPanel.setLayout(new BorderLayout(0, 4));
        attendeePassPanel.setOpaque(false);

        GridBagConstraints gbc_attendeePassPanel =
                new GridBagConstraints();

        gbc_attendeePassPanel.gridx = 0;
        gbc_attendeePassPanel.gridy = 3;
        gbc_attendeePassPanel.insets = new Insets(18, 0, 0, 0);

        centerPanel.add(attendeePassPanel, gbc_attendeePassPanel);

        JLabel attendeePassLabel = new JLabel("Attendee Pass");
        attendeePassLabel.setFont(appFont(Font.PLAIN, 11));
        attendeePassLabel.setForeground(LABEL_TEXT);

        attendeePassPanel.add(
                attendeePassLabel, BorderLayout.NORTH);

        attendeePassField = new JTextField();
        attendeePassField.setPreferredSize(
                new Dimension(FORM_WIDTH, 37));

        attendeePassField.setFont(appFont(Font.PLAIN, 13));
        attendeePassField.setForeground(LABEL_TEXT);
        attendeePassField.setBackground(Color.WHITE);

        attendeePassField.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(FIELD_BORDER),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)));

        attendeePassPanel.add(
                attendeePassField, BorderLayout.CENTER);

        attendeePassLabel.setLabelFor(attendeePassField);

        // SIGN IN BUTTON
        JButton signInButton = new JButton("ENTER");

        signInButton.setPreferredSize(
                new Dimension(FORM_WIDTH, 48));

        signInButton.setFont(appFont(Font.BOLD, 12));
        signInButton.setForeground(Color.WHITE);
        signInButton.setContentAreaFilled(false);
        signInButton.setOpaque(true);
        signInButton.setBackground(TEAL);
        signInButton.setBorderPainted(false);
        signInButton.setFocusPainted(false);

        signInButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        signInButton.addChangeListener(e ->
                signInButton.setBackground(
                        signInButton.getModel().isRollover()
                                ? TEAL_HOVER : TEAL));

        signInButton.addActionListener(e -> handleSignIn());

        GridBagConstraints gbc_signInButton =
                new GridBagConstraints();

        gbc_signInButton.gridx = 0;
        gbc_signInButton.gridy = 4;
        gbc_signInButton.insets = new Insets(22, 0, 0, 0);

        centerPanel.add(signInButton, gbc_signInButton);

        // BOTTOM SPACE
        Component bottomSpace = Box.createVerticalStrut(100);

        GridBagConstraints gbc_bottomSpace =
                new GridBagConstraints();

        gbc_bottomSpace.gridx = 0;
        gbc_bottomSpace.gridy = 5;

        centerPanel.add(bottomSpace, gbc_bottomSpace);

        getRootPane().setDefaultButton(signInButton);

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    // SIGN IN METHOD
    private void handleSignIn() {

        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String attendeePass = attendeePassField.getText().trim();

        if (firstName.isEmpty() ||
            lastName.isEmpty() ||
            attendeePass.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your First Name, Last Name and Attendee Pass.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Details received. Pass verification is not connected yet.",
                "Sign In",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // PRE-REGISTRATION METHOD
    private void handlePreRegistration() {

        new PreRegistrationLogin().setVisible(true);
        dispose();
    }

    // FONT METHOD
    private static Font appFont(int style, int size) {

        List<String> installed = Arrays.asList(
                GraphicsEnvironment
                        .getLocalGraphicsEnvironment()
                        .getAvailableFontFamilyNames());

        String family = installed.contains("Poppins")
                ? "Poppins" : Font.SANS_SERIF;

        return new Font(family, style, size);
    }

    // LOCK ICON
    private static class LockIcon implements Icon {

        @Override
        public void paintIcon(
                Component c, Graphics g, int x, int y) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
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

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new AttendeeWindow().setVisible(true));
    }
}
