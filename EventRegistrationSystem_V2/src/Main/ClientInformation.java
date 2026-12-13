package Main;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.JTextComponent;

/**
 * Client information screen.
 * The white card on the left scrolls: the client form is at the top and the
 * ticket tier / price table / total payment is at the bottom.
 * NEXT opens PaymentConfirmation, which then opens TicketPass.
 */
public class ClientInformation extends JFrame {

    private static final long serialVersionUID = 1L;

    // -------- Colors ---------
    private static final Color PAGE_BG = new Color(0xF5F5F5);
    private static final Color NAVY = new Color(0x0F1B33);
    private static final Color DARK = new Color(0x1E293B);
    private static final Color GRAY = new Color(0x6B7280);
    private static final Color SUBTITLE = new Color(0x4B5563);
    private static final Color INPUT_LINE = new Color(0xDADDE2);
    private static final Color TABLE_LINE = new Color(0xE5E7EB);
    private static final Color TABLE_HEAD = new Color(0xEAF0FB);
    private static final Color CARD = new Color(0x596071);
    private static final Color CARD_MUTED = new Color(0xA9B0BF);
    private static final Color BLUE = new Color(0x4F6EF7);
    private static final Color BLUE_HOVER = new Color(0x3F5CE0);
    private static final Color BACK_GRAY = new Color(0xE6E4E3);
    private static final Color BACK_HOVER = new Color(0xD6D4D2);

