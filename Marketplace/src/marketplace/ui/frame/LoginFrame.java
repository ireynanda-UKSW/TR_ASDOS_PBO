package marketplace.ui.frame;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import marketplace.model.User;
import marketplace.service.MarketplaceService;
import marketplace.ui.dialog.RegisterDialog;
import marketplace.ui.theme.OmaTheme;
import marketplace.ui.theme.UiComponents;
import marketplace.ui.theme.UiComponents.ActionButton;
import marketplace.ui.theme.UiComponents.ButtonVariant;
import marketplace.ui.theme.UiComponents.InlineBanner;

/**
 * Halaman autentikasi OmaMarketplace dengan tata letak dua kolom asimetris:
 * panel identitas editorial di kiri dan formulir masuk sebagai titik fokus utama di kanan.
 */
public class LoginFrame extends JFrame {
    private final MarketplaceService service;
    private final Consumer<User> onLoginBerhasil;

    private final JTextField txtUsername = UiComponents.buatTextField(22);
    private final JPasswordField txtPassword = UiComponents.buatPasswordField(22);
    private final JCheckBox chkTampilkanSandi = new JCheckBox("Tampilkan password");
    private final ActionButton btnMasuk = new ActionButton("Masuk ke OmaMarketplace", ButtonVariant.PRIMARY_ACCENT);
    private final ActionButton btnDaftar = new ActionButton("Buat Akun Baru", ButtonVariant.SECONDARY);
    private final InlineBanner banner = new InlineBanner();
    private char defaultEchoChar;

    public LoginFrame(MarketplaceService service, Consumer<User> onLoginBerhasil) {
        this.service = service;
        this.onLoginBerhasil = onLoginBerhasil;

        setTitle("OmaMarketplace | Masuk Aplikasi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(920, 600));
        setSize(980, 630);
        setLocationRelativeTo(null);

        initUi();
    }

    private void initUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(OmaTheme.BG_CANVAS);

        root.add(buatPanelIdentitasKiri(), BorderLayout.WEST);
        root.add(buatPanelFormKanan(), BorderLayout.CENTER);

        setContentPane(root);
        getRootPane().setDefaultButton(btnMasuk);
    }

