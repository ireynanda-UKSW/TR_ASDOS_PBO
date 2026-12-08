package marketplace.ui.panel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import marketplace.model.Penjual;
import marketplace.model.Produk;
import marketplace.model.ProdukDigital;
import marketplace.model.ProdukFisik;
import marketplace.model.User;
import marketplace.service.MarketplaceService;
import marketplace.ui.theme.OmaTheme;
import marketplace.ui.theme.UiComponents;
import marketplace.ui.theme.UiComponents.ActionButton;
import marketplace.ui.theme.UiComponents.ButtonVariant;
import marketplace.ui.theme.UiComponents.InlineBanner;
import marketplace.ui.theme.UiComponents.PaperCard;

/**
 * Modul CRUD Produk (Create, Read, Update, Delete) untuk Produk Fisik dan Produk Digital.
 * Menunjukkan penerapan Inheritance dan Polymorphism langsung pada form dan tabel.
 */
public class ProdukCrudPanel extends JPanel {
    private static final String STATE_DATA = "DATA";
    private static final String STATE_EMPTY = "EMPTY";
    private static final String STATE_LOADING = "LOADING";
    private static final String STATE_ERROR = "ERROR";

    private final MarketplaceService service;
    private final Runnable onDataBerubah;

    private final JTextField txtCari = UiComponents.buatTextField(18);
    private final JComboBox<String> cmbFilterJenis = UiComponents.buatComboBox(new String[]{"Semua Jenis", "FISIK", "DIGITAL"});

    private final CardLayout tableCardLayout = new CardLayout();
    private final JPanel tableStateContainer = new JPanel(tableCardLayout);
    private final DefaultTableModel tableModel;
    private final JTable tabelProduk;
    private List<Produk> daftarTampil = new ArrayList<>();
    private Integer idSedangDiedit = null;

    // Form fields
    private final JLabel lblJudulForm = new JLabel("Tambah Produk Baru");
    private final InlineBanner bannerForm = new InlineBanner();
    private final JComboBox<String> cmbJenis = UiComponents.buatComboBox(new String[]{"FISIK", "DIGITAL"});
    private final JTextField txtKode = UiComponents.buatTextField(16);
    private final JTextField txtNama = UiComponents.buatTextField(16);
    private final JComboBox<String> cmbKategori = UiComponents.buatComboBox(new String[]{
        "Kuliner Lokal", "Kerajinan", "Perlengkapan Kerja", "Produk Digital", "Busana", "Lainnya"
    });
    private final JTextField txtHarga = UiComponents.buatTextField(16);
    private final JTextField txtStok = UiComponents.buatTextField(16);
    private final JTextField txtToko = UiComponents.buatTextField(16);
    private final JTextArea txtDeskripsi = UiComponents.buatTextArea(3, 16);

    // Fields khusus subkelas (ProdukFisik vs ProdukDigital)
    private final JLabel lblSpesifik1 = new JLabel("Berat (gram)");
    private final JTextField txtSpesifik1 = UiComponents.buatTextField(16);
    private final JLabel lblSpesifik2 = new JLabel("Estimasi Kirim (hari)");
    private final JTextField txtSpesifik2 = UiComponents.buatTextField(16);

    private final ActionButton btnSimpan = new ActionButton("Simpan Produk", ButtonVariant.PRIMARY_ACCENT);
    private final ActionButton btnReset = new ActionButton("Batal / Baru", ButtonVariant.SECONDARY);
    private final ActionButton btnHapus = new ActionButton("Hapus Produk", ButtonVariant.DANGER);

    public ProdukCrudPanel(MarketplaceService service, Runnable onDataBerubah) {
        this.service = service;
        this.onDataBerubah = onDataBerubah;

        this.tableModel = new DefaultTableModel(
                new String[]{"Kode", "Nama Produk", "Jenis", "Kategori", "Harga", "Stok", "Spesifikasi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tabelProduk = new JTable(tableModel);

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
                "Kelola Produk (CRUD)",
                "Tambah, perbarui, cari, atau hapus produk fisik maupun digital pada katalog OmaMarketplace.",
                btnMuatUlang
        ), BorderLayout.NORTH);

        JPanel konten = new JPanel(new GridBagLayout());
        konten.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Kiri: Tabel + filter
        gbc.gridx = 0;
        gbc.weightx = 1.65;
        gbc.insets = new Insets(0, 0, 0, 16);
        konten.add(buatPanelTabel(), gbc);

        // Kanan: Form CRUD
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        konten.add(buatPanelForm(), gbc);

        add(konten, BorderLayout.CENTER);
    }

