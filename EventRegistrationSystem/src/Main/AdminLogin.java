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

public class AdminLogin extends JFrame implements ActionListener {
	// ========== COMPONENTS ==========
	private static final long serialVersionUID = 1L;
	private JTextField txtEmployeeNumber;
	private JTextField txtPassword;
	private JButton btnAdminLogin;
	private JPanel leftPanel;
	private JPanel rightPanel;

	// ========== CONSTRUCTOR ==========
	public AdminLogin() {
		// Window Settings
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setTitle("BookEase — Admin Login");
		setSize(900, 600);
		setLocationRelativeTo(null);
		setResizable(false);
		getContentPane().setLayout(null);

		// ======================================
		// LEFT SIDEBAR — Dark Blue Section
		// ======================================
		leftPanel = new JPanel();
		leftPanel.setBounds(0, 0, 350, 600);
		leftPanel.setBackground(new Color(15, 46, 71));
		leftPanel.setLayout(null);
		getContentPane().add(leftPanel);

		// Main Text
		JLabel lblLeftTitle = new JLabel("<html>Admin Access<br>Control Panel</html>");
		lblLeftTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
		lblLeftTitle.setForeground(Color.WHITE);
		lblLeftTitle.setBounds(60, 308, 280, 90);
		leftPanel.add(lblLeftTitle);

		// Description
		JLabel lblDesc = new JLabel("<html>Manage reservations,<br>accounts, and system<br>settings securely.</html>");
		lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lblDesc.setForeground(new Color(210, 230, 250));
		lblDesc.setBounds(60, 395, 280, 100);
		leftPanel.add(lblDesc);

		// Bottom text
		JLabel lblBottom = new JLabel("Admin Portal");
		lblBottom.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblBottom.setForeground(new Color(160, 180, 200));
		lblBottom.setBounds(40, 530, 150, 25);
		leftPanel.add(lblBottom);

		// ======================================
		// RIGHT PANEL — Login Section
		// ======================================
		rightPanel = new JPanel();
		rightPanel.setBounds(350, 0, 550, 600);
		rightPanel.setBackground(new Color(248, 250, 252));
		rightPanel.setLayout(null);
		getContentPane().add(rightPanel);

		// Welcome Title
		JLabel lblWelcome = new JLabel("ADMIN LOGIN");
		lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
		lblWelcome.setForeground(new Color(17, 24, 39));
		lblWelcome.setBounds(50, 130, 400, 40);
		rightPanel.add(lblWelcome);

		JLabel lblSubWelcome = new JLabel("Enter your credentials to access the admin panel");
		lblSubWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lblSubWelcome.setForeground(new Color(107, 114, 128));
		lblSubWelcome.setBounds(50, 180, 450, 25);
		rightPanel.add(lblSubWelcome);

		// ===== EMPLOYEE NUMBER FIELD =====
		JLabel lblEmpNum = new JLabel("Employee Number");
		lblEmpNum.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lblEmpNum.setForeground(new Color(55, 65, 81));
		lblEmpNum.setBounds(50, 230, 300, 25);
		rightPanel.add(lblEmpNum);

		txtEmployeeNumber = new JTextField();
		txtEmployeeNumber.setBounds(50, 255, 450, 45);
		txtEmployeeNumber.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		txtEmployeeNumber.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
			BorderFactory.createEmptyBorder(10, 15, 10, 15)
		));
		rightPanel.add(txtEmployeeNumber);

		// ===== PASSWORD FIELD =====
		JLabel lblPassword = new JLabel("Password");
		lblPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lblPassword.setForeground(new Color(55, 65, 81));
		lblPassword.setBounds(50, 320, 300, 25);
		rightPanel.add(lblPassword);

		txtPassword = new JTextField();
		txtPassword.setBounds(50, 345, 450, 45);
		txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		txtPassword.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
			BorderFactory.createEmptyBorder(10, 15, 10, 15)
		));
		rightPanel.add(txtPassword);

		// ===== LOGIN BUTTON =====
		btnAdminLogin = new JButton("LOGIN");
		btnAdminLogin.setBounds(50, 420, 450, 50);
		btnAdminLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
		btnAdminLogin.setBackground(new Color(14, 116, 144));
		btnAdminLogin.setForeground(Color.WHITE);
		btnAdminLogin.setFocusPainted(false);
		btnAdminLogin.setBorderPainted(false);
		btnAdminLogin.addActionListener(this);
		rightPanel.add(btnAdminLogin);

		setVisible(true);
	}

	// ========== ACTION HANDLER ==========
	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == btnAdminLogin) {
			Validation();
		}
	}

	// ========== VALIDATION ==========
	public void Validation() {
		String empNum = txtEmployeeNumber.getText().trim();
		String password = txtPassword.getText().trim();

		if (empNum.isEmpty()) {
			JOptionPane.showMessageDialog(null, "Please enter your Employee Number!", "Missing Information", JOptionPane.ERROR_MESSAGE);
			txtEmployeeNumber.requestFocus();
			return;
		}

		if (password.isEmpty()) {
			JOptionPane.showMessageDialog(null, "Please enter your Password!", "Missing Information", JOptionPane.ERROR_MESSAGE);
			txtPassword.requestFocus();
			return;
		}

		JOptionPane.showMessageDialog(null, "Admin Login Successful!", "Welcome", JOptionPane.INFORMATION_MESSAGE);
	}

	// ========== MAIN METHOD ==========
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					AdminLogin frame = new AdminLogin();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}
}
