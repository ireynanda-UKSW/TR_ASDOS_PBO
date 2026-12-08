package marketplace.ui.panel;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import marketplace.model.Produk;
import marketplace.model.Transaksi;
import marketplace.model.User;
import marketplace.service.MarketplaceService;
import marketplace.ui.theme.OmaTheme;
import marketplace.ui.theme.UiComponents;
import marketplace.ui.theme.UiComponents.ActionButton;
import marketplace.ui.theme.UiComponents.ButtonVariant;
import marketplace.ui.theme.UiComponents.PaperCard;

/**
 * Halaman utama Dashboard OmaMarketplace.
 * Menampilkan metrik real dari repository aktif, transaksi terbaru, serta aksi cepat sesuai peran User.
 */
public class DashboardPanel extends JPanel {
    private final MarketplaceService service;
    private final Consumer<String> navigator;

    private final JLabel lblNilaiUtama = new JLabel("Rp 0");
    private final JLabel lblSubNilaiUtama = new JLabel();
    private final JLabel lblTotalProduk = new JLabel("0");
    private final JLabel lblStokMenipis = new JLabel("0");
    private final JLabel lblJumlahTransaksi = new JLabel("0");
    private final JPanel panelDaftarTransaksi = new JPanel();
    private final JPanel panelStokDanAksi = new JPanel();

    public DashboardPanel(MarketplaceService service, Consumer<String> navigator) {
        this.service = service;
        this.navigator = navigator;

        setLayout(new BorderLayout(0, 20));
        setBackground(OmaTheme.BG_CANVAS);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        initUi();
        muatUlang();
    }

