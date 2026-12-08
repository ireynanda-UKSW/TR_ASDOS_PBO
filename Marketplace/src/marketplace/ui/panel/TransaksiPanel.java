package marketplace.ui.panel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import marketplace.model.DetailTransaksi;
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
 * Halaman Riwayat Transaksi dan Pembaruan Status Pesanan.
 * Pembeli melihat pesanannya sendiri; Admin dan Penjual dapat memperbarui status pesanan.
 */
public class TransaksiPanel extends JPanel {
    private static final String STATE_DATA = "DATA";
    private static final String STATE_EMPTY = "EMPTY";
    private static final String STATE_LOADING = "LOADING";
    private static final String STATE_ERROR = "ERROR";

    private final MarketplaceService service;
    private final Consumer<String> navigator;
    private final Runnable onDataBerubah;

    private final CardLayout tableCardLayout = new CardLayout();
    private final JPanel tableStateContainer = new JPanel(tableCardLayout);
    private final DefaultTableModel tableModel;
    private final JTable tabelTransaksi;
    private List<Transaksi> daftarTransaksi = new ArrayList<>();
    private Transaksi transaksiTerpilih;

    private final JPanel panelDetailKonten = new JPanel();
    private final InlineBanner bannerDetail = new InlineBanner();
    private final JComboBox<String> cmbStatusBaru = UiComponents.buatComboBox(new String[]{
        Transaksi.STATUS_MENUNGGU,
        Transaksi.STATUS_DIBAYAR,
        Transaksi.STATUS_DIPROSES,
        Transaksi.STATUS_SELESAI,
        Transaksi.STATUS_DIBATALKAN
    });
    private final ActionButton btnSimpanStatus = new ActionButton("Perbarui Status", ButtonVariant.PRIMARY_FOREST);

    public TransaksiPanel(MarketplaceService service, Consumer<String> navigator, Runnable onDataBerubah) {
        this.service = service;
        this.navigator = navigator;
        this.onDataBerubah = onDataBerubah;

        this.tableModel = new DefaultTableModel(
                new String[]{"Kode", "Tanggal", "Pembeli", "Metode", "Total Bayar", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tabelTransaksi = new JTable(tableModel);

        setLayout(new BorderLayout(0, 18));
        setBackground(OmaTheme.BG_CANVAS);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        initUi();
        muatUlang();
    }

    private void initUi() {
        ActionButton btnMuatUlang = new ActionButton("Muat Ulang", ButtonVariant.SECONDARY);
        btnMuatUlang.addActionListener(e -> muatUlangDenganLoading());

        User aktif = service.getPenggunaAktif();
        String sub = (aktif != null && aktif.bisaKelolaSemuaTransaksi())
                ? "Pantau seluruh pesanan masuk dan perbarui status pengiriman atau pembayaran."
                : "Lacak seluruh transaksi yang pernah Anda lakukan di OmaMarketplace.";

        add(UiComponents.buatHeaderHalaman("Riwayat Transaksi", sub, btnMuatUlang), BorderLayout.NORTH);

        JPanel konten = new JPanel(new GridBagLayout());
        konten.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 1.55;
        gbc.insets = new Insets(0, 0, 0, 16);
        konten.add(buatPanelTabel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        konten.add(buatPanelDetail(), gbc);

        add(konten, BorderLayout.CENTER);
    }

    private JPanel buatPanelTabel() {
        PaperCard card = new PaperCard(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        UiComponents.gayaTabel(tabelTransaksi);
        tabelTransaksi.getColumnModel().getColumn(0).setPreferredWidth(130);
        tabelTransaksi.getColumnModel().getColumn(1).setPreferredWidth(122);
        tabelTransaksi.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabelTransaksi.getColumnModel().getColumn(3).setPreferredWidth(85);
        tabelTransaksi.getColumnModel().getColumn(4).setPreferredWidth(92);
        tabelTransaksi.getColumnModel().getColumn(5).setPreferredWidth(80);
        tabelTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetailTerpilih();
            }
        });

        tableStateContainer.setOpaque(false);
        tableStateContainer.add(UiComponents.buatScrollPane(tabelTransaksi), STATE_DATA);
        tableStateContainer.add(UiComponents.buatStatePanel(
                "Belum Ada Transaksi",
                "Belum ada pesanan tercatat untuk akun ini. Buat pesanan pertama Anda melalui katalog.",
                "Buka Katalog Belanja",
                () -> navigator.accept("KATALOG")
        ), STATE_EMPTY);
        tableStateContainer.add(UiComponents.buatStatePanel(
                "Memuat Riwayat Transaksi...",
                "Sedang menyegarkan daftar pesanan.",
                null,
                null
        ), STATE_LOADING);
        tableStateContainer.add(UiComponents.buatStatePanel(
                "Gagal Memuat Transaksi",
                "Terjadi kendala saat membaca riwayat transaksi.",
                "Coba Lagi",
                this::muatUlangDenganLoading
        ), STATE_ERROR);

        card.add(tableStateContainer, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelDetail() {
        PaperCard card = new PaperCard(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(350, 480));

        JLabel judul = new JLabel("Rincian Pesanan");
        judul.setFont(OmaTheme.FONT_SECTION);
        judul.setForeground(OmaTheme.INK);
        card.add(judul, BorderLayout.NORTH);

        panelDetailKonten.setOpaque(false);
        panelDetailKonten.setLayout(new BoxLayout(panelDetailKonten, BoxLayout.Y_AXIS));

        JScrollPane scrollDetail = new JScrollPane(panelDetailKonten);
        scrollDetail.setBorder(null);
        scrollDetail.getViewport().setBackground(OmaTheme.BG_PAPER);
        card.add(scrollDetail, BorderLayout.CENTER);

        User aktif = service.getPenggunaAktif();
        if (aktif != null && aktif.bisaKelolaSemuaTransaksi()) {
            JPanel panelUbahStatus = new JPanel(new BorderLayout(0, 8));
            panelUbahStatus.setOpaque(false);
            panelUbahStatus.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, OmaTheme.BORDER),
                    new EmptyBorder(12, 0, 0, 0)
            ));

            JPanel barisKontrol = new JPanel(new BorderLayout(8, 0));
            barisKontrol.setOpaque(false);
            barisKontrol.add(cmbStatusBaru, BorderLayout.CENTER);
            barisKontrol.add(btnSimpanStatus, BorderLayout.EAST);

            btnSimpanStatus.setEnabled(false);
            btnSimpanStatus.addActionListener(e -> simpanStatusBaru());

            panelUbahStatus.add(bannerDetail, BorderLayout.NORTH);
            panelUbahStatus.add(UiComponents.buatGrupForm("Ubah Status Pesanan", barisKontrol), BorderLayout.CENTER);
            card.add(panelUbahStatus, BorderLayout.SOUTH);
        }

        tampilkanPlaceholderDetail();
        return card;
    }

