package marketplace.model;

/**
 * Implementasi pembayaran QRIS (biaya layanan 0,7% sesuai tarif standar merchant QRIS).
 */
public class PembayaranQRIS extends MetodePembayaran {

    public PembayaranQRIS() {
        super("QRIS", "QRIS");
    }

    @Override
    public double hitungBiayaLayanan(double subtotal) {
        return Math.round(subtotal * 0.007);
    }

    @Override
    public String getStatusAwalTransaksi() {
        return Transaksi.STATUS_DIBAYAR;
    }

    @Override
    public String getInstruksiPembayaran(double totalBayar, String kodeReferensi) {
        return "Pindai kode QRIS OmaMarketplace menggunakan e-wallet atau mobile banking.\n"
                + "Referensi: " + kodeReferensi + "\n"
                + "Status otomatis berubah ke DIBAYAR setelah konfirmasi.";
    }

    @Override
    public String prosesPembayaran(double totalBayar, String kodeReferensi) {
        return "Pembayaran QRIS terverifikasi (Ref: " + kodeReferensi + ").";
    }
}
