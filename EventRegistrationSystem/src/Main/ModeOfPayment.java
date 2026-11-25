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
import javax.swing.JPanel;

public class ModeOfPayment extends JFrame implements ActionListener {
    // ========== COMPONENTS ==========
    private JPanel leftPanel;
    private JPanel rightPanel;
    private JButton btnGCash;
    private JButton btnCash;
    private JButton btnBack;

    // ========== CONSTRUCTOR ==========
    public ModeOfPayment() {
        // Window Settings
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("BookEase — Payment");
        setSize(1366, 768);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setLayout(null);

        // ======================================
        // LEFT SIDEBAR — Dark Blue Section
        // ======================================
        leftPanel = new JPanel();
        leftPanel.setBounds(0, 0, 450, 768);
        leftPanel.setBackground(new Color(15, 46, 71));
        leftPanel.setLayout(null);
        getContentPane().add(leftPanel);

        // App Name / Logo
        JLabel lblAppName = new JLabel("📅 BookEase");
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblAppName.setForeground(Color.WHITE);
        lblAppName.setBounds(50, 50, 200, 35);
        leftPanel.add(lblAppName);

        // Main Text
        JLabel lblLeftTitle = new JLabel("<html>Complete your<br>payment</html>");
        lblLeftTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLeftTitle.setForeground(Color.WHITE);
        lblLeftTitle.setBounds(50, 180, 350, 90);
        leftPanel.add(lblLeftTitle);

        // Description
        JLabel lblDesc = new JLabel("<html>Choose your preferred<br>payment method below.</html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblDesc.setForeground(new Color(210, 230, 250));
        lblDesc.setBounds(50, 300, 350, 60);
        leftPanel.add(lblDesc);

        // Bottom text
        JLabel lblBottom = new JLabel("Ticket Portal");
        lblBottom.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblBottom.setForeground(new Color(160, 180, 200));
        lblBottom.setBounds(50, 680, 150, 25);
        leftPanel.add(lblBottom);

        // ======================================
        // RIGHT PANEL — Payment Options
        // ======================================
        rightPanel = new JPanel();
        rightPanel.setBounds(450, 0, 916, 768);
        rightPanel.setBackground(new Color(248, 250, 252));
        rightPanel.setLayout(null);
        getContentPane().add(rightPanel);

        // Page Title
        JLabel lblPageTitle = new JLabel("PAYMENT");
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblPageTitle.setForeground(new Color(17, 24, 39));
        lblPageTitle.setBounds(330, 150, 300, 70);
        rightPanel.add(lblPageTitle);

        // ===== G-CASH BUTTON =====
        btnGCash = new JButton("G - CASH");
        btnGCash.setBounds(330, 260, 300, 55);
        btnGCash.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btnGCash.setBackground(Color.WHITE);
        btnGCash.setForeground(new Color(55, 65, 81));
        btnGCash.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        btnGCash.setFocusPainted(false);
        btnGCash.addActionListener(this);
        rightPanel.add(btnGCash);

        // ===== CASH BUTTON =====
        btnCash = new JButton("CASH");
        btnCash.setBounds(330, 345, 300, 55);
        btnCash.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btnCash.setBackground(Color.WHITE);
        btnCash.setForeground(new Color(55, 65, 81));
        btnCash.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        btnCash.setFocusPainted(false);
        btnCash.addActionListener(this);
        rightPanel.add(btnCash);

        // ===== BACK BUTTON =====
        btnBack = new JButton("BACK");
        btnBack.setBounds(415, 440, 130, 40);
        btnBack.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnBack.setBackground(Color.WHITE);
        btnBack.setForeground(new Color(55, 65, 81));
        btnBack.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(this);
        rightPanel.add(btnBack);

        setVisible(true);
    }

    // ========== BUTTON ACTIONS ==========
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnGCash) {
            // Code kapag pinindot ang G-CASH
            System.out.println("G-CASH selected");
        }
        else if (e.getSource() == btnCash) {
            // Code kapag pinindot ang CASH
            System.out.println("CASH selected");
        }
        else if (e.getSource() == btnBack) {
            // Code kapag pinindot ang BACK
            dispose(); // Isasara ang window
        }
    }

    // ========== MAIN METHOD ==========
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    ModeOfPayment frame = new ModeOfPayment();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
