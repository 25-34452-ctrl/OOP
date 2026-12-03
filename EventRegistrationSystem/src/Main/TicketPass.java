package Main;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicComboBoxUI;

public class TicketPass extends JFrame {

    // ------------- Colors -------------
    private static final Color BACKGROUND = new Color(0xF8F9FB);
    private static final Color NAVY = new Color(0x101C4E);
    private static final Color DARK = new Color(0x1E293B);
    private static final Color GRAY = new Color(0x6B7280);
    private static final Color LINE = new Color(0xD9DEE8);
    private static final Color BLUE = new Color(0x2563EB);

    private static final int TICKET_W = 322;
    private static final int TICKET_H = 182;
    private static final int PER_PAGE = 2;

    private PassPreview attendeePreview;
    private PassPreview vipPreview;
    private JLabel attendeeCountLabel;
    private JLabel vipCountLabel;
    private JLabel pageInfoLabel;
    private JComboBox<String> ticketBox;
    private Booking booking;

    private final List<Integer> modes = new ArrayList<>();

    public TicketPass(Booking booking) {
        this();
        this.booking = booking;
        refresh();
    }

    public TicketPass() {
        setTitle("Ticket Portal - Ticket Passes");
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

        JLabel titleLabel = new JLabel("TICKET PASSES");
        titleLabel.setBounds(200, 56, 600, 34);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 21));
        titleLabel.setForeground(NAVY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Payment recorded. Print or save the attendee and VIP passes.");
        subtitleLabel.setBounds(200, 90, 600, 18);
        subtitleLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        subtitleLabel.setForeground(GRAY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(subtitleLabel);

        // -------------- Pass previews ---------------
        attendeePreview = new PassPreview();
        attendeePreview.setBounds(163, 138, 322, 182);
        contentPane.add(attendeePreview);

        vipPreview = new PassPreview();
        vipPreview.setBounds(509, 138, 322, 182);
        contentPane.add(vipPreview);

        attendeeCountLabel = new JLabel("");
        attendeeCountLabel.setBounds(163, 326, 300, 18);
        attendeeCountLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        attendeeCountLabel.setForeground(GRAY);
        contentPane.add(attendeeCountLabel);

        vipCountLabel = new JLabel("");
        vipCountLabel.setBounds(509, 326, 300, 18);
        vipCountLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        vipCountLabel.setForeground(GRAY);
        contentPane.add(vipCountLabel);

        // --------------- Ticket selection ---------------
        JLabel ticketLabel = new JLabel("Tickets to print or save");
        ticketLabel.setBounds(163, 364, 180, 28);
        ticketLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        ticketLabel.setForeground(DARK);
        contentPane.add(ticketLabel);

        ticketBox = new JComboBox<>();
        ticketBox.setModel(new DefaultComboBoxModel<>(new String[] {"All tickets"}));
        ticketBox.setBounds(364, 364, 247, 28);
        ticketBox.setFont(new Font("Poppins", Font.PLAIN, 11));
        ticketBox.setForeground(DARK);
        ticketBox.setBackground(Color.WHITE);
        styleCombo(ticketBox);
        contentPane.add(ticketBox);

        ticketBox.addActionListener(e -> updatePageInfo());

        pageInfoLabel = new JLabel("");
        pageInfoLabel.setBounds(364, 395, 300, 18);
        pageInfoLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        pageInfoLabel.setForeground(GRAY);
        contentPane.add(pageInfoLabel);

        // -------------- Buttons ---------------
        JButton newButton = new JButton("NEW RESERVATION");
        newButton.setBounds(36, 500, 136, 32);
        newButton.setMargin(new Insets(0, 0, 0, 0));
        newButton.setFont(new Font("Poppins", Font.BOLD, 10));
        newButton.setContentAreaFilled(false);
        newButton.setOpaque(true);
        newButton.setFocusPainted(false);
        newButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        newButton.setBackground(Color.WHITE);
        newButton.setForeground(DARK);
        newButton.setBorder(BorderFactory.createLineBorder(LINE));
        newButton.addActionListener(e -> startNewReservation());
        contentPane.add(newButton);

        JButton printButton = new JButton("PRINT TICKETS");
        printButton.setBounds(696, 500, 124, 32);
        printButton.setMargin(new Insets(0, 0, 0, 0));
        printButton.setFont(new Font("Poppins", Font.BOLD, 10));
        printButton.setContentAreaFilled(false);
        printButton.setOpaque(true);
        printButton.setFocusPainted(false);
        printButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        printButton.setBackground(Color.WHITE);
        printButton.setForeground(DARK);
        printButton.setBorder(BorderFactory.createLineBorder(LINE));
        printButton.addActionListener(e -> printTickets());
        contentPane.add(printButton);

        JButton saveButton = new JButton("SAVE AS PDF");
        saveButton.setBounds(832, 500, 132, 32);
        saveButton.setMargin(new Insets(0, 0, 0, 0));
        saveButton.setFont(new Font("Poppins", Font.BOLD, 10));
        saveButton.setContentAreaFilled(false);
        saveButton.setOpaque(true);
        saveButton.setFocusPainted(false);
        saveButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveButton.setBackground(BLUE);
        saveButton.setForeground(Color.WHITE);
        saveButton.setBorder(BorderFactory.createEmptyBorder());
        saveButton.addActionListener(e -> savePdf());
        contentPane.add(saveButton);

        pack();
        setLocationRelativeTo(null);
    }

    private static class Ticket {
        String title;   
        String event;
        String client;
        String date;
        String time;
        String tier;
        String passId;
    }

    private Ticket makeTicket(boolean vip, int number) {
        Ticket t = new Ticket();
        t.title = vip ? "VIP PASS" : "ATTENDEE PASS";
        t.event = nz(booking.eventType);
        t.client = nz(booking.clientName);
        t.date = booking.date == null ? "" : booking.date.format(Booking.DATE_FORMAT);
        t.time = booking.startTime == null ? "" : booking.timeRange();
        String tierName = Booking.TIERS[booking.tier];
        t.tier = vip ? tierName + " + VIP access" : tierName;
        t.passId = String.format(Locale.US, "%s-%s%03d", booking.id, vip ? "V" : "A", number);
        return t;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private List<Ticket> selectedTickets() {
        List<Ticket> list = new ArrayList<>();
        if (booking == null) return list;

        int idx = ticketBox.getSelectedIndex();
        int mode = (idx >= 0 && idx < modes.size()) ? modes.get(idx) : 0;

        if (mode == 0 || mode == 1) {
            for (int i = 1; i <= booking.attendees; i++) list.add(makeTicket(false, i));
        }
        if (mode == 0 || mode == 2) {
            for (int i = 1; i <= booking.vips; i++) list.add(makeTicket(true, i));
        }
        return list;
    }

    private int pageCount(int tickets) {
        return (tickets + PER_PAGE - 1) / PER_PAGE;
    }

    // ---------------- Screen updates ---------------
    private void refresh() {
        if (booking == null) return;

        // previews
        attendeePreview.setTicket(booking.attendees > 0 ? makeTicket(false, 1) : null);
        vipPreview.setTicket(booking.vips > 0 ? makeTicket(true, 1) : null);

        attendeeCountLabel.setText(booking.attendees > 0
                ? "Preview: attendee 1 of " + booking.attendees : "No attendee passes");
        vipCountLabel.setText(booking.vips > 0
                ? "Preview: VIP 1 of " + booking.vips : "No VIP passes");

        int total = booking.attendees + booking.vips;
        List<String> items = new ArrayList<>();
        List<Integer> newModes = new ArrayList<>();
        items.add("All " + total + " tickets");
        newModes.add(0);
        if (booking.attendees > 0 && booking.vips > 0) {
            items.add("Attendee tickets only (" + booking.attendees + ")");
            newModes.add(1);
            items.add("VIP tickets only (" + booking.vips + ")");
            newModes.add(2);
        }
        modes.clear();
        modes.addAll(newModes);
        ticketBox.setModel(new DefaultComboBoxModel<>(items.toArray(new String[0])));
        ticketBox.setSelectedIndex(0);

        updatePageInfo();
    }

    private void updatePageInfo() {
        if (booking == null) {
            pageInfoLabel.setText("");
            return;
        }
        int count = selectedTickets().size();
        int pages = pageCount(count);
        pageInfoLabel.setText("A4  \u00B7  " + PER_PAGE + " tickets per page  \u00B7  "
                + pages + (pages == 1 ? " page" : " pages"));
    }

    private void styleCombo(JComboBox<String> box) {
        box.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton("v");
                arrow.setFont(new Font("Poppins", Font.PLAIN, 11));
                arrow.setForeground(GRAY);
                arrow.setBackground(new Color(0xF3F4F6));
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setFocusPainted(false);
                return arrow;
            }
        });
        box.setBorder(new RoundedBorder(LINE, 10));
    }

    private void startNewReservation() {
        dispose();
        new FrontDesk().setVisible(true);
    }

    // -------------- Print -------------
    private Printable buildPrintable(List<Ticket> tickets) {
        return (graphics, pf, pageIndex) -> {
            if (pageIndex >= pageCount(tickets.size())) {
                return Printable.NO_SUCH_PAGE;
            }
            Graphics2D g2 = (Graphics2D) graphics;
            g2.translate(pf.getImageableX(), pf.getImageableY());

            int w = (int) pf.getImageableWidth();
            int h = w * TICKET_H / TICKET_W;
            int gap = 24;

            for (int k = 0; k < PER_PAGE; k++) {
                int index = pageIndex * PER_PAGE + k;
                if (index >= tickets.size()) break;
                Graphics2D tg = (Graphics2D) g2.create();
                tg.translate(0, k * (h + gap));
                drawTicket(tg, tickets.get(index), w, h);
                tg.dispose();
            }
            return Printable.PAGE_EXISTS;
        };
    }

    private void printTickets() {
        List<Ticket> tickets = selectedTickets();
        if (tickets.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no tickets to print.",
                    "Print tickets", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Tickets " + booking.id);

        PageFormat pf = job.defaultPage();
        Paper paper = new Paper();
        paper.setSize(595.28, 841.89); // A4
        paper.setImageableArea(36, 36, 523.28, 769.89);
        pf.setPaper(paper);

        job.setPrintable(buildPrintable(tickets), pf);

        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Printing failed: " + ex.getMessage(),
                        "Print tickets", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ------------ Save as PDF ----------
    private void savePdf() {
        List<Ticket> tickets = selectedTickets();
        if (tickets.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no tickets to save.",
                    "Save as PDF", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save tickets as PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF file (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("Tickets-" + booking.id + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.US).endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                "This file already exists. Replace it?", "Save as PDF",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            writePdf(file, tickets);
            JOptionPane.showMessageDialog(this, "Saved: " + file.getAbsolutePath(),
                    "Save as PDF", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save the PDF: " + ex.getMessage(),
                    "Save as PDF", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    /**Draws one A4 page(2 tickets) as an image*/
    private BufferedImage renderPage(List<Ticket> tickets, int pageIndex) {
        int pageW = 1240;  
        int pageH = 1754;
        int margin = 76;
        int w = pageW - 2 * margin;
        int h = w * TICKET_H / TICKET_W;
        int gap = 50;

        BufferedImage img = new BufferedImage(pageW, pageH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, pageW, pageH);

        for (int k = 0; k < PER_PAGE; k++) {
            int index = pageIndex * PER_PAGE + k;
            if (index >= tickets.size()) break;
            Graphics2D tg = (Graphics2D) g2.create();
            tg.translate(margin, margin + k * (h + gap));
            drawTicket(tg, tickets.get(index), w, h);
            tg.dispose();
        }
        g2.dispose();
        return img;
    }

    /** Writes a simple PDF, one JPEG image per A4 page */
    private void writePdf(File file, List<Ticket> tickets) throws IOException {
        int pages = pageCount(tickets.size());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        pdfWrite(out, "%PDF-1.4\n");

        offsets.add(out.size());
        pdfWrite(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pages; i++) {
            kids.append(3 + i * 3).append(" 0 R ");
        }
        offsets.add(out.size());
        pdfWrite(out, "2 0 obj\n<< /Type /Pages /Kids [" + kids + "] /Count " + pages + " >>\nendobj\n");

        for (int i = 0; i < pages; i++) {
            int pageObj = 3 + i * 3;
            int contentObj = pageObj + 1;
            int imageObj = pageObj + 2;

            BufferedImage img = renderPage(tickets, i);
            ByteArrayOutputStream jpg = new ByteArrayOutputStream();
            ImageIO.write(img, "jpg", jpg);
            byte[] jpgBytes = jpg.toByteArray();

            offsets.add(out.size());
            pdfWrite(out, pageObj + " 0 obj\n<< /Type /Page /Parent 2 0 R "
                    + "/MediaBox [0 0 595.28 841.89] /Contents " + contentObj + " 0 R "
                    + "/Resources << /XObject << /Im0 " + imageObj + " 0 R >> >> >>\nendobj\n");

            String content = "q 595.28 0 0 841.89 0 0 cm /Im0 Do Q";
            offsets.add(out.size());
            pdfWrite(out, contentObj + " 0 obj\n<< /Length " + content.length()
                    + " >>\nstream\n" + content + "\nendstream\nendobj\n");

            offsets.add(out.size());
            pdfWrite(out, imageObj + " 0 obj\n<< /Type /XObject /Subtype /Image /Width "
                    + img.getWidth() + " /Height " + img.getHeight()
                    + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length "
                    + jpgBytes.length + " >>\nstream\n");
            out.write(jpgBytes);
            pdfWrite(out, "\nendstream\nendobj\n");
        }

        int xrefPos = out.size();
        int objectCount = offsets.size() + 1;
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(objectCount).append("\n");
        xref.append("0000000000 65535 f \n");
        for (int offset : offsets) {
            xref.append(String.format(Locale.US, "%010d 00000 n \n", offset));
        }
        xref.append("trailer\n<< /Size ").append(objectCount).append(" /Root 1 0 R >>\n");
        xref.append("startxref\n").append(xrefPos).append("\n%%EOF\n");
        pdfWrite(out, xref.toString());

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(out.toByteArray());
        }
    }

    private void pdfWrite(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }

    // ---------- Drawing a ticket -------------
    /** Draws a ticket into a w x h area */
    private static void drawTicket(Graphics2D g, Ticket t, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.scale(w / (double) TICKET_W, h / (double) TICKET_H);

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, TICKET_W - 1, TICKET_H - 1, 10, 10);
        g2.setColor(LINE);
        g2.drawRoundRect(0, 0, TICKET_W - 1, TICKET_H - 1, 10, 10);

        if (t == null) {
            g2.dispose();
            return;
        }

        //Title
        g2.setFont(new Font("Poppins", Font.BOLD, 17));
        g2.setColor(NAVY);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(t.title, (TICKET_W - fm.stringWidth(t.title)) / 2, 32);

        // Event name
        g2.setFont(new Font("Poppins", Font.BOLD, 13));
        g2.setColor(DARK);
        g2.drawString(t.event, 22, 58);

        // Details
        g2.setFont(new Font("Poppins", Font.PLAIN, 10));
        g2.setColor(DARK);
        g2.drawString("Client: " + t.client, 22, 80);
        g2.drawString("Date: " + t.date, 22, 98);
        g2.drawString("Time: " + t.time, 22, 116);
        g2.drawString("Tier: " + t.tier, 22, 134);

        // Pass ID
        g2.setFont(new Font("Poppins", Font.BOLD, 11));
        g2.setColor(NAVY);
        g2.drawString("Pass ID: " + t.passId, 22, 166);

        g2.dispose();
    }

    private static class PassPreview extends JPanel {
        private Ticket ticket;

        PassPreview() {
            setOpaque(false);
        }

        void setTicket(Ticket ticket) {
            this.ticket = ticket;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            drawTicket((Graphics2D) g, ticket, getWidth(), getHeight());
        }
    }

    private static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int arc;

        RoundedBorder(Color color, int arc) {
            this.color = color;
            this.arc = arc;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, arc, arc);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 6, 2, 1);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TicketPass().setVisible(true));
    }

	public void open(Booking booking2) {
		// TODO Auto-generated method stub
	}
}