    private JPanel buatPanelTabel() {
        PaperCard card = new PaperCard(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel toolbar = new JPanel(new GridBagLayout());
        toolbar.setOpaque(false);

        JLabel lblCari = new JLabel("Cari:");
        lblCari.setFont(OmaTheme.FONT_LABEL);
        lblCari.setLabelFor(txtCari);

        txtCari.addActionListener(e -> muatDataTabel());
        cmbFilterJenis.addActionListener(e -> muatDataTabel());

        ActionButton btnCari = new ActionButton("Terapkan", ButtonVariant.PRIMARY_FOREST);
        btnCari.setPreferredSize(new Dimension(92, 36));
        btnCari.addActionListener(e -> muatDataTabel());

        ActionButton btnResetCari = new ActionButton("Reset", ButtonVariant.GHOST);
        btnResetCari.setPreferredSize(new Dimension(64, 36));
        btnResetCari.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterJenis.setSelectedIndex(0);
            muatDataTabel();
        });

        GridBagConstraints gt = new GridBagConstraints();
        gt.gridy = 0;
        gt.fill = GridBagConstraints.HORIZONTAL;
        gt.insets = new Insets(0, 0, 0, 6);

        gt.gridx = 0;
        gt.weightx = 0;
        toolbar.add(lblCari, gt);

        gt.gridx = 1;
        gt.weightx = 1.0;
        toolbar.add(txtCari, gt);

        gt.gridx = 2;
        gt.weightx = 0;
        cmbFilterJenis.setPreferredSize(new Dimension(112, 36));
        toolbar.add(cmbFilterJenis, gt);

        gt.gridx = 3;
        toolbar.add(btnCari, gt);

        gt.gridx = 4;
        gt.insets = new Insets(0, 0, 0, 0);
        toolbar.add(btnResetCari, gt);

