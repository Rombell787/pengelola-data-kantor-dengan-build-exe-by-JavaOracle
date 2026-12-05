import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardPanel extends JPanel {

    private JPanel statsContainer;

    public DashboardPanel() {
        super(new BorderLayout(20, 20));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Dashboard Pengusaha");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(GlobalConfig.SIDEBAR_COLOR);
        add(title, BorderLayout.NORTH);

        statsContainer = createStatsContainer();
        add(statsContainer, BorderLayout.CENTER);
    }

    public void loadData() {
        remove(statsContainer);
        statsContainer = createStatsContainer();
        add(statsContainer, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JPanel createStatsContainer() {
        JPanel statsContainer = new JPanel(new GridBagLayout());
        statsContainer.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; 
        gbc.insets = new Insets(10, 5, 10, 5); 

        // --- Ambil Data ---
        long totalPermintaan = 0;
        long totalBiaya = 0;
        double hargaPanganSaatIni = 00; 
        double totalVolume = 0;

        Connection conn = Koneksi.getConnection();
        if (conn != null) {
            try {
                String sqlPermintaan = "SELECT COUNT(id) AS total FROM permintaan WHERE batas_akhir > NOW() AND id_user = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlPermintaan)) {
                    ps.setInt(1, GlobalConfig.CURRENT_USER_ID);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        totalPermintaan = rs.getLong("total");
                    }
                }

                String sqlBiaya = "SELECT SUM(jumlah * harga) AS total, SUM(jumlah) AS volume FROM permintaan WHERE id_user = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlBiaya)) {
                    ps.setInt(1, GlobalConfig.CURRENT_USER_ID); 
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        totalBiaya = rs.getLong("total");
                        totalVolume = rs.getDouble("volume");
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.5; 
        statsContainer.add(createStatCard("Permintaan Aktif", String.valueOf(totalPermintaan), "Permintaan"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.5; 
        statsContainer.add(createStatCard("Total Volume Permintaan", GlobalConfig.IDR_FORMAT.format(totalVolume) + " Kg", "Total Volume"), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2; 
        gbc.weightx = 1.0; 
        String infoBiaya = "Rp " + GlobalConfig.IDR_FORMAT.format(totalBiaya);
        String infoHarga = "," + GlobalConfig.IDR_FORMAT.format(hargaPanganSaatIni) + "/permintaan";
        statsContainer.add(createBigStatCard("Biaya Pengadaan", infoBiaya, infoHarga), gbc);
        
        return statsContainer;
    }

    private JPanel createStatCard(String title, String value, String unit) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(GlobalConfig.PANEL_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(1, 1, 1, 1), 
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValue.setForeground(GlobalConfig.SIDEBAR_COLOR); 
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel lblUnit = new JLabel(unit, SwingConstants.RIGHT);
        lblUnit.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        card.add(lblUnit, BorderLayout.SOUTH);

        return card;
    }
    
    private JPanel createBigStatCard(String title, String mainValue, String subValue) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(new Color(22, 160, 133)); 
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(1, 1, 1, 1), 
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblTitle.setForeground(GlobalConfig.TEXT_COLOR);
        
        JLabel lblMainValue = new JLabel(mainValue);
        lblMainValue.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblMainValue.setForeground(GlobalConfig.TEXT_COLOR); 
        
        JLabel lblSubValue = new JLabel(subValue, SwingConstants.RIGHT);
        lblSubValue.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubValue.setForeground(new Color(200, 200, 200));
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(lblMainValue, BorderLayout.WEST);
        centerPanel.add(lblSubValue, BorderLayout.EAST);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);

        return card;
    }
}