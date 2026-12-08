package marketplace.model;

/**
 * Produk digital (e-book, voucher, lisensi) dengan pengiriman instan tanpa ongkos kirim.
 */
public class ProdukDigital extends Produk {
    private String formatFile;
    private String tautanUnduh;

    public ProdukDigital(int id, String kodeProduk, String namaProduk, String kategori,
                         double harga, int stok, String namaToko, String deskripsi,
                         String formatFile, String tautanUnduh) {
        super(id, kodeProduk, namaProduk, kategori, harga, stok, namaToko, deskripsi);
        setFormatFile(formatFile);
        setTautanUnduh(tautanUnduh);
    }

    public String getFormatFile() {
        return formatFile;
    }

    public void setFormatFile(String formatFile) {
        if (formatFile == null || formatFile.trim().isEmpty()) {
            throw new IllegalArgumentException("Format file atau lisensi wajib diisi.");
        }
        this.formatFile = formatFile.trim();
    }

    public String getTautanUnduh() {
        return tautanUnduh;
    }

    public void setTautanUnduh(String tautanUnduh) {
        this.tautanUnduh = (tautanUnduh == null || tautanUnduh.trim().isEmpty())
                ? "Tersedia di riwayat transaksi"
                : tautanUnduh.trim();
    }

    @Override
    public String getJenisProduk() {
        return "DIGITAL";
    }

    @Override
    public double hitungBiayaTambahan(int jumlah) {
        return 0.0;
    }

    @Override
    public String getInfoPengiriman() {
        return "Pengiriman instan (tanpa ongkir)";
    }

    @Override
    public String getRingkasanSpesifikasi() {
        return "Digital: " + formatFile;
    }
}