    private JPanel buatPanelIdentitasKiri() {
        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBackground(OmaTheme.FOREST);
        kiri.setPreferredSize(new Dimension(390, 600));
        kiri.setBorder(new EmptyBorder(42, 36, 36, 36));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));

        JPanel barisBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        barisBrand.setOpaque(false);
        barisBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisBrand.add(UiComponents.buatMonogramLogo(44, OmaTheme.TERRACOTTA, OmaTheme.BG_PAPER));

        JLabel lblNamaApp = new JLabel("OmaMarketplace");
        lblNamaApp.setFont(OmaTheme.FONT_BRAND);
        lblNamaApp.setForeground(OmaTheme.SIDEBAR_TEXT);
        barisBrand.add(lblNamaApp);

        JLabel lblHeadline = new JLabel("<html><body style='width:235px;'>"
                + "Kelola katalog produk, transaksi harian, dan pembayaran retail dalam satu meja kerja."
                + "</body></html>");
        lblHeadline.setFont(OmaTheme.FONT_TITLE.deriveFont(21f));
        lblHeadline.setForeground(OmaTheme.SIDEBAR_TEXT);
        lblHeadline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRingkas = new JLabel("<html><body style='width:240px;'>"
                + "Mendukung peran Admin, Penjual, dan Pembeli dengan perhitungan ongkir produk fisik, "
                + "pengiriman instan produk digital, serta pembayaran QRIS, Transfer Bank, dan COD."
                + "</body></html>");
        lblRingkas.setFont(OmaTheme.FONT_BODY);
        lblRingkas.setForeground(OmaTheme.SIDEBAR_MUTED);
        lblRingkas.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel garisAksen = new JPanel();
        garisAksen.setBackground(OmaTheme.TERRACOTTA);
        garisAksen.setPreferredSize(new Dimension(64, 3));
        garisAksen.setMaximumSize(new Dimension(64, 3));
        garisAksen.setAlignmentX(Component.LEFT_ALIGNMENT);

        atas.add(barisBrand);
        atas.add(Box.createVerticalStrut(42));
        atas.add(garisAksen);
        atas.add(Box.createVerticalStrut(18));
        atas.add(lblHeadline);
        atas.add(Box.createVerticalStrut(14));
        atas.add(lblRingkas);

        // Panel info arsitektur kolaborasi (jujur tentang status data lokal sementara)
        JPanel catatanBawah = new JPanel();
        catatanBawah.setBackground(OmaTheme.SIDEBAR_ACTIVE);
        catatanBawah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(0x37, 0x6F, 0x56), 1),
                new EmptyBorder(14, 16, 14, 16)
        ));
        catatanBawah.setLayout(new BoxLayout(catatanBawah, BoxLayout.Y_AXIS));

        JLabel lblJudulInfo = new JLabel("Status Tahap Pengembangan");
        lblJudulInfo.setFont(OmaTheme.FONT_LABEL);
        lblJudulInfo.setForeground(OmaTheme.SIDEBAR_TEXT);
        lblJudulInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDetailInfo = new JLabel("<html><body style='width:220px;'>"
                + "Tahap UI/UX berjalan di atas repository memori lokal. "
                + "Kontrak repository siap disambungkan ke MySQL JDBC."
                + "</body></html>");
        lblDetailInfo.setFont(OmaTheme.FONT_SMALL);
        lblDetailInfo.setForeground(OmaTheme.SIDEBAR_MUTED);
        lblDetailInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        catatanBawah.add(lblJudulInfo);
        catatanBawah.add(Box.createVerticalStrut(6));
        catatanBawah.add(lblDetailInfo);

        kiri.add(atas, BorderLayout.NORTH);
        kiri.add(catatanBawah, BorderLayout.SOUTH);
        return kiri;
    }

    private JPanel buatPanelFormKanan() {
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(OmaTheme.BG_CANVAS);
        kanan.setBorder(new EmptyBorder(28, 40, 28, 40));

        UiComponents.PaperCard card = new UiComponents.PaperCard(new GridBagLayout());
        card.setBorder(new EmptyBorder(28, 30, 26, 30));
        card.setPreferredSize(new Dimension(440, 495));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int baris = 0;

        JLabel lblJudul = new JLabel("Masuk ke Akun");
        lblJudul.setFont(OmaTheme.FONT_TITLE);
        lblJudul.setForeground(OmaTheme.INK);
        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(lblJudul, gbc);

        JLabel lblSub = new JLabel("Gunakan akun terdaftar untuk mengakses dashboard sesuai peran.");
        lblSub.setFont(OmaTheme.FONT_SMALL);
        lblSub.setForeground(OmaTheme.MUTED);
        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(lblSub, gbc);

        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(banner, gbc);

        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(UiComponents.buatGrupForm("Username", txtUsername), gbc);

        defaultEchoChar = txtPassword.getEchoChar();
        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(UiComponents.buatGrupForm("Password", txtPassword), gbc);

        chkTampilkanSandi.setOpaque(false);
        chkTampilkanSandi.setFont(OmaTheme.FONT_SMALL);
        chkTampilkanSandi.setForeground(OmaTheme.MUTED);
        chkTampilkanSandi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chkTampilkanSandi.addActionListener(e -> {
            if (chkTampilkanSandi.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar(defaultEchoChar);
            }
        });
        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(chkTampilkanSandi, gbc);

        btnMasuk.addActionListener(e -> prosesLogin());
        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(btnMasuk, gbc);

        btnDaftar.addActionListener(e -> bukaDialogDaftar());
        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(btnDaftar, gbc);

        // Pemisah dan tombol isi cepat akun uji lokal
        JPanel panelDemo = new JPanel(new BorderLayout(0, 8));
        panelDemo.setOpaque(false);
        panelDemo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, OmaTheme.BORDER),
                new EmptyBorder(14, 0, 0, 0)
        ));

        JLabel lblDemo = new JLabel("Isi cepat akun uji lokal (klik untuk mengisi form):");
        lblDemo.setFont(OmaTheme.FONT_SMALL);
        lblDemo.setForeground(OmaTheme.MUTED);
        panelDemo.add(lblDemo, BorderLayout.NORTH);

        JPanel barisTombolDemo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barisTombolDemo.setOpaque(false);

        ActionButton btnAdmin = new ActionButton("Admin", ButtonVariant.GHOST);
        btnAdmin.addActionListener(e -> isiKredensialDemo("admin", "admin123"));

        ActionButton btnPenjual = new ActionButton("Penjual", ButtonVariant.GHOST);
        btnPenjual.addActionListener(e -> isiKredensialDemo("penjual", "penjual123"));

        ActionButton btnPembeli = new ActionButton("Pembeli", ButtonVariant.GHOST);
        btnPembeli.addActionListener(e -> isiKredensialDemo("pembeli", "pembeli123"));

        barisTombolDemo.add(btnAdmin);
        barisTombolDemo.add(btnPenjual);
        barisTombolDemo.add(btnPembeli);
        panelDemo.add(barisTombolDemo, BorderLayout.CENTER);

        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(panelDemo, gbc);

        kanan.add(card);
        return kanan;
    }

    private void isiKredensialDemo(String username, String password) {
        txtUsername.setText(username);
        txtPassword.setText(password);
        banner.tampilkanInfo("Kredensial akun uji \"" + username + "\" siap digunakan. Tekan Masuk.");
        txtUsername.requestFocusInWindow();
    }

    private void bukaDialogDaftar() {
        RegisterDialog dialog = new RegisterDialog(this, service, userBaru -> {
            txtUsername.setText(userBaru.getUsername());
            txtPassword.setText("");
            banner.tampilkanSukses("Akun \"" + userBaru.getUsername() + "\" (" + userBaru.getRole() + ") berhasil dibuat. Silakan masuk.");
            txtPassword.requestFocusInWindow();
        });
        dialog.setVisible(true);
    }

    private void prosesLogin() {
        banner.sembunyikan();
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        // Loading state singkat agar transisi verifikasi terasa jelas
        btnMasuk.setEnabled(false);
        btnDaftar.setEnabled(false);
        btnMasuk.setText("Memverifikasi akun...");

        Timer timer = new Timer(160, e -> {
            try {
                User user = service.login(username, password);
                dispose();
                if (onLoginBerhasil != null) {
                    onLoginBerhasil.accept(user);
                }
            } catch (RuntimeException ex) {
                btnMasuk.setEnabled(true);
                btnDaftar.setEnabled(true);
                btnMasuk.setText("Masuk ke OmaMarketplace");
                banner.tampilkanError(ex.getMessage());
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
}
