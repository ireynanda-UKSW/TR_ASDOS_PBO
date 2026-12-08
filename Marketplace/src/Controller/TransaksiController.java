package Controller;

import Database.Koneksi;
import Model.DetailPembelian;
import Model.Keranjang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller untuk mengelola transaksi pembelian pada tabel {@code detail_pembelian}
 * ({@code id_detail, id_pelanggan, id_barang, jumlah, total_harga}) serta proses checkout
 * atomik dari tabel {@code keranjang} dan pengurangan stok di tabel {@code barang}.
 */
public class TransaksiController {

    private static final Logger LOGGER = Logger.getLogger(TransaksiController.class.getName());
    private String lastError = "";

    public String getLastError() {
        return lastError;
    }

    /**
     * Mengambil seluruh data {@code detail_pembelian} beserta nama pelanggan dan nama barang.
     */
    public List<DetailPembelian> getAllDetailPembelian() {
        lastError = "";
        List<DetailPembelian> list = new ArrayList<>();
        String sql = "SELECT dp.id_detail, dp.id_pelanggan, dp.id_barang, dp.jumlah, dp.total_harga, "
                + "p.nama AS nama_pelanggan, "
                + "b.nama_barang, b.harga AS harga_barang "
                + "FROM detail_pembelian dp "
                + "JOIN pelanggan p ON dp.id_pelanggan = p.id_pelanggan "
                + "JOIN barang b ON dp.id_barang = b.id_barang "
                + "ORDER BY dp.id_detail DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil data pembelian: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Mengambil satu record {@code detail_pembelian} berdasarkan {@code id_detail}.
     */
    public DetailPembelian getDetailPembelianById(int idDetail) {
        lastError = "";
        String sql = "SELECT dp.id_detail, dp.id_pelanggan, dp.id_barang, dp.jumlah, dp.total_harga, "
                + "p.nama AS nama_pelanggan, "
                + "b.nama_barang, b.harga AS harga_barang "
                + "FROM detail_pembelian dp "
                + "JOIN pelanggan p ON dp.id_pelanggan = p.id_pelanggan "
                + "JOIN barang b ON dp.id_barang = b.id_barang "
                + "WHERE dp.id_detail = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDetail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil detail pembelian: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return null;
    }

    /**
     * Mengambil riwayat pembelian milik seorang pelanggan berdasarkan {@code id_pelanggan}.
     */
    public List<DetailPembelian> getDetailPembelianByPelanggan(int idPelanggan) {
        lastError = "";
        List<DetailPembelian> list = new ArrayList<>();
        String sql = "SELECT dp.id_detail, dp.id_pelanggan, dp.id_barang, dp.jumlah, dp.total_harga, "
                + "p.nama AS nama_pelanggan, "
                + "b.nama_barang, b.harga AS harga_barang "
                + "FROM detail_pembelian dp "
                + "JOIN pelanggan p ON dp.id_pelanggan = p.id_pelanggan "
                + "JOIN barang b ON dp.id_barang = b.id_barang "
                + "WHERE dp.id_pelanggan = ? "
                + "ORDER BY dp.id_detail DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mengambil riwayat pembelian pelanggan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Mencari pesanan berdasarkan {@code id_detail}, nama/username pelanggan, atau nama barang.
     */
    public List<DetailPembelian> cariDetailPembelian(String keyword) {
        lastError = "";
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllDetailPembelian();
        }

        List<DetailPembelian> list = new ArrayList<>();
        String sql = "SELECT dp.id_detail, dp.id_pelanggan, dp.id_barang, dp.jumlah, dp.total_harga, "
                + "p.nama AS nama_pelanggan, "
                + "b.nama_barang, b.harga AS harga_barang "
                + "FROM detail_pembelian dp "
                + "JOIN pelanggan p ON dp.id_pelanggan = p.id_pelanggan "
                + "JOIN barang b ON dp.id_barang = b.id_barang "
                + "WHERE CAST(dp.id_detail AS CHAR) LIKE ? "
                + "OR p.nama LIKE ? "
                + "OR p.username LIKE ? "
                + "OR b.nama_barang LIKE ? "
                + "ORDER BY dp.id_detail DESC";
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException ex) {
            lastError = "Gagal mencari data pembelian: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return list;
    }

    /**
     * Memproses checkout seluruh isi {@code keranjang} milik pelanggan secara atomik:
     * memvalidasi stok, memindahkan item ke {@code detail_pembelian}, mengurangi {@code barang.stok},
     * dan mengosongkan {@code keranjang} pelanggan tersebut.
     */
    public boolean checkout(int idPelanggan) {
        lastError = "";
        if (idPelanggan <= 0) {
            lastError = "ID pelanggan tidak valid.";
            return false;
        }

        String sqlSelectCart = "SELECT k.id_keranjang, k.id_pelanggan, k.id_barang, k.jumlah, "
                + "b.nama_barang, b.harga, b.stok "
                + "FROM keranjang k "
                + "JOIN barang b ON k.id_barang = b.id_barang "
                + "WHERE k.id_pelanggan = ? "
                + "FOR UPDATE";
        String sqlInsertDetail = "INSERT INTO detail_pembelian (id_pelanggan, id_barang, jumlah, total_harga) "
                + "VALUES (?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE barang SET stok = stok - ? WHERE id_barang = ? AND stok >= ?";
        String sqlClearCart = "DELETE FROM keranjang WHERE id_pelanggan = ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            List<Keranjang> cartItems = new ArrayList<>();
            Map<Integer, Integer> remainingStockByBarang = new HashMap<>();

            try (PreparedStatement psCart = conn.prepareStatement(sqlSelectCart)) {
                psCart.setInt(1, idPelanggan);
                try (ResultSet rs = psCart.executeQuery()) {
                    while (rs.next()) {
                        Keranjang item = new Keranjang(
                                rs.getInt("id_keranjang"),
                                rs.getInt("id_pelanggan"),
                                rs.getInt("id_barang"),
                                rs.getInt("jumlah"),
                                rs.getString("nama_barang"),
                                rs.getInt("harga"),
                                rs.getInt("stok"),
                                ""
                        );
                        cartItems.add(item);
                        remainingStockByBarang.putIfAbsent(item.getIdBarang(), item.getStokBarang());
                    }
                }
            }

            if (cartItems.isEmpty()) {
                conn.rollback();
                lastError = "Keranjang belanja kosong.";
                return false;
            }

            // Validasi stok untuk seluruh item terlebih dahulu
            for (Keranjang item : cartItems) {
                if (item.getJumlah() <= 0) {
                    conn.rollback();
                    lastError = "Jumlah untuk barang '" + item.getNamaBarang() + "' tidak valid.";
                    return false;
                }
                int sisaStok = remainingStockByBarang.getOrDefault(item.getIdBarang(), 0);
                if (item.getJumlah() > sisaStok) {
                    conn.rollback();
                    lastError = "Stok barang '" + item.getNamaBarang()
                            + "' tidak mencukupi (tersedia: " + sisaStok + ", diminta: " + item.getJumlah() + ").";
                    return false;
                }
                remainingStockByBarang.put(item.getIdBarang(), sisaStok - item.getJumlah());
            }

            // Simpan ke detail_pembelian dan kurangi stok barang
            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsertDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {
                for (Keranjang item : cartItems) {
                    int totalHarga = item.getHargaBarang() * item.getJumlah();

                    psInsert.setInt(1, item.getIdPelanggan());
                    psInsert.setInt(2, item.getIdBarang());
                    psInsert.setInt(3, item.getJumlah());
                    psInsert.setInt(4, totalHarga);
                    psInsert.executeUpdate();

                    psStok.setInt(1, item.getJumlah());
                    psStok.setInt(2, item.getIdBarang());
                    psStok.setInt(3, item.getJumlah());
                    int updated = psStok.executeUpdate();
                    if (updated == 0) {
                        conn.rollback();
                        lastError = "Gagal mengurangi stok barang '" + item.getNamaBarang() + "'.";
                        return false;
                    }
                }
            }

            // Kosongkan keranjang pelanggan
            try (PreparedStatement psClear = conn.prepareStatement(sqlClearCart)) {
                psClear.setInt(1, idPelanggan);
                psClear.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException ex) {
            rollbackQuietly(conn);
            lastError = "Gagal memproses checkout: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
            return false;
        } finally {
            restoreAutoCommitAndClose(conn);
        }
    }

    /**
     * Memproses checkout untuk satu item keranjang tertentu berdasarkan {@code id_keranjang} secara atomik.
     */
    public boolean checkoutItem(int idKeranjang) {
        lastError = "";
        if (idKeranjang <= 0) {
            lastError = "ID keranjang tidak valid.";
            return false;
        }

        String sqlSelect = "SELECT k.id_keranjang, k.id_pelanggan, k.id_barang, k.jumlah, "
                + "b.nama_barang, b.harga, b.stok "
                + "FROM keranjang k "
                + "JOIN barang b ON k.id_barang = b.id_barang "
                + "WHERE k.id_keranjang = ? "
                + "FOR UPDATE";
        String sqlInsertDetail = "INSERT INTO detail_pembelian (id_pelanggan, id_barang, jumlah, total_harga) "
                + "VALUES (?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE barang SET stok = stok - ? WHERE id_barang = ? AND stok >= ?";
        String sqlDeleteCart = "DELETE FROM keranjang WHERE id_keranjang = ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            int idPelanggan;
            int idBarang;
            int jumlah;
            int harga;
            int stok;
            String namaBarang;

            try (PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
                ps.setInt(1, idKeranjang);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        lastError = "Item keranjang tidak ditemukan.";
                        return false;
                    }
                    idPelanggan = rs.getInt("id_pelanggan");
                    idBarang = rs.getInt("id_barang");
                    jumlah = rs.getInt("jumlah");
                    harga = rs.getInt("harga");
                    stok = rs.getInt("stok");
                    namaBarang = rs.getString("nama_barang");
                }
            }

