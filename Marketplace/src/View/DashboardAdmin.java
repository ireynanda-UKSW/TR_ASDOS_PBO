/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View;

import Controller.AdminController;
import Controller.AuthController;
import Controller.BarangController;
import Controller.PelangganController;
import Controller.TransaksiController;
import Model.Admin;
import Model.Barang;
import Model.DetailPembelian;
import Model.Pelanggan;
import Model.User;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author pc
 */
public class DashboardAdmin extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DashboardAdmin.class.getName());

    private final BarangController barangController = new BarangController();
    private final TransaksiController transaksiController = new TransaksiController();
    private final AdminController adminController = new AdminController();
    private final PelangganController pelangganController = new PelangganController();

    private Admin currentAdmin;
    private List<Barang> displayedBarang = new ArrayList<>();
    private List<DetailPembelian> displayedPesanan = new ArrayList<>();
    private List<User> displayedUsers = new ArrayList<>();
    private Integer selectedBarangId;
    private User selectedAccount;

    /**
     * Creates new form DashboardAdmin
     */
    public DashboardAdmin() {
        this(AuthController.getCurrentAdmin());
    }

    public DashboardAdmin(Admin admin) {
        this.currentAdmin = admin;
        initComponents();
        initLogic();
    }

    private void initLogic() {
        setTitle("Dashboard Admin - Marketplace");
        setLocationRelativeTo(null);

        NamaUserDashboardAdmin.setEditable(false);
        NamaUserDashboardAdmin.setText(currentAdmin != null ? currentAdmin.getNama() : "Admin");
        txtIdBarang.setEditable(true);
        txtIdAkun.setEditable(false);

        setupTableModels();
        setupEvents();

        loadDataBarang("");
        loadDataPesanan("");
        loadDataAkun("");
    }

    private void setupTableModels() {
        TableBarang.setModel(createReadOnlyModel(new String[]{"Kode", "Nama", "Harga", "Stok", "Deskripsi"}));
        TablePesanan.setModel(createReadOnlyModel(new String[]{"Pelanggan", "Nama Barang", "Total", "Status"}));
        TableData.setModel(createReadOnlyModel(new String[]{"ID", "Username", "Password"}));
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(new Object[][]{}, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void setupEvents() {
        // Logout
        BtnLogout.addActionListener(evt -> prosesLogout());

        // Tab Barang
        BtnTambah.addActionListener(evt -> tambahBarang());
        BtnEdit.addActionListener(evt -> editBarang());
        BtnHapus.addActionListener(evt -> hapusBarang());
        BtnReset.addActionListener(evt -> resetFormBarang());
        BtnRefresh.addActionListener(evt -> {
            txtCari.setText("");
            loadDataBarang("");
            resetFormBarang();
        });
        addSearchListener(txtCari, () -> loadDataBarang(txtCari.getText()));
        TableBarang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = TableBarang.getSelectedRow();
                if (row >= 0 && row < displayedBarang.size()) {
                    Barang b = displayedBarang.get(row);
                    selectedBarangId = b.getIdBarang();
                    txtIdBarang.setText(String.valueOf(b.getIdBarang()));
                    txtNama.setText(b.getNamaBarang());
                    txtHarga.setText(String.valueOf(b.getHarga()));
                    txtStok.setText(String.valueOf(b.getStok()));
                    txtDeskripsi.setText(b.getDeskripsi() == null ? "" : b.getDeskripsi());
                }
            }
        });

        // Tab Pesanan
        BtnRefreshPesanan.addActionListener(evt -> {
            txtCariPesanan.setText("");
            loadDataPesanan("");
        });
        addSearchListener(txtCariPesanan, () -> loadDataPesanan(txtCariPesanan.getText()));

        // Tab Data User
        BtnTambahAkun.addActionListener(evt -> tambahAkun());
        BtnEditAkun.addActionListener(evt -> editAkun());
        BtnHapusAkun.addActionListener(evt -> hapusAkun());
        BtnResetAkun.addActionListener(evt -> resetFormAkun());
        BtnRefreshAkun.addActionListener(evt -> {
            txtCariDataUser.setText("");
            loadDataAkun("");
            resetFormAkun();
        });
        addSearchListener(txtCariDataUser, () -> loadDataAkun(txtCariDataUser.getText()));
        TableData.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = TableData.getSelectedRow();
                if (row >= 0 && row < displayedUsers.size()) {
                    selectedAccount = displayedUsers.get(row);
                    txtIdAkun.setText(String.valueOf(selectedAccount.getId()));
                    txtIdAkun1.setText(selectedAccount.getUsername());
                    txtIdAkun2.setText(selectedAccount.getPassword());
                    CmbRoleAkun.setSelectedItem(selectedAccount.getRole());
                }
            }
        });

        // Refresh otomatis saat berpindah tab
        jTabbedPane5.addChangeListener(evt -> {
            int idx = jTabbedPane5.getSelectedIndex();
            if (idx == 0) {
                loadDataBarang(txtCari.getText());
            } else if (idx == 1) {
                loadDataPesanan(txtCariPesanan.getText());
            } else if (idx == 2) {
                loadDataAkun(txtCariDataUser.getText());
            }
        });
    }

    private void addSearchListener(javax.swing.JTextField field, Runnable onChange) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onChange.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onChange.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onChange.run();
            }
        });
    }

    private void prosesLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            AuthController.logout();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    // ==================== TAB BARANG ====================
    private void loadDataBarang(String keyword) {
        DefaultTableModel model = (DefaultTableModel) TableBarang.getModel();
        model.setRowCount(0);
        displayedBarang = barangController.cariBarang(keyword);
        for (Barang b : displayedBarang) {
            model.addRow(new Object[]{
                b.getIdBarang(),
                b.getNamaBarang(),
                formatRupiah(b.getHarga()),
                b.getStok(),
                b.getDeskripsi()
            });
        }
        LabelTotalBarang.setText(String.valueOf(displayedBarang.size()));
    }

    private void tambahBarang() {
        String kodeStr = txtIdBarang.getText().trim();
        String nama = txtNama.getText().trim();
        String hargaStr = txtHarga.getText().trim();
        String stokStr = txtStok.getText().trim();
        String deskripsi = txtDeskripsi.getText().trim();

        if (nama.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama, harga, dan stok barang wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idBarang = 0;
        if (!kodeStr.isEmpty()) {
            try {
                idBarang = Integer.parseInt(kodeStr);
                if (idBarang <= 0) {
                    JOptionPane.showMessageDialog(this, "Kode barang harus berupa angka bulat lebih dari 0.", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Kode barang harus berupa angka bulat (atau kosongkan untuk otomatis).", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        int harga;
        int stok;
        try {
            harga = Integer.parseInt(hargaStr);
            stok = Integer.parseInt(stokStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan stok harus berupa angka bulat.", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Barang barang = idBarang > 0
                ? new Barang(idBarang, nama, harga, stok, deskripsi)
                : new Barang(nama, harga, stok, deskripsi);
        if (barangController.tambahBarang(barang)) {
            JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan (Kode: " + barang.getIdBarang() + ").", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataBarang(txtCari.getText());
            resetFormBarang();
        } else {
            JOptionPane.showMessageDialog(this, barangController.getLastError(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editBarang() {
        if (txtIdBarang.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data barang dari tabel atau masukkan kode barang terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idBarang;
        int harga;
        int stok;
        try {
            idBarang = Integer.parseInt(txtIdBarang.getText().trim());
            harga = Integer.parseInt(txtHarga.getText().trim());
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Kode, harga, dan stok harus berupa angka bulat.", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int idTarget = selectedBarangId != null ? selectedBarangId : idBarang;
        Barang barang = new Barang(idBarang, txtNama.getText().trim(), harga, stok, txtDeskripsi.getText().trim());
        if (barangController.updateBarang(idTarget, barang)) {
            JOptionPane.showMessageDialog(this, "Data barang berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataBarang(txtCari.getText());
            resetFormBarang();
        } else {
            JOptionPane.showMessageDialog(this, barangController.getLastError(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusBarang() {
        if (txtIdBarang.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data barang dari tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idBarang;
        try {
            idBarang = Integer.parseInt(txtIdBarang.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Kode barang tidak valid.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus barang '" + txtNama.getText().trim() + "'?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (barangController.hapusBarang(idBarang)) {
            JOptionPane.showMessageDialog(this, "Barang berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataBarang(txtCari.getText());
            resetFormBarang();
        } else {
            JOptionPane.showMessageDialog(this, barangController.getLastError(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetFormBarang() {
        selectedBarangId = null;
        txtIdBarang.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        txtDeskripsi.setText("");
        TableBarang.clearSelection();
    }

    // ==================== TAB PESANAN ====================
    private void loadDataPesanan(String keyword) {
        DefaultTableModel model = (DefaultTableModel) TablePesanan.getModel();
        model.setRowCount(0);
        displayedPesanan = transaksiController.cariDetailPembelian(keyword);
        for (DetailPembelian dp : displayedPesanan) {
            model.addRow(new Object[]{
                dp.getNamaPelanggan(),
                dp.getNamaBarang() + " (x" + dp.getJumlah() + ")",
                formatRupiah(dp.getTotalHarga()),
                "Selesai"
            });
        }
        LabelTotalPesanan.setText(String.valueOf(displayedPesanan.size()));
    }

    // ==================== TAB DATA USER ====================
    private void loadDataAkun(String keyword) {
        DefaultTableModel model = (DefaultTableModel) TableData.getModel();
        model.setRowCount(0);
        displayedUsers = new ArrayList<>();

        List<Admin> admins = adminController.cariAdmin(keyword);
        List<Pelanggan> pelanggans = pelangganController.cariPelanggan(keyword);

        displayedUsers.addAll(admins);
        displayedUsers.addAll(pelanggans);

        for (User u : displayedUsers) {
            model.addRow(new Object[]{
                u.getId(),
                u.getUsername(),
                u.getPassword()
            });
        }
        LabelTotalDataAkun.setText(String.valueOf(displayedUsers.size()));
    }

    private void tambahAkun() {
        String username = txtIdAkun1.getText().trim();
        String password = txtIdAkun2.getText();
        String role = getSelectedRole();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (role == null) {
            JOptionPane.showMessageDialog(this, "Pilih role Admin atau Pelanggan.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (adminController.isUsernameExists(username) || pelangganController.isUsernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Username '" + username + "' sudah digunakan.", "Duplikasi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean ok;
        String error;
        if ("Admin".equals(role)) {
            ok = adminController.tambahAdmin(new Admin(username, password, username));
            error = adminController.getLastError();
        } else {
            ok = pelangganController.tambahPelanggan(new Pelanggan(username, password, username));
            error = pelangganController.getLastError();
        }

        if (ok) {
            JOptionPane.showMessageDialog(this, "Akun " + role + " berhasil ditambahkan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataAkun(txtCariDataUser.getText());
            resetFormAkun();
        } else {
            JOptionPane.showMessageDialog(this, error, "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editAkun() {
        if (selectedAccount == null || txtIdAkun.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih akun dari tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String username = txtIdAkun1.getText().trim();
        String password = txtIdAkun2.getText();
        String role = getSelectedRole();

        if (username.isEmpty() || password.isEmpty() || role == null) {
            JOptionPane.showMessageDialog(this, "Username, password, dan role wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!role.equals(selectedAccount.getRole())) {
            JOptionPane.showMessageDialog(this,
                    "Role akun tidak dapat diubah saat edit. Hapus akun lalu buat baru jika ingin mengganti role.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            CmbRoleAkun.setSelectedItem(selectedAccount.getRole());
            return;
        }

        String nama = selectedAccount.getNama() != null && !selectedAccount.getNama().isBlank()
                ? selectedAccount.getNama()
                : username;

        boolean ok;
        String error;
        if (selectedAccount instanceof Admin) {
            if (!username.equals(selectedAccount.getUsername()) && pelangganController.isUsernameExists(username)) {
                JOptionPane.showMessageDialog(this, "Username sudah digunakan di akun Pelanggan.", "Duplikasi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            ok = adminController.updateAdmin(new Admin(selectedAccount.getId(), username, password, nama));
            error = adminController.getLastError();
        } else {
            if (!username.equals(selectedAccount.getUsername()) && adminController.isUsernameExists(username)) {
                JOptionPane.showMessageDialog(this, "Username sudah digunakan di akun Admin.", "Duplikasi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            ok = pelangganController.updatePelanggan(new Pelanggan(selectedAccount.getId(), username, password, nama));
            error = pelangganController.getLastError();
        }

        if (ok) {
            JOptionPane.showMessageDialog(this, "Data akun berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataAkun(txtCariDataUser.getText());
            resetFormAkun();
        } else {
            JOptionPane.showMessageDialog(this, error, "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusAkun() {
        if (selectedAccount == null || txtIdAkun.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih akun dari tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (currentAdmin != null && selectedAccount instanceof Admin
                && selectedAccount.getId() == currentAdmin.getIdAdmin()) {
            JOptionPane.showMessageDialog(this, "Tidak dapat menghapus akun admin yang sedang login.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus akun " + selectedAccount.getRole() + " '" + selectedAccount.getUsername() + "'?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean ok;
        String error;
        if (selectedAccount instanceof Admin) {
            ok = adminController.hapusAdmin(selectedAccount.getId());
            error = adminController.getLastError();
        } else {
            ok = pelangganController.hapusPelanggan(selectedAccount.getId());
            error = pelangganController.getLastError();
        }

        if (ok) {
            JOptionPane.showMessageDialog(this, "Akun berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataAkun(txtCariDataUser.getText());
            resetFormAkun();
        } else {
            JOptionPane.showMessageDialog(this, error, "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetFormAkun() {
        selectedAccount = null;
        txtIdAkun.setText("");
        txtIdAkun1.setText("");
        txtIdAkun2.setText("");
        CmbRoleAkun.setSelectedIndex(0);
        TableData.clearSelection();
    }

    private String getSelectedRole() {
        Object selected = CmbRoleAkun.getSelectedItem();
        if (selected == null) {
            return null;
        }
        String role = selected.toString().trim();
        if ("Admin".equalsIgnoreCase(role)) {
            return "Admin";
        }
        if ("Pelanggan".equalsIgnoreCase(role)) {
            return "Pelanggan";
        }
        return null;
    }

    private String formatRupiah(int amount) {
        return "Rp " + String.format("%,d", amount).replace(',', '.');
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtCari1 = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        BtnLogout = new javax.swing.JButton();
        jTabbedPane5 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        txtIdBarang = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtHarga = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtStok = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        cmbKategori = new javax.swing.JComboBox<>();
        BtnTambah = new javax.swing.JButton();
        BtnHapus = new javax.swing.JButton();
        BtnEdit = new javax.swing.JButton();
        BtnReset = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        BtnRefresh = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        TableBarang = new javax.swing.JTable();
        jLabel9 = new javax.swing.JLabel();
        LabelTotalBarang = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtDeskripsi = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TablePesanan = new javax.swing.JTable();
        jLabel12 = new javax.swing.JLabel();
        txtCariPesanan = new javax.swing.JTextField();
        BtnRefreshPesanan = new javax.swing.JButton();
        jLabel19 = new javax.swing.JLabel();
        LabelTotalPesanan = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        txtIdAkun = new javax.swing.JTextField();
        txtIdAkun1 = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txtIdAkun2 = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        CmbRoleAkun = new javax.swing.JComboBox<>();
        BtnTambahAkun = new javax.swing.JButton();
        BtnEditAkun = new javax.swing.JButton();
        BtnHapusAkun = new javax.swing.JButton();
        BtnResetAkun = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        TableData = new javax.swing.JTable();
        BtnRefreshAkun = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        txtCariDataUser = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        LabelTotalDataAkun = new javax.swing.JLabel();
        NamaUserDashboardAdmin = new javax.swing.JTextField();

        txtCari1.addActionListener(this::txtCari1ActionPerformed);

        jLabel11.setText("Cari :");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("DashBoard Admin");

        jLabel2.setText(" Admin : ");

        BtnLogout.setText("Log out");

        txtIdBarang.addActionListener(this::txtIdBarangActionPerformed);

        jLabel3.setText("Id Barang");

        txtNama.addActionListener(this::txtNamaActionPerformed);

        jLabel4.setText("Nama Barang");

        txtHarga.addActionListener(this::txtHargaActionPerformed);

        jLabel5.setText("Harga Barang");

        txtStok.addActionListener(this::txtStokActionPerformed);

        jLabel6.setText("Stok Barang");

        jLabel7.setText("Kategori Barang");

        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Elektronik", "Fashion", "Furniture" }));

        BtnTambah.setText("Tambah");

        BtnHapus.setText("Hapus");

        BtnEdit.setText("Edit");

        BtnReset.setText("Reset");

        jLabel8.setText("Cari :");

        txtCari.addActionListener(this::txtCariActionPerformed);

        BtnRefresh.setText("Refresh");

        TableBarang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Id", "Nama", "Harga", "Stok", "Deskripsi"
            }
        ));
        jScrollPane1.setViewportView(TableBarang);

        jLabel9.setText("Total Barang :");

        LabelTotalBarang.setText("0");

        jLabel10.setText("Deskripsi");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtStok)
                        .addGap(76, 76, 76))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(181, 181, 181)
                                .addComponent(jLabel8))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(BtnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(BtnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txtIdBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(BtnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(BtnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4)
                            .addComponent(txtHarga, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7)
                            .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10)
                            .addComponent(txtDeskripsi, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(LabelTotalBarang)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(BtnRefresh))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 504, Short.MAX_VALUE))
                        .addGap(21, 21, 21))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(BtnRefresh)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel3)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtIdBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtHarga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtStok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(9, 9, 9)
                        .addComponent(jLabel10)
                        .addGap(5, 5, 5)
                        .addComponent(txtDeskripsi, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 341, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel9)
                        .addComponent(LabelTotalBarang))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(BtnTambah)
                            .addComponent(BtnEdit))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(BtnHapus)
                            .addComponent(BtnReset))))
                .addContainerGap(42, Short.MAX_VALUE))
        );

        jTabbedPane5.addTab("Barang", jPanel1);

        TablePesanan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Pelanggan", "Nama Barang", "Total", "Status"
            }
        ));
        jScrollPane2.setViewportView(TablePesanan);

        jLabel12.setText("Cari:");

        txtCariPesanan.addActionListener(this::txtCariPesananActionPerformed);

        BtnRefreshPesanan.setText("Refresh");

        jLabel19.setText("Total Pesanan :");

        LabelTotalPesanan.setText("0");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 805, Short.MAX_VALUE)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCariPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BtnRefreshPesanan)
                .addGap(28, 28, 28))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel19)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LabelTotalPesanan)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(txtCariPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtnRefreshPesanan))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 369, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(LabelTotalPesanan))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane5.addTab("Pesanan", jPanel2);

        jLabel13.setText("ID Akun");

        txtIdAkun.addActionListener(this::txtIdAkunActionPerformed);

        txtIdAkun1.addActionListener(this::txtIdAkun1ActionPerformed);

        jLabel14.setText("Username");

        txtIdAkun2.addActionListener(this::txtIdAkun2ActionPerformed);

        jLabel15.setText("Password");

        jLabel16.setText("Role");

        CmbRoleAkun.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Admin", "Pelanggan", " " }));

        BtnTambahAkun.setText("Tambah");

        BtnEditAkun.setText("Edit");

        BtnHapusAkun.setText("Hapus");

        BtnResetAkun.setText("Reset");

        TableData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID", "Username", "Password"
            }
        ));
        jScrollPane3.setViewportView(TableData);

        BtnRefreshAkun.setText("Refresh");

        jLabel17.setText("Cari (ID):");

        jLabel18.setText("Total Akun :");

        LabelTotalDataAkun.setText("0");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(txtIdAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel14)
                            .addComponent(txtIdAkun1, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel15)
                            .addComponent(txtIdAkun2, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel16)
                            .addComponent(CmbRoleAkun, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(BtnTambahAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(BtnEditAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(BtnHapusAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(BtnResetAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel13))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 62, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel17)
                                .addGap(18, 18, 18)
                                .addComponent(txtCariDataUser, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(149, 149, 149)
                                .addComponent(BtnRefreshAkun))
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel18)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(LabelTotalDataAkun)))
                        .addGap(64, 64, 64))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(BtnRefreshAkun)
                    .addComponent(jLabel17)
                    .addComponent(txtCariDataUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtIdAkun, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtIdAkun1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel15)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtIdAkun2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel16)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(CmbRoleAkun, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(BtnTambahAkun)
                            .addComponent(BtnEditAkun))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(BtnHapusAkun)
                            .addComponent(BtnResetAkun)))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 305, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(LabelTotalDataAkun))
                .addContainerGap(101, Short.MAX_VALUE))
        );

        jTabbedPane5.addTab("Data User", jPanel3);

        NamaUserDashboardAdmin.addActionListener(this::NamaUserDashboardAdminActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jTabbedPane5)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(393, 393, 393)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(NamaUserDashboardAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(BtnLogout)))
                .addContainerGap(31, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(BtnLogout)
                    .addComponent(NamaUserDashboardAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jTabbedPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 544, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtIdBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdBarangActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdBarangActionPerformed

    private void txtNamaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNamaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNamaActionPerformed

    private void txtHargaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHargaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHargaActionPerformed

    private void txtStokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStokActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStokActionPerformed

    private void txtCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariActionPerformed
        loadDataBarang(txtCari.getText());
    }//GEN-LAST:event_txtCariActionPerformed

    private void txtCari1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCari1ActionPerformed
        // unused component
    }//GEN-LAST:event_txtCari1ActionPerformed

    private void txtCariPesananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariPesananActionPerformed
        loadDataPesanan(txtCariPesanan.getText());
    }//GEN-LAST:event_txtCariPesananActionPerformed

    private void txtIdAkunActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdAkunActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdAkunActionPerformed

    private void txtIdAkun1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdAkun1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdAkun1ActionPerformed

    private void txtIdAkun2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdAkun2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdAkun2ActionPerformed

    private void NamaUserDashboardAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NamaUserDashboardAdminActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NamaUserDashboardAdminActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new DashboardAdmin().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnEdit;
    private javax.swing.JButton BtnEditAkun;
    private javax.swing.JButton BtnHapus;
    private javax.swing.JButton BtnHapusAkun;
    private javax.swing.JButton BtnLogout;
    private javax.swing.JButton BtnRefresh;
    private javax.swing.JButton BtnRefreshAkun;
    private javax.swing.JButton BtnRefreshPesanan;
    private javax.swing.JButton BtnReset;
    private javax.swing.JButton BtnResetAkun;
    private javax.swing.JButton BtnTambah;
    private javax.swing.JButton BtnTambahAkun;
    private javax.swing.JComboBox<String> CmbRoleAkun;
    private javax.swing.JLabel LabelTotalBarang;
    private javax.swing.JLabel LabelTotalDataAkun;
    private javax.swing.JLabel LabelTotalPesanan;
    private javax.swing.JTextField NamaUserDashboardAdmin;
    private javax.swing.JTable TableBarang;
    private javax.swing.JTable TableData;
    private javax.swing.JTable TablePesanan;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane5;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtCari1;
    private javax.swing.JTextField txtCariDataUser;
    private javax.swing.JTextField txtCariPesanan;
    private javax.swing.JTextField txtDeskripsi;
    private javax.swing.JTextField txtHarga;
    private javax.swing.JTextField txtIdAkun;
    private javax.swing.JTextField txtIdAkun1;
    private javax.swing.JTextField txtIdAkun2;
    private javax.swing.JTextField txtIdBarang;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtStok;
    // End of variables declaration//GEN-END:variables
}
