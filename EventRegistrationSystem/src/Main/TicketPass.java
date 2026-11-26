package Main;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;

public class TicketPass extends JFrame {

    private static final Color BACKGROUND = new Color(0xF8F9FB);
    private static final Color NAVY = new Color(0x101C4E);
    private static final Color DARK = new Color(0x1E293B);
    private static final Color GRAY = new Color(0x6B7280);
    private static final Color LINE = new Color(0xD9DEE8);
    private static final Color BLUE = new Color(0x2563EB);

    private PassPreview attendeePreview;
    private PassPreview vipPreview;
    private JLabel attendeeCountLabel;
    private JLabel vipCountLabel;
    private JLabel pageInfoLabel;
    private JComboBox<String> ticketBox;

    private Booking booking;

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

        JLabel ticketLabel = new JLabel("Tickets to print or save");
        ticketLabel.setBounds(163, 364, 180, 28);
        ticketLabel.setFont(new Font("Poppins", Font.BOLD, 11));
        ticketLabel.setForeground(DARK);
        contentPane.add(ticketLabel);

        ticketBox = new JComboBox<>();
        ticketBox.setModel(new DefaultComboBoxModel<>(new String[] {"All tickets"}));
        ticketBox.setBounds(364, 364, 247, 28);
        ticketBox.setFont(new Font("Poppins", Font.PLAIN, 11));
        ticketBox.setBackground(Color.WHITE);
        contentPane.add(ticketBox);

        ticketBox.addActionListener(e -> updatePageInfo());

        pageInfoLabel = new JLabel("");
        pageInfoLabel.setBounds(364, 395, 300, 18);
        pageInfoLabel.setFont(new Font("Poppins", Font.PLAIN, 10));
        pageInfoLabel.setForeground(GRAY);
        contentPane.add(pageInfoLabel);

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
        saveButton.setBorderPainted(false);
        saveButton.addActionListener(e -> savePdf());
        contentPane.add(saveButton);


