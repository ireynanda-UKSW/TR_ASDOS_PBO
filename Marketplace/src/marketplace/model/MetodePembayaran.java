package marketplace.model;

/**
 * Kelas abstrak metode pembayaran.
 * Menerapkan Abstraction dan Polymorphism untuk perhitungan biaya layanan dan proses pembayaran.
 */
public abstract class MetodePembayaran {
    private final String namaMetode;
    private final String kodeMetode;

    protected MetodePembayaran(String namaMetode, String kodeMetode) {
        this.namaMetode = namaMetode;
        this.kodeMetode = kodeMetode;
    }

    public String getNamaMetode() {
        return namaMetode;
    }

    public String getKodeMetode() {
        return kodeMetode;
    }

    public abstract double hitungBiayaLayanan(double subtotal);

    public abstract String getStatusAwalTransaksi();

    public abstract String getInstruksiPembayaran(double totalBayar, String kodeReferensi);

    public abstract String prosesPembayaran(double totalBayar, String kodeReferensi);

    @Override
    public String toString() {
        return namaMetode;
    }
}