    public final void muatUlang() {
        try {
            daftarTransaksi = service.ambilTransaksiSesuaiPeran();
            tableModel.setRowCount(0);
            for (Transaksi t : daftarTransaksi) {
                tableModel.addRow(new Object[]{
                    t.getKodeTransaksi(),
                    OmaTheme.formatTanggal(t.getTanggalTransaksi()),
                    t.getNamaPembeli(),
                    t.getMetodePembayaran(),
                    OmaTheme.formatRupiah(t.getTotalBayar()),
                    t.getStatus()
                });
            }

            if (daftarTransaksi.isEmpty()) {
                tableCardLayout.show(tableStateContainer, STATE_EMPTY);
                transaksiTerpilih = null;
                tampilkanPlaceholderDetail();
            } else {
                tableCardLayout.show(tableStateContainer, STATE_DATA);
                tabelTransaksi.setRowSelectionInterval(0, 0);
                tampilkanDetailTerpilih();
            }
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

    private void tampilkanPlaceholderDetail() {
        panelDetailKonten.removeAll();
        JLabel lbl = new JLabel("Pilih satu baris transaksi di tabel untuk melihat rincian item dan pembayaran.");
        lbl.setFont(OmaTheme.FONT_BODY);
        lbl.setForeground(OmaTheme.MUTED);
        panelDetailKonten.add(lbl);
        btnSimpanStatus.setEnabled(false);
        panelDetailKonten.revalidate();
        panelDetailKonten.repaint();
    }

    private void tampilkanDetailTerpilih() {
        int row = tabelTransaksi.getSelectedRow();
        if (row < 0 || row >= daftarTransaksi.size()) {
            tampilkanPlaceholderDetail();
            return;
        }
        transaksiTerpilih = daftarTransaksi.get(row);
        bannerDetail.sembunyikan();
        panelDetailKonten.removeAll();

        JPanel atas = new JPanel(new BorderLayout(8, 0));
        atas.setOpaque(false);
        atas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        atas.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblKode = new JLabel(transaksiTerpilih.getKodeTransaksi());
        lblKode.setFont(OmaTheme.FONT_MONO_CODE.deriveFont(14f));
        lblKode.setForeground(OmaTheme.FOREST);
        atas.add(lblKode, BorderLayout.WEST);
        atas.add(UiComponents.buatTagStatusTransaksi(transaksiTerpilih.getStatus()), BorderLayout.EAST);

        panelDetailKonten.add(atas);
        panelDetailKonten.add(Box.createVerticalStrut(10));
        panelDetailKonten.add(buatBarisMeta("Tanggal", OmaTheme.formatTanggal(transaksiTerpilih.getTanggalTransaksi())));
        panelDetailKonten.add(buatBarisMeta("Pembeli", transaksiTerpilih.getNamaPembeli()));
        panelDetailKonten.add(buatBarisMeta("Metode Bayar", transaksiTerpilih.getMetodePembayaran()));
        panelDetailKonten.add(buatBarisMeta("Tujuan", transaksiTerpilih.getAlamatTujuan()));
        if (!transaksiTerpilih.getCatatan().isEmpty()) {
            panelDetailKonten.add(buatBarisMeta("Catatan", transaksiTerpilih.getCatatan()));
        }

        panelDetailKonten.add(Box.createVerticalStrut(12));
        JLabel lblItem = new JLabel("Daftar Item (" + transaksiTerpilih.getTotalJumlahItem() + " unit)");
        lblItem.setFont(OmaTheme.FONT_LABEL);
        lblItem.setForeground(OmaTheme.INK);
        lblItem.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelDetailKonten.add(lblItem);
        panelDetailKonten.add(Box.createVerticalStrut(6));

        for (DetailTransaksi d : transaksiTerpilih.getDaftarItem()) {
            JPanel barisItem = new JPanel(new BorderLayout(8, 0));
            barisItem.setOpaque(false);
            barisItem.setAlignmentX(Component.LEFT_ALIGNMENT);
            barisItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            barisItem.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, OmaTheme.BG_SUBTLE),
                    new EmptyBorder(6, 0, 6, 0)
            ));

            JLabel lblNama = new JLabel("<html><b>" + d.getNamaProduk() + "</b><br>"
                    + d.getJumlah() + " x " + OmaTheme.formatRupiah(d.getHargaSatuan())
                    + " (" + d.getJenisProduk() + ")</html>");
            lblNama.setFont(OmaTheme.FONT_SMALL);
            lblNama.setForeground(OmaTheme.INK);

            JLabel lblHarga = new JLabel(OmaTheme.formatRupiah(d.getSubtotal()));
            lblHarga.setFont(OmaTheme.FONT_BODY_BOLD);
            lblHarga.setForeground(OmaTheme.INK);

            barisItem.add(lblNama, BorderLayout.CENTER);
            barisItem.add(lblHarga, BorderLayout.EAST);
            panelDetailKonten.add(barisItem);
        }

