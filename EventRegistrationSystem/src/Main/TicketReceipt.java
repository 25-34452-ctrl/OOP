package Main;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

/**
 * Receipt shown after a ticket is purchased. Landscape layout, opens in full screen (no title
 * bar). The Ticket ID is big and highlighted because the attendee needs it at Event Login.
 * The receipt can be printed.
 */
public class TicketReceipt extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final Color TEAL = new Color(0x0E6F8E);
    private static final Color TEAL_DARK = new Color(0x0A4F66);
    private static final Color HIGHLIGHT = new Color(0xDFF1F6);
    private static final Color LINE = new Color(0xD5DAE3);
    private static final int CONTENT_WIDTH = 900;
    private static final int ID_BOX_WIDTH = 380;

    private final JFrame parent;
    private JPanel printArea; // the part of the screen that gets printed (no buttons)

    public TicketReceipt(JFrame parent, String ticketId, String name, String type, String eventLine) {
        super("Ticket Purchased");
        this.parent = parent;

        // Full screen: no title bar, covers the whole screen
        setUndecorated(true);
        setBounds(GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration().getBounds());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(Ui.BACKGROUND);
        center.add(buildContent(ticketId, name, type, eventLine));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BACKGROUND);
        root.add(center, BorderLayout.CENTER);
        root.add(buildBottomPanel(), BorderLayout.SOUTH);
        setContentPane(root);

        // Esc works the same as CONTINUE, since there is no X button in full screen
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        root.getActionMap().put("close", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                finish();
            }
        });

        // Alt+F4 also goes back to the purchase screen
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                finish();
            }
        });

        // Hide the purchase screen while the receipt is showing
        parent.setVisible(false);
    }

    private JPanel buildContent(String ticketId, String name, String type, String eventLine) {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("TICKET PURCHASED");
        title.setFont(Ui.font(Font.BOLD, 54));
        title.setForeground(Ui.TITLE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel note = new JLabel("Keep your ticket ID. You need it, with your name, at Event Login.");
        note.setFont(Ui.font(Font.PLAIN, 20));
        note.setForeground(Ui.SUBTITLE);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel card = buildCard(ticketId, name, type, eventLine);
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Title, note and card = what gets printed
        printArea = new JPanel();
        printArea.setOpaque(false);
        printArea.setLayout(new BoxLayout(printArea, BoxLayout.Y_AXIS));
        printArea.add(title);
        printArea.add(Box.createVerticalStrut(10));
        printArea.add(note);
        printArea.add(Box.createVerticalStrut(30));
        printArea.add(card);
        printArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton continueButton = Ui.button("CONTINUE", true);
        Ui.size(continueButton, CONTENT_WIDTH, 44);
        continueButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        continueButton.addActionListener(e -> finish());

        content.add(printArea);
        content.add(Box.createVerticalStrut(24));
        content.add(continueButton);
        return content;
    }

    // Bottom row: PRINT button in the lower right corner
    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 32, 0));
        bottom.setBackground(Ui.BACKGROUND);
        bottom.setBorder(new EmptyBorder(0, 0, 32, 0));

        JButton printButton = Ui.button("PRINT", false);
        printButton.setPreferredSize(new Dimension(96, 36));
        printButton.addActionListener(e -> printReceipt());

        bottom.add(printButton);
        return bottom;
    }

    // Wide card: ticket ID on the left, details on the right
    private JPanel buildCard(String ticketId, String name, String type, String eventLine) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(LINE));

        // Left: highlighted ticket ID, centered vertically
        JPanel left = new JPanel(new GridBagLayout());
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(24, 28, 24, 28));
        left.add(buildTicketIdBox(ticketId));

        // Right: details, with a thin divider on its left edge
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, LINE),
                new EmptyBorder(24, 32, 24, 28)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1;
        right.add(buildDetails(name, type, eventLine), gbc);

        card.add(left, BorderLayout.WEST);
        card.add(right, BorderLayout.CENTER);
        Ui.size(card, CONTENT_WIDTH, 230);
        return card;
    }

    // Big, highlighted Ticket ID
    private JPanel buildTicketIdBox(String ticketId) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(HIGHLIGHT);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TEAL, 2),
                new EmptyBorder(16, 20, 18, 20)));

        JLabel caption = new JLabel("TICKET ID");
        caption.setFont(Ui.font(Font.BOLD, 14));
        caption.setForeground(TEAL);
        caption.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel id = new JLabel(ticketId);
        id.setFont(Ui.font(Font.BOLD, 30));
        id.setForeground(TEAL_DARK);
        id.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(caption);
        box.add(Box.createVerticalStrut(6));
        box.add(id);
        Ui.size(box, ID_BOX_WIDTH, 110);
        return box;
    }

    private JPanel buildDetails(String name, String type, String eventLine) {
        JPanel details = new JPanel(new GridBagLayout());
        details.setOpaque(false);
        addRow(details, 0, "Name", name);
        addRow(details, 1, "Type", type);
        addRow(details, 2, "Event", eventLine);
        return details;
    }

    private void addRow(JPanel panel, int row, String labelText, String valueText) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(7, 0, 7, 24);

        JLabel label = new JLabel(labelText);
        label.setFont(Ui.font(Font.PLAIN, 17));
        label.setForeground(Ui.SUBTITLE);
        gbc.gridx = 0;
        panel.add(label, gbc);

        JLabel value = new JLabel("<html><body style='width: 380px'>" + escape(valueText) + "</body></html>");
        value.setFont(Ui.font(Font.BOLD, 18));
        value.setForeground(Ui.TITLE);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(7, 0, 7, 0);
        panel.add(value, gbc);
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // Opens the print dialog and prints the receipt in landscape, scaled to fit the page
    private void printReceipt() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Ticket Receipt");

        PageFormat pageFormat = job.defaultPage();
        pageFormat.setOrientation(PageFormat.LANDSCAPE);

        job.setPrintable((graphics, pf, pageIndex) -> {
            if (pageIndex > 0) {
                return Printable.NO_SUCH_PAGE;
            }
            double w = printArea.getWidth();
            double h = printArea.getHeight();
            double scale = Math.min(1.0,
                    Math.min(pf.getImageableWidth() / w, pf.getImageableHeight() / h));
            double x = pf.getImageableX() + (pf.getImageableWidth() - w * scale) / 2;
            double y = pf.getImageableY();

            Graphics2D g2 = (Graphics2D) graphics;
            g2.translate(x, y);
            g2.scale(scale, scale);
            printArea.printAll(g2);
            return Printable.PAGE_EXISTS;
        }, pageFormat);

        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Could not print the receipt: " + ex.getMessage(),
                        "Print Failed", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // Close the receipt and go back to the purchase screen
    private void finish() {
        parent.setVisible(true);
        dispose();
    }
}
