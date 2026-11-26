package Main;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;

public class FrontDesk extends JFrame {

    private static final Color BACKGROUND = new Color(0xF8F9FB);
    private static final Color NAVY = new Color(0x101C4E);
    private static final Color DARK = new Color(0x1E293B);
    private static final Color GRAY = new Color(0x6B7280);
    private static final Color LINE = new Color(0xD9DEE8);
    private static final Color BLUE = new Color(0x2563EB);

    private JLabel monthLabel;
    private JLabel selectedDateLabel;
    private JPanel daysPanel;
    private JComboBox<String> startTimeBox;
    private JComboBox<String> endTimeBox;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US);

    private final Booking booking = new Booking();
    private YearMonth shownMonth = YearMonth.now();
    private LocalDate selectedDate;
    private ClientInformation clientWindow;

    public FrontDesk() {
        setTitle("Ticket Portal - Front Desk");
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

        JPanel calendarPanel = new JPanel();
        calendarPanel.setBounds(166, 169, 336, 280);
        calendarPanel.setBackground(Color.WHITE);
        calendarPanel.setBorder(BorderFactory.createLineBorder(LINE, 1, true));
        calendarPanel.setLayout(null);
        contentPane.add(calendarPanel);

        JButton previousButton = new JButton("<");
        previousButton.setBounds(16, 16, 40, 24);
        previousButton.setFont(new Font("Poppins", Font.PLAIN, 13));
        previousButton.setForeground(GRAY);
        previousButton.setBorder(BorderFactory.createEmptyBorder());
        previousButton.setContentAreaFilled(false);
        previousButton.setFocusPainted(false);
        previousButton.addActionListener(e -> changeMonth(-1));
        calendarPanel.add(previousButton);

        JButton nextMonthButton = new JButton(">");
        nextMonthButton.setBounds(280, 16, 40, 24);
        nextMonthButton.setFont(new Font("Poppins", Font.PLAIN, 13));
        nextMonthButton.setForeground(GRAY);
        nextMonthButton.setBorder(BorderFactory.createEmptyBorder());
        nextMonthButton.setContentAreaFilled(false);
        nextMonthButton.setFocusPainted(false);
        nextMonthButton.addActionListener(e -> changeMonth(1));
        calendarPanel.add(nextMonthButton);

        monthLabel = new JLabel("");
        monthLabel.setBounds(68, 16, 200, 24);
        monthLabel.setFont(new Font("Poppins", Font.BOLD, 14));
        monthLabel.setForeground(DARK);
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        calendarPanel.add(monthLabel);

        JLabel sunLabel = new JLabel("Sun");
        sunLabel.setBounds(14, 56, 44, 20);
        sunLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        sunLabel.setForeground(GRAY);
        sunLabel.setHorizontalAlignment(SwingConstants.CENTER);
        calendarPanel.add(sunLabel);

        JLabel monLabel = new JLabel("Mon");
        monLabel.setBounds(58, 56, 44, 20);
        monLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        monLabel.setForeground(GRAY);
        monLabel.setHorizontalAlignment(SwingConstants.CENTER);
        calendarPanel.add(monLabel);

        JLabel tueLabel = new JLabel("Tue");
        tueLabel.setBounds(102, 56, 44, 20);
        tueLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        tueLabel.setForeground(GRAY);
        tueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        calendarPanel.add(tueLabel);

        JLabel wedLabel = new JLabel("Wed");
        wedLabel.setBounds(146, 56, 44, 20);
        wedLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        wedLabel.setForeground(GRAY);
        wedLabel.setHorizontalAlignment(SwingConstants.CENTER);
        calendarPanel.add(wedLabel);

        JLabel thuLabel = new JLabel("Thu");
        thuLabel.setBounds(190, 56, 44, 20);
        thuLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        thuLabel.setForeground(GRAY);
        thuLabel.setHorizontalAlignment(SwingConstants.CENTER);
        calendarPanel.add(thuLabel);

        JLabel friLabel = new JLabel("Fri");
        friLabel.setBounds(234, 56, 44, 20);
        friLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        friLabel.setForeground(GRAY);
        friLabel.setHorizontalAlignment(SwingConstants.CENTER);
        calendarPanel.add(friLabel);

        JLabel satLabel = new JLabel("Sat");
        satLabel.setBounds(278, 56, 44, 20);
        satLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        satLabel.setForeground(GRAY);
        satLabel.setHorizontalAlignment(SwingConstants.CENTER);
        calendarPanel.add(satLabel);

        daysPanel = new JPanel();
        daysPanel.setOpaque(false);
        daysPanel.setBounds(14, 82, 308, 192);
        daysPanel.setLayout(new GridLayout(6, 7));
        calendarPanel.add(daysPanel);

        JPanel timePanel = new JPanel();
        timePanel.setBounds(524, 169, 302, 205);
        timePanel.setBackground(Color.WHITE);
        timePanel.setBorder(BorderFactory.createLineBorder(LINE, 1, true));
        timePanel.setLayout(null);
        contentPane.add(timePanel);

        JLabel timeTitleLabel = new JLabel("Select Event Time");
        timeTitleLabel.setBounds(0, 7, 302, 24);
        timeTitleLabel.setFont(new Font("Poppins", Font.BOLD, 14));
        timeTitleLabel.setForeground(DARK);
        timeTitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        timePanel.add(timeTitleLabel);

        selectedDateLabel = new JLabel("");
        selectedDateLabel.setBounds(30, 32, 260, 20);
        selectedDateLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        selectedDateLabel.setForeground(DARK);
        timePanel.add(selectedDateLabel);

        JLabel startLabel = new JLabel("Start Time");
        startLabel.setBounds(30, 58, 200, 14);
        startLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        startLabel.setForeground(DARK);
        timePanel.add(startLabel);

        startTimeBox = new JComboBox<>();
        startTimeBox.setBounds(30, 74, 254, 34);
        startTimeBox.setFont(new Font("Poppins", Font.PLAIN, 11));
        startTimeBox.setBackground(Color.WHITE);
        timePanel.add(startTimeBox);

        JLabel endLabel = new JLabel("End Time");
        endLabel.setBounds(30, 119, 200, 14);
        endLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        endLabel.setForeground(DARK);
        timePanel.add(endLabel);

        endTimeBox = new JComboBox<>();
        endTimeBox.setBounds(30, 135, 254, 34);
        endTimeBox.setFont(new Font("Poppins", Font.PLAIN, 11));
        endTimeBox.setBackground(Color.WHITE);
        timePanel.add(endTimeBox);

        JLabel hintLabel = new JLabel("Select start and end time for your event.");
        hintLabel.setBounds(30, 177, 260, 18);
        hintLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        hintLabel.setForeground(GRAY);
        timePanel.add(hintLabel);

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
        backButton.addActionListener(e -> goBackToStaffOptions());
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
        nextButton.addActionListener(e -> submitSchedule());
        contentPane.add(nextButton);

        fillTimes();
        refreshCalendar();

        pack();
        setLocationRelativeTo(null);
    }

    private void fillTimes() {
        for (int i = 0; i < 33; i++) { // 7:00 AM to 11:00 PM, every 30 minutes
            String time = LocalTime.of(7, 0).plusMinutes(30L * i).format(TIME_FORMAT);
            startTimeBox.addItem(time);
            endTimeBox.addItem(time);
        }
        startTimeBox.setSelectedItem("10:00 AM");
        endTimeBox.setSelectedItem("1:00 PM");
    }

    private void changeMonth(int step) {
        YearMonth target = shownMonth.plusMonths(step);
        if (!target.isBefore(YearMonth.now())) {
            shownMonth = target;
            refreshCalendar();
        }
    }

    private void refreshCalendar() {
        monthLabel.setText(shownMonth.format(MONTH_FORMAT));
        daysPanel.removeAll();
        int blanks = shownMonth.atDay(1).getDayOfWeek().getValue() % 7; // Sunday first
        for (int cell = 0; cell < 42; cell++) {
            int day = cell - blanks + 1;
            if (day < 1 || day > shownMonth.lengthOfMonth()) {
                daysPanel.add(new JLabel());
                continue;
            }
            LocalDate date = shownMonth.atDay(day);
            boolean past = date.isBefore(LocalDate.now());
            boolean selected = date.equals(selectedDate);

            DayButton button = new DayButton(String.valueOf(day), selected ? BLUE : null);
            button.setForeground(selected ? Color.WHITE
                    : past ? new Color(0xC7CBD1) : DARK);
            button.setFont(new Font("Poppins", Font.PLAIN, 12));
            if (!past) {
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                button.addActionListener(e -> {
                    selectedDate = date;
                    refreshCalendar();
                });
            }
            daysPanel.add(button);
        }
        selectedDateLabel.setText("Selected Date: "
                + (selectedDate == null ? "none" : selectedDate.format(Booking.DATE_FORMAT)));
        daysPanel.revalidate();
        daysPanel.repaint();
    }

    private void submitSchedule() {
        if (selectedDate == null || selectedDate.isBefore(LocalDate.now())) {
            warn("Please select a date.");
        } else if (endTimeBox.getSelectedIndex() <= startTimeBox.getSelectedIndex()) {
            warn("The end time must be later than the start time.");
        } else if (selectedDate.atTime(LocalTime.parse(
                (String) startTimeBox.getSelectedItem(), TIME_FORMAT)).isBefore(LocalDateTime.now())) {
            warn("That start time has already passed.");
        } else {
            booking.date = selectedDate;
            booking.startTime = (String) startTimeBox.getSelectedItem();
            booking.endTime = (String) endTimeBox.getSelectedItem();
            if (clientWindow == null) {
                clientWindow = new ClientInformation();
            }
            setVisible(false);
            clientWindow.open(this, booking);
        }
    }

    private void goBackToStaffOptions() {
        new StaffLoginOption().setVisible(true);
        dispose();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    /** A calendar day. The selected day gets a colored circle. */
    private static class DayButton extends JButton {
        private final Color circle;

        DayButton(String text, Color circle) {
            super(text);
            this.circle = circle;
            setMargin(new Insets(0, 0, 0, 0));
            setBorderPainted(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (circle != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(circle);
                int size = Math.min(getWidth(), getHeight()) - 3;
                g2.fillOval((getWidth() - size) / 2, (getHeight() - size) / 2, size, size);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrontDesk().setVisible(true));
    }
}
