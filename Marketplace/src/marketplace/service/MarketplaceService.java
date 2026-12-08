package marketplace.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import marketplace.model.Admin;
import marketplace.model.DetailTransaksi;
import marketplace.model.ItemKeranjang;
import marketplace.model.MetodePembayaran;
import marketplace.model.Pembeli;
import marketplace.model.Penjual;
import marketplace.model.Produk;
import marketplace.model.Transaksi;
import marketplace.model.User;
import marketplace.repository.ProdukRepository;
import marketplace.repository.TransaksiRepository;
import marketplace.repository.UserRepository;

/**
 * Layer layanan bisnis OmaMarketplace.
 * Memisahkan logika autentikasi, CRUD, keranjang, pencarian (Method Overloading),
 * dan checkout polimorfik dari lapisan tampilan Swing.
 */
public class MarketplaceService {
    private final UserRepository userRepository;
    private final ProdukRepository produkRepository;
    private final TransaksiRepository transaksiRepository;

    private User penggunaAktif;
    private final List<ItemKeranjang> keranjang = new ArrayList<>();
    private int urutanKodeTransaksi = 3;

    public MarketplaceService(UserRepository userRepository,
                              ProdukRepository produkRepository,
                              TransaksiRepository transaksiRepository) {
        this.userRepository = userRepository;
        this.produkRepository = produkRepository;
        this.transaksiRepository = transaksiRepository;
    }

