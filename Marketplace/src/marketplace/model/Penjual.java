package marketplace.model;

/**
 * Peran Penjual yang mengelola toko, katalog produk, dan pemrosesan pesanan.
 */
public class Penjual extends User {
    private String namaToko;

    public Penjual(int id, String namaLengkap, String username, String password, String email, boolean aktif, String namaToko) {
        super(id, namaLengkap, username, password, email, aktif);
        setNamaToko(namaToko);
    }

    public String getNamaToko() {
        return namaToko;
    }

    public void setNamaToko(String namaToko) {
        if (namaToko == null || namaToko.trim().isEmpty()) {
            this.namaToko = "Toko " + getNamaLengkap();
        } else {
            this.namaToko = namaToko.trim();
        }
    }

    @Override
    public String getRole() {
        return "PENJUAL";
    }

    @Override
    public String getDeskripsiAkses() {
        return "Kelola stok produk, pantau pesanan masuk, dan belanja di katalog.";
    }

    @Override
    public boolean bisaKelolaProduk() {
        return true;
    }

    @Override
    public boolean bisaKelolaPengguna() {
        return false;
    }

    @Override
    public boolean bisaKelolaSemuaTransaksi() {
        return true;
    }

    @Override
    public double getPersenBiayaPlatform() {
        return 0.02;
    }
}
