package marketplace.repository.memory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import marketplace.model.Produk;
import marketplace.model.ProdukDigital;
import marketplace.model.ProdukFisik;
import marketplace.repository.ProdukRepository;

/**
 * Implementasi sementara ProdukRepository di memori untuk pengujian UI/UX
 * sebelum digantikan oleh implementasi JDBC MySQL oleh tim Database.
 */
public class InMemoryProdukRepository implements ProdukRepository {
    private final List<Produk> data = new ArrayList<>();
    private int nextId = 1;

    public InMemoryProdukRepository() {
        save(new ProdukFisik(0, "OM-KOP01", "Kopi Arabika Merbabu 250g", "Kuliner Lokal",
                68000, 18, "Kedai Kopi Merbabu",
                "Biji kopi arabika sangrai medium dari lereng Merbabu, cocok untuk seduh manual V60.",
                250, 2));
        save(new ProdukFisik(0, "OM-KOP02", "Teh Hijau Sangrai Kemasan Kaleng", "Kuliner Lokal",
                45000, 24, "Kedai Kopi Merbabu",
                "Daun teh hijau pilihan dengan aroma panggang ringan, kemasan kaleng kedap udara 150g.",
                200, 2));
        save(new ProdukFisik(0, "OM-KRJ01", "Tas Kanvas Tenun Salatiga", "Kerajinan",
                145000, 9, "Kriya Nusantara",
                "Tas jinjing kanvas tebal dengan aksen tenun ikat lokal, muat laptop 14 inci.",
                480, 3));
        save(new ProdukFisik(0, "OM-KRJ02", "Cangkir Keramik Glasir Tanah Liat", "Kerajinan",
                79000, 4, "Kriya Nusantara",
                "Cangkir buatan tangan kapasitas 260 ml dengan glasir hijau tua dan pinggiran tanah liat.",
                380, 3));
        save(new ProdukFisik(0, "OM-ELK01", "Lampu Meja Belajar Lipat USB", "Perlengkapan Kerja",
                125000, 14, "Ruang Kerja Kita",
                "Lampu meja tiga tingkat kecerahan dengan kabel USB Type-C dan sudut putar 180 derajat.",
                620, 2));
        save(new ProdukDigital(0, "OM-DIG01", "Template Pembukuan UMKM (Excel)", "Produk Digital",
                35000, 99, "Pustaka Niaga",
                "Berkas siap pakai untuk mencatat arus kas harian, stok barang, dan laporan laba rugi bulanan.",
                "XLSX + Panduan PDF", "Tersedia setelah pembayaran terverifikasi"));
        save(new ProdukDigital(0, "OM-DIG02", "E-Book Panduan Foto Produk HP", "Produk Digital",
                29000, 99, "Pustaka Niaga",
                "Panduan praktis pencahayaan alami dan komposisi foto katalog untuk pelaku usaha kecil.",
                "PDF (84 halaman)", "Tersedia setelah pembayaran terverifikasi"));
        save(new ProdukFisik(0, "OM-BUS01", "Kemeja Linen Lengan Pendek", "Busana",
                189000, 3, "Tenun Harian",
                "Kemeja berbahan campuran katun linen ringan untuk pemakaian harian di iklim tropis.",
                340, 3));
    }

    @Override
    public List<Produk> findAll() {
        return new ArrayList<>(data);
    }

    @Override
    public Optional<Produk> findById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return data.stream().filter(p -> p.getId() == id).findFirst();
    }

    @Override
    public Optional<Produk> findByKode(String kodeProduk) {
        if (kodeProduk == null) {
            return Optional.empty();
        }
        String target = kodeProduk.trim().toUpperCase();
        return data.stream().filter(p -> p.getKodeProduk().equalsIgnoreCase(target)).findFirst();
    }

    @Override
    public List<Produk> findByKategori(String kategori) {
        if (kategori == null || kategori.trim().isEmpty()) {
            return findAll();
        }
        String target = kategori.trim().toLowerCase();
        return data.stream()
                .filter(p -> p.getKategori().toLowerCase().equals(target))
                .collect(Collectors.toList());
    }

    @Override
    public Produk save(Produk entity) {
        if (entity.getId() <= 0) {
            entity.setId(nextId++);
        } else {
            nextId = Math.max(nextId, entity.getId() + 1);
        }
        data.add(entity);
        return entity;
    }

    @Override
    public Produk update(Produk entity) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getId() == entity.getId()) {
                data.set(i, entity);
                return entity;
            }
        }
        throw new IllegalArgumentException("Produk dengan ID " + entity.getId() + " tidak ditemukan.");
    }

    @Override
    public boolean deleteById(Integer id) {
        if (id == null) {
            return false;
        }
        return data.removeIf(p -> p.getId() == id);
    }
}
