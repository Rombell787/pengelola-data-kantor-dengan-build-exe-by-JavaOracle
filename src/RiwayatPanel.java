import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.StringTokenizer;
import java.util.Vector;

public class RiwayatPanel extends JPanel {
    
    private DefaultTableModel riwayatTableModel;
    private JTable riwayatTable;
    private TableRowSorter<DefaultTableModel> sorter;

    public RiwayatPanel() {
        super(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblHeader = new JLabel("Riwayat Permintaan Saya");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(lblHeader, BorderLayout.NORTH);

        riwayatTableModel = new DefaultTableModel(GlobalConfig.RIWAYAT_COLUMNS, 0); 
        riwayatTable = new JTable(riwayatTableModel);
        
        setupSearchAndTable();
        add(createButtonPanel(), BorderLayout.SOUTH);
        loadData(); 
    }
    
    private void setupSearchAndTable() {
        if (riwayatTable.getColumnModel().getColumnCount() > 0) {
            riwayatTable.getColumnModel().removeColumn(riwayatTable.getColumnModel().getColumn(0));
        }

        riwayatTable.setRowHeight(25);
        riwayatTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        riwayatTable.getTableHeader().setBackground(GlobalConfig.SIDEBAR_COLOR);
        riwayatTable.getTableHeader().setForeground(GlobalConfig.TEXT_COLOR);

        JScrollPane scrollPane = new JScrollPane(riwayatTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); 
        
        // --- PENAMBAHAN SEARCH ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(Color.WHITE);
        
        JTextField tfSearch = new JTextField(25);
        tfSearch.putClientProperty("JTextField.placeholderText", "Cari Produk...");
        
        JLabel lblSearch = new JLabel("Cari:");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        searchPanel.add(lblSearch);
        searchPanel.add(tfSearch);
        
        sorter = new TableRowSorter<>(riwayatTableModel);
        riwayatTable.setRowSorter(sorter);

        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { searchFilter(tfSearch.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { searchFilter(tfSearch.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { searchFilter(tfSearch.getText()); }
        });
        
        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.add(searchPanel, BorderLayout.NORTH);
        centerContainer.add(scrollPane, BorderLayout.CENTER);
        
        add(centerContainer, BorderLayout.CENTER);
    }
    
    private void searchFilter(String text) {
        if (text.length() == 0) {
            sorter.setRowFilter(null);
        } else {
            try {
                // Filter kolom 1 (Produk), 2 (Kategori), dan seterusnya
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 2, 3)); 
            } catch (java.util.regex.PatternSyntaxException e) {
                sorter.setRowFilter(null);
            }
        }
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Hapus");
        JButton btnExport = new JButton("Ekspor (CSV)");
        JButton btnImport = new JButton("Impor (CSV)");
        
        btnEdit.addActionListener(e -> editRiwayat());
        btnDelete.addActionListener(e -> deleteRiwayat());
        btnExport.addActionListener(e -> eksporRiwayat());
        btnImport.addActionListener(e -> importRiwayat());
        
        btnEdit.setBackground(new Color(243, 156, 18));
        btnDelete.setBackground(new Color(192, 57, 43));
        btnExport.setBackground(new Color(39, 174, 96));
        btnImport.setBackground(new Color(52, 152, 219));
        btnEdit.setForeground(GlobalConfig.TEXT_COLOR);
        btnDelete.setForeground(GlobalConfig.TEXT_COLOR);
        btnExport.setForeground(GlobalConfig.TEXT_COLOR);
        btnImport.setForeground(GlobalConfig.TEXT_COLOR);
        
        buttonPanel.add(btnImport);
        buttonPanel.add(btnExport);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        
        return buttonPanel;
    }

    public void loadData() {
        riwayatTableModel.setRowCount(0);

        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        
        String sql = "SELECT id, produk, kategori, jumlah, harga, batas_akhir FROM permintaan WHERE id_user = ? ORDER BY batas_akhir DESC"; 

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, GlobalConfig.CURRENT_USER_ID); 

            ResultSet rs = ps.executeQuery();
            int rowNum = 1;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                
                row.add(rs.getInt("id")); 
                row.add(rowNum++);        
                row.add(rs.getString("produk"));
                row.add(rs.getString("kategori"));
                row.add(rs.getInt("jumlah"));
                row.add("Rp " + GlobalConfig.IDR_FORMAT.format(rs.getInt("harga"))); 
                row.add(rs.getString("batas_akhir"));

                riwayatTableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data riwayat: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void editRiwayat() {
        int selectedRow = riwayatTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris untuk diedit.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = riwayatTable.convertRowIndexToModel(selectedRow);
        
        int dbId = (int) riwayatTableModel.getValueAt(modelRow, 0); 
        String namaProduk = (String) riwayatTableModel.getValueAt(modelRow, 2); 
        String kategori = (String) riwayatTableModel.getValueAt(modelRow, 3);
        int jumlah = (int) riwayatTableModel.getValueAt(modelRow, 4);
        
        // Parsing harga
        String hargaFormatted = (String) riwayatTableModel.getValueAt(modelRow, 5); 
        String hargaStr = hargaFormatted.replace("Rp ", "").replace(".", ""); 
        int harga;
        try {
            harga = Integer.parseInt(hargaStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengurai Harga.", "Error Data", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String batasAkhir = (String) riwayatTableModel.getValueAt(modelRow, 6);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Permintaan ID: " + dbId, true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 20));
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextField tfProduk = new JTextField(namaProduk);
        JComboBox<String> cbKategori = getKategoriComboBox();
        cbKategori.setSelectedItem(kategori);
        JTextField tfJumlah = new JTextField(String.valueOf(jumlah));
        JTextField tfHarga = new JTextField(String.valueOf(harga));
        JTextField tfBatasAkhir = new JTextField(batasAkhir);

        formPanel.add(new JLabel("Nama Produk:"));
        formPanel.add(tfProduk);
        formPanel.add(new JLabel("Kategori:"));
        formPanel.add(cbKategori);
        formPanel.add(new JLabel("Jumlah (Kg):"));
        formPanel.add(tfJumlah);
        formPanel.add(new JLabel("Harga per Kg (Rp):"));
        formPanel.add(tfHarga);
        formPanel.add(new JLabel("Batas Akhir (YYYY-MM-DD HH:MM:SS):"));
        formPanel.add(tfBatasAkhir);
        dialog.add(formPanel, BorderLayout.CENTER);

        JButton btnSimpan = new JButton("Simpan Perubahan");
        btnSimpan.setBackground(GlobalConfig.ACTIVE_COLOR);
        btnSimpan.setForeground(GlobalConfig.TEXT_COLOR);
        btnSimpan.addActionListener(e -> {
            try {
                int newJumlah = Integer.parseInt(tfJumlah.getText());
                int newHarga = Integer.parseInt(tfHarga.getText());
                String newKategori = (String) cbKategori.getSelectedItem();
                String newProduk = tfProduk.getText();
                String newBatasAkhir = tfBatasAkhir.getText();
                
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(newBatasAkhir); 

                Connection conn = Koneksi.getConnection();
                if (conn != null) {
                    String updateSql = "UPDATE permintaan SET produk=?, kategori=?, jumlah=?, harga=?, batas_akhir=? WHERE id=? AND id_user=?";
                    try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                        ps.setString(1, newProduk);
                        ps.setString(2, newKategori);
                        ps.setInt(3, newJumlah);
                        ps.setInt(4, newHarga);
                        ps.setString(5, newBatasAkhir); 
                        ps.setInt(6, dbId);
                        ps.setInt(7, GlobalConfig.CURRENT_USER_ID); 

                        if (ps.executeUpdate() > 0) {
                            JOptionPane.showMessageDialog(dialog, "Permintaan berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                            dialog.dispose();
                            loadData(); 
                            // Memastikan Papan Permintaan juga ter-refresh
                            refreshPapanPermintaan();
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Gagal memperbarui data.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Jumlah dan Harga harus berupa angka.", "Error Input", JOptionPane.ERROR_MESSAGE);
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Format Batas Akhir Tanggal/Waktu salah.", "Error Input", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnSimpan);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private JComboBox<String> getKategoriComboBox() {
        String[] kategoriOptions = Koneksi.getEnumValues("mayordb", "permintaan", "kategori");
        if (kategoriOptions.length == 0) {
            kategoriOptions = new String[] { "Sembako", "Sayuran", "Daging", "Lainnya" }; 
        }
        return new JComboBox<>(kategoriOptions);
    }

    private void deleteRiwayat() {
        int selectedRow = riwayatTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris untuk dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus permintaan ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int modelRow = riwayatTable.convertRowIndexToModel(selectedRow);
            int dbId = (int) riwayatTableModel.getValueAt(modelRow, 0); 

            Connection conn = Koneksi.getConnection();
            if (conn != null) {
                String deleteSql = "DELETE FROM permintaan WHERE id = ? AND id_user = ?";
                try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                    ps.setInt(1, dbId);
                    ps.setInt(2, GlobalConfig.CURRENT_USER_ID); 

                    if (ps.executeUpdate() > 0) {
                        JOptionPane.showMessageDialog(this, "Permintaan berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                        loadData(); 
                        refreshPapanPermintaan(); 
                    } else {
                        JOptionPane.showMessageDialog(this, "Gagal menghapus data.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Error database: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                }
            }
        }
    }
    
    private void refreshPapanPermintaan() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof MainMenu) {
        }
    }

    private void eksporRiwayat() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Data Riwayat Permintaan (CSV)");
        fileChooser.setSelectedFile(
                new File("RiwayatPermintaan_" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".csv"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try (FileWriter fw = new FileWriter(fileToSave)) {
                
                // ... (Logika Ekspor sama seperti sebelumnya) ...
                for (int i = 2; i < GlobalConfig.RIWAYAT_COLUMNS.length; i++) {
                    fw.write(GlobalConfig.RIWAYAT_COLUMNS[i] + (i == GlobalConfig.RIWAYAT_COLUMNS.length - 1 ? "" : ","));
                }
                fw.write("\n");

                for (int i = 0; i < riwayatTableModel.getRowCount(); i++) {
                    for (int j = 2; j < riwayatTableModel.getColumnCount(); j++) {
                        String cellData = riwayatTableModel.getValueAt(i, j).toString().replace("Rp ", "").replace(".", "");
                        fw.write(cellData + (j == riwayatTableModel.getColumnCount() - 1 ? "" : ","));
                    }
                    fw.write("\n");
                }
                JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke:\n" + fileToSave.getAbsolutePath(), "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void importRiwayat() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Pilih File CSV untuk Import Permintaan");
        int userSelection = fileChooser.showOpenDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToImport = fileChooser.getSelectedFile();
            int importedCount = 0;

            try (BufferedReader br = new BufferedReader(new FileReader(fileToImport))) {
                String line;
                Connection conn = Koneksi.getConnection();
                if (conn == null) throw new SQLException("Koneksi database gagal.");

                String insertSql = "INSERT INTO permintaan (produk, kategori, jumlah, harga, batas_akhir, tanggal, id_user) VALUES (?, ?, ?, ?, ?, NOW(), ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {

                    br.readLine();

                    while ((line = br.readLine()) != null) {
                        if (line.trim().isEmpty()) continue;

                        StringTokenizer st = new StringTokenizer(line, ",");
                        if (st.countTokens() == 5) {
                            String produk = st.nextToken().trim();
                            String kategori = st.nextToken().trim();
                            int jumlah = Integer.parseInt(st.nextToken().trim());
                            int harga = Integer.parseInt(st.nextToken().trim());
                            String batasAkhirStr = st.nextToken().trim();
                            
                            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(batasAkhirStr);

                            ps.setString(1, produk);
                            ps.setString(2, kategori);
                            ps.setInt(3, jumlah);
                            ps.setInt(4, harga);
                            ps.setString(5, batasAkhirStr);
                            ps.setInt(6, GlobalConfig.CURRENT_USER_ID); 

                            ps.executeUpdate();
                            importedCount++;
                        }
                    }
                }
                JOptionPane.showMessageDialog(this, importedCount + " data berhasil diimpor!", "Sukses Import", JOptionPane.INFORMATION_MESSAGE);
                loadData(); 
                refreshPapanPermintaan(); 

            } catch (FileNotFoundException e) {
                JOptionPane.showMessageDialog(this, "File tidak ditemukan.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Gagal membaca file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Format data Jumlah atau Harga salah di file CSV.", "Error Data", JOptionPane.ERROR_MESSAGE);
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this, "Format Batas Akhir Tanggal/Waktu salah di file CSV. Gunakan YYYY-MM-DD HH:MM:SS.", "Error Data", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error database saat import: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}