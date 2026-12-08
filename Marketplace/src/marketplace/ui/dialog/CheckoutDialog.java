package marketplace.ui.dialog;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.Random;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import marketplace.model.DetailTransaksi;
import marketplace.model.ItemKeranjang;
import marketplace.model.MetodePembayaran;
import marketplace.model.PembayaranCOD;
import marketplace.model.PembayaranQRIS;
import marketplace.model.PembayaranTransferBank;
import marketplace.model.Pembeli;
import marketplace.model.Transaksi;
import marketplace.model.User;
import marketplace.service.MarketplaceService;
import marketplace.ui.theme.OmaTheme;
import marketplace.ui.theme.UiComponents;
import marketplace.ui.theme.UiComponents.ActionButton;
import marketplace.ui.theme.UiComponents.ButtonVariant;
import marketplace.ui.theme.UiComponents.InlineBanner;
import marketplace.ui.theme.UiComponents.PaperCard;

/**
 * Dialog checkout polimorfik dengan pilihan QRIS (dilengkapi pratinjau kode QR Java2D),
 * Transfer Bank (Virtual Account), dan Bayar di Tempat (COD), diakhiri tampilan struk transaksi.
 */
public class CheckoutDialog extends JDialog {
    private static final String STEP_FORM = "FORM";
    private static final String STEP_STRUK = "STRUK";

    private final MarketplaceService service;
    private final Consumer<Transaksi> onTransaksiSelesai;
    private final String kodePratinjau;

    private final CardLayout stepLayout = new CardLayout();
    private final JPanel stepContainer = new JPanel(stepLayout);

    private final JComboBox<MetodePembayaran> cmbMetode;
    private final JTextField txtAlamat = UiComponents.buatTextField(24);
    private final JTextArea txtCatatan = UiComponents.buatTextArea(2, 24);
    private final InlineBanner banner = new InlineBanner();

    private final JLabel lblSubtotal = new JLabel();
    private final JLabel lblOngkir = new JLabel();
    private final JLabel lblBiayaLayanan = new JLabel();
    private final JLabel lblTotalBayar = new JLabel();
    private final JTextArea txtInstruksi = new JTextArea(4, 24);
    private final QrPreviewPanel qrPreviewPanel;

    private final JPanel panelStrukKonten = new JPanel();

    public CheckoutDialog(Frame owner, MarketplaceService service, Consumer<Transaksi> onTransaksiSelesai) {
        super(owner, "Checkout & Pembayaran OmaMarketplace", true);
        this.service = service;
        this.onTransaksiSelesai = onTransaksiSelesai;
        this.kodePratinjau = service.buatKodeTransaksiBaru();

        MetodePembayaran[] daftarMetode = new MetodePembayaran[]{
            new PembayaranQRIS(),
            new PembayaranTransferBank("BCA"),
            new PembayaranTransferBank("Mandiri"),
            new PembayaranCOD()
        };
        this.cmbMetode = UiComponents.buatComboBox(daftarMetode);
        this.qrPreviewPanel = new QrPreviewPanel(kodePratinjau);

        User aktif = service.getPenggunaAktif();
        if (aktif instanceof Pembeli) {
            txtAlamat.setText(((Pembeli) aktif).getAlamatPengiriman());
        } else {
            txtAlamat.setText("Jl. Diponegoro No. 52, Salatiga");
        }

        initUi();
        UiComponents.pasangShortcutEscape(this);
        perbaruiRingkasanPembayaran();

        setSize(760, 590);
        setMinimumSize(new Dimension(700, 540));
        setLocationRelativeTo(owner);
    }

    private void initUi() {
        stepContainer.setBackground(OmaTheme.BG_CANVAS);
        stepContainer.add(buatStepFormCheckout(), STEP_FORM);
        stepContainer.add(buatStepStruk(), STEP_STRUK);
        setContentPane(stepContainer);
    }

