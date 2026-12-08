package Controller;

import Model.Admin;
import Model.Pelanggan;
import Model.User;

/**
 * Controller autentikasi dan manajemen sesi login untuk {@link Admin} maupun {@link Pelanggan}.
 */
public class AuthController {

    private static User currentUser;

    private final AdminController adminController = new AdminController();
    private final PelangganController pelangganController = new PelangganController();
    private String lastError = "";

    public String getLastError() {
        return lastError;
    }

    /**
     * Login terpadu: memeriksa akun di tabel {@code admin} terlebih dahulu,
     * kemudian di tabel {@code pelanggan}. Jika berhasil, sesi aktif akan disimpan.
     *
     * @return objek {@link Admin} atau {@link Pelanggan} sebagai {@link User}, atau {@code null} jika gagal
     */
    public User login(String username, String password) {
        lastError = "";
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            lastError = "Username dan password tidak boleh kosong.";
            return null;
        }

        Admin admin = adminController.login(username, password);
        if (admin != null) {
            currentUser = admin;
            return admin;
        }

        Pelanggan pelanggan = pelangganController.login(username, password);
        if (pelanggan != null) {
            currentUser = pelanggan;
            return pelanggan;
        }

        String adminErr = adminController.getLastError();
        String pelangganErr = pelangganController.getLastError();
        if (adminErr != null && adminErr.startsWith("Gagal ")) {
            lastError = adminErr;
        } else if (pelangganErr != null && pelangganErr.startsWith("Gagal ")) {
            lastError = pelangganErr;
        } else {
            lastError = "Username atau password tidak ditemukan.";
        }
        return null;
    }

    /**
     * Login khusus untuk akun {@code admin}.
     */
    public Admin loginAdmin(String username, String password) {
        lastError = "";
        Admin admin = adminController.login(username, password);
        if (admin != null) {
            currentUser = admin;
            return admin;
        }
        lastError = adminController.getLastError();
        return null;
    }

    /**
     * Login khusus untuk akun {@code pelanggan}.
     */
    public Pelanggan loginPelanggan(String username, String password) {
        lastError = "";
        Pelanggan pelanggan = pelangganController.login(username, password);
        if (pelanggan != null) {
            currentUser = pelanggan;
            return pelanggan;
        }
        lastError = pelangganController.getLastError();
        return null;
    }

    /**
     * Registrasi akun pelanggan baru dengan pengecekan duplikasi username di tabel {@code admin} dan {@code pelanggan}.
     */
    public boolean registerPelanggan(String username, String password, String nama) {
        lastError = "";
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            lastError = "Username dan password tidak boleh kosong.";
            return false;
        }
        if (adminController.isUsernameExists(username.trim()) || pelangganController.isUsernameExists(username.trim())) {
            lastError = "Username '" + username.trim() + "' sudah digunakan.";
            return false;
        }

        Pelanggan pelanggan = new Pelanggan(username.trim(), password, nama);
        boolean success = pelangganController.tambahPelanggan(pelanggan);
        if (!success) {
            lastError = pelangganController.getLastError();
        }
        return success;
    }

    /**
     * Mengakhiri sesi user yang sedang login.
     */
    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static Admin getCurrentAdmin() {
        return (currentUser instanceof Admin) ? (Admin) currentUser : null;
    }

    public static Pelanggan getCurrentPelanggan() {
        return (currentUser instanceof Pelanggan) ? (Pelanggan) currentUser : null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser instanceof Admin;
    }

    public static boolean isPelanggan() {
        return currentUser instanceof Pelanggan;
    }
}
