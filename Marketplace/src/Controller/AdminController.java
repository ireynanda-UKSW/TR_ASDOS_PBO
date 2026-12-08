package Controller;

import Database.Koneksi;
import Model.Admin;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller untuk mengelola operasi CRUD dan autentikasi pada tabel {@code admin}.
 */
public class AdminController {

    private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());
    private String lastError = "";

    public String getLastError() {
        return lastError;
    }

    /**
     * Memverifikasi login admin berdasarkan {@code username} dan {@code password}.
     */
    public Admin login(String username, String password) {
        lastError = "";
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            lastError = "Username dan password tidak boleh kosong.";
            return null;
        }

        String sql = "SELECT id_admin, username, password, nama FROM admin WHERE username = ? AND password = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
            lastError = "Username atau password admin salah.";
        } catch (SQLException ex) {
            lastError = "Gagal melakukan login admin: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Mengambil seluruh data admin dari database.
     */
    public List<Admin> getAllAdmin() {
        lastError = "";
        List<Admin> list = new ArrayList<>();
        String sql = "SELECT id_admin, username, password, nama FROM admin ORDER BY id_admin ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil data admin: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Mengambil data admin berdasarkan {@code id_admin}.
     */
    public Admin getAdminById(int idAdmin) {
        lastError = "";
        String sql = "SELECT id_admin, username, password, nama FROM admin WHERE id_admin = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAdmin);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil data admin: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Mengambil data admin berdasarkan {@code username}.
     */
    public Admin getAdminByUsername(String username) {
        lastError = "";
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT id_admin, username, password, nama FROM admin WHERE username = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mencari admin berdasarkan username: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Mencari admin berdasarkan {@code id_admin}, {@code username}, atau {@code nama}.
     */
    public List<Admin> cariAdmin(String keyword) {
        lastError = "";
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllAdmin();
        }

        List<Admin> list = new ArrayList<>();
        String sql = "SELECT id_admin, username, password, nama FROM admin "
                + "WHERE CAST(id_admin AS CHAR) LIKE ? OR username LIKE ? OR nama LIKE ? "
                + "ORDER BY id_admin ASC";
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mencari data admin: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Menambahkan data admin baru ke tabel {@code admin}.
     */
    public boolean tambahAdmin(Admin admin) {
        lastError = "";
        if (admin == null || isBlank(admin.getUsername()) || isBlank(admin.getPassword())) {
            lastError = "Username dan password admin tidak boleh kosong.";
            return false;
        }

        String username = admin.getUsername().trim();
        String nama = isBlank(admin.getNama()) ? username : admin.getNama().trim();

        if (isUsernameExists(username)) {
            lastError = "Username '" + username + "' sudah digunakan.";
            return false;
        }

        String sql = "INSERT INTO admin (username, password, nama) VALUES (?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, admin.getPassword());
            ps.setString(3, nama);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        admin.setIdAdmin(keys.getInt(1));
                    }
                }
                admin.setUsername(username);
                admin.setNama(nama);
                return true;
            }
        } catch (SQLException ex) {
            lastError = "Gagal menambahkan admin: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Memperbarui data admin yang sudah ada berdasarkan {@code id_admin}.
     */
    public boolean updateAdmin(Admin admin) {
        lastError = "";
        if (admin == null || admin.getIdAdmin() <= 0) {
            lastError = "ID admin tidak valid.";
            return false;
        }
        if (isBlank(admin.getUsername()) || isBlank(admin.getPassword())) {
            lastError = "Username dan password admin tidak boleh kosong.";
            return false;
        }

        String username = admin.getUsername().trim();
        String nama = isBlank(admin.getNama()) ? username : admin.getNama().trim();

        if (isUsernameExistsForOther(username, admin.getIdAdmin())) {
            lastError = "Username '" + username + "' sudah digunakan oleh admin lain.";
            return false;
        }

        String sql = "UPDATE admin SET username = ?, password = ?, nama = ? WHERE id_admin = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, admin.getPassword());
            ps.setString(3, nama);
            ps.setInt(4, admin.getIdAdmin());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Data admin dengan ID " + admin.getIdAdmin() + " tidak ditemukan.";
                return false;
            }
            admin.setUsername(username);
            admin.setNama(nama);
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal memperbarui data admin: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghapus data admin berdasarkan {@code id_admin}.
     */
    public boolean hapusAdmin(int idAdmin) {
        lastError = "";
        if (idAdmin <= 0) {
            lastError = "ID admin tidak valid.";
            return false;
        }

        String sql = "DELETE FROM admin WHERE id_admin = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAdmin);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Data admin dengan ID " + idAdmin + " tidak ditemukan.";
                return false;
            }
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal menghapus admin: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Mengecek apakah {@code username} sudah terdaftar di tabel {@code admin}.
     */
    public boolean isUsernameExists(String username) {
        if (isBlank(username)) {
            return false;
        }
        String sql = "SELECT 1 FROM admin WHERE username = ? LIMIT 1";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            lastError = "Gagal memeriksa username admin: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghitung jumlah total akun admin di database.
     */
    public int getTotalAdmin() {
        lastError = "";
        String sql = "SELECT COUNT(*) FROM admin";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            lastError = "Gagal menghitung total admin: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return 0;
    }

    private boolean isUsernameExistsForOther(String username, int excludeIdAdmin) {
        String sql = "SELECT 1 FROM admin WHERE username = ? AND id_admin <> ? LIMIT 1";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, excludeIdAdmin);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            lastError = "Gagal memeriksa duplikasi username admin: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    private Admin mapResultSet(ResultSet rs) throws SQLException {
        return new Admin(
                rs.getInt("id_admin"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("nama")
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
