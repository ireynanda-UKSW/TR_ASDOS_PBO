package marketplace.ui.panel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import marketplace.model.ItemKeranjang;
import marketplace.model.Produk;
import marketplace.service.MarketplaceService;
import marketplace.ui.dialog.CheckoutDialog;
import marketplace.ui.theme.OmaTheme;
import marketplace.ui.theme.UiComponents;
import marketplace.ui.theme.UiComponents.ActionButton;
import marketplace.ui.theme.UiComponents.ButtonVariant;
import marketplace.ui.theme.UiComponents.InlineBanner;
import marketplace.ui.theme.UiComponents.PaperCard;

/**
 * Halaman Katalog Belanja dan Keranjang aktif OmaMarketplace.
 * Menggabungkan pencarian (overloading MarketplaceService), kartu produk fisik & digital,
 * serta panel keranjang di sisi kanan yang terhubung ke CheckoutDialog (QRIS/Transfer/COD).
 */
public class KatalogPanel extends JPanel {
    private static final String STATE_DATA = "DATA";
    private static final String STATE_EMPTY = "EMPTY";
    private static final String STATE_LOADING = "LOADING";
    private static final String STATE_ERROR = "ERROR";

    private final MarketplaceService service;
    private final Runnable onDataBerubah;

    private final JTextField txtCari = UiComponents.buatTextField(18);
    private final JComboBox<String> cmbKategori = UiComponents.buatComboBox(new String[]{"Semua Kategori"});
    private final JComboBox<String> cmbJenis = UiComponents.buatComboBox(new String[]{"Semua Jenis", "FISIK", "DIGITAL"});

    private final CardLayout katalogCardLayout = new CardLayout();
    private final JPanel katalogStatePanel = new JPanel(katalogCardLayout);
    private final JPanel gridProduk = new JPanel();
    private final InlineBanner bannerKatalog = new InlineBanner();

    // Panel keranjang kanan
    private final JLabel lblJudulKeranjang = new JLabel("Keranjang Belanja (0)");
    private final JPanel panelItemKeranjang = new UiComponents.ScrollableTrackPanel(null);
    private final JLabel lblSubtotal = new JLabel("Rp 0");
    private final JLabel lblOngkir = new JLabel("Rp 0");
    private final JLabel lblEstimasiTotal = new JLabel("Rp 0");
    private final ActionButton btnCheckout = new ActionButton("Lanjut ke Pembayaran", ButtonVariant.PRIMARY_ACCENT);
    private final ActionButton btnKosongkan = new ActionButton("Kosongkan", ButtonVariant.GHOST);

    public KatalogPanel(MarketplaceService service, Runnable onDataBerubah) {
        this.service = service;
        this.onDataBerubah = onDataBerubah;

        setLayout(new BorderLayout(0, 18));
        setBackground(OmaTheme.BG_CANVAS);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        initUi();
        muatUlang();
    }

    private void initUi() {
        ActionButton btnMuatUlang = new ActionButton("Segarkan Katalog", ButtonVariant.SECONDARY);
        btnMuatUlang.addActionListener(e -> muatKatalogDenganLoading());

        add(UiComponents.buatHeaderHalaman(
                "Katalog & Belanja",
                "Pilih produk fisik maupun digital, atur jumlah di keranjang, lalu bayar melalui QRIS, Transfer Bank, atau COD.",
                btnMuatUlang
        ), BorderLayout.NORTH);

        JPanel utama = new JPanel(new BorderLayout(18, 0));
        utama.setOpaque(false);

        utama.add(buatAreaKatalogKiri(), BorderLayout.CENTER);
        utama.add(buatPanelKeranjangKanan(), BorderLayout.EAST);

        add(utama, BorderLayout.CENTER);
    }

