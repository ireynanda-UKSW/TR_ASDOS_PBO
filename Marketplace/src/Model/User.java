package Model;

/**
 * Abstract base class untuk entitas akun ({@link Admin} dan {@link Pelanggan})
 * yang memiliki atribut umum {@code username}, {@code password}, dan {@code nama}.
 */
public abstract class User {

    protected String username;
    protected String password;
    protected String nama;

    public User() {
    }

    public User(String username, String password, String nama) {
        this.username = username;
        this.password = password;
        this.nama = nama;
    }

    public abstract int getId();

    public abstract String getRole();

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }
}
