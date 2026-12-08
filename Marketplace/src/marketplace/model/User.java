package marketplace.model;

/**
 * Kelas abstrak induk untuk seluruh aktor di OmaMarketplace.
 * Menerapkan Abstraction dan Encapsulation sebagai dasar Inheritance (Admin, Penjual, Pembeli).
 */
public abstract class User {
    private int id;
    private String namaLengkap;
    private String username;
    private String password;
    private String email;
    private boolean aktif;

    protected User(int id, String namaLengkap, String username, String password, String email, boolean aktif) {
        this.id = id;
        setNamaLengkap(namaLengkap);
        setUsername(username);
        setPassword(password);
        setEmail(email);
        this.aktif = aktif;
    }

    public abstract String getRole();

    public abstract String getDeskripsiAkses();

    public abstract boolean bisaKelolaProduk();

    public abstract boolean bisaKelolaPengguna();

    public abstract boolean bisaKelolaSemuaTransaksi();

    public abstract double getPersenBiayaPlatform();

    public String getInisial() {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            return "U";
        }
        String bersih = namaLengkap.replaceAll("[^\\p{L}\\p{N}\\s]", " ").trim();
        if (bersih.isEmpty()) {
            return "U";
        }
        String[] bagian = bersih.split("\\s+");
        if (bagian.length == 1) {
            return bagian[0].substring(0, Math.min(2, bagian[0].length())).toUpperCase();
        }
        return ("" + bagian[0].charAt(0) + bagian[1].charAt(0)).toUpperCase();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi.");
        }
        this.namaLengkap = namaLengkap.trim();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().length() < 3) {
            throw new IllegalArgumentException("Username minimal 3 karakter.");
        }
        this.username = username.trim().toLowerCase();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password minimal 4 karakter.");
        }
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        this.email = email.trim().toLowerCase();
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
