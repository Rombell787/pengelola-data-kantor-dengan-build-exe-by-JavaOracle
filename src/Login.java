
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

import org.mindrot.jbcrypt.BCrypt;

public class Login extends JFrame {
    private JTextField tfUsername;
    private JPasswordField pfPassword;
    private JButton btnLogin;
    private JLabel lblRegister;

    public Login() {
        // Setup frame
        setTitle("Login System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false); // Fixed size, tidak bisa di-resize

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(41, 128, 185); // Biru
                Color color2 = new Color(142, 68, 173); // Ungu
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 1),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel titleLabel = new JLabel("WELCOME BACK");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        centerPanel.add(titleLabel, gbc);

        JLabel subtitleLabel = new JLabel("Please login to your account");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(220, 220, 220));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        centerPanel.add(subtitleLabel, gbc);

        // Space
        gbc.gridy = 2;
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)), gbc);

        JLabel lblEmail = new JLabel("Email :");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblEmail.setForeground(Color.WHITE);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 3;
        centerPanel.add(lblEmail, gbc);

        tfUsername = new JTextField(20);
        tfUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tfUsername.setPreferredSize(new Dimension(250, 40));
        tfUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        gbc.gridx = 1;
        centerPanel.add(tfUsername, gbc);

        JLabel lblPassword = new JLabel("Password :");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPassword.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 4;
        centerPanel.add(lblPassword, gbc);

        pfPassword = new JPasswordField(20);
        pfPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pfPassword.setPreferredSize(new Dimension(250, 40));
        pfPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        gbc.gridx = 1;
        centerPanel.add(pfPassword, gbc);

        JCheckBox cbRemember = new JCheckBox("ingat diriku");
        cbRemember.setOpaque(false);
        cbRemember.setForeground(Color.WHITE);
        cbRemember.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.WEST;
        centerPanel.add(cbRemember, gbc);

        btnLogin = new JButton("LOGIN");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setBackground(new Color(52, 152, 219));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setBorderPainted(false);

        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btnLogin.setBackground(new Color(41, 128, 185));
            }

            public void mouseExited(MouseEvent evt) {
                btnLogin.setBackground(new Color(52, 152, 219));
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(30, 10, 10, 10);
        centerPanel.add(btnLogin, gbc);

        // Register link
        JPanel registerPanel = new JPanel();
        registerPanel.setOpaque(false);
        registerPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JLabel lblQuestion = new JLabel("Belum punya akun?");
        lblQuestion.setForeground(Color.WHITE);
        lblQuestion.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        lblRegister = new JLabel("Buat Akun");
        lblRegister.setForeground(new Color(52, 152, 219));
        lblRegister.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Underline effect untuk link
        lblRegister.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                lblRegister.setText("<html><u>Buat Akun</u></html>");
            }

            public void mouseExited(MouseEvent evt) {
                lblRegister.setText("Buat Akun");
            }
        });

        registerPanel.add(lblQuestion);
        registerPanel.add(lblRegister);

        gbc.gridy = 7;
        gbc.insets = new Insets(20, 10, 0, 10);
        centerPanel.add(registerPanel, gbc);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);

        // Set size dan posisi
        pack();
        setLocationRelativeTo(null); // Center window
        setupEventListeners();
    }

    // =================== entry data & validasi ===================

    private void setupEventListeners() {
        // Login button action
        btnLogin.addActionListener(e -> {
            String username = tfUsername.getText();
            String password = new String(pfPassword.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Username dan password harus diisi!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            int userId = authenticate(username, password);
            if (userId != -1) {
                GlobalConfig.setCurrentUserId(userId);
                JOptionPane.showMessageDialog(this,
                        "Login berhasil!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                openMainMenu();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Username atau password salah!",
                        "Login Gagal",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        pfPassword.addActionListener(e -> btnLogin.doClick());
        lblRegister.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openRegistration();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                Koneksi.closeConnection();
            }
        });
    }

    private int authenticate(String email, String password) {
        Connection conn = Koneksi.getConnection();
        if (conn == null)
            return -1;

        try {
            String sql = "SELECT id, password FROM user WHERE email = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String hashedPassword = rs.getString("password");

                // 🔐 cek bcrypt
                if (BCrypt.checkpw(password, hashedPassword)) {
                    int id = rs.getInt("id");
                    rs.close();
                    ps.close();
                    return id;
                }
            }

            rs.close();
            ps.close();
            return -1;

        } catch (SQLException ex) {
            ex.printStackTrace();
            return -1;
        }
    }

    private void openRegistration() {
        new Registrasi().setVisible(true);
        dispose();
    }

    private void openMainMenu() {
        new MainMenu().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Registrasi().setVisible(true));
    }
}