package marketplace.ui.frame;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import marketplace.model.User;
import marketplace.service.MarketplaceService;
import marketplace.ui.panel.DashboardPanel;
import marketplace.ui.panel.KatalogPanel;
import marketplace.ui.panel.PenggunaCrudPanel;
import marketplace.ui.panel.ProdukCrudPanel;
import marketplace.ui.panel.TransaksiPanel;
import marketplace.ui.theme.OmaTheme;
import marketplace.ui.theme.UiComponents;

/**
 * Jendela utama aplikasi OmaMarketplace setelah autentikasi berhasil.
 * Navigasi sidebar dibangun secara dinamis dari hak akses User (polimorfisme)
 * dan setiap item navigasi terhubung langsung ke modul aktif.
 */
public class MainFrame extends JFrame {
    private final MarketplaceService service;
    private final Runnable onLogout;

    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);
    private final Map<String, SidebarNavButton> navButtons = new LinkedHashMap<>();

    private DashboardPanel dashboardPanel;
    private KatalogPanel katalogPanel;
    private TransaksiPanel transaksiPanel;
    private ProdukCrudPanel produkCrudPanel;
    private PenggunaCrudPanel penggunaCrudPanel;

    private String halamanAktif = "DASHBOARD";

    public MainFrame(MarketplaceService service, Runnable onLogout) {
        this.service = service;
        this.onLogout = onLogout;

        User aktif = service.getPenggunaAktif();
        setTitle("OmaMarketplace | " + (aktif != null ? aktif.getRole() + " - " + aktif.getNamaLengkap() : "Marketplace"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 700));
        setSize(1260, 760);
        setLocationRelativeTo(null);

        initUi();
        navigasiKe("DASHBOARD");
    }

    private void initUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(OmaTheme.BG_CANVAS);

        bangunModulKonten();
        root.add(buatSidebar(), BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void bangunModulKonten() {
        User aktif = service.getPenggunaAktif();

        dashboardPanel = new DashboardPanel(service, this::navigasiKe);
        katalogPanel = new KatalogPanel(service, this::segarkanSemuaModul);
        transaksiPanel = new TransaksiPanel(service, this::navigasiKe, this::segarkanSemuaModul);

        contentPanel.setBackground(OmaTheme.BG_CANVAS);
        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(katalogPanel, "KATALOG");
        contentPanel.add(transaksiPanel, "TRANSAKSI");

        if (aktif != null && aktif.bisaKelolaProduk()) {
            produkCrudPanel = new ProdukCrudPanel(service, this::segarkanSemuaModul);
            contentPanel.add(produkCrudPanel, "PRODUK");
        }
        if (aktif != null && aktif.bisaKelolaPengguna()) {
            penggunaCrudPanel = new PenggunaCrudPanel(service, this::segarkanSemuaModul);
            contentPanel.add(penggunaCrudPanel, "PENGGUNA");
        }
    }

    private JPanel buatSidebar() {
        User aktif = service.getPenggunaAktif();

        JPanel sidebar = new JPanel(new BorderLayout(0, 16));
        sidebar.setBackground(OmaTheme.FOREST);
        sidebar.setPreferredSize(new Dimension(256, 700));
        sidebar.setBorder(new EmptyBorder(24, 18, 20, 18));

        // Bagian atas: brand + kartu profil pengguna aktif
        JPanel bagianAtas = new JPanel();
        bagianAtas.setOpaque(false);
        bagianAtas.setLayout(new BoxLayout(bagianAtas, BoxLayout.Y_AXIS));

        JPanel barisBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barisBrand.setOpaque(false);
        barisBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisBrand.add(UiComponents.buatMonogramLogo(36, OmaTheme.TERRACOTTA, OmaTheme.BG_PAPER));

        JLabel lblBrand = new JLabel("OmaMarketplace");
        lblBrand.setFont(OmaTheme.FONT_BRAND.deriveFont(17f));
        lblBrand.setForeground(OmaTheme.SIDEBAR_TEXT);
        barisBrand.add(lblBrand);

        bagianAtas.add(barisBrand);
        bagianAtas.add(Box.createVerticalStrut(18));

        // Kartu profil pengguna
        JPanel kartuProfil = new JPanel(new BorderLayout(10, 0));
        kartuProfil.setBackground(OmaTheme.SIDEBAR_ACTIVE);
        kartuProfil.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x37, 0x6F, 0x56), 1),
                new EmptyBorder(10, 12, 10, 12)
        ));
        kartuProfil.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartuProfil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        String inisial = (aktif != null) ? aktif.getInisial() : "U";
        JLabel avatar = new JLabel(inisial, SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(OmaTheme.TERRACOTTA);
        avatar.setForeground(OmaTheme.BG_PAPER);
        avatar.setFont(OmaTheme.FONT_LABEL);
        avatar.setPreferredSize(new Dimension(34, 34));

        JPanel infoProfil = new JPanel();
        infoProfil.setOpaque(false);
        infoProfil.setLayout(new BoxLayout(infoProfil, BoxLayout.Y_AXIS));

        JLabel lblNama = new JLabel(aktif != null ? aktif.getNamaLengkap() : "Pengguna");
        lblNama.setFont(OmaTheme.FONT_BODY_BOLD);
        lblNama.setForeground(OmaTheme.SIDEBAR_TEXT);

        JLabel lblRole = new JLabel(aktif != null ? aktif.getRole() : "-");
        lblRole.setFont(OmaTheme.FONT_SMALL);
        lblRole.setForeground(OmaTheme.SIDEBAR_MUTED);

        infoProfil.add(lblNama);
        infoProfil.add(lblRole);

        kartuProfil.add(avatar, BorderLayout.WEST);
        kartuProfil.add(infoProfil, BorderLayout.CENTER);
        bagianAtas.add(kartuProfil);

        // Menu navigasi (hanya menampilkan modul yang benar-benar ada)
        JPanel panelMenu = new JPanel();
        panelMenu.setOpaque(false);
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));

        JLabel lblLabelMenu = new JLabel("NAVIGASI");
        lblLabelMenu.setFont(OmaTheme.FONT_LABEL);
        lblLabelMenu.setForeground(OmaTheme.SIDEBAR_MUTED);
        lblLabelMenu.setBorder(new EmptyBorder(4, 6, 8, 6));
        lblLabelMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelMenu.add(lblLabelMenu);

        tambahNavigasi(panelMenu, "DASHBOARD", "Dashboard");
        tambahNavigasi(panelMenu, "KATALOG", "Katalog & Belanja");
        tambahNavigasi(panelMenu, "TRANSAKSI", "Riwayat Transaksi");
        if (aktif != null && aktif.bisaKelolaProduk()) {
            tambahNavigasi(panelMenu, "PRODUK", "Kelola Produk (CRUD)");
        }
        if (aktif != null && aktif.bisaKelolaPengguna()) {
            tambahNavigasi(panelMenu, "PENGGUNA", "Kelola Pengguna (CRUD)");
        }
        panelMenu.add(Box.createVerticalGlue());

        // Footer sidebar: status sumber data + Logout
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x30, 0x61, 0x4B)),
                new EmptyBorder(12, 0, 0, 0)
        ));

        JLabel lblModeData = new JLabel("Sumber data: Memori Lokal");
        lblModeData.setFont(OmaTheme.FONT_SMALL);
        lblModeData.setForeground(OmaTheme.SIDEBAR_MUTED);
        lblModeData.setAlignmentX(Component.LEFT_ALIGNMENT);

        SidebarNavButton btnLogout = new SidebarNavButton("Keluar (Logout)");
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> konfirmasiLogout());

        footer.add(lblModeData);
        footer.add(Box.createVerticalStrut(10));
        footer.add(btnLogout);

        sidebar.add(bagianAtas, BorderLayout.NORTH);
        sidebar.add(panelMenu, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void tambahNavigasi(JPanel panelMenu, String key, String label) {
        SidebarNavButton btn = new SidebarNavButton(label);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> navigasiKe(key));
        navButtons.put(key, btn);
        panelMenu.add(btn);
        panelMenu.add(Box.createVerticalStrut(6));
    }

    public final void navigasiKe(String key) {
        if (!navButtons.containsKey(key)) {
            return;
        }
        halamanAktif = key;
        for (Map.Entry<String, SidebarNavButton> entry : navButtons.entrySet()) {
            entry.getValue().setAktif(entry.getKey().equals(key));
        }

        switch (key) {
            case "DASHBOARD":
                dashboardPanel.muatUlang();
                break;
            case "KATALOG":
                katalogPanel.muatUlang();
                break;
            case "TRANSAKSI":
                transaksiPanel.muatUlang();
                break;
            case "PRODUK":
                if (produkCrudPanel != null) {
                    produkCrudPanel.muatUlang();
                }
                break;
            case "PENGGUNA":
                if (penggunaCrudPanel != null) {
                    penggunaCrudPanel.muatUlang();
                }
                break;
            default:
                break;
        }
        contentLayout.show(contentPanel, key);
    }

    private void segarkanSemuaModul() {
        dashboardPanel.muatUlang();
        if (!"KATALOG".equals(halamanAktif)) {
            katalogPanel.muatUlang();
        }
        if (!"TRANSAKSI".equals(halamanAktif)) {
            transaksiPanel.muatUlang();
        }
        if (produkCrudPanel != null && !"PRODUK".equals(halamanAktif)) {
            produkCrudPanel.muatUlang();
        }
        if (penggunaCrudPanel != null && !"PENGGUNA".equals(halamanAktif)) {
            penggunaCrudPanel.muatUlang();
        }
    }

    private void konfirmasiLogout() {
        String pesan = service.hitungTotalUnitKeranjang() > 0
                ? "Keranjang belanja Anda masih berisi " + service.hitungTotalUnitKeranjang()
                        + " unit dan akan dikosongkan. Lanjut keluar?"
                : "Keluar dari sesi OmaMarketplace saat ini?";
        int pilih = JOptionPane.showConfirmDialog(
                this,
                pesan,
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (pilih == JOptionPane.YES_OPTION) {
            service.logout();
            dispose();
            if (onLogout != null) {
                onLogout.run();
            }
        }
    }

    /**
     * Tombol navigasi sidebar dengan status aktif, hover, cursor pointer, dan focus ring keyboard.
     */
    private static class SidebarNavButton extends JButton {
        private boolean aktif = false;
        private boolean hovered = false;

        SidebarNavButton(String teks) {
            super(teks);
            setFont(OmaTheme.FONT_BODY_BOLD);
            setForeground(OmaTheme.SIDEBAR_TEXT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(210, 40));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        void setAktif(boolean aktif) {
            this.aktif = aktif;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (aktif) {
                g2.setColor(OmaTheme.SIDEBAR_ACTIVE);
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 6, 6);
                g2.setColor(OmaTheme.TERRACOTTA);
                g2.fillRoundRect(4, 8, 4, getHeight() - 16, 4, 4);
            } else if (hovered) {
                g2.setColor(OmaTheme.SIDEBAR_HOVER);
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 6, 6);
            }

            if (isFocusOwner()) {
                g2.setColor(OmaTheme.TERRACOTTA);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 7, 7);
            }

            g2.setColor(aktif ? OmaTheme.BG_PAPER : OmaTheme.SIDEBAR_TEXT);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), 16, y);
            g2.dispose();
        }
    }
}
