package marketplace.ui.theme;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.io.InputStream;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicLabelUI;

/**
 * Token desain OmaMarketplace: palet hangat katalog modern (krem alabaster, hijau hutan, aksen terakota),
 * tipografi Google Sans (Regular, Medium, Bold) yang dibundel di resources, serta pemformat mata uang Rupiah.
 */
public final class OmaTheme {
    // Core Surfaces
    public static final Color BG_CANVAS = new Color(0xF6, 0xF3, 0xEC);
    public static final Color BG_PAPER = new Color(0xFF, 0xFD, 0xF9);
    public static final Color BG_SUBTLE = new Color(0xED, 0xE7, 0xDA);

    // Brand Primary: Deep Forest Green
    public static final Color FOREST = new Color(0x1B, 0x43, 0x32);
    public static final Color FOREST_HOVER = new Color(0x14, 0x33, 0x26);
    public static final Color FOREST_PRESSED = new Color(0x0E, 0x25, 0x1B);
    public static final Color FOREST_SOFT = new Color(0xE6, 0xF0, 0xEB);
    public static final Color SIDEBAR_ACTIVE = new Color(0x28, 0x59, 0x43);
    public static final Color SIDEBAR_HOVER = new Color(0x22, 0x4F, 0x3B);

    // Accent: Warm Terracotta (satu aksen terukur untuk CTA utama dan focus ring)
    public static final Color TERRACOTTA = new Color(0xB8, 0x4A, 0x27);
    public static final Color TERRACOTTA_HOVER = new Color(0x9A, 0x3B, 0x1D);
    public static final Color TERRACOTTA_PRESSED = new Color(0x7E, 0x2E, 0x16);
    public static final Color TERRACOTTA_SOFT = new Color(0xFA, 0xEC, 0xE6);

    // Neutrals & Borders (WCAG AA contrast >= 4.5:1)
    public static final Color INK = new Color(0x1E, 0x24, 0x21);
    public static final Color MUTED = new Color(0x4E, 0x5B, 0x54);
    public static final Color SIDEBAR_TEXT = new Color(0xF4, 0xF1, 0xEA);
    public static final Color SIDEBAR_MUTED = new Color(0xC6, 0xD6, 0xCD);
    public static final Color BORDER = new Color(0xD7, 0xCF, 0xC0);
    public static final Color BORDER_STRONG = new Color(0xB9, 0xAE, 0x9A);
    public static final Color DISABLED_BG = new Color(0xE5, 0xE1, 0xD8);
    public static final Color DISABLED_FG = new Color(0x78, 0x7E, 0x7A);

    // Functional Status Colors
    public static final Color SUCCESS_BG = new Color(0xE6, 0xF3, 0xEC);
    public static final Color SUCCESS_FG = new Color(0x19, 0x5C, 0x3A);
    public static final Color SUCCESS_BORDER = new Color(0xB8, 0xDE, 0xC9);

    public static final Color WARNING_BG = new Color(0xFC, 0xF1, 0xDE);
    public static final Color WARNING_FG = new Color(0x85, 0x4D, 0x0E);
    public static final Color WARNING_BORDER = new Color(0xE8, 0xCF, 0xA3);

    public static final Color DANGER_BG = new Color(0xFC, 0xE8, 0xE8);
    public static final Color DANGER_FG = new Color(0x99, 0x22, 0x22);
    public static final Color DANGER_BORDER = new Color(0xE6, 0xB5, 0xB5);

    public static final Color INFO_BG = new Color(0xE7, 0xF0, 0xF6);
    public static final Color INFO_FG = new Color(0x1E, 0x4D, 0x6B);
    public static final Color INFO_BORDER = new Color(0xBF, 0xD6, 0xE6);

    // Google Sans Base Fonts (dimuat dari resources/fonts dan didaftarkan ke JVM)
    private static final Font GOOGLE_SANS_REGULAR = muatGoogleSans("/marketplace/resources/fonts/GoogleSans-Regular.ttf", Font.PLAIN);
    private static final Font GOOGLE_SANS_MEDIUM = muatGoogleSans("/marketplace/resources/fonts/GoogleSans-Medium.ttf", Font.PLAIN);
    private static final Font GOOGLE_SANS_BOLD = muatGoogleSans("/marketplace/resources/fonts/GoogleSans-Bold.ttf", Font.BOLD);

