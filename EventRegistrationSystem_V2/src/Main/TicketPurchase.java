package Main;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Ticket Purchase: the attendee enters name, phone number, where they are from and an optional email,
 * picks VIP or Basic, and buys. The ticket is saved under the attendee's name. How many tickets can be
 * bought depends on the VIP and Basic numbers that were set in Add Event.
 */
public class TicketPurchase extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PH_MOBILE = Pattern.compile("(09\\d{9}|\\+639\\d{9})");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);

    /** One entry in the event list. */
    private static class EventItem {
        final Admin.Booking booking;

        EventItem(Admin.Booking booking) {
            this.booking = booking;
        }

        @Override
        public String toString() {
            return booking.eventType + "  \u2022  " + booking.date.format(DATE_FORMAT) + "  \u2022  " + booking.time;
        }
    }

    /** One entry in the ticket type list (only types that still have tickets left). */
    private static class TypeItem {
        final String type;
        final int left;

        TypeItem(String type, int left) {
            this.type = type;
            this.left = left;
        }

        @Override
        public String toString() {
            return type + "  (" + left + " left)";
        }
    }

    private final JComboBox<EventItem> eventBox = Ui.combo();
    private final JComboBox<TypeItem> typeBox = Ui.combo();
    private final JTextField nameField = Ui.field();
    private final JTextField phoneField = Ui.field();
    private final JTextField fromField = Ui.field();
    private final JTextField emailField = Ui.field();
    private final JLabel noticeLabel = new JLabel(" ");
    private JButton buyButton;
    private boolean loading;

    public TicketPurchase() {
        super("Ticket Purchase");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(940, 660);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BACKGROUND);
        root.add(buildCenterPanel(), BorderLayout.CENTER);
        root.add(buildBottomPanel(), BorderLayout.SOUTH);
        setContentPane(root);

        eventBox.addActionListener(e -> {
            if (!loading) {
                loadTypes();
            }
        });
        loadEvents();
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(Ui.BACKGROUND);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(0, 0, 0, 0);

        JLabel title = new JLabel("TICKET PURCHASE");
        title.setFont(Ui.font(Font.BOLD, 40));
        title.setForeground(Ui.TITLE);
        gc.gridy = 0;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.CENTER;
        form.add(title, gc);

        JLabel subtitle = new JLabel("Enter your details and choose a ticket");
        subtitle.setFont(Ui.font(Font.PLAIN, 16));
        subtitle.setForeground(Ui.SUBTITLE);
        gc.gridy = 1;
        gc.insets = new Insets(6, 0, 18, 0);
        form.add(subtitle, gc);

        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(0, 0, 0, 0);

        Ui.size(eventBox, 620, 35);
        addRow(form, gc, 2, "Event", eventBox, null, null);
        addRow(form, gc, 4, "Full name", nameField, "Phone number", phoneField);
        addRow(form, gc, 6, "From where (city or address)", fromField, "Email (optional)", emailField);
        addRow(form, gc, 8, "Ticket type", typeBox, null, null);

        noticeLabel.setFont(Ui.font(Font.BOLD, 11));
        noticeLabel.setForeground(Ui.ERROR);
        gc.gridy = 10;
        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.insets = new Insets(10, 0, 0, 0);
        form.add(noticeLabel, gc);

        buyButton = Ui.button("PURCHASE TICKET", true);
        Ui.size(buyButton, 620, 38);
        buyButton.addActionListener(e -> purchase());
        gc.gridy = 11;
        gc.insets = new Insets(8, 0, 0, 0);
        form.add(buyButton, gc);

        center.add(form);
        return center;
    }

    /** Adds a label/field row (two columns, or one wide column when the second pair is null). */
    private void addRow(JPanel form, GridBagConstraints gc, int y, String label1, JComponent field1,
            String label2, JComponent field2) {
        gc.gridy = y;
        gc.gridx = 0;
        gc.gridwidth = label2 == null ? 2 : 1;
        gc.insets = new Insets(12, 0, 5, label2 == null ? 0 : 20);
        form.add(Ui.label(label1), gc);
        gc.gridy = y + 1;
        gc.insets = new Insets(0, 0, 0, label2 == null ? 0 : 20);
        form.add(field1, gc);

        if (label2 != null) {
            gc.gridy = y;
            gc.gridx = 1;
            gc.gridwidth = 1;
            gc.insets = new Insets(12, 0, 5, 0);
            form.add(Ui.label(label2), gc);
            gc.gridy = y + 1;
            gc.insets = new Insets(0, 0, 0, 0);
            form.add(field2, gc);
        }
        gc.gridx = 0;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 32, 0));
        bottom.setBackground(Ui.BACKGROUND);
        bottom.setBorder(new EmptyBorder(0, 0, 28, 0));

        JButton backButton = Ui.button("BACK", false);
        backButton.setPreferredSize(new Dimension(83, 31));
        backButton.addActionListener(e -> {
            new MainMenu().setVisible(true);
            dispose();
        });
        bottom.add(backButton);
        return bottom;
    }

    // ------------------------------------------------------------------
    // Event and ticket type lists
    // ------------------------------------------------------------------

    /** Lists the events that still have tickets left, keeping the current choice if possible. */
    private void loadEvents() {
        loading = true;
        Admin.Booking previous = eventBox.getSelectedItem() == null ? null
                : ((EventItem) eventBox.getSelectedItem()).booking;
        eventBox.removeAllItems();
        List<Admin.Booking> events = Admin.ticketEvents();
        for (Admin.Booking b : events) {
            EventItem item = new EventItem(b);
            eventBox.addItem(item);
            if (b == previous) {
                eventBox.setSelectedItem(item);
            }
        }
        loading = false;

        boolean any = !events.isEmpty();
        eventBox.setEnabled(any);
        typeBox.setEnabled(any);
        buyButton.setEnabled(any);
        notice(any ? " " : "No event has tickets on sale right now. Add an event first.");
        loadTypes();
    }

    private void loadTypes() {
        typeBox.removeAllItems();
        EventItem item = (EventItem) eventBox.getSelectedItem();
        if (item == null) {
            return;
        }
        Admin.Booking b = item.booking;
        if (b.remaining(Admin.VIP) > 0) {
            typeBox.addItem(new TypeItem(Admin.VIP, b.remaining(Admin.VIP)));
        }
        if (b.remaining(Admin.BASIC) > 0) {
            typeBox.addItem(new TypeItem(Admin.BASIC, b.remaining(Admin.BASIC)));
        }
    }

    // ------------------------------------------------------------------
    // Purchase
    // ------------------------------------------------------------------

    private void purchase() {
        EventItem event = (EventItem) eventBox.getSelectedItem();
        TypeItem type = (TypeItem) typeBox.getSelectedItem();
        String name = nameField.getText().trim().replaceAll("\\s+", " ");
        String phone = phoneField.getText().trim();
        String from = fromField.getText().trim();
        String email = emailField.getText().trim();

        if (event == null) {
            notice("Please choose an event.");
        } else if (name.length() < 2) {
            notice("Enter your full name.");
        } else if (!PH_MOBILE.matcher(phone.replaceAll("[\\s-]", "")).matches()) {
            notice("Enter a valid mobile number, for example 0917 123 4567.");
        } else if (from.isEmpty()) {
            notice("Enter where you are from.");
        } else if (!email.isEmpty() && !EMAIL.matcher(email).matches()) {
            notice("Enter a valid email address, or leave it blank.");
        } else if (type == null) {
            notice("Please choose a ticket type.");
        } else {
            Admin.Ticket ticket = Admin.buyTicket(event.booking, type.type, name, phone, from, email);
            if (ticket == null) {
                notice("Sorry, " + type.type + " tickets just ran out.");
                loadEvents();
                return;
            }
            JOptionPane.showMessageDialog(this,
                    "Ticket purchased!\n\n"
                            + "Ticket ID:  " + ticket.id + "\n"
                            + "Name:  " + ticket.name + "\n"
                            + "Type:  " + ticket.type + "\n"
                            + "Event:  " + event + "\n\n"
                            + "Keep your ticket ID. You need it, with your name, at Event Login.",
                    "Ticket Purchased", JOptionPane.INFORMATION_MESSAGE);
            nameField.setText("");
            phoneField.setText("");
            fromField.setText("");
            emailField.setText("");
            notice(" ");
            loadEvents();
            nameField.requestFocusInWindow();
        }
    }

    private void notice(String text) {
        noticeLabel.setText(text);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TicketPurchase().setVisible(true));
    }
}
