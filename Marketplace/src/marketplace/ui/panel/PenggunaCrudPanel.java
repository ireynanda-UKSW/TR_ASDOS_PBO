package marketplace.ui.panel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import marketplace.model.Pembeli;
import marketplace.model.Penjual;
import marketplace.model.User;
import marketplace.service.MarketplaceService;
import marketplace.ui.theme.OmaTheme;
import marketplace.ui.theme.UiComponents;
import marketplace.ui.theme.UiComponents.ActionButton;
import marketplace.ui.theme.UiComponents.ButtonVariant;
import marketplace.ui.theme.UiComponents.InlineBanner;
import marketplace.ui.theme.UiComponents.PaperCard;

/**
 * Modul CRUD Pengguna (khusus peran Admin).
 * Memungkinkan penambahan, pembaruan peran/status, dan penghapusan akun pengguna.
 */
public class PenggunaCrudPanel extends JPanel {
    private static final String STATE_DATA = "DATA";
    private static final String STATE_EMPTY = "EMPTY";
    private static final String STATE_LOADING = "LOADING";
    private static final String STATE_ERROR = "ERROR";

    private final MarketplaceService service;
    private final Runnable onDataBerubah;

    private final CardLayout tableCardLayout = new CardLayout();
    private final JPanel tableStateContainer = new JPanel(tableCardLayout);
    private final DefaultTableModel tableModel;
    private final JTable tabelPengguna;
    private List<User> daftarPengguna = new ArrayList<>();
    private Integer idSedangDiedit = null;

    private final JLabel lblJudulForm = new JLabel("Tambah Pengguna Baru");
    private final InlineBanner bannerForm = new InlineBanner();
    private final JTextField txtNama = UiComponents.buatTextField(16);
    private final JTextField txtUsername = UiComponents.buatTextField(16);
    private final JTextField txtEmail = UiComponents.buatTextField(16);
    private final JPasswordField txtPassword = UiComponents.buatPasswordField(16);
    private final JComboBox<String> cmbRole = UiComponents.buatComboBox(new String[]{"PEMBELI", "PENJUAL", "ADMIN"});
    private final JLabel lblInfoTambahan = new JLabel("Alamat Pengiriman");
    private final JTextField txtInfoTambahan = UiComponents.buatTextField(16);
    private final JCheckBox chkAktif = new JCheckBox("Akun aktif", true);

    private final ActionButton btnSimpan = new ActionButton("Simpan Pengguna", ButtonVariant.PRIMARY_ACCENT);
    private final ActionButton btnReset = new ActionButton("Batal / Baru", ButtonVariant.SECONDARY);
    private final ActionButton btnHapus = new ActionButton("Hapus", ButtonVariant.DANGER);

