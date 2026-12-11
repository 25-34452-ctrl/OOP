package Main;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class RoleSelection extends JFrame {

    // -------- Colors ---------
    private static final Color PAGE_COLOR = new Color(0x1A1033);  
    private static final Color DECOR_COLOR = new Color(0x2A1B4D);  
    private static final Color SHADOW_COLOR = new Color(0x120A26); 
    private static final Color GOLD = new Color(0xFFC857);          
    private static final Color SOFT_TEXT = new Color(0xC4B5FD);    
    private static final Color TEXT_DARK = new Color(0x1E293B);
    private static final Color TEXT_GRAY = new Color(0x64748B);
    private static final Color LINE_COLOR = new Color(0xE5E7EB);
    private static final Color EVENT_COLOR = new Color(0xFF7A59);   
    private static final Color EVENT_HOVER = new Color(0xE5603F);  
    private static final Color ADMIN_COLOR = new Color(0x2EC4B6);  
    private static final Color ADMIN_HOVER = new Color(0x1FA397); 

    // -------- Animation settings ----------
    private static final int CARD_Y = 176;      
    private static final int EVENT_X = 190;    
    private static final int ADMIN_X = 510;     
    private static final int CARD_WIDTH = 300;
    private static final int CARD_HEIGHT = 310;
    private static final int LIFT = 14;
	private static final Color TEXT_BLACK = null;       
    
    private JPanel eventCard;
    private JPanel adminCard;
    private JButton eventButton;
    private JButton adminButton;
    private int eventOffset = 0;             
    private int adminOffset = 0;
    private int tick = 0;                      
    private boolean arrowFar = false;       

    public RoleSelection() {
        // -------- Window ----------
        setTitle("Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(PAGE_COLOR);
        contentPane.setPreferredSize(new Dimension(1000, 560));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ---------- Logout -----------
        JButton logoutButton = new JButton("LOGOUT");
        logoutButton.setBounds(864, 24, 100, 32);
        logoutButton.setFont(new Font("Poppins", Font.BOLD, 10));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setContentAreaFilled(false);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createLineBorder(GOLD));
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> logout());
        contentPane.add(logoutButton);

        // ----------- Welcome text ------------
        JLabel welcomeLabel = new JLabel("Event Registration System");
        welcomeLabel.setBounds(0, 54, 1000, 56);
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Poppins", Font.BOLD, 40));
        welcomeLabel.setForeground(Color.WHITE);
        contentPane.add(welcomeLabel);

        JLabel subtitleLabel = new JLabel("Select to get started.");
        subtitleLabel.setBounds(0, 112, 1000, 24);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Poppins", Font.PLAIN, 13));
        subtitleLabel.setForeground(SOFT_TEXT);
        contentPane.add(subtitleLabel);

        JPanel accentLine = new JPanel();
        accentLine.setBackground(GOLD);
        accentLine.setBounds(460, 146, 80, 4);
        contentPane.add(accentLine);

        eventCard = new JPanel();
        eventCard.setBackground(Color.WHITE);
        eventCard.setBounds(190, 176, 300, 310);
        eventCard.setLayout(null);
        contentPane.add(eventCard);

        JPanel eventStripe = new JPanel();
        eventStripe.setBackground(EVENT_COLOR);
        eventStripe.setBounds(0, 0, 300, 8);
        eventCard.add(eventStripe);

        JLabel eventBadge = new JLabel("E");
        eventBadge.setBounds(24, 32, 56, 56);
        eventBadge.setOpaque(true);
        eventBadge.setBackground(EVENT_COLOR);
        eventBadge.setForeground(Color.WHITE);
        eventBadge.setHorizontalAlignment(SwingConstants.CENTER);
        eventBadge.setFont(new Font("Poppins", Font.BOLD, 26));
        eventCard.add(eventBadge);

        JLabel eventTitle = new JLabel("Event");
        eventTitle.setBounds(24, 100, 252, 30);
        eventTitle.setFont(new Font("Poppins", Font.BOLD, 20));
        eventTitle.setForeground(TEXT_DARK);
        eventCard.add(eventTitle);

        JLabel eventText = new JLabel("<html>Create a new reservation for a client.</html>");
        eventText.setBounds(24, 130, 252, 34);
        eventText.setVerticalAlignment(SwingConstants.TOP);
        eventText.setFont(new Font("Poppins", Font.PLAIN, 11));
        eventText.setForeground(TEXT_GRAY);
        eventCard.add(eventText);

        JPanel eventDivider = new JPanel();
        eventDivider.setBackground(LINE_COLOR);
        eventDivider.setBounds(24, 172, 252, 1);
        eventCard.add(eventDivider);

        JLabel eventPointOne = new JLabel("\u2022  Pick a date and time");
        eventPointOne.setBounds(24, 182, 252, 18);
        eventPointOne.setFont(new Font("Poppins", Font.PLAIN, 10));
        eventPointOne.setForeground(TEXT_BLACK);
        eventCard.add(eventPointOne);

        JLabel eventPointTwo = new JLabel("\u2022  Add the client details");
        eventPointTwo.setBounds(24, 202, 252, 18);
        eventPointTwo.setFont(new Font("Poppins", Font.PLAIN, 10));
        eventPointTwo.setForeground(TEXT_BLACK);
        eventCard.add(eventPointTwo);

        JLabel eventPointThree = new JLabel("\u2022  Print or save the tickets");
        eventPointThree.setBounds(24, 222, 252, 18);
        eventPointThree.setFont(new Font("Poppins", Font.PLAIN, 10));
        eventPointThree.setForeground(TEXT_BLACK);
        eventCard.add(eventPointThree);

        eventButton = new JButton("OPEN EVENT  >");
        eventButton.setBounds(24, 252, 252, 44);
        eventButton.setFont(new Font("Poppins", Font.BOLD, 12));
        eventButton.setForeground(Color.WHITE);
        eventButton.setBackground(EVENT_COLOR);
        eventButton.setOpaque(true);
        eventButton.setContentAreaFilled(false);
        eventButton.setBorder(BorderFactory.createEmptyBorder());
        eventButton.setFocusPainted(false);
        eventButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eventButton.addActionListener(e -> openEvent());
        eventButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                eventButton.setBackground(EVENT_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                eventButton.setBackground(EVENT_COLOR);
            }
        });
        eventCard.add(eventButton);

        JPanel eventShadow = new JPanel();
        eventShadow.setBackground(SHADOW_COLOR);
        eventShadow.setBounds(198, 184, 300, 310);
        contentPane.add(eventShadow);

        adminCard = new JPanel();
        adminCard.setBackground(Color.WHITE);
        adminCard.setBounds(510, 176, 300, 310);
        adminCard.setLayout(null);
        contentPane.add(adminCard);

        JPanel adminStripe = new JPanel();
        adminStripe.setBackground(ADMIN_COLOR);
        adminStripe.setBounds(0, 0, 300, 8);
        adminCard.add(adminStripe);

        JLabel adminBadge = new JLabel("A");
        adminBadge.setBounds(24, 32, 56, 56);
        adminBadge.setOpaque(true);
        adminBadge.setBackground(ADMIN_COLOR);
        adminBadge.setForeground(Color.WHITE);
        adminBadge.setHorizontalAlignment(SwingConstants.CENTER);
        adminBadge.setFont(new Font("Poppins", Font.BOLD, 26));
        adminCard.add(adminBadge);

        JLabel adminTitle = new JLabel("Admin");
        adminTitle.setBounds(24, 100, 252, 30);
        adminTitle.setFont(new Font("Poppins", Font.BOLD, 20));
        adminTitle.setForeground(TEXT_DARK);
        adminCard.add(adminTitle);

        JLabel adminText = new JLabel("<html>Manage events and check reservations.</html>");
        adminText.setBounds(24, 130, 252, 34);
        adminText.setVerticalAlignment(SwingConstants.TOP);
        adminText.setFont(new Font("Poppins", Font.PLAIN, 11));
        adminText.setForeground(TEXT_GRAY);
        adminCard.add(adminText);

        JPanel adminDivider = new JPanel();
        adminDivider.setBackground(LINE_COLOR);
        adminDivider.setBounds(24, 172, 252, 1);
        adminCard.add(adminDivider);

        JLabel adminPointOne = new JLabel("\u2022  Manage event dates");
        adminPointOne.setBounds(24, 182, 252, 18);
        adminPointOne.setFont(new Font("Poppins", Font.PLAIN, 10));
        adminPointOne.setForeground(TEXT_BLACK);
        adminCard.add(adminPointOne);

        JLabel adminPointTwo = new JLabel("\u2022  View all reservations");
        adminPointTwo.setBounds(24, 202, 252, 18);
        adminPointTwo.setFont(new Font("Poppins", Font.PLAIN, 10));
        adminPointTwo.setForeground(TEXT_BLACK);
        adminCard.add(adminPointTwo);

        JLabel adminPointThree = new JLabel("\u2022  Check the package prices");
        adminPointThree.setBounds(24, 222, 252, 18);
        adminPointThree.setFont(new Font("Poppins", Font.PLAIN, 10));
        adminPointThree.setForeground(TEXT_BLACK);
        adminCard.add(adminPointThree);

        adminButton = new JButton("OPEN ADMIN  >");
        adminButton.setBounds(24, 252, 252, 44);
        adminButton.setFont(new Font("Poppins", Font.BOLD, 12));
        adminButton.setForeground(Color.WHITE);
        adminButton.setBackground(ADMIN_COLOR);
        adminButton.setOpaque(true);
        adminButton.setContentAreaFilled(false);
        adminButton.setBorder(BorderFactory.createEmptyBorder());
        adminButton.setFocusPainted(false);
        adminButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        adminButton.addActionListener(e -> openAdmin());
        adminButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                adminButton.setBackground(ADMIN_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                adminButton.setBackground(ADMIN_COLOR);
            }
        });
        adminCard.add(adminButton);

        JPanel adminShadow = new JPanel();
        adminShadow.setBackground(SHADOW_COLOR);
        adminShadow.setBounds(518, 184, 300, 310);
        contentPane.add(adminShadow);

        // ----------- Background decoration ------------
        JPanel leftBar = new JPanel();
        leftBar.setBackground(GOLD);
        leftBar.setBounds(0, 0, 10, 560);
        contentPane.add(leftBar);

        JPanel decorTop = new JPanel();
        decorTop.setBackground(DECOR_COLOR);
        decorTop.setBounds(700, 0, 300, 90);
        contentPane.add(decorTop);

        JPanel decorBottom = new JPanel();
        decorBottom.setBackground(DECOR_COLOR);
        decorBottom.setBounds(0, 440, 330, 120);
        contentPane.add(decorBottom);

        Timer animationTimer = new Timer(15, e -> animate());
        animationTimer.start();

        // ----------- Finish ------------
        pack();
        setLocationRelativeTo(null);   
    }

    private void animate() {
        if (!isShowing()) {
            return; 
        }

        Point mouse = getMouseInWindow();

        Rectangle eventArea = new Rectangle(EVENT_X, CARD_Y - LIFT, CARD_WIDTH, CARD_HEIGHT + LIFT);
        Rectangle adminArea = new Rectangle(ADMIN_X, CARD_Y - LIFT, CARD_WIDTH, CARD_HEIGHT + LIFT);

        int eventTarget = (mouse != null && eventArea.contains(mouse)) ? -LIFT : 0;
        int adminTarget = (mouse != null && adminArea.contains(mouse)) ? -LIFT : 0;

        eventOffset = moveToward(eventOffset, eventTarget);
        adminOffset = moveToward(adminOffset, adminTarget);

        eventCard.setLocation(EVENT_X, CARD_Y + eventOffset);
        adminCard.setLocation(ADMIN_X, CARD_Y + adminOffset);

        tick++;
        boolean far = (tick / 20) % 2 == 1;
        if (far != arrowFar) {
            arrowFar = far;
            String space = far ? "    " : "  ";
            eventButton.setText("OPEN EVENT" + space + ">");
            adminButton.setText("OPEN ADMIN" + space + ">");
        }
    }

    private int moveToward(int current, int target) {
        if (current < target) {
            return Math.min(current + 2, target);
        }
        if (current > target) {
            return Math.max(current - 2, target);
        }
        return current;
    }

    private Point getMouseInWindow() {
        PointerInfo info = MouseInfo.getPointerInfo();
        if (info == null) {
            return null;
        }
        Point point = info.getLocation();
        SwingUtilities.convertPointFromScreen(point, getContentPane());
        return point;
    }

    private void openEvent() {
        new FrontDesk().setVisible(true);
        setVisible(false);
    }

    private void openAdmin() {
        JOptionPane.showMessageDialog(this, "The Admin window is not built yet.",
                "Admin", JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        int answer = JOptionPane.showConfirmDialog(this, "Do you want to log out?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoleSelection().setVisible(true));
    }
}