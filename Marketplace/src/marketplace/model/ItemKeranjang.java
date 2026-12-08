package marketplace.model;

/**
 * Representasi satu baris item di keranjang belanja sebelum checkout.
 */
public class ItemKeranjang {
    private final Produk produk;
    private int jumlah;

    public ItemKeranjang(Produk produk, int jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong.");
        }
        this.produk = produk;
        setJumlah(jumlah);
    }

    public Produk getProduk() {
        return produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item minimal 1.");
        }
        if (jumlah > produk.getStok()) {
            throw new IllegalArgumentException("Jumlah melebihi stok tersedia (" + produk.getStok() + ").");
        }
        this.jumlah = jumlah;
    }

    public double getSubtotal() {
        return produk.hitungSubtotal(jumlah);
    }

    public double getBiayaTambahan() {
        return produk.hitungBiayaTambahan(jumlah);
    }

    public double getTotalBaris() {
        return getSubtotal() + getBiayaTambahan();
    }
}