    // -------- Prices (Basic and Premium package prices are placeholders - edit them) ---------
    private static final String[] TIER_NAMES = { "Basic", "Standard", "Premium" };
    private static final long[] PACKAGE_PRICE = { 20000, 30000, 50000 };
    private static final long[] VIP_PRICE = { 350, 500, 800 };
    // Most people (basic + VIP tickets together) each package allows
    private static final int[] PACKAGE_PAX = Booking.PACKAGE_PAX;

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US);

    // -------- Form fields ---------
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField phoneField;
    private JTextArea addressArea;
    private JComboBox<String> reservationBox;
    private JComboBox<String> eventTypeBox;
    private JSpinner attendeeSpinner;
    private JSpinner vipSpinner;
    private JTextField dateField;
    private JTextField timeField;

    // -------- Summary card ---------
    private JLabel guestLabel;
    private JLabel attendanceValue;
    private JLabel vipValue;
    private JLabel cardDateLabel;
    private JLabel cardTimeLabel;

    // -------- Pricing section ---------
    private JLabel bookingLabel;
    private JComboBox<String> tierBox;
    private final JLabel[][] cells = new JLabel[3][4];
    private JLabel totalValueLabel;

    // -------- State ---------
    private LocalDate selectedDate;
    private String startTime;
    private String endTime;
    private final String bookingCode =
            "BE-" + Year.now().getValue() + "-" + String.format("%04d", new Random().nextInt(10000));

    public ClientInformation() {
        setTitle("Ticket Portal - Client Information");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(PAGE_BG);
        contentPane.setPreferredSize(new Dimension(1000, 560));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ---------- Heading ----------
        JLabel titleLabel = new JLabel("Client information");
        titleLabel.setBounds(85, 40, 500, 42);
        titleLabel.setFont(font(Font.BOLD, 28));
        titleLabel.setForeground(NAVY);
        contentPane.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Enter the client details and how many VIP and basic tickets are needed.");
        subtitleLabel.setBounds(85, 84, 500, 18);
        subtitleLabel.setFont(font(Font.BOLD, 11));
        subtitleLabel.setForeground(SUBTITLE);
        contentPane.add(subtitleLabel);

        // ---------- White card (scrolls) ----------
        RoundPanel formCard = new RoundPanel(Color.WHITE, 24);
        formCard.setBounds(60, 124, 514, 396);
        contentPane.add(formCard);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(null);
        form.setPreferredSize(new Dimension(514, 660));

        // --- Row 1: first name, last name, phone ---
        addLabel(form, "First name", 37, 12);
        firstNameField = new JTextField();
        firstNameField.setBounds(37, 31, 94, 28);
        styleInput(firstNameField);
        form.add(firstNameField);

        addLabel(form, "Last name", 157, 12);
        lastNameField = new JTextField();
        lastNameField.setBounds(157, 31, 94, 28);
        styleInput(lastNameField);
        form.add(lastNameField);

        addLabel(form, "Phone number", 294, 12);
        phoneField = new JTextField();
        phoneField.setBounds(294, 31, 201, 28);
        styleInput(phoneField);
        form.add(phoneField);

        // --- Row 2: address, reservation type ---
        addLabel(form, "Address", 37, 64);
        addressArea = new JTextArea();
        addressArea.setBounds(37, 85, 235, 50);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setFont(font(Font.PLAIN, 11));
        addressArea.setForeground(DARK);
        addressArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(INPUT_LINE, 1, true), new EmptyBorder(4, 8, 4, 8)));
        form.add(addressArea);

        addLabel(form, "Reservation type", 294, 64);
        reservationBox = new JComboBox<>(new String[] {
                "Select an option", "Open", "Registration-required" });
        reservationBox.setBounds(294, 85, 201, 28);
        styleCombo(reservationBox);
        form.add(reservationBox);

        // --- Row 3: event type, basic tickets ---
        addLabel(form, "Event type", 37, 144);
        eventTypeBox = new JComboBox<>(new String[] {
                "Select an option", "Wedding", "Birthday", "Corporate Event", "Conference", "Concert", "Others" });
        eventTypeBox.setBounds(37, 164, 235, 28);
        styleCombo(eventTypeBox);
        eventTypeBox.setToolTipText("Choose Others to type your own event type");
        form.add(eventTypeBox);

        addLabel(form, "Basic tickets", 294, 144);
        attendeeSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        attendeeSpinner.setBounds(294, 164, 93, 28);
        styleSpinner(attendeeSpinner);
        form.add(attendeeSpinner);

        // --- Row 4: VIP tickets ---
        addLabel(form, "VIP tickets", 37, 203);
        vipSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        vipSpinner.setBounds(37, 224, 140, 28);
        styleSpinner(vipSpinner);
        form.add(vipSpinner);

        // --- Row 5: event date, event time ---
        addLabel(form, "Event date", 37, 276);
        JButton dateIconButton = iconButton(false);
        dateIconButton.setBounds(37 + 235 - 28, 296 + 2, 24, 24);
        dateIconButton.addActionListener(e -> pickDate());
        form.add(dateIconButton);
        dateField = new JTextField();
        dateField.setBounds(37, 296, 235, 28);
        styleInput(dateField);
        dateField.setEditable(false);
        dateField.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dateField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pickDate();
            }
        });
        form.add(dateField);

        addLabel(form, "Event time", 294, 276);
        JButton timeIconButton = iconButton(true);
        timeIconButton.setBounds(294 + 201 - 28, 296 + 2, 24, 24);
        timeIconButton.addActionListener(e -> pickTime());
        form.add(timeIconButton);
        timeField = new JTextField();
        timeField.setBounds(294, 296, 201, 28);
        styleInput(timeField);
        timeField.setEditable(false);
        timeField.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        timeField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pickTime();
            }
        });
        form.add(timeField);

        // ---------- Pricing section (bottom of the scroll area) ----------
        bookingLabel = new JLabel("");
        bookingLabel.setBounds(50, 354, 430, 18);
        bookingLabel.setFont(font(Font.PLAIN, 11));
        bookingLabel.setForeground(GRAY);
        form.add(bookingLabel);

        JLabel tierLabel = new JLabel("Ticket tier");
        tierLabel.setBounds(50, 388, 80, 22);
        tierLabel.setFont(font(Font.BOLD, 12));
        tierLabel.setForeground(new Color(0x374151));
        form.add(tierLabel);

        String[] tierItems = new String[TIER_NAMES.length];
        for (int i = 0; i < tierItems.length; i++) {
            tierItems[i] = TIER_NAMES[i] + " \u2013 \u20B1" + String.format("%,.2f", (double) PACKAGE_PRICE[i])
                    + " \u2013 up to " + PACKAGE_PAX[i] + " pax";
        }
        tierBox = new JComboBox<>(tierItems);
        tierBox.setSelectedIndex(1);
        tierBox.setBounds(134, 381, 343, 34);
        tierBox.setFont(moneyFont(Font.BOLD, 11));
        tierBox.setBackground(Color.WHITE);
        form.add(tierBox);

        JPanel table = new JPanel();
        table.setLayout(null);
        table.setBackground(Color.WHITE);
        table.setBorder(new LineBorder(TABLE_LINE, 1));
        table.setBounds(32, 430, 446, 137);
        form.add(table);

        int[] colX = { 0, 149, 228, 346 };
        int[] colW = { 149, 79, 118, 100 };
        String[] headers = { "Ticket type", "Quantity", "Price per ticket", "Amount" };
        for (int c = 0; c < 4; c++) {
            JLabel head = new JLabel(headers[c]);
            head.setBounds(colX[c], 0, colW[c], 32);
            head.setFont(font(Font.BOLD, 10));
            head.setForeground(DARK);
            applyCellAlignment(head, c);
            table.add(head);
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 4; c++) {
                JLabel cell = new JLabel("");
                cell.setBounds(colX[c], 32 + 35 * r, colW[c], 35);
                cell.setFont(moneyFont(Font.PLAIN, 10));
                cell.setForeground(new Color(0x4B5563));
                applyCellAlignment(cell, c);
                table.add(cell);
                cells[r][c] = cell;
            }
        }
        // grid lines
        int[] verticals = { 149, 228, 346 };
        for (int x : verticals) {
            JPanel line = new JPanel();
            line.setBackground(TABLE_LINE);
            line.setBounds(x, 0, 1, 137);
            table.add(line);
        }
        int[] horizontals = { 32, 67, 102 };
        for (int y : horizontals) {
            JPanel line = new JPanel();
            line.setBackground(TABLE_LINE);
            line.setBounds(0, y, 446, 1);
            table.add(line);
        }
        JPanel headerBackground = new JPanel();
        headerBackground.setBackground(TABLE_HEAD);
        headerBackground.setBounds(0, 0, 446, 32);
        table.add(headerBackground);

        JLabel vipNoteLabel = new JLabel("VIP Prices: " + vipPriceNote());
        vipNoteLabel.setBounds(32, 576, 446, 16);
        vipNoteLabel.setFont(moneyFont(Font.PLAIN, 9));
        vipNoteLabel.setForeground(GRAY);
        form.add(vipNoteLabel);

        JLabel totalTextLabel = new JLabel("TOTAL PAYMENT:");
        totalTextLabel.setBounds(270, 614, 128, 24);
        totalTextLabel.setFont(font(Font.PLAIN, 11));
        totalTextLabel.setForeground(new Color(0x1E2A78));
        totalTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        form.add(totalTextLabel);

        totalValueLabel = new JLabel("");
        totalValueLabel.setBounds(404, 608, 100, 34);
        totalValueLabel.setFont(moneyFont(Font.BOLD, 19));
        totalValueLabel.setForeground(new Color(0x1E2A78));
        form.add(totalValueLabel);

        // ---------- Scroll pane + slim scrollbar ----------
        JScrollPane scrollPane = new JScrollPane(form,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBounds(0, 0, 514, 396);
        formCard.add(scrollPane);

        JScrollBar slimBar = new JScrollBar(JScrollBar.VERTICAL);
        slimBar.setUI(new SlimScrollBarUI());
        slimBar.setModel(scrollPane.getVerticalScrollBar().getModel());
        slimBar.setBounds(585, 200, 12, 230);
        slimBar.setOpaque(false);
        contentPane.add(slimBar);

        // ---------- Summary card ----------
        RoundPanel summaryCard = new RoundPanel(CARD, 56);
        summaryCard.setBounds(660, 137, 273, 261);
        contentPane.add(summaryCard);

        JLabel totalGuestLabel = new JLabel("Total Tickets");
        totalGuestLabel.setBounds(25, 14, 200, 22);
        totalGuestLabel.setFont(font(Font.PLAIN, 13));
        totalGuestLabel.setForeground(Color.WHITE);
        summaryCard.add(totalGuestLabel);

        guestLabel = new JLabel("0");
        guestLabel.setBounds(25, 34, 220, 74);
        guestLabel.setFont(font(Font.BOLD, 60));
        guestLabel.setForeground(Color.WHITE);
        summaryCard.add(guestLabel);

        JLabel attendanceText = new JLabel("Basic");
        attendanceText.setBounds(25, 110, 150, 22);
        attendanceText.setFont(font(Font.PLAIN, 13));
        attendanceText.setForeground(Color.WHITE);
        summaryCard.add(attendanceText);

        attendanceValue = new JLabel("0");
        attendanceValue.setBounds(170, 110, 77, 22);
        attendanceValue.setFont(font(Font.PLAIN, 13));
        attendanceValue.setForeground(Color.WHITE);
        attendanceValue.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryCard.add(attendanceValue);

        JLabel vipText = new JLabel("VIP");
        vipText.setBounds(25, 137, 150, 22);
        vipText.setFont(font(Font.PLAIN, 13));
        vipText.setForeground(Color.WHITE);
        summaryCard.add(vipText);

        vipValue = new JLabel("0");
        vipValue.setBounds(170, 137, 77, 22);
        vipValue.setFont(font(Font.PLAIN, 13));
        vipValue.setForeground(Color.WHITE);
        vipValue.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryCard.add(vipValue);

        cardDateLabel = new JLabel("");
        cardDateLabel.setBounds(25, 184, 230, 22);
        cardDateLabel.setFont(font(Font.PLAIN, 13));
        cardDateLabel.setForeground(Color.WHITE);
        summaryCard.add(cardDateLabel);

        cardTimeLabel = new JLabel("");
        cardTimeLabel.setBounds(25, 205, 230, 22);
        cardTimeLabel.setFont(font(Font.PLAIN, 13));
        cardTimeLabel.setForeground(CARD_MUTED);
        summaryCard.add(cardTimeLabel);

        // ---------- Buttons ----------
        RoundButton backButton = new RoundButton("BACK", BACK_GRAY, BACK_HOVER);
        backButton.setBounds(660, 463, 130, 46);
        backButton.setForeground(Color.BLACK);
        backButton.addActionListener(e -> goBack());
        contentPane.add(backButton);

        RoundButton nextButton = new RoundButton("NEXT", BLUE, BLUE_HOVER);
        nextButton.setBounds(797, 463, 130, 46);
        nextButton.setForeground(Color.WHITE);
        nextButton.addActionListener(e -> submit());
        contentPane.add(nextButton);

        // ---------- Live updates (added after everything exists) ----------
        attendeeSpinner.addChangeListener(e -> refreshAll());
        vipSpinner.addChangeListener(e -> refreshAll());
        tierBox.addActionListener(e -> refreshAll());
        onChange(firstNameField, this::refreshAll);
        onChange(lastNameField, this::refreshAll);

        // Choosing "Others" lets the client type their own event type
        eventTypeBox.addActionListener(e -> {
            Object item = eventTypeBox.getSelectedItem();
            if ("Others".equals(item)) {
                eventTypeBox.setEditable(true);
                SwingUtilities.invokeLater(() -> {
                    eventTypeBox.setSelectedItem("");
                    eventTypeBox.getEditor().getEditorComponent().requestFocusInWindow();
                });
            } else if (eventTypeBox.isEditable() && eventTypeBox.getSelectedIndex() >= 0) {
                eventTypeBox.setEditable(false); // picked a listed option again
            }
        });

        refreshAll();

        pack();
        setLocationRelativeTo(null);
    }

    // =====================================================
    // Updating the screen
    // =====================================================
    private void refreshAll() {
        int attendees = (Integer) attendeeSpinner.getValue();
        int vips = (Integer) vipSpinner.getValue();

        // The chosen package decides the most people (basic + VIP) it allows
        int pax = PACKAGE_PAX[tierBox.getSelectedIndex()];
        ((SpinnerNumberModel) attendeeSpinner.getModel()).setMaximum(pax);
        ((SpinnerNumberModel) vipSpinner.getModel()).setMaximum(pax);

        guestLabel.setText(String.valueOf(attendees + vips));
        attendanceValue.setText(String.valueOf(attendees));
        vipValue.setText(String.valueOf(vips));

        String dateText = selectedDate == null ? "" : selectedDate.format(DATE_FORMAT);
        String timeText = startTime == null ? "" : startTime + " - " + endTime;
        dateField.setText(dateText);
        timeField.setText(timeText);
        cardDateLabel.setText(selectedDate == null ? "No date selected" : dateText);
        cardTimeLabel.setText(startTime == null ? "No time selected" : timeText);

        String name = (firstNameField.getText().trim() + " " + lastNameField.getText().trim()).trim();
        bookingLabel.setText((name.isEmpty() ? "New client" : name) + " \u00B7 Booking " + bookingCode);

        int tier = tierBox.getSelectedIndex();
        long packagePrice = PACKAGE_PRICE[tier];
        long vipPrice = VIP_PRICE[tier];
        long vipAmount = vips * vipPrice;

        cells[0][0].setText(TIER_NAMES[tier] + " package");
        cells[0][1].setText("1");
        cells[0][2].setText(peso(packagePrice));
        cells[0][3].setText(peso(packagePrice));

        cells[1][0].setText("Basic ticket");
        cells[1][1].setText(String.valueOf(attendees));
        cells[1][2].setText(peso(0) + " (inclusion)");
        cells[1][3].setText(peso(0));

        cells[2][0].setText("VIP ticket");
        cells[2][1].setText(vips == 0 ? "" : String.valueOf(vips));
        cells[2][2].setText(peso(vipPrice));
        cells[2][3].setText(peso(vipAmount));

        totalValueLabel.setText(peso(packagePrice + vipAmount));
    }

    // =====================================================
    // Pickers
    // =====================================================
    private void pickDate() {
        final JDialog dialog = new JDialog(this, "Select event date", true);
        final YearMonth[] shown = { selectedDate == null ? YearMonth.now() : YearMonth.from(selectedDate) };
        final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(font(Font.BOLD, 13));
        final JPanel grid = new JPanel(new GridLayout(0, 7, 2, 2));
        final Runnable[] refresh = new Runnable[1];

        refresh[0] = () -> {
            monthLabel.setText(shown[0].format(MONTH_FORMAT));
            grid.removeAll();
            for (String d : new String[] { "Su", "Mo", "Tu", "We", "Th", "Fr", "Sa" }) {
                JLabel head = new JLabel(d, SwingConstants.CENTER);
                head.setFont(font(Font.PLAIN, 10));
                head.setForeground(GRAY);
                grid.add(head);
            }
            int blanks = shown[0].atDay(1).getDayOfWeek().getValue() % 7;
            for (int i = 0; i < blanks; i++) {
                grid.add(new JLabel());
            }
            for (int day = 1; day <= shown[0].lengthOfMonth(); day++) {
                final LocalDate date = shown[0].atDay(day);
                JButton button = new JButton(String.valueOf(day));
                button.setMargin(new Insets(4, 4, 4, 4));
                button.setFocusPainted(false);
                button.setFont(font(Font.PLAIN, 11));
                if (date.isBefore(LocalDate.now()) || Admin.isDateTaken(date)) {
                    button.setEnabled(false);
                } else {
                    if (date.equals(selectedDate)) {
                        button.setForeground(BLUE);
                        button.setFont(font(Font.BOLD, 11));
                    }
                    button.addActionListener(e -> {
                        selectedDate = date;
                        dialog.dispose();
                        refreshAll();
                    });
                }
                grid.add(button);
            }
            grid.revalidate();
            grid.repaint();
            dialog.pack();
        };

        JButton previous = new JButton("<");
        previous.addActionListener(e -> {
            if (shown[0].isAfter(YearMonth.now())) {
                shown[0] = shown[0].minusMonths(1);
                refresh[0].run();
            }
        });
        JButton next = new JButton(">");
        next.addActionListener(e -> {
            shown[0] = shown[0].plusMonths(1);
            refresh[0].run();
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(8, 8, 4, 8));
        top.add(previous, BorderLayout.WEST);
        top.add(monthLabel, BorderLayout.CENTER);
        top.add(next, BorderLayout.EAST);

        grid.setBorder(new EmptyBorder(4, 8, 8, 8));
        dialog.setLayout(new BorderLayout());
        dialog.add(top, BorderLayout.NORTH);
        dialog.add(grid, BorderLayout.CENTER);
        refresh[0].run();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void pickTime() {
        JComboBox<String> startBox = new JComboBox<>();
        JComboBox<String> endBox = new JComboBox<>();
        for (int i = 0; i < 33; i++) { // 7:00 AM to 11:00 PM, every 30 minutes
            String time = LocalTime.of(7, 0).plusMinutes(30L * i).format(TIME_FORMAT);
            startBox.addItem(time);
            endBox.addItem(time);
        }
        startBox.setSelectedItem(startTime == null ? "10:00 AM" : startTime);
        endBox.setSelectedItem(endTime == null ? "1:00 PM" : endTime);

        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 4));
        panel.add(new JLabel("Start time"));
        panel.add(startBox);
        panel.add(new JLabel("End time"));
        panel.add(endBox);

        int result = JOptionPane.showConfirmDialog(this, panel, "Select event time",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        if (endBox.getSelectedIndex() <= startBox.getSelectedIndex()) {
            warn("The end time must be later than the start time.");
            return;
        }
        startTime = (String) startBox.getSelectedItem();
        endTime = (String) endBox.getSelectedItem();
        refreshAll();
    }

    // =====================================================
    // Buttons
    // =====================================================
    private void submit() {
        int attendees = (Integer) attendeeSpinner.getValue();
        int vips = (Integer) vipSpinner.getValue();

        if (firstNameField.getText().trim().isEmpty() || lastNameField.getText().trim().isEmpty()) {
            warn("Please enter the client's first and last name.");
        } else if (phoneField.getText().trim().isEmpty()) {
            warn("Please enter a phone number.");
        } else if (addressArea.getText().trim().isEmpty()) {
            warn("Please enter an address.");
        } else if (reservationBox.getSelectedIndex() == 0) {
            warn("Please select a reservation type.");
        } else if (eventType().isEmpty() || eventType().equals("Select an option") || eventType().equals("Others")) {
            warn("Please select an event type, or type your own if you chose Others.");
        } else if (attendees + vips <= 0) {
            warn("Please enter the number of basic or VIP tickets.");
        } else if (attendees + vips > PACKAGE_PAX[tierBox.getSelectedIndex()]) {
            warn("The " + TIER_NAMES[tierBox.getSelectedIndex()] + " package allows up to "
                    + PACKAGE_PAX[tierBox.getSelectedIndex()] + " pax, but you entered "
                    + (attendees + vips) + " tickets (" + attendees + " basic + " + vips + " VIP).");
        } else if (selectedDate == null) {
            warn("Please select the event date.");
        } else if (startTime == null) {
            warn("Please select the event time.");
        } else if (selectedDate.atTime(LocalTime.parse(startTime, TIME_FORMAT)).isBefore(LocalDateTime.now())) {
            warn("That start time has already passed.");
        } else {
            int tier = tierBox.getSelectedIndex();
            long total = PACKAGE_PRICE[tier] + vips * VIP_PRICE[tier];
            String clientName = (firstNameField.getText().trim() + " " + lastNameField.getText().trim()).trim();

            new PaymentConfirmation(this, clientName, bookingCode, eventType(), TIER_NAMES[tier], total,
                    attendees, vips, selectedDate.format(DATE_FORMAT), startTime + " - " + endTime,
                    phoneField.getText().trim(), addressArea.getText().trim(),
                    (String) reservationBox.getSelectedItem(), selectedDate)
                    .setVisible(true);
            setVisible(false);
        }
    }

    /** The chosen event type, or whatever the client typed after picking Others. */
    private String eventType() {
        Object item = eventTypeBox.getSelectedItem();
        return item == null ? "" : item.toString().trim();
    }

    private void goBack() {
        new MainMenu().setVisible(true);
        dispose();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    // =====================================================
    // Small helpers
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

    private static String vipPriceNote() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < TIER_NAMES.length; i++) {
            if (i > 0) {
                sb.append(" | ");
            }
            sb.append(TIER_NAMES[i]).append(" ").append(peso(VIP_PRICE[i]));
        }
        return sb.toString();
    }

    private static void addLabel(JPanel parent, String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 200, 16);
        label.setFont(font(Font.BOLD, 10));
        label.setForeground(NAVY);
        parent.add(label);
    }

    private static void styleInput(JComponent c) {
        c.setFont(font(Font.PLAIN, 11));
        c.setForeground(DARK);
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(INPUT_LINE, 1, true), new EmptyBorder(0, 8, 0, 8)));
    }

    private static void styleCombo(JComboBox<String> box) {
        box.setFont(font(Font.PLAIN, 11));
        box.setBackground(Color.WHITE);
        box.setForeground(DARK);
    }

    private static void styleSpinner(JSpinner spinner) {
        spinner.setFont(font(Font.PLAIN, 11));
        spinner.setBorder(new LineBorder(INPUT_LINE, 1, true));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField field = ((JSpinner.DefaultEditor) editor).getTextField();
            field.setFont(font(Font.PLAIN, 11));
            field.setBackground(Color.WHITE);
            field.setBorder(new EmptyBorder(0, 6, 0, 0));
        }
    }

    private static JButton iconButton(boolean clock) {
        JButton button = new JButton(new SymbolIcon(clock));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static void applyCellAlignment(JLabel label, int column) {
        if (column == 0) {
            label.setBorder(new EmptyBorder(0, 16, 0, 0));
        } else if (column == 1) {
            label.setHorizontalAlignment(SwingConstants.RIGHT);
            label.setBorder(new EmptyBorder(0, 0, 0, 12));
        } else {
            label.setBorder(new EmptyBorder(0, 12, 0, 0));
        }
    }

    private static void onChange(JTextComponent component, Runnable action) {
        component.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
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

        RoundButton(String text, Color normal, Color hover) {
            super(text);
            this.normal = normal;
            this.hover = hover;
            setFont(font(Font.BOLD, 16));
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
            g2.setColor(hovering ? hover : normal);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Thin rounded scrollbar with no arrow buttons. */
    private static class SlimScrollBarUI extends BasicScrollBarUI {
        private static final Color TRACK = new Color(0xE9E9E9);
        private static final Color THUMB = new Color(0x4B4B4B);

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return emptyButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return emptyButton();
        }

        private JButton emptyButton() {
            JButton button = new JButton();
            Dimension zero = new Dimension(0, 0);
            button.setPreferredSize(zero);
            button.setMinimumSize(zero);
            button.setMaximumSize(zero);
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(TRACK);
            g2.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, bounds.width, bounds.width);
            g2.dispose();
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle bounds) {
            if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(THUMB);
            g2.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, bounds.width, bounds.width);
            g2.dispose();
        }
    }

    /** Small calendar / clock icon for the date and time fields. */
    private static class SymbolIcon implements Icon {
        private final boolean clock;

        SymbolIcon(boolean clock) {
            this.clock = clock;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0x111827));
            g2.setStroke(new BasicStroke(1.4f));
            if (clock) {
                g2.drawOval(x + 1, y + 1, 14, 14);
                g2.drawLine(x + 8, y + 8, x + 8, y + 4);
                g2.drawLine(x + 8, y + 8, x + 11, y + 10);
            } else {
                g2.drawRoundRect(x + 1, y + 3, 14, 12, 3, 3);
                g2.drawLine(x + 1, y + 7, x + 15, y + 7);
                g2.drawLine(x + 5, y + 1, x + 5, y + 4);
                g2.drawLine(x + 11, y + 1, x + 11, y + 4);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientInformation().setVisible(true));
    }
}
