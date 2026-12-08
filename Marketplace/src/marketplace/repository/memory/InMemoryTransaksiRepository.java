package marketplace.repository.memory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import marketplace.model.DetailTransaksi;
import marketplace.model.Transaksi;
import marketplace.repository.TransaksiRepository;

/**
 * Implementasi sementara TransaksiRepository di memori untuk pengujian UI/UX
 * sebelum digantikan oleh implementasi JDBC MySQL oleh tim Database.
 */
public class InMemoryTransaksiRepository implements TransaksiRepository {
    private final List<Transaksi> data = new ArrayList<>();
    private int nextId = 1;

    public InMemoryTransaksiRepository() {
        List<DetailTransaksi> contohItem1 = Arrays.asList(
                new DetailTransaksi(1, 1, "OM-KOP01", "Kopi Arabika Merbabu 250g", "FISIK", 68000, 2, 9000)
        );
        save(new Transaksi(0, "TRX-20261208-001", 3, "Pembeli Demo",
                LocalDateTime.of(2026, 12, 8, 9, 15), "QRIS", Transaksi.STATUS_SELESAI,
                136000, 9000, 952, 145952,
                "Jl. Diponegoro No. 52, Salatiga", "Giling halus untuk V60", contohItem1));

        List<DetailTransaksi> contohItem2 = Arrays.asList(
                new DetailTransaksi(2, 6, "OM-DIG01", "Template Pembukuan UMKM (Excel)", "DIGITAL", 35000, 1, 0)
        );
        save(new Transaksi(0, "TRX-20261208-002", 3, "Pembeli Demo",
                LocalDateTime.of(2026, 12, 8, 11, 40), "QRIS", Transaksi.STATUS_DIBAYAR,
                35000, 0, 245, 35245,
                "Pengiriman instan ke akun", "Kirim panduan penggunaan", contohItem2));
    }

    @Override
    public List<Transaksi> findAll() {
        return new ArrayList<>(data);
    }

    @Override
    public Optional<Transaksi> findById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return data.stream().filter(t -> t.getId() == id).findFirst();
    }

    @Override
    public List<Transaksi> findByPembeliId(int pembeliId) {
        return data.stream()
                .filter(t -> t.getPembeliId() == pembeliId)
                .collect(Collectors.toList());
    }

    @Override
    public Transaksi save(Transaksi entity) {
        if (entity.getId() <= 0) {
            entity.setId(nextId++);
        } else {
            nextId = Math.max(nextId, entity.getId() + 1);
        }
        data.add(0, entity);
        return entity;
    }

    @Override
    public Transaksi update(Transaksi entity) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getId() == entity.getId()) {
                data.set(i, entity);
                return entity;
            }
        }
        throw new IllegalArgumentException("Transaksi dengan ID " + entity.getId() + " tidak ditemukan.");
    }

    @Override
    public boolean deleteById(Integer id) {
        if (id == null) {
            return false;
        }
        return data.removeIf(t -> t.getId() == id);
    }
}