    public PenggunaCrudPanel(MarketplaceService service, Runnable onDataBerubah) {
        this.service = service;
        this.onDataBerubah = onDataBerubah;

        this.tableModel = new DefaultTableModel(
                new String[]{"ID", "Nama Lengkap", "Username", "Peran", "Email", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tabelPengguna = new JTable(tableModel);

        setLayout(new BorderLayout(0, 18));
        setBackground(OmaTheme.BG_CANVAS);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        initUi();
        muatUlang();
    }

    private void initUi() {
        ActionButton btnMuatUlang = new ActionButton("Muat Ulang", ButtonVariant.SECONDARY);
        btnMuatUlang.addActionListener(e -> muatUlangDenganLoading());

        add(UiComponents.buatHeaderHalaman(
                "Kelola Pengguna (CRUD)",
                "Atur akun Admin, Penjual, dan Pembeli beserta status keaktifan aksesnya.",
                btnMuatUlang
        ), BorderLayout.NORTH);

        JPanel konten = new JPanel(new GridBagLayout());
        konten.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 1.65;
        gbc.insets = new Insets(0, 0, 0, 16);
        konten.add(buatPanelTabel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        konten.add(buatPanelForm(), gbc);

        add(konten, BorderLayout.CENTER);
    }

    private JPanel buatPanelTabel() {
        PaperCard card = new PaperCard(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        UiComponents.gayaTabel(tabelPengguna);
        tabelPengguna.getColumnModel().getColumn(0).setPreferredWidth(36);
        tabelPengguna.getColumnModel().getColumn(1).setPreferredWidth(135);
        tabelPengguna.getColumnModel().getColumn(2).setPreferredWidth(88);
        tabelPengguna.getColumnModel().getColumn(3).setPreferredWidth(76);
        tabelPengguna.getColumnModel().getColumn(4).setPreferredWidth(155);
        tabelPengguna.getColumnModel().getColumn(5).setPreferredWidth(62);
        tabelPengguna.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelPengguna.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariSeleksi();
            }
        });

        tableStateContainer.setOpaque(false);
        tableStateContainer.add(UiComponents.buatScrollPane(tabelPengguna), STATE_DATA);
        tableStateContainer.add(UiComponents.buatStatePanel(
                "Belum Ada Data Pengguna",
                "Tambahkan akun pengguna melalui formulir di sebelah kanan.",
                null,
                null
        ), STATE_EMPTY);
        tableStateContainer.add(UiComponents.buatStatePanel(
                "Memuat Daftar Pengguna...",
                "Sedang mengambil daftar akun terdaftar.",
                null,
                null
        ), STATE_LOADING);
        tableStateContainer.add(UiComponents.buatStatePanel(
                "Gagal Memuat Pengguna",
                "Terjadi kesalahan saat membaca data pengguna.",
                "Muat Ulang",
                this::muatUlangDenganLoading
        ), STATE_ERROR);

        card.add(tableStateContainer, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelForm() {
        PaperCard card = new PaperCard(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(340, 480));

        lblJudulForm.setFont(OmaTheme.FONT_SECTION);
        lblJudulForm.setForeground(OmaTheme.INK);
        card.add(lblJudulForm, BorderLayout.NORTH);

        JPanel form = new UiComponents.ScrollableTrackPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(0, 0, 6, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);

        int row = 0;
        gbc.gridy = row++;
        form.add(bannerForm, gbc);

        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Nama Lengkap", txtNama), gbc);

        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Username", txtUsername), gbc);

        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Email", txtEmail), gbc);

        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Password", txtPassword), gbc);

        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Peran (Subclass User)", cmbRole), gbc);

        JPanel panelInfo = new JPanel(new BorderLayout(0, 5));
        panelInfo.setOpaque(false);
        lblInfoTambahan.setFont(OmaTheme.FONT_LABEL);
        lblInfoTambahan.setForeground(OmaTheme.INK);
        lblInfoTambahan.setLabelFor(txtInfoTambahan);
        panelInfo.add(lblInfoTambahan, BorderLayout.NORTH);
        panelInfo.add(txtInfoTambahan, BorderLayout.CENTER);

        gbc.gridy = row++;
        form.add(panelInfo, gbc);

        chkAktif.setOpaque(false);
        chkAktif.setFont(OmaTheme.FONT_BODY);
        chkAktif.setForeground(OmaTheme.INK);
        chkAktif.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        gbc.gridy = row++;
        form.add(chkAktif, gbc);

        cmbRole.addActionListener(e -> perbaruiLabelInfo());
        perbaruiLabelInfo();

        JScrollPane scrollForm = new JScrollPane(form);
        scrollForm.setBorder(null);
        scrollForm.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollForm.getViewport().setBackground(OmaTheme.BG_PAPER);
        card.add(scrollForm, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(6, 0, 0, 0));

        btnHapus.setEnabled(false);
        btnHapus.addActionListener(e -> hapusPengguna());
        btnReset.addActionListener(e -> resetForm());
        btnSimpan.addActionListener(e -> simpanPengguna());

        JPanel barisSekunder = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        barisSekunder.setOpaque(false);
        barisSekunder.add(btnReset);
        barisSekunder.add(btnHapus);

        footer.add(btnSimpan, BorderLayout.NORTH);
        footer.add(barisSekunder, BorderLayout.SOUTH);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    private void perbaruiLabelInfo() {
        String role = (String) cmbRole.getSelectedItem();
        if ("PENJUAL".equals(role)) {
            lblInfoTambahan.setText("Nama Toko");
            txtInfoTambahan.setEnabled(true);
        } else if ("PEMBELI".equals(role)) {
            lblInfoTambahan.setText("Alamat Pengiriman");
            txtInfoTambahan.setEnabled(true);
        } else {
            lblInfoTambahan.setText("Catatan Peran (opsional)");
            txtInfoTambahan.setText("Akses penuh sistem");
            txtInfoTambahan.setEnabled(false);
        }
    }

    public final void muatUlang() {
        try {
            daftarPengguna = service.ambilSemuaPengguna();
            tableModel.setRowCount(0);
            for (User u : daftarPengguna) {
                tableModel.addRow(new Object[]{
                    u.getId(),
                    u.getNamaLengkap(),
                    u.getUsername(),
                    u.getRole(),
                    u.getEmail(),
                    u.isAktif() ? "Aktif" : "Nonaktif"
                });
            }
            tableCardLayout.show(tableStateContainer, daftarPengguna.isEmpty() ? STATE_EMPTY : STATE_DATA);
        } catch (RuntimeException ex) {
            tableCardLayout.show(tableStateContainer, STATE_ERROR);
        }
    }

    private void muatUlangDenganLoading() {
        tableCardLayout.show(tableStateContainer, STATE_LOADING);
        Timer t = new Timer(180, e -> muatUlang());
        t.setRepeats(false);
        t.start();
    }

    private void isiFormDariSeleksi() {
        int row = tabelPengguna.getSelectedRow();
        if (row < 0 || row >= daftarPengguna.size()) {
            return;
        }
        User u = daftarPengguna.get(row);
        idSedangDiedit = u.getId();
        lblJudulForm.setText("Ubah Pengguna #" + u.getId());
        bannerForm.sembunyikan();

        txtNama.setText(u.getNamaLengkap());
        txtUsername.setText(u.getUsername());
        txtEmail.setText(u.getEmail());
        txtPassword.setText(u.getPassword());
        cmbRole.setSelectedItem(u.getRole());
        chkAktif.setSelected(u.isAktif());

        if (u instanceof Penjual) {
            txtInfoTambahan.setText(((Penjual) u).getNamaToko());
        } else if (u instanceof Pembeli) {
            txtInfoTambahan.setText(((Pembeli) u).getAlamatPengiriman());
        } else {
            txtInfoTambahan.setText("Akses penuh sistem");
        }

        btnSimpan.setText("Perbarui");
        User aktif = service.getPenggunaAktif();
        btnHapus.setEnabled(aktif == null || aktif.getId() != u.getId());
    }

    private void resetForm() {
        idSedangDiedit = null;
        tabelPengguna.clearSelection();
        lblJudulForm.setText("Tambah Pengguna Baru");
        bannerForm.sembunyikan();
        txtNama.setText("");
        txtUsername.setText("");
        txtEmail.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedItem("PEMBELI");
        txtInfoTambahan.setText("");
        chkAktif.setSelected(true);
        btnSimpan.setText("Simpan Pengguna");
        btnHapus.setEnabled(false);
    }

    private void simpanPengguna() {
        bannerForm.sembunyikan();
        try {
            String role = (String) cmbRole.getSelectedItem();
            String password = new String(txtPassword.getPassword());
            if (idSedangDiedit == null) {
                User baru = service.tambahPengguna(
                        txtNama.getText(), txtUsername.getText(), password,
                        txtEmail.getText(), role, chkAktif.isSelected(), txtInfoTambahan.getText());
                resetForm();
                bannerForm.tampilkanSukses("Akun \"" + baru.getUsername() + "\" berhasil ditambahkan.");
            } else {
                User updated = service.perbaruiPengguna(
                        idSedangDiedit, txtNama.getText(), txtUsername.getText(), password,
                        txtEmail.getText(), role, chkAktif.isSelected(), txtInfoTambahan.getText());
                resetForm();
                bannerForm.tampilkanSukses("Akun \"" + updated.getUsername() + "\" berhasil diperbarui.");
            }
            muatUlang();
            if (onDataBerubah != null) {
                onDataBerubah.run();
            }
        } catch (RuntimeException ex) {
            bannerForm.tampilkanError(ex.getMessage());
        }
    }

    private void hapusPengguna() {
        if (idSedangDiedit == null) {
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Hapus akun \"" + txtUsername.getText() + "\" secara permanen?",
                "Konfirmasi Hapus Pengguna",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                service.hapusPengguna(idSedangDiedit);
                resetForm();
                bannerForm.tampilkanSukses("Pengguna berhasil dihapus.");
                muatUlang();
                if (onDataBerubah != null) {
                    onDataBerubah.run();
                }
            } catch (RuntimeException ex) {
                bannerForm.tampilkanError(ex.getMessage());
            }
        }
    }
}
