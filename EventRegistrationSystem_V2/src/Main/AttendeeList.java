package Main;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

public class AttendeeList extends JFrame {

    private static final long serialVersionUID = 1L;

    // ---------- Colors ----------
    private static final Color NAVY = new Color(0x1B2A5C);
    private static final Color TEXT = new Color(0x1F2937);
    private static final Color MUTED = new Color(0x6B7280);
    private static final Color HEADER_BG = new Color(0xEEF1F8);
    private static final Color GREEN_BG = new Color(0xD1FAE5);
    private static final Color GREEN_FG = new Color(0x047857);
    private static final Color RED_BG = new Color(0xFECACA);
    private static final Color RED_FG = new Color(0xC2410C);
    private static final Color ACTIVE_PAGE = new Color(0xE5E7EB);
    private static final Color PAGE_BG = new Color(0xF8F9FC);

    private static final int ROWS_PER_PAGE = 8;

    // ---------- Components ----------
    private JPanel contentPane;
    private JLabel lblTitle;
    private JLabel lblSearchIcon;
    private JLabel lblSearchHint;
    private JTextField txtSearch;
    private JLabel lblFilter;
    private JComboBox<String> cmbFilter;
    private JLabel lblTotalCheckedIn;
    private JLabel lblTotalNotCheckedIn;
    private JScrollPane scpAttendees;
    private JTable tblAttendees;
    private JLabel lblEntryCount;
    private JPanel pnlPagination;
    private JButton btnBackToReports;

    // ---------- Data ----------
    private DefaultTableModel tableModel;

    private final List<Attendee> allAttendees =
            new ArrayList<Attendee>();

    private final List<Attendee> filtered =
            new ArrayList<Attendee>();

    private int currentPage = 1;

