package Controller;

import Database.Koneksi;
import Model.Barang;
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
 * Controller untuk mengelola operasi CRUD dan manajemen stok pada tabel {@code barang}.
 */
public class BarangController {

    private static final Logger LOGGER = Logger.getLogger(BarangController.class.getName());
    private String lastError = "";

    public String getLastError() {
        return lastError;
    }

    /**
     * Mengambil seluruh data barang dari database.
     */
    public List<Barang> getAllBarang() {
        lastError = "";
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT id_barang, nama_barang, harga, stok, deskripsi FROM barang ORDER BY id_barang ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil data barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Mengambil daftar barang yang stoknya masih tersedia ({@code stok > 0}).
     */
    public List<Barang> getBarangTersedia() {
        lastError = "";
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT id_barang, nama_barang, harga, stok, deskripsi FROM barang WHERE stok > 0 ORDER BY id_barang ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil data barang tersedia: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Mengambil data barang berdasarkan {@code id_barang}.
     */
    public Barang getBarangById(int idBarang) {
        lastError = "";
        String sql = "SELECT id_barang, nama_barang, harga, stok, deskripsi FROM barang WHERE id_barang = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil data barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Mengambil data barang berdasarkan {@code nama_barang} (exact match).
     */
    public Barang getBarangByNama(String namaBarang) {
        lastError = "";
        if (isBlank(namaBarang)) {
            return null;
        }

        String sql = "SELECT id_barang, nama_barang, harga, stok, deskripsi FROM barang WHERE nama_barang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaBarang.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mencari barang berdasarkan nama: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Mencari barang berdasarkan {@code id_barang}, {@code nama_barang}, atau {@code deskripsi}.
     */
    public List<Barang> cariBarang(String keyword) {
        lastError = "";
        if (isBlank(keyword)) {
            return getAllBarang();
        }

        List<Barang> list = new ArrayList<>();
        String sql = "SELECT id_barang, nama_barang, harga, stok, deskripsi FROM barang "
                + "WHERE CAST(id_barang AS CHAR) LIKE ? OR nama_barang LIKE ? OR deskripsi LIKE ? "
                + "ORDER BY id_barang ASC";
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
            lastError = "Gagal mencari barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Menambahkan barang baru ke tabel {@code barang}.
     * Jika {@code barang.getIdBarang() > 0}, kode barang tersebut akan digunakan secara eksplisit;
     * jika {@code <= 0}, database akan menghasilkan {@code id_barang} otomatis (AUTO_INCREMENT).
     */
    public boolean tambahBarang(Barang barang) {
        lastError = "";
        if (!validasiBarang(barang)) {
            return false;
        }

        if (barang.getIdBarang() > 0) {
            if (getBarangById(barang.getIdBarang()) != null) {
                lastError = "Kode barang " + barang.getIdBarang() + " sudah digunakan.";
                return false;
            }
            String sql = "INSERT INTO barang (id_barang, nama_barang, harga, stok, deskripsi) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = Koneksi.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, barang.getIdBarang());
                ps.setString(2, barang.getNamaBarang().trim());
                ps.setInt(3, barang.getHarga());
                ps.setInt(4, barang.getStok());
                ps.setString(5, barang.getDeskripsi() == null ? "" : barang.getDeskripsi().trim());
                return ps.executeUpdate() > 0;
            } catch (SQLException ex) {
                lastError = "Gagal menambahkan barang: " + ex.getMessage();
                LOGGER.log(Level.SEVERE, lastError, ex);
            }
            return false;
        }

        String sql = "INSERT INTO barang (nama_barang, harga, stok, deskripsi) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, barang.getNamaBarang().trim());
            ps.setInt(2, barang.getHarga());
            ps.setInt(3, barang.getStok());
            ps.setString(4, barang.getDeskripsi() == null ? "" : barang.getDeskripsi().trim());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        barang.setIdBarang(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException ex) {
            lastError = "Gagal menambahkan barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Memperbarui data barang, termasuk jika {@code id_barang} diubah dari {@code idBarangLama}.
     */
    public boolean updateBarang(int idBarangLama, Barang barang) {
        lastError = "";
        if (idBarangLama <= 0 || barang == null || barang.getIdBarang() <= 0) {
            lastError = "Kode barang tidak valid.";
            return false;
        }
        if (idBarangLama == barang.getIdBarang()) {
            return updateBarang(barang);
        }
        if (!validasiBarang(barang)) {
            return false;
        }
        if (getBarangById(barang.getIdBarang()) != null) {
            lastError = "Kode barang " + barang.getIdBarang() + " sudah digunakan.";
            return false;
        }

        String sql = "UPDATE barang SET id_barang = ?, nama_barang = ?, harga = ?, stok = ?, deskripsi = ? WHERE id_barang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, barang.getIdBarang());
            ps.setString(2, barang.getNamaBarang().trim());
            ps.setInt(3, barang.getHarga());
            ps.setInt(4, barang.getStok());
            ps.setString(5, barang.getDeskripsi() == null ? "" : barang.getDeskripsi().trim());
            ps.setInt(6, idBarangLama);

            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Data barang dengan ID " + idBarangLama + " tidak ditemukan.";
                return false;
            }
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal memperbarui barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Memperbarui data barang berdasarkan {@code id_barang}.
     */
    public boolean updateBarang(Barang barang) {
        lastError = "";
        if (barang == null || barang.getIdBarang() <= 0) {
            lastError = "ID barang tidak valid.";
            return false;
        }
        if (!validasiBarang(barang)) {
            return false;
        }

        String sql = "UPDATE barang SET nama_barang = ?, harga = ?, stok = ?, deskripsi = ? WHERE id_barang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getNamaBarang().trim());
            ps.setInt(2, barang.getHarga());
            ps.setInt(3, barang.getStok());
            ps.setString(4, barang.getDeskripsi() == null ? "" : barang.getDeskripsi().trim());
            ps.setInt(5, barang.getIdBarang());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Data barang dengan ID " + barang.getIdBarang() + " tidak ditemukan.";
                return false;
            }
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal memperbarui barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Mengubah jumlah stok barang secara langsung.
     */
    public boolean updateStok(int idBarang, int stokBaru) {
        lastError = "";
        if (idBarang <= 0) {
            lastError = "ID barang tidak valid.";
            return false;
        }
        if (stokBaru < 0) {
            lastError = "Stok tidak boleh kurang dari 0.";
            return false;
        }

        String sql = "UPDATE barang SET stok = ? WHERE id_barang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stokBaru);
            ps.setInt(2, idBarang);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Barang dengan ID " + idBarang + " tidak ditemukan.";
                return false;
            }
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal memperbarui stok barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Mengurangi stok barang secara atomik jika stok mencukupi.
     */
    public boolean kurangiStok(int idBarang, int jumlah) {
        lastError = "";
        if (idBarang <= 0 || jumlah <= 0) {
            lastError = "ID barang dan jumlah pengurangan harus lebih dari 0.";
            return false;
        }

        String sql = "UPDATE barang SET stok = stok - ? WHERE id_barang = ? AND stok >= ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, idBarang);
            ps.setInt(3, jumlah);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Stok barang tidak mencukupi atau barang tidak ditemukan.";
                return false;
            }
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal mengurangi stok barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menambahkan stok barang.
     */
    public boolean tambahStok(int idBarang, int jumlah) {
        lastError = "";
        if (idBarang <= 0 || jumlah <= 0) {
            lastError = "ID barang dan jumlah penambahan harus lebih dari 0.";
            return false;
        }

        String sql = "UPDATE barang SET stok = stok + ? WHERE id_barang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, idBarang);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Barang dengan ID " + idBarang + " tidak ditemukan.";
                return false;
            }
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal menambah stok barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghapus data barang berdasarkan {@code id_barang}.
     */
    public boolean hapusBarang(int idBarang) {
        lastError = "";
        if (idBarang <= 0) {
            lastError = "ID barang tidak valid.";
            return false;
        }

        String sql = "DELETE FROM barang WHERE id_barang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Data barang dengan ID " + idBarang + " tidak ditemukan.";
                return false;
            }
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal menghapus barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghitung jumlah total jenis barang di database.
     */
    public int getTotalBarang() {
        lastError = "";
        String sql = "SELECT COUNT(*) FROM barang";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            lastError = "Gagal menghitung total barang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return 0;
    }

    private boolean validasiBarang(Barang barang) {
        if (barang == null || isBlank(barang.getNamaBarang())) {
            lastError = "Nama barang tidak boleh kosong.";
            return false;
        }
        if (barang.getHarga() < 0) {
            lastError = "Harga barang tidak boleh negatif.";
            return false;
        }
        if (barang.getStok() < 0) {
            lastError = "Stok barang tidak boleh negatif.";
            return false;
        }
        return true;
    }

    private Barang mapResultSet(ResultSet rs) throws SQLException {
        return new Barang(
                rs.getInt("id_barang"),
                rs.getString("nama_barang"),
                rs.getInt("harga"),
                rs.getInt("stok"),
                rs.getString("deskripsi")
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