    // --- Autentikasi & Sesi ---

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }

        Optional<User> ditemukan = userRepository.findByUsername(username);
        if (!ditemukan.isPresent()) {
            throw new IllegalArgumentException("Username tidak terdaftar di OmaMarketplace.");
        }

        User user = ditemukan.get();
        if (!user.isAktif()) {
            throw new IllegalStateException("Akun ini sedang dinonaktifkan oleh admin.");
        }
        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Password tidak sesuai.");
        }

        this.penggunaAktif = user;
        this.keranjang.clear();
        return user;
    }

    public User register(String namaLengkap, String username, String password, String email,
                         String role, String infoTambahan) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username \"" + username.trim().toLowerCase() + "\" sudah digunakan.");
        }

        User baru;
        if ("PENJUAL".equalsIgnoreCase(role)) {
            baru = new Penjual(0, namaLengkap, username, password, email, true, infoTambahan);
        } else {
            baru = new Pembeli(0, namaLengkap, username, password, email, true, infoTambahan);
        }
        return userRepository.save(baru);
    }

    public void logout() {
        this.penggunaAktif = null;
        this.keranjang.clear();
    }

    public User getPenggunaAktif() {
        return penggunaAktif;
    }

    // --- CRUD Pengguna ---

    public List<User> ambilSemuaPengguna() {
        return userRepository.findAll();
    }

    public User tambahPengguna(String namaLengkap, String username, String password, String email,
                               String role, boolean aktif, String infoTambahan) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username sudah dipakai pengguna lain.");
        }
        User user = buatInstanceUser(0, namaLengkap, username, password, email, role, aktif, infoTambahan);
        return userRepository.save(user);
    }

    public User perbaruiPengguna(int id, String namaLengkap, String username, String password, String email,
                                 String role, boolean aktif, String infoTambahan) {
        Optional<User> pemilikUsername = userRepository.findByUsername(username);
        if (pemilikUsername.isPresent() && pemilikUsername.get().getId() != id) {
            throw new IllegalArgumentException("Username sudah dipakai pengguna lain.");
        }
        User user = buatInstanceUser(id, namaLengkap, username, password, email, role, aktif, infoTambahan);
        User hasil = userRepository.update(user);
        if (penggunaAktif != null && penggunaAktif.getId() == id) {
            penggunaAktif = hasil;
        }
        return hasil;
    }

    public boolean hapusPengguna(int id) {
        if (penggunaAktif != null && penggunaAktif.getId() == id) {
            throw new IllegalStateException("Akun yang sedang masuk tidak dapat dihapus.");
        }
        return userRepository.deleteById(id);
    }

    private User buatInstanceUser(int id, String namaLengkap, String username, String password,
                                  String email, String role, boolean aktif, String infoTambahan) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            return new Admin(id, namaLengkap, username, password, email, aktif);
        }
        if ("PENJUAL".equalsIgnoreCase(role)) {
            return new Penjual(id, namaLengkap, username, password, email, aktif, infoTambahan);
        }
        return new Pembeli(id, namaLengkap, username, password, email, aktif, infoTambahan);
    }

    // --- CRUD Produk & Polymorphism (Method Overloading untuk Pencarian) ---

    public List<Produk> ambilSemuaProduk() {
        return produkRepository.findAll();
    }

    public List<String> ambilDaftarKategori() {
        Set<String> kategori = new LinkedHashSet<>();
        kategori.add("Kuliner Lokal");
        kategori.add("Kerajinan");
        kategori.add("Perlengkapan Kerja");
        kategori.add("Produk Digital");
        kategori.add("Busana");
        for (Produk p : produkRepository.findAll()) {
            kategori.add(p.getKategori());
        }
        return new ArrayList<>(kategori);
    }

    public List<Produk> cariProduk(String kataKunci) {
        return cariProduk(kataKunci, "Semua Kategori", "Semua Jenis");
    }

    public List<Produk> cariProduk(String kataKunci, String kategori) {
        return cariProduk(kataKunci, kategori, "Semua Jenis");
    }

    public List<Produk> cariProduk(String kataKunci, String kategori, String jenis) {
        String query = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        return produkRepository.findAll().stream()
                .filter(p -> {
                    boolean cocokKata = query.isEmpty()
                            || p.getNamaProduk().toLowerCase().contains(query)
                            || p.getKodeProduk().toLowerCase().contains(query)
                            || p.getNamaToko().toLowerCase().contains(query)
                            || p.getDeskripsi().toLowerCase().contains(query);
                    boolean cocokKategori = kategori == null || kategori.isEmpty()
                            || "Semua Kategori".equalsIgnoreCase(kategori)
                            || p.getKategori().equalsIgnoreCase(kategori);
                    boolean cocokJenis = jenis == null || jenis.isEmpty()
                            || "Semua Jenis".equalsIgnoreCase(jenis)
                            || p.getJenisProduk().equalsIgnoreCase(jenis);
                    return cocokKata && cocokKategori && cocokJenis;
                })
                .collect(Collectors.toList());
    }

    public Produk tambahProduk(Produk produk) {
        if (produkRepository.findByKode(produk.getKodeProduk()).isPresent()) {
            throw new IllegalArgumentException("Kode produk \"" + produk.getKodeProduk() + "\" sudah terdaftar.");
        }
        return produkRepository.save(produk);
    }

    public Produk perbaruiProduk(Produk produk) {
        Optional<Produk> pemilikKode = produkRepository.findByKode(produk.getKodeProduk());
        if (pemilikKode.isPresent() && pemilikKode.get().getId() != produk.getId()) {
            throw new IllegalArgumentException("Kode produk \"" + produk.getKodeProduk() + "\" sudah dipakai produk lain.");
        }
        return produkRepository.update(produk);
    }

    public boolean hapusProduk(int id) {
        keranjang.removeIf(item -> item.getProduk().getId() == id);
        return produkRepository.deleteById(id);
    }

    // --- Keranjang Belanja ---

    public List<ItemKeranjang> ambilKeranjang() {
        return Collections.unmodifiableList(keranjang);
    }

    public int hitungTotalUnitKeranjang() {
        int total = 0;
        for (ItemKeranjang item : keranjang) {
            total += item.getJumlah();
        }
        return total;
    }

    public void tambahKeKeranjang(Produk produk, int jumlahTambah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak ditemukan.");
        }
        if (produk.getStok() <= 0) {
            throw new IllegalStateException("Stok produk \"" + produk.getNamaProduk() + "\" sedang habis.");
        }
        for (ItemKeranjang item : keranjang) {
            if (item.getProduk().getId() == produk.getId()) {
                item.setJumlah(item.getJumlah() + jumlahTambah);
                return;
            }
        }
        keranjang.add(new ItemKeranjang(produk, jumlahTambah));
    }

    public void ubahJumlahKeranjang(int produkId, int jumlahBaru) {
        if (jumlahBaru <= 0) {
            hapusDariKeranjang(produkId);
            return;
        }
        for (ItemKeranjang item : keranjang) {
            if (item.getProduk().getId() == produkId) {
                item.setJumlah(jumlahBaru);
                return;
            }
        }
    }

    public void hapusDariKeranjang(int produkId) {
        keranjang.removeIf(item -> item.getProduk().getId() == produkId);
    }

    public void kosongkanKeranjang() {
        keranjang.clear();
    }

    public double hitungSubtotalKeranjang() {
        double total = 0;
        for (ItemKeranjang item : keranjang) {
            total += item.getSubtotal();
        }
        return total;
    }

    public double hitungOngkirKeranjang() {
        double total = 0;
        for (ItemKeranjang item : keranjang) {
            total += item.getBiayaTambahan();
        }
        return total;
    }

    // --- Transaksi & Checkout Polimorfik ---

    public String buatKodeTransaksiBaru() {
        String tanggal = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("TRX-%s-%03d", tanggal, urutanKodeTransaksi);
    }

    public Transaksi prosesCheckout(MetodePembayaran metodePembayaran, String alamatTujuan, String catatan) {
        if (penggunaAktif == null) {
            throw new IllegalStateException("Silakan masuk terlebih dahulu sebelum checkout.");
        }
        if (keranjang.isEmpty()) {
            throw new IllegalStateException("Keranjang belanja masih kosong.");
        }
        if (metodePembayaran == null) {
            throw new IllegalArgumentException("Metode pembayaran wajib dipilih.");
        }

        boolean adaProdukFisik = keranjang.stream()
                .anyMatch(item -> "FISIK".equalsIgnoreCase(item.getProduk().getJenisProduk()));
        if (adaProdukFisik && (alamatTujuan == null || alamatTujuan.trim().length() < 6)) {
            throw new IllegalArgumentException("Alamat pengiriman wajib diisi (minimal 6 karakter) untuk produk fisik.");
        }

        // Validasi stok ulang sebelum mutasi
        for (ItemKeranjang item : keranjang) {
            Produk produkSaatIni = produkRepository.findById(item.getProduk().getId())
                    .orElseThrow(() -> new IllegalStateException("Produk \"" + item.getProduk().getNamaProduk() + "\" sudah dihapus."));
            if (item.getJumlah() > produkSaatIni.getStok()) {
                throw new IllegalStateException("Stok \"" + produkSaatIni.getNamaProduk() + "\" tersisa " + produkSaatIni.getStok() + ".");
            }
        }

        double subtotal = hitungSubtotalKeranjang();
        double ongkir = hitungOngkirKeranjang();
        double biayaLayanan = metodePembayaran.hitungBiayaLayanan(subtotal);
        double totalBayar = subtotal + ongkir + biayaLayanan;
        String kode = buatKodeTransaksiBaru();
        urutanKodeTransaksi++;

        List<DetailTransaksi> rincian = new ArrayList<>();
        int detailIdx = 1;
        for (ItemKeranjang item : keranjang) {
            Produk produk = item.getProduk();
            produk.kurangiStok(item.getJumlah());
            produkRepository.update(produk);

            rincian.add(new DetailTransaksi(
                    detailIdx++,
                    produk.getId(),
                    produk.getKodeProduk(),
                    produk.getNamaProduk(),
                    produk.getJenisProduk(),
                    produk.getHarga(),
                    item.getJumlah(),
                    item.getBiayaTambahan()
            ));
        }

        metodePembayaran.prosesPembayaran(totalBayar, kode);

        String alamatFinal = adaProdukFisik ? alamatTujuan.trim() : "Pengiriman instan ke akun";
        Transaksi transaksi = new Transaksi(
                0,
                kode,
                penggunaAktif.getId(),
                penggunaAktif.getNamaLengkap(),
                LocalDateTime.now(),
                metodePembayaran.getNamaMetode(),
                metodePembayaran.getStatusAwalTransaksi(),
                subtotal,
                ongkir,
                biayaLayanan,
                totalBayar,
                alamatFinal,
                catatan,
                rincian
        );

        Transaksi tersimpan = transaksiRepository.save(transaksi);
        keranjang.clear();
        return tersimpan;
    }

    public List<Transaksi> ambilTransaksiSesuaiPeran() {
        if (penggunaAktif == null) {
            return Collections.emptyList();
        }
        if (penggunaAktif.bisaKelolaSemuaTransaksi()) {
            return transaksiRepository.findAll();
        }
        return transaksiRepository.findByPembeliId(penggunaAktif.getId());
    }

    public Transaksi perbaruiStatusTransaksi(int transaksiId, String statusBaru) {
        if (penggunaAktif == null || !penggunaAktif.bisaKelolaSemuaTransaksi()) {
            throw new IllegalStateException("Anda tidak memiliki hak akses untuk mengubah status pesanan.");
        }
        Transaksi trx = transaksiRepository.findById(transaksiId)
                .orElseThrow(() -> new IllegalArgumentException("Transaksi tidak ditemukan."));
        trx.setStatus(statusBaru);
        return transaksiRepository.update(trx);
    }

    // --- Metrik Real untuk Dashboard (dihitung langsung dari data repository) ---

    public int hitungJumlahProdukStokMenipis(int batas) {
        int jumlah = 0;
        for (Produk p : produkRepository.findAll()) {
            if (p.getStok() <= batas) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public double hitungTotalNilaiTransaksi(List<Transaksi> daftar) {
        double total = 0;
        for (Transaksi t : daftar) {
            if (!Transaksi.STATUS_DIBATALKAN.equalsIgnoreCase(t.getStatus())) {
                total += t.getTotalBayar();
            }
        }
        return total;
    }
}
