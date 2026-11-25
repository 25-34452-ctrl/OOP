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

public class adminWindow extends JFrame implements ActionListener {
    
    // ========== COMPONENTS ==========
    private JPanel leftPanel;
    private JPanel rightPanel;
    private JButton btnUpdateSchedules;
    private JButton btnViewReports;

    // ========== CONSTRUCTOR ==========
    public adminWindow() {
        // Window Settings
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("BookEase — Admin Dashboard");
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
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblAppName.setForeground(Color.WHITE);
        lblAppName.setBounds(50, 50, 200, 40);
        leftPanel.add(lblAppName);

        // Admin Title
        JLabel lblSidebarTitle = new JLabel("<html>Admin<br>Dashboard</html>");
        lblSidebarTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblSidebarTitle.setForeground(Color.WHITE);
        lblSidebarTitle.setBounds(50, 180, 350, 150);
        leftPanel.add(lblSidebarTitle);

        // Description
        JLabel lblDesc = new JLabel("<html>Manage your reservation<br>system efficiently.</html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblDesc.setForeground(new Color(210, 230, 250));
        lblDesc.setBounds(50, 350, 350, 60);
        leftPanel.add(lblDesc);

        // Bottom text
        JLabel lblBottom = new JLabel("Admin Portal");
        lblBottom.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblBottom.setForeground(new Color(160, 180, 200));
        lblBottom.setBounds(50, 680, 150, 25);
        leftPanel.add(lblBottom);

        // ======================================
        // RIGHT PANEL — Options Section
        // ======================================
        rightPanel = new JPanel();
        rightPanel.setBounds(450, 0, 916, 768);
        rightPanel.setBackground(new Color(248, 250, 252));
        rightPanel.setLayout(null);
        getContentPane().add(rightPanel);

        // Page Title
        JLabel lblPageTitle = new JLabel("Admin Options");
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblPageTitle.setForeground(new Color(17, 24, 39));
        lblPageTitle.setBounds(230, 130, 500, 50);
        rightPanel.add(lblPageTitle);

        JLabel lblSubtitle = new JLabel("Select what you'd like to do today");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubtitle.setForeground(new Color(107, 114, 128));
        lblSubtitle.setBounds(230, 190, 500, 25);
        rightPanel.add(lblSubtitle);

        // ===== UPDATE SCHEDULES BUTTON =====
        btnUpdateSchedules = new JButton("📅 Update Schedules");
        btnUpdateSchedules.setBounds(230, 260, 450, 90);
        btnUpdateSchedules.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnUpdateSchedules.setBackground(new Color(14, 116, 144));
        btnUpdateSchedules.setForeground(Color.WHITE);
        btnUpdateSchedules.setFocusPainted(false);
        btnUpdateSchedules.setBorderPainted(false);
        btnUpdateSchedules.addActionListener(this);
        rightPanel.add(btnUpdateSchedules);

        // ===== VIEW REPORTS BUTTON =====
        btnViewReports = new JButton("📊 View Reports");
        btnViewReports.setBounds(230, 380, 450, 90);
        btnViewReports.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnViewReports.setBackground(new Color(37, 148, 131));
        btnViewReports.setForeground(Color.WHITE);
        btnViewReports.setFocusPainted(false);
        btnViewReports.setBorderPainted(false);
        btnViewReports.addActionListener(this);
        rightPanel.add(btnViewReports);

        setVisible(true);
    }

    // ========== BUTTON ACTIONS ==========
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnUpdateSchedules) {
            // Code kapag pinindot ang Update Schedules
            System.out.println("Update Schedules clicked");
        }
        else if (e.getSource() == btnViewReports) {
            // Code kapag pinindot ang View Reports
            System.out.println("View Reports clicked");
        }
    }

    // ========== MAIN METHOD ==========
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    adminWindow frame = new adminWindow();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
