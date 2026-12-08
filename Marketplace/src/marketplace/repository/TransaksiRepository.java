package marketplace.repository;

import java.util.List;
import marketplace.model.Transaksi;

/**
 * Kontrak akses data transaksi.
 */
public interface TransaksiRepository extends CrudRepository<Transaksi, Integer> {
    List<Transaksi> findByPembeliId(int pembeliId);
}
