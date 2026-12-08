package marketplace.repository;

import java.util.List;
import java.util.Optional;
import marketplace.model.Produk;

/**
 * Kontrak akses data produk.
 */
public interface ProdukRepository extends CrudRepository<Produk, Integer> {
    Optional<Produk> findByKode(String kodeProduk);

    List<Produk> findByKategori(String kategori);
}
