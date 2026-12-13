package Main;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

/** Small shared look for the Event Login and Ticket Purchase screens. */
final class Ui {

    static final Color BACKGROUND = new Color(0xFA, 0xFB, 0xFD);
    static final Color TITLE = new Color(0x17, 0x25, 0x5A);
    static final Color SUBTITLE = new Color(0x5F, 0x6B, 0x8A);
    static final Color LABEL = new Color(0x33, 0x3B, 0x55);
    static final Color BORDER = new Color(0xD5, 0xD9, 0xE0);
    static final Color BUTTON = new Color(0x0E, 0x6F, 0x8C);
    static final Color BUTTON_HOVER = new Color(0x0B, 0x5A, 0x73);
    static final Color ERROR = new Color(0xB9, 0x1C, 0x1C);

    static final String FONT_NAME = pickFont("Poppins", "Segoe UI", "SansSerif");

    private Ui() {
    }

    static Font font(int style, int size) {
        return new Font(FONT_NAME, style, size);
    }

    static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 12));
        l.setForeground(LABEL);
        return l;
    }

    static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(font(Font.PLAIN, 14));
        f.setBackground(Color.WHITE);
        f.setBorder(new CompoundBorder(new LineBorder(BORDER, 1), new EmptyBorder(0, 10, 0, 10)));
        size(f, 300, 35);
        return f;
    }

    static <T> JComboBox<T> combo() {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(font(Font.PLAIN, 13));
        c.setBackground(Color.WHITE);
        size(c, 300, 35);
        return c;
    }

    static JButton button(String text, boolean filled) {
        return new FlatButton(text, filled);
    }

    static void size(JComponent c, int w, int h) {
        Dimension d = new Dimension(w, h);
        c.setPreferredSize(d);
        c.setMinimumSize(d);
        c.setMaximumSize(d);
    }

    private static String pickFont(String... candidates) {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String wanted : candidates) {
            for (String name : available) {
                if (name.equalsIgnoreCase(wanted)) {
                    return name;
                }
            }
        }
        return Font.SANS_SERIF;
    }

    /** Flat button that looks the same on every platform. */
    private static class FlatButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final boolean filled;
        private boolean hovering;

        FlatButton(String text, boolean filled) {
            super(text);
            this.filled = filled;
            setForeground(filled ? Color.WHITE : TITLE);
            setFont(font(Font.BOLD, 11));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hovering = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hovering = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (filled) {
                g2.setColor(hovering ? BUTTON_HOVER : BUTTON);
            } else {
                g2.setColor(hovering ? new Color(0xF0, 0xF2, 0xF6) : Color.WHITE);
            }
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (!filled) {
                g2.setColor(BORDER);
                g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
