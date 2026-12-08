package Model;

/**
 * Model untuk tabel {@code pelanggan} ({@code id_pelanggan, username, password, nama}).
 */
public class Pelanggan extends User {

    private int idPelanggan;

    public Pelanggan() {
        super();
    }

    public Pelanggan(String username, String password, String nama) {
        super(username, password, nama);
    }

    public Pelanggan(int idPelanggan, String username, String password, String nama) {
        super(username, password, nama);
        this.idPelanggan = idPelanggan;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    @Override
    public int getId() {
        return idPelanggan;
    }

    @Override
    public String getRole() {
        return "Pelanggan";
    }

    @Override
    public String toString() {
        return "Pelanggan{"
                + "idPelanggan=" + idPelanggan
                + ", username='" + username + '\''
                + ", nama='" + nama + '\''
                + '}';
    }
}