        panelDetailKonten.add(Box.createVerticalStrut(12));
        panelDetailKonten.add(buatBarisRingkasan("Subtotal Produk", OmaTheme.formatRupiah(transaksiTerpilih.getSubtotalProduk()), false));
        panelDetailKonten.add(buatBarisRingkasan("Ongkos Kirim", OmaTheme.formatRupiah(transaksiTerpilih.getBiayaPengiriman()), false));
        panelDetailKonten.add(buatBarisRingkasan("Biaya Layanan", OmaTheme.formatRupiah(transaksiTerpilih.getBiayaLayanan()), false));
        panelDetailKonten.add(Box.createVerticalStrut(4));
        panelDetailKonten.add(buatBarisRingkasan("Total Dibayar", OmaTheme.formatRupiah(transaksiTerpilih.getTotalBayar()), true));
        panelDetailKonten.add(Box.createVerticalGlue());

        cmbStatusBaru.setSelectedItem(transaksiTerpilih.getStatus());
        btnSimpanStatus.setEnabled(true);

        panelDetailKonten.revalidate();
        panelDetailKonten.repaint();
    }

    private JPanel buatBarisMeta(String label, String nilai) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        p.setBorder(new EmptyBorder(2, 0, 2, 0));

        JLabel l1 = new JLabel(label + ":");
        l1.setFont(OmaTheme.FONT_SMALL);
        l1.setForeground(OmaTheme.MUTED);

        JLabel l2 = new JLabel(nilai);
        l2.setFont(OmaTheme.FONT_SMALL);
        l2.setForeground(OmaTheme.INK);

        p.add(l1, BorderLayout.WEST);
        p.add(l2, BorderLayout.EAST);
        return p;
    }

    private JPanel buatBarisRingkasan(String label, String nilai, boolean tebal) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        p.setBorder(new EmptyBorder(2, 0, 2, 0));

        JLabel l1 = new JLabel(label);
        l1.setFont(tebal ? OmaTheme.FONT_BODY_BOLD : OmaTheme.FONT_SMALL);
        l1.setForeground(tebal ? OmaTheme.INK : OmaTheme.MUTED);

        JLabel l2 = new JLabel(nilai);
        l2.setFont(tebal ? OmaTheme.FONT_BODY_BOLD : OmaTheme.FONT_SMALL);
        l2.setForeground(tebal ? OmaTheme.FOREST : OmaTheme.INK);

        p.add(l1, BorderLayout.WEST);
        p.add(l2, BorderLayout.EAST);
        return p;
    }

    private void simpanStatusBaru() {
        if (transaksiTerpilih == null) {
            return;
        }
        try {
            String statusBaru = (String) cmbStatusBaru.getSelectedItem();
            int idLama = transaksiTerpilih.getId();
            service.perbaruiStatusTransaksi(idLama, statusBaru);
            muatUlang();
            for (int i = 0; i < daftarTransaksi.size(); i++) {
                if (daftarTransaksi.get(i).getId() == idLama) {
                    tabelTransaksi.setRowSelectionInterval(i, i);
                    break;
                }
            }
            bannerDetail.tampilkanSukses("Status pesanan diperbarui menjadi " + statusBaru + ".");
            if (onDataBerubah != null) {
                onDataBerubah.run();
            }
        } catch (RuntimeException ex) {
            bannerDetail.tampilkanError(ex.getMessage());
        }
    }
}
