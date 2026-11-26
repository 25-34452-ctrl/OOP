package Main;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Payment extends JFrame {

    private static final Color BACKGROUND = new Color(0xF8F9FB);
    private static final Color NAVY = new Color(0x101C4E);
    private static final Color DARK = new Color(0x1E293B);
    private static final Color GRAY = new Color(0x6B7280);
    private static final Color LINE = new Color(0xD9DEE8);
    private static final Color BLUE = new Color(0x2563EB);

    private JLabel bookingLabel;
    private JComboBox<String> tierBox;
    private JTable priceTable;
    private JLabel totalLabel;

    private JFrame previous;
    private Booking booking = new Booking();
    private PaymentConfirmation confirmationWindow;

    public Payment() {
        setTitle("Ticket Portal - Payment");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(BACKGROUND);
        contentPane.setPreferredSize(new Dimension(1000, 560));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        JLabel headerLabel = new JLabel("FRONT DESK");
        headerLabel.setBounds(36, 24, 220, 30);
        headerLabel.setFont(new Font("Poppins", Font.BOLD, 20));
        headerLabel.setForeground(DARK);
        contentPane.add(headerLabel);

        JLabel titleLabel = new JLabel("PAYMENT");
        titleLabel.setBounds(200, 54, 600, 34);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 24));
        titleLabel.setForeground(NAVY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Select a ticket tier and payment method.");
        subtitleLabel.setBounds(200, 90, 600, 18);
        subtitleLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        subtitleLabel.setForeground(GRAY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(subtitleLabel);

        bookingLabel = new JLabel("");
        bookingLabel.setBounds(170, 130, 600, 20);
        bookingLabel.setFont(new Font("Poppins", Font.PLAIN, 12));
        bookingLabel.setForeground(GRAY);
        contentPane.add(bookingLabel);

        JLabel tierLabel = new JLabel("Ticket tier");
        tierLabel.setBounds(170, 178, 150, 30);
        tierLabel.setFont(new Font("Poppins", Font.BOLD, 12));
        tierLabel.setForeground(DARK);
        contentPane.add(tierLabel);

        tierBox = new JComboBox<>();
        tierBox.setBounds(353, 176, 476, 32);
        tierBox.setFont(new Font("Poppins", Font.PLAIN, 12));
        tierBox.setBackground(Color.WHITE);
        tierBox.setForeground(DARK);
        tierBox.setUI(new FlatComboUI());
        tierBox.setBorder(BorderFactory.createLineBorder(LINE));
        tierBox.setFocusable(false);
        contentPane.add(tierBox);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBounds(170, 238, 659, 146);
        scrollPane.setBorder(BorderFactory.createLineBorder(LINE));
        contentPane.add(scrollPane);

        priceTable = new JTable();
        priceTable.setModel(new DefaultTableModel(new Object[][] {
                {null, null, null, null}, {null, null, null, null}, {null, null, null, null}},
                new String[] {"Pass type", "Quantity", "Price per pass", "Amount"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        priceTable.setFont(new Font("Poppins", Font.PLAIN, 11));
        priceTable.setForeground(DARK);
        priceTable.setRowHeight(36);
        priceTable.setGridColor(LINE);
        priceTable.setFocusable(false);
        priceTable.setRowSelectionAllowed(false);
        priceTable.getTableHeader().setFont(new Font("Poppins", Font.BOLD, 11));
        priceTable.getTableHeader().setBackground(new Color(0xEFF5FF));
        priceTable.getTableHeader().setPreferredSize(new Dimension(659, 36));
        priceTable.getTableHeader().setReorderingAllowed(false);
        priceTable.getColumnModel().getColumn(0).setPreferredWidth(270);
        priceTable.getColumnModel().getColumn(1).setPreferredWidth(88);
        priceTable.getColumnModel().getColumn(2).setPreferredWidth(146);
        priceTable.getColumnModel().getColumn(3).setPreferredWidth(155);
        priceTable.setIntercellSpacing(new Dimension(0, 0));
        priceTable.setShowGrid(false);
        priceTable.setDefaultRenderer(Object.class, new CellStyle(false));
        priceTable.getTableHeader().setDefaultRenderer(new CellStyle(true));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setViewportView(priceTable);

        JLabel vipNoteLabel = new JLabel("");
        vipNoteLabel.setBounds(170, 390, 450, 18);
        vipNoteLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        vipNoteLabel.setForeground(GRAY);
        contentPane.add(vipNoteLabel);

        vipNoteLabel.setText(Booking.rich("VIP Prices: Basic " + Booking.peso(Booking.VIP_PRICES[0])
                + "  |  Standard " + Booking.peso(Booking.VIP_PRICES[1])
                + "  |  Premium " + Booking.peso(Booking.VIP_PRICES[2])));

        totalLabel = new JLabel("TOTAL PAYMENT:");
        totalLabel.setBounds(372, 404, 400, 26);
        totalLabel.setFont(new Font("Poppins", Font.BOLD, 17));
        totalLabel.setForeground(NAVY);
        contentPane.add(totalLabel);

        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton backButton = new JButton("BACK");
        backButton.setBounds(36, 501, 88, 32);
        backButton.setMargin(new Insets(0, 0, 0, 0));
        backButton.setFont(new Font("Poppins", Font.BOLD, 11));
        backButton.setContentAreaFilled(false);
        backButton.setOpaque(true);
        backButton.setFocusPainted(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.setBackground(Color.WHITE);
        backButton.setForeground(DARK);
        backButton.setBorder(BorderFactory.createLineBorder(LINE));
        backButton.addActionListener(e -> goBack());
        contentPane.add(backButton);

        JButton nextButton = new JButton("NEXT");
        nextButton.setBounds(854, 501, 109, 32);
        nextButton.setMargin(new Insets(0, 0, 0, 0));
        nextButton.setFont(new Font("Poppins", Font.BOLD, 11));
        nextButton.setContentAreaFilled(false);
        nextButton.setOpaque(true);
        nextButton.setFocusPainted(false);
        nextButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextButton.setBackground(BLUE);
        nextButton.setForeground(Color.WHITE);
        nextButton.setBorderPainted(false);
        nextButton.addActionListener(e -> submitPayment());
        contentPane.add(nextButton);

        for (int i = 0; i < Booking.TIERS.length; i++) {
            tierBox.addItem(Booking.rich(Booking.TIERS[i] + " \u2013 "
                    + Booking.peso(Booking.PACKAGE_PRICES[i]) + ".00"));
        }
        tierBox.setSelectedIndex(booking.tier);
        tierBox.addActionListener(e -> updatePrices());

        pack();
        setLocationRelativeTo(null);
    }

    /** Called by the previous screen to pass along the booking. */
    public void open(JFrame previous, Booking booking) {
        this.previous = previous;
        this.booking = booking;
        updatePrices();
        setVisible(true);
    }

    private void goBack() {
        setVisible(false);
        previous.setVisible(true);
    }

    private void updatePrices() {
        booking.tier = tierBox.getSelectedIndex();
        String name = Booking.TIERS[booking.tier];
        int packagePrice = Booking.PACKAGE_PRICES[booking.tier];
        int vipPrice = Booking.VIP_PRICES[booking.tier];
        Object[][] rows = {
            {name + " package", 1, Booking.peso(packagePrice), Booking.peso(packagePrice)},
            {name + " attendee", booking.attendees,
                Booking.peso(0) + " (inclusion)", Booking.peso(0)},
            {name + " VIP", booking.vips, Booking.peso(vipPrice),
                Booking.peso((long) booking.vips * vipPrice)}
        };
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length; c++) {
                priceTable.setValueAt(Booking.rich(String.valueOf(rows[r][c])), r, c);
            }
        }
        totalLabel.setText(Booking.rich("TOTAL PAYMENT:  " + Booking.peso(booking.total())));
        bookingLabel.setText(booking.clientName + "  \u00B7  Booking " + booking.id);
    }

    private void submitPayment() {
        if (confirmationWindow == null) {
            confirmationWindow = new PaymentConfirmation();
        }
        setVisible(false);
        confirmationWindow.open(this, booking);
    }

    /** Left-aligned table cells with thin lines, like the design. */
    private static class CellStyle extends DefaultTableCellRenderer {
        private final boolean header;

        CellStyle(boolean header) {
            this.header = header;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setOpaque(true);
            setFont(new Font("Poppins", header ? Font.BOLD : Font.PLAIN, 11));
            setForeground(DARK);
            setBackground(header ? new Color(0xEFF5FF) : Color.WHITE);
            boolean centered = !header && column == 1; // quantity numbers
            setHorizontalAlignment(centered ? SwingConstants.CENTER : SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, column == 3 ? 0 : 1, LINE),
                    BorderFactory.createEmptyBorder(0, centered ? 4 : 11, 0, 4)));
            return this;
        }
    }

    /** White dropdown with a light "v" button. */
    private static class FlatComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton arrow = new JButton("v");
            arrow.setFont(new Font("Poppins", Font.PLAIN, 11));
            arrow.setForeground(GRAY);
            arrow.setBackground(new Color(0xF1F5F9));
            arrow.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, LINE));
            arrow.setContentAreaFilled(false);
            arrow.setOpaque(true);
            arrow.setFocusPainted(false);
            return arrow;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean focus) {
            g.setColor(Color.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected Insets getInsets() {
            return new Insets(1, 10, 1, 1);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Payment().setVisible(true));
    }
}
