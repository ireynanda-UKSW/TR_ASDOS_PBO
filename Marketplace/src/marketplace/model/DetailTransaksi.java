package marketplace.model;

/**
 * Rincian item yang sudah tercatat dalam sebuah transaksi.
 */
public class DetailTransaksi {
    private int id;
    private int produkId;
    private String kodeProduk;
    private String namaProduk;
    private String jenisProduk;
    private double hargaSatuan;
    private int jumlah;
    private double biayaTambahan;

    public DetailTransaksi(int id, int produkId, String kodeProduk, String namaProduk,
                           String jenisProduk, double hargaSatuan, int jumlah, double biayaTambahan) {
        this.id = id;
        this.produkId = produkId;
        this.kodeProduk = kodeProduk;
        this.namaProduk = namaProduk;
        this.jenisProduk = jenisProduk;
        this.hargaSatuan = hargaSatuan;
        this.jumlah = jumlah;
        this.biayaTambahan = biayaTambahan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProdukId() {
        return produkId;
    }

    public String getKodeProduk() {
        return kodeProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public String getJenisProduk() {
        return jenisProduk;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getBiayaTambahan() {
        return biayaTambahan;
    }

    public double getSubtotal() {
        return hargaSatuan * jumlah;
    }

    public double getTotalBaris() {
        return getSubtotal() + biayaTambahan;
    }
}
