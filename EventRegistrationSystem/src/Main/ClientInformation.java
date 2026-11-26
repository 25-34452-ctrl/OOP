package Main;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class ClientInformation extends JFrame {

    private static final Color BACKGROUND = new Color(0xF8F9FB);
    private static final Color NAVY = new Color(0x101C4E);
    private static final Color DARK = new Color(0x1E293B);
    private static final Color GRAY = new Color(0x6B7280);
    private static final Color LINE = new Color(0xD9DEE8);
    private static final Color BLUE = new Color(0x2563EB);

    private JTextField nameField;
    private JTextField phoneField;
    private JTextField addressField;
    private JTextField attendeeField;
    private JTextField vipField;
    private JComboBox<String> reservationBox;
    private JComboBox<String> eventBox;
    private JLabel guestLabel;
    private JLabel scheduleLabel;

    private JFrame previous;
    private Booking booking = new Booking();
    private Payment paymentWindow;
    private static final int MAX_PASSES = 5000;

    public ClientInformation() {
        setTitle("Ticket Portal - Client Information");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(BACKGROUND);
        contentPane.setPreferredSize(new Dimension(1000, 560));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        JLabel headerLabel = new JLabel("FRONT DESK");
        headerLabel.setBounds(36, 28, 200, 26);
        headerLabel.setFont(new Font("Poppins", Font.BOLD, 16));
        headerLabel.setForeground(DARK);
        contentPane.add(headerLabel);

        JLabel titleLabel = new JLabel("CLIENT INFORMATION");
        titleLabel.setBounds(200, 52, 600, 34);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 21));
        titleLabel.setForeground(NAVY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Enter the client details and number of passes.");
        subtitleLabel.setBounds(200, 86, 600, 18);
        subtitleLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        subtitleLabel.setForeground(GRAY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(subtitleLabel);

        JLabel fullNameLabel = new JLabel("Full name");
        fullNameLabel.setBounds(170, 134, 170, 30);
        fullNameLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        fullNameLabel.setForeground(DARK);
        contentPane.add(fullNameLabel);

        JLabel phoneLabel = new JLabel("Phone number");
        phoneLabel.setBounds(170, 178, 170, 30);
        phoneLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        phoneLabel.setForeground(DARK);
        contentPane.add(phoneLabel);

        JLabel addressLabel = new JLabel("Address");
        addressLabel.setBounds(170, 222, 170, 30);
        addressLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        addressLabel.setForeground(DARK);
        contentPane.add(addressLabel);

        JLabel reservationLabel = new JLabel("Reservation type");
        reservationLabel.setBounds(170, 266, 170, 30);
        reservationLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        reservationLabel.setForeground(DARK);
        contentPane.add(reservationLabel);

        JLabel eventLabel = new JLabel("Event type");
        eventLabel.setBounds(170, 310, 170, 30);
        eventLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        eventLabel.setForeground(DARK);
        contentPane.add(eventLabel);

        JLabel attendeeLabel = new JLabel("Attendee passes");
        attendeeLabel.setBounds(170, 354, 170, 30);
        attendeeLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        attendeeLabel.setForeground(DARK);
        contentPane.add(attendeeLabel);

        JLabel vipLabel = new JLabel("VIP passes");
        vipLabel.setBounds(170, 398, 170, 30);
        vipLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        vipLabel.setForeground(DARK);
        contentPane.add(vipLabel);

        nameField = new JTextField();
        nameField.setBounds(353, 134, 478, 30);
        nameField.setFont(new Font("Poppins", Font.PLAIN, 11));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        contentPane.add(nameField);

        phoneField = new JTextField();
        phoneField.setBounds(353, 178, 478, 30);
        phoneField.setFont(new Font("Poppins", Font.PLAIN, 11));
        phoneField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        contentPane.add(phoneField);

        addressField = new JTextField();
        addressField.setBounds(353, 222, 478, 30);
        addressField.setFont(new Font("Poppins", Font.PLAIN, 11));
        addressField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        contentPane.add(addressField);

        reservationBox = new JComboBox<>();
        reservationBox.setModel(new DefaultComboBoxModel<>(new String[] {"Exclusive event", "Public event"}));
        reservationBox.setBounds(353, 266, 478, 30);
        reservationBox.setFont(new Font("Poppins", Font.PLAIN, 11));
        reservationBox.setBackground(Color.WHITE);
        contentPane.add(reservationBox);

        eventBox = new JComboBox<>();
        eventBox.setModel(new DefaultComboBoxModel<>(new String[] {"Corporate Christmas party", "Birthday party",
                "Wedding reception", "Conference"}));
        eventBox.setBounds(353, 310, 478, 30);
        eventBox.setFont(new Font("Poppins", Font.PLAIN, 11));
        eventBox.setBackground(Color.WHITE);
        contentPane.add(eventBox);

        attendeeField = new JTextField();
        attendeeField.setBounds(353, 354, 478, 30);
        attendeeField.setFont(new Font("Poppins", Font.PLAIN, 11));
        attendeeField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        contentPane.add(attendeeField);

        vipField = new JTextField();
        vipField.setBounds(353, 398, 478, 30);
        vipField.setFont(new Font("Poppins", Font.PLAIN, 11));
        vipField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        contentPane.add(vipField);

        guestLabel = new JLabel("Total guests: 0  (0 attendees + 0 VIPs)");
        guestLabel.setBounds(353, 438, 478, 20);
        guestLabel.setFont(new Font("Poppins", Font.BOLD, 12));
        guestLabel.setForeground(NAVY);
        contentPane.add(guestLabel);

        scheduleLabel = new JLabel("");
        scheduleLabel.setBounds(353, 459, 478, 18);
        scheduleLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        scheduleLabel.setForeground(GRAY);
        contentPane.add(scheduleLabel);

        KeyAdapter counter = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updateGuestTotal();
            }
        };
        attendeeField.addKeyListener(counter);
        vipField.addKeyListener(counter);

        JButton backButton = new JButton("BACK");
        backButton.setBounds(36, 500, 88, 32);
        backButton.setMargin(new Insets(0, 0, 0, 0));
        backButton.setFont(new Font("Poppins", Font.BOLD, 10));
        backButton.setContentAreaFilled(false);
        backButton.setOpaque(true);
        backButton.setFocusPainted(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.setBackground(Color.WHITE);
        backButton.setForeground(DARK);
        backButton.setBorder(BorderFactory.createLineBorder(LINE));
        backButton.addActionListener(e -> goBack());
        contentPane.add(backButton);

        JButton nextButton = new JButton("NEXT");
        nextButton.setBounds(855, 500, 109, 32);
        nextButton.setMargin(new Insets(0, 0, 0, 0));
        nextButton.setFont(new Font("Poppins", Font.BOLD, 10));
        nextButton.setContentAreaFilled(false);
        nextButton.setOpaque(true);
        nextButton.setFocusPainted(false);
        nextButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextButton.setBackground(BLUE);
        nextButton.setForeground(Color.WHITE);
        nextButton.setBorderPainted(false);
        nextButton.addActionListener(e -> submitClient());
        contentPane.add(nextButton);


        pack();
        setLocationRelativeTo(null);
    }

    /** Called by the previous screen to pass along the booking. */
    public void open(JFrame previous, Booking booking) {
        this.previous = previous;
        this.booking = booking;
        scheduleLabel.setText(booking.date.format(Booking.DATE_FORMAT)
                + "  \u00B7  " + booking.timeRange());
        setVisible(true);
    }

    private void goBack() {
        setVisible(false);
        previous.setVisible(true);
    }

    private void updateGuestTotal() {
        int attendees = Math.max(0, parseCount(attendeeField));
        int vips = Math.max(0, parseCount(vipField));
        guestLabel.setText("Total guests: " + (attendees + vips) + "  (" + attendees
                + " attendees + " + vips + " VIPs)");
    }

    private int parseCount(JTextField field) {
        String text = field.getText().trim();
        return text.matches("\\d{1,5}") ? Integer.parseInt(text) : -1;
    }

    private void submitClient() {
        if (nameField.getText().trim().isEmpty() || addressField.getText().trim().isEmpty()) {
            warn("Please enter the client's full name and address.");
            return;
        }
        if (!phoneField.getText().replaceAll("[\\s-]", "").matches("(09\\d{9}|\\+639\\d{9})")) {
            warn("Please enter a valid mobile number, for example 0917 123 4567.");
            return;
        }
        int attendees = parseCount(attendeeField);
        int vips = parseCount(vipField);
        if (attendees < 0 || vips < 0 || attendees + vips < 1 || attendees + vips > MAX_PASSES) {
            warn("Enter whole numbers for the passes (1 to " + MAX_PASSES
                    + " in total). Type 0 if there are none.");
            return;
        }
        booking.clientName = nameField.getText().trim();
        booking.phone = phoneField.getText().trim();
        booking.address = addressField.getText().trim();
        booking.reservationType = (String) reservationBox.getSelectedItem();
        booking.eventType = (String) eventBox.getSelectedItem();
        booking.attendees = attendees;
        booking.vips = vips;
        if (paymentWindow == null) {
            paymentWindow = new Payment();
        }
        setVisible(false);
        paymentWindow.open(this, booking);
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientInformation().setVisible(true));
    }
}