    private void initUi() {
        User aktif = service.getPenggunaAktif();
        String sapaan = (aktif != null) ? "Ringkasan Operasional, " + aktif.getNamaLengkap() : "Ringkasan Operasional";
        String subjudul = (aktif != null)
                ? "Peran " + aktif.getRole() + ": " + aktif.getDeskripsiAkses()
                : "Pantau stok produk dan aktivitas transaksi OmaMarketplace.";

        ActionButton btnAksiHeader = new ActionButton("Buka Katalog Belanja", ButtonVariant.PRIMARY_ACCENT);
        btnAksiHeader.addActionListener(e -> navigator.accept("KATALOG"));
        add(UiComponents.buatHeaderHalaman(sapaan, subjudul, btnAksiHeader), BorderLayout.NORTH);

        JPanel konten = new JPanel(new BorderLayout(0, 18));
        konten.setOpaque(false);

        // Baris atas berirama asimetris: 1 kartu sorotan utama (kiri) + 3 kartu metrik (kanan)
        JPanel barisMetrik = new JPanel(new GridBagLayout());
        barisMetrik.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Focal point kartu omzet / total belanja
        PaperCard kartuSorotan = new PaperCard(new BorderLayout(0, 10));
        kartuSorotan.setFillColor(OmaTheme.FOREST);
        kartuSorotan.setBorderColor(OmaTheme.FOREST);
        kartuSorotan.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblJudulSorotan = new JLabel(
                (aktif != null && aktif.bisaKelolaSemuaTransaksi())
                        ? "Total Nilai Transaksi Aktif"
                        : "Total Belanja Tercatat"
        );
        lblJudulSorotan.setFont(OmaTheme.FONT_LABEL);
        lblJudulSorotan.setForeground(OmaTheme.SIDEBAR_MUTED);

        lblNilaiUtama.setFont(OmaTheme.FONT_METRIC.deriveFont(26f));
        lblNilaiUtama.setForeground(OmaTheme.SIDEBAR_TEXT);

        lblSubNilaiUtama.setFont(OmaTheme.FONT_SMALL);
        lblSubNilaiUtama.setForeground(OmaTheme.SIDEBAR_MUTED);

        kartuSorotan.add(lblJudulSorotan, BorderLayout.NORTH);
        kartuSorotan.add(lblNilaiUtama, BorderLayout.CENTER);
        kartuSorotan.add(lblSubNilaiUtama, BorderLayout.SOUTH);

        gbc.gridx = 0;
        gbc.weightx = 1.45;
        gbc.insets = new Insets(0, 0, 0, 14);
        barisMetrik.add(kartuSorotan, gbc);

        JPanel tigaMetrik = new JPanel(new GridLayout(1, 3, 12, 0));
        tigaMetrik.setOpaque(false);
        tigaMetrik.add(buatKartuMetrik("Produk di Katalog", lblTotalProduk, "Item fisik dan digital aktif"));
        tigaMetrik.add(buatKartuMetrik("Stok Menipis (<= 5)", lblStokMenipis, "Perlu pengecekan stok"));
        tigaMetrik.add(buatKartuMetrik("Transaksi Tercatat", lblJumlahTransaksi, "Sesuai cakupan peran"));

        gbc.gridx = 1;
        gbc.weightx = 2.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        barisMetrik.add(tigaMetrik, gbc);

        konten.add(barisMetrik, BorderLayout.NORTH);

        // Baris bawah asimetris (62% transaksi terbaru, 38% peringatan stok & pintasan)
        JPanel barisBawah = new JPanel(new GridBagLayout());
        barisBawah.setOpaque(false);

        PaperCard kartuTransaksi = new PaperCard(new BorderLayout(0, 12));
        kartuTransaksi.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel headerTrx = new JPanel(new BorderLayout());
        headerTrx.setOpaque(false);
        JLabel lblJudulTrx = new JLabel("Aktivitas Transaksi Terbaru");
        lblJudulTrx.setFont(OmaTheme.FONT_SECTION);
        lblJudulTrx.setForeground(OmaTheme.INK);
        ActionButton btnLihatSemuaTrx = new ActionButton("Lihat Semua", ButtonVariant.GHOST);
        btnLihatSemuaTrx.addActionListener(e -> navigator.accept("TRANSAKSI"));
        headerTrx.add(lblJudulTrx, BorderLayout.WEST);
        headerTrx.add(btnLihatSemuaTrx, BorderLayout.EAST);

        panelDaftarTransaksi.setOpaque(false);
        panelDaftarTransaksi.setLayout(new BoxLayout(panelDaftarTransaksi, BoxLayout.Y_AXIS));

        kartuTransaksi.add(headerTrx, BorderLayout.NORTH);
        kartuTransaksi.add(panelDaftarTransaksi, BorderLayout.CENTER);

        PaperCard kartuSamping = new PaperCard(new BorderLayout(0, 12));
        kartuSamping.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblJudulSamping = new JLabel("Pantauan Stok & Pintasan");
        lblJudulSamping.setFont(OmaTheme.FONT_SECTION);
        lblJudulSamping.setForeground(OmaTheme.INK);

        panelStokDanAksi.setOpaque(false);
        panelStokDanAksi.setLayout(new BoxLayout(panelStokDanAksi, BoxLayout.Y_AXIS));

        kartuSamping.add(lblJudulSamping, BorderLayout.NORTH);
        kartuSamping.add(panelStokDanAksi, BorderLayout.CENTER);

        GridBagConstraints gbcBawah = new GridBagConstraints();
        gbcBawah.fill = GridBagConstraints.BOTH;
        gbcBawah.gridy = 0;
        gbcBawah.weighty = 1.0;

        gbcBawah.gridx = 0;
        gbcBawah.weightx = 1.55;
        gbcBawah.insets = new Insets(0, 0, 0, 14);
        barisBawah.add(kartuTransaksi, gbcBawah);

        gbcBawah.gridx = 1;
        gbcBawah.weightx = 1.0;
        gbcBawah.insets = new Insets(0, 0, 0, 0);
        barisBawah.add(kartuSamping, gbcBawah);

        konten.add(barisBawah, BorderLayout.CENTER);
        add(konten, BorderLayout.CENTER);
    }

