package Main;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Event Login: the attendee types the ticket ID and name. If they match a ticket that was bought
 * in Ticket Purchase, the time of arrival is saved.
 */
public class EventLogin extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final int FORM_WIDTH = 315;

    private final JTextField ticketIdField = Ui.field();
    private final JTextField nameField = Ui.field();

    public EventLogin() {
        super("Event Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(940, 560);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BACKGROUND);
        root.add(buildCenterPanel(), BorderLayout.CENTER);
        root.add(buildBottomPanel(), BorderLayout.SOUTH);
        setContentPane(root);

        ticketIdField.addActionListener(e -> nameField.requestFocusInWindow());
        nameField.addActionListener(e -> signIn());
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(Ui.BACKGROUND);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("EVENT LOGIN");
        title.setFont(Ui.font(Font.BOLD, 46));
        title.setForeground(Ui.TITLE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Enter your ticket ID and name to record your arrival");
        subtitle.setFont(Ui.font(Font.PLAIN, 17));
        subtitle.setForeground(Ui.SUBTITLE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        Ui.size(ticketIdField, FORM_WIDTH, 35);
        Ui.size(nameField, FORM_WIDTH, 35);

        JButton signInButton = Ui.button("LOG IN", true);
        Ui.size(signInButton, FORM_WIDTH, 36);
        signInButton.addActionListener(e -> signIn());

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        JLabel idLabel = Ui.label("Ticket ID");
        JLabel nameLabel = Ui.label("Full name");
        for (JComponent c : new JComponent[] { idLabel, ticketIdField, nameLabel, nameField, signInButton }) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        fields.add(idLabel);
        fields.add(Box.createVerticalStrut(6));
        fields.add(ticketIdField);
        fields.add(Box.createVerticalStrut(14));
        fields.add(nameLabel);
        fields.add(Box.createVerticalStrut(6));
        fields.add(nameField);
        fields.add(Box.createVerticalStrut(21));
        fields.add(signInButton);
        fields.setAlignmentX(Component.CENTER_ALIGNMENT);
        Ui.size(fields, FORM_WIDTH, 215);

        form.add(title);
        form.add(Box.createVerticalStrut(8));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(22));
        form.add(fields);

        center.add(form);
        return center;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 32, 0));
        bottom.setBackground(Ui.BACKGROUND);
        bottom.setBorder(new EmptyBorder(0, 0, 32, 0));

        JButton backButton = Ui.button("BACK", false);
        backButton.setPreferredSize(new Dimension(83, 31));
        backButton.addActionListener(e -> {
            new MainMenu().setVisible(true);
            dispose();
        });
        bottom.add(backButton);
        return bottom;
    }

    private void signIn() {
        String ticketId = ticketIdField.getText().trim();
        String name = nameField.getText().trim();

        if (ticketId.isEmpty() || name.isEmpty()) {
            warn("Please enter your ticket ID and your name.", "Missing Information");
            return;
        }

        String problem = Admin.checkIn(name, ticketId);
        if (problem != null) {
            warn(problem, "Login Failed");
            return;
        }

        Admin.Ticket ticket = Admin.findTicket(ticketId);
        JOptionPane.showMessageDialog(this,
                "Welcome, " + ticket.name + "!\nYour arrival was saved at " + ticket.arrival + ".",
                "Arrival Saved", JOptionPane.INFORMATION_MESSAGE);
        ticketIdField.setText("");
        nameField.setText("");
        ticketIdField.requestFocusInWindow();
    }

    private void warn(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EventLogin().setVisible(true));
    }
}
