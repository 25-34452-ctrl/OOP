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

/**
 * Attendee List screen.
 *
 * The visual layout is built inline in the constructor using an absolute
 * layout so it can be opened and edited in Eclipse WindowBuilder (Design tab).
 * All logic (data, filtering, paging, renderers) lives in methods BELOW the
 * constructor, so WindowBuilder does not need to parse it.
 */
public class AttendeeList extends JFrame {

	private static final long serialVersionUID = 1L;

	// ---------- Colors used by the logic code (renderers / pagination) ----------
	private static final Color NAVY        = new Color(0x1B2A5C);
	private static final Color TEXT        = new Color(0x1F2937);
	private static final Color MUTED       = new Color(0x6B7280);
	private static final Color HEADER_BG   = new Color(0xEEF1F8);
	private static final Color GREEN_BG    = new Color(0xD1FAE5);
	private static final Color GREEN_FG    = new Color(0x047857);
	private static final Color RED_BG      = new Color(0xFECACA);
	private static final Color RED_FG      = new Color(0xC2410C);
	private static final Color ACTIVE_PAGE = new Color(0xE5E7EB);
	private static final Color PAGE_BG     = new Color(0xF8F9FC);

	private static final int ROWS_PER_PAGE = 8;

	// ---------- Designer components ----------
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

	// ---------- Data / state ----------
	private DefaultTableModel tableModel;
	private final List<Attendee> allAttendees = new ArrayList<Attendee>();
	private final List<Attendee> filtered = new ArrayList<Attendee>();
	private int currentPage = 1;

	/**
	 * Launch the application.
	 */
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

	/**
	 * Create the frame.
	 */
	public AttendeeList() {
		setTitle("Attendee List");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 816, 540);
		contentPane = new JPanel();
		contentPane.setBackground(new Color(248, 249, 252));
		contentPane.setBorder(new EmptyBorder(0, 0, 0, 0));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		// ----- Title -----
		lblTitle = new JLabel("ATTENDEE LIST - NOV 22, 2026");
		lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitle.setForeground(new Color(27, 42, 92));
		lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
		lblTitle.setBounds(24, 20, 752, 44);
		contentPane.add(lblTitle);

		// ----- Search box (icon + placeholder sit on top of the text field) -----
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
		txtSearch.setBorder(new LineBorder(new Color(221, 225, 234), 1, true));
		txtSearch.setBounds(24, 80, 190, 34);
		contentPane.add(txtSearch);
		txtSearch.setColumns(10);

		// ----- Filter -----
		lblFilter = new JLabel("Filter:");
		lblFilter.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblFilter.setBounds(236, 80, 40, 34);
		contentPane.add(lblFilter);

		cmbFilter = new JComboBox<String>();
		cmbFilter.setBackground(Color.WHITE);
		cmbFilter.setFont(new Font("SansSerif", Font.PLAIN, 11));
		cmbFilter.setModel(new DefaultComboBoxModel<String>(new String[] {
				"All Attendees", "VIP", "Basic", "Checked In", "Not Checked In" }));
		cmbFilter.setBounds(282, 82, 130, 30);
		contentPane.add(cmbFilter);

		// ----- Summary badges -----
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

		// ----- Table -----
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

