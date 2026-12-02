package Main;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

public class AttendeeList extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	// colors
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

	// components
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

	// data
	private DefaultTableModel tableModel;
	private List<Attendee> allAttendees = new ArrayList<Attendee>();
	private List<Attendee> filtered = new ArrayList<Attendee>();
	private int currentPage = 1;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					AttendeeList frame = new AttendeeList();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	// ---------- design (WindowBuilder) ----------
	public AttendeeList() {
		setTitle("Attendee List");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 816, 540);
		contentPane = new JPanel();
		contentPane.setBackground(new Color(248, 249, 252));
		contentPane.setBorder(new EmptyBorder(0, 0, 0, 0));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		// title
		lblTitle = new JLabel("ATTENDEE LIST - NOV 22, 2026");
		lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitle.setForeground(new Color(27, 42, 92));
		lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
		lblTitle.setBounds(24, 20, 752, 44);
		contentPane.add(lblTitle);

		// search (yung icon at hint ay nasa ibabaw ng text field)
		lblSearchIcon = new JLabel("\uD83D\uDD0D");
		lblSearchIcon.setForeground(new Color(107, 114, 128));
		lblSearchIcon.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblSearchIcon.setBounds(33, 80, 20, 34);
		contentPane.add(lblSearchIcon);

		lblSearchHint = new JLabel("Search attendee name or ID...");
		lblSearchHint.setForeground(new Color(156, 163, 175));
		lblSearchHint.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblSearchHint.setBounds(54, 80, 155, 34);
		contentPane.add(lblSearchHint);

		txtSearch = new JTextField();
		txtSearch.setFont(new Font("SansSerif", Font.PLAIN, 11));
		txtSearch.setBorder(new CompoundBorder(
				new LineBorder(new Color(221, 225, 234), 1, true), new EmptyBorder(0, 30, 0, 8)));
		txtSearch.setBounds(24, 80, 190, 34);
		contentPane.add(txtSearch);
		txtSearch.setColumns(10);

		// filter
		lblFilter = new JLabel("Filter:");
		lblFilter.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblFilter.setBounds(236, 80, 40, 34);
		contentPane.add(lblFilter);

		cmbFilter = new JComboBox<String>();
		cmbFilter.setBackground(Color.WHITE);
		cmbFilter.setFont(new Font("SansSerif", Font.PLAIN, 11));
		cmbFilter.setModel(new DefaultComboBoxModel<String>(new String[] {
				"All Attendees", "VIP", "General", "Checked In", "Not Checked In" }));
		cmbFilter.setBounds(282, 82, 130, 30);
		contentPane.add(cmbFilter);

		// checked-in / not checked-in labels
		lblTotalCheckedIn = new JLabel("Total Checked-In: 64/90");
		lblTotalCheckedIn.setOpaque(true);
		lblTotalCheckedIn.setHorizontalAlignment(SwingConstants.CENTER);
		lblTotalCheckedIn.setForeground(new Color(4, 120, 87));
		lblTotalCheckedIn.setBackground(new Color(209, 250, 229));
		lblTotalCheckedIn.setFont(new Font("SansSerif", Font.BOLD, 11));
		lblTotalCheckedIn.setBorder(new LineBorder(new Color(167, 243, 208), 1, true));
		lblTotalCheckedIn.setBounds(466, 80, 150, 34);
		contentPane.add(lblTotalCheckedIn);

		lblTotalNotCheckedIn = new JLabel("Not Checked-In: 26/90");
		lblTotalNotCheckedIn.setOpaque(true);
		lblTotalNotCheckedIn.setHorizontalAlignment(SwingConstants.CENTER);
		lblTotalNotCheckedIn.setForeground(new Color(180, 83, 9));
		lblTotalNotCheckedIn.setBackground(new Color(254, 243, 199));
		lblTotalNotCheckedIn.setFont(new Font("SansSerif", Font.BOLD, 11));
		lblTotalNotCheckedIn.setBorder(new LineBorder(new Color(253, 230, 138), 1, true));
		lblTotalNotCheckedIn.setBounds(626, 80, 150, 34);
		contentPane.add(lblTotalNotCheckedIn);

		// table
		scpAttendees = new JScrollPane();
		scpAttendees.setBorder(new LineBorder(new Color(221, 225, 234), 1, true));
		scpAttendees.getViewport().setBackground(Color.WHITE);
		scpAttendees.setBounds(24, 135, 752, 266);
		contentPane.add(scpAttendees);

		tblAttendees = new JTable();
		tblAttendees.setFont(new Font("SansSerif", Font.PLAIN, 11));
		tblAttendees.setRowHeight(28);
		tblAttendees.setShowGrid(false);
		scpAttendees.setViewportView(tblAttendees);

		// footer
		lblEntryCount = new JLabel("Showing 1-8 of 90 entries");
		lblEntryCount.setForeground(new Color(107, 114, 128));
		lblEntryCount.setFont(new Font("SansSerif", Font.PLAIN, 10));
		lblEntryCount.setBounds(24, 410, 250, 20);
		contentPane.add(lblEntryCount);

		pnlPagination = new JPanel();
		pnlPagination.setOpaque(false);
		pnlPagination.setBounds(436, 405, 340, 30);
		FlowLayout fl_pnlPagination = (FlowLayout) pnlPagination.getLayout();
		fl_pnlPagination.setAlignment(FlowLayout.RIGHT);
		contentPane.add(pnlPagination);

		btnBackToReports = new JButton("\u25C0  BACK TO REPORTS");
		btnBackToReports.setForeground(new Color(31, 41, 55));
		btnBackToReports.setBackground(Color.WHITE);
		btnBackToReports.setFont(new Font("SansSerif", Font.BOLD, 10));
		btnBackToReports.setFocusPainted(false);
		btnBackToReports.setBorder(new LineBorder(new Color(221, 225, 234), 1, true));
		btnBackToReports.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnBackToReports.setBounds(24, 450, 140, 32);
		contentPane.add(btnBackToReports);

		btnBackToReports.addActionListener(this);
		cmbFilter.addActionListener(this);

		// logic na ang nasa baba
		setupTable();
		setupSearch();
		applyFilter();
	}

	// constructor na may data (ito ang tinatawag ng ibang screen)
	public AttendeeList(String dateLabel, List<Attendee> attendees) {
		this();
		setLocationRelativeTo(null);
		setDateLabel(dateLabel);
		setAttendees(attendees);
	}

	// ---------- buttons ----------
	public void actionPerformed(ActionEvent e) {
		Object src = e.getSource();

		if (src == btnBackToReports) {
			new Admin().setVisible(true);
			dispose();
		} else if (src == cmbFilter) {
			applyFilter();
		} else if (src instanceof JButton) {
			// page buttons (nasa action command ang page number)
			JButton btn = (JButton) src;
			int page = Integer.parseInt(btn.getActionCommand());
			currentPage = Math.max(1, Math.min(page, totalPages()));
			refreshPage();
		}
	}

	// ---------- data ----------
	// isang row sa table (public para magamit ng Admin)
	public static class Attendee {
		final String id, name, tier, time;
		final boolean checkedIn;

		public Attendee(String id, String name, String tier, boolean checkedIn, String time) {
			this.id = id;
			this.name = name;
			this.tier = tier;
			this.checkedIn = checkedIn;
			this.time = time;
		}
	}

	public void setAttendees(List<Attendee> attendees) {
		allAttendees.clear();
		if (attendees != null) {
			allAttendees.addAll(attendees);
		}
		applyFilter();
	}

	public void setDateLabel(String dateLabel) {
		lblTitle.setText("ATTENDEE LIST - " + dateLabel);
	}

	// kapag walang laman, "--" ang ilalagay
	private static String orDash(String s) {
		if (s == null || s.trim().isEmpty()) {
			return "--";
		}
		return s;
	}

	// ---------- table setup ----------
	private void setupTable() {
		String[] columns = { "Attendee ID", "Full Name", "Ticket Tier", "Status", "Checked-In Time" };
		tableModel = new DefaultTableModel(columns, 0);
		tblAttendees.setModel(tableModel);
		tblAttendees.setDefaultEditor(Object.class, null); // read-only
		tblAttendees.setIntercellSpacing(new Dimension(0, 0));
		tblAttendees.setForeground(TEXT);
		tblAttendees.setSelectionBackground(new Color(0xEEF2FF));
		tblAttendees.setSelectionForeground(TEXT);
		tblAttendees.setFocusable(false);

		JTableHeader header = tblAttendees.getTableHeader();
		header.setReorderingAllowed(false);
		header.setPreferredSize(new Dimension(0, 36));
		header.setDefaultRenderer(new HeaderRenderer());

		DefaultTableCellRenderer left = new DefaultTableCellRenderer();
		left.setBorder(new EmptyBorder(0, 22, 0, 10));
		DefaultTableCellRenderer center = new DefaultTableCellRenderer();
		center.setHorizontalAlignment(SwingConstants.CENTER);

		tblAttendees.getColumnModel().getColumn(0).setCellRenderer(left);
		tblAttendees.getColumnModel().getColumn(1).setCellRenderer(left);
		tblAttendees.getColumnModel().getColumn(2).setCellRenderer(center);
		tblAttendees.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());
		tblAttendees.getColumnModel().getColumn(4).setCellRenderer(center);

		int[] widths = { 130, 210, 130, 150, 132 };
		for (int i = 0; i < widths.length; i++) {
			tblAttendees.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
		}
	}

	// itsura ng header ng table
	private static class HeaderRenderer extends DefaultTableCellRenderer {
		private static final long serialVersionUID = 1L;

		public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc,
				int r, int c) {
			JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
			l.setBackground(HEADER_BG);
			l.setForeground(NAVY);
			l.setFont(new Font("SansSerif", Font.BOLD, 11));
			if (c <= 1) {
				l.setHorizontalAlignment(SwingConstants.LEFT);
				l.setBorder(new EmptyBorder(0, 22, 0, 10));
			} else {
				l.setHorizontalAlignment(SwingConstants.CENTER);
				l.setBorder(new EmptyBorder(0, 0, 0, 0));
			}
			return l;
		}
	}

	// green "Checked In" o red "Not Checked In" na pill
	private static class StatusRenderer implements TableCellRenderer {
		public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean foc,
				int row, int col) {
			boolean checked = "Checked In".equals(value);

			PillLabel pill = new PillLabel(String.valueOf(value), checked);
			pill.setOpaque(false);
			pill.setFont(new Font("SansSerif", Font.BOLD, 9));
			if (checked) {
				pill.setForeground(GREEN_FG);
			} else {
				pill.setForeground(RED_FG);
			}
			pill.setPreferredSize(new Dimension(90, 17));

			JPanel wrap = new JPanel(new GridBagLayout());
			if (sel) {
				wrap.setBackground(t.getSelectionBackground());
			} else {
				wrap.setBackground(Color.WHITE);
			}
			wrap.add(pill);
			return wrap;
		}
	}

	// label na may bilog na background
	private static class PillLabel extends JLabel {
		private static final long serialVersionUID = 1L;
		private boolean checked;

		PillLabel(String text, boolean checked) {
			super(text, SwingConstants.CENTER);
			this.checked = checked;
		}

		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			if (checked) {
				g2.setColor(GREEN_BG);
			} else {
				g2.setColor(RED_BG);
			}
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	// ---------- search ----------
	private void setupSearch() {
		// every type sa search box, mag-fi-filter agad
		txtSearch.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) {
				searchChanged();
			}

			public void removeUpdate(DocumentEvent e) {
				searchChanged();
			}

			public void changedUpdate(DocumentEvent e) {
				searchChanged();
			}
		});

		// kapag na-click ang icon o hint, mag-focus sa text field
		MouseAdapter focusSearch = new MouseAdapter() {
			public void mousePressed(MouseEvent e) {
				txtSearch.requestFocusInWindow();
			}
		};
		lblSearchHint.addMouseListener(focusSearch);
		lblSearchIcon.addMouseListener(focusSearch);
	}

	private void searchChanged() {
		lblSearchHint.setVisible(txtSearch.getText().isEmpty());
		applyFilter();
	}

	// ---------- filter at pages ----------
	private void applyFilter() {
		String query = txtSearch.getText().trim().toLowerCase();
		String filter = (String) cmbFilter.getSelectedItem();
		if (filter == null) {
			filter = "All Attendees";
		}

		filtered.clear();
		for (Attendee a : allAttendees) {
			boolean matchesSearch = query.isEmpty()
					|| a.name.toLowerCase().contains(query)
					|| a.id.toLowerCase().contains(query);

			boolean matchesFilter;
			if (filter.equals("VIP")) {
				matchesFilter = a.tier.equals("VIP");
			} else if (filter.equals("General")) {
				matchesFilter = a.tier.equals("General");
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

		// ang dalawang label sa taas ay laging sa buong list
		int checkedIn = 0;
		for (Attendee a : allAttendees) {
			if (a.checkedIn) {
				checkedIn++;
			}
		}
		int total = allAttendees.size();
		lblTotalCheckedIn.setText("Total Checked-In: " + checkedIn + "/" + total);
		lblTotalNotCheckedIn.setText("Not Checked-In: " + (total - checkedIn) + "/" + total);

		currentPage = 1;
		refreshPage();
	}

	private int totalPages() {
		int pages = (int) Math.ceil(filtered.size() / (double) ROWS_PER_PAGE);
		return Math.max(1, pages);
	}

	// ipakita ang rows ng current page
	private void refreshPage() {
		tableModel.setRowCount(0);

		int start = (currentPage - 1) * ROWS_PER_PAGE;
		int end = Math.min(start + ROWS_PER_PAGE, filtered.size());

		for (int i = start; i < end; i++) {
			Attendee a = filtered.get(i);

			String status;
			if (a.checkedIn) {
				status = "Checked In";
			} else {
				status = "Not Checked In";
			}

			tableModel.addRow(new Object[] { a.id, orDash(a.name), a.tier, status, orDash(a.time) });
		}

		if (filtered.isEmpty()) {
			lblEntryCount.setText("Showing 0 of " + allAttendees.size() + " entries");
		} else {
			lblEntryCount.setText("Showing " + (start + 1) + "-" + end + " of " + filtered.size() + " entries");
		}

		buildPagination();
	}

	// gawin ang mga page button sa baba: < 1 2 3 ... >
	private void buildPagination() {
		pnlPagination.removeAll();
		int total = totalPages();

		pnlPagination.add(pageButton("\u2039", currentPage > 1, currentPage - 1, false));

		int prev = 0;
		for (int p = 1; p <= total; p++) {
			boolean nearCurrent = Math.abs(p - currentPage) <= 1;
			boolean firstOrLast = (p == 1 || p == total);
			boolean startRun = (currentPage <= 3 && p <= 4);

			if (nearCurrent || firstOrLast || startRun) {
				// kapag may nilaktawan na page, maglagay ng "..."
				if (p - prev > 1) {
					JLabel dots = new JLabel("...");
					dots.setFont(new Font("SansSerif", Font.PLAIN, 11));
					dots.setForeground(MUTED);
					pnlPagination.add(dots);
				}
				pnlPagination.add(pageButton(String.valueOf(p), true, p, p == currentPage));
				prev = p;
			}
		}

		pnlPagination.add(pageButton("\u203A", currentPage < total, currentPage + 1, false));
		pnlPagination.revalidate();
		pnlPagination.repaint();
	}

	private JButton pageButton(String text, boolean enabled, int targetPage, boolean active) {
		JButton b = new JButton(text);

		if (active) {
			b.setFont(new Font("SansSerif", Font.BOLD, 11));
			b.setBackground(ACTIVE_PAGE);
		} else {
			b.setFont(new Font("SansSerif", Font.PLAIN, 11));
			b.setBackground(PAGE_BG);
		}

		if (enabled) {
			b.setForeground(TEXT);
			b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		} else {
			b.setForeground(new Color(0xB0B5BF));
			b.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
		}

		b.setOpaque(active);
		b.setContentAreaFilled(active);
		b.setBorder(new EmptyBorder(4, 8, 4, 8));
		b.setFocusPainted(false);
		b.setEnabled(enabled);

		b.setActionCommand(String.valueOf(targetPage));   // page na pupuntahan
		b.addActionListener(this);
		return b;
	}
}