        UiComponents.gayaTabel(tabelProduk);
        tabelProduk.getColumnModel().getColumn(0).setPreferredWidth(78);
        tabelProduk.getColumnModel().getColumn(1).setPreferredWidth(165);
        tabelProduk.getColumnModel().getColumn(2).setPreferredWidth(62);
        tabelProduk.getColumnModel().getColumn(3).setPreferredWidth(95);
        tabelProduk.getColumnModel().getColumn(4).setPreferredWidth(86);
        tabelProduk.getColumnModel().getColumn(5).setPreferredWidth(44);
        tabelProduk.getColumnModel().getColumn(6).setPreferredWidth(115);
        tabelProduk.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelProduk.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });

        tableStateContainer.setOpaque(false);
        tableStateContainer.add(UiComponents.buatScrollPane(tabelProduk), STATE_DATA);
        tableStateContainer.add(UiComponents.buatStatePanel(
                "Produk Tidak Ditemukan",
                "Tidak ada produk yang cocok dengan filter saat ini. Ubah kata kunci atau tambahkan produk baru.",
                "Reset Pencarian",
                () -> {
                    txtCari.setText("");
                    cmbFilterJenis.setSelectedIndex(0);
                    muatDataTabel();
                }
        ), STATE_EMPTY);
        tableStateContainer.add(UiComponents.buatStatePanel(
                "Memuat Data Produk...",
                "Sedang menyinkronkan katalog produk dari sumber data aktif.",
                null,
                null
        ), STATE_LOADING);
        tableStateContainer.add(UiComponents.buatStatePanel(
                "Gagal Memuat Data Produk",
                "Terjadi kendala saat membaca data produk. Coba muat ulang.",
                "Coba Lagi",
                this::muatUlangDenganLoading
        ), STATE_ERROR);

        card.add(toolbar, BorderLayout.NORTH);
        card.add(tableStateContainer, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelForm() {
        PaperCard card = new PaperCard(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(350, 500));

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
        gbc.insets = new Insets(0, 0, 9, 0);

        int row = 0;
        gbc.gridy = row++;
        form.add(bannerForm, gbc);

        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Jenis Produk (Subclass)", cmbJenis), gbc);

        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Kode Produk (unik, misal OM-KOP03)", txtKode), gbc);

        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Nama Produk", txtNama), gbc);

        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Kategori", cmbKategori), gbc);

        // Baris harga + stok berdampingan
        JPanel barisAngka = new JPanel(new GridBagLayout());
        barisAngka.setOpaque(false);
        GridBagConstraints g2 = new GridBagConstraints();
        g2.fill = GridBagConstraints.HORIZONTAL;
        g2.weightx = 1.0;
        g2.gridy = 0;
        g2.gridx = 0;
        g2.insets = new Insets(0, 0, 0, 8);
        barisAngka.add(UiComponents.buatGrupForm("Harga (Rp)", txtHarga), g2);
        g2.gridx = 1;
        g2.insets = new Insets(0, 0, 0, 0);
        barisAngka.add(UiComponents.buatGrupForm("Stok", txtStok), g2);

        gbc.gridy = row++;
        form.add(barisAngka, gbc);

        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Nama Toko", txtToko), gbc);

        // Baris field spesifik subkelas (ProdukFisik vs ProdukDigital)
        JPanel panelSpesifik = new JPanel(new GridBagLayout());
        panelSpesifik.setOpaque(false);
        GridBagConstraints g3 = new GridBagConstraints();
        g3.fill = GridBagConstraints.HORIZONTAL;
        g3.weightx = 1.0;
        g3.gridy = 0;

        JPanel sp1 = new JPanel(new BorderLayout(0, 5));
        sp1.setOpaque(false);
        lblSpesifik1.setFont(OmaTheme.FONT_LABEL);
        lblSpesifik1.setForeground(OmaTheme.INK);
        lblSpesifik1.setLabelFor(txtSpesifik1);
        sp1.add(lblSpesifik1, BorderLayout.NORTH);
        sp1.add(txtSpesifik1, BorderLayout.CENTER);

        JPanel sp2 = new JPanel(new BorderLayout(0, 5));
        sp2.setOpaque(false);
        lblSpesifik2.setFont(OmaTheme.FONT_LABEL);
        lblSpesifik2.setForeground(OmaTheme.INK);
        lblSpesifik2.setLabelFor(txtSpesifik2);
        sp2.add(lblSpesifik2, BorderLayout.NORTH);
        sp2.add(txtSpesifik2, BorderLayout.CENTER);

        g3.gridx = 0;
        g3.insets = new Insets(0, 0, 0, 8);
        panelSpesifik.add(sp1, g3);
        g3.gridx = 1;
        g3.insets = new Insets(0, 0, 0, 0);
        panelSpesifik.add(sp2, g3);

        gbc.gridy = row++;
        form.add(panelSpesifik, gbc);

        JScrollPane scrollDesc = new JScrollPane(txtDeskripsi);
        scrollDesc.setBorder(null);
        gbc.gridy = row++;
        form.add(UiComponents.buatGrupForm("Deskripsi Singkat", scrollDesc), gbc);

        cmbJenis.addActionListener(e -> perbaruiFieldJenis());
        perbaruiFieldJenis();

        JScrollPane scrollForm = new JScrollPane(form);
        scrollForm.setBorder(null);
        scrollForm.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollForm.getViewport().setBackground(OmaTheme.BG_PAPER);
        scrollForm.getVerticalScrollBar().setUnitIncrement(14);
        card.add(scrollForm, BorderLayout.CENTER);

        // Tombol aksi form: 1 CTA utama penuh di atas, 2 aksi sekunder sejajar di bawah
        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(6, 0, 0, 0));

        btnHapus.setEnabled(false);
        btnHapus.addActionListener(e -> hapusProdukTerpilih());
        btnReset.addActionListener(e -> resetForm());
        btnSimpan.addActionListener(e -> simpanProduk());

        JPanel barisSekunder = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        barisSekunder.setOpaque(false);
        barisSekunder.add(btnReset);
        barisSekunder.add(btnHapus);

        footer.add(btnSimpan, BorderLayout.NORTH);
        footer.add(barisSekunder, BorderLayout.SOUTH);
        card.add(footer, BorderLayout.SOUTH);

        resetForm();
        return card;
    }

    private void perbaruiFieldJenis() {
        String jenis = (String) cmbJenis.getSelectedItem();
        if ("DIGITAL".equals(jenis)) {
            lblSpesifik1.setText("Format / Lisensi");
            lblSpesifik2.setText("Info Pengiriman");
            if (idSedangDiedit == null) {
                txtSpesifik1.setText("PDF / XLSX");
                txtSpesifik2.setText("Tersedia setelah pembayaran");
            }
        } else {
            lblSpesifik1.setText("Berat (gram)");
            lblSpesifik2.setText("Estimasi Kirim (hari)");
            if (idSedangDiedit == null) {
                txtSpesifik1.setText("300");
                txtSpesifik2.setText("2");
            }
        }
    }

    public final void muatUlang() {
        muatDataTabel();
    }

    private void muatUlangDenganLoading() {
        tableCardLayout.show(tableStateContainer, STATE_LOADING);
        Timer t = new Timer(180, e -> muatDataTabel());
        t.setRepeats(false);
        t.start();
    }

    private void muatDataTabel() {
        try {
            daftarTampil = service.cariProduk(
                    txtCari.getText(),
                    "Semua Kategori",
                    (String) cmbFilterJenis.getSelectedItem()
            );

            tableModel.setRowCount(0);
            for (Produk p : daftarTampil) {
                tableModel.addRow(new Object[]{
                    p.getKodeProduk(),
                    p.getNamaProduk(),
                    p.getJenisProduk(),
                    p.getKategori(),
                    OmaTheme.formatRupiah(p.getHarga()),
                    p.getStok(),
                    p.getRingkasanSpesifikasi()
                });
            }

            if (daftarTampil.isEmpty()) {
                tableCardLayout.show(tableStateContainer, STATE_EMPTY);
            } else {
                tableCardLayout.show(tableStateContainer, STATE_DATA);
            }
        } catch (RuntimeException ex) {
            tableCardLayout.show(tableStateContainer, STATE_ERROR);
        }
    }

    private void isiFormDariBarisTerpilih() {
        int row = tabelProduk.getSelectedRow();
        if (row < 0 || row >= daftarTampil.size()) {
            return;
        }
        Produk p = daftarTampil.get(row);
        idSedangDiedit = p.getId();
        lblJudulForm.setText("Ubah Produk: " + p.getKodeProduk());
        bannerForm.sembunyikan();

        cmbJenis.setSelectedItem(p.getJenisProduk());
        txtKode.setText(p.getKodeProduk());
        txtNama.setText(p.getNamaProduk());
        cmbKategori.setSelectedItem(p.getKategori());
        txtHarga.setText(String.valueOf((long) p.getHarga()));
        txtStok.setText(String.valueOf(p.getStok()));
        txtToko.setText(p.getNamaToko());
        txtDeskripsi.setText(p.getDeskripsi());

        if (p instanceof ProdukFisik) {
            ProdukFisik pf = (ProdukFisik) p;
            txtSpesifik1.setText(String.valueOf(pf.getBeratGram()));
            txtSpesifik2.setText(String.valueOf(pf.getEstimasiHariKirim()));
        } else if (p instanceof ProdukDigital) {
            ProdukDigital pd = (ProdukDigital) p;
            txtSpesifik1.setText(pd.getFormatFile());
            txtSpesifik2.setText(pd.getTautanUnduh());
        }

        btnSimpan.setText("Perbarui Produk");
        btnHapus.setEnabled(true);
    }

    private void resetForm() {
        idSedangDiedit = null;
        tabelProduk.clearSelection();
        lblJudulForm.setText("Tambah Produk Baru");
        bannerForm.sembunyikan();
        cmbJenis.setSelectedItem("FISIK");
        txtKode.setText("");
        txtNama.setText("");
        cmbKategori.setSelectedIndex(0);
        txtHarga.setText("");
        txtStok.setText("");

        User aktif = service.getPenggunaAktif();
        if (aktif instanceof Penjual) {
            txtToko.setText(((Penjual) aktif).getNamaToko());
        } else {
            txtToko.setText("OmaMarketplace Official");
        }
        txtDeskripsi.setText("");
        perbaruiFieldJenis();

        btnSimpan.setText("Simpan Produk");
        btnHapus.setEnabled(false);
    }

    private void simpanProduk() {
        bannerForm.sembunyikan();
        try {
            double harga = parseAngkaPositif(txtHarga.getText(), "Harga");
            int stok = parseBulatNonNegatif(txtStok.getText(), "Stok");
            String jenis = (String) cmbJenis.getSelectedItem();
            int id = (idSedangDiedit == null) ? 0 : idSedangDiedit;

            Produk produk;
            if ("DIGITAL".equals(jenis)) {
                produk = new ProdukDigital(
                        id,
                        txtKode.getText(),
                        txtNama.getText(),
                        (String) cmbKategori.getSelectedItem(),
                        harga,
                        stok,
                        txtToko.getText(),
                        txtDeskripsi.getText(),
                        txtSpesifik1.getText(),
                        txtSpesifik2.getText()
                );
            } else {
                int berat = parseBulatPositif(txtSpesifik1.getText(), "Berat (gram)");
                int estimasi = parseBulatPositif(txtSpesifik2.getText(), "Estimasi kirim (hari)");
                produk = new ProdukFisik(
                        id,
                        txtKode.getText(),
                        txtNama.getText(),
                        (String) cmbKategori.getSelectedItem(),
                        harga,
                        stok,
                        txtToko.getText(),
                        txtDeskripsi.getText(),
                        berat,
                        estimasi
                );
            }

            if (idSedangDiedit == null) {
                service.tambahProduk(produk);
                resetForm();
                bannerForm.tampilkanSukses("Produk baru \"" + produk.getNamaProduk() + "\" berhasil ditambahkan.");
            } else {
                service.perbaruiProduk(produk);
                resetForm();
                bannerForm.tampilkanSukses("Perubahan produk \"" + produk.getNamaProduk() + "\" berhasil disimpan.");
            }

            muatDataTabel();
            if (onDataBerubah != null) {
                onDataBerubah.run();
            }
        } catch (RuntimeException ex) {
            bannerForm.tampilkanError(ex.getMessage());
        }
    }

    private void hapusProdukTerpilih() {
        if (idSedangDiedit == null) {
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Hapus produk \"" + txtNama.getText() + "\" dari katalog?",
                "Konfirmasi Hapus Produk",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            service.hapusProduk(idSedangDiedit);
            resetForm();
            bannerForm.tampilkanSukses("Produk berhasil dihapus dari katalog.");
            muatDataTabel();
            if (onDataBerubah != null) {
                onDataBerubah.run();
            }
        }
    }

    private double parseAngkaPositif(String teks, String namaField) {
        try {
            double nilai = Double.parseDouble(teks.trim().replace(".", "").replace(",", ""));
            if (nilai <= 0) {
                throw new IllegalArgumentException(namaField + " harus lebih dari 0.");
            }
            return nilai;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(namaField + " harus berupa angka valid.");
        }
    }

    private int parseBulatPositif(String teks, String namaField) {
        try {
            int nilai = Integer.parseInt(teks.trim());
            if (nilai <= 0) {
                throw new IllegalArgumentException(namaField + " harus lebih dari 0.");
            }
            return nilai;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(namaField + " harus berupa bilangan bulat.");
        }
    }

    private int parseBulatNonNegatif(String teks, String namaField) {
        try {
            int nilai = Integer.parseInt(teks.trim());
            if (nilai < 0) {
                throw new IllegalArgumentException(namaField + " tidak boleh negatif.");
            }
            return nilai;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(namaField + " harus berupa bilangan bulat.");
        }
    }
}
