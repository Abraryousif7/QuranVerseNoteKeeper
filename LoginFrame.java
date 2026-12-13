import java.awt.*;
import java.awt.event.ActionListener;
import java.util.Arrays;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    public LoginFrame() {
        super("Quran Verse Note Keeper - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JButton loginButton = new JButton("Login");
        JButton exitButton = new JButton("Exit");

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(exitButton);
        panel.add(loginButton);
        add(panel);

        ActionListener login = e -> login();
        loginButton.addActionListener(login);
        passwordField.addActionListener(login);
        exitButton.addActionListener(e -> System.exit(0));

        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        char[] password = passwordField.getPassword();
        boolean ok = usernameField.getText().equals("admin")
                && Arrays.equals(password, "admin".toCharArray());
        Arrays.fill(password, '\0');
        if (ok) {
            dispose();
            new MainFrame().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }
}
