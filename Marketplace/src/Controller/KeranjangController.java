package Controller;

import Database.Koneksi;
import Model.Barang;
import Model.Keranjang;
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
 * Controller untuk mengelola tabel {@code keranjang}
 * ({@code id_keranjang, id_pelanggan, id_barang, jumlah}) beserta relasinya ke {@code barang} dan {@code pelanggan}.
 */
public class KeranjangController {

    private static final Logger LOGGER = Logger.getLogger(KeranjangController.class.getName());
    private final BarangController barangController = new BarangController();
    private String lastError = "";

    public String getLastError() {
        return lastError;
    }

    /**
     * Mengambil semua item keranjang milik seorang pelanggan (dengan JOIN ke tabel {@code barang} dan {@code pelanggan}).
     */
    public List<Keranjang> getKeranjangByPelanggan(int idPelanggan) {
        lastError = "";
        List<Keranjang> list = new ArrayList<>();
        String sql = "SELECT k.id_keranjang, k.id_pelanggan, k.id_barang, k.jumlah, "
                + "p.nama AS nama_pelanggan, "
                + "b.nama_barang, b.harga AS harga_barang, b.stok AS stok_barang, b.deskripsi AS deskripsi_barang "
                + "FROM keranjang k "
                + "JOIN pelanggan p ON k.id_pelanggan = p.id_pelanggan "
                + "JOIN barang b ON k.id_barang = b.id_barang "
                + "WHERE k.id_pelanggan = ? "
                + "ORDER BY k.id_keranjang ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil data keranjang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Mengambil satu item keranjang berdasarkan {@code id_keranjang}.
     */
    public Keranjang getKeranjangById(int idKeranjang) {
        lastError = "";
        String sql = "SELECT k.id_keranjang, k.id_pelanggan, k.id_barang, k.jumlah, "
                + "p.nama AS nama_pelanggan, "
                + "b.nama_barang, b.harga AS harga_barang, b.stok AS stok_barang, b.deskripsi AS deskripsi_barang "
                + "FROM keranjang k "
                + "JOIN pelanggan p ON k.id_pelanggan = p.id_pelanggan "
                + "JOIN barang b ON k.id_barang = b.id_barang "
                + "WHERE k.id_keranjang = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKeranjang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil detail keranjang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Mengambil item keranjang berdasarkan pasangan {@code id_pelanggan} dan {@code id_barang}.
     */
    public Keranjang getKeranjangByPelangganDanBarang(int idPelanggan, int idBarang) {
        lastError = "";
        String sql = "SELECT k.id_keranjang, k.id_pelanggan, k.id_barang, k.jumlah, "
                + "p.nama AS nama_pelanggan, "
                + "b.nama_barang, b.harga AS harga_barang, b.stok AS stok_barang, b.deskripsi AS deskripsi_barang "
                + "FROM keranjang k "
                + "JOIN pelanggan p ON k.id_pelanggan = p.id_pelanggan "
                + "JOIN barang b ON k.id_barang = b.id_barang "
                + "WHERE k.id_pelanggan = ? AND k.id_barang = ? "
                + "LIMIT 1";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            ps.setInt(2, idBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal memeriksa item keranjang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Menambahkan barang ke keranjang pelanggan. Jika barang yang sama sudah ada di keranjang,
     * jumlahnya akan ditambahkan selama tidak melebihi stok tersedia.
     */
    public boolean tambahKeKeranjang(int idPelanggan, int idBarang, int jumlah) {
        lastError = "";
        if (idPelanggan <= 0 || idBarang <= 0) {
            lastError = "ID pelanggan dan ID barang harus valid.";
            return false;
        }
        if (jumlah <= 0) {
            lastError = "Jumlah barang harus lebih dari 0.";
            return false;
        }

        Barang barang = barangController.getBarangById(idBarang);
        if (barang == null) {
            lastError = "Barang tidak ditemukan.";
            return false;
        }

        Keranjang existing = getKeranjangByPelangganDanBarang(idPelanggan, idBarang);
        if (existing != null) {
            int totalBaru = existing.getJumlah() + jumlah;
            if (totalBaru > barang.getStok()) {
                lastError = "Stok tidak mencukupi. Stok tersedia: " + barang.getStok()
                        + ", di keranjang: " + existing.getJumlah() + ".";
                return false;
            }
            return updateJumlah(existing.getIdKeranjang(), totalBaru);
        }

        if (jumlah > barang.getStok()) {
            lastError = "Stok tidak mencukupi. Stok tersedia: " + barang.getStok() + ".";
            return false;
        }

        String sql = "INSERT INTO keranjang (id_pelanggan, id_barang, jumlah) VALUES (?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idPelanggan);
            ps.setInt(2, idBarang);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            lastError = "Gagal menambahkan barang ke keranjang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menambahkan item keranjang menggunakan objek {@link Keranjang}.
     */
    public boolean tambahKeKeranjang(Keranjang keranjang) {
        if (keranjang == null) {
            lastError = "Data keranjang tidak boleh kosong.";
            return false;
        }
        return tambahKeKeranjang(keranjang.getIdPelanggan(), keranjang.getIdBarang(), keranjang.getJumlah());
    }

    /**
     * Memperbarui {@code jumlah} item pada keranjang dengan validasi stok barang.
     */
    public boolean updateJumlah(int idKeranjang, int jumlahBaru) {
        lastError = "";
        if (idKeranjang <= 0) {
            lastError = "ID keranjang tidak valid.";
            return false;
        }
        if (jumlahBaru <= 0) {
            lastError = "Jumlah barang harus lebih dari 0.";
            return false;
        }

        Keranjang item = getKeranjangById(idKeranjang);
        if (item == null) {
            lastError = "Item keranjang tidak ditemukan.";
            return false;
        }
        if (jumlahBaru > item.getStokBarang()) {
            lastError = "Jumlah melebihi stok tersedia (" + item.getStokBarang() + ").";
            return false;
        }

        String sql = "UPDATE keranjang SET jumlah = ? WHERE id_keranjang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlahBaru);
            ps.setInt(2, idKeranjang);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            lastError = "Gagal memperbarui jumlah keranjang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghapus satu item dari keranjang berdasarkan {@code id_keranjang}.
     */
    public boolean hapusItemKeranjang(int idKeranjang) {
        lastError = "";
        if (idKeranjang <= 0) {
            lastError = "ID keranjang tidak valid.";
            return false;
        }

        String sql = "DELETE FROM keranjang WHERE id_keranjang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKeranjang);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Item keranjang tidak ditemukan.";
                return false;
            }
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal menghapus item keranjang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghapus seluruh isi keranjang milik seorang pelanggan.
     */
    public boolean kosongkanKeranjang(int idPelanggan) {
        lastError = "";
        if (idPelanggan <= 0) {
            lastError = "ID pelanggan tidak valid.";
            return false;
        }

        String sql = "DELETE FROM keranjang WHERE id_pelanggan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal mengosongkan keranjang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghitung total harga seluruh item di keranjang milik seorang pelanggan.
     */
    public int hitungTotalHargaKeranjang(int idPelanggan) {
        lastError = "";
        String sql = "SELECT COALESCE(SUM(k.jumlah * b.harga), 0) "
                + "FROM keranjang k "
                + "JOIN barang b ON k.id_barang = b.id_barang "
                + "WHERE k.id_pelanggan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal menghitung total harga keranjang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return 0;
    }

    /**
     * Menghitung jumlah baris item yang ada di keranjang milik seorang pelanggan.
     */
    public int getTotalItemKeranjang(int idPelanggan) {
        lastError = "";
        String sql = "SELECT COUNT(*) FROM keranjang WHERE id_pelanggan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal menghitung jumlah item keranjang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return 0;
    }

    private Keranjang mapResultSet(ResultSet rs) throws SQLException {
        Keranjang keranjang = new Keranjang(
                rs.getInt("id_keranjang"),
                rs.getInt("id_pelanggan"),
                rs.getInt("id_barang"),
                rs.getInt("jumlah"),
                rs.getString("nama_barang"),
                rs.getInt("harga_barang"),
                rs.getInt("stok_barang"),
                rs.getString("deskripsi_barang")
        );
        keranjang.setNamaPelanggan(rs.getString("nama_pelanggan"));
        return keranjang;
    }
}
