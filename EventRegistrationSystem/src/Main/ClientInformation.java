package Main;

import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;

public class ClientInformation extends JFrame {

    // ------------- Colors -------------
    private static final Color BACKGROUND = new Color(0xF8F9FB);
    private static final Color NAVY = new Color(0x101C4E);
    private static final Color DARK = new Color(0x1E293B);
    private static final Color GRAY = new Color(0x6B7280);
    private static final Color LIGHT_GRAY = new Color(0xB8BFCC);
    private static final Color LINE = new Color(0xD9DEE8);
    private static final Color BLUE = new Color(0x2563EB);

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US);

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

    public ClientInformation(Booking booking, JFrame previous) {
        this();
        this.booking = booking;
        this.previous = previous;
        updateSchedule();
    }

    public ClientInformation() {
        setTitle("Ticket Portal - Client Information");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(BACKGROUND);
        contentPane.setPreferredSize(new Dimension(1000, 560));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ---------------- Header ----------------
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

        // --------------- Labels ----------------
        addLabel(contentPane, "Full name", 134);
        addLabel(contentPane, "Phone number", 178);
        addLabel(contentPane, "Address", 222);
        addLabel(contentPane, "Reservation type", 266);
        addLabel(contentPane, "Event type", 310);
        addLabel(contentPane, "Attendee passes", 354);
        addLabel(contentPane, "VIP passes", 398);

        // ---------------- Fields ---------------
        nameField = createField("");
        nameField.setBounds(353, 134, 478, 30);
        contentPane.add(nameField);

        phoneField = createField("");
        phoneField.setBounds(353, 178, 478, 30);
        contentPane.add(phoneField);

        addressField = createField("");
        addressField.setBounds(353, 222, 478, 30);
        contentPane.add(addressField);

        reservationBox = createCombo(new String[]{
                "Exclusive event", "Shared event", "Regular reservation"});
        reservationBox.setBounds(353, 266, 478, 30);
        contentPane.add(reservationBox);

        eventBox = createCombo(new String[]{
                "Corporate Christmas party", "Birthday party", "Wedding",
                "Conference"});
        eventBox.setBounds(353, 310, 478, 30);
        contentPane.add(eventBox);

        attendeeField = createField("");
        attendeeField.setBounds(353, 354, 478, 30);
        contentPane.add(attendeeField);

        vipField = createField("");
        vipField.setBounds(353, 398, 478, 30);
        contentPane.add(vipField);

        // --------------- Total&schedule ----------------
        guestLabel = new JLabel("");
        guestLabel.setBounds(353, 438, 478, 22);
        guestLabel.setFont(new Font("Poppins", Font.BOLD, 12));
        guestLabel.setForeground(NAVY);
        contentPane.add(guestLabel);

        scheduleLabel = new JLabel("");
        scheduleLabel.setBounds(353, 462, 478, 18);
        scheduleLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        scheduleLabel.setForeground(GRAY);
        contentPane.add(scheduleLabel);

        DocumentListener totalUpdater = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateTotal(); }
            @Override public void removeUpdate(DocumentEvent e) { updateTotal(); }
            @Override public void changedUpdate(DocumentEvent e) { updateTotal(); }
        };
        attendeeField.getDocument().addDocumentListener(totalUpdater);
        vipField.getDocument().addDocumentListener(totalUpdater);

        // ---------------- Back/Next ----------------
        JButton backButton = new JButton("BACK");
        backButton.setBounds(36, 496, 100, 38);
        backButton.setFont(new Font("Poppins", Font.BOLD, 12));
        backButton.setForeground(DARK);
        backButton.setBackground(Color.WHITE);
        backButton.setBorder(BorderFactory.createLineBorder(LINE));
        backButton.setFocusPainted(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> goBack());
        contentPane.add(backButton);

        JButton nextButton = new JButton("NEXT");
        nextButton.setBounds(864, 496, 100, 38);
        nextButton.setFont(new Font("Poppins", Font.BOLD, 12));
        nextButton.setForeground(Color.WHITE);
        nextButton.setBackground(BLUE);
        nextButton.setBorder(BorderFactory.createEmptyBorder());
        nextButton.setFocusPainted(false);
        nextButton.setOpaque(true);
        nextButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextButton.addActionListener(e -> goNext());
        contentPane.add(nextButton);

        updateTotal();
        updateSchedule();

        pack();
        setLocationRelativeTo(null);
    }

    // ----------------- Logic ---------------
    private int parsePasses(JTextField field) {
        String text = field.getText().trim();
        if (text.isEmpty()) return 0;
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            return -1; // invalid
        }
    }

    private void updateTotal() {
        int attendees = parsePasses(attendeeField);
        int vips = parsePasses(vipField);
        if (attendees < 0 || vips < 0) {
            guestLabel.setText("Please enter numbers only.");
            return;
        }
        guestLabel.setText("Total guests: " + (attendees + vips)
                + "  (" + attendees + " attendees + " + vips + " VIPs)");
    }

    private void updateSchedule() {
        if (scheduleLabel == null) return;
        if (booking == null || booking.date == null
                || booking.startTime == null || booking.endTime == null) {
            scheduleLabel.setText("");
            return;
        }
        scheduleLabel.setText(booking.date.format(Booking.DATE_FORMAT)
                + "  \u00B7  " + booking.timeRange());
    }

    private void goBack() {
        if (previous != null) {
            previous.setVisible(true);
        }
        dispose();
    }

    private void goNext() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        int attendees = parsePasses(attendeeField);
        int vips = parsePasses(vipField);

        if (name.isEmpty()) { warn("Please enter the client's full name."); return; }
        if (!phone.matches("[0-9+\\-\\s]{7,15}")) {
            warn("Please enter a valid phone number."); return;
        }
        if (address.isEmpty()) { warn("Please enter the address."); return; }
        if (attendees < 0 || vips < 0) { warn("Passes must be whole numbers."); return; }
        if (attendees + vips <= 0) { warn("Please enter at least one pass."); return; }
        if (attendees + vips > MAX_PASSES) {
            warn("Total passes cannot exceed " + MAX_PASSES + "."); return;
        }

        booking.clientName = name;
        booking.phone = phone;
        booking.address = address;
        booking.reservationType = (String) reservationBox.getSelectedItem();
        booking.eventType = (String) eventBox.getSelectedItem();
        booking.attendees = attendees;
        booking.vips = vips;

        paymentWindow = new Payment(booking, this);
        paymentWindow.setVisible(true);
        setVisible(false);
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Check your input",
                JOptionPane.WARNING_MESSAGE);
    }

    // ---------------- UI -----------------
    private void addLabel(JPanel pane, String text, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(170, y, 170, 30);
        label.setFont(new Font("Poppins", Font.BOLD, 11));
        label.setForeground(DARK);
        pane.add(label);
    }

    private JTextField createField(String hint) {
        JTextField field = new HintTextField(hint);
        field.setFont(new Font("Poppins", Font.PLAIN, 11));
        field.setForeground(DARK);
        field.setCaretColor(DARK);
        field.setBorder(new RoundedBorder(LINE, 10, 10, 10));
        return field;
    }

    private JComboBox<String> createCombo(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(new Font("Poppins", Font.PLAIN, 11));
        box.setForeground(DARK);
        box.setBackground(Color.WHITE);
        box.setBorder(new RoundedBorder(LINE, 10, 0, 10));
        box.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton("v");
                arrow.setFont(new Font("Poppins", Font.PLAIN, 11));
                arrow.setForeground(GRAY);
                arrow.setBackground(new Color(0xF3F4F6));
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setFocusPainted(false);
                return arrow;
            }
        });
        box.setBorder(new RoundedBorder(LINE, 10, 0, 1));
        return box;
    }

    private static class HintTextField extends JTextField {
        private final String hint;

        HintTextField(String hint) {
            this.hint = hint;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && !hint.isEmpty() && !isFocusOwner()) {
                Graphics2D h = (Graphics2D) g.create();
                h.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                h.setColor(LIGHT_GRAY);
                h.setFont(getFont());
                Insets in = getInsets();
                FontMetrics fm = h.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                h.drawString(hint, in.left, y);
                h.dispose();
            }
        }
    }

    private static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int arc;
        private final int left;
        private final int right;

        RoundedBorder(Color color, int arc, int left, int right) {
            this.color = color;
            this.arc = arc;
            this.left = left;
            this.right = right;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, arc, arc);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, left + 1, 2, right + 1);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientInformation().setVisible(true));
    }
}