        pack();
        setLocationRelativeTo(null);
    }

    /** Called after the payment is confirmed. */
    public void open(Booking booking) {
        this.booking = booking;
        ticketBox.setModel(new DefaultComboBoxModel<>(new String[] {
            "All " + (booking.attendees + booking.vips) + " tickets",
            "Attendee passes only (" + booking.attendees + ")",
            "VIP passes only (" + booking.vips + ")"}));
        attendeePreview.pass = booking.attendees > 0 ? new Pass(false, 1) : null;
        vipPreview.pass = booking.vips > 0 ? new Pass(true, 1) : null;
        attendeeCountLabel.setText(booking.attendees > 0
                ? "Preview: attendee 1 of " + booking.attendees : "No attendee passes");
        vipCountLabel.setText(booking.vips > 0
                ? "Preview: VIP 1 of " + booking.vips : "No VIP passes");
        updatePageInfo();
        setVisible(true);
    }

    private void startNewReservation() {
        for (Window window : Window.getWindows()) {
            window.dispose(); // close the finished screens
        }
        new FrontDesk().setVisible(true);
    }

    private List<Pass> selectedPasses() {
        int choice = ticketBox.getSelectedIndex();
        List<Pass> passes = new ArrayList<>();
        if (choice != 2) {
            for (int i = 1; i <= booking.attendees; i++) {
                passes.add(new Pass(false, i));
            }
        }
        if (choice != 1) {
            for (int i = 1; i <= booking.vips; i++) {
                passes.add(new Pass(true, i));
            }
        }
        return passes;
    }

    private void updatePageInfo() {
        int pages = (selectedPasses().size() + 1) / 2;
        pageInfoLabel.setText("A4 · 2 tickets per page · " + pages
                + (pages == 1 ? " page" : " pages"));
    }

    private void printTickets() {
        List<Pass> passes = selectedPasses();
        if (passes.isEmpty()) {
            warn("There are no tickets in this selection.");
            return;
        }
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Tickets " + booking.id);
        PageFormat format = job.defaultPage();
        Paper a4 = new Paper();
        a4.setSize(595, 842);
        a4.setImageableArea(20, 20, 555, 802);
        format.setPaper(a4);
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex >= (passes.size() + 1) / 2) {
                return Printable.NO_SUCH_PAGE;
            }
            drawPage((Graphics2D) graphics, passes, pageIndex);
            return Printable.PAGE_EXISTS;
        }, format);
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                warn("Printing failed: " + ex.getMessage());
            }
        }
    }

    private void savePdf() {
        List<Pass> passes = selectedPasses();
        if (passes.isEmpty()) {
            warn("There are no tickets in this selection.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Tickets-" + booking.id + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getPath() + ".pdf");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this, "Replace the existing file?",
                "Save as PDF", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            writePdf(file, passes);
            JOptionPane.showMessageDialog(this, "PDF saved:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            warn("Could not save the PDF: " + ex.getMessage());
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    /** Draws one A4 page (595 x 842 points) holding up to two tickets. */
    private void drawPage(Graphics2D g, List<Pass> passes, int pageIndex) {
        for (int slot = 0; slot < 2; slot++) {
            int index = pageIndex * 2 + slot;
            if (index < passes.size()) {
                Graphics2D ticket = (Graphics2D) g.create();
                ticket.translate(75, 100 + slot * 360);
                ticket.scale(445.0 / 322, 445.0 / 322);
                drawPass(ticket, passes.get(index));
                ticket.dispose();
            }
        }
    }

    /** Draws a ticket in a 322 x 182 area. Used by the preview, printer and PDF. */
    private void drawPass(Graphics2D g, Pass pass) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 322, 182);
        g.setColor(LINE);
        g.drawRect(0, 0, 321, 181);

        String title = pass.vip ? "VIP PASS" : "ATTENDEE PASS";
        g.setColor(NAVY);
        g.setFont(poppins(Font.BOLD, 15));
        g.drawString(title, (322 - g.getFontMetrics().stringWidth(title)) / 2, 28);

        g.setColor(DARK);
        fitText(g, booking.eventType, Font.BOLD, 12, 52);
        fitText(g, "Client: " + booking.clientName, Font.PLAIN, 10, 72);
        fitText(g, "Date: " + booking.date.format(Booking.DATE_FORMAT), Font.PLAIN, 10, 91);
        fitText(g, "Time: " + booking.timeRange(), Font.PLAIN, 10, 110);
        fitText(g, "Tier: " + Booking.TIERS[booking.tier]
                + (pass.vip ? " + VIP access" : ""), Font.PLAIN, 10, 129);
        g.setColor(NAVY);
        fitText(g, "Pass ID: " + booking.id + String.format("-%s%03d",
                pass.vip ? "V" : "A", pass.number), Font.BOLD, 11, 160);
    }

    /** Shrinks long text so it stays inside the ticket. */
    private void fitText(Graphics2D g, String text, int style, int size, int y) {
        Font f = poppins(style, size);
        int width = g.getFontMetrics(f).stringWidth(text);
        if (width > 292) {
            f = f.deriveFont(size * 292f / width);
        }
        g.setFont(f);
        g.drawString(text, 15, y);
    }

    /** Writes a simple PDF (one picture per page), so no extra library is needed. */
    private void writePdf(File file, List<Pass> passes) throws IOException {
        int pages = (passes.size() + 1) / 2;
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        write(pdf, "%PDF-1.4\n");

        offsets.add(pdf.size());
        write(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pages; i++) {
            kids.append(3 + i * 3).append(" 0 R ");
        }
        offsets.add(pdf.size());
        write(pdf, "2 0 obj\n<< /Type /Pages /Count " + pages + " /Kids [" + kids + "] >>\nendobj\n");

        for (int i = 0; i < pages; i++) {
            int pageId = 3 + i * 3;
            BufferedImage image = new BufferedImage(1240, 1754, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, 1240, 1754);
            g.scale(1240 / 595.0, 1754 / 842.0);
            drawPage(g, passes, i);
            g.dispose();
            ByteArrayOutputStream jpg = new ByteArrayOutputStream();
            ImageIO.write(image, "jpg", jpg);

            offsets.add(pdf.size());
            write(pdf, pageId + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842]"
                    + " /Resources << /XObject << /Im0 " + (pageId + 2) + " 0 R >> >>"
                    + " /Contents " + (pageId + 1) + " 0 R >>\nendobj\n");

            String content = "q 595 0 0 842 0 0 cm /Im0 Do Q";
            offsets.add(pdf.size());
            write(pdf, (pageId + 1) + " 0 obj\n<< /Length " + content.length()
                    + " >>\nstream\n" + content + "\nendstream\nendobj\n");

            offsets.add(pdf.size());
            write(pdf, (pageId + 2) + " 0 obj\n<< /Type /XObject /Subtype /Image /Width 1240"
                    + " /Height 1754 /ColorSpace /DeviceRGB /BitsPerComponent 8"
                    + " /Filter /DCTDecode /Length " + jpg.size() + " >>\nstream\n");
            jpg.writeTo(pdf);
            write(pdf, "\nendstream\nendobj\n");
        }

        int xref = pdf.size();
        write(pdf, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int offset : offsets) {
            write(pdf, String.format("%010d 00000 n \n", offset));
        }
        write(pdf, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n"
                + xref + "\n%%EOF");

        try (OutputStream out = new FileOutputStream(file)) {
            pdf.writeTo(out);
        }
    }

    private static void write(OutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.US_ASCII));
    }

    private static Font poppins(int style, int size) {
        return new Font("Poppins", style, size);
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    /** One ticket: attendee or VIP, with its number. */
    private static class Pass {
        final boolean vip;
        final int number;

        Pass(boolean vip, int number) {
            this.vip = vip;
            this.number = number;
        }
    }

    private class PassPreview extends JPanel {
        Pass pass;

        PassPreview() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (pass != null && booking != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                drawPass(g2, pass);
                g2.dispose();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TicketPass().setVisible(true));
    }
}
