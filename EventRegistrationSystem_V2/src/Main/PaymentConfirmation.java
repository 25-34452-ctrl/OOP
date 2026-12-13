package Main;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Payment screen. Opened from ClientInformation when NEXT is clicked.
 * Once the payment is confirmed the event is saved with its VIP and basic ticket counts (no tickets are generated).
 */
public class PaymentConfirmation extends JFrame {

    private static final long serialVersionUID = 1L;

    // -------- Colors ---------
    private static final Color PAGE_BG = new Color(0xF5F5F5);
    private static final Color NAVY = new Color(0x0F1B33);
    private static final Color DARK = new Color(0x1E293B);
    private static final Color LABEL_GRAY = new Color(0x4B5563);
    private static final Color HINT_GRAY = new Color(0x6B7280);
    private static final Color SUMMARY_BLUE = new Color(0x1E2A78);
    private static final Color INPUT_LINE = new Color(0xDADDE2);
    private static final Color CARD = new Color(0x596071);
    private static final Color CARD_MUTED = new Color(0xA9B0BF);
    private static final Color BLUE = new Color(0x4F6EF7);
    private static final Color BLUE_HOVER = new Color(0x3F5CE0);
    private static final Color BACK_GRAY = new Color(0xE6E4E3);
    private static final Color BACK_HOVER = new Color(0xD6D4D2);