    // ---------- Main ----------
    public static void main(String[] args) {

        EventQueue.invokeLater(new Runnable() {

            public void run() {

                try {

                    AttendeeList frame = new AttendeeList();

                    // OPEN IN FULL SCREEN
                    frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);

                    // Adjust components after opening
                    frame.adjustLayout();

                } catch (Exception e) {

                    e.printStackTrace();

                }
            }
        });
    }

    // ---------- Constructor ----------
    public AttendeeList() {

        setTitle("Attendee List");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // FULL SCREEN
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(800, 600));

        contentPane = new JPanel();
        contentPane.setBackground(new Color(248, 249, 252));
        contentPane.setBorder(new EmptyBorder(0, 0, 0, 0));

        setContentPane(contentPane);
        contentPane.setLayout(null);

        // ----- Title -----
        lblTitle = new JLabel("ATTENDEE LIST - NOV 22, 2026");
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setForeground(NAVY);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        contentPane.add(lblTitle);

        // ----- Search Icon -----
        lblSearchIcon = new JLabel("\uD83D\uDD0D");
        lblSearchIcon.setForeground(MUTED);
        lblSearchIcon.setFont(new Font("SansSerif", Font.PLAIN, 14));
        contentPane.add(lblSearchIcon);

        // ----- Search Hint -----
        lblSearchHint = new JLabel("  Search Attendee Name or ID ");
        lblSearchHint.setForeground(new Color(156, 163, 175));
        lblSearchHint.setFont(new Font("SansSerif", Font.BOLD, 11));
        contentPane.add(lblSearchHint);

        // ----- Search Field -----
        txtSearch = new JTextField();
        txtSearch.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSearch.setBorder(
                new javax.swing.border.CompoundBorder(
                        new LineBorder(
                                new Color(221, 225, 234), 1, true),
                        new EmptyBorder(0, 35, 0, 8)));

        contentPane.add(txtSearch);

        // ----- Filter -----
        lblFilter = new JLabel("Filter:");
        lblFilter.setFont(new Font("SansSerif", Font.PLAIN, 13));
        contentPane.add(lblFilter);

        cmbFilter = new JComboBox<String>();

        cmbFilter.setBackground(Color.WHITE);
        cmbFilter.setFont(new Font("SansSerif", Font.PLAIN, 12));

        cmbFilter.setModel(new DefaultComboBoxModel<String>(
                new String[] {
                        "All Attendees",
                        "VIP",
                        "Basic",
                        "Checked In",
                        "Not Checked In"
                }));

        contentPane.add(cmbFilter);

        // ----- Checked-In Summary -----
        lblTotalCheckedIn = new JLabel("Total Checked-In: 0/0");

        lblTotalCheckedIn.setOpaque(true);
        lblTotalCheckedIn.setHorizontalAlignment(
                SwingConstants.CENTER);
        lblTotalCheckedIn.setForeground(GREEN_FG);
        lblTotalCheckedIn.setBackground(GREEN_BG);
        lblTotalCheckedIn.setFont(
                new Font("SansSerif", Font.BOLD, 12));

        lblTotalCheckedIn.setBorder(
                new LineBorder(new Color(167, 243, 208), 1, true));

        contentPane.add(lblTotalCheckedIn);

        // ----- Not Checked-In Summary -----
        lblTotalNotCheckedIn =
                new JLabel("Not Checked-In: 0/0");

        lblTotalNotCheckedIn.setOpaque(true);
        lblTotalNotCheckedIn.setHorizontalAlignment(
                SwingConstants.CENTER);
        lblTotalNotCheckedIn.setForeground(new Color(180, 83, 9));
        lblTotalNotCheckedIn.setBackground(new Color(254, 243, 199));
        lblTotalNotCheckedIn.setFont(
                new Font("SansSerif", Font.BOLD, 12));

        lblTotalNotCheckedIn.setBorder(
                new LineBorder(new Color(253, 230, 138), 1, true));

        contentPane.add(lblTotalNotCheckedIn);

        // ----- Attendee Table -----
        scpAttendees = new JScrollPane();

        scpAttendees.setBorder(
                new LineBorder(new Color(221, 225, 234), 1, true));

        scpAttendees.getViewport().setBackground(Color.WHITE);

        contentPane.add(scpAttendees);

        tblAttendees = new JTable();

        tblAttendees.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        tblAttendees.setRowHeight(35);
        tblAttendees.setShowGrid(false);

        scpAttendees.setViewportView(tblAttendees);

        // ----- Footer -----
        lblEntryCount =
                new JLabel("Showing 0 of 0 entries");

        lblEntryCount.setForeground(MUTED);
        lblEntryCount.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        contentPane.add(lblEntryCount);

        // ----- Pagination -----
        pnlPagination = new JPanel();

        pnlPagination.setOpaque(false);

        FlowLayout fl = new FlowLayout(FlowLayout.RIGHT);
        pnlPagination.setLayout(fl);

        contentPane.add(pnlPagination);

        // ----- Back to Reports Button -----
        btnBackToReports =
                new JButton("\u25C0  BACK TO REPORTS");

        btnBackToReports.setForeground(TEXT);
        btnBackToReports.setBackground(Color.WHITE);

        btnBackToReports.setFont(
                new Font("SansSerif", Font.BOLD, 12));

        btnBackToReports.setFocusPainted(false);

        btnBackToReports.setBorder(
                new LineBorder(
                        new Color(221, 225, 234), 1, true));

        btnBackToReports.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnBackToReports.addActionListener(
                new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                onBackToReports();
            }
        });

        contentPane.add(btnBackToReports);

        // ----- Filter Action -----
        cmbFilter.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                applyFilter();
            }
        });

        // ----- Initialize Logic -----
        initLogic();

        // ----- Responsive Layout -----
        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentResized(ComponentEvent e) {
                adjustLayout();
            }
        });
    }

    // ---------- Responsive Layout ----------
    private void adjustLayout() {

        int w = contentPane.getWidth();
        int h = contentPane.getHeight();

        if (w <= 0 || h <= 0) {
            return;
        }

        int margin = 30;

        // Title
        lblTitle.setBounds(
                margin, 25,
                w - (margin * 2), 50);

        // Search
        txtSearch.setBounds(
                margin, 95, 250, 40);

        lblSearchIcon.setBounds(
                margin + 10, 95, 20, 40);

        lblSearchHint.setBounds(
                margin + 35, 95, 205, 40);

        // Filter
        lblFilter.setBounds(
                300, 95, 50, 40);

        cmbFilter.setBounds(
                350, 100, 150, 30);

        // Summary
        lblTotalCheckedIn.setBounds(
                w - 370, 95, 160, 40);

        lblTotalNotCheckedIn.setBounds(
                w - 200, 95, 170, 40);

        // Table
        scpAttendees.setBounds(
                margin,
                160,
                w - (margin * 2),
                Math.max(200, h - 290));

        // Entry Count
        lblEntryCount.setBounds(
                margin,
                h - 105,
                300,
                30);

        // Pagination
        pnlPagination.setBounds(
                w - 400,
                h - 115,
                370,
                40);

        // Back Button
        btnBackToReports.setBounds(
                margin,
                h - 65,
                180,
                38);

        contentPane.revalidate();
        contentPane.repaint();
    }

    // ---------- Convenience Constructor ----------
    public AttendeeList(
            String dateLabel,
            List<Attendee> attendees) {

        this();

        setDateLabel(dateLabel);
        setAttendees(attendees);
    }

    // ---------- Initialize ----------
    private void initLogic() {

        configureTable();
        configureSearch();
        applyFilter();
    }

    // ---------- Back to Reports ----------
    private void onBackToReports() {

        Admin admin = new Admin();

        admin.showReports();
        admin.setVisible(true);

        dispose();
    }

    // ---------- Attendee Data ----------
    public static class Attendee {

        final String id;
        final String name;
        final String tier;
        final String time;
        final boolean checkedIn;

        public Attendee(
                String id,
                String name,
                String tier,
                boolean checkedIn,
                String time) {

            this.id = id;
            this.name = name;
            this.tier = tier;
            this.checkedIn = checkedIn;
            this.time = time;
        }
    }

    // ---------- Set Attendees ----------
    public void setAttendees(List<Attendee> attendees) {

        allAttendees.clear();

        if (attendees != null) {
            allAttendees.addAll(attendees);
        }

        applyFilter();
    }

    // ---------- Set Date ----------
    public void setDateLabel(String dateLabel) {

        lblTitle.setText(
                "ATTENDEE LIST - " + dateLabel);
    }

    // ---------- Empty Value Handler ----------
    private static String orDash(String s) {

        return (s == null || s.trim().isEmpty())
                ? "--" : s;
    }

    // ---------- Table Setup ----------
    private void configureTable() {

        tableModel = new DefaultTableModel(
                new String[] {
                        "Attendee ID",
                        "Full Name",
                        "Ticket Tier",
                        "Status",
                        "Checked-In Time"
                }, 0);

        tblAttendees.setModel(tableModel);
        tblAttendees.setDefaultEditor(Object.class, null);

        tblAttendees.setIntercellSpacing(
                new Dimension(0, 0));

        tblAttendees.setForeground(TEXT);

        tblAttendees.setSelectionBackground(
                new Color(0xEEF2FF));

        tblAttendees.setSelectionForeground(TEXT);
        tblAttendees.setFocusable(false);

        // ----- Table Header -----
        JTableHeader header = tblAttendees.getTableHeader();

        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 42));

        header.setDefaultRenderer(
                new DefaultTableCellRenderer() {

            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable t,
                    Object v,
                    boolean sel,
                    boolean foc,
                    int r,
                    int c) {

                JLabel l = (JLabel)
                        super.getTableCellRendererComponent(
                                t, v, sel, foc, r, c);

                l.setBackground(HEADER_BG);
                l.setForeground(NAVY);

                l.setFont(
                        new Font("SansSerif", Font.BOLD, 13));

                if (c <= 1) {

                    l.setHorizontalAlignment(
                            SwingConstants.LEFT);

                    l.setBorder(
                            new EmptyBorder(0, 22, 0, 10));

                } else {

                    l.setHorizontalAlignment(
                            SwingConstants.CENTER);

                    l.setBorder(
                            new EmptyBorder(0, 0, 0, 0));
                }

                return l;
            }
        });

        // ----- Cell Renderers -----
        DefaultTableCellRenderer left =
                new DefaultTableCellRenderer();

        left.setBorder(
                new EmptyBorder(0, 22, 0, 10));

        DefaultTableCellRenderer center =
                new DefaultTableCellRenderer();

        center.setHorizontalAlignment(
                SwingConstants.CENTER);

        tblAttendees.getColumnModel()
                .getColumn(0).setCellRenderer(left);

        tblAttendees.getColumnModel()
                .getColumn(1).setCellRenderer(left);

        tblAttendees.getColumnModel()
                .getColumn(2).setCellRenderer(center);

        tblAttendees.getColumnModel()
                .getColumn(3).setCellRenderer(
                        new StatusRenderer());

        tblAttendees.getColumnModel()
                .getColumn(4).setCellRenderer(center);

        int[] widths = { 180, 300, 200, 200, 220 };

        for (int i = 0; i < widths.length; i++) {

            tblAttendees.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }
    }

    // ---------- Status Renderer ----------
    private static class StatusRenderer
            implements TableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable t,
                Object value,
                boolean sel,
                boolean foc,
                int row,
                int col) {

            final boolean checked =
                    "Checked In".equals(value);

            JLabel pill = new JLabel(
                    String.valueOf(value),
                    SwingConstants.CENTER) {

                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {

                    Graphics2D g2 =
                            (Graphics2D) g.create();

                    g2.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

                    g2.setColor(
                            checked ? GREEN_BG : RED_BG);

                    g2.fillRoundRect(
                            0, 0,
                            getWidth(), getHeight(),
                            8, 8);

                    g2.dispose();

                    super.paintComponent(g);
                }
            };

            pill.setOpaque(false);

            pill.setFont(
                    new Font("SansSerif", Font.BOLD, 11));

            pill.setForeground(
                    checked ? GREEN_FG : RED_FG);

            pill.setPreferredSize(
                    new Dimension(120, 22));

            JPanel wrap = new JPanel(new GridBagLayout());

            wrap.setBackground(
                    sel ? t.getSelectionBackground()
                            : Color.WHITE);

            wrap.add(pill);

            return wrap;
        }
    }

    // ---------- Search Setup ----------
    private void configureSearch() {

        txtSearch.getDocument().addDocumentListener(
                new DocumentListener() {

            public void insertUpdate(DocumentEvent e) {
                onSearchChanged();
            }

            public void removeUpdate(DocumentEvent e) {
                onSearchChanged();
            }

            public void changedUpdate(DocumentEvent e) {
                onSearchChanged();
            }
        });

        // ----- Search Hint Click -----
        lblSearchHint.addMouseListener(
                new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                txtSearch.requestFocusInWindow();
            }
        });

        // ----- Search Icon Click -----
        lblSearchIcon.addMouseListener(
                new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                txtSearch.requestFocusInWindow();
            }
        });
    }

    // ---------- Search Changed ----------
    private void onSearchChanged() {

        lblSearchHint.setVisible(
                txtSearch.getText().isEmpty());

        applyFilter();
    }

    // ---------- Filtering ----------
    private void applyFilter() {

        String query =
                txtSearch.getText().trim().toLowerCase();

        String filter =
                (String) cmbFilter.getSelectedItem();

        if (filter == null) {
            filter = "All Attendees";
        }

        filtered.clear();

        for (Attendee a : allAttendees) {

            boolean matchesSearch =
                    query.isEmpty()
                    || (a.name != null
                        && a.name.toLowerCase().contains(query))
                    || (a.id != null
                        && a.id.toLowerCase().contains(query));

            boolean matchesFilter;

            if (filter.equals("VIP")) {

                matchesFilter = "VIP".equals(a.tier);

            } else if (filter.equals("Basic")) {

                matchesFilter = "Basic".equals(a.tier);

            } else if (filter.equals("Checked In")) {

                matchesFilter = a.checkedIn;

            } else if (filter.equals("Not Checked In")) {

                matchesFilter = !a.checkedIn;

            } else {

                matchesFilter = true;
            }

            if (matchesSearch && matchesFilter) {
                filtered.add(a);
            }
        }

        // ----- Summary Badges -----
        int in = 0;

        for (Attendee a : allAttendees) {

            if (a.checkedIn) {
                in++;
            }
        }

        lblTotalCheckedIn.setText(
                "Total Checked-In: "
                + in + "/" + allAttendees.size());

        lblTotalNotCheckedIn.setText(
                "Not Checked-In: "
                + (allAttendees.size() - in)
                + "/" + allAttendees.size());

        currentPage = 1;

        refreshPage();
    }

    // ---------- Total Pages ----------
    private int totalPages() {

        return Math.max(
                1,
                (int) Math.ceil(
                        filtered.size()
                        / (double) ROWS_PER_PAGE));
    }

    // ---------- Refresh Table ----------
    private void refreshPage() {

        tableModel.setRowCount(0);

        int start =
                (currentPage - 1) * ROWS_PER_PAGE;

        int end = Math.min(
                start + ROWS_PER_PAGE,
                filtered.size());

        for (int i = start; i < end; i++) {

            Attendee a = filtered.get(i);

            tableModel.addRow(new Object[] {

                    orDash(a.id),
                    orDash(a.name),
                    orDash(a.tier),

                    a.checkedIn
                            ? "Checked In"
                            : "Not Checked In",

                    orDash(a.time)
            });
        }

        if (filtered.isEmpty()) {

            lblEntryCount.setText(
                    "Showing 0 of "
                    + allAttendees.size()
                    + " entries");

        } else {

            lblEntryCount.setText(
                    "Showing "
                    + (start + 1)
                    + "-" + end
                    + " of " + filtered.size()
                    + " entries");
        }

        buildPagination();
    }

    // ---------- Pagination ----------
    private void buildPagination() {

        pnlPagination.removeAll();

        final int total = totalPages();

        pnlPagination.add(
                pageButton(
                        "\u2039",
                        currentPage > 1,
                        currentPage - 1,
                        false));

        int prev = 0;

        for (int p = 1; p <= total; p++) {

            boolean near =
                    Math.abs(p - currentPage) <= 1;

            boolean edge =
                    (p == 1 || p == total);

            boolean startRun =
                    (currentPage <= 3 && p <= 4);

            if (near || edge || startRun) {

                if (p - prev > 1) {

                    JLabel dots = new JLabel("...");

                    dots.setFont(
                            new Font("SansSerif",
                                    Font.PLAIN, 12));

                    dots.setForeground(MUTED);

                    pnlPagination.add(dots);
                }

                pnlPagination.add(
                        pageButton(
                                String.valueOf(p),
                                true,
                                p,
                                p == currentPage));

                prev = p;
            }
        }

        pnlPagination.add(
                pageButton(
                        "\u203A",
                        currentPage < total,
                        currentPage + 1,
                        false));

        pnlPagination.revalidate();
        pnlPagination.repaint();
    }

    // ---------- Page Button ----------
    private JButton pageButton(
            String text,
            boolean enabled,
            final int targetPage,
            boolean active) {

        JButton b = new JButton(text);

        b.setFont(
                new Font("SansSerif",
                        active ? Font.BOLD : Font.PLAIN,
                        13));

        b.setForeground(
                enabled ? TEXT : new Color(0xB0B5BF));

        b.setBackground(
                active ? ACTIVE_PAGE : PAGE_BG);

        b.setOpaque(active);
        b.setContentAreaFilled(active);

        b.setBorder(
                new EmptyBorder(6, 12, 6, 12));

        b.setFocusPainted(false);
        b.setEnabled(enabled);

        b.setCursor(
                Cursor.getPredefinedCursor(
                        enabled
                        ? Cursor.HAND_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        b.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                currentPage = Math.max(
                        1,
                        Math.min(targetPage, totalPages()));

                refreshPage();
            }
        });

        return b;
    }
}
