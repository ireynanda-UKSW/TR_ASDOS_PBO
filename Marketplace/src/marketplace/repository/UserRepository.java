package marketplace.repository;

import java.util.Optional;
import marketplace.model.User;

/**
 * Kontrak akses data pengguna.
 */
public interface UserRepository extends CrudRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}
