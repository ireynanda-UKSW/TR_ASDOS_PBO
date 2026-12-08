package marketplace.repository.memory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import marketplace.model.Admin;
import marketplace.model.Pembeli;
import marketplace.model.Penjual;
import marketplace.model.User;
import marketplace.repository.UserRepository;

/**
 * Implementasi sementara UserRepository di memori untuk pengujian UI/UX
 * sebelum digantikan oleh implementasi JDBC MySQL oleh tim Database.
 */
public class InMemoryUserRepository implements UserRepository {
    private final List<User> data = new ArrayList<>();
    private int nextId = 1;

    public InMemoryUserRepository() {
        save(new Admin(0, "Rey (Admin)", "admin", "admin123", "admin@omamarketplace.local", true));
        save(new Penjual(0, "Yurizal (Penjual)", "penjual", "penjual123", "penjual@omamarketplace.local", true, "Kedai Kopi Merbabu"));
        save(new Pembeli(0, "Pembeli Demo", "pembeli", "pembeli123", "pembeli@omamarketplace.local", true, "Jl. Diponegoro No. 52, Salatiga"));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(data);
    }

    @Override
    public Optional<User> findById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return data.stream().filter(u -> u.getId() == id).findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        String target = username.trim().toLowerCase();
        return data.stream().filter(u -> u.getUsername().equalsIgnoreCase(target)).findFirst();
    }

    @Override
    public User save(User entity) {
        if (entity.getId() <= 0) {
            entity.setId(nextId++);
        } else {
            nextId = Math.max(nextId, entity.getId() + 1);
        }
        data.add(entity);
        return entity;
    }

    @Override
    public User update(User entity) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getId() == entity.getId()) {
                data.set(i, entity);
                return entity;
            }
        }
        throw new IllegalArgumentException("Pengguna dengan ID " + entity.getId() + " tidak ditemukan.");
    }

    @Override
    public boolean deleteById(Integer id) {
        if (id == null) {
            return false;
        }
        return data.removeIf(u -> u.getId() == id);
    }
}
