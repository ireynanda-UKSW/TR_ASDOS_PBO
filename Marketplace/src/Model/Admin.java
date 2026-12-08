package Model;

/**
 * Model untuk tabel {@code admin} ({@code id_admin, username, password, nama}).
 */
public class Admin extends User {

    private int idAdmin;

    public Admin() {
        super();
    }

    public Admin(String username, String password, String nama) {
        super(username, password, nama);
    }

    public Admin(int idAdmin, String username, String password, String nama) {
        super(username, password, nama);
        this.idAdmin = idAdmin;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(int idAdmin) {
        this.idAdmin = idAdmin;
    }

    @Override
    public int getId() {
        return idAdmin;
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public String toString() {
        return "Admin{"
                + "idAdmin=" + idAdmin
                + ", username='" + username + '\''
                + ", nama='" + nama + '\''
                + '}';
    }
}
