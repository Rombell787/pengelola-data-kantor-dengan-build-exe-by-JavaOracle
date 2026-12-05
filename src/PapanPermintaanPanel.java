import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class PapanPermintaanPanel extends JPanel {

    private DefaultTableModel permintaanPapanModel;
    private JTable permintaanPapanTable;
    private TableRowSorter<DefaultTableModel> sorter;

    public PapanPermintaanPanel() {
        super(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblHeader = new JLabel("Papan Permintaan Bahan Baku Aktif");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(lblHeader, BorderLayout.NORTH);

        permintaanPapanModel = new DefaultTableModel(GlobalConfig.PAPAN_PERMINTAAN_COLUMNS, 0);
        permintaanPapanTable = new JTable(permintaanPapanModel);

        searchTable();
        loadData();
    }

    private void searchTable() {
        permintaanPapanTable.setRowHeight(25);
        permintaanPapanTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        permintaanPapanTable.getTableHeader().setBackground(GlobalConfig.ACTIVE_COLOR);
        permintaanPapanTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(permintaanPapanTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(Color.WHITE);

        JTextField tfSearch = new JTextField(25);
        tfSearch.putClientProperty("JTextField.placeholderText", "Cari Produk atau Pembuat...");

        JLabel lblSearch = new JLabel("Cari:");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        searchPanel.add(lblSearch);
        searchPanel.add(tfSearch);

        sorter = new TableRowSorter<>(permintaanPapanModel);
        permintaanPapanTable.setRowSorter(sorter);

        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                searchFilter(tfSearch.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchFilter(tfSearch.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchFilter(tfSearch.getText());
            }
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
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 1, 2, 6));
            } catch (java.util.regex.PatternSyntaxException e) {
                sorter.setRowFilter(null);
            }
        }
    }

    public void loadData() {
        permintaanPapanModel.setRowCount(0);

        Connection conn = Koneksi.getConnection();
        if (conn == null)
            return;

        String sql = "SELECT p.produk, p.kategori, p.jumlah, p.harga, p.batas_akhir, u.name AS pembuat " +
                "FROM permintaan p LEFT JOIN user u ON p.id_user = u.id " +
                "WHERE p.batas_akhir > NOW() " +
                "ORDER BY p.batas_akhir ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            int rowNum = 1;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();

                row.add(rowNum++);
                row.add(rs.getString("produk"));
                row.add(rs.getString("kategori"));
                row.add(rs.getInt("jumlah"));
                row.add("Rp " + GlobalConfig.IDR_FORMAT.format(rs.getInt("harga")));
                row.add(rs.getString("batas_akhir"));

                String pembuat = rs.getString("pembuat");
                row.add(pembuat != null ? pembuat : "User Dihapus");

                permintaanPapanModel.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data Papan Permintaan: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}