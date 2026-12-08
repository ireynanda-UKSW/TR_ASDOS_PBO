package marketplace.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entitas transaksi pesanan pada OmaMarketplace.
 */
public class Transaksi {
    public static final String STATUS_MENUNGGU = "MENUNGGU";
    public static final String STATUS_DIBAYAR = "DIBAYAR";
    public static final String STATUS_DIPROSES = "DIPROSES";
    public static final String STATUS_SELESAI = "SELESAI";
    public static final String STATUS_DIBATALKAN = "DIBATALKAN";

    private int id;
    private String kodeTransaksi;
    private int pembeliId;
    private String namaPembeli;
    private LocalDateTime tanggalTransaksi;
    private String metodePembayaran;
    private String status;
    private double subtotalProduk;
    private double biayaPengiriman;
    private double biayaLayanan;
    private double totalBayar;
    private String alamatTujuan;
    private String catatan;
    private final List<DetailTransaksi> daftarItem;

    public Transaksi(int id, String kodeTransaksi, int pembeliId, String namaPembeli,
                     LocalDateTime tanggalTransaksi, String metodePembayaran, String status,
                     double subtotalProduk, double biayaPengiriman, double biayaLayanan,
                     double totalBayar, String alamatTujuan, String catatan,
                     List<DetailTransaksi> daftarItem) {
        this.id = id;
        this.kodeTransaksi = kodeTransaksi;
        this.pembeliId = pembeliId;
        this.namaPembeli = namaPembeli;
        this.tanggalTransaksi = tanggalTransaksi;
        this.metodePembayaran = metodePembayaran;
        this.status = status;
        this.subtotalProduk = subtotalProduk;
        this.biayaPengiriman = biayaPengiriman;
        this.biayaLayanan = biayaLayanan;
        this.totalBayar = totalBayar;
        this.alamatTujuan = (alamatTujuan == null) ? "" : alamatTujuan.trim();
        this.catatan = (catatan == null) ? "" : catatan.trim();
        this.daftarItem = new ArrayList<>();
        if (daftarItem != null) {
            this.daftarItem.addAll(daftarItem);
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public int getPembeliId() {
        return pembeliId;
    }

    public String getNamaPembeli() {
        return namaPembeli;
    }

    public LocalDateTime getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status transaksi tidak boleh kosong.");
        }
        this.status = status.trim().toUpperCase();
    }

    public double getSubtotalProduk() {
        return subtotalProduk;
    }

    public double getBiayaPengiriman() {
        return biayaPengiriman;
    }

    public double getBiayaLayanan() {
        return biayaLayanan;
    }

    public double getTotalBayar() {
        return totalBayar;
    }

    public String getAlamatTujuan() {
        return alamatTujuan;
    }

    public String getCatatan() {
        return catatan;
    }

    public List<DetailTransaksi> getDaftarItem() {
        return Collections.unmodifiableList(daftarItem);
    }

    public int getTotalJumlahItem() {
        int total = 0;
        for (DetailTransaksi item : daftarItem) {
            total += item.getJumlah();
        }
        return total;
    }
}
