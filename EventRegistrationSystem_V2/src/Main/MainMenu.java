package Main;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.EventQueue;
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
        setResizable(false);
        setBounds(100, 100, 1016, 599);

        contentPane = new JPanel();
        contentPane.setBackground(new Color(0xF8FAFC));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ---------- Left side (gradient + illustration) ----------
        JPanel leftPanel = new JPanel() {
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
        contentPane.add(menuButton("Add Event", "Reserve a package and set the tickets", 195,
                0x0B6E8A, 0x095A72, () -> open(new ClientInformation())));
        contentPane.add(menuButton("Event Login", "Attendee ticket ID and name", 270,
                0x258F7C, 0x1D7767, () -> open(new EventLogin())));
        contentPane.add(menuButton("Ticket Purchase", "Buy a VIP or Basic ticket", 345,
                0x2A7AA8, 0x226288, () -> open(new TicketPurchase())));
        contentPane.add(menuButton("Admin", "Staff login, manage events", 420,
                0x0B2A45, 0x08203A, () -> open(new StaffLogin())));

        setLocationRelativeTo(null);
    }

    private JButton menuButton(String title, String subtitle, int y, int base, int hover, Runnable action) {
        final Color normalColor = new Color(base);
        final Color hoverColor = new Color(hover);
        final JButton button = new JButton("<html><div style='text-align:center'><b>" + title + "</b><br>("
                + subtitle + ")</div></html>") {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        button.setBounds(502, y, 370, 62);
        button.setFont(new Font("Poppins", Font.PLAIN, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(normalColor);
        button.setOpaque(true);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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