import java.awt.Color;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class GlobalConfig {

    public static int CURRENT_USER_ID = 1; // Default

    public static final Color SIDEBAR_COLOR = new Color(44, 62, 80);
    public static final Color ACTIVE_COLOR = new Color(52, 152, 219);
    public static final Color HOVER_COLOR = new Color(52, 73, 94);
    public static final Color TEXT_COLOR = Color.WHITE;
    public static final Color PANEL_COLOR = new Color(236, 240, 241); 

    public static final DecimalFormat IDR_FORMAT = (DecimalFormat) NumberFormat.getNumberInstance(Locale.GERMAN);

    static {
        IDR_FORMAT.applyPattern("#,##0");
    }

    // Header Kolom
    public static final String[] RIWAYAT_COLUMNS = { "ID_DB", "No", "Produk", "Kategori", "Jumlah (Kg)", "Harga/Kg", "Batas Akhir" };
    public static final String[] PAPAN_PERMINTAAN_COLUMNS = { "No", "Produk", "Kategori", "Jumlah (Kg)", "Harga/Kg", "Batas Akhir", "Pembuat" };

    public static void setCurrentUserId(int id) {
        CURRENT_USER_ID = id;
    }

    private GlobalConfig() {}
}