package Controller;

import Database.Koneksi;
import Model.Pelanggan;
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
 * Controller untuk mengelola operasi CRUD, registrasi, dan autentikasi pada tabel {@code pelanggan}.
 */
public class PelangganController {

    private static final Logger LOGGER = Logger.getLogger(PelangganController.class.getName());
    private String lastError = "";

    public String getLastError() {
        return lastError;
    }

    /**
     * Memverifikasi login pelanggan berdasarkan {@code username} dan {@code password}.
     */
    public Pelanggan login(String username, String password) {
        lastError = "";
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            lastError = "Username dan password tidak boleh kosong.";
            return null;
        }

        String sql = "SELECT id_pelanggan, username, password, nama FROM pelanggan WHERE username = ? AND password = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
            lastError = "Username atau password pelanggan salah.";
        } catch (SQLException ex) {
            lastError = "Gagal melakukan login pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Mendaftarkan pelanggan baru (alias untuk {@link #tambahPelanggan(Pelanggan)}).
     */
    public boolean register(Pelanggan pelanggan) {
        return tambahPelanggan(pelanggan);
    }

    /**
     * Mengambil seluruh data pelanggan dari database.
     */
    public List<Pelanggan> getAllPelanggan() {
        lastError = "";
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT id_pelanggan, username, password, nama FROM pelanggan ORDER BY id_pelanggan ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil data pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Mengambil data pelanggan berdasarkan {@code id_pelanggan}.
     */
    public Pelanggan getPelangganById(int idPelanggan) {
        lastError = "";
        String sql = "SELECT id_pelanggan, username, password, nama FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil data pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Mengambil data pelanggan berdasarkan {@code username}.
     */
    public Pelanggan getPelangganByUsername(String username) {
        lastError = "";
        if (isBlank(username)) {
            return null;
        }

        String sql = "SELECT id_pelanggan, username, password, nama FROM pelanggan WHERE username = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mencari pelanggan berdasarkan username: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Mencari pelanggan berdasarkan {@code id_pelanggan}, {@code username}, atau {@code nama}.
     */
    public List<Pelanggan> cariPelanggan(String keyword) {
        lastError = "";
        if (isBlank(keyword)) {
            return getAllPelanggan();
        }

        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT id_pelanggan, username, password, nama FROM pelanggan "
                + "WHERE CAST(id_pelanggan AS CHAR) LIKE ? OR username LIKE ? OR nama LIKE ? "
                + "ORDER BY id_pelanggan ASC";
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
            lastError = "Gagal mencari data pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Menambahkan pelanggan baru ke tabel {@code pelanggan}.
     */
    public boolean tambahPelanggan(Pelanggan pelanggan) {
        lastError = "";
        if (pelanggan == null || isBlank(pelanggan.getUsername()) || isBlank(pelanggan.getPassword())) {
            lastError = "Username dan password pelanggan tidak boleh kosong.";
            return false;
        }

        String username = pelanggan.getUsername().trim();
        String nama = isBlank(pelanggan.getNama()) ? username : pelanggan.getNama().trim();

        if (isUsernameExists(username)) {
            lastError = "Username '" + username + "' sudah digunakan.";
            return false;
        }

        String sql = "INSERT INTO pelanggan (username, password, nama) VALUES (?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, pelanggan.getPassword());
            ps.setString(3, nama);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        pelanggan.setIdPelanggan(keys.getInt(1));
                    }
                }
                pelanggan.setUsername(username);
                pelanggan.setNama(nama);
                return true;
            }
        } catch (SQLException ex) {
            lastError = "Gagal menambahkan pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Memperbarui data pelanggan yang sudah ada berdasarkan {@code id_pelanggan}.
     */
    public boolean updatePelanggan(Pelanggan pelanggan) {
        lastError = "";
        if (pelanggan == null || pelanggan.getIdPelanggan() <= 0) {
            lastError = "ID pelanggan tidak valid.";
            return false;
        }
        if (isBlank(pelanggan.getUsername()) || isBlank(pelanggan.getPassword())) {
            lastError = "Username dan password pelanggan tidak boleh kosong.";
            return false;
        }

        String username = pelanggan.getUsername().trim();
        String nama = isBlank(pelanggan.getNama()) ? username : pelanggan.getNama().trim();

        if (isUsernameExistsForOther(username, pelanggan.getIdPelanggan())) {
            lastError = "Username '" + username + "' sudah digunakan oleh pelanggan lain.";
            return false;
        }

        String sql = "UPDATE pelanggan SET username = ?, password = ?, nama = ? WHERE id_pelanggan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, pelanggan.getPassword());
            ps.setString(3, nama);
            ps.setInt(4, pelanggan.getIdPelanggan());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Data pelanggan dengan ID " + pelanggan.getIdPelanggan() + " tidak ditemukan.";
                return false;
            }
            pelanggan.setUsername(username);
            pelanggan.setNama(nama);
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal memperbarui data pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghapus pelanggan berdasarkan {@code id_pelanggan}.
     */
    public boolean hapusPelanggan(int idPelanggan) {
        lastError = "";
        if (idPelanggan <= 0) {
            lastError = "ID pelanggan tidak valid.";
            return false;
        }

        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Data pelanggan dengan ID " + idPelanggan + " tidak ditemukan.";
                return false;
            }
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal menghapus pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Mengecek apakah {@code username} sudah terdaftar di tabel {@code pelanggan}.
     */
    public boolean isUsernameExists(String username) {
        if (isBlank(username)) {
            return false;
        }
        String sql = "SELECT 1 FROM pelanggan WHERE username = ? LIMIT 1";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            lastError = "Gagal memeriksa username pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghitung jumlah total akun pelanggan di database.
     */
    public int getTotalPelanggan() {
        lastError = "";
        String sql = "SELECT COUNT(*) FROM pelanggan";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            lastError = "Gagal menghitung total pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return 0;
    }

    private boolean isUsernameExistsForOther(String username, int excludeIdPelanggan) {
        String sql = "SELECT 1 FROM pelanggan WHERE username = ? AND id_pelanggan <> ? LIMIT 1";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, excludeIdPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            lastError = "Gagal memeriksa duplikasi username pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    private Pelanggan mapResultSet(ResultSet rs) throws SQLException {
        return new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("nama")
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
