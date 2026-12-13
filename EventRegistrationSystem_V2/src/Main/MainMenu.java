package Main;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainMenu extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;

    // ---------- Scaling (so the menu fills the window in full screen) ----------
    private static final double DESIGN_W = 1000, DESIGN_H = 560;
    private double scale = 1, offX = 0, offY = 0;
    private JPanel leftPanel;
    private boolean fullScreen = false;

    private static class Item {
        final java.awt.Component c;
        final java.awt.Rectangle base;   // null = only the font is scaled
        final Font baseFont;
        final boolean anchorRight;
        Item(java.awt.Component c, java.awt.Rectangle base, boolean anchorRight) {
            this.c = c; this.base = base; this.anchorRight = anchorRight;
            this.baseFont = c.getFont();
        }
    }
    private final List<Item> items = new ArrayList<>();

    private void register(java.awt.Component c, boolean withBounds, boolean anchorRight) {
        items.add(new Item(c, withBounds ? c.getBounds() : null, anchorRight));
    }

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    MainMenu frame = new MainMenu();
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
    public MainMenu() {
        setTitle("Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new Dimension(800, 480));
        setBounds(100, 100, 1016, 599);

        contentPane = new JPanel();
        contentPane.setBackground(new Color(0xF8FAFC));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ---------- Left side (gradient + illustration) ----------
        leftPanel = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int h = Math.max(getHeight(), 1);
                g2.setPaint(new LinearGradientPaint(
                        0, 0, 0, h,
                        new float[] { 0f, 0.4f, 1f },
                        new Color[] { new Color(0x0B2540), new Color(0x2F8C96), new Color(0x0B2A45) }));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.translate(offX, offY);
                g2.scale(scale, scale);
                drawIllustration(g2);
                g2.dispose();
            }
        };
        leftPanel.setBounds(0, 0, 400, 560);
        leftPanel.setLayout(null);
        contentPane.add(leftPanel);

        JLabel leftTitle = new JLabel("Main Menu");
        leftTitle.setBounds(36, 438, 330, 36);
        leftTitle.setFont(new Font("Poppins", Font.BOLD, 24));
        leftTitle.setForeground(Color.WHITE);
        leftPanel.add(leftTitle);

        JLabel leftText = new JLabel("<html>Manage your reservation<br>system efficiently.</html>");
        leftText.setVerticalAlignment(SwingConstants.TOP);
        leftText.setBounds(36, 476, 330, 44);
        leftText.setFont(new Font("Poppins", Font.PLAIN, 11));
        leftText.setForeground(new Color(0xE2E8F0));
        leftPanel.add(leftText);

        // ---------- Right side ----------
        JLabel headingLabel = new JLabel("MAIN MENU");
        headingLabel.setBounds(502, 90, 460, 50);
        headingLabel.setFont(new Font("Poppins", Font.BOLD, 32));
        headingLabel.setForeground(new Color(0x111827));
        contentPane.add(headingLabel);

        JLabel subheadingLabel = new JLabel("What would you like to do?");
        subheadingLabel.setBounds(502, 142, 460, 24);
        subheadingLabel.setFont(new Font("Poppins", Font.PLAIN, 14));
        subheadingLabel.setForeground(new Color(0x6B7280));
        contentPane.add(subheadingLabel);

        // ---------- Menu buttons ----------
        // Admin: plain text link in the upper right corner (no box)
        contentPane.add(adminLink());

        // Event Login: the big main button
        contentPane.add(menuButton("Event Login", "Attendee ticket ID and name",
                502, 195, 370, 120, 22, 13,
                0x258F7C, 0x1D7767, () -> open(new EventLogin())));
        // Add Event and Ticket Purchase: small, side by side below
        contentPane.add(menuButton("Add Event", "Reserve a package<br>and set the tickets",
                502, 333, 178, 86, 14, 10,
                0x0B6E8A, 0x095A72, () -> open(new ClientInformation())));
        contentPane.add(menuButton("Ticket Purchase", "Buy a VIP or Basic ticket",
                694, 333, 178, 86, 14, 10,
                0x2A7AA8, 0x226288, () -> open(new TicketPurchase())));

        register(leftTitle, true, false);
        register(leftText, true, false);
        register(headingLabel, true, false);
        register(subheadingLabel, true, false);

        contentPane.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                relayout();
            }
        });
        installFullScreenKeys();
        setExtendedState(JFrame.MAXIMIZED_BOTH); // open maximized

        setLocationRelativeTo(null);
    }

    /** Scales and centers the whole menu to fit the current window size. */
    private void relayout() {
        int w = contentPane.getWidth(), h = contentPane.getHeight();
        if (w <= 0 || h <= 0) return;
        scale = Math.min(w / DESIGN_W, h / DESIGN_H);
        offX = (w - DESIGN_W * scale) / 2.0;
        offY = (h - DESIGN_H * scale) / 2.0;

        leftPanel.setBounds(0, 0, (int) Math.round(offX + 400 * scale), h);
        for (Item it : items) {
            if (it.base != null) {
                int x = (int) Math.round(it.anchorRight ? w - (DESIGN_W - it.base.x) * scale
                        : offX + it.base.x * scale);
                int y = (int) Math.round(it.anchorRight ? it.base.y * scale : offY + it.base.y * scale);
                it.c.setBounds(x, y, (int) Math.round(it.base.width * scale),
                        (int) Math.round(it.base.height * scale));
            }
            if (it.baseFont != null) {
                it.c.setFont(it.baseFont.deriveFont((float) (it.baseFont.getSize2D() * scale)));
            }
        }
        leftPanel.repaint();
        contentPane.revalidate();
        contentPane.repaint();
    }

    // ---------- Full screen (F11 toggles, Esc exits) ----------
    private void installFullScreenKeys() {
        JRootPane rp = getRootPane();
        InputMap im = rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = rp.getActionMap();
        im.put(KeyStroke.getKeyStroke("F11"), "toggleFullScreen");
        im.put(KeyStroke.getKeyStroke("ESCAPE"), "exitFullScreen");
        am.put("toggleFullScreen", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) { setFullScreen(!fullScreen); }
        });
        am.put("exitFullScreen", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) { if (fullScreen) setFullScreen(false); }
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

    /** "Admin" shown as plain text in the upper right corner. */
    private JButton adminLink() {
        final Color normal = new Color(0x0B2A45);
        final Color hover = new Color(0x2A7AA8);
        final JButton link = new JButton("Admin");
        link.setBounds(860, 18, 120, 30);
        link.setFont(new Font("Poppins", Font.BOLD, 15));
        link.setForeground(normal);
        link.setHorizontalAlignment(SwingConstants.RIGHT);
        link.setContentAreaFilled(false);
        link.setOpaque(false);
        link.setBorderPainted(false);
        link.setFocusPainted(false);
        link.setBorder(BorderFactory.createEmptyBorder());
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        register(link, true, true);
        link.addActionListener(e -> open(new StaffLogin()));
        link.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                link.setForeground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                link.setForeground(normal);
            }
        });
        return link;
    }

    private JButton menuButton(String title, String subtitle, int x, int y, int w, int h,
            int titlePx, int subPx, int base, int hover, Runnable action) {
        final Color normalColor = new Color(base);
        final Color hoverColor = new Color(hover);
        final JButton button = new JButton() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        button.setBounds(x, y, w, h);

        // Title + subtitle as two centered labels inside the button
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, titlePx));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(0.5f);
        JLabel subLabel = new JLabel("<html><center>(" + subtitle + ")</center></html>", SwingConstants.CENTER);
        subLabel.setFont(new Font("Poppins", Font.PLAIN, subPx));
        subLabel.setForeground(Color.WHITE);
        subLabel.setAlignmentX(0.5f);
        JPanel textBox = new JPanel();
        textBox.setOpaque(false);
        textBox.setLayout(new javax.swing.BoxLayout(textBox, javax.swing.BoxLayout.Y_AXIS));
        textBox.add(javax.swing.Box.createVerticalGlue());
        textBox.add(titleLabel);
        textBox.add(subLabel);
        textBox.add(javax.swing.Box.createVerticalGlue());
        button.setLayout(new java.awt.BorderLayout());
        button.add(textBox, java.awt.BorderLayout.CENTER);
        button.setFont(new Font("Poppins", Font.PLAIN, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(normalColor);
        button.setOpaque(true);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        register(button, true, false);
        register(titleLabel, false, false);
        register(subLabel, false, false);
        button.addActionListener(e -> action.run());
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normalColor);
            }
        });
        return button;
    }

    /** Shows the chosen screen and hides the menu. */
    private void open(javax.swing.JFrame screen) {
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (gd.getFullScreenWindow() == this) gd.setFullScreenWindow(null);
        screen.setVisible(true);
        dispose();
    }

    // =====================================================
    // Illustration drawing (used by the left panel above)
    // =====================================================
    private static void drawIllustration(Graphics2D g2) {
        Color frame = new Color(0x2A8C9C);
        Color body = new Color(0x78D4D6);
        Color dark = new Color(0x1F6F86);
        Color light = new Color(0xDFF6F6);

        // Window C: chart (bottom left)
        drawWindow(g2, 66, 292, 156, 112, new Color(0xA9C8EA), new Color(0x4A82B8));
        g2.setColor(new Color(0x3F9E93));
        g2.fillOval(84, 322, 44, 44);
        g2.setColor(new Color(0x2C5E9A));
        g2.fillArc(84, 322, 44, 44, 90, 110);
        g2.fillRect(150, 360, 12, 30);
        g2.setColor(new Color(0x3F9E93));
        g2.fillRect(168, 345, 12, 45);
        g2.setColor(new Color(0x2C5E9A));
        g2.fillRect(186, 355, 12, 35);
        g2.setColor(new Color(0x3F9E93));
        g2.fillRect(204, 335, 12, 55);
        g2.setColor(new Color(0x6C93BF));
        g2.fillRect(84, 376, 50, 3);
        g2.fillRect(84, 384, 50, 3);

        // Window A: profile card (top left)
        drawWindow(g2, 66, 150, 156, 112, body, frame);
        g2.setColor(dark);
        g2.fillOval(100, 176, 26, 26);
        g2.fillRoundRect(92, 206, 42, 22, 12, 12);
        g2.setColor(light);
        g2.fillRoundRect(146, 180, 60, 7, 6, 6);
        g2.fillRoundRect(146, 194, 60, 7, 6, 6);
        g2.fillRoundRect(146, 208, 60, 7, 6, 6);
        g2.setColor(dark);
        g2.fillRoundRect(84, 240, 96, 12, 6, 6);

        // Window B: people (right, on top)
        drawWindow(g2, 168, 218, 168, 118, body, frame);
        drawAvatar(g2, 204, 262, 24, dark, light);
        drawAvatar(g2, 258, 262, 24, dark, light);
        drawAvatar(g2, 310, 262, 24, dark, light);
        drawAvatar(g2, 258, 312, 20, dark, light);

        // Check badge (top)
        g2.setColor(new Color(0x2A9D8F));
        g2.fill(new RoundRectangle2D.Float(190, 126, 46, 46, 12, 12));
        g2.setColor(light);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(201, 137, 24, 24);
        g2.drawLine(207, 149, 212, 154);
        g2.drawLine(212, 154, 220, 144);
    }

    private static void drawWindow(Graphics2D g2, int x, int y, int w, int h, Color bodyColor, Color barColor) {
        g2.setColor(bodyColor);
        g2.fill(new RoundRectangle2D.Float(x, y, w, h, 8, 8));
        g2.setColor(barColor);
        g2.fill(new RoundRectangle2D.Float(x, y, w, 14, 8, 8));
        g2.fillRect(x, y + 8, w, 6);
        g2.setColor(Color.WHITE);
        g2.fillOval(x + 8, y + 5, 4, 4);
        g2.fillOval(x + 16, y + 5, 4, 4);
        g2.fillOval(x + 24, y + 5, 4, 4);
    }

    private static void drawAvatar(Graphics2D g2, int cx, int cy, int r, Color dark, Color light) {
        g2.setColor(dark);
        g2.fillOval(cx - r, cy - r, r * 2, r * 2);
        g2.setColor(light);
        g2.fillOval(cx - r / 3, cy - r / 2, (r * 2) / 3, (r * 2) / 3);
        g2.fillArc(cx - r / 2, cy + r / 8, r, r, 0, 180);
    }
}
