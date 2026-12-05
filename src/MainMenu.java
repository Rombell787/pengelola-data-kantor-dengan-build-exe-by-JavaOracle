import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MainMenu extends JFrame {

    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JPanel sidebarPanel;
    private Map<String, JPanel> panels = new HashMap<>();
    private String currentName, currentEmail, currentRole, currentNomorKK;
    private JLabel lblName, lblEmail, lblRole, lblNomorKK;

    public MainMenu() {
        setTitle("Aplikasi Pembelian Bahan Baku - Dashboard Pengusaha");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        setupSidebar();
        setupContentPanel();

        SwingUtilities.invokeLater(() -> {
            cardLayout.show(contentPanel, "DASHBOARD");
            for (Component comp : sidebarPanel.getComponents()) {
                if (comp instanceof JButton && ((JButton)comp).getText().equals("Dashboard")) {
                    ((JButton)comp).setBackground(GlobalConfig.ACTIVE_COLOR);
                    break;
                }
            }
        });
    }

    private void setupSidebar() {
        sidebarPanel = new JPanel();     
        sidebarPanel.setLayout(new GridLayout(10, 1, 0, 5));
        sidebarPanel.setBackground(GlobalConfig.SIDEBAR_COLOR);
        sidebarPanel.setPreferredSize(new Dimension(220, getHeight()));
        sidebarPanel.setBorder(new EmptyBorder(20, 10, 20, 10));

        JLabel lblBrand = new JLabel("MAYOR APP", SwingConstants.CENTER);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblBrand.setForeground(GlobalConfig.TEXT_COLOR);
        sidebarPanel.add(lblBrand);

        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        addButtonToSidebar("Dashboard", "DASHBOARD", new DashboardPanel());
        addButtonToSidebar("Buat Permintaan", "BUAT_PERMINTAAN", new BuatPermintaanPanel(this)); 
        addButtonToSidebar("Papan Permintaan", "PAPAN_PERMINTAAN", new PapanPermintaanPanel()); 
        addButtonToSidebar("Riwayat Permintaan", "RIWAYAT", new RiwayatPanel()); 
        addButtonToSidebar("Profil", "PROFIL", createProfilPanel());

        sidebarPanel.add(new JLabel());
        sidebarPanel.add(new JLabel());

        JButton btnLogout = createMenuButton("Logout");
        btnLogout.setBackground(new Color(192, 57, 43));
        btnLogout.setForeground(GlobalConfig.TEXT_COLOR);
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Yakin ingin keluar?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                new Login().setVisible(true);
                dispose();
            }
        });
        sidebarPanel.add(btnLogout);

        add(sidebarPanel, BorderLayout.WEST);
    }

    private void setupContentPanel() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);

        for (Map.Entry<String, JPanel> entry : panels.entrySet()) {
            contentPanel.add(entry.getValue(), entry.getKey());
        }

        add(contentPanel, BorderLayout.CENTER);
    }

    private void loadUserData() {
        Connection conn = Koneksi.getConnection();
        if (conn != null) {
            String query = "SELECT name, nomorKK, email, pekerjaan FROM user WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, GlobalConfig.CURRENT_USER_ID);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    currentName = rs.getString("name");
                    currentNomorKK = String.valueOf(rs.getInt("nomorKK"));
                    currentEmail = rs.getString("email");
                    currentRole = rs.getString("pekerjaan");
                } else {
                    currentName = "Unknown";
                    currentNomorKK = "0";
                    currentEmail = "unknown@example.com";
                    currentRole = "Unknown";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                // Default
                currentName = "Error";
                currentNomorKK = "0";
                currentEmail = "error@example.com";
                currentRole = "Error";
            }
        } else {
            currentName = "No DB";
            currentNomorKK = "0";
            currentEmail = "nodb@example.com";
            currentRole = "No DB";
        }
    }

    private void updateUserData(String name, String pekerjaan, String email, String password) {
        Connection conn = Koneksi.getConnection();
        if (conn != null) {
            String query = "UPDATE user SET name = ?, pekerjaan = ?, email = ?";
            if (!password.isEmpty()) {
                query += ", password = ?";
            }
            query += " WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setString(1, name);
                ps.setString(2, pekerjaan);
                ps.setString(3, email);
                int paramIndex = 4;
                if (!password.isEmpty()) {
                    ps.setString(paramIndex++, password);
                }
                ps.setInt(paramIndex, GlobalConfig.CURRENT_USER_ID);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void refreshProfilPanel() {
        loadUserData();
        if (lblName != null) {
            lblName.setText("Nama: " + currentName);
            lblEmail.setText("Email: " + currentEmail);
            lblNomorKK.setText("NOmorKK: "+ currentNomorKK);
            lblRole.setText("Role: " + currentRole);
        }
    }
    
    private void addButtonToSidebar(String text, String cardName, JPanel panelInstance) {
        JButton btn = createMenuButton(text);
        panels.put(cardName, panelInstance);
        
        btn.addActionListener(e -> {
            for (Component comp : sidebarPanel.getComponents()) {
                if (comp instanceof JButton) {
                    JButton existingBtn = (JButton) comp;
                    if (existingBtn.getBackground().equals(GlobalConfig.ACTIVE_COLOR)) {
                        existingBtn.setBackground(GlobalConfig.SIDEBAR_COLOR);
                    }
                }
            }
            btn.setBackground(GlobalConfig.ACTIVE_COLOR);
            cardLayout.show(contentPanel, cardName);
            
            // Trigger refresh data
            if (panelInstance instanceof DashboardPanel) {
                ((DashboardPanel) panelInstance).loadData();
            } else if (panelInstance instanceof PapanPermintaanPanel) {
                ((PapanPermintaanPanel) panelInstance).loadData();
            } else if (panelInstance instanceof RiwayatPanel) {
                ((RiwayatPanel) panelInstance).loadData();
            }
        });
        
        sidebarPanel.add(btn);
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btn.setForeground(GlobalConfig.TEXT_COLOR);
        btn.setBackground(GlobalConfig.SIDEBAR_COLOR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 0));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn.getBackground() != GlobalConfig.ACTIVE_COLOR)
                    btn.setBackground(GlobalConfig.HOVER_COLOR);
            }

            public void mouseExited(MouseEvent e) {
                if (btn.getBackground() != GlobalConfig.ACTIVE_COLOR)
                    btn.setBackground(GlobalConfig.SIDEBAR_COLOR);
            }
        });
        return btn;
    }
    
   private JPanel createProfilPanel() {
        // Load data user
        loadUserData();
        
        JPanel container = new JPanel(new BorderLayout(0, 20));
        container.setBackground(Color.WHITE);
        container.setBorder(new EmptyBorder(30, 30, 30, 30));
        
        JLabel title = new JLabel("Informasi Profil Pengguna");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(GlobalConfig.SIDEBAR_COLOR);
        container.add(title, BorderLayout.NORTH);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15); // Margin
        gbc.anchor = GridBagConstraints.WEST;

        // Photo Panel (Round Placeholder)
        JPanel photoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(189, 195, 199)); // Grey/Blue-Grey color
                g2d.fillOval(0, 0, 120, 120);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 48));
                g2d.drawString("U", 45, 75); // Initial placeholder
            }
        };
        photoPanel.setPreferredSize(new Dimension(120, 120));
        photoPanel.setBackground(Color.WHITE);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = 5; // Mencakup semua baris info
        panel.add(photoPanel, gbc);

        JSeparator separator = new JSeparator(SwingConstants.VERTICAL);
        separator.setPreferredSize(new Dimension(1, 140));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridheight = 5;
        gbc.fill = GridBagConstraints.VERTICAL;
        panel.add(separator, gbc);

        gbc.gridheight = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 2; // Pindah ke kolom 2

        gbc.gridy = 0;
        lblName = new JLabel("Nama: " + currentName);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 20));
        panel.add(lblName, gbc);

        gbc.gridy = 1;
        lblEmail = new JLabel("Email: " + currentEmail);
        lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lblEmail, gbc);

        gbc.gridy = 2;
        lblNomorKK = new JLabel("Nomor KK: " + currentNomorKK);
        lblNomorKK.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lblNomorKK, gbc);

        gbc.gridy = 3;
        lblRole = new JLabel("Role: " + currentRole);
        lblRole.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        panel.add(lblRole, gbc);

        gbc.gridy = 4;
        JButton btnEdit = new JButton("Edit Profil");
        btnEdit.setBackground(GlobalConfig.ACTIVE_COLOR);
        btnEdit.setForeground(Color.WHITE);
        btnEdit.setFocusPainted(false);
        btnEdit.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        panel.add(btnEdit, gbc);

        btnEdit.addActionListener(e -> EditProfilDialog(this));
        
        container.add(panel, BorderLayout.CENTER);
        return container;
    }

    private void EditProfilDialog(JFrame parent) {
        Connection conn = Koneksi.getConnection();
        String[] pekerjaanValues = Koneksi.getEnumValues("mayordb", "user", "pekerjaan");
        if (pekerjaanValues.length == 0) {
             pekerjaanValues = new String[]{"Pengusaha", "Manager", "Owner"}; 
        }
        
        JDialog dialog = new JDialog(parent, "Edit Profil Pengguna", true);
        dialog.setSize(450, 400); 
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout()); // Gunakan GBL untuk tata letak form yang lebih baik
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0; 

        // Komponen Input
        JTextField txtName = new JTextField(currentName);
        JTextField txtNomorKK = new JTextField(currentNomorKK);
        txtNomorKK.setEditable(false); 
        txtNomorKK.setBackground(new Color(240, 240, 240));
        
        JComboBox<String> cbPekerjaan = new JComboBox<>(pekerjaanValues);
        cbPekerjaan.setSelectedItem(currentRole);
        
        JTextField txtEmail = new JTextField(currentEmail);
        JPasswordField txtPassword = new JPasswordField();

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3; formPanel.add(new JLabel("Nama:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.7; formPanel.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3; formPanel.add(new JLabel("Nomor KK:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7; formPanel.add(txtNomorKK, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3; formPanel.add(new JLabel("Pekerjaan:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.7; formPanel.add(cbPekerjaan, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3; formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 0.7; formPanel.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.3; formPanel.add(new JLabel("Password Baru:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 0.7; formPanel.add(txtPassword, gbc);
        
        dialog.add(formPanel, BorderLayout.CENTER);

        JButton btnSave = new JButton("Simpan Perubahan");
        btnSave.setBackground(GlobalConfig.ACTIVE_COLOR);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        btnSave.addActionListener(e -> {
            String newPassword = new String(txtPassword.getPassword());

            if (txtName.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nama dan Email tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!txtEmail.getText().contains("@")) {
                JOptionPane.showMessageDialog(dialog, "Email harus mengandung karakter '@'!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            updateUserData(txtName.getText(), (String) cbPekerjaan.getSelectedItem(), txtEmail.getText(), newPassword);

            refreshProfilPanel();
            
            JOptionPane.showMessageDialog(dialog,
                    "Profil berhasil diperbarui.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(245, 245, 245));
        buttonPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        buttonPanel.add(btnSave);

        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Registrasi().setVisible(true));
    }
}