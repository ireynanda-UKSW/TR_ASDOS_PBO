package Model;

/**
 * Model untuk tabel {@code barang} ({@code id_barang, nama_barang, harga, stok, deskripsi}).
 */
public class Barang {

    private int idBarang;
    private String namaBarang;
    private int harga;
    private int stok;
    private String deskripsi;

    public Barang() {
    }

    public Barang(String namaBarang, int harga, int stok, String deskripsi) {
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.stok = stok;
        this.deskripsi = deskripsi;
    }

    public Barang(int idBarang, String namaBarang, int harga, int stok, String deskripsi) {
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.stok = stok;
        this.deskripsi = deskripsi;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public boolean isStokTersedia(int jumlah) {
        return jumlah > 0 && this.stok >= jumlah;
    }

    @Override
    public String toString() {
        return "Barang{"
                + "idBarang=" + idBarang
                + ", namaBarang='" + namaBarang + '\''
                + ", harga=" + harga
                + ", stok=" + stok
                + ", deskripsi='" + deskripsi + '\''
                + '}';
    }
}
