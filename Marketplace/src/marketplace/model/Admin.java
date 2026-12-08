package marketplace.model;

/**
 * Peran Admin dengan akses penuh pengelolaan pengguna, produk, dan transaksi.
 */
public class Admin extends User {

    public Admin(int id, String namaLengkap, String username, String password, String email, boolean aktif) {
        super(id, namaLengkap, username, password, email, aktif);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public String getDeskripsiAkses() {
        return "Akses penuh: kelola pengguna, produk, katalog, dan seluruh pesanan.";
    }

    @Override
    public boolean bisaKelolaProduk() {
        return true;
    }

    @Override
    public boolean bisaKelolaPengguna() {
        return true;
    }

    @Override
    public boolean bisaKelolaSemuaTransaksi() {
        return true;
    }

    @Override
    public double getPersenBiayaPlatform() {
        return 0.0;
    }
}
