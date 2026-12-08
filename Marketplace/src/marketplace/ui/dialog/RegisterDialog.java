package marketplace.ui.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import marketplace.model.User;
import marketplace.service.MarketplaceService;
import marketplace.ui.theme.OmaTheme;
import marketplace.ui.theme.UiComponents;
import marketplace.ui.theme.UiComponents.ActionButton;
import marketplace.ui.theme.UiComponents.ButtonVariant;
import marketplace.ui.theme.UiComponents.InlineBanner;

/**
 * Dialog pendaftaran akun baru (Pembeli atau Penjual).
 * Mendukung penutupan via tombol Escape dan validasi form inline.
 */
public class RegisterDialog extends JDialog {
    private final MarketplaceService service;
    private final Consumer<User> onSukses;

    private final JTextField txtNama = UiComponents.buatTextField(22);
    private final JTextField txtUsername = UiComponents.buatTextField(22);
    private final JTextField txtEmail = UiComponents.buatTextField(22);
    private final JPasswordField txtPassword = UiComponents.buatPasswordField(22);
    private final JComboBox<String> cmbPeran = UiComponents.buatComboBox(new String[]{"PEMBELI", "PENJUAL"});
    private final JTextField txtInfoTambahan = UiComponents.buatTextField(22);
    private final JLabel lblInfoTambahan = new JLabel("Alamat Pengiriman");
    private final InlineBanner banner = new InlineBanner();

    public RegisterDialog(Frame owner, MarketplaceService service, Consumer<User> onSukses) {
        super(owner, "Daftar Akun OmaMarketplace", true);
        this.service = service;
        this.onSukses = onSukses;

        initUi();
        UiComponents.pasangShortcutEscape(this);
        pack();
        setMinimumSize(new Dimension(460, 520));
        setLocationRelativeTo(owner);
    }

    private void initUi() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(OmaTheme.BG_CANVAS);
        root.setBorder(new EmptyBorder(22, 24, 20, 24));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Buat Akun Baru");
        judul.setFont(OmaTheme.FONT_TITLE);
        judul.setForeground(OmaTheme.INK);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Pilih peran sebagai Pembeli atau Penjual untuk mulai bertransaksi.");
        sub.setFont(OmaTheme.FONT_SMALL);
        sub.setForeground(OmaTheme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(judul);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        header.add(Box.createVerticalStrut(10));
        header.add(UiComponents.buatGarisEditorial());
        root.add(header, BorderLayout.NORTH);

        UiComponents.PaperCard formCard = new UiComponents.PaperCard(new GridBagLayout());
        formCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);

        int baris = 0;
        gbc.gridy = baris++;
        formCard.add(banner, gbc);

        gbc.gridy = baris++;
        formCard.add(UiComponents.buatGrupForm("Nama Lengkap", txtNama), gbc);

        gbc.gridy = baris++;
        formCard.add(UiComponents.buatGrupForm("Username (minimal 3 karakter)", txtUsername), gbc);

        gbc.gridy = baris++;
        formCard.add(UiComponents.buatGrupForm("Email", txtEmail), gbc);

        gbc.gridy = baris++;
        formCard.add(UiComponents.buatGrupForm("Password (minimal 4 karakter)", txtPassword), gbc);

        gbc.gridy = baris++;
        formCard.add(UiComponents.buatGrupForm("Daftar Sebagai", cmbPeran), gbc);

        JPanel panelInfo = new JPanel(new BorderLayout(0, 5));
        panelInfo.setOpaque(false);
        lblInfoTambahan.setFont(OmaTheme.FONT_LABEL);
        lblInfoTambahan.setForeground(OmaTheme.INK);
        lblInfoTambahan.setLabelFor(txtInfoTambahan);
        panelInfo.add(lblInfoTambahan, BorderLayout.NORTH);
        panelInfo.add(txtInfoTambahan, BorderLayout.CENTER);

        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 2, 0);
        formCard.add(panelInfo, gbc);

        cmbPeran.addActionListener(e -> perbaruiLabelInfoTambahan());
        perbaruiLabelInfoTambahan();

        root.add(formCard, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        ActionButton btnBatal = new ActionButton("Batal", ButtonVariant.SECONDARY);
        btnBatal.addActionListener(e -> dispose());

        ActionButton btnSimpan = new ActionButton("Daftarkan Akun", ButtonVariant.PRIMARY_ACCENT);
        btnSimpan.addActionListener(e -> simpanPendaftaran());
        getRootPane().setDefaultButton(btnSimpan);

        footer.add(btnBatal);
        footer.add(btnSimpan);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void perbaruiLabelInfoTambahan() {
        String peran = (String) cmbPeran.getSelectedItem();
        if ("PENJUAL".equals(peran)) {
            lblInfoTambahan.setText("Nama Toko");
            txtInfoTambahan.setToolTipText("Contoh: Toko Batik Salatiga");
        } else {
            lblInfoTambahan.setText("Alamat Pengiriman");
            txtInfoTambahan.setToolTipText("Contoh: Jl. Diponegoro No. 12, Salatiga");
        }
    }

    private void simpanPendaftaran() {
        banner.sembunyikan();
        try {
            User baru = service.register(
                    txtNama.getText(),
                    txtUsername.getText(),
                    new String(txtPassword.getPassword()),
                    txtEmail.getText(),
                    (String) cmbPeran.getSelectedItem(),
                    txtInfoTambahan.getText()
            );
            if (onSukses != null) {
                onSukses.accept(baru);
            }
            dispose();
        } catch (RuntimeException ex) {
            banner.tampilkanError(ex.getMessage());
        }
    }
}