            if (jumlah <= 0 || jumlah > stok) {
                conn.rollback();
                lastError = "Stok barang '" + namaBarang + "' tidak mencukupi (tersedia: " + stok + ").";
                return false;
            }

            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsertDetail)) {
                psInsert.setInt(1, idPelanggan);
                psInsert.setInt(2, idBarang);
                psInsert.setInt(3, jumlah);
                psInsert.setInt(4, harga * jumlah);
                psInsert.executeUpdate();
            }

            try (PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {
                psStok.setInt(1, jumlah);
                psStok.setInt(2, idBarang);
                psStok.setInt(3, jumlah);
                if (psStok.executeUpdate() == 0) {
                    conn.rollback();
                    lastError = "Stok barang '" + namaBarang + "' tidak mencukupi.";
                    return false;
                }
            }

            try (PreparedStatement psDelete = conn.prepareStatement(sqlDeleteCart)) {
                psDelete.setInt(1, idKeranjang);
                psDelete.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException ex) {
            rollbackQuietly(conn);
            lastError = "Gagal memproses pembayaran item keranjang: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
            return false;
        } finally {
            restoreAutoCommitAndClose(conn);
        }
    }

    /**
     * Pembelian langsung tanpa melalui keranjang secara atomik (validasi stok, insert
     * {@code detail_pembelian}, dan kurangi {@code barang.stok}).
     */
    public boolean beliLangsung(int idPelanggan, int idBarang, int jumlah) {
        lastError = "";
        if (idPelanggan <= 0 || idBarang <= 0 || jumlah <= 0) {
            lastError = "ID pelanggan, ID barang, dan jumlah harus lebih dari 0.";
            return false;
        }

        String sqlSelectBarang = "SELECT nama_barang, harga, stok FROM barang WHERE id_barang = ? FOR UPDATE";
        String sqlInsertDetail = "INSERT INTO detail_pembelian (id_pelanggan, id_barang, jumlah, total_harga) "
                + "VALUES (?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE barang SET stok = stok - ? WHERE id_barang = ? AND stok >= ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            String namaBarang;
            int harga;
            int stok;

            try (PreparedStatement ps = conn.prepareStatement(sqlSelectBarang)) {
                ps.setInt(1, idBarang);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        lastError = "Barang tidak ditemukan.";
                        return false;
                    }
                    namaBarang = rs.getString("nama_barang");
                    harga = rs.getInt("harga");
                    stok = rs.getInt("stok");
                }
            }

            if (jumlah > stok) {
                conn.rollback();
                lastError = "Stok barang '" + namaBarang + "' tidak mencukupi (tersedia: " + stok + ").";
                return false;
            }

            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsertDetail)) {
                psInsert.setInt(1, idPelanggan);
                psInsert.setInt(2, idBarang);
                psInsert.setInt(3, jumlah);
                psInsert.setInt(4, harga * jumlah);
                psInsert.executeUpdate();
            }

            try (PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {
                psStok.setInt(1, jumlah);
                psStok.setInt(2, idBarang);
                psStok.setInt(3, jumlah);
                if (psStok.executeUpdate() == 0) {
                    conn.rollback();
                    lastError = "Gagal mengurangi stok barang '" + namaBarang + "'.";
                    return false;
                }
            }

            conn.commit();
            return true;
        } catch (SQLException ex) {
            rollbackQuietly(conn);
            lastError = "Gagal memproses pembelian langsung: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
            return false;
        } finally {
            restoreAutoCommitAndClose(conn);
        }
    }

    /**
     * Menyimpan record {@code detail_pembelian} secara langsung ke database.
     */
    public boolean tambahDetailPembelian(DetailPembelian detail) {
        lastError = "";
        if (detail == null || detail.getIdPelanggan() <= 0 || detail.getIdBarang() <= 0 || detail.getJumlah() <= 0) {
            lastError = "Data detail pembelian tidak valid.";
            return false;
        }
        if (detail.getTotalHarga() < 0) {
            lastError = "Total harga tidak boleh negatif.";
            return false;
        }

        String sql = "INSERT INTO detail_pembelian (id_pelanggan, id_barang, jumlah, total_harga) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, detail.getIdPelanggan());
            ps.setInt(2, detail.getIdBarang());
            ps.setInt(3, detail.getJumlah());
            ps.setInt(4, detail.getTotalHarga());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        detail.setIdDetail(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException ex) {
            lastError = "Gagal menyimpan detail pembelian: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghapus data pembelian berdasarkan {@code id_detail}.
     */
    public boolean hapusDetailPembelian(int idDetail) {
        lastError = "";
        if (idDetail <= 0) {
            lastError = "ID detail pembelian tidak valid.";
            return false;
        }

        String sql = "DELETE FROM detail_pembelian WHERE id_detail = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDetail);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                lastError = "Data pembelian dengan ID " + idDetail + " tidak ditemukan.";
                return false;
            }
            return true;
        } catch (SQLException ex) {
            lastError = "Gagal menghapus data pembelian: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return false;
    }

    /**
     * Menghitung jumlah total pesanan di tabel {@code detail_pembelian}.
     */
    public int getTotalPesanan() {
        lastError = "";
        String sql = "SELECT COUNT(*) FROM detail_pembelian";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            lastError = "Gagal menghitung total pesanan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return 0;
    }

    /**
     * Menghitung total pendapatan seluruh pembelian di tabel {@code detail_pembelian}.
     */
    public int getTotalPendapatan() {
        lastError = "";
        String sql = "SELECT COALESCE(SUM(total_harga), 0) FROM detail_pembelian";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            lastError = "Gagal menghitung total pendapatan: " + ex.getMessage();
            LOGGER.log(Level.SEVERE, lastError, ex);
        }
        return 0;
    }

    private DetailPembelian mapResultSet(ResultSet rs) throws SQLException {
        return new DetailPembelian(
                rs.getInt("id_detail"),
                rs.getInt("id_pelanggan"),
                rs.getInt("id_barang"),
                rs.getInt("jumlah"),
                rs.getInt("total_harga"),
                rs.getString("nama_pelanggan"),
                rs.getString("nama_barang"),
                rs.getInt("harga_barang")
        );
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                LOGGER.log(Level.WARNING, "Gagal melakukan rollback transaksi", ex);
            }
        }
    }

    private void restoreAutoCommitAndClose(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                LOGGER.log(Level.WARNING, "Gagal mengembalikan autoCommit", ex);
            }
            Koneksi.closeConnection(conn);
        }
    }
}