    private JPanel buatAreaKatalogKiri() {
        JPanel kiri = new JPanel(new BorderLayout(0, 12));
        kiri.setOpaque(false);

        PaperCard barFilter = new PaperCard(new BorderLayout(0, 8));
        barFilter.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel barisKontrol = new JPanel(new java.awt.GridBagLayout());
        barisKontrol.setOpaque(false);

        JLabel lblCari = new JLabel("Cari:");
        lblCari.setFont(OmaTheme.FONT_LABEL);
        lblCari.setLabelFor(txtCari);

        txtCari.addActionListener(e -> renderGridProduk());
        cmbKategori.addActionListener(e -> renderGridProduk());
        cmbJenis.addActionListener(e -> renderGridProduk());

        ActionButton btnTerapkan = new ActionButton("Cari", ButtonVariant.PRIMARY_FOREST);
        btnTerapkan.setPreferredSize(new Dimension(68, 36));
        btnTerapkan.addActionListener(e -> renderGridProduk());

        ActionButton btnReset = new ActionButton("Reset", ButtonVariant.GHOST);
        btnReset.setPreferredSize(new Dimension(66, 36));
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            cmbKategori.setSelectedIndex(0);
            cmbJenis.setSelectedIndex(0);
            renderGridProduk();
        });

        java.awt.GridBagConstraints gf = new java.awt.GridBagConstraints();
        gf.gridy = 0;
        gf.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gf.insets = new java.awt.Insets(0, 0, 0, 6);

        gf.gridx = 0;
        gf.weightx = 0;
        barisKontrol.add(lblCari, gf);

        gf.gridx = 1;
        gf.weightx = 1.0;
        barisKontrol.add(txtCari, gf);

        gf.gridx = 2;
        gf.weightx = 0;
        cmbKategori.setPreferredSize(new Dimension(132, 36));
        barisKontrol.add(cmbKategori, gf);

        gf.gridx = 3;
        cmbJenis.setPreferredSize(new Dimension(108, 36));
        barisKontrol.add(cmbJenis, gf);

        gf.gridx = 4;
        barisKontrol.add(btnTerapkan, gf);

        gf.gridx = 5;
        gf.insets = new java.awt.Insets(0, 0, 0, 0);
        barisKontrol.add(btnReset, gf);

        barFilter.add(barisKontrol, BorderLayout.CENTER);
        barFilter.add(bannerKatalog, BorderLayout.SOUTH);

        kiri.add(barFilter, BorderLayout.NORTH);

        gridProduk.setOpaque(false);
        gridProduk.setLayout(new GridLayout(0, 2, 12, 12));

        JPanel pembungkusGrid = new UiComponents.ScrollableTrackPanel(new BorderLayout());
        pembungkusGrid.setBackground(OmaTheme.BG_CANVAS);
        pembungkusGrid.setBorder(new EmptyBorder(0, 0, 4, 6));
        pembungkusGrid.add(gridProduk, BorderLayout.NORTH);

        JScrollPane scrollGrid = new JScrollPane(pembungkusGrid);
        scrollGrid.setBorder(null);
        scrollGrid.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollGrid.getViewport().setBackground(OmaTheme.BG_CANVAS);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(18);

        katalogStatePanel.setOpaque(false);
        katalogStatePanel.add(scrollGrid, STATE_DATA);
        katalogStatePanel.add(UiComponents.buatStatePanel(
                "Tidak Ada Produk yang Cocok",
                "Ubah kata kunci pencarian atau pilih kategori lain untuk melihat produk yang tersedia.",
                "Tampilkan Semua Produk",
                () -> {
                    txtCari.setText("");
                    cmbKategori.setSelectedIndex(0);
                    cmbJenis.setSelectedIndex(0);
                    renderGridProduk();
                }
        ), STATE_EMPTY);
        katalogStatePanel.add(UiComponents.buatStatePanel(
                "Memuat Katalog Produk...",
                "Sedang menyegarkan daftar produk dan stok terbaru.",
                null,
                null
        ), STATE_LOADING);
        katalogStatePanel.add(UiComponents.buatStatePanel(
                "Gagal Memuat Katalog",
                "Terjadi kendala saat mengambil daftar produk.",
                "Coba Lagi",
                this::muatKatalogDenganLoading
        ), STATE_ERROR);

        kiri.add(katalogStatePanel, BorderLayout.CENTER);
        return kiri;
    }

    private JPanel buatPanelKeranjangKanan() {
        PaperCard card = new PaperCard(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(330, 500));

        JPanel headerKeranjang = new JPanel(new BorderLayout(8, 0));
        headerKeranjang.setOpaque(false);
        lblJudulKeranjang.setFont(OmaTheme.FONT_SECTION);
        lblJudulKeranjang.setForeground(OmaTheme.INK);
        btnKosongkan.addActionListener(e -> {
            service.kosongkanKeranjang();
            renderKeranjang();
            if (onDataBerubah != null) {
                onDataBerubah.run();
            }
        });
        headerKeranjang.add(lblJudulKeranjang, BorderLayout.WEST);
        headerKeranjang.add(btnKosongkan, BorderLayout.EAST);

        panelItemKeranjang.setOpaque(false);
        panelItemKeranjang.setLayout(new BoxLayout(panelItemKeranjang, BoxLayout.Y_AXIS));

        JScrollPane scrollKeranjang = new JScrollPane(panelItemKeranjang);
        scrollKeranjang.setBorder(null);
        scrollKeranjang.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollKeranjang.getViewport().setBackground(OmaTheme.BG_PAPER);
        scrollKeranjang.getVerticalScrollBar().setUnitIncrement(14);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, OmaTheme.BORDER),
                new EmptyBorder(12, 0, 0, 0)
        ));

        footer.add(buatBarisRingkasan("Subtotal Produk", lblSubtotal, false));
        footer.add(buatBarisRingkasan("Estimasi Ongkir", lblOngkir, false));
        footer.add(Box.createVerticalStrut(4));
        footer.add(buatBarisRingkasan("Estimasi Total", lblEstimasiTotal, true));
        footer.add(Box.createVerticalStrut(12));

        btnCheckout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCheckout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnCheckout.addActionListener(e -> bukaCheckout());
        footer.add(btnCheckout);

        card.add(headerKeranjang, BorderLayout.NORTH);
        card.add(scrollKeranjang, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buatBarisRingkasan(String label, JLabel nilai, boolean tebal) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel l = new JLabel(label);
        l.setFont(tebal ? OmaTheme.FONT_BODY_BOLD : OmaTheme.FONT_SMALL);
        l.setForeground(tebal ? OmaTheme.INK : OmaTheme.MUTED);

        nilai.setFont(tebal ? OmaTheme.FONT_SECTION : OmaTheme.FONT_BODY_BOLD);
        nilai.setForeground(tebal ? OmaTheme.FOREST : OmaTheme.INK);

        p.add(l, BorderLayout.WEST);
        p.add(nilai, BorderLayout.EAST);
        return p;
    }

    public final void muatUlang() {
        isiOpsiKategori();
        renderGridProduk();
        renderKeranjang();
    }

    private void muatKatalogDenganLoading() {
        katalogCardLayout.show(katalogStatePanel, STATE_LOADING);
        Timer t = new Timer(180, e -> muatUlang());
        t.setRepeats(false);
        t.start();
    }

    private void isiOpsiKategori() {
        Object terpilih = cmbKategori.getSelectedItem();
        cmbKategori.removeAllItems();
        cmbKategori.addItem("Semua Kategori");
        for (String kat : service.ambilDaftarKategori()) {
            cmbKategori.addItem(kat);
        }
        if (terpilih != null) {
            cmbKategori.setSelectedItem(terpilih);
        }
    }

    private void renderGridProduk() {
        try {
            String kategori = (String) cmbKategori.getSelectedItem();
            String jenis = (String) cmbJenis.getSelectedItem();
            List<Produk> daftar = service.cariProduk(txtCari.getText(), kategori, jenis);

            gridProduk.removeAll();
            if (daftar.isEmpty()) {
                katalogCardLayout.show(katalogStatePanel, STATE_EMPTY);
                return;
            }

            for (Produk p : daftar) {
                gridProduk.add(buatKartuProduk(p));
            }
            katalogCardLayout.show(katalogStatePanel, STATE_DATA);
            gridProduk.revalidate();
            gridProduk.repaint();
        } catch (RuntimeException ex) {
            katalogCardLayout.show(katalogStatePanel, STATE_ERROR);
        }
    }

    private PaperCard buatKartuProduk(Produk p) {
        PaperCard card = new PaperCard(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(15, 16, 15, 16));

        // Baris tag jenis & kode produk
        JPanel barisAtas = new JPanel(new BorderLayout(8, 0));
        barisAtas.setOpaque(false);

        boolean digital = "DIGITAL".equalsIgnoreCase(p.getJenisProduk());
        JLabel tagJenis = digital
                ? UiComponents.buatTagStatus("DIGITAL", OmaTheme.INFO_BG, OmaTheme.INFO_FG, OmaTheme.INFO_BORDER)
                : UiComponents.buatTagStatus("FISIK", OmaTheme.FOREST_SOFT, OmaTheme.FOREST, OmaTheme.SUCCESS_BORDER);

        JLabel lblKode = new JLabel(p.getKodeProduk() + " | " + p.getKategori());
        lblKode.setFont(OmaTheme.FONT_SMALL);
        lblKode.setForeground(OmaTheme.MUTED);

        barisAtas.add(tagJenis, BorderLayout.WEST);
        barisAtas.add(lblKode, BorderLayout.EAST);

        // Konten tengah: nama, toko, deskripsi, spesifikasi polimorfik
        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));

        JLabel lblNama = new JLabel("<html><body style='width:195px;'>" + p.getNamaProduk() + "</body></html>");
        lblNama.setFont(OmaTheme.FONT_BODY_BOLD.deriveFont(14f));
        lblNama.setForeground(OmaTheme.INK);
        lblNama.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblToko = new JLabel("<html><body style='width:195px;'>"
                + p.getNamaToko() + " | " + p.getRingkasanSpesifikasi() + "</body></html>");
        lblToko.setFont(OmaTheme.FONT_SMALL);
        lblToko.setForeground(OmaTheme.MUTED);
        lblToko.setAlignmentX(Component.LEFT_ALIGNMENT);

        String desc = p.getDeskripsi().isEmpty() ? p.getInfoPengiriman() : p.getDeskripsi();
        JLabel lblDesc = new JLabel("<html><body style='width:195px;'>" + desc + "</body></html>");
        lblDesc.setFont(OmaTheme.FONT_SMALL);
        lblDesc.setForeground(OmaTheme.MUTED);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        tengah.add(lblNama);
        tengah.add(Box.createVerticalStrut(4));
        tengah.add(lblToko);
        tengah.add(Box.createVerticalStrut(6));
        tengah.add(lblDesc);

        // Bawah: harga, stok, tombol tambah
        JPanel bawah = new JPanel(new BorderLayout(8, 0));
        bawah.setOpaque(false);
        bawah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, OmaTheme.BG_SUBTLE),
                new EmptyBorder(10, 0, 0, 0)
        ));

        JPanel hargaStok = new JPanel();
        hargaStok.setOpaque(false);
        hargaStok.setLayout(new BoxLayout(hargaStok, BoxLayout.Y_AXIS));

        JLabel lblHarga = new JLabel(OmaTheme.formatRupiah(p.getHarga()));
        lblHarga.setFont(OmaTheme.FONT_SECTION);
        lblHarga.setForeground(OmaTheme.FOREST);

        JLabel lblStok = new JLabel(p.getStok() > 0 ? "Stok tersedia: " + p.getStok() : "Stok habis");
        lblStok.setFont(OmaTheme.FONT_SMALL);
        lblStok.setForeground(p.getStok() == 0
                ? OmaTheme.DANGER_FG
                : (p.getStok() <= 5 ? OmaTheme.WARNING_FG : OmaTheme.MUTED));

        hargaStok.add(lblHarga);
        hargaStok.add(lblStok);

        ActionButton btnTambah = new ActionButton(
                p.getStok() > 0 ? "Tambah" : "Habis",
                ButtonVariant.PRIMARY_FOREST
        );
        btnTambah.setEnabled(p.getStok() > 0);
        btnTambah.addActionListener(e -> {
            try {
                service.tambahKeKeranjang(p, 1);
                bannerKatalog.tampilkanSukses("\"" + p.getNamaProduk() + "\" ditambahkan ke keranjang.");
                renderKeranjang();
                if (onDataBerubah != null) {
                    onDataBerubah.run();
                }
            } catch (RuntimeException ex) {
                bannerKatalog.tampilkanError(ex.getMessage());
            }
        });

        bawah.add(hargaStok, BorderLayout.CENTER);
        bawah.add(btnTambah, BorderLayout.EAST);

        card.add(barisAtas, BorderLayout.NORTH);
        card.add(tengah, BorderLayout.CENTER);
        card.add(bawah, BorderLayout.SOUTH);
        return card;
    }

    private void renderKeranjang() {
        List<ItemKeranjang> items = service.ambilKeranjang();
        lblJudulKeranjang.setText("Keranjang (" + service.hitungTotalUnitKeranjang() + ")");
        panelItemKeranjang.removeAll();

        if (items.isEmpty()) {
            JPanel kosong = new JPanel();
            kosong.setOpaque(false);
            kosong.setLayout(new BoxLayout(kosong, BoxLayout.Y_AXIS));
            kosong.setBorder(new EmptyBorder(28, 10, 28, 10));

            JLabel l1 = new JLabel("Keranjang masih kosong");
            l1.setFont(OmaTheme.FONT_BODY_BOLD);
            l1.setForeground(OmaTheme.INK);
            l1.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel l2 = new JLabel("<html><div style='text-align:center; width:240px;'>"
                    + "Klik tombol Tambah pada produk di katalog untuk mulai menyusun pesanan."
                    + "</div></html>");
            l2.setFont(OmaTheme.FONT_SMALL);
            l2.setForeground(OmaTheme.MUTED);
            l2.setAlignmentX(Component.CENTER_ALIGNMENT);

            kosong.add(l1);
            kosong.add(Box.createVerticalStrut(6));
            kosong.add(l2);
            panelItemKeranjang.add(kosong);
        } else {
            for (ItemKeranjang item : items) {
                panelItemKeranjang.add(buatBarisItemKeranjang(item));
            }
            panelItemKeranjang.add(Box.createVerticalGlue());
        }

        double subtotal = service.hitungSubtotalKeranjang();
        double ongkir = service.hitungOngkirKeranjang();
        lblSubtotal.setText(OmaTheme.formatRupiah(subtotal));
        lblOngkir.setText(OmaTheme.formatRupiah(ongkir));
        lblEstimasiTotal.setText(OmaTheme.formatRupiah(subtotal + ongkir));

        boolean adaItem = !items.isEmpty();
        btnCheckout.setEnabled(adaItem);
        btnKosongkan.setEnabled(adaItem);

        panelItemKeranjang.revalidate();
        panelItemKeranjang.repaint();
    }

    private JPanel buatBarisItemKeranjang(ItemKeranjang item) {
        JPanel baris = new JPanel(new BorderLayout(0, 6));
        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        baris.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, OmaTheme.BG_SUBTLE),
                new EmptyBorder(8, 0, 10, 0)
        ));

        JLabel lblNama = new JLabel("<html><b>" + item.getProduk().getNamaProduk() + "</b><br>"
                + OmaTheme.formatRupiah(item.getProduk().getHarga())
                + " | Ongkir: " + OmaTheme.formatRupiah(item.getBiayaTambahan()) + "</html>");
        lblNama.setFont(OmaTheme.FONT_SMALL);
        lblNama.setForeground(OmaTheme.INK);

        JPanel kontrol = new JPanel(new BorderLayout(8, 0));
        kontrol.setOpaque(false);

        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        qtyPanel.setOpaque(false);

        ActionButton btnKurang = new ActionButton("-", ButtonVariant.SECONDARY);
        btnKurang.setPreferredSize(new Dimension(34, 30));
        btnKurang.addActionListener(e -> {
            service.ubahJumlahKeranjang(item.getProduk().getId(), item.getJumlah() - 1);
            renderKeranjang();
            if (onDataBerubah != null) {
                onDataBerubah.run();
            }
        });

        JLabel lblQty = new JLabel(String.valueOf(item.getJumlah()));
        lblQty.setFont(OmaTheme.FONT_BODY_BOLD);
        lblQty.setBorder(new EmptyBorder(0, 6, 0, 6));

        ActionButton btnTambah = new ActionButton("+", ButtonVariant.SECONDARY);
        btnTambah.setPreferredSize(new Dimension(34, 30));
        btnTambah.addActionListener(e -> {
            try {
                service.ubahJumlahKeranjang(item.getProduk().getId(), item.getJumlah() + 1);
                bannerKatalog.sembunyikan();
                renderKeranjang();
                if (onDataBerubah != null) {
                    onDataBerubah.run();
                }
            } catch (RuntimeException ex) {
                bannerKatalog.tampilkanError(ex.getMessage());
            }
        });

        ActionButton btnHapus = new ActionButton("Hapus", ButtonVariant.GHOST);
        btnHapus.setPreferredSize(new Dimension(64, 30));
        btnHapus.addActionListener(e -> {
            service.hapusDariKeranjang(item.getProduk().getId());
            renderKeranjang();
            if (onDataBerubah != null) {
                onDataBerubah.run();
            }
        });

        qtyPanel.add(btnKurang);
        qtyPanel.add(lblQty);
        qtyPanel.add(btnTambah);
        qtyPanel.add(btnHapus);

        JLabel lblSubItem = new JLabel(OmaTheme.formatRupiah(item.getSubtotal()));
        lblSubItem.setFont(OmaTheme.FONT_BODY_BOLD);
        lblSubItem.setForeground(OmaTheme.FOREST);

        kontrol.add(qtyPanel, BorderLayout.WEST);
        kontrol.add(lblSubItem, BorderLayout.EAST);

        baris.add(lblNama, BorderLayout.NORTH);
        baris.add(kontrol, BorderLayout.SOUTH);
        return baris;
    }

    private void bukaCheckout() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        CheckoutDialog dialog = new CheckoutDialog(owner, service, trx -> {
            bannerKatalog.tampilkanSukses("Pesanan " + trx.getKodeTransaksi() + " berhasil dicatat (" + trx.getStatus() + ").");
            muatUlang();
            if (onDataBerubah != null) {
                onDataBerubah.run();
            }
        });
        dialog.setVisible(true);
    }
}
