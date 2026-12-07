package smartquiztutor;

import javax.swing.*;
import java.awt.*;

// Login screen (blue theme) with Register
public class LoginPanel extends JPanel {

    private DataManager dm;
    private MainAppGUI app;

    private JTextField userIdField = new JTextField(15);
    private JPasswordField passwordField = new JPasswordField(15);
    private JLabel messageLabel = new JLabel(" ");

    public LoginPanel(DataManager dm, MainAppGUI app) {
        this.dm = dm;
        this.app = app;

        setLayout(new BorderLayout());

        // ----- Blue header band -----
        JLabel title = new JLabel("Smart Quiz & Study Tutor", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Learn, practise and get AI explanations",
                SwingConstants.CENTER);
        subtitle.setForeground(Color.WHITE);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(MainAppGUI.BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));
        header.add(title);
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        // ----- Login card in the middle -----
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 225), 1),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);

        JLabel loginTitle = new JLabel("Please log in", SwingConstants.CENTER);
        loginTitle.setFont(new Font("Arial", Font.BOLD, 20));
        loginTitle.setForeground(MainAppGUI.BLUE);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        card.add(loginTitle, c);

        c.gridwidth = 1;
        c.gridy = 1; c.gridx = 0;
        card.add(new JLabel("User ID:"), c);
        c.gridx = 1;
        card.add(userIdField, c);

        c.gridy = 2; c.gridx = 0;
        card.add(new JLabel("Password:"), c);
        c.gridx = 1;
        card.add(passwordField, c);

        JButton loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(200, 36));
        c.gridy = 3; c.gridx = 0; c.gridwidth = 2;
        card.add(loginButton, c);

        JButton registerButton = new JButton("Register (new student)");
        registerButton.setPreferredSize(new Dimension(200, 36));
        c.gridy = 4;
        card.add(registerButton, c);

        messageLabel.setForeground(MainAppGUI.RED);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        c.gridy = 5;
        card.add(messageLabel, c);

        JPanel centre = new JPanel(new GridBagLayout());   // keeps the card in the middle
        centre.add(card);
        add(centre, BorderLayout.CENTER);

        // Click the button OR press Enter in the password box
        loginButton.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());
        registerButton.addActionListener(e -> doRegister());
    }

    // Asks DataManager to check the login. A wrong login throws InvalidInputException.
    private void doLogin() {
        try {
            String userId = userIdField.getText();
            String password = new String(passwordField.getPassword());
            User user = dm.login(userId, password);

            messageLabel.setText(" ");
            userIdField.setText("");
            passwordField.setText("");
            app.showDashboard(user);                 // open the right dashboard
        } catch (InvalidInputException ex) {
            messageLabel.setForeground(MainAppGUI.RED);
            messageLabel.setText(ex.getMessage());   // show the error, no crash
            passwordField.setText("");
        }
    }

    // Opens a small form and creates a new student account.
    // DataManager throws InvalidInputException for empty fields, "|", or a duplicate ID.
    private void doRegister() {
        JTextField idField = new JTextField(12);
        JTextField nameField = new JTextField(12);
        JPasswordField passField = new JPasswordField(12);

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("User ID:"));
        form.add(idField);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Password:"));
        form.add(passField);

        int result = JOptionPane.showConfirmDialog(this, form, "Register new student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;                                  // the user pressed Cancel
        }

        try {
            dm.addUser(new Student(idField.getText().trim(), nameField.getText().trim()),
                    new String(passField.getPassword()));
            dm.saveUsers();                          // save to users.txt right away
            messageLabel.setForeground(MainAppGUI.GREEN);
            messageLabel.setText("Account created. You can log in now.");
        } catch (InvalidInputException ex) {
            messageLabel.setForeground(MainAppGUI.RED);
            messageLabel.setText(ex.getMessage());
        }
    }
}