import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BuatPermintaanPanel extends JPanel {
    
    private MainMenu parentFrame; //pindah CardLayout

    public BuatPermintaanPanel(MainMenu parentFrame) {
        super(new BorderLayout());
        this.parentFrame = parentFrame;
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel lblHeader = new JLabel("Buat Permintaan Bahan Baku");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        add(lblHeader, BorderLayout.NORTH);

        add(createFormPanel(), BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 20)); 
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        JTextField tfProduk = new JTextField();
        JComboBox<String> cbKategori = getKategoriComboBox();
        JTextField tfJumlah = new JTextField();
        JTextField tfHarga = new JTextField();
        
        // Atur Batas Akhir default 7 hari dari sekarang
        JFormattedTextField tfTanggalBatas = new JFormattedTextField(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        tfTanggalBatas.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000)));

        formPanel.add(new JLabel("Nama Produk:"));
        formPanel.add(tfProduk);

        formPanel.add(new JLabel("Kategori:"));
        formPanel.add(cbKategori);

        formPanel.add(new JLabel("Jumlah (Kg):"));
        formPanel.add(tfJumlah);

        formPanel.add(new JLabel("Harga per Kg (Rp):"));
        formPanel.add(tfHarga);
        
        formPanel.add(new JLabel("Tanggal Mulai:"));
        JFormattedTextField tfTanggalMulai = new JFormattedTextField(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        tfTanggalMulai.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        tfTanggalMulai.setEditable(false);
        formPanel.add(tfTanggalMulai);

        formPanel.add(new JLabel("Batas Akhir:"));
        formPanel.add(tfTanggalBatas);


        JButton btnSimpan = new JButton("Kirim Permintaan");
        btnSimpan.setBackground(GlobalConfig.ACTIVE_COLOR);
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSimpan.addActionListener(e -> simpanPermintaan(
            tfProduk.getText(), 
            (String) cbKategori.getSelectedItem(), 
            tfJumlah.getText(), 
            tfHarga.getText(), 
            tfTanggalBatas.getText()
        ));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(btnSimpan);

        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.setBackground(Color.WHITE);
        centerContainer.add(formPanel, BorderLayout.NORTH);
        centerContainer.add(buttonPanel, BorderLayout.CENTER);
        
        return centerContainer;
    }
    
    private JComboBox<String> getKategoriComboBox() {
        String[] kategoriOptions = Koneksi.getEnumValues("mayordb", "permintaan", "kategori");
        return new JComboBox<>(kategoriOptions);
    }
    
    private void simpanPermintaan(String produk, String kategori, String jumlahStr, String hargaStr, String batasAkhirStr) {
        try {
            if (produk.isEmpty() || jumlahStr.isEmpty() || hargaStr.isEmpty() || batasAkhirStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua kolom harus diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int jumlah = Integer.parseInt(jumlahStr);
            int harga = Integer.parseInt(hargaStr);
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date batasAkhir = sdf.parse(batasAkhirStr);
            
            Connection conn = Koneksi.getConnection();
            if (conn == null) throw new SQLException("Koneksi database gagal.");
            
            String sql = "INSERT INTO permintaan (produk, kategori, jumlah, harga, batas_akhir, tanggal, id_user) VALUES (?, ?, ?, ?, ?, NOW(), ?)";
            
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, produk);
                ps.setString(2, kategori);
                ps.setInt(3, jumlah);
                ps.setInt(4, harga);
                ps.setTimestamp(5, new java.sql.Timestamp(batasAkhir.getTime()));
                ps.setInt(6, GlobalConfig.CURRENT_USER_ID); 
                
                if (ps.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Permintaan berhasil dikirim!", "Sukses", JOptionPane.INFORMATION_MESSAGE);

                    CardLayout cl = (CardLayout) parentFrame.getContentPane().getLayout();
                    cl.show(parentFrame.getContentPane(), "RIWAYAT");
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan permintaan.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah dan Harga harus berupa angka.", "Error Input", JOptionPane.ERROR_MESSAGE);
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Format Batas Akhir Tanggal/Waktu salah. Gunakan YYYY-MM-DD HH:MM:SS.", "Error Input", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}