package marketplace.model;

/**
 * Produk fisik yang memiliki bobot gram dan ongkos kirim berdasarkan berat total pesanan.
 */
public class ProdukFisik extends Produk {
    private int beratGram;
    private int estimasiHariKirim;

    public ProdukFisik(int id, String kodeProduk, String namaProduk, String kategori,
                       double harga, int stok, String namaToko, String deskripsi,
                       int beratGram, int estimasiHariKirim) {
        super(id, kodeProduk, namaProduk, kategori, harga, stok, namaToko, deskripsi);
        setBeratGram(beratGram);
        setEstimasiHariKirim(estimasiHariKirim);
    }

    public int getBeratGram() {
        return beratGram;
    }

    public void setBeratGram(int beratGram) {
        if (beratGram <= 0) {
            throw new IllegalArgumentException("Berat produk fisik harus lebih dari 0 gram.");
        }
        this.beratGram = beratGram;
    }

    public int getEstimasiHariKirim() {
        return estimasiHariKirim;
    }

    public void setEstimasiHariKirim(int estimasiHariKirim) {
        this.estimasiHariKirim = Math.max(1, estimasiHariKirim);
    }

    @Override
    public String getJenisProduk() {
        return "FISIK";
    }

    /**
     * Ongkos kirim dihitung Rp 9.000 per kilogram (dibulatkan ke atas per 1.000 gram).
     */
    @Override
    public double hitungBiayaTambahan(int jumlah) {
        if (jumlah <= 0) {
            return 0;
        }
        int totalGram = beratGram * jumlah;
        int kg = (int) Math.ceil(totalGram / 1000.0);
        return kg * 9000.0;
    }

    @Override
    public String getInfoPengiriman() {
        return "Kurir reguler (" + estimasiHariKirim + " hari kerja)";
    }

    @Override
    public String getRingkasanSpesifikasi() {
        return beratGram + " g, kirim " + estimasiHariKirim + " hari";
    }
}
