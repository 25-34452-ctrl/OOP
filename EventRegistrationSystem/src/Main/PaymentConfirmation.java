package Main;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;

public class PaymentConfirmation extends JFrame {

    private static final Color BACKGROUND = new Color(0xF8F9FB);
    private static final Color NAVY = new Color(0x101C4E);
    private static final Color DARK = new Color(0x1E293B);
    private static final Color GRAY = new Color(0x6B7280);
    private static final Color LINE = new Color(0xD9DEE8);
    private static final Color BLUE = new Color(0x2563EB);

    private JLabel summaryLabel;
    private JLabel referenceLabel;
    private JComboBox<String> methodBox;
    private JTextField referenceField;
    private JTextField amountField;
    private JTextField paymentDateField;
    private JCheckBox confirmCheck;

    private JFrame previous;
    private Booking booking = new Booking();

    public PaymentConfirmation() {
        setTitle("Ticket Portal - Payment Confirmation");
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

        JLabel titleLabel = new JLabel("PAYMENT");
        titleLabel.setBounds(200, 56, 600, 34);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 21));
        titleLabel.setForeground(NAVY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Enter the payment reference from the client\u2019s receipt.");
        subtitleLabel.setBounds(200, 90, 600, 18);
        subtitleLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        subtitleLabel.setForeground(GRAY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(subtitleLabel);

        summaryLabel = new JLabel("");
        summaryLabel.setBounds(188, 130, 640, 22);
        summaryLabel.setFont(new Font("Poppins", Font.BOLD, 12));
        summaryLabel.setForeground(NAVY);
        contentPane.add(summaryLabel);

        JLabel methodLabel = new JLabel("Payment method");
        methodLabel.setBounds(188, 180, 160, 30);
        methodLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        methodLabel.setForeground(DARK);
        contentPane.add(methodLabel);

        methodBox = new JComboBox<>();
        methodBox.setModel(new DefaultComboBoxModel<>(new String[] {"Cash", "GCash", "Maya", "Bank transfer"}));
        methodBox.setBounds(354, 180, 364, 30);
        methodBox.setFont(new Font("Poppins", Font.PLAIN, 11));
        methodBox.setBackground(Color.WHITE);
        methodBox.addActionListener(e -> updateReferenceLabel());
        contentPane.add(methodBox);

        referenceLabel = new JLabel("Reference code");
        referenceLabel.setBounds(188, 226, 164, 30);
        referenceLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        referenceLabel.setForeground(DARK);
        contentPane.add(referenceLabel);

        referenceField = new JTextField();
        referenceField.setBounds(354, 226, 364, 30);
        referenceField.setFont(new Font("Poppins", Font.PLAIN, 11));
        referenceField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        contentPane.add(referenceField);

        JLabel amountLabel = new JLabel("Amount received");
        amountLabel.setBounds(188, 272, 160, 30);
        amountLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        amountLabel.setForeground(DARK);
        contentPane.add(amountLabel);

        amountField = new JTextField();
        amountField.setBounds(354, 272, 364, 30);
        amountField.setFont(new Font("Poppins", Font.PLAIN, 11));
        amountField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        contentPane.add(amountField);

        JLabel dateLabel = new JLabel("Payment date");
        dateLabel.setBounds(188, 318, 160, 30);
        dateLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        dateLabel.setForeground(DARK);
        contentPane.add(dateLabel);

        paymentDateField = new JTextField();
        paymentDateField.setBounds(354, 318, 364, 30);
        paymentDateField.setFont(new Font("Poppins", Font.PLAIN, 11));
        paymentDateField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        contentPane.add(paymentDateField);

        confirmCheck = new JCheckBox("I checked the receipt and confirmed the payment.");
        confirmCheck.setBounds(350, 374, 460, 24);
        confirmCheck.setFont(new Font("Poppins", Font.PLAIN, 11));
        confirmCheck.setForeground(DARK);
        confirmCheck.setOpaque(false);
        contentPane.add(confirmCheck);

        JLabel checkNoteLabel = new JLabel("Check that the reference and amount match the payment received.");
        checkNoteLabel.setBounds(354, 404, 460, 18);
        checkNoteLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        checkNoteLabel.setForeground(GRAY);
        contentPane.add(checkNoteLabel);

        JLabel channelNoteLabel = new JLabel("Available channels: Cash, GCash, Maya, or bank transfer.");
        channelNoteLabel.setBounds(354, 424, 460, 18);
        channelNoteLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        channelNoteLabel.setForeground(GRAY);
        contentPane.add(channelNoteLabel);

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

        JButton confirmButton = new JButton("CONFIRM PAYMENT");
        confirmButton.setBounds(815, 500, 149, 32);
        confirmButton.setMargin(new Insets(0, 0, 0, 0));
        confirmButton.setFont(new Font("Poppins", Font.BOLD, 10));
        confirmButton.setContentAreaFilled(false);
        confirmButton.setOpaque(true);
        confirmButton.setFocusPainted(false);
        confirmButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        confirmButton.setBackground(BLUE);
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setBorderPainted(false);
        confirmButton.addActionListener(e -> confirmPayment());
        contentPane.add(confirmButton);


        pack();
        setLocationRelativeTo(null);
    }

    /** Called by the previous screen to pass along the booking. */
    public void open(JFrame previous, Booking booking) {
        this.previous = previous;
        this.booking = booking;
        methodBox.setSelectedItem("GCash");
        updateReferenceLabel();
        referenceField.setText("");
        amountField.setText("");
        paymentDateField.setText(LocalDate.now().format(Booking.DATE_FORMAT));
        confirmCheck.setSelected(false);
        summaryLabel.setText(Booking.rich(booking.clientName + "  \u00B7  " + booking.id
                + "  \u00B7  Total: " + Booking.peso(booking.total())));
        setVisible(true);
    }

    private void goBack() {
        setVisible(false);
        previous.setVisible(true);
    }

    private boolean isCash() {
        return "Cash".equals(methodBox.getSelectedItem());
    }

    private void updateReferenceLabel() {
        referenceLabel.setText(isCash() ? "Receipt no. (optional)" : "Reference code");
    }

    private void confirmPayment() {
        booking.cash = isCash();
        if (!booking.cash && referenceField.getText().trim().isEmpty()) {
            warn("Please enter the reference code.");
            return;
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().replace(",", "").trim());
        } catch (NumberFormatException ex) {
            warn("Please enter a valid amount, for example 35,000.00");
            return;
        }
        BigDecimal total = BigDecimal.valueOf(booking.total());
        if (amount.compareTo(total) < 0) {
            warn("The amount received is less than the total of " + Booking.peso(booking.total()) + ".");
            return;
        }
        try {
            LocalDate paid = LocalDate.parse(paymentDateField.getText().trim(), Booking.DATE_FORMAT);
            if (paid.isAfter(LocalDate.now())) {
                warn("The payment date cannot be in the future.");
                return;
            }
        } catch (DateTimeParseException ex) {
            warn("Enter the payment date like this: " + LocalDate.now().format(Booking.DATE_FORMAT));
            return;
        }
        if (!confirmCheck.isSelected()) {
            warn("Please tick the box to confirm that you checked the payment.");
            return;
        }
        if (booking.cash && amount.compareTo(total) > 0) {
            JOptionPane.showMessageDialog(this,
                    "Change to give: PHP " + amount.subtract(total).toPlainString());
        }

        // TODO: save the reservation and payment to your database here.
        setVisible(false);
        new TicketPass().open(booking);
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PaymentConfirmation().setVisible(true));
    }
}
