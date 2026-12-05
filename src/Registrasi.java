import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
// Add import for BCrypt
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

public class Registrasi extends JFrame {
    private JTextField tfName, tfNomorKK, tfEmail;
    private JPasswordField pfPassword;
    private JButton btnRegister;
    private JLabel lblLogin;

    public Registrasi() {
        setTitle("Registration System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                Color color1 = new Color(41, 128, 185);
                Color color2 = new Color(142, 68, 173);
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 1),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        JLabel titleLabel = new JLabel("CREATE ACCOUNT");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        centerPanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 2;
        centerPanel.add(createLabel("Full Name:"), gbc);
        tfName = createTextField();
        gbc.gridy = 2;
        centerPanel.add(tfName, gbc);

        gbc.gridy = 3;
        centerPanel.add(createLabel("Nomor KK:"), gbc);
        tfNomorKK = createTextField();

        tfNomorKK.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c))
                    e.consume();
            }
        });
        gbc.gridy = 4;
        centerPanel.add(tfNomorKK, gbc);

        gbc.gridy = 5;
        centerPanel.add(createLabel("Email Address:"), gbc);
        tfEmail = createTextField();
        gbc.gridy = 6;
        centerPanel.add(tfEmail, gbc);

        gbc.gridy = 7;
        centerPanel.add(createLabel("Password:"), gbc);
        pfPassword = new JPasswordField(20);
        pfPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pfPassword.setPreferredSize(new Dimension(280, 35));
        gbc.gridy = 8;
        centerPanel.add(pfPassword, gbc);

        btnRegister = new JButton("REGISTER");
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnRegister.setBackground(new Color(46, 204, 113));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFocusPainted(false);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));

        gbc.gridy = 9;
        gbc.insets = new Insets(20, 0, 10, 0);
        centerPanel.add(btnRegister, gbc);

        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        loginPanel.setOpaque(false);
        JLabel lblText = new JLabel("Sudah punya akun? ");
        lblText.setForeground(Color.WHITE);

        lblLogin = new JLabel("Login disini");
        lblLogin.setForeground(new Color(52, 152, 219)); // Biru muda
        lblLogin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        lblLogin.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                openLogin();
            }

            public void mouseEntered(MouseEvent e) {
                lblLogin.setText("<html><u>Login disini</u></html>");
            }

            public void mouseExited(MouseEvent e) {
                lblLogin.setText("Login disini");
            }
        });

        loginPanel.add(lblText);
        loginPanel.add(lblLogin);
        gbc.gridy = 10;
        centerPanel.add(loginPanel, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);
        pack();
        setLocationRelativeTo(null);

        btnRegister.addActionListener(e -> performRegistration());
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField(20);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setPreferredSize(new Dimension(280, 35));
        return tf;
    }

    private void performRegistration() {
        String name = tfName.getText().trim();
        String kk = tfNomorKK.getText().trim();
        String email = tfEmail.getText().trim();
        String pass = new String(pfPassword.getPassword());

        if (name.isEmpty() || kk.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Email harus mengandung karakter '@'!", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Connection conn = Koneksi.getConnection();

        // HASH password dengan bcrypt
        String hashedPassword = BCrypt.hashpw(pass, BCrypt.gensalt(10));
        if (conn != null) {
            try {
                String sql = "INSERT INTO user (name, nomorKK, email, password) VALUES (?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, kk);
                ps.setString(3, email);
                ps.setString(4, hashedPassword); // ⬅️ SIMPAN HASH

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Registrasi Berhasil!\nSilakan Login.",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE);
                    openLogin();
                }
                ps.close();
            } catch (SQLIntegrityConstraintViolationException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal: Nomor KK atau Email sudah terdaftar!",
                        "Duplicate Data",
                        JOptionPane.WARNING_MESSAGE);
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                        this,
                        "Database Error: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

    }

    private void openLogin() {
        new Login().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Registrasi().setVisible(true));
    }
}