import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {
    private static final String URL = "jdbc:mysql://localhost:3306/mayordb";
    private static final String USER = "root";
    private static final String PASS = "";

    private static Connection conn;

    public static Connection getConnection() {
        if (conn == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(URL, USER, PASS);
                System.out.println("Koneksi MySQL berhasil!");
            } catch (ClassNotFoundException e) {
                System.out.println("Driver JDBC tidak ditemukan!");
                e.printStackTrace();
            } catch (SQLException e) {
                System.out.println("Gagal konek ke database!");
                e.printStackTrace();
            }
        }
        return conn;
    }

    public static void closeConnection() {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Koneksi MySQL ditutup.");
            } catch (SQLException e) {
                System.out.println("Gagal menutup koneksi MySQL!");
                e.printStackTrace();
            }
        }
    }

    // Contoh method untuk mengambil nilai ENUM
    public static String[] getEnumValues(String dbName, String tableName, String columnName) {
        Connection conn = Koneksi.getConnection();
        if (conn == null)
            return new String[] {};

        String sql = "SELECT COLUMN_TYPE FROM information_schema.COLUMNS " +
                "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? AND COLUMN_NAME = ?";

        try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dbName);
            ps.setString(2, tableName);
            ps.setString(3, columnName);

            java.sql.ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String enumDefinition = rs.getString("COLUMN_TYPE");

                // Ekstrak nilai di antara tanda kurung, hapus quote, dan pisahkan
                int startIndex = enumDefinition.indexOf('(') + 1;
                int endIndex = enumDefinition.lastIndexOf(')');

                if (startIndex > 0 && endIndex > startIndex) {
                    String valuesString = enumDefinition.substring(startIndex, endIndex);
                    // Menghapus tanda kutip tunggal dan memisahkannya
                    return valuesString.replace("'", "").split(",");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new String[] {}; // Mengembalikan array kosong
    }

    public static void main(String[] args) {
        getConnection();
    }
}
