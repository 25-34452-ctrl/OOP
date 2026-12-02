package Main;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class Admin extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    private static final String FONT_FAMILY = pickFont();
    private static final Color RED = new Color(0xD9706F);
    private static final Color GREEN = new Color(0x3CC45A);
    private static final Color CYAN = new Color(0x6ADCF5);
    private static final Color BLUE = new Color(0x2A5BD7);
    private static final Color GRAY_TEXT = new Color(0xB5B9C0);
    private static final Color DARK_TEXT = new Color(0x1F2937);
    private static final Color PAGE_BG = new Color(0xF5F6F8);
    private static final Color CARD_BORDER = new Color(0xE2E5EA);
    private static final Color TEAL = new Color(0x138A72);
    private static final Color NAV_ACTIVE_MANAGE = new Color(0x0E6E80);
    private static final Color NAV_IDLE = new Color(0x1B3A52);

    private static final LocalDate DEMO_TODAY = LocalDate.of(2026, 11, 24);

    private static String pickFont() {
        String[] installed = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        Set<String> available = new HashSet<>(Arrays.asList(installed));

        String[] wanted = {"Poppins", "Segoe UI", "Helvetica Neue", "Arial"};
        for (String name : wanted) {
            if (available.contains(name)) {
                return name;
            }
        }
        return Font.SANS_SERIF;
    }

    private static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }
    
    enum Status { COMPLETED, ACTIVE, INCOMING, UNAVAILABLE }

    static class Booking {
        String id, name, phone, address, eventType, reservationType, time, payment;
        int attendees, vip, checkedIn;

        Booking(String id, String name, String phone, String address, String eventType,
                String reservationType, String time, String payment,
                int attendees, int vip, int checkedIn) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.address = address;
            this.eventType = eventType;
            this.reservationType = reservationType;
            this.time = time;
            this.payment = payment;
            this.attendees = attendees;
            this.vip = vip;
            this.checkedIn = checkedIn;
        }

        int totalPasses() {
            return attendees + vip;
        }
    }

    private final Map<LocalDate, Status> statuses = new HashMap<>();
    private final Map<LocalDate, Booking> bookings = new HashMap<>();

    private void seedData() {
        LocalDate d1 = LocalDate.of(2026, 11, 1);
        LocalDate d2 = LocalDate.of(2026, 11, 2);
        LocalDate d22 = LocalDate.of(2026, 11, 22);
        LocalDate d25 = LocalDate.of(2026, 11, 25);
        LocalDate d28 = LocalDate.of(2026, 11, 28);

        bookings.put(d1, new Booking("CL-2026-001", "Juan Dela Cruz", "0918 555 0101",
                "12 Mabini St, Makati City", "Wedding Reception", "Exclusive",
                "11:00 AM - 11:00 PM", "BANK TRANSFER - 62,000 PAID", 110, 10, 120));
        bookings.put(d2, new Booking("CL-2026-004", "Ana Villanueva", "0927 555 0142",
                "88 Katipunan Ave, Quezon City", "Debut", "Shared",
                "2:00 PM - 10:00 PM", "GCASH - 28,000 PAID", 60, 5, 65));
        bookings.put(d22, new Booking("CL-2026-014", "Maria Santos", "0917 1234 4567",
                "24 Rizal St, Quezon City", "Corporate Party", "Exclusive",
                "10:00 AM - 10:00 PM", "GCASH - 47,500 PAID", 80, 10, 64));
        bookings.put(d25, new Booking("CL-2026-018", "Pedro Reyes", "0999 555 0188",
                "5 Bonifacio Dr, Taguig City", "Birthday Party", "Shared",
                "1:00 PM - 9:00 PM", "CASH - 15,000 DOWNPAYMENT", 40, 5, 0));
        bookings.put(d28, new Booking("CL-2026-021", "Liza Ramos", "0905 555 0166",
                "31 Aguinaldo Hwy, Cavite", "Christening", "Exclusive",
                "9:00 AM - 3:00 PM", "GCASH - 22,000 PAID", 70, 4, 0));

        statuses.put(d1, Status.COMPLETED);
        statuses.put(d2, Status.COMPLETED);
        statuses.put(d22, Status.ACTIVE);
        statuses.put(d25, Status.INCOMING);
        statuses.put(d28, Status.INCOMING);
    }

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    private JButton backButton;
    private NavButton reportsNav;
    private NavButton manageNav;

    private CalendarPanel reportsCal;
    private JTextField searchField;
    private JButton searchBtn;
    private JButton attendeeBtn;
    private JPanel detailsBody;
    private JLabel detailsTitle;
    private BadgeLabel detailsBadge;

    private CalendarPanel manageCal;
    private JLabel selectedDateLabel;
    private ActionButton btnUnavailable;
    private ActionButton btnDone;
    private ActionButton btnRemove;

    private Runnable onBack;

    public Admin() {
        super("Admin Dashboard");
        seedData();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 580);
        setMinimumSize(new Dimension(820, 540));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);

        content.setBackground(PAGE_BG);
        content.add(buildReportsPage(), "reports");
        content.add(buildManagePage(), "manage");
        root.add(content, BorderLayout.CENTER);

        setContentPane(root);
        showPage("manage");
        refreshAll();
    }

    /** Called when "Back to Staff Login" is clicked. Defaults to closing this window. */
    public void setOnBack(Runnable r) {
        this.onBack = r;
    }

    // ---------- buttons ----------
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        if (src == backButton) {
            goBack();
        } else if (src == manageNav) {
            showPage("manage");
        } else if (src == reportsNav) {
            showPage("reports");
        } else if (src == searchBtn || src == searchField) {
            doSearch();
        } else if (src == attendeeBtn) {
            openAttendeeList();
        } else if (src == btnUnavailable) {
            setDateUnavailable();
        } else if (src == btnDone) {
            setEventDone();
        } else if (src == btnRemove) {
            removeSchedule();
        }
    }

    private void goBack() {
        if (onBack == null) {
            dispose();
        } else {
            onBack.run();
        }
    }

    private void openAttendeeList() {
        AttendeeList AL = new AttendeeList();
        dispose();
        AL.setLocationRelativeTo(null);
        AL.setVisible(true);
    }

    private void showPage(String name) {
        cards.show(content, name);
        reportsNav.setActive("reports".equals(name), TEAL);
        manageNav.setActive("manage".equals(name), NAV_ACTIVE_MANAGE);
    }

    // tinatawag ng calendar kapag may pinindot na petsa
    private void dateSelected(CalendarPanel cal, LocalDate d) {
        if (cal == reportsCal) {
            showDetails(d);
        } else if (cal == manageCal) {
            updateManageState();
        }
    }

    // ---------- sidebar ----------
    private JPanel buildSidebar() {
        GradientPanel side = new GradientPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(215, 0));
        side.setBorder(new EmptyBorder(22, 22, 22, 22));

        // button pero mukhang text lang
        backButton = new JButton("\u2190  Back to Staff Login");
        backButton.setForeground(Color.WHITE);
        backButton.setFont(font(Font.PLAIN, 12));
        backButton.setContentAreaFilled(false);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);
        backButton.setBorder(new EmptyBorder(0, 0, 0, 0));
        backButton.setHorizontalAlignment(SwingConstants.LEFT);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.addActionListener(this);

        JLabel title = new JLabel("<html>Admin<br>Dashboard</html>");
        title.setForeground(Color.WHITE);
        title.setFont(font(Font.BOLD, 26));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("<html>Manage your reservation<br>system efficiently</html>");
        sub.setForeground(new Color(0xD5E3EA));
        sub.setFont(font(Font.PLAIN, 12));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        manageNav = new NavButton("Manage Schedules", "\u25A6");
        reportsNav = new NavButton("View Reports", "\u25A4");
        manageNav.addActionListener(this);
        reportsNav.addActionListener(this);

        side.add(backButton);
        side.add(Box.createVerticalStrut(70));
        side.add(title);
        side.add(Box.createVerticalStrut(6));
        side.add(sub);
        side.add(Box.createVerticalStrut(30));
        side.add(manageNav);
        side.add(Box.createVerticalStrut(10));
        side.add(reportsNav);
        side.add(Box.createVerticalGlue());
        return side;
    }

    // ---------- reports page ----------
    private JPanel buildReportsPage() {
        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(PAGE_BG);
        page.setBorder(new EmptyBorder(26, 40, 20, 40));

        JLabel reportsTitle = new JLabel("REPORTS");
        styleHeading(reportsTitle);
        JLabel reportsSubtitle = new JLabel("Select a schedule to view events and attendance");
        styleSubheading(reportsSubtitle);
        page.add(reportsTitle);
        page.add(reportsSubtitle);
        page.add(Box.createVerticalStrut(22));

        // search row
        JPanel search = new JPanel(new BorderLayout(12, 0));
        search.setOpaque(false);
        search.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel searchLabel = new JLabel("Client Name or Booking ID");
        searchLabel.setFont(font(Font.BOLD, 12));
        searchLabel.setForeground(DARK_TEXT);

        searchField = new JTextField();
        searchField.setFont(font(Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER), new EmptyBorder(4, 10, 4, 10)));
        searchField.addActionListener(this);

        searchBtn = new JButton("SEARCH");
        styleOutlineButton(searchBtn);
        searchBtn.addActionListener(this);

        search.add(searchLabel, BorderLayout.WEST);
        search.add(searchField, BorderLayout.CENTER);
        search.add(searchBtn, BorderLayout.EAST);
        page.add(search);
        page.add(Box.createVerticalStrut(18));

        // calendar sa kaliwa, details sa kanan
        JPanel body = new JPanel(new GridLayout(1, 2, 20, 0));
        body.setOpaque(false);

        JPanel calWrap = new JPanel();
        calWrap.setOpaque(false);
        calWrap.setLayout(new BoxLayout(calWrap, BoxLayout.Y_AXIS));

        reportsCal = new CalendarPanel(YearMonth.of(2026, 11), GREEN);
        reportsCal.selectSilently(LocalDate.of(2026, 11, 22));
        calWrap.add(reportsCal);
        calWrap.add(Box.createVerticalStrut(8));
        calWrap.add(buildLegend());

        body.add(calWrap);
        body.add(buildDetailsCard());
        page.add(body);
        return page;
    }

    private JPanel buildLegend() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        p.setOpaque(false);
        p.add(legendItem(RED, "Completed"));
        p.add(legendSep());
        p.add(legendItem(GREEN, "Selected"));
        p.add(legendSep());
        p.add(legendItem(CYAN, "Incoming"));
        return p;
    }

    private JLabel legendSep() {
        JLabel l = new JLabel("|");
        l.setFont(font(Font.PLAIN, 10));
        l.setForeground(GRAY_TEXT);
        return l;
    }

    private JPanel legendItem(Color color, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);

        DotIcon dot = new DotIcon(color);

        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 10));
        l.setForeground(new Color(0x6B7280));

        p.add(dot);
        p.add(l);
        return p;
    }

    private RoundedPanel buildDetailsCard() {
        RoundedPanel card = new RoundedPanel(14, Color.WHITE, CARD_BORDER);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        // taas: title at badge
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(0, 0, 6, 0));

        detailsTitle = new JLabel("Booking Details");
        detailsTitle.setFont(font(Font.BOLD, 13));
        detailsTitle.setForeground(DARK_TEXT);

        detailsBadge = new BadgeLabel("Confirmed");
        detailsBadge.setFont(font(Font.PLAIN, 9));
        detailsBadge.setForeground(new Color(0x1E8C4E));
        detailsBadge.setBorder(new EmptyBorder(2, 8, 2, 8));

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(detailsBadge);

        top.add(detailsTitle, BorderLayout.WEST);
        top.add(badgeWrap, BorderLayout.EAST);

        // gitna: details (nagbabago sa showDetails)
        detailsBody = new JPanel();
        detailsBody.setOpaque(false);
        detailsBody.setLayout(new BoxLayout(detailsBody, BoxLayout.Y_AXIS));

        // baba: button papunta sa attendee list
        attendeeBtn = new JButton("VIEW ATTENDEE LIST");
        attendeeBtn.setFont(font(Font.BOLD, 11));
        attendeeBtn.setForeground(Color.WHITE);
        attendeeBtn.setBackground(TEAL);
        attendeeBtn.setOpaque(true);
        attendeeBtn.setBorderPainted(false);
        attendeeBtn.setFocusPainted(false);
        attendeeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        attendeeBtn.setPreferredSize(new Dimension(100, 30));
        attendeeBtn.addActionListener(this);

        card.add(top, BorderLayout.NORTH);
        card.add(detailsBody, BorderLayout.CENTER);
        card.add(attendeeBtn, BorderLayout.SOUTH);
        return card;
    }

    // ipakita ang booking details ng napiling petsa
    private void showDetails(LocalDate date) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
        detailsTitle.setText("Booking Details - " + date.format(f));
        detailsBody.removeAll();

        Booking b = bookings.get(date);
        Status st = statuses.get(date);

        if (b == null) {
            detailsBadge.setVisible(false);

            JLabel none = new JLabel("No booking on this date.");
            none.setFont(font(Font.PLAIN, 12));
            none.setForeground(new Color(0x6B7280));
            none.setBorder(new EmptyBorder(20, 0, 0, 0));
            detailsBody.add(none);
        } else {
            detailsBadge.setVisible(true);
            if (st == Status.COMPLETED) {
                detailsBadge.setText("Completed");
            } else {
                detailsBadge.setText("Confirmed");
            }

            detailsBody.add(section("CLIENT & EVENT"));
            detailsBody.add(row("Client ID:", b.id));
            detailsBody.add(row("Name:", b.name));
            detailsBody.add(row("Phone:", b.phone));
            detailsBody.add(row("Address:", b.address));
            detailsBody.add(row("Event Type:", b.eventType));
            detailsBody.add(row("Reservation Type:", b.reservationType));
            detailsBody.add(row("Time:", b.time));
            detailsBody.add(Box.createVerticalStrut(6));

            detailsBody.add(section("PASSES & PAYMENT"));
            detailsBody.add(row("Passes:", b.attendees + " Attendee, " + b.vip + " VIP"));
            detailsBody.add(row("Payment:", b.payment));
            detailsBody.add(Box.createVerticalStrut(6));

            detailsBody.add(section("ATTENDANCE LOGS"));
            detailsBody.add(row("Checked-In:", b.checkedIn + " / " + b.totalPasses()));
            detailsBody.add(row("Not Yet Checked-In:", String.valueOf(Math.max(0, b.totalPasses() - b.checkedIn))));
        }

        detailsBody.revalidate();
        detailsBody.repaint();
    }

    // maliit na heading na may linya sa taas
    private JComponent section(String text) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JSeparator line = new JSeparator();
        line.setForeground(CARD_BORDER);

        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 10));
        l.setForeground(DARK_TEXT);
        l.setBorder(new EmptyBorder(4, 0, 2, 0));

        p.add(line, BorderLayout.NORTH);
        p.add(l, BorderLayout.CENTER);
        return p;
    }

    // isang linya ng "Key: Value"
    private JComponent row(String key, String value) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JLabel k = new JLabel(key);
        k.setFont(font(Font.PLAIN, 10));
        k.setForeground(new Color(0x4B5563));

        JLabel v = new JLabel(value, SwingConstants.RIGHT);
        v.setFont(font(Font.BOLD, 10));
        v.setForeground(DARK_TEXT);

        p.add(k, BorderLayout.WEST);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    // hanapin gamit ang booking ID o pangalan
    private void doSearch() {
        String q = searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            return;
        }

        TreeMap<LocalDate, Booking> sorted = new TreeMap<>(bookings);   // naka-sort by date
        for (Map.Entry<LocalDate, Booking> entry : sorted.entrySet()) {
            LocalDate date = entry.getKey();
            Booking b = entry.getValue();

            boolean sameId = b.id.toLowerCase().equals(q);
            boolean sameName = b.name.toLowerCase().contains(q);

            if (sameId || sameName) {
                reportsCal.setMonth(YearMonth.from(date));
                reportsCal.setSelected(date);
                showDetails(date);
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "No booking found for \"" + searchField.getText() + "\".",
                "Search", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------- manage page ----------
    private JPanel buildManagePage() {
        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(PAGE_BG);
        page.setBorder(new EmptyBorder(26, 40, 20, 40));

        JLabel manageTitle = new JLabel("MANAGE SCHEDULES");
        styleHeading(manageTitle);
        JLabel manageSubtitle = new JLabel("Select a date on the calendar to update a schedule");
        styleSubheading(manageSubtitle);
        page.add(manageTitle);
        page.add(manageSubtitle);
        page.add(Box.createVerticalStrut(26));

        JPanel body = new JPanel(new GridLayout(1, 2, 20, 0));
        body.setOpaque(false);
        body.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        // calendar sa kaliwa
        manageCal = new CalendarPanel(YearMonth.of(2026, 11), BLUE);
        manageCal.selectSilently(LocalDate.of(2026, 11, 30));

        // card na may 3 button sa kanan
        RoundedPanel card = new RoundedPanel(14, Color.WHITE, CARD_BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel cardTitle = new JLabel("Update Schedule");
        cardTitle.setFont(font(Font.BOLD, 15));
        cardTitle.setForeground(DARK_TEXT);

        JLabel cardHint = new JLabel("Choose what you want to do to the date");
        cardHint.setFont(font(Font.PLAIN, 9));
        cardHint.setForeground(new Color(0x6B7280));

        selectedDateLabel = new JLabel();
        selectedDateLabel.setFont(font(Font.PLAIN, 11));
        selectedDateLabel.setForeground(new Color(0x0F2A4A));

        btnUnavailable = new ActionButton("Set date as UNAVAILABLE", RED);
        btnDone = new ActionButton("Set event as DONE", GREEN);
        btnRemove = new ActionButton("Remove Schedule", new Color(0xA8A8A8));
        btnUnavailable.addActionListener(this);
        btnDone.addActionListener(this);
        btnRemove.addActionListener(this);

        // ilagay lahat sa gitna
        cardTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectedDateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnUnavailable.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnDone.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRemove.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(cardTitle);
        card.add(Box.createVerticalStrut(2));
        card.add(cardHint);
        card.add(Box.createVerticalStrut(16));
        card.add(selectedDateLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(btnUnavailable);
        card.add(Box.createVerticalStrut(10));
        card.add(btnDone);
        card.add(Box.createVerticalStrut(10));
        card.add(btnRemove);

        body.add(manageCal);
        body.add(card);
        page.add(body);
        page.add(Box.createVerticalGlue());
        return page;
    }

    private void setDateUnavailable() {
        LocalDate d = manageCal.getSelected();
        if (d == null) {
            return;
        }
        statuses.put(d, Status.UNAVAILABLE);
        refreshAll();
    }

    private void setEventDone() {
        LocalDate d = manageCal.getSelected();
        if (d == null) {
            return;
        }
        statuses.put(d, Status.COMPLETED);
        refreshAll();
    }

    private void removeSchedule() {
        LocalDate d = manageCal.getSelected();
        if (d == null) {
            return;
        }

        int ok = JOptionPane.showConfirmDialog(this, "Remove the schedule for " + fullDate(d) + "?",
                "Remove Schedule", JOptionPane.YES_NO_OPTION);

        if (ok == JOptionPane.YES_OPTION) {
            statuses.remove(d);
            bookings.remove(d);
            refreshAll();
        }
    }

    // enable / disable ang mga button depende sa status ng napiling petsa
    private void updateManageState() {
        LocalDate d = manageCal.getSelected();

        if (d == null) {
            selectedDateLabel.setText("Selected Date: -");
            btnUnavailable.setEnabled(false);
            btnDone.setEnabled(false);
            btnRemove.setEnabled(false);
            return;
        }

        selectedDateLabel.setText("Selected Date: " + fullDate(d));

        Status st = statuses.get(d);
        boolean hasEvent = (st == Status.ACTIVE || st == Status.INCOMING);

        btnUnavailable.setEnabled(st != Status.UNAVAILABLE && st != Status.COMPLETED);
        btnDone.setEnabled(hasEvent);
        btnRemove.setEnabled(st != null);
    }

    private static String fullDate(LocalDate d) {
        String monthName = d.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        return monthName + " " + d.getDayOfMonth() + ", " + d.getYear();
    }

    private void refreshAll() {
        reportsCal.rebuild();
        manageCal.rebuild();
        updateManageState();

        LocalDate sel = reportsCal.getSelected();
        if (sel != null) {
            showDetails(sel);
        }
    }

    // ---------- style helpers ----------
    private void styleHeading(JLabel l) {
        l.setFont(font(Font.BOLD, 22));
        l.setForeground(new Color(0x111827));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void styleSubheading(JLabel l) {
        l.setFont(font(Font.PLAIN, 11));
        l.setForeground(new Color(0x6B7280));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void styleOutlineButton(JButton b) {
        b.setFont(font(Font.BOLD, 11));
        b.setForeground(DARK_TEXT);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER), new EmptyBorder(6, 22, 6, 22)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ---------- custom components (para sa itsura) ----------

    // background ng sidebar na may gradient
    static class GradientPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, new Color(0x0A2540), 0, getHeight(), new Color(0x0F5A6B)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // maliit na bilog na kulay sa legend
    static class DotIcon extends JComponent {
        private static final long serialVersionUID = 1L;
        private Color color;

        DotIcon(Color color) {
            this.color = color;
            setPreferredSize(new Dimension(9, 9));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(0, 0, 9, 9);
            g2.dispose();
        }
    }

    // label na may light green na bilog na background (Confirmed / Completed)
    static class BadgeLabel extends JLabel {
        private static final long serialVersionUID = 1L;

        BadgeLabel(String text) {
            super(text, SwingConstants.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0xDDF5E6));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // panel na bilog ang gilid
    static class RoundedPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private int radius;
        private Color bg;
        private Color border;

        RoundedPanel(int radius, Color bg, Color border) {
            this.radius = radius;
            this.bg = bg;
            this.border = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // button sa sidebar (nag-iiba ang kulay kapag active)
    static class NavButton extends JButton {
        private static final long serialVersionUID = 1L;
        private Color active = Admin.TEAL;
        private boolean isActive;
        private String icon;

        NavButton(String text, String icon) {
            super(text);
            this.icon = icon;
            setFont(font(Font.PLAIN, 12));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 40, 0, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            setPreferredSize(new Dimension(170, 38));
        }

        void setActive(boolean a, Color c) {
            this.isActive = a;
            this.active = c;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isActive) {
                g2.setColor(active);
            } else {
                g2.setColor(Admin.NAV_IDLE);
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
            g2.setColor(Color.WHITE);
            g2.setFont(font(Font.PLAIN, 13));
            g2.drawString(icon, 14, getHeight() / 2 + 5);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // kulay na button sa manage page (maputla kapag disabled)
    static class ActionButton extends JButton {
        private static final long serialVersionUID = 1L;
        private Color base;

        ActionButton(String text, Color base) {
            super(text);
            this.base = base;
            setFont(font(Font.BOLD, 11));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(200, 34));
            setMaximumSize(new Dimension(220, 34));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c;
            if (isEnabled()) {
                c = base;
            } else {
                c = blend(base, Color.WHITE, 0.6f);
            }
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
            g2.dispose();
            super.paintComponent(g);
        }

        // pinaghalo ang dalawang kulay
        private static Color blend(Color a, Color b, float t) {
            int r = (int) (a.getRed() * (1 - t) + b.getRed() * t);
            int g = (int) (a.getGreen() * (1 - t) + b.getGreen() * t);
            int bl = (int) (a.getBlue() * (1 - t) + b.getBlue() * t);
            return new Color(r, g, bl);
        }
    }

    // ---------- calendar ----------
    // may sarili ring actionPerformed para sa "<", ">" at sa mga araw
    class CalendarPanel extends RoundedPanel implements ActionListener {
        private static final long serialVersionUID = 1L;

        private YearMonth month;
        private LocalDate selected;
        private Color selectedColor;

        private JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        private JPanel grid = new JPanel(new GridLayout(0, 7, 0, 4));
        private JButton prevButton;
        private JButton nextButton;

        CalendarPanel(YearMonth month, Color selectedColor) {
            super(14, Color.WHITE, CARD_BORDER);
            this.month = month;
            this.selectedColor = selectedColor;

            setLayout(new BorderLayout(0, 6));
            setBorder(new EmptyBorder(14, 16, 14, 16));

            prevButton = makeArrowButton("<");
            nextButton = makeArrowButton(">");

            monthLabel.setFont(font(Font.BOLD, 14));
            monthLabel.setForeground(DARK_TEXT);

            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            header.add(prevButton, BorderLayout.WEST);
            header.add(monthLabel, BorderLayout.CENTER);
            header.add(nextButton, BorderLayout.EAST);

            grid.setOpaque(false);
            JPanel center = new JPanel(new BorderLayout(0, 6));
            center.setOpaque(false);
            center.add(weekdayRow(), BorderLayout.NORTH);
            center.add(grid, BorderLayout.CENTER);

            add(header, BorderLayout.NORTH);
            add(center, BorderLayout.CENTER);
            rebuild();
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            Object src = e.getSource();

            if (src == prevButton) {
                setMonth(month.minusMonths(1));
            } else if (src == nextButton) {
                setMonth(month.plusMonths(1));
            } else if (src instanceof DayButton) {
                DayButton clicked = (DayButton) src;
                setSelected(clicked.date);
            }
        }

        private JButton makeArrowButton(String text) {
            JButton b = new JButton(text);
            b.setFont(font(Font.BOLD, 13));
            b.setForeground(DARK_TEXT);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(this);
            return b;
        }

        private JPanel weekdayRow() {
            JPanel p = new JPanel(new GridLayout(1, 7));
            p.setOpaque(false);

            String[] days = {"Sun", "Mon", "Tue", "Wed", "Thur", "Fri", "Sat"};
            for (String d : days) {
                JLabel l = new JLabel(d, SwingConstants.CENTER);
                l.setFont(font(Font.PLAIN, 10));
                l.setForeground(new Color(0x6B7280));
                p.add(l);
            }
            p.setBorder(new EmptyBorder(8, 0, 2, 0));
            return p;
        }

        LocalDate getSelected() {
            return selected;
        }

        // pumili ng petsa at sabihan ang Admin
        void setSelected(LocalDate d) {
            this.selected = d;
            rebuild();
            dateSelected(this, d);
        }

        // pumili ng petsa nang hindi sinasabihan ang Admin (ginagamit sa simula)
        void selectSilently(LocalDate d) {
            this.selected = d;
            rebuild();
        }

        void setMonth(YearMonth m) {
            this.month = m;
            rebuild();
        }

        // gawin ulit ang lahat ng araw
        void rebuild() {
            String monthName = month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            monthLabel.setText(monthName + " " + month.getYear());

            grid.removeAll();

            // blank na espasyo bago ang day 1 (Sunday = 0)
            int blanks = month.atDay(1).getDayOfWeek().getValue() % 7;
            for (int i = 0; i < blanks; i++) {
                grid.add(new JLabel());
            }

            for (int day = 1; day <= month.lengthOfMonth(); day++) {
                grid.add(new DayButton(month.atDay(day)));
            }

            grid.revalidate();
            grid.repaint();
        }

        // isang araw sa calendar
        private class DayButton extends JButton {
            private static final long serialVersionUID = 1L;

            private LocalDate date;
            private Color fill;                      // kulay ng bilog
            private Color textColor = DARK_TEXT;     // kulay ng numero

            DayButton(LocalDate date) {
                super(String.valueOf(date.getDayOfMonth()));
                this.date = date;

                setFont(font(Font.PLAIN, 12));
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setMargin(new Insets(0, 0, 0, 0));
                setPreferredSize(new Dimension(34, 34));

                Status st = statuses.get(date);
                boolean past = date.isBefore(DEMO_TODAY);
                boolean clickable = true;

                if (st == Status.COMPLETED) {
                    fill = RED;
                    textColor = Color.WHITE;
                } else if (st == Status.ACTIVE) {
                    fill = GREEN;
                    textColor = Color.WHITE;
                } else if (st == Status.INCOMING) {
                    fill = CYAN;
                    textColor = DARK_TEXT;
                } else if (st == Status.UNAVAILABLE) {
                    fill = new Color(0xE5E7EB);
                    textColor = GRAY_TEXT;
                } else if (past) {
                    textColor = GRAY_TEXT;
                    clickable = false;   // lumipas na at walang event
                }

                // kapag ito ang napili
                if (date.equals(selected)) {
                    fill = selectedColor;
                    textColor = Color.WHITE;
                }

                setEnabled(clickable);
                if (clickable) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    addActionListener(CalendarPanel.this);
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int d = Math.min(getWidth(), getHeight()) - 4;
                int x = (getWidth() - d) / 2;
                int y = (getHeight() - d) / 2;

                if (fill != null) {
                    g2.setColor(fill);
                    g2.fillOval(x, y, d, d);
                }

                g2.setFont(getFont());
                g2.setColor(textColor);
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), textX, textY);
                g2.dispose();
            }
        }
    }

    // ---------- main ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                // okay lang kung hindi gumana
            }
            new Admin().setVisible(true);
        });
    }
}