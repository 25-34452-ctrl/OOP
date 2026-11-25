package Main;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ImageIcon;

public class AttendeeWindow extends JFrame implements ActionListener {
    // ========== COMPONENTS ==========
    static private JTextField txtTicketID;
    static private JTextField txtInfo;
    private JButton btnProceed;
    private JPanel leftPanel;
    private JPanel rightPanel;

    // ========== CONSTRUCTOR ==========
    public AttendeeWindow() {
        // Window Settings — SIMPLE & WORKING
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("BookEase — Ticket Portal");
        setSize(1366, 768); // ✅ Standard Fullscreen size
        setLocationRelativeTo(null); // Center window
        setResizable(false);
        getContentPane().setLayout(null);

        // ======================================
        // LEFT SIDEBAR — Dark Blue Section
        // ======================================
        leftPanel = new JPanel();
        leftPanel.setBounds(0, 0, 450, 768);
        leftPanel.setBackground(new Color(14, 116, 144));
        leftPanel.setLayout(null);
        getContentPane().add(leftPanel);

        // Main Title
        JLabel lblLeftTitle = new JLabel("<html>Reserve your spot in<br>three simple steps.</html>");
        lblLeftTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblLeftTitle.setForeground(Color.WHITE);
        lblLeftTitle.setBounds(50, 336, 350, 100);
        leftPanel.add(lblLeftTitle);

        // Bottom text
        JLabel lblBottom = new JLabel("Desktop Client");
        lblBottom.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblBottom.setForeground(new Color(160, 180, 200));
        lblBottom.setBounds(50, 680, 150, 25);
        leftPanel.add(lblBottom);

        // ======================================
        // RIGHT PANEL — Login Section
        // ======================================
        rightPanel = new JPanel();
        rightPanel.setBounds(450, 0, 916, 768);
        rightPanel.setBackground(new Color(248, 250, 252));
        rightPanel.setLayout(null);
        getContentPane().add(rightPanel);

        // Welcome Title
        JLabel lblWelcome = new JLabel("ATTENDEE LOGIN");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblWelcome.setForeground(new Color(17, 24, 39));
        lblWelcome.setBounds(230, 200, 400, 45);
        rightPanel.add(lblWelcome);

        JLabel lblSubWelcome = new JLabel("Sign in to view and manage your reservations.");
        lblSubWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubWelcome.setForeground(new Color(107, 114, 128));
        lblSubWelcome.setBounds(230, 255, 450, 25);
        rightPanel.add(lblSubWelcome);

        // ===== TICKET ID FIELD =====
        JLabel lblTicketIDLabel = new JLabel("Reservation ID");
        lblTicketIDLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTicketIDLabel.setForeground(new Color(55, 65, 81));
        lblTicketIDLabel.setBounds(230, 310, 400, 25);
        rightPanel.add(lblTicketIDLabel);

        txtTicketID = new JTextField();
        txtTicketID.setBounds(230, 335, 450, 50);
        txtTicketID.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtTicketID.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        rightPanel.add(txtTicketID);

        // ===== INFORMATION FIELD =====
        JLabel lblInfoLabel = new JLabel("Full Name / Password");
        lblInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblInfoLabel.setForeground(new Color(55, 65, 81));
        lblInfoLabel.setBounds(230, 410, 400, 25);
        rightPanel.add(lblInfoLabel);

        txtInfo = new JTextField();
        txtInfo.setBounds(230, 435, 450, 50);
        txtInfo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtInfo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        rightPanel.add(txtInfo);

        // ===== SIGN IN BUTTON =====
        btnProceed = new JButton("SIGN IN");
        btnProceed.setBounds(230, 515, 450, 52);
        btnProceed.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnProceed.setBackground(new Color(14, 116, 144));
        btnProceed.setForeground(Color.WHITE);
        btnProceed.setFocusPainted(false);
        btnProceed.setBorderPainted(false);
        btnProceed.addActionListener(this);
        rightPanel.add(btnProceed);

        setVisible(true);
    }

    // ========== ACTION HANDLER — WALANG PINAGBAGO ==========
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnProceed) {
            Validation();
        }
    }

    // ========== VALIDATION — WALANG PINAGBAGO ==========
    public static void Validation() {
        String name = txtInfo.getText().trim();
        String id = txtTicketID.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Cannot be empty!", null, JOptionPane.ERROR_MESSAGE);
            txtInfo.requestFocus();
            txtInfo.setText("");
            return;
        }

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Cannot be empty!", null, JOptionPane.ERROR_MESSAGE);
            txtTicketID.requestFocus();
            txtTicketID.setText("");
            return;
        }
        JOptionPane.showMessageDialog(null, "Successfull!", null, JOptionPane.INFORMATION_MESSAGE);
    }

    // ========== MAIN METHOD ==========
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    AttendeeWindow window = new AttendeeWindow();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
