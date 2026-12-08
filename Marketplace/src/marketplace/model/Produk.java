package marketplace.model;

/**
 * Kelas abstrak induk untuk produk marketplace (Fisik dan Digital).
 * Menerapkan Encapsulation, Abstraction, dan dasar Polymorphism untuk biaya kirim dan detail produk.
 */
public abstract class Produk {
    private int id;
    private String kodeProduk;
    private String namaProduk;
    private String kategori;
    private double harga;
    private int stok;
    private String namaToko;
    private String deskripsi;

    protected Produk(int id, String kodeProduk, String namaProduk, String kategori,
                     double harga, int stok, String namaToko, String deskripsi) {
        this.id = id;
        setKodeProduk(kodeProduk);
        setNamaProduk(namaProduk);
        setKategori(kategori);
        setHarga(harga);
        setStok(stok);
        setNamaToko(namaToko);
        setDeskripsi(deskripsi);
    }

    public abstract String getJenisProduk();

    public abstract double hitungBiayaTambahan(int jumlah);

    public abstract String getInfoPengiriman();

    public abstract String getRingkasanSpesifikasi();

    public double hitungSubtotal(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembelian harus lebih dari 0.");
        }
        return harga * jumlah;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKodeProduk() {
        return kodeProduk;
    }

    public void setKodeProduk(String kodeProduk) {
        if (kodeProduk == null || kodeProduk.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode produk wajib diisi.");
        }
        this.kodeProduk = kodeProduk.trim().toUpperCase();
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        if (namaProduk == null || namaProduk.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama produk wajib diisi.");
        }
        this.namaProduk = namaProduk.trim();
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Kategori produk wajib dipilih.");
        }
        this.kategori = kategori.trim();
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga produk harus lebih dari Rp 0.");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh bernilai negatif.");
        }
        this.stok = stok;
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (jumlah > this.stok) {
            throw new IllegalArgumentException("Stok produk \"" + namaProduk + "\" tidak mencukupi.");
        }
        this.stok -= jumlah;
    }

    public String getNamaToko() {
        return namaToko;
    }

    public void setNamaToko(String namaToko) {
        if (namaToko == null || namaToko.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama toko wajib diisi.");
        }
        this.namaToko = namaToko.trim();
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = (deskripsi == null) ? "" : deskripsi.trim();
    }
}
