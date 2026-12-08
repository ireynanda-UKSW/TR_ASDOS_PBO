package marketplace.model;

/**
 * Peran Pembeli yang menjelajahi katalog, mengelola keranjang, dan melakukan pembayaran.
 */
public class Pembeli extends User {
    private String alamatPengiriman;

    public Pembeli(int id, String namaLengkap, String username, String password, String email, boolean aktif, String alamatPengiriman) {
        super(id, namaLengkap, username, password, email, aktif);
        setAlamatPengiriman(alamatPengiriman);
    }

    public String getAlamatPengiriman() {
        return alamatPengiriman;
    }

    public void setAlamatPengiriman(String alamatPengiriman) {
        this.alamatPengiriman = (alamatPengiriman == null || alamatPengiriman.trim().isEmpty())
                ? "Salatiga, Jawa Tengah"
                : alamatPengiriman.trim();
    }

    @Override
    public String getRole() {
        return "PEMBELI";
    }

    @Override
    public String getDeskripsiAkses() {
        return "Jelajahi produk, atur keranjang belanja, bayar via QRIS/Transfer/COD, dan lacak pesanan.";
    }

    @Override
    public boolean bisaKelolaProduk() {
        return false;
    }

    @Override
    public boolean bisaKelolaPengguna() {
        return false;
    }

    @Override
    public boolean bisaKelolaSemuaTransaksi() {
        return false;
    }

    @Override
    public double getPersenBiayaPlatform() {
        return 0.0;
    }
}