    private PaperCard buatKartuMetrik(String judul, JLabel nilaiLabel, String keterangan) {
        PaperCard card = new PaperCard(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(OmaTheme.FONT_LABEL);
        lblJudul.setForeground(OmaTheme.MUTED);

        nilaiLabel.setFont(OmaTheme.FONT_METRIC);
        nilaiLabel.setForeground(OmaTheme.INK);

        JLabel lblKet = new JLabel(keterangan);
        lblKet.setFont(OmaTheme.FONT_SMALL);
        lblKet.setForeground(OmaTheme.MUTED);

        card.add(lblJudul, BorderLayout.NORTH);
        card.add(nilaiLabel, BorderLayout.CENTER);
        card.add(lblKet, BorderLayout.SOUTH);
        return card;
    }

    public final void muatUlang() {
        List<Produk> produkList = service.ambilSemuaProduk();
        List<Transaksi> transaksiList = service.ambilTransaksiSesuaiPeran();

        double nilaiTransaksi = service.hitungTotalNilaiTransaksi(transaksiList);
        int menipis = service.hitungJumlahProdukStokMenipis(5);
        int unitKeranjang = service.hitungTotalUnitKeranjang();

        lblNilaiUtama.setText(OmaTheme.formatRupiah(nilaiTransaksi));
        lblSubNilaiUtama.setText("Keranjang aktif saat ini: " + unitKeranjang + " unit");
        lblTotalProduk.setText(String.valueOf(produkList.size()));
        lblStokMenipis.setText(String.valueOf(menipis));
        lblJumlahTransaksi.setText(String.valueOf(transaksiList.size()));

        isiDaftarTransaksi(transaksiList);
        isiPanelStokDanAksi(produkList);
        revalidate();
        repaint();
    }

    private void isiDaftarTransaksi(List<Transaksi> transaksiList) {
        panelDaftarTransaksi.removeAll();

        if (transaksiList.isEmpty()) {
            panelDaftarTransaksi.add(UiComponents.buatStatePanel(
                    "Belum Ada Transaksi",
                    "Riwayat transaksi akan muncul di sini setelah ada pesanan yang selesai diproses melalui katalog.",
                    "Mulai Belanja di Katalog",
                    () -> navigator.accept("KATALOG")
            ));
            return;
        }

        int batas = Math.min(5, transaksiList.size());
        for (int i = 0; i < batas; i++) {
            Transaksi trx = transaksiList.get(i);
            JPanel baris = new JPanel(new BorderLayout(12, 0));
            baris.setOpaque(false);
            baris.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, i < batas - 1 ? 1 : 0, 0, OmaTheme.BG_SUBTLE),
                    new EmptyBorder(10, 2, 10, 2)
            ));
            baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

            JPanel infoKiri = new JPanel();
            infoKiri.setOpaque(false);
            infoKiri.setLayout(new BoxLayout(infoKiri, BoxLayout.Y_AXIS));

            JLabel lblKode = new JLabel(trx.getKodeTransaksi() + "  (" + trx.getNamaPembeli() + ")");
            lblKode.setFont(OmaTheme.FONT_BODY_BOLD);
            lblKode.setForeground(OmaTheme.INK);

            JLabel lblDetail = new JLabel(OmaTheme.formatTanggal(trx.getTanggalTransaksi())
                    + " | " + trx.getTotalJumlahItem() + " item | " + trx.getMetodePembayaran());
            lblDetail.setFont(OmaTheme.FONT_SMALL);
            lblDetail.setForeground(OmaTheme.MUTED);

            infoKiri.add(lblKode);
            infoKiri.add(Box.createVerticalStrut(3));
            infoKiri.add(lblDetail);

            JPanel infoKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
            infoKanan.setOpaque(false);
            JLabel lblNominal = new JLabel(OmaTheme.formatRupiah(trx.getTotalBayar()));
            lblNominal.setFont(OmaTheme.FONT_BODY_BOLD);
            lblNominal.setForeground(OmaTheme.INK);
            infoKanan.add(lblNominal);
            infoKanan.add(UiComponents.buatTagStatusTransaksi(trx.getStatus()));