    private JPanel buatStepFormCheckout() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(OmaTheme.BG_CANVAS);
        root.setBorder(new EmptyBorder(20, 24, 18, 24));

        root.add(UiComponents.buatHeaderHalaman(
                "Konfirmasi Pembayaran",
                "Pilih metode pembayaran (QRIS, Transfer Bank, atau COD) dan periksa rincian biaya.",
                null
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Kiri: Alamat, metode, rincian biaya
        PaperCard kartuKiri = new PaperCard(new GridBagLayout());
        kartuKiri.setBorder(new EmptyBorder(16, 18, 16, 18));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 10, 0);

        int r = 0;
        g.gridy = r++;
        kartuKiri.add(banner, g);

        g.gridy = r++;
        kartuKiri.add(UiComponents.buatGrupForm("Metode Pembayaran (Polimorfik)", cmbMetode), g);

        boolean adaFisik = service.ambilKeranjang().stream()
                .anyMatch(item -> "FISIK".equalsIgnoreCase(item.getProduk().getJenisProduk()));
        if (!adaFisik) {
            txtAlamat.setText("Pengiriman instan ke akun (khusus produk digital)");
            txtAlamat.setEnabled(false);
        }

        g.gridy = r++;
        kartuKiri.add(UiComponents.buatGrupForm("Alamat Pengiriman", txtAlamat), g);

        JScrollPane scrollCatatan = new JScrollPane(txtCatatan);
        scrollCatatan.setBorder(null);
        g.gridy = r++;
        kartuKiri.add(UiComponents.buatGrupForm("Catatan Pesanan (opsional)", scrollCatatan), g);

        // Ringkasan nominal
        JPanel panelRingkasan = new JPanel();
        panelRingkasan.setOpaque(false);
        panelRingkasan.setLayout(new BoxLayout(panelRingkasan, BoxLayout.Y_AXIS));
        panelRingkasan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, OmaTheme.BORDER),
                new EmptyBorder(12, 0, 0, 0)
        ));

        panelRingkasan.add(buatBarisBiaya("Subtotal (" + service.hitungTotalUnitKeranjang() + " unit)", lblSubtotal, false));
        panelRingkasan.add(buatBarisBiaya("Ongkos Kirim (Produk Fisik)", lblOngkir, false));
        panelRingkasan.add(buatBarisBiaya("Biaya Layanan Metode Bayar", lblBiayaLayanan, false));
        panelRingkasan.add(Box.createVerticalStrut(6));
        panelRingkasan.add(buatBarisBiaya("Total Dibayar", lblTotalBayar, true));

        g.gridy = r++;
        g.insets = new Insets(4, 0, 0, 0);
        kartuKiri.add(panelRingkasan, g);

        gbc.gridx = 0;
        gbc.weightx = 1.2;
        gbc.insets = new Insets(0, 0, 0, 14);
        body.add(kartuKiri, gbc);

        // Kanan: Pratinjau QRIS / Instruksi pembayaran
        PaperCard kartuKanan = new PaperCard(new BorderLayout(0, 10));
        kartuKanan.setBorder(new EmptyBorder(16, 18, 16, 18));
        kartuKanan.setPreferredSize(new Dimension(285, 360));

        JLabel lblJudulPanel = new JLabel("Panduan Pembayaran");
        lblJudulPanel.setFont(OmaTheme.FONT_SECTION);
        lblJudulPanel.setForeground(OmaTheme.INK);
        kartuKanan.add(lblJudulPanel, BorderLayout.NORTH);

        JPanel isiKanan = new JPanel();
        isiKanan.setOpaque(false);
        isiKanan.setLayout(new BoxLayout(isiKanan, BoxLayout.Y_AXIS));

        qrPreviewPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        isiKanan.add(qrPreviewPanel);
        isiKanan.add(Box.createVerticalStrut(10));

        txtInstruksi.setEditable(false);
        txtInstruksi.setLineWrap(true);
        txtInstruksi.setWrapStyleWord(true);
        txtInstruksi.setFont(OmaTheme.FONT_SMALL);
        txtInstruksi.setForeground(OmaTheme.INK);
        txtInstruksi.setBackground(OmaTheme.BG_SUBTLE);
        txtInstruksi.setBorder(new EmptyBorder(10, 12, 10, 12));
        txtInstruksi.setAlignmentX(Component.CENTER_ALIGNMENT);
        isiKanan.add(txtInstruksi);

        kartuKanan.add(isiKanan, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 0.85;
        gbc.insets = new Insets(0, 0, 0, 0);
        body.add(kartuKanan, gbc);

        cmbMetode.addActionListener(e -> perbaruiRingkasanPembayaran());
        root.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        ActionButton btnBatal = new ActionButton("Batal", ButtonVariant.SECONDARY);
        btnBatal.addActionListener(e -> dispose());

        ActionButton btnBayar = new ActionButton("Konfirmasi & Bayar Sekarang", ButtonVariant.PRIMARY_ACCENT);
        btnBayar.addActionListener(e -> eksekusiCheckout());
        getRootPane().setDefaultButton(btnBayar);

        footer.add(btnBatal);
        footer.add(btnBayar);
        root.add(footer, BorderLayout.SOUTH);

        return root;
    }

    private JPanel buatStepStruk() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(OmaTheme.BG_CANVAS);
        root.setBorder(new EmptyBorder(20, 24, 18, 24));

        root.add(UiComponents.buatHeaderHalaman(
                "Transaksi Berhasil Dicatat",
                "Ringkasan struk pesanan tersimpan di Riwayat Transaksi dan stok produk telah diperbarui.",
                null
        ), BorderLayout.NORTH);

        PaperCard kartuStruk = new PaperCard(new BorderLayout());
        kartuStruk.setBorder(new EmptyBorder(18, 22, 18, 22));

        panelStrukKonten.setOpaque(false);
        panelStrukKonten.setLayout(new BoxLayout(panelStrukKonten, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(panelStrukKonten);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(OmaTheme.BG_PAPER);
        kartuStruk.add(scroll, BorderLayout.CENTER);
        root.add(kartuStruk, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        ActionButton btnSelesai = new ActionButton("Selesai & Kembali ke Katalog", ButtonVariant.PRIMARY_FOREST);
        btnSelesai.addActionListener(e -> dispose());
        footer.add(btnSelesai);
        root.add(footer, BorderLayout.SOUTH);

        return root;
    }

    private JPanel buatBarisBiaya(String label, JLabel nilai, boolean tebal) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        p.setBorder(new EmptyBorder(2, 0, 2, 0));

        JLabel l = new JLabel(label);
        l.setFont(tebal ? OmaTheme.FONT_BODY_BOLD : OmaTheme.FONT_SMALL);
        l.setForeground(tebal ? OmaTheme.INK : OmaTheme.MUTED);

        nilai.setFont(tebal ? OmaTheme.FONT_SECTION : OmaTheme.FONT_BODY_BOLD);
        nilai.setForeground(tebal ? OmaTheme.FOREST : OmaTheme.INK);

        p.add(l, BorderLayout.WEST);
        p.add(nilai, BorderLayout.EAST);
        return p;
    }

    private void perbaruiRingkasanPembayaran() {
        MetodePembayaran metode = (MetodePembayaran) cmbMetode.getSelectedItem();
        if (metode == null) {
            return;
        }
        double subtotal = service.hitungSubtotalKeranjang();
        double ongkir = service.hitungOngkirKeranjang();
        double biayaLayanan = metode.hitungBiayaLayanan(subtotal);
        double total = subtotal + ongkir + biayaLayanan;

        lblSubtotal.setText(OmaTheme.formatRupiah(subtotal));
        lblOngkir.setText(OmaTheme.formatRupiah(ongkir));
        lblBiayaLayanan.setText(OmaTheme.formatRupiah(biayaLayanan));
        lblTotalBayar.setText(OmaTheme.formatRupiah(total));

        txtInstruksi.setText(metode.getInstruksiPembayaran(total, kodePratinjau));
        qrPreviewPanel.setVisible("QRIS".equalsIgnoreCase(metode.getKodeMetode()));
        revalidate();
        repaint();
    }

    private void eksekusiCheckout() {
        banner.sembunyikan();
        try {
            MetodePembayaran metode = (MetodePembayaran) cmbMetode.getSelectedItem();
            Transaksi trx = service.prosesCheckout(metode, txtAlamat.getText(), txtCatatan.getText());
            isiStruk(trx);
            stepLayout.show(stepContainer, STEP_STRUK);
            if (onTransaksiSelesai != null) {
                onTransaksiSelesai.accept(trx);
            }
        } catch (RuntimeException ex) {
            banner.tampilkanError(ex.getMessage());
        }
    }

    private void isiStruk(Transaksi trx) {
        panelStrukKonten.removeAll();

        JPanel barisAtas = new JPanel(new BorderLayout(10, 0));
        barisAtas.setOpaque(false);
        barisAtas.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisAtas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JLabel lblKode = new JLabel("Kode Transaksi: " + trx.getKodeTransaksi());
        lblKode.setFont(OmaTheme.FONT_MONO_CODE.deriveFont(14f));
        lblKode.setForeground(OmaTheme.FOREST);
        barisAtas.add(lblKode, BorderLayout.WEST);
        barisAtas.add(UiComponents.buatTagStatusTransaksi(trx.getStatus()), BorderLayout.EAST);

        panelStrukKonten.add(barisAtas);
        panelStrukKonten.add(Box.createVerticalStrut(10));
        panelStrukKonten.add(buatBarisStruk("Tanggal", OmaTheme.formatTanggal(trx.getTanggalTransaksi()), false));
        panelStrukKonten.add(buatBarisStruk("Pembeli", trx.getNamaPembeli(), false));
        panelStrukKonten.add(buatBarisStruk("Metode Pembayaran", trx.getMetodePembayaran(), false));
        panelStrukKonten.add(buatBarisStruk("Tujuan Pengiriman", trx.getAlamatTujuan(), false));

        panelStrukKonten.add(Box.createVerticalStrut(12));
        JLabel lblDaftar = new JLabel("Rincian Produk:");
        lblDaftar.setFont(OmaTheme.FONT_LABEL);
        lblDaftar.setForeground(OmaTheme.INK);
        lblDaftar.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelStrukKonten.add(lblDaftar);
        panelStrukKonten.add(Box.createVerticalStrut(6));

        for (DetailTransaksi d : trx.getDaftarItem()) {
            panelStrukKonten.add(buatBarisStruk(
                    d.getNamaProduk() + " (" + d.getJumlah() + " x " + OmaTheme.formatRupiah(d.getHargaSatuan()) + ")",
                    OmaTheme.formatRupiah(d.getSubtotal()),
                    false
            ));
        }

        panelStrukKonten.add(Box.createVerticalStrut(10));
        panelStrukKonten.add(UiComponents.buatGarisEditorial());
        panelStrukKonten.add(Box.createVerticalStrut(10));
        panelStrukKonten.add(buatBarisStruk("Subtotal Produk", OmaTheme.formatRupiah(trx.getSubtotalProduk()), false));
        panelStrukKonten.add(buatBarisStruk("Ongkos Kirim", OmaTheme.formatRupiah(trx.getBiayaPengiriman()), false));
        panelStrukKonten.add(buatBarisStruk("Biaya Layanan", OmaTheme.formatRupiah(trx.getBiayaLayanan()), false));
        panelStrukKonten.add(Box.createVerticalStrut(4));
        panelStrukKonten.add(buatBarisStruk("Total Dibayar", OmaTheme.formatRupiah(trx.getTotalBayar()), true));

        panelStrukKonten.revalidate();
        panelStrukKonten.repaint();
    }

    private JPanel buatBarisStruk(String kiri, String kanan, boolean tebal) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        p.setBorder(new EmptyBorder(3, 0, 3, 0));

        JLabel l1 = new JLabel(kiri);
        l1.setFont(tebal ? OmaTheme.FONT_BODY_BOLD : OmaTheme.FONT_BODY);
        l1.setForeground(tebal ? OmaTheme.INK : OmaTheme.MUTED);

        JLabel l2 = new JLabel(kanan);
        l2.setFont(tebal ? OmaTheme.FONT_SECTION : OmaTheme.FONT_BODY_BOLD);
        l2.setForeground(tebal ? OmaTheme.FOREST : OmaTheme.INK);

        p.add(l1, BorderLayout.WEST);
        p.add(l2, BorderLayout.EAST);
        return p;
    }

    /**
     * Kanvas simulasi kode QRIS berbasis Java2D dengan pola deterministik dari kode transaksi.
     */
    private static class QrPreviewPanel extends JPanel {
        private final boolean[][] matrix;
        private final String kodeReferensi;

        QrPreviewPanel(String kodeReferensi) {
            this.kodeReferensi = kodeReferensi;
            this.matrix = buatMatrixDeterministik(kodeReferensi, 21);
            setLayout(new BorderLayout(0, 6));
            setOpaque(false);
            setPreferredSize(new Dimension(246, 224));
            setMaximumSize(new Dimension(246, 224));

            JLabel lblCaption = new JLabel("SIMULASI QRIS | " + kodeReferensi, SwingConstants.CENTER);
            lblCaption.setFont(OmaTheme.FONT_LABEL);
            lblCaption.setForeground(OmaTheme.FOREST);
            add(lblCaption, BorderLayout.SOUTH);
        }

        private boolean[][] buatMatrixDeterministik(String seed, int n) {
            boolean[][] m = new boolean[n][n];
            Random rng = new Random(seed.hashCode() * 31L + 17L);
            for (int r = 0; r < n; r++) {
                for (int c = 0; c < n; c++) {
                    m[r][c] = rng.nextBoolean();
                }
            }
            gambarFinder(m, 0, 0);
            gambarFinder(m, 0, n - 7);
            gambarFinder(m, n - 7, 0);
            return m;
        }

        private void gambarFinder(boolean[][] m, int top, int left) {
            for (int r = 0; r < 7; r++) {
                for (int c = 0; c < 7; c++) {
                    boolean border = r == 0 || r == 6 || c == 0 || c == 6;
                    boolean center = r >= 2 && r <= 4 && c >= 2 && c <= 4;
                    m[top + r][left + c] = border || center;
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            int boxSize = 186;
            int offsetX = (getWidth() - boxSize) / 2;
            int offsetY = 4;

            g2.setColor(Color.WHITE);
            g2.fillRect(offsetX, offsetY, boxSize, boxSize);
            g2.setColor(OmaTheme.BORDER_STRONG);
            g2.drawRect(offsetX, offsetY, boxSize - 1, boxSize - 1);

            int pad = 12;
            int cell = (boxSize - pad * 2) / matrix.length;
            g2.setColor(OmaTheme.INK);
            for (int r = 0; r < matrix.length; r++) {
                for (int c = 0; c < matrix.length; c++) {
                    if (matrix[r][c]) {
                        g2.fillRect(offsetX + pad + c * cell, offsetY + pad + r * cell, cell, cell);
                    }
                }
            }

            // Label kecil di tengah sebagai penanda QRIS OmaMarketplace
            g2.setColor(Color.WHITE);
            g2.fillRect(offsetX + boxSize / 2 - 18, offsetY + boxSize / 2 - 10, 36, 20);
            g2.setColor(OmaTheme.TERRACOTTA);
            g2.setFont(OmaTheme.FONT_LABEL);
            g2.drawString("QRIS", offsetX + boxSize / 2 - 14, offsetY + boxSize / 2 + 4);
            g2.dispose();
        }
    }
}
