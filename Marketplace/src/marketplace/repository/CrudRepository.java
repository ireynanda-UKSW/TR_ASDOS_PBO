package marketplace.repository;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak generik CRUD sebagai abstraksi akses data.
 * Tim Database (Arsen & Raya) cukup membuat implementasi JDBC dari antarmuka turunan ini.
 */
public interface CrudRepository<T, ID> {
    List<T> findAll();

    Optional<T> findById(ID id);

    T save(T entity);

    T update(T entity);

    boolean deleteById(ID id);
}
