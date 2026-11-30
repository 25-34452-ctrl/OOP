package Main;

import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;

public class FrontDesk extends JFrame {

    // ------- Colors -------
    private static final Color BACKGROUND = new Color(0xF8F9FB);
    private static final Color NAVY = new Color(0x101C4E);
    private static final Color DARK = new Color(0x1E293B);
    private static final Color GRAY = new Color(0x6B7280);
    private static final Color LIGHT_GRAY = new Color(0xC9CED8);
    private static final Color LINE = new Color(0xD9DEE8);
    private static final Color BLUE = new Color(0x2563EB);
    private static final Color PINK = new Color(0xC2457A);   // Unavailable
    private static final Color GREEN = new Color(0x2FA66B);  // Successful event
    private static final Color TEAL = new Color(0x8FE0E0);  // Reserved
    private static final Color FIELD_BG = new Color(0xF3F4F6);

    // ---------- Date states --------
    private enum DateState { AVAILABLE, UNAVAILABLE, SUCCESSFUL, RESERVED }

    private JLabel monthLabel;
    private JLabel selectedDateLabel;
    private JPanel daysPanel;
    private JComboBox<String> startTimeBox;
    private JComboBox<String> endTimeBox;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US);
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US);

    private final Booking booking = new Booking();
    private YearMonth shownMonth = YearMonth.now();
    private LocalDate selectedDate;
    private ClientInformation clientWindow;

    private final Map<LocalDate, DateState> dateStates = new HashMap<>();

    public FrontDesk() {
        setTitle("Ticket Portal - Front Desk");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        loadSampleStates();

        JPanel contentPane = new JPanel();
        contentPane.setBackground(BACKGROUND);
        contentPane.setPreferredSize(new Dimension(1000, 560));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ---------- Header ----------
        JLabel headerLabel = new JLabel("FRONT DESK");
        headerLabel.setBounds(36, 28, 200, 26);
        headerLabel.setFont(new Font("Poppins", Font.BOLD, 16));
        headerLabel.setForeground(DARK);
        contentPane.add(headerLabel);

        JLabel titleLabel = new JLabel("SELECT DATE AND TIME");
        titleLabel.setBounds(200, 72, 600, 34);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 21));
        titleLabel.setForeground(NAVY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Select a schedule, then click Next.");
        subtitleLabel.setBounds(200, 106, 600, 18);
        subtitleLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        subtitleLabel.setForeground(GRAY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(subtitleLabel);

        // -------- Calendar card (left) --------
        RoundedPanel calendarPanel = new RoundedPanel(18, Color.WHITE, LINE);
        calendarPanel.setBounds(142, 150, 336, 300);
        contentPane.add(calendarPanel);

        JButton previousButton = createNavButton("<");
        previousButton.setBounds(16, 16, 40, 24);
        previousButton.addActionListener(e -> changeMonth(-1));
        calendarPanel.add(previousButton);

        JButton nextMonthButton = createNavButton(">");
        nextMonthButton.setBounds(280, 16, 40, 24);
        nextMonthButton.addActionListener(e -> changeMonth(1));
        calendarPanel.add(nextMonthButton);

        monthLabel = new JLabel("");
        monthLabel.setBounds(68, 16, 200, 24);
        monthLabel.setFont(new Font("Poppins", Font.BOLD, 14));
        monthLabel.setForeground(DARK);
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        calendarPanel.add(monthLabel);

        // Day of week header
        JPanel weekPanel = new JPanel(new GridLayout(1, 7));
        weekPanel.setOpaque(false);
        weekPanel.setBounds(14, 56, 308, 20);
        String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thur", "Fri", "Sat"};
        for (String name : dayNames) {
            JLabel l = new JLabel(name, SwingConstants.CENTER);
            l.setFont(new Font("Poppins", Font.PLAIN, 11));
            l.setForeground(GRAY);
            weekPanel.add(l);
        }
        calendarPanel.add(weekPanel);

        // Days grid
        daysPanel = new JPanel(new GridLayout(6, 7, 0, 2));
        daysPanel.setOpaque(false);
        daysPanel.setBounds(14, 84, 308, 204);
        calendarPanel.add(daysPanel);

        // -------- Time card (right) ---------
        RoundedPanel timePanel = new RoundedPanel(18, Color.WHITE, LINE);
        timePanel.setBounds(518, 150, 340, 215);
        contentPane.add(timePanel);

        JLabel timeTitle = new JLabel("Select Event Time");
        timeTitle.setBounds(0, 12, 340, 26);
        timeTitle.setFont(new Font("Poppins", Font.BOLD, 14));
        timeTitle.setForeground(DARK);
        timeTitle.setHorizontalAlignment(SwingConstants.CENTER);
        timePanel.add(timeTitle);

        selectedDateLabel = new JLabel("Selected Date: -");
        selectedDateLabel.setBounds(20, 42, 300, 18);
        selectedDateLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        selectedDateLabel.setForeground(DARK);
        timePanel.add(selectedDateLabel);

        JLabel startLabel = new JLabel("Start Time");
        startLabel.setBounds(20, 68, 200, 16);
        startLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        startLabel.setForeground(DARK);
        timePanel.add(startLabel);

        startTimeBox = createTimeBox();
        timePanel.add(createTimeField(startTimeBox, 86));

        JLabel endLabel = new JLabel("End Time");
        endLabel.setBounds(20, 128, 200, 16);
        endLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        endLabel.setForeground(DARK);
        timePanel.add(endLabel);

        endTimeBox = createTimeBox();
        timePanel.add(createTimeField(endTimeBox, 146));

        JLabel hintLabel = new JLabel("Select start and end time for your event.");
        hintLabel.setBounds(20, 190, 300, 16);
        hintLabel.setFont(new Font("Poppins", Font.PLAIN, 9));
        hintLabel.setForeground(GRAY);
        timePanel.add(hintLabel);

        startTimeBox.setSelectedItem("10:00 AM");
        endTimeBox.setSelectedItem("1:00 PM");
        startTimeBox.addActionListener(e -> keepEndAfterStart());

        // -------- Legend card ---------
        RoundedPanel legendPanel = new RoundedPanel(14, BACKGROUND, LINE);
        legendPanel.setBounds(518, 376, 340, 74);
        contentPane.add(legendPanel);
        addLegend(legendPanel, "Unavailable Date", PINK, 18, 12);
        addLegend(legendPanel, "Successful Event", GREEN, 18, 42);
        addLegend(legendPanel, "Selected Date", BLUE, 180, 12);
        addLegend(legendPanel, "Reserved Date", TEAL, 180, 42);

        // --------- Back/Next -----------
        JButton backButton = new JButton("BACK");
        backButton.setBounds(36, 490, 100, 38);
        backButton.setFont(new Font("Poppins", Font.BOLD, 12));
        backButton.setForeground(DARK);
        backButton.setBackground(Color.WHITE);
        backButton.setBorder(BorderFactory.createLineBorder(LINE));
        backButton.setFocusPainted(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> {
            new StaffLogin().setVisible(true);
            dispose();
        });
        contentPane.add(backButton);

        JButton nextButton = new JButton("NEXT");
        nextButton.setBounds(864, 490, 100, 38);
        nextButton.setFont(new Font("Poppins", Font.BOLD, 12));
        nextButton.setForeground(Color.WHITE);
        nextButton.setBackground(BLUE);
        nextButton.setBorder(BorderFactory.createEmptyBorder());
        nextButton.setFocusPainted(false);
        nextButton.setOpaque(true);
        nextButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextButton.addActionListener(e -> goNext());
        contentPane.add(nextButton);

        // Default selection: today if it is available
        LocalDate today = LocalDate.now();
        if (isSelectable(today)) {
            selectedDate = today;
        }
        refreshCalendar();

        pack();
        setLocationRelativeTo(null);
    }

    // ------------- Logic -------------
    private void loadSampleStates() {
        YearMonth ym = YearMonth.now();
        dateStates.put(ym.atDay(1), DateState.UNAVAILABLE);
        dateStates.put(ym.atDay(2), DateState.UNAVAILABLE);
        dateStates.put(ym.atDay(22), DateState.SUCCESSFUL);
        dateStates.put(ym.atDay(25), DateState.RESERVED);
    }

    private DateState stateOf(LocalDate d) {
        return dateStates.getOrDefault(d, DateState.AVAILABLE);
    }

    private boolean isSelectable(LocalDate d) {
        return !d.isBefore(LocalDate.now()) && stateOf(d) == DateState.AVAILABLE;
    }

    private void changeMonth(int amount) {
        shownMonth = shownMonth.plusMonths(amount);
        refreshCalendar();
    }

    private void refreshCalendar() {
        monthLabel.setText(shownMonth.format(MONTH_FORMAT));
        selectedDateLabel.setText("Selected Date: "
                + (selectedDate == null ? "-" : selectedDate.format(DATE_FORMAT)));

        daysPanel.removeAll();

        int offset = shownMonth.atDay(1).getDayOfWeek().getValue() % 7; // Sunday = 0
        for (int i = 0; i < offset; i++) {
            daysPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= shownMonth.lengthOfMonth(); day++) {
            LocalDate date = shownMonth.atDay(day);
            daysPanel.add(createDayButton(date));
        }

        int filled = offset + shownMonth.lengthOfMonth();
        for (int i = filled; i < 42; i++) {
            daysPanel.add(new JLabel(""));
        }

        daysPanel.revalidate();
        daysPanel.repaint();
    }

    private JButton createDayButton(LocalDate date) {
        DateState state = stateOf(date);
        boolean past = date.isBefore(LocalDate.now());
        boolean selected = date.equals(selectedDate);

        Color fill = null;
        Color text = DARK;

        if (selected) {
            fill = BLUE;
            text = Color.WHITE;
        } else if (state == DateState.UNAVAILABLE) {
            fill = PINK;
            text = Color.WHITE;
        } else if (state == DateState.SUCCESSFUL) {
            fill = GREEN;
            text = Color.WHITE;
        } else if (state == DateState.RESERVED) {
            fill = TEAL;
            text = DARK;
        } else if (past) {
            text = LIGHT_GRAY;
        }

        DayButton button = new DayButton(String.valueOf(date.getDayOfMonth()), fill, text);

        if (isSelectable(date)) {
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.addActionListener(e -> {
                selectedDate = date;
                refreshCalendar();
            });
        } else {
            button.setEnabled(false);
        }
        return button;
    }

    private void keepEndAfterStart() {
        int s = startTimeBox.getSelectedIndex();
        int e = endTimeBox.getSelectedIndex();
        if (e <= s && s + 1 < endTimeBox.getItemCount()) {
            endTimeBox.setSelectedIndex(s + 1);
        }
    }

    private void goNext() {
        if (selectedDate == null) {
            JOptionPane.showMessageDialog(this, "Please select an available date.",
                    "No date selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalTime start = LocalTime.parse(((String) startTimeBox.getSelectedItem()).toUpperCase(Locale.US),
                TIME_FORMAT.withLocale(Locale.US));
        LocalTime end = LocalTime.parse(((String) endTimeBox.getSelectedItem()).toUpperCase(Locale.US),
                TIME_FORMAT.withLocale(Locale.US));
        if (!end.isAfter(start)) {
            JOptionPane.showMessageDialog(this, "End time must be after start time.",
                    "Invalid time", JOptionPane.WARNING_MESSAGE);
            return;
        }

        booking.setDate(selectedDate);
        booking.setStartTime(start);
        booking.setEndTime(end);

        StaffLogin staffWindow = new StaffLogin();
        staffWindow.setVisible(true);
        dispose();
        
        clientWindow = new ClientInformation(booking, this);
        clientWindow.setVisible(true);
        setVisible(true);
    }

    // ----------------- UI helpers ---------------
    private JButton createNavButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Poppins", Font.PLAIN, 13));
        b.setForeground(GRAY);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JComboBox<String> createTimeBox() {
        JComboBox<String> box = new JComboBox<>();
        for (int h = 6; h <= 23; h++) {
            for (int m = 0; m < 60; m += 30) {
                box.addItem(LocalTime.of(h, m).format(TIME_FORMAT));
            }
        }
        box.setFont(new Font("Poppins", Font.PLAIN, 15));
        box.setForeground(DARK);
        box.setBackground(FIELD_BG);
        box.setBorder(BorderFactory.createEmptyBorder());
        box.setMaximumRowCount(8);
        box.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton("v");
                arrow.setFont(new Font("Poppins", Font.PLAIN, 12));
                arrow.setForeground(GRAY);
                arrow.setBackground(new Color(0xE5E7EB));
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setFocusPainted(false);
                return arrow;
            }
        });
        return box;
    }

    private JPanel createTimeField(JComboBox<String> box, int y) {
        RoundedPanel field = new RoundedPanel(10, FIELD_BG, LINE);
        field.setBounds(20, y, 300, 38);

        JLabel clock = new JLabel(new ClockIcon(18));
        clock.setBounds(10, 10, 20, 20);
        field.add(clock);

        box.setBounds(38, 2, 260, 34);
        field.add(box);
        return field;
    }

    private void addLegend(JPanel parent, String text, Color color, int x, int y) {
        JLabel dot = new JLabel(new DotIcon(color, 18));
        dot.setBounds(x, y, 20, 20);
        parent.add(dot);

        JLabel label = new JLabel(text);
        label.setBounds(x + 28, y, 130, 20);
        label.setFont(new Font("Poppins", Font.PLAIN, 10));
        label.setForeground(GRAY);
        parent.add(label);
    }

    // ----------------- Custom components ----------------
    private static class RoundedPanel extends JPanel {
        private final int arc;
        private final Color fill;
        private final Color border;

        RoundedPanel(int arc, Color fill, Color border) {
            this.arc = arc;
            this.fill = fill;
            this.border = border;
            setOpaque(false);
            setLayout(null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Circular day button */
    private static class DayButton extends JButton {
        private final Color fill;
        private final Color textColor;

        DayButton(String text, Color fill, Color textColor) {
            super(text);
            this.fill = fill;
            this.textColor = textColor;
            setFont(new Font("Poppins", Font.PLAIN, 13));
            setBorder(BorderFactory.createEmptyBorder());
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 2;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            if (fill != null) {
                g2.setColor(fill);
                g2.fillOval(x, y, size, size);
            }

            g2.setFont(getFont());
            g2.setColor(textColor);
            FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(getText())) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }
    }

    private static class DotIcon implements Icon {
        private final Color color;
        private final int size;

        DotIcon(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, size, size);
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }

    /** Simple clock outline icon*/
    private static class ClockIcon implements Icon {
        private final int size;

        ClockIcon(int size) { this.size = size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(1.4f));
            g2.setColor(GRAY);
            g2.drawOval(x + 1, y + 1, size - 2, size - 2);
            int cx = x + size / 2;
            int cy = y + size / 2;
            g2.drawLine(cx, cy, cx, y + 4);
            g2.drawLine(cx, cy, x + size - 5, cy);
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrontDesk().setVisible(true));
    }
}