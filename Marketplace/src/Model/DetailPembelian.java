package Model;

/**
 * Model untuk tabel {@code detail_pembelian}
 * ({@code id_detail, id_pelanggan, id_barang, jumlah, total_harga})
 * beserta atribut relasional opsional hasil JOIN dengan tabel {@code pelanggan} dan {@code barang}.
 */
public class DetailPembelian {

    private int idDetail;
    private int idPelanggan;
    private int idBarang;
    private int jumlah;
    private int totalHarga;

    // Atribut relasional opsional dari hasil JOIN
    private String namaPelanggan;
    private String namaBarang;
    private int hargaBarang;

    public DetailPembelian() {
    }

    public DetailPembelian(int idPelanggan, int idBarang, int jumlah, int totalHarga) {
        this.idPelanggan = idPelanggan;
        this.idBarang = idBarang;
        this.jumlah = jumlah;
        this.totalHarga = totalHarga;
    }

    public DetailPembelian(int idDetail, int idPelanggan, int idBarang, int jumlah, int totalHarga) {
        this.idDetail = idDetail;
        this.idPelanggan = idPelanggan;
        this.idBarang = idBarang;
        this.jumlah = jumlah;
        this.totalHarga = totalHarga;
    }

    public DetailPembelian(int idDetail, int idPelanggan, int idBarang, int jumlah, int totalHarga,
            String namaPelanggan, String namaBarang, int hargaBarang) {
        this.idDetail = idDetail;
        this.idPelanggan = idPelanggan;
        this.idBarang = idBarang;
        this.jumlah = jumlah;
        this.totalHarga = totalHarga;
        this.namaPelanggan = namaPelanggan;
        this.namaBarang = namaBarang;
        this.hargaBarang = hargaBarang;
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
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

    public int getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(int totalHarga) {
        this.totalHarga = totalHarga;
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

    @Override
    public String toString() {
        return "DetailPembelian{"
                + "idDetail=" + idDetail
                + ", idPelanggan=" + idPelanggan
                + ", idBarang=" + idBarang
                + ", jumlah=" + jumlah
                + ", totalHarga=" + totalHarga
                + ", namaPelanggan='" + namaPelanggan + '\''
                + ", namaBarang='" + namaBarang + '\''
                + '}';
    }
}
