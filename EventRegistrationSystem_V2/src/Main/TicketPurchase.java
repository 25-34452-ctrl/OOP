package Main;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class TicketPurchase extends JFrame {

    private static final long serialVersionUID = 1L;

    // CHANGE THESE TO YOUR ACTUAL TICKET PRICES
    private static final double VIP_PRICE = 500.00;
    private static final double BASIC_PRICE = 250.00;

    private static final Pattern EMAIL =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private static final Pattern PH_MOBILE =
            Pattern.compile("(09\\d{9}|\\+639\\d{9})");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);

    // COLORS
    private static final Color BACKGROUND = new Color(248, 249, 252);
    private static final Color NAVY = new Color(27, 42, 92);
    private static final Color TEXT = new Color(31, 41, 55);
    private static final Color MUTED = new Color(107, 114, 128);
    private static final Color TEAL = new Color(14, 110, 145);
    private static final Color RED = new Color(194, 65, 12);
    private static final Color GREEN = new Color(22, 128, 75);
    private static final Color BORDER = new Color(221, 225, 234);

    private static class EventItem {
        final Admin.Booking booking;

        EventItem(Admin.Booking booking) {
            this.booking = booking;
        }

        @Override
        public String toString() {
            return booking.eventType + " • "
                    + booking.date.format(DATE_FORMAT)
                    + " • " + booking.time;
        }
    }

    private static class TypeItem {
        final String type;
        final int left;

        TypeItem(String type, int left) {
            this.type = type;
            this.left = left;
        }

        @Override
        public String toString() {
            return type + " (" + left + " left)";
        }
    }

    private final JComboBox<EventItem> eventBox =
            new JComboBox<EventItem>();

    private final JComboBox<TypeItem> typeBox =
            new JComboBox<TypeItem>();

    private final JTextField firstNameField = new JTextField();
    private final JTextField lastNameField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField addressField = new JTextField();

    private final JLabel noticeLabel = new JLabel(" ");

    private final JLabel totalPaymentLabel =
            new JLabel("TOTAL PAYMENT: ₱0.00");

    private JButton buyButton;
    private boolean loading;

    public TicketPurchase() {

        super("Ticket Purchase");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        root.add(buildCenterPanel(), BorderLayout.CENTER);
        root.add(buildBottomPanel(), BorderLayout.SOUTH);

        setContentPane(root);

        eventBox.addActionListener(e -> {
            if (!loading) {
                loadTypes();
            }
        });

        typeBox.addActionListener(e -> updateTotalPayment());

        loadEvents();
    }

    // ---------------- UI HELPERS ----------------

    private JLabel makeLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT);

        return label;
    }

    private JTextField styleField(JTextField field) {

        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(500, 43));
        field.setBorder(new LineBorder(BORDER, 1, true));
        field.setBackground(Color.WHITE);

     
        field.setMargin(new Insets(0, 10, 0, 10));
        
        return field;
    }

    private void addSingleRow(
            JPanel form,
            GridBagConstraints gc,
            int y,
            String label,
            JComponent field) {

        gc.gridx = 0;
        gc.gridy = y;
        gc.gridwidth = 2;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(12, 10, 5, 10);

        form.add(makeLabel(label), gc);

        gc.gridy = y + 1;
        gc.insets = new Insets(0, 10, 5, 10);

        form.add(field, gc);

        gc.gridwidth = 1;
    }

    private void addTwoColumnRow(
            JPanel form,
            GridBagConstraints gc,
            int y,
            String label1,
            JComponent field1,
            String label2,
            JComponent field2) {

        gc.gridx = 0;
        gc.gridy = y;
        gc.gridwidth = 1;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(12, 10, 5, 15);

        form.add(makeLabel(label1), gc);

        gc.gridx = 1;
        gc.insets = new Insets(12, 10, 5, 10);

        form.add(makeLabel(label2), gc);

        gc.gridx = 0;
        gc.gridy = y + 1;
        gc.insets = new Insets(0, 10, 5, 15);

        form.add(field1, gc);

        gc.gridx = 1;
        gc.insets = new Insets(0, 10, 5, 10);

        form.add(field2, gc);
    }

    // ---------------- CENTER PANEL ----------------

    private JPanel buildCenterPanel() {

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BACKGROUND);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gc = new GridBagConstraints();

        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        JLabel title = new JLabel(
                "TICKET PURCHASE",
                SwingConstants.CENTER
        );

        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(NAVY);

        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 2;
        gc.insets = new Insets(10, 0, 5, 0);

        form.add(title, gc);

        JLabel subtitle = new JLabel(
                "Enter your Details And Choose a Ticket",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(MUTED);

        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 20, 0);

        form.add(subtitle, gc);

        styleField(firstNameField);
        styleField(lastNameField);
        styleField(phoneField);
        styleField(emailField);
        styleField(addressField);

        // EVENT
        eventBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        eventBox.setPreferredSize(new Dimension(1025, 43));

        addSingleRow(
                form, gc, 2,
                "Event",
                eventBox
        );

        // FIRST NAME AND LAST NAME
        addTwoColumnRow(
                form, gc, 4,
                "First Name",
                firstNameField,
                "Last Name",
                lastNameField
        );

        // PHONE NUMBER AND EMAIL
        addTwoColumnRow(
                form, gc, 6,
                "Phone Number",
                phoneField,
                "Email (Optional)",
                emailField
        );

        // ADDRESS
        addSingleRow(
                form, gc, 8,
                "Address",
                addressField
        );

        // TICKET TYPE
        typeBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        typeBox.setPreferredSize(new Dimension(1025, 43));

        addSingleRow(
                form, gc, 10,
                "Ticket Type",
                typeBox
        );

        // TOTAL PAYMENT
        totalPaymentLabel.setFont(
                new Font("SansSerif", Font.BOLD, 20)
        );

        totalPaymentLabel.setForeground(TEAL);
        totalPaymentLabel.setOpaque(true);
        totalPaymentLabel.setBackground(Color.WHITE);

        totalPaymentLabel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(14, 20, 14, 20)
                )
        );

        gc.gridx = 0;
        gc.gridy = 12;
        gc.gridwidth = 2;
        gc.insets = new Insets(20, 10, 5, 10);

        form.add(totalPaymentLabel, gc);

        // NOTICE
        noticeLabel.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        noticeLabel.setForeground(RED);

        gc.gridy = 13;
        gc.insets = new Insets(8, 10, 5, 10);

        form.add(noticeLabel, gc);

        // PURCHASE BUTTON
        buyButton = new JButton("PURCHASE TICKET");

        buyButton.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        buyButton.setForeground(Color.WHITE);
        buyButton.setBackground(TEAL);
        buyButton.setFocusPainted(false);
        buyButton.setPreferredSize(new Dimension(1025, 48));

        buyButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        buyButton.addActionListener(e -> purchase());

        gc.gridy = 14;
        gc.insets = new Insets(10, 10, 10, 10);

        form.add(buyButton, gc);

        center.add(form);

        return center;
    }

    

    private JPanel buildBottomPanel() {

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 30, 15)
        );

        bottom.setBackground(BACKGROUND);

        JButton backButton = new JButton("BACK");

        backButton.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        backButton.setFocusPainted(false);
        backButton.setBackground(Color.WHITE);

        backButton.setBorder(
                new LineBorder(BORDER, 1, true)
        );

        backButton.setPreferredSize(new Dimension(108, 38));

        backButton.addActionListener(e -> dispose());

        bottom.add(backButton);

        return bottom;
    }

   

    private void loadEvents() {

        loading = true;

        Admin.Booking previous =
                eventBox.getSelectedItem() == null
                ? null
                : ((EventItem) eventBox.getSelectedItem()).booking;

        eventBox.removeAllItems();

        List<Admin.Booking> events = Admin.ticketEvents();

        for (Admin.Booking booking : events) {

            EventItem item = new EventItem(booking);

            eventBox.addItem(item);

            if (booking == previous) {
                eventBox.setSelectedItem(item);
            }
        }

        loading = false;

        boolean any = !events.isEmpty();

        eventBox.setEnabled(any);
        typeBox.setEnabled(any);
        buyButton.setEnabled(any);

        notice(any
                ? " "
                : "No event has tickets on sale right now. Add an event first."
        );

        loadTypes();
    }

    // ---------------- LOAD TICKET TYPES ----------------

    private void loadTypes() {

        typeBox.removeAllItems();

        EventItem item =
                (EventItem) eventBox.getSelectedItem();

        if (item == null) {
            updateTotalPayment();
            return;
        }

        Admin.Booking booking = item.booking;

        if (booking.remaining(Admin.VIP) > 0) {

            typeBox.addItem(
                    new TypeItem(
                            Admin.VIP,
                            booking.remaining(Admin.VIP)
                    )
            );
        }

        if (booking.remaining(Admin.BASIC) > 0) {

            typeBox.addItem(
                    new TypeItem(
                            Admin.BASIC,
                            booking.remaining(Admin.BASIC)
                    )
            );
        }

        updateTotalPayment();
    }

    // ---------------- TICKET PRICE ----------------

    private double getTicketPrice(String type) {

        if (Admin.VIP.equals(type)) {
            return VIP_PRICE;
        }

        if (Admin.BASIC.equals(type)) {
            return BASIC_PRICE;
        }

        return 0.0;
    }

    // ---------------- TOTAL PAYMENT ----------------

    private void updateTotalPayment() {

        TypeItem type =
                (TypeItem) typeBox.getSelectedItem();

        if (type == null) {

            totalPaymentLabel.setText(
                    "TOTAL PAYMENT: ₱0.00"
            );

            return;
        }

        double price = getTicketPrice(type.type);

        totalPaymentLabel.setText(
                String.format(
                        Locale.US,
                        "TOTAL PAYMENT: ₱%,.2f",
                        price
                )
        );
    }

    // ---------------- PURCHASE ----------------

    private void purchase() {

        EventItem event =
                (EventItem) eventBox.getSelectedItem();

        TypeItem type =
                (TypeItem) typeBox.getSelectedItem();

        String firstName = firstNameField.getText()
                .trim().replaceAll("\\s+", " ");

        String lastName = lastNameField.getText()
                .trim().replaceAll("\\s+", " ");

        String name = firstName + " " + lastName;

        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String email = emailField.getText().trim();

        if (event == null) {
            notice("Please choose an event.");
            return;
        }

        if (firstName.length() < 2) {
            notice("Enter your first name.");
            return;
        }

        if (lastName.length() < 2) {
            notice("Enter your last name.");
            return;
        }

        if (!PH_MOBILE.matcher(
                phone.replaceAll("[\\s-]", "")
        ).matches()) {
            notice("Enter a valid mobile number.");
            return;
        }

        if (address.isEmpty()) {
            notice("Enter your address.");
            return;
        }

        if (!email.isEmpty()
                && !EMAIL.matcher(email).matches()) {
            notice("Enter a valid email address.");
            return;
        }

        if (type == null) {
            notice("Please choose a ticket type.");
            return;
        }

        Admin.Ticket ticket = Admin.buyTicket(
                event.booking,
                type.type,
                name,
                phone,
                address,
                email
        );

        if (ticket == null) {

            notice("Sorry, " + type.type
                    + " tickets just ran out.");

            loadEvents();
            return;
        }

        // NO POPUP MESSAGE BOX
        noticeLabel.setForeground(GREEN);
        notice("Ticket purchased successfully! Ticket ID: " + ticket.id);

        // CLEAR FIELDS
        firstNameField.setText("");
        lastNameField.setText("");
        phoneField.setText("");
        addressField.setText("");
        emailField.setText("");

        // REFRESH EVENTS AND TICKET TYPES
        loadEvents();

        // RESET TOTAL
        updateTotalPayment();

        firstNameField.requestFocusInWindow();
    }

    private void notice(String text) {
        noticeLabel.setText(text);
    }

    // ---------------- MAIN ----------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new TicketPurchase().setVisible(true);
        });
    }
}