		// ----- Footer -----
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
		btnBackToReports.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				onBackToReports();
			}
		});
		btnBackToReports.setBounds(24, 450, 140, 32);
		contentPane.add(btnBackToReports);

		cmbFilter.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				applyFilter();
			}
		});

		// ----- Everything below is logic, not layout -----
		initLogic();
	}

	/**
	 * Convenience constructor used by other screens.
	 *
	 * @param dateLabel event date shown in the title (e.g. "NOV 22, 2026")
	 * @param attendees the attendees to list
	 */
	public AttendeeList(String dateLabel, List<Attendee> attendees) {
		this();
		setLocationRelativeTo(null);
		setDateLabel(dateLabel);
		setAttendees(attendees);
	}

	// =====================================================================
	//  LOGIC (kept out of the designer's way)
	// =====================================================================

	/** Wires up the table, search hint, data and first page. */
	private void initLogic() {
		configureTable();
		configureSearch();
		applyFilter();
	}

	/** Closes this window and returns to the Reports screen (the Admin window stays open behind). */
	private void onBackToReports() {
		Admin admin = new Admin();
		admin.showReports();
		admin.setVisible(true);
		dispose();
	}

	// ---------- Data ----------
	/** One row in the attendee table. Public so other screens (e.g. Admin) can build them. */
	public static class Attendee {
		final String id, name, tier, time;
		final boolean checkedIn;

		/**
		 * @param id        attendee / ticket ID (e.g. "AT-2026-001")
		 * @param name      full name ("" if unknown)
		 * @param tier      "VIP" or "Basic"
		 * @param checkedIn whether the attendee has checked in
		 * @param time      check-in time text ("" if none)
		 */
		public Attendee(String id, String name, String tier, boolean checkedIn, String time) {
			this.id = id;
			this.name = name;
			this.tier = tier;
			this.checkedIn = checkedIn;
			this.time = time;
		}
	}

	/** Replaces the list of attendees shown and refreshes the table, badges and paging. */
	public void setAttendees(List<Attendee> attendees) {
		allAttendees.clear();
		if (attendees != null) {
			allAttendees.addAll(attendees);
		}
		applyFilter();
	}

	/** Sets the date shown in the title, e.g. "NOV 22, 2026". */
	public void setDateLabel(String dateLabel) {
		lblTitle.setText("ATTENDEE LIST - " + dateLabel);
	}

	private static String orDash(String s) {
		return (s == null || s.trim().isEmpty()) ? "--" : s;
	}

	// ---------- Table setup ----------
	private void configureTable() {
		tableModel = new DefaultTableModel(
				new String[] { "Attendee ID", "Full Name", "Ticket Tier", "Status", "Checked-In Time" }, 0);
		tblAttendees.setModel(tableModel);
		tblAttendees.setDefaultEditor(Object.class, null); // read-only cells
		tblAttendees.setIntercellSpacing(new Dimension(0, 0));
		tblAttendees.setForeground(TEXT);
		tblAttendees.setSelectionBackground(new Color(0xEEF2FF));
		tblAttendees.setSelectionForeground(TEXT);
		tblAttendees.setFocusable(false);

		JTableHeader header = tblAttendees.getTableHeader();
		header.setReorderingAllowed(false);
		header.setPreferredSize(new Dimension(0, 36));
		header.setDefaultRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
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
		});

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

	/** Green "Checked In" / red "Not Checked In" pill. */
	private static class StatusRenderer implements TableCellRenderer {
		@Override
		public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean foc,
				int row, int col) {
			final boolean checked = "Checked In".equals(value);
			JLabel pill = new JLabel(String.valueOf(value), SwingConstants.CENTER) {
				private static final long serialVersionUID = 1L;

				@Override
				protected void paintComponent(Graphics g) {
					Graphics2D g2 = (Graphics2D) g.create();
					g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
					g2.setColor(checked ? GREEN_BG : RED_BG);
					g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
					g2.dispose();
					super.paintComponent(g);
				}
			};
			pill.setOpaque(false);
			pill.setFont(new Font("SansSerif", Font.BOLD, 9));
			pill.setForeground(checked ? GREEN_FG : RED_FG);
			pill.setPreferredSize(new Dimension(90, 17));

			JPanel wrap = new JPanel(new GridBagLayout());
			wrap.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
			wrap.add(pill);
			return wrap;
		}
	}

	// ---------- Search placeholder + live search ----------
	private void configureSearch() {
		txtSearch.getDocument().addDocumentListener(new DocumentListener() {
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
		// clicking the placeholder text should focus the field
		lblSearchHint.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				txtSearch.requestFocusInWindow();
			}
		});
		lblSearchIcon.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				txtSearch.requestFocusInWindow();
			}
		});
		// leave room for the magnifier icon inside the text field
		txtSearch.setBorder(new javax.swing.border.CompoundBorder(
				new LineBorder(new Color(221, 225, 234), 1, true), new EmptyBorder(0, 30, 0, 8)));
	}

	private void onSearchChanged() {
		lblSearchHint.setVisible(txtSearch.getText().isEmpty());
		applyFilter();
	}

	// ---------- Filtering + paging ----------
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
			} else if (filter.equals("Basic")) {
				matchesFilter = a.tier.equals("Basic");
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

		// badges always reflect the full attendee list
		int in = 0;
		for (Attendee a : allAttendees) {
			if (a.checkedIn) {
				in++;
			}
		}
		lblTotalCheckedIn.setText("Total Checked-In: " + in + "/" + allAttendees.size());
		lblTotalNotCheckedIn.setText("Not Checked-In: " + (allAttendees.size() - in) + "/" + allAttendees.size());

		currentPage = 1;
		refreshPage();
	}

	private int totalPages() {
		return Math.max(1, (int) Math.ceil(filtered.size() / (double) ROWS_PER_PAGE));
	}

	private void refreshPage() {
		tableModel.setRowCount(0);
		int start = (currentPage - 1) * ROWS_PER_PAGE;
		int end = Math.min(start + ROWS_PER_PAGE, filtered.size());
		for (int i = start; i < end; i++) {
			Attendee a = filtered.get(i);
			tableModel.addRow(new Object[] { a.id, orDash(a.name), a.tier,
					a.checkedIn ? "Checked In" : "Not Checked In", orDash(a.time) });
		}

		if (filtered.isEmpty()) {
			lblEntryCount.setText("Showing 0 of " + allAttendees.size() + " entries");
		} else {
			lblEntryCount.setText("Showing " + (start + 1) + "-" + end + " of " + filtered.size() + " entries");
		}
		buildPagination();
	}

	private void buildPagination() {
		pnlPagination.removeAll();
		final int total = totalPages();

		pnlPagination.add(pageButton("\u2039", currentPage > 1, currentPage - 1, false));

		int prev = 0;
		for (int p = 1; p <= total; p++) {
			boolean near = Math.abs(p - currentPage) <= 1;
			boolean edge = (p == 1 || p == total);
			boolean startRun = (currentPage <= 3 && p <= 4);
			if (near || edge || startRun) {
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

	private JButton pageButton(String text, boolean enabled, final int targetPage, boolean active) {
		JButton b = new JButton(text);
		b.setFont(new Font("SansSerif", active ? Font.BOLD : Font.PLAIN, 11));
		b.setForeground(enabled ? TEXT : new Color(0xB0B5BF));
		b.setBackground(active ? ACTIVE_PAGE : PAGE_BG);
		b.setOpaque(active);
		b.setContentAreaFilled(active);
		b.setBorder(new EmptyBorder(4, 8, 4, 8));
		b.setFocusPainted(false);
		b.setEnabled(enabled);
		b.setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
		b.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				currentPage = Math.max(1, Math.min(targetPage, totalPages()));
				refreshPage();
			}
		});
		return b;
	}
}