            baris.add(infoKiri, BorderLayout.CENTER);
            baris.add(infoKanan, BorderLayout.EAST);
            panelDaftarTransaksi.add(baris);
        }
        panelDaftarTransaksi.add(Box.createVerticalGlue());
    }

    private void isiPanelStokDanAksi(List<Produk> produkList) {
        panelStokDanAksi.removeAll();
        User aktif = service.getPenggunaAktif();

        List<Produk> daftarMenipis = produkList.stream()
                .filter(p -> p.getStok() <= 5)
                .collect(Collectors.toList());

        if (daftarMenipis.isEmpty()) {
            JLabel lblAman = new JLabel("<html><div style='width:260px;'>Seluruh produk di katalog saat ini memiliki stok di atas 5 unit.</div></html>");
            lblAman.setFont(OmaTheme.FONT_BODY);
            lblAman.setForeground(OmaTheme.SUCCESS_FG);
            lblAman.setAlignmentX(Component.LEFT_ALIGNMENT);
            panelStokDanAksi.add(lblAman);
        } else {
            int tampil = Math.min(4, daftarMenipis.size());
            for (int i = 0; i < tampil; i++) {
                Produk p = daftarMenipis.get(i);
                JPanel baris = new JPanel(new BorderLayout(8, 0));
                baris.setOpaque(false);
                baris.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, OmaTheme.BG_SUBTLE),
                        new EmptyBorder(8, 0, 8, 0)
                ));
                baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
                baris.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel lblNama = new JLabel(p.getNamaProduk());
                lblNama.setFont(OmaTheme.FONT_BODY);
                lblNama.setForeground(OmaTheme.INK);

                JLabel tagStok = UiComponents.buatTagStatus(
                        "Sisa " + p.getStok(),
                        p.getStok() == 0 ? OmaTheme.DANGER_BG : OmaTheme.WARNING_BG,
                        p.getStok() == 0 ? OmaTheme.DANGER_FG : OmaTheme.WARNING_FG,
                        p.getStok() == 0 ? OmaTheme.DANGER_BORDER : OmaTheme.WARNING_BORDER
                );

                baris.add(lblNama, BorderLayout.CENTER);
                baris.add(tagStok, BorderLayout.EAST);
                panelStokDanAksi.add(baris);
            }
        }

        panelStokDanAksi.add(Box.createVerticalStrut(18));

        JLabel lblPintasan = new JLabel("Aksi Cepat");
        lblPintasan.setFont(OmaTheme.FONT_LABEL);
        lblPintasan.setForeground(OmaTheme.MUTED);
        lblPintasan.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelStokDanAksi.add(lblPintasan);
        panelStokDanAksi.add(Box.createVerticalStrut(8));

        ActionButton btnKeKatalog = new ActionButton("Jelajahi Katalog & Keranjang", ButtonVariant.PRIMARY_FOREST);
        btnKeKatalog.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnKeKatalog.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnKeKatalog.addActionListener(e -> navigator.accept("KATALOG"));
        panelStokDanAksi.add(btnKeKatalog);

        if (aktif != null && aktif.bisaKelolaProduk()) {
            panelStokDanAksi.add(Box.createVerticalStrut(8));
            ActionButton btnKeCrudProduk = new ActionButton("Kelola Produk (CRUD)", ButtonVariant.SECONDARY);
            btnKeCrudProduk.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnKeCrudProduk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            btnKeCrudProduk.addActionListener(e -> navigator.accept("PRODUK"));
            panelStokDanAksi.add(btnKeCrudProduk);
        }

        if (aktif != null && aktif.bisaKelolaPengguna()) {
            panelStokDanAksi.add(Box.createVerticalStrut(8));
            ActionButton btnKePengguna = new ActionButton("Kelola Pengguna (CRUD)", ButtonVariant.SECONDARY);
            btnKePengguna.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnKePengguna.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            btnKePengguna.addActionListener(e -> navigator.accept("PENGGUNA"));
            panelStokDanAksi.add(btnKePengguna);
        }

        panelStokDanAksi.add(Box.createVerticalGlue());
    }
}
