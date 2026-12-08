package Model;

/**
 * Model untuk tabel {@code keranjang} ({@code id_keranjang, id_pelanggan, id_barang, jumlah})
 * beserta atribut relasional opsional hasil JOIN dengan tabel {@code barang} dan {@code pelanggan}.
 */
public class Keranjang {

    private int idKeranjang;
    private int idPelanggan;
    private int idBarang;
    private int jumlah;

    // Atribut relasional opsional dari hasil JOIN
    private String namaPelanggan;
    private String namaBarang;
    private int hargaBarang;
    private int stokBarang;
    private String deskripsiBarang;

    public Keranjang() {
    }

    public Keranjang(int idPelanggan, int idBarang, int jumlah) {
        this.idPelanggan = idPelanggan;
        this.idBarang = idBarang;
        this.jumlah = jumlah;
    }

    public Keranjang(int idKeranjang, int idPelanggan, int idBarang, int jumlah) {
        this.idKeranjang = idKeranjang;
        this.idPelanggan = idPelanggan;
        this.idBarang = idBarang;
        this.jumlah = jumlah;
    }

    public Keranjang(int idKeranjang, int idPelanggan, int idBarang, int jumlah,
            String namaBarang, int hargaBarang, int stokBarang, String deskripsiBarang) {
        this.idKeranjang = idKeranjang;
        this.idPelanggan = idPelanggan;
        this.idBarang = idBarang;
        this.jumlah = jumlah;
        this.namaBarang = namaBarang;
        this.hargaBarang = hargaBarang;
        this.stokBarang = stokBarang;
        this.deskripsiBarang = deskripsiBarang;
    }

    public int getIdKeranjang() {
        return idKeranjang;
    }

    public void setIdKeranjang(int idKeranjang) {
        this.idKeranjang = idKeranjang;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public int getHargaBarang() {
        return hargaBarang;
    }

    public void setHargaBarang(int hargaBarang) {
        this.hargaBarang = hargaBarang;
    }

    public int getStokBarang() {
        return stokBarang;
    }

    public void setStokBarang(int stokBarang) {
        this.stokBarang = stokBarang;
    }

    public String getDeskripsiBarang() {
        return deskripsiBarang;
    }

    public void setDeskripsiBarang(String deskripsiBarang) {
        this.deskripsiBarang = deskripsiBarang;
    }

    public int getSubtotal() {
        return hargaBarang * jumlah;
    }

    @Override
    public String toString() {
        return "Keranjang{"
                + "idKeranjang=" + idKeranjang
                + ", idPelanggan=" + idPelanggan
                + ", idBarang=" + idBarang
                + ", jumlah=" + jumlah
                + ", namaBarang='" + namaBarang + '\''
                + ", hargaBarang=" + hargaBarang
                + ", subtotal=" + getSubtotal()
                + '}';
    }
}