    // Seluruh skala tipografi menggunakan Google Sans
    public static final Font FONT_BRAND = GOOGLE_SANS_BOLD.deriveFont(22f);
    public static final Font FONT_TITLE = GOOGLE_SANS_BOLD.deriveFont(22f);
    public static final Font FONT_SECTION = GOOGLE_SANS_BOLD.deriveFont(16f);
    public static final Font FONT_SUBTITLE = GOOGLE_SANS_REGULAR.deriveFont(13f);
    public static final Font FONT_BODY = GOOGLE_SANS_REGULAR.deriveFont(13f);
    public static final Font FONT_BODY_BOLD = GOOGLE_SANS_MEDIUM.deriveFont(13f);
    public static final Font FONT_LABEL = GOOGLE_SANS_BOLD.deriveFont(12f);
    public static final Font FONT_SMALL = GOOGLE_SANS_REGULAR.deriveFont(12f);
    public static final Font FONT_METRIC = GOOGLE_SANS_BOLD.deriveFont(24f);
    public static final Font FONT_MONO_CODE = GOOGLE_SANS_BOLD.deriveFont(12f);

    // Radii (variasi radius terukur sebagai hierarki, bukan pill seragam)
    public static final int RADIUS_CARD = 10;
    public static final int RADIUS_CONTROL = 6;
    public static final int RADIUS_TAG = 4;

    private static final NumberFormat RUPIAH_FORMAT = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter TANGGAL_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"));

    static {
        RUPIAH_FORMAT.setMaximumFractionDigits(0);
    }

    private OmaTheme() {
    }

    private static Font muatGoogleSans(String resourcePath, int fallbackStyle) {
        try (InputStream stream = OmaTheme.class.getResourceAsStream(resourcePath)) {
            if (stream != null) {
                Font font = Font.createFont(Font.TRUETYPE_FONT, stream);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
                return font;
            }
        } catch (Exception ignored) {
        }
        return new Font("Google Sans", fallbackStyle, 13);
    }

    public static String formatRupiah(double nominal) {
        return RUPIAH_FORMAT.format(Math.round(nominal));
    }

    public static String formatTanggal(LocalDateTime waktu) {
        if (waktu == null) {
            return "-";
        }
        return waktu.format(TANGGAL_FORMAT);
    }

    public static void terapkanDefaultsSwing() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("LabelUI", OmaLabelUI.class.getName());
        UIManager.put("Panel.background", BG_CANVAS);
        UIManager.put("OptionPane.background", BG_PAPER);
        UIManager.put("OptionPane.messageForeground", INK);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BODY_BOLD);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Label.foreground", INK);
        UIManager.put("Button.font", FONT_BODY_BOLD);
        UIManager.put("CheckBox.font", FONT_BODY);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("ComboBox.background", BG_PAPER);
        UIManager.put("ComboBox.foreground", INK);
        UIManager.put("ComboBox.selectionBackground", FOREST_SOFT);
        UIManager.put("ComboBox.selectionForeground", INK);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_LABEL);
        UIManager.put("List.font", FONT_BODY);
        UIManager.put("ToolTip.background", INK);
        UIManager.put("ToolTip.foreground", BG_PAPER);
        UIManager.put("ToolTip.font", FONT_SMALL);
    }

    /**
     * LabelUI kustom agar Google Sans dirender dengan antialiasing + fractional metrics
     * dan lebar preferensi selalu cukup tanpa memotong huruf terakhir pada JLabel.
     */
    public static class OmaLabelUI extends BasicLabelUI {
        private static final OmaLabelUI INSTANCE = new OmaLabelUI();

        public static ComponentUI createUI(JComponent c) {
            return INSTANCE;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            if (g instanceof Graphics2D) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            }
            super.paint(g, c);
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            if (d == null) {
                return null;
            }
            if (c instanceof JLabel) {
                String text = ((JLabel) c).getText();
                if (text != null && !text.isEmpty() && !text.regionMatches(true, 0, "<html", 0, 5)) {
                    return new Dimension(d.width + 6, d.height);
                }
            }
            return d;
        }
    }
}
