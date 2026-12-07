package smartquiztutor;

import javax.swing.*;
import java.awt.*;

// Login screen with Register
public class LoginPanel extends JPanel {

    private DataManager dm;
    private MainAppGUI app;

    private JTextField userIdField = new JTextField(15);
    private JPasswordField passwordField = new JPasswordField(15);
    private JLabel messageLabel = new JLabel(" ");

    public LoginPanel(DataManager dm, MainAppGUI app) {
        this.dm = dm;
        this.app = app;

        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);

        JLabel title = new JLabel("Smart Quiz & Study Tutor", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        add(title, c);

        c.gridy = 1;
        add(new JLabel("Please log in", SwingConstants.CENTER), c);

        c.gridwidth = 1;
        c.gridy = 2; c.gridx = 0;
        add(new JLabel("User ID:"), c);
        c.gridx = 1;
        add(userIdField, c);

        c.gridy = 3; c.gridx = 0;
        add(new JLabel("Password:"), c);
        c.gridx = 1;
        add(passwordField, c);

        JButton loginButton = new JButton("Login");
        c.gridy = 4; c.gridx = 0; c.gridwidth = 2;
        add(loginButton, c);

        JButton registerButton = new JButton("Register (new student)");
        c.gridy = 5;
        add(registerButton, c);

        messageLabel.setForeground(Color.RED);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        c.gridy = 6;
        add(messageLabel, c);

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
            messageLabel.setForeground(Color.RED);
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
            messageLabel.setForeground(new Color(0, 130, 0));
            messageLabel.setText("Account created. You can log in now.");
        } catch (InvalidInputException ex) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(ex.getMessage());
        }
    }
}
