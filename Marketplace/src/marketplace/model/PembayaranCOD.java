package marketplace.model;

/**
 * Implementasi pembayaran Bayar di Tempat (COD) dengan biaya penanganan Rp 4.000.
 */
public class PembayaranCOD extends MetodePembayaran {

    public PembayaranCOD() {
        super("Bayar di Tempat (COD)", "COD");
    }

    @Override
    public double hitungBiayaLayanan(double subtotal) {
        return 4000.0;
    }

    @Override
    public String getStatusAwalTransaksi() {
        return Transaksi.STATUS_DIPROSES;
    }

    @Override
    public String getInstruksiPembayaran(double totalBayar, String kodeReferensi) {
        return "Siapkan uang tunai pas saat kurir mengantarkan paket ke alamat tujuan.\n"
                + "Referensi COD: " + kodeReferensi + "\n"
                + "Pesanan langsung masuk antrean DIPROSES.";
    }

    @Override
    public String prosesPembayaran(double totalBayar, String kodeReferensi) {
        return "Pesanan COD dikonfirmasi (Ref: " + kodeReferensi + "). Bayar tunai ke kurir.";
    }
}