    private static final DateTimeFormatter PAYMENT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US);

    // -------- Booking details (needed to build the tickets) ---------
    private final JFrame parent;
    private final long total;
    private final String clientName;
    private final String bookingCode;
    private final String eventType;
    private final String tierName;
    private final String dateText;
    private final String timeText;
    private final int attendees;
    private final int vips;
    private final String phone;
    private final String address;
    private final String reservationType;
    private final LocalDate eventDate;

    private JComboBox<String> methodBox;
    private JTextField referenceField;
    private JTextField amountField;
    private JTextField paymentDateField;
    private JCheckBox confirmCheck;
    private RoundButton confirmButton;

    public PaymentConfirmation(JFrame parent, String clientName, String bookingCode, String eventType,
            String tierName, long total, int attendees, int vips, String dateText, String timeText,
            String phone, String address, String reservationType, LocalDate eventDate) {
        this.parent = parent;
        this.phone = phone;
        this.address = address;
        this.reservationType = reservationType;
        this.eventDate = eventDate;
        this.total = total;
        this.clientName = clientName;
        this.bookingCode = bookingCode;
        this.eventType = eventType;
        this.tierName = tierName;
        this.attendees = attendees;
        this.vips = vips;
        this.dateText = dateText;
        this.timeText = timeText;

        setTitle("Ticket Portal - Payment");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(PAGE_BG);
        contentPane.setPreferredSize(new Dimension(1000, 560));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ---------- Heading ----------
        JLabel titleLabel = new JLabel("PAYMENT");
        titleLabel.setBounds(85, 60, 500, 42);
        titleLabel.setFont(font(Font.BOLD, 28));
        titleLabel.setForeground(NAVY);
        contentPane.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Enter the payment reference from the client's receipt");
        subtitleLabel.setBounds(85, 104, 500, 18);
        subtitleLabel.setFont(font(Font.BOLD, 10));
        subtitleLabel.setForeground(LABEL_GRAY);
        contentPane.add(subtitleLabel);

        // ---------- White form card ----------
        RoundPanel formCard = new RoundPanel(Color.WHITE, 24);
        formCard.setBounds(72, 142, 500, 380);
        contentPane.add(formCard);

        String name = (clientName == null || clientName.isEmpty()) ? "New client" : clientName;
        JLabel summaryLabel = new JLabel(name + " \u2022 " + bookingCode + " \u2022 Total: " + peso(total));
        summaryLabel.setBounds(30, 21, 440, 18);
        summaryLabel.setFont(moneyFont(Font.BOLD, 10));
        summaryLabel.setForeground(SUMMARY_BLUE);
        formCard.add(summaryLabel);

        // Payment method
        addFieldLabel(formCard, "Payment method", 62);
        methodBox = new JComboBox<>(new String[] { "Cash", "GCash", "Maya", "Bank transfer" });
        methodBox.setSelectedItem("GCash");
        methodBox.setBounds(163, 56, 305, 31);
        methodBox.setFont(font(Font.PLAIN, 11));
        methodBox.setBackground(Color.WHITE);
        methodBox.setForeground(DARK);
        formCard.add(methodBox);

        // Reference code
        addFieldLabel(formCard, "Reference code", 106);
        referenceField = new JTextField();
        referenceField.setBounds(163, 100, 305, 31);
        styleInput(referenceField);
        formCard.add(referenceField);

        // Amount received
        addFieldLabel(formCard, "Amount received", 150);
        amountField = new JTextField(String.format("%,.2f", (double) total));
        amountField.setBounds(163, 144, 305, 31);
        styleInput(amountField);
        formCard.add(amountField);

        // Payment date
        addFieldLabel(formCard, "Payment date", 194);
        paymentDateField = new JTextField(LocalDate.now().format(PAYMENT_DATE_FORMAT));
        paymentDateField.setBounds(163, 188, 305, 31);
        styleInput(paymentDateField);
        formCard.add(paymentDateField);

        // Confirmation checkbox + hint
        confirmCheck = new JCheckBox("I checked the receipt and confirmed the payment.");
        confirmCheck.setBounds(160, 236, 320, 24);
        confirmCheck.setFont(font(Font.BOLD, 10));
        confirmCheck.setForeground(DARK);
        confirmCheck.setOpaque(false);
        confirmCheck.setFocusPainted(false);
        confirmCheck.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        formCard.add(confirmCheck);

        JLabel hintLabel = new JLabel("<html>Check that the reference and amount match the payment received. "
                + "Available channels: Cash, GCash, Maya, or bank transfer.</html>");
        hintLabel.setBounds(163, 264, 310, 40);
        hintLabel.setVerticalAlignment(SwingConstants.TOP);
        hintLabel.setFont(font(Font.PLAIN, 9));
        hintLabel.setForeground(HINT_GRAY);
        formCard.add(hintLabel);

        // ---------- Summary card ----------
        RoundPanel summaryCard = new RoundPanel(CARD, 56);
        summaryCard.setBounds(660, 150, 265, 250);
        contentPane.add(summaryCard);

        JLabel totalGuestLabel = new JLabel("Total Guest");
        totalGuestLabel.setBounds(24, 14, 200, 22);
        totalGuestLabel.setFont(font(Font.BOLD, 12));
        totalGuestLabel.setForeground(Color.WHITE);
        summaryCard.add(totalGuestLabel);

        JLabel guestLabel = new JLabel(String.valueOf(attendees + vips));
        guestLabel.setBounds(24, 32, 220, 74);
        guestLabel.setFont(font(Font.BOLD, 60));
        guestLabel.setForeground(Color.WHITE);
        summaryCard.add(guestLabel);

        JLabel attendanceText = new JLabel("Attendance");
        attendanceText.setBounds(24, 108, 150, 22);
        attendanceText.setFont(font(Font.BOLD, 12));
        attendanceText.setForeground(Color.WHITE);
        summaryCard.add(attendanceText);

        JLabel attendanceValue = new JLabel(String.valueOf(attendees));
        attendanceValue.setBounds(160, 108, 80, 22);
        attendanceValue.setFont(font(Font.BOLD, 12));
        attendanceValue.setForeground(Color.WHITE);
        attendanceValue.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryCard.add(attendanceValue);

        JLabel vipText = new JLabel("VIPs");
        vipText.setBounds(24, 133, 150, 22);
        vipText.setFont(font(Font.BOLD, 12));
        vipText.setForeground(Color.WHITE);
        summaryCard.add(vipText);

        JLabel vipValue = new JLabel(String.valueOf(vips));
        vipValue.setBounds(160, 133, 80, 22);
        vipValue.setFont(font(Font.BOLD, 12));
        vipValue.setForeground(Color.WHITE);
        vipValue.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryCard.add(vipValue);

        JLabel cardDateLabel = new JLabel(dateText);
        cardDateLabel.setBounds(24, 178, 220, 22);
        cardDateLabel.setFont(font(Font.BOLD, 12));
        cardDateLabel.setForeground(Color.WHITE);
        summaryCard.add(cardDateLabel);

        JLabel cardTimeLabel = new JLabel(timeText);
        cardTimeLabel.setBounds(24, 198, 220, 22);
        cardTimeLabel.setFont(font(Font.PLAIN, 12));
        cardTimeLabel.setForeground(CARD_MUTED);
        summaryCard.add(cardTimeLabel);

        // ---------- Buttons ----------
        RoundButton backButton = new RoundButton("BACK", BACK_GRAY, BACK_HOVER, 15);
        backButton.setBounds(660, 467, 88, 44);
        backButton.setForeground(Color.BLACK);
        backButton.addActionListener(e -> goBack());
        contentPane.add(backButton);

        confirmButton = new RoundButton("CONFIRM PAYMENT", BLUE, BLUE_HOVER, 12);
        confirmButton.setBounds(754, 467, 171, 44);
        confirmButton.setForeground(Color.WHITE);
        confirmButton.addActionListener(e -> confirmPayment());
        contentPane.add(confirmButton);

        pack();
        setLocationRelativeTo(null);
    }

    // =====================================================
    // Actions
    // =====================================================
    private void confirmPayment() {
        String method = (String) methodBox.getSelectedItem();
        String reference = referenceField.getText().trim();

        if (!"Cash".equals(method) && reference.isEmpty()) {
            warn("Please enter the reference code from the receipt.");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().replace(",", "").replace("\u20B1", "").trim());
        } catch (NumberFormatException ex) {
            warn("Please enter a valid amount received, for example 35,000.00");
            return;
        }
        if (amount.signum() <= 0) {
            warn("The amount received must be more than zero.");
            return;
        }

        try {
            LocalDate.parse(paymentDateField.getText().trim(), PAYMENT_DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            warn("Please enter the payment date like this: December 25, 2026");
            return;
        }

        if (!confirmCheck.isSelected()) {
            warn("Please tick the box to confirm that you checked the receipt.");
            return;
        }

        if (amount.compareTo(BigDecimal.valueOf(total)) != 0) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "The amount received (" + amountField.getText().trim() + ") is different from the total ("
                            + peso(total) + ").\nConfirm the payment anyway?",
                    "Amount does not match", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }

        // Payment confirmed: add the booking to the Admin schedules and reports.
        String paymentText = method.toUpperCase() + " - " + String.format("%,d", amount.longValue()) + " PAID";
        // Only the NUMBER of tickets is saved here. Tickets are created later, one at a time,
        // when attendees buy them in Ticket Purchase.
        Admin.addReservation(bookingCode, clientName, phone, address, eventType, reservationType,
                eventDate, timeText, paymentText, tierName, attendees, vips);

        confirmButton.setEnabled(false);
        JOptionPane.showMessageDialog(this,
                "Event added: " + eventType + " on " + dateText + ".\n"
                        + attendees + " basic and " + vips + " VIP tickets are now open for purchase.",
                "Event Added", JOptionPane.INFORMATION_MESSAGE);
        new MainMenu().setVisible(true);
        dispose();
    }

    private void goBack() {
        if (parent != null) {
            parent.setVisible(true);
        }
        dispose();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    // =====================================================
    // Helpers
    // =====================================================
    private static Font font(int style, int size) {
        return new Font("Poppins", style, size);
    }

    /** Same as font(), but falls back to a font that can draw the peso sign. */
    private static Font moneyFont(int style, int size) {
        Font f = font(style, size);
        return f.canDisplay('\u20B1') ? f : new Font(Font.DIALOG, style, size);
    }

    private static String peso(long amount) {
        return "\u20B1" + String.format("%,d", amount);
    }

    private static void addFieldLabel(JPanel parent, String text, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(31, y, 130, 18);
        label.setFont(font(Font.BOLD, 10));
        label.setForeground(LABEL_GRAY);
        parent.add(label);
    }

    private static void styleInput(JComponent c) {
        c.setFont(font(Font.PLAIN, 11));
        c.setForeground(DARK);
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(INPUT_LINE, 1, true), new EmptyBorder(0, 10, 0, 10)));
    }

    // =====================================================
    // Custom-painted pieces
    // =====================================================

    /** A panel with a filled rounded rectangle background. */
    private static class RoundPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color fill;
        private final int arc;

        RoundPanel(Color fill, int arc) {
            this.fill = fill;
            this.arc = arc;
            setOpaque(false);
            setLayout(null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Pill-shaped button with a hover color. */
    private static class RoundButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color normal;
        private final Color hover;
        private boolean hovering = false;

        RoundButton(String text, Color normal, Color hover, int fontSize) {
            super(text);
            this.normal = normal;
            this.hover = hover;
            setFont(font(Font.BOLD, fontSize));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(!isEnabled() ? new Color(0xB8C2F5) : hovering ? hover : normal);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PaymentConfirmation(null, "Maria Santos", "BE-2026-0125",
                "Wedding", "Standard", 35000, 8, 2, "Nov 28, 2026", "10:00 AM - 1:00 PM",
                "0917 123 4567", "24 Rizal St, Quezon City", "Open", LocalDate.of(2026, 11, 28)).setVisible(true));
    }
}
