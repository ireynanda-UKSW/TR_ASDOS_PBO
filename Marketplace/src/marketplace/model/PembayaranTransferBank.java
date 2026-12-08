package marketplace.model;

/**
 * Implementasi pembayaran Transfer Bank (biaya layanan tetap Rp 2.500).
 */
public class PembayaranTransferBank extends MetodePembayaran {
    private final String namaBank;

    public PembayaranTransferBank(String namaBank) {
        super("Transfer Bank (" + namaBank + ")", "TRANSFER");
        this.namaBank = namaBank;
    }

    public String getNamaBank() {
        return namaBank;
    }

    public String buatNomorVA(String kodeReferensi) {
        int angka = Math.abs(kodeReferensi.hashCode()) % 100000000;
        return "8801" + String.format("%08d", angka);
    }

    @Override
    public double hitungBiayaLayanan(double subtotal) {
        return 2500.0;
    }

    @Override
    public String getStatusAwalTransaksi() {
        return Transaksi.STATUS_MENUNGGU;
    }

    @Override
    public String getInstruksiPembayaran(double totalBayar, String kodeReferensi) {
        return "Transfer melalui Virtual Account " + namaBank + ":\n"
                + "No. VA: " + buatNomorVA(kodeReferensi) + "\n"
                + "Atas Nama: OmaMarketplace Escrow\n"
                + "Pesanan dicatat berstatus MENUNGGU sampai verifikasi admin/penjual.";
    }

    @Override
    public String prosesPembayaran(double totalBayar, String kodeReferensi) {
        return "Instruksi Virtual Account " + namaBank + " dibuat (" + buatNomorVA(kodeReferensi) + ").";
    }
}
