package Main;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * Admin Dashboard: "Manage Schedules" and "View Reports" screens.
 * Run Admin.main() to launch.
 */
public class Admin extends JFrame {

    // ---------- Theme ----------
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
    private static final Color INPUT_BG = new Color(0xF3F4F6);
    private static final Color ERROR_RED = new Color(0xB91C1C);
    private static final Color OK_GREEN = new Color(0x15803D);

    private static String pickFont() {
        Set<String> fams = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Poppins", "Segoe UI", "Helvetica Neue", "Arial"}) {
            if (fams.contains(f)) return f;
        }
        return Font.SANS_SERIF;
    }

    private static Font font(int style, float size) {
        return new Font(FONT_FAMILY, style, 1).deriveFont(style, size);
    }

    // ---------- Model ----------
    enum Status { COMPLETED, ACTIVE, INCOMING, UNAVAILABLE }

    static final String VIP = "VIP";
    static final String BASIC = "Basic";

    /** One ticket bought by an attendee. It is saved under the attendee's name. */
    static class Ticket {
        final String id, type, name, phone, from, email;
        String arrival; // time the attendee logged in at the event (null until then)

        Ticket(String id, String type, String name, String phone, String from, String email) {
            this.id = id; this.type = type; this.name = name;
            this.phone = phone; this.from = from; this.email = email;
        }
    }

    static class Booking {
        String id, name, phone, address, eventType, reservationType, time, payment, tierName;
        LocalDate date;
        int basic, vip; // how many tickets may be sold (chosen in Add Event, nothing is pre-generated)
        final Map<String, Ticket> tickets = new LinkedHashMap<>(); // ticket ID -> ticket

        Booking(String id, String name, String phone, String address, String eventType,
                String reservationType, LocalDate date, String time, String payment,
                String tierName, int basic, int vip) {
            this.id = id; this.name = name; this.phone = phone; this.address = address;
            this.eventType = eventType; this.reservationType = reservationType;
            this.date = date; this.time = time; this.payment = payment;
            this.tierName = tierName; this.basic = basic; this.vip = vip;
        }

        int allowed(String type) { return VIP.equals(type) ? vip : basic; }

        int sold(String type) {
            int n = 0;
            for (Ticket t : tickets.values()) if (t.type.equals(type)) n++;
            return n;
        }

        int remaining(String type) { return allowed(type) - sold(type); }

        int checkedIn() {
            int n = 0;
            for (Ticket t : tickets.values()) if (t.arrival != null) n++;
            return n;
        }

        /** Next ticket ID for the type, for example BE-2026-0125-V001 or BE-2026-0125-B001. */
        String nextTicketId(String type) {
            return String.format("%s-%s%03d", id, VIP.equals(type) ? "V" : "B", sold(type) + 1);
        }
    }

    // Static so every screen (Front Desk, Attendee sign-in, Admin) sees the same reservations.
    private static final Map<LocalDate, Status> statuses = new HashMap<>();
    private static final Map<LocalDate, Booking> bookings = new HashMap<>();
    private static LocalDate lastReportDate;

    // ---------- UI state ----------
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private NavButton reportsNav, manageNav;

    private CalendarPanel reportsCal, manageCal;
    private JPanel detailsBody;
    private JLabel detailsTitle, detailsBadge;
    private JTextField searchField;

    private JLabel selectedDateLabel;
    private ActionButton btnUnavailable, btnDone, btnRemove;
    private JPanel managePage;
    private double manageK = 1.0;
    private String currentPage = "manage";

    private Runnable onBack = () -> {
        new StaffLogin().setVisible(true);
        dispose();
    };

    public Admin() {
        super("Admin Dashboard");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 580);
        setMinimumSize(new Dimension(820, 540));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // open maximized

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);

        content.setBackground(PAGE_BG);
        content.add(buildReportsPage(), "reports");
        managePage = buildManagePage(manageK);
        content.add(managePage, "manage");
        root.add(content, BorderLayout.CENTER);

        setContentPane(root);
        installFullScreenKeys();
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { updateManageScale(); }
        });
        showPage("manage");
        refreshAll();
    }

    // ---------- Full screen (F11 toggles, Esc exits) ----------
    private boolean fullScreen = false;

    private void installFullScreenKeys() {
        JRootPane rp = getRootPane();
        InputMap im = rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = rp.getActionMap();
        im.put(KeyStroke.getKeyStroke("F11"), "toggleFullScreen");
        im.put(KeyStroke.getKeyStroke("ESCAPE"), "exitFullScreen");
        am.put("toggleFullScreen", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { setFullScreen(!fullScreen); }
        });
        am.put("exitFullScreen", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { if (fullScreen) setFullScreen(false); }
        });
    }

    private void setFullScreen(boolean on) {
        if (on == fullScreen) return;
        fullScreen = on;
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        dispose();                 // undecorated can only change while not displayable
        setUndecorated(on);
        if (on && gd.isFullScreenSupported()) {
            gd.setFullScreenWindow(this);
        } else {
            if (gd.getFullScreenWindow() == this) gd.setFullScreenWindow(null);
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            setVisible(true);
        }
    }

    /** Called when "Back to Staff Login" is clicked. Defaults to closing this window. */
    public void setOnBack(Runnable r) { this.onBack = r; }

    /** Opens the Reports page (used when coming back from the attendee list). */
    public void showReports() {
        showPage("reports");
        if (lastReportDate != null) {
            reportsCal.setMonth(YearMonth.from(lastReportDate));
            reportsCal.setSelected(lastReportDate);
            showDetails(lastReportDate);
        }
    }

    // ---------- Shared with the other screens ----------
    /**
     * Called by PaymentConfirmation once the payment is confirmed. Adds the event to the schedules and
     * reports. Only the NUMBER of tickets is saved; tickets are created one by one when attendees buy them.
     */
    public static void addReservation(String id, String clientName, String phone, String address,
            String eventType, String reservationType, LocalDate date, String timeText, String payment,
            String tierName, int basicTickets, int vipTickets) {
        bookings.put(date, new Booking(id, clientName, phone, address, eventType, reservationType,
                date, timeText, payment, tierName, basicTickets, vipTickets));
        statuses.put(date, date.equals(LocalDate.now()) ? Status.ACTIVE : Status.INCOMING);
    }

    /** True if the date is already booked, finished or blocked. */
    public static boolean isDateTaken(LocalDate d) {
        return statuses.containsKey(d) || bookings.containsKey(d);
    }

    /** Events whose tickets can still be bought (upcoming or active, not sold out), soonest first. */
    static List<Booking> ticketEvents() {
        List<Booking> list = new ArrayList<>();
        for (Booking b : bookings.values()) {
            Status st = statuses.get(b.date);
            boolean open = st == Status.ACTIVE || st == Status.INCOMING;
            if (open && b.remaining(VIP) + b.remaining(BASIC) > 0) list.add(b);
        }
        list.sort(Comparator.comparing(b -> b.date));
        return list;
    }

    /** Called by Ticket Purchase. Saves a new ticket under the attendee's name, or returns null if sold out. */
    static Ticket buyTicket(Booking b, String type, String name, String phone, String from, String email) {
        if (b.remaining(type) <= 0) return null;
        Ticket t = new Ticket(b.nextTicketId(type), type, name, phone, from, email);
        b.tickets.put(t.id, t);
        return t;
    }

    static Ticket findTicket(String ticketId) {
        String id = ticketId.trim().toUpperCase(Locale.ROOT);
        for (Booking b : bookings.values()) {
            Ticket t = b.tickets.get(id);
            if (t != null) return t;
        }
        return null;
    }

    /** Called by Event Login. Saves the arrival time. Returns null on success, or the reason it failed. */
    public static String checkIn(String name, String ticketId) {
        String id = ticketId.trim().toUpperCase(Locale.ROOT);
        for (Booking b : bookings.values()) {
            Ticket t = b.tickets.get(id);
            if (t == null) continue;
            Status st = statuses.get(b.date);
            if (st == Status.COMPLETED || st == Status.UNAVAILABLE) {
                return "This event is no longer open for login.";
            }
            if (!cleanName(t.name).equals(cleanName(name))) {
                return "The name does not match this ticket.";
            }
            if (t.arrival != null) {
                return "This ticket has already been used (arrived at " + t.arrival + ").";
            }
            t.arrival = java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH));
            return null;
        }
        return "Ticket not found. Please check your ticket ID.";
    }

    /** "  Maria   SANTOS " and "maria santos" count as the same name. */
    static String cleanName(String name) {
        return name == null ? "" : name.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private void showPage(String name) {
        currentPage = name;
        cards.show(content, name);
        reportsNav.setActive("reports".equals(name), TEAL);
        manageNav.setActive("manage".equals(name), NAV_ACTIVE_MANAGE);
    }

    // ---------- Sidebar ----------
    private JPanel buildSidebar() {
        JPanel side = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x0A2540), 0, getHeight(), new Color(0x0F5A6B)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(235, 0));
        side.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel back = new JLabel("Back to Staff Login", new ArrowIcon(), SwingConstants.LEFT);
        back.setIconTextGap(8);
        back.setForeground(Color.WHITE);
        back.setFont(font(Font.PLAIN, 12));
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onBack.run(); }
        });

        JLabel title = new JLabel("<html>Admin<br>Dashboard</html>");
        title.setForeground(Color.WHITE);
        title.setFont(font(Font.BOLD, 26));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("<html>Manage your reservation<br>system efficiently</html>");
        sub.setForeground(new Color(0xD5E3EA));
        sub.setFont(font(Font.PLAIN, 12));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        manageNav = new NavButton("Manage Schedules", "calendar");
        reportsNav = new NavButton("View Reports", "report");
        manageNav.addActionListener(e -> showPage("manage"));
        reportsNav.addActionListener(e -> showPage("reports"));

        side.add(back);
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

    // ---------- Reports page ----------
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
        search.setMaximumSize(new Dimension(1100, 36));
        search.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lbl = new JLabel("Client Name or Booking ID");
        lbl.setFont(font(Font.BOLD, 12));
        lbl.setForeground(DARK_TEXT);
        searchField = new JTextField();
        searchField.setFont(font(Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER), new EmptyBorder(4, 10, 4, 10)));
        JButton searchBtn = new JButton("SEARCH");
        styleOutlineButton(searchBtn);
        searchBtn.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());
        search.add(lbl, BorderLayout.WEST);
        search.add(searchField, BorderLayout.CENTER);
        search.add(searchBtn, BorderLayout.EAST);
        page.add(search);
        page.add(Box.createVerticalStrut(18));

        // body
        JPanel body = new JPanel(new GridLayout(1, 2, 20, 0));
        body.setOpaque(false);
        body.setMaximumSize(new Dimension(1100, 480));
        body.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel calWrap = new JPanel();
        calWrap.setOpaque(false);
        calWrap.setLayout(new BoxLayout(calWrap, BoxLayout.Y_AXIS));
        reportsCal = new CalendarPanel(YearMonth.now(), GREEN, d -> showDetails(d));
        reportsCal.selectSilently(LocalDate.now());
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

    private JPanel legendItem(Color c, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        JComponent dot = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c);
                g2.fillOval(0, 0, 9, 9);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(9, 9));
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

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        detailsTitle = new JLabel("Booking Details");
        detailsTitle.setFont(font(Font.BOLD, 13));
        detailsTitle.setForeground(DARK_TEXT);
        detailsBadge = new JLabel("Confirmed", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xDDF5E6));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        detailsBadge.setFont(font(Font.PLAIN, 9));
        detailsBadge.setForeground(new Color(0x1E8C4E));
        detailsBadge.setBorder(new EmptyBorder(2, 8, 2, 8));
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(detailsBadge);
        top.add(detailsTitle, BorderLayout.WEST);
        top.add(badgeWrap, BorderLayout.EAST);
        top.setBorder(new EmptyBorder(0, 0, 6, 0));

        detailsBody = new JPanel();
        detailsBody.setOpaque(false);
        detailsBody.setLayout(new BoxLayout(detailsBody, BoxLayout.Y_AXIS));

        JButton list = new JButton("VIEW ATTENDEE LIST");
        list.setFont(font(Font.BOLD, 11));
        list.setForeground(Color.WHITE);
        list.setBackground(TEAL);
        list.setOpaque(true);
        list.setBorderPainted(false);
        list.setFocusPainted(false);
        list.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        list.setPreferredSize(new Dimension(100, 30));
        list.addActionListener(e -> showAttendeeList());

        card.add(top, BorderLayout.NORTH);
        card.add(detailsBody, BorderLayout.CENTER);
        card.add(list, BorderLayout.SOUTH);
        return card;
    }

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
            detailsBadge.setText(st == Status.COMPLETED ? "Completed" : "Confirmed");

            detailsBody.add(section("CLIENT & EVENT"));
            detailsBody.add(row("Client ID:", b.id));
            detailsBody.add(row("Name:", b.name));
            detailsBody.add(row("Phone:", b.phone));
            detailsBody.add(row("Address:", b.address));
            detailsBody.add(row("Event Type:", b.eventType));
            detailsBody.add(row("Reservation Type:", b.reservationType));
            detailsBody.add(row("Time:", b.time));
            detailsBody.add(Box.createVerticalStrut(6));
            detailsBody.add(section("TICKETS & PAYMENT"));
            detailsBody.add(row("Package:", b.tierName + " (" + Main.Booking.paxFor(b.tierName) + " pax)"));
            detailsBody.add(row("Tickets Allowed:", b.basic + " Basic, " + b.vip + " VIP"));
            detailsBody.add(row("Tickets Sold:", b.sold(BASIC) + " Basic, " + b.sold(VIP) + " VIP"));
            detailsBody.add(row("Payment:", b.payment));
            detailsBody.add(Box.createVerticalStrut(6));
            detailsBody.add(section("ATTENDANCE LOGS"));
            detailsBody.add(row("Checked-In:", b.checkedIn() + " / " + b.tickets.size()));
            detailsBody.add(row("Not Yet Checked-In:", String.valueOf(b.tickets.size() - b.checkedIn())));
        }
        detailsBody.revalidate();
        detailsBody.repaint();
    }

    private JComponent section(String text) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 10));
        l.setForeground(DARK_TEXT);
        JSeparator s = new JSeparator();
        s.setForeground(CARD_BORDER);
        p.add(s, BorderLayout.NORTH);
        l.setBorder(new EmptyBorder(4, 0, 2, 0));
        p.add(l, BorderLayout.CENTER);
        return p;
    }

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

    private void doSearch() {
        String q = searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) return;
        for (Map.Entry<LocalDate, Booking> e : new TreeMap<>(bookings).entrySet()) {
            Booking b = e.getValue();
            if (b.id.toLowerCase().equals(q) || b.name.toLowerCase().contains(q)) {
                reportsCal.setMonth(YearMonth.from(e.getKey()));
                reportsCal.setSelected(e.getKey());
                showDetails(e.getKey());
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "No booking found for \"" + searchField.getText() + "\".",
                "Search", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAttendeeList() {
        LocalDate d = reportsCal.getSelected();
        Booking b = d == null ? null : bookings.get(d);
        if (b == null) {
            JOptionPane.showMessageDialog(this, "Select a booked date first.", "Attendee List",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        List<AttendeeList.Attendee> list = new ArrayList<>();
        for (Ticket t : b.tickets.values()) {
            list.add(new AttendeeList.Attendee(t.id, t.name, t.type, t.arrival != null,
                    t.arrival == null ? "" : t.arrival));
        }
        lastReportDate = d;
        String label = d.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)).toUpperCase();
        new AttendeeList(label, list).setVisible(true);
        dispose();
    }

    // ---------- Manage page ----------
    // k = size factor: 1.0 on a small window, bigger on a large window or full screen.
    private JPanel buildManagePage(double k) {
        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(PAGE_BG);
        page.setBorder(new EmptyBorder(26, 40, 20, 40));

        JLabel manageTitle = new JLabel("MANAGE SCHEDULES");
        styleHeading(manageTitle);
        manageTitle.setFont(font(Font.BOLD, (float) (22 + (k - 1) * 11)));
        JLabel manageSubtitle = new JLabel("Select a date on the calendar to update a schedule");
        styleSubheading(manageSubtitle);
        manageSubtitle.setFont(font(Font.PLAIN, (float) (11 + (k - 1) * 4)));
        page.add(manageTitle);
        page.add(manageSubtitle);
        page.add(Box.createVerticalStrut((int) (26 + (k - 1) * 6)));

        JPanel body = new JPanel(new GridLayout(1, 2, (int) (20 * k), 0));
        body.setOpaque(false);
        body.setMaximumSize(new Dimension(1300, (int) (340 * k)));
        body.setAlignmentX(Component.CENTER_ALIGNMENT);

        manageCal = new CalendarPanel(YearMonth.now(), BLUE, d -> updateManageState(), k);
        manageCal.selectSilently(LocalDate.now());

        RoundedPanel card = new RoundedPanel(14, Color.WHITE, CARD_BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder((int) (22 * k), (int) (24 * k), (int) (22 * k), (int) (24 * k)));

        JLabel t = new JLabel("Update Schedule");
        t.setFont(font(Font.BOLD, (float) (15 * k)));
        t.setForeground(DARK_TEXT);
        JLabel s = new JLabel("Choose what you want to do to the date");
        s.setFont(font(Font.PLAIN, (float) (9 * k)));
        s.setForeground(new Color(0x6B7280));
        selectedDateLabel = new JLabel();
        selectedDateLabel.setFont(font(Font.PLAIN, (float) (11 * k)));
        selectedDateLabel.setForeground(new Color(0x0F2A4A));

        btnUnavailable = new ActionButton("Set date as UNAVAILABLE", RED, k);
        btnDone = new ActionButton("Set event as DONE", GREEN, k);
        btnRemove = new ActionButton("Remove Schedule", new Color(0xA8A8A8), k);

        btnUnavailable.addActionListener(e -> {
            LocalDate d = manageCal.getSelected();
            if (d == null) return;
            statuses.put(d, Status.UNAVAILABLE);
            refreshAll();
        });
        btnDone.addActionListener(e -> {
            LocalDate d = manageCal.getSelected();
            if (d == null) return;
            statuses.put(d, Status.COMPLETED);
            refreshAll();
        });
        btnRemove.addActionListener(e -> {
            LocalDate d = manageCal.getSelected();
            if (d == null) return;
            int ok = JOptionPane.showConfirmDialog(this, "Remove the schedule for " + fullDate(d) + "?",
                    "Remove Schedule", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                statuses.remove(d);
                bookings.remove(d);
                refreshAll();
            }
        });

        for (JComponent c : new JComponent[]{t, s, selectedDateLabel, btnUnavailable, btnDone, btnRemove}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        card.add(Box.createVerticalGlue());
        card.add(t);
        card.add(Box.createVerticalStrut((int) (2 * k)));
        card.add(s);
        card.add(Box.createVerticalStrut((int) (16 * k)));
        card.add(selectedDateLabel);
        card.add(Box.createVerticalStrut((int) (14 * k)));
        card.add(btnUnavailable);
        card.add(Box.createVerticalStrut((int) (10 * k)));
        card.add(btnDone);
        card.add(Box.createVerticalStrut((int) (10 * k)));
        card.add(btnRemove);
        card.add(Box.createVerticalGlue());

        body.add(manageCal);
        body.add(card);
        page.add(body);
        page.add(Box.createVerticalGlue());
        return page;
    }

    /** Picks the Manage Schedules size from the window width and rebuilds the page if it changed. */
    private void updateManageScale() {
        int w = getWidth();
        double nk = w < 1150 ? 1.0 : (w < 1500 ? 1.35 : 1.7);
        if (nk == manageK || managePage == null) return;
        manageK = nk;
        LocalDate sel = manageCal == null ? null : manageCal.getSelected();
        YearMonth ym = sel == null ? YearMonth.now() : YearMonth.from(sel);
        content.remove(managePage);
        managePage = buildManagePage(manageK);
        content.add(managePage, "manage");
        if (sel != null) { manageCal.setMonth(ym); manageCal.selectSilently(sel); }
        updateManageState();
        cards.show(content, currentPage);
        content.revalidate();
        content.repaint();
    }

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
        boolean hasEvent = st == Status.ACTIVE || st == Status.INCOMING;
        btnUnavailable.setEnabled(st != Status.UNAVAILABLE && st != Status.COMPLETED);
        btnDone.setEnabled(hasEvent);
        btnRemove.setEnabled(st != null);
    }

    private static String fullDate(LocalDate d) {
        return d.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + d.getDayOfMonth() + ", " + d.getYear();
    }

    private void refreshAll() {
        reportsCal.rebuild();
        manageCal.rebuild();
        updateManageState();
        LocalDate sel = reportsCal.getSelected();
        if (sel != null) showDetails(sel);
    }

    // ---------- Small helpers ----------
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

    // ---------- Custom components ----------
    static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bg, border;

        RoundedPanel(int radius, Color bg, Color border) {
            this.radius = radius; this.bg = bg; this.border = border;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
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

    /** Small left arrow drawn with shapes, so it does not depend on the font. */
    static class ArrowIcon implements Icon {
        @Override public int getIconWidth() { return 14; }
        @Override public int getIconHeight() { return 14; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 13, y + 7, x + 1, y + 7);
            g2.drawLine(x + 1, y + 7, x + 6, y + 2);
            g2.drawLine(x + 1, y + 7, x + 6, y + 12);
            g2.dispose();
        }
    }

    static class NavButton extends JButton {
        private Color active = Admin.TEAL;
        private boolean isActive;
        private final String icon;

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

        /** Draws a 16x16 line icon at (x, y). */
        private void drawIcon(Graphics2D g2, int x, int y) {
            if ("calendar".equals(icon)) {
                g2.drawRoundRect(x, y + 2, 16, 13, 3, 3);
                g2.drawLine(x, y + 7, x + 16, y + 7);
                g2.drawLine(x + 4, y, x + 4, y + 4);
                g2.drawLine(x + 12, y, x + 12, y + 4);
                g2.fillRect(x + 4, y + 10, 2, 2);
                g2.fillRect(x + 8, y + 10, 2, 2);
                g2.fillRect(x + 12, y + 10, 2, 2);
            } else {
                int[] px = {x + 2, x + 10, x + 14, x + 14, x + 2};
                int[] py = {y, y, y + 4, y + 16, y + 16};
                g2.drawPolygon(px, py, 5);
                g2.drawLine(x + 10, y, x + 10, y + 4);
                g2.drawLine(x + 10, y + 4, x + 14, y + 4);
                g2.drawLine(x + 5, y + 9, x + 11, y + 9);
                g2.drawLine(x + 5, y + 12, x + 11, y + 12);
            }
        }

        void setActive(boolean a, Color c) {
            this.isActive = a;
            this.active = c;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isActive ? active : Admin.NAV_IDLE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            drawIcon(g2, 14, (getHeight() - 16) / 2);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class ActionButton extends JButton {
        private final Color base;

        ActionButton(String text, Color base) { this(text, base, 1.0); }

        ActionButton(String text, Color base, double k) {
            super(text);
            this.base = base;
            setFont(font(Font.BOLD, (float) (11 * k)));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension((int) (200 * k), (int) (34 * k)));
            setMaximumSize(new Dimension((int) (220 * k), (int) (34 * k)));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = isEnabled() ? base : blend(base, Color.WHITE, 0.6f);
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
            g2.dispose();
            super.paintComponent(g);
        }

        private static Color blend(Color a, Color b, float t) {
            return new Color(
                    (int) (a.getRed() * (1 - t) + b.getRed() * t),
                    (int) (a.getGreen() * (1 - t) + b.getGreen() * t),
                    (int) (a.getBlue() * (1 - t) + b.getBlue() * t));
        }
    }

    /** Month calendar with colored, circular day markers. */
    class CalendarPanel extends RoundedPanel {
        private YearMonth month;
        private LocalDate selected;
        private final Color selectedColor;
        private final Consumer<LocalDate> onSelect;
        private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        private final JPanel grid = new JPanel(new GridLayout(0, 7, 0, 4));
        private final double k; // size factor (1.0 = normal)

        CalendarPanel(YearMonth month, Color selectedColor, Consumer<LocalDate> onSelect) {
            this(month, selectedColor, onSelect, 1.0);
        }

        CalendarPanel(YearMonth month, Color selectedColor, Consumer<LocalDate> onSelect, double k) {
            super(14, Color.WHITE, CARD_BORDER);
            this.k = k;
            this.month = month;
            this.selectedColor = selectedColor;
            this.onSelect = onSelect;

            setLayout(new BorderLayout(0, 6));
            setBorder(new EmptyBorder((int) (14 * k), (int) (16 * k), (int) (14 * k), (int) (16 * k)));

            JButton prev = navArrow("<");
            JButton next = navArrow(">");
            prev.addActionListener(e -> setMonth(this.month.minusMonths(1)));
            next.addActionListener(e -> setMonth(this.month.plusMonths(1)));
            monthLabel.setFont(font(Font.BOLD, (float) (14 * k)));
            monthLabel.setForeground(DARK_TEXT);

            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            header.add(prev, BorderLayout.WEST);
            header.add(monthLabel, BorderLayout.CENTER);
            header.add(next, BorderLayout.EAST);

            grid.setOpaque(false);
            JPanel center = new JPanel(new BorderLayout(0, 6));
            center.setOpaque(false);
            center.add(weekdayRow(), BorderLayout.NORTH);
            center.add(grid, BorderLayout.CENTER);

            add(header, BorderLayout.NORTH);
            add(center, BorderLayout.CENTER);
            rebuild();
        }

        private JButton navArrow(String t) {
            JButton b = new JButton(t);
            b.setFont(font(Font.BOLD, (float) (13 * k)));
            b.setForeground(DARK_TEXT);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return b;
        }

        private JPanel weekdayRow() {
            JPanel p = new JPanel(new GridLayout(1, 7));
            p.setOpaque(false);
            for (String d : new String[]{"Sun", "Mon", "Tue", "Wed", "Thur", "Fri", "Sat"}) {
                JLabel l = new JLabel(d, SwingConstants.CENTER);
                l.setFont(font(Font.PLAIN, (float) (10 * k)));
                l.setForeground(new Color(0x6B7280));
                p.add(l);
            }
            p.setBorder(new EmptyBorder(8, 0, 2, 0));
            return p;
        }

        LocalDate getSelected() { return selected; }

        void setSelected(LocalDate d) {
            this.selected = d;
            rebuild();
            if (onSelect != null) onSelect.accept(d);
        }

        /** Selects a date without firing the callback (used during initial setup). */
        void selectSilently(LocalDate d) {
            this.selected = d;
            rebuild();
        }

        void setMonth(YearMonth m) {
            this.month = m;
            rebuild();
        }

        void rebuild() {
            monthLabel.setText(month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear());
            grid.removeAll();
            int lead = month.atDay(1).getDayOfWeek().getValue() % 7; // Sunday = 0
            for (int i = 0; i < lead; i++) grid.add(new JLabel());
            for (int day = 1; day <= month.lengthOfMonth(); day++) {
                grid.add(new DayButton(month.atDay(day)));
            }
            grid.revalidate();
            grid.repaint();
        }

        private class DayButton extends JButton {
            private final LocalDate date;
            private Color fill;
            private Color textColor = DARK_TEXT;

            DayButton(LocalDate date) {
                super(String.valueOf(date.getDayOfMonth()));
                this.date = date;
                setFont(font(Font.PLAIN, (float) (12 * k)));
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setMargin(new Insets(0, 0, 0, 0));
                setPreferredSize(new Dimension((int) (34 * k), (int) (34 * k)));

                Status st = statuses.get(date);
                boolean past = date.isBefore(LocalDate.now());
                boolean clickable = true;

                if (st == Status.COMPLETED) { fill = RED; textColor = Color.WHITE; }
                else if (st == Status.ACTIVE) { fill = GREEN; textColor = Color.WHITE; }
                else if (st == Status.INCOMING) { fill = CYAN; textColor = DARK_TEXT; }
                else if (st == Status.UNAVAILABLE) { fill = new Color(0xE5E7EB); textColor = GRAY_TEXT; }
                else if (past) { textColor = GRAY_TEXT; clickable = false; }

                if (date.equals(selected)) {
                    fill = selectedColor;
                    textColor = Color.WHITE;
                }

                setEnabled(clickable);
                if (clickable) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    addActionListener(e -> CalendarPanel.this.setSelected(date));
                }
            }

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int d = Math.min(Math.min(getWidth(), getHeight()) - 4, (int) (46 * k));
                int x = (getWidth() - d) / 2, y = (getHeight() - d) / 2;
                if (fill != null) {
                    g2.setColor(fill);
                    g2.fillOval(x, y, d, d);
                }
                g2.setFont(getFont());
                g2.setColor(textColor);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }

    // ---------- Entry point ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) { }
            new Admin().setVisible(true);
        });
    }
}
