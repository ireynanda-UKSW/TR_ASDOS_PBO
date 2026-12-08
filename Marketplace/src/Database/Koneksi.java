package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class untuk mengelola koneksi JDBC ke database MySQL {@code db_marketplace}.
 */
public class Koneksi {

    private static final Logger LOGGER = Logger.getLogger(Koneksi.class.getName());

    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DATABASE = "db_marketplace";
    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private Koneksi() {
        // Utility class
    }

    /**
     * Membuka koneksi baru ke database {@code db_marketplace}.
     * Caller disarankan menggunakan try-with-resources agar koneksi tertutup otomatis.
     *
     * @return objek {@link Connection} yang aktif
     * @throws SQLException jika driver tidak ditemukan atau koneksi gagal
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC Driver tidak ditemukan. Pastikan mysql-connector-j sudah ditambahkan ke Libraries project.", ex);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Menguji apakah koneksi ke database {@code db_marketplace} berhasil.
     *
     * @return {@code true} jika berhasil terhubung, {@code false} jika gagal
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Koneksi ke database db_marketplace gagal: " + ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Menutup koneksi secara aman tanpa melempar exception.
     *
     * @param conn koneksi yang akan ditutup
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ex) {
                LOGGER.log(Level.WARNING, "Gagal menutup koneksi database", ex);
            }
        }
    }
}
