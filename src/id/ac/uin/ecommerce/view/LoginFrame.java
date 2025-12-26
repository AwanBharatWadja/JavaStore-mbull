package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.model.User;
import id.ac.uin.ecommerce.service.AuthService;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JButton btnLogin = new JButton("Login");
    private final JButton btnCancel = new JButton("Batal");
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("Login - E-Commerce Desktop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(380, 220);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
        initEvents();
    }

    private void initUI() {
        JPanel panelMain = new JPanel(new BorderLayout());
        panelMain.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel lblTitle = new JLabel("E-Commerce Desktop", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JPanel panelForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        JLabel lblUser = new JLabel("Username:");
        JLabel lblPass = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelForm.add(lblUser, gbc);
        gbc.gridx = 1;
        panelForm.add(txtUsername, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelForm.add(lblPass, gbc);
        gbc.gridx = 1;
        panelForm.add(txtPassword, gbc);
        JPanel panelButtons = new JPanel();
        panelButtons.add(btnLogin);
        panelButtons.add(btnCancel);
        panelMain.add(lblTitle, BorderLayout.NORTH);
        panelMain.add(panelForm, BorderLayout.CENTER);
        panelMain.add(panelButtons, BorderLayout.SOUTH);
        setContentPane(panelMain);
    }

    private void initEvents() {
        btnLogin.addActionListener(e -> doLogin());
        btnCancel.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnLogin);
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password tidak boleh kosong.", "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        User user = authService.login(username, password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Username atau password salah.", "Login Gagal",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Selamat datang, " + user.getFullName(), "Login Berhasil",
                JOptionPane.INFORMATION_MESSAGE);
        MainFrame main = new MainFrame(user);
        main.setVisible(true);
        dispose();
    }
}
