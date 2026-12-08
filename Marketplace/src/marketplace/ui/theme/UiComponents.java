package marketplace.ui.theme;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Komponen Swing kustom OmaMarketplace dengan interaksi jelas (cursor pointer, hover, pressed,
 * disabled, keyboard focus ring), motif garis editorial, dan tampilan state (empty/loading/error).
 */
public final class UiComponents {

    public enum ButtonVariant {
        PRIMARY_ACCENT,
        PRIMARY_FOREST,
        SECONDARY,
        DANGER,
        GHOST
    }

    private UiComponents() {
    }

    /**
     * Monogram tipografi OmaMarketplace ("OM") berbentuk kotak sudut 8px sebagai identitas aplikasi.
     */
    public static JComponent buatMonogramLogo(int ukuran, Color latar, Color teks) {
        JPanel box = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(latar);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(teks);
                g2.setFont(OmaTheme.FONT_BRAND.deriveFont((float) Math.round(ukuran * 0.42)));
                FontMetrics fm = g2.getFontMetrics();
                String monogram = "OM";
                int x = (getWidth() - fm.stringWidth(monogram)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(monogram, x, y);
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setPreferredSize(new Dimension(ukuran, ukuran));
        box.setMinimumSize(new Dimension(ukuran, ukuran));
        box.setMaximumSize(new Dimension(ukuran, ukuran));
        return box;
    }

    /**
     * Header halaman bergaya editorial dengan judul serif, deskripsi singkat, dan motif garis ganda.
     */
    public static JPanel buatHeaderHalaman(String judul, String subjudul, JComponent aksiKanan) {
        JPanel wrapper = new JPanel(new BorderLayout(16, 0));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(0, 0, 14, 0));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(OmaTheme.FONT_TITLE);
        lblJudul.setForeground(OmaTheme.INK);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(subjudul);
        lblSub.setFont(OmaTheme.FONT_SUBTITLE);
        lblSub.setForeground(OmaTheme.MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        kiri.add(lblJudul);
        kiri.add(Box.createVerticalStrut(4));
        kiri.add(lblSub);

        wrapper.add(kiri, BorderLayout.CENTER);
        if (aksiKanan != null) {
            JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            kanan.setOpaque(false);
            kanan.add(aksiKanan);
            wrapper.add(kanan, BorderLayout.EAST);
        }

        // Motif identitas: garis editorial ganda di bagian bawah header
        JPanel kontainer = new JPanel(new BorderLayout());
        kontainer.setOpaque(false);
        kontainer.add(wrapper, BorderLayout.CENTER);
        kontainer.add(buatGarisEditorial(), BorderLayout.SOUTH);
        return kontainer;
    }

    public static JComponent buatGarisEditorial() {
        JPanel garis = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(OmaTheme.FOREST);
                g.fillRect(0, 0, Math.min(84, getWidth()), 2);
                g.setColor(OmaTheme.BORDER);
                g.fillRect(0, 4, getWidth(), 1);
            }
        };
        garis.setOpaque(false);
        garis.setPreferredSize(new Dimension(100, 6));
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        return garis;
    }

    /**
     * Panel kartu kertas dengan border tipis dan sudut membulat 10px.
     */
    public static class PaperCard extends JPanel {
        private Color fillColor = OmaTheme.BG_PAPER;
        private Color borderColor = OmaTheme.BORDER;
        private int radius = OmaTheme.RADIUS_CARD;

        public PaperCard() {
            this(new BorderLayout());
        }

        public PaperCard(java.awt.LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        public void setFillColor(Color fillColor) {
            this.fillColor = fillColor;
            repaint();
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        public void setRadius(int radius) {
            this.radius = radius;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tombol kustom dengan state hover, pressed, disabled, cursor pointer, dan focus ring keyboard.
     */
    public static class ActionButton extends JButton {
        private final ButtonVariant variant;
        private boolean hovered = false;
        private boolean pressed = false;

        public ActionButton(String teks, ButtonVariant variant) {
            super(teks);
            this.variant = variant;
            setFont(OmaTheme.FONT_BODY_BOLD);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setMargin(new Insets(9, 16, 9, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setHorizontalAlignment(SwingConstants.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        pressed = true;
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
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

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            setCursor(Cursor.getPredefinedCursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(d.width + 6, 72), Math.max(d.height, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg;
            Color fg;
            Color brd;

            if (!isEnabled()) {
                bg = OmaTheme.DISABLED_BG;
                fg = OmaTheme.DISABLED_FG;
                brd = OmaTheme.BORDER;
            } else {
                switch (variant) {
                    case PRIMARY_ACCENT:
                        bg = pressed ? OmaTheme.TERRACOTTA_PRESSED
                                : (hovered ? OmaTheme.TERRACOTTA_HOVER : OmaTheme.TERRACOTTA);
                        fg = OmaTheme.BG_PAPER;
                        brd = bg;
                        break;
                    case PRIMARY_FOREST:
                        bg = pressed ? OmaTheme.FOREST_PRESSED
                                : (hovered ? OmaTheme.FOREST_HOVER : OmaTheme.FOREST);
                        fg = OmaTheme.BG_PAPER;
                        brd = bg;
                        break;
                    case DANGER:
                        bg = pressed ? new Color(0xF0, 0xC6, 0xC6)
                                : (hovered ? new Color(0xF8, 0xD8, 0xD8) : OmaTheme.DANGER_BG);
                        fg = OmaTheme.DANGER_FG;
                        brd = OmaTheme.DANGER_BORDER;
                        break;
                    case GHOST:
                        bg = pressed ? OmaTheme.BG_SUBTLE
                                : (hovered ? new Color(0xF1, 0xEC, 0xE2) : new Color(0, 0, 0, 0));
                        fg = OmaTheme.FOREST;
                        brd = hovered ? OmaTheme.BORDER : new Color(0, 0, 0, 0);
                        break;
                    case SECONDARY:
                    default:
                        bg = pressed ? OmaTheme.BG_SUBTLE
                                : (hovered ? new Color(0xF5, 0xF1, 0xE8) : OmaTheme.BG_PAPER);
                        fg = OmaTheme.INK;
                        brd = hovered ? OmaTheme.FOREST : OmaTheme.BORDER_STRONG;
                        break;
                }
            }

            int r = OmaTheme.RADIUS_CONTROL;
            if (bg.getAlpha() > 0) {
                g2.setColor(bg);
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, r, r);
            }
            if (brd.getAlpha() > 0) {
                g2.setColor(brd);
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, r, r);
            }

            if (isFocusOwner() && isEnabled()) {
                g2.setColor(variant == ButtonVariant.PRIMARY_ACCENT ? OmaTheme.FOREST : OmaTheme.TERRACOTTA);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, r + 2, r + 2);
            }

            g2.setColor(fg);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String teks = getText() == null ? "" : getText();
            int x = (getWidth() - fm.stringWidth(teks)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(teks, x, y);
            g2.dispose();
        }
    }

    /**
     * Tag status fungsional berbentuk kotak sudut kecil (4px) untuk status pesanan, stok, atau jenis produk.
     */
    public static JLabel buatTagStatus(String teks, Color bg, Color fg, Color border) {
        JLabel tag = new JLabel(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, OmaTheme.RADIUS_TAG, OmaTheme.RADIUS_TAG);
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, OmaTheme.RADIUS_TAG, OmaTheme.RADIUS_TAG);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tag.setOpaque(false);
        tag.setForeground(fg);
        tag.setFont(OmaTheme.FONT_LABEL);
        tag.setBorder(new EmptyBorder(3, 8, 3, 8));
        return tag;
    }

    public static JLabel buatTagStatusTransaksi(String status) {
        if ("SELESAI".equalsIgnoreCase(status) || "DIBAYAR".equalsIgnoreCase(status)) {
            return buatTagStatus(status, OmaTheme.SUCCESS_BG, OmaTheme.SUCCESS_FG, OmaTheme.SUCCESS_BORDER);
        }
        if ("DIPROSES".equalsIgnoreCase(status) || "MENUNGGU".equalsIgnoreCase(status)) {
            return buatTagStatus(status, OmaTheme.WARNING_BG, OmaTheme.WARNING_FG, OmaTheme.WARNING_BORDER);
        }
        return buatTagStatus(status, OmaTheme.DANGER_BG, OmaTheme.DANGER_FG, OmaTheme.DANGER_BORDER);
    }

    public static JTextField buatTextField(int kolom) {
        JTextField field = new JTextField(kolom);
        gayaInput(field);
        return field;
    }

    public static JPasswordField buatPasswordField(int kolom) {
        JPasswordField field = new JPasswordField(kolom);
        gayaInput(field);
        return field;
    }

    public static JTextArea buatTextArea(int baris, int kolom) {
        JTextArea area = new JTextArea(baris, kolom);
        area.setFont(OmaTheme.FONT_BODY);
        area.setForeground(OmaTheme.INK);
        area.setBackground(OmaTheme.BG_PAPER);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setCaretColor(OmaTheme.FOREST);
        Border normal = new CompoundBorder(new LineBorder(OmaTheme.BORDER_STRONG, 1), new EmptyBorder(8, 10, 8, 10));
        Border fokus = new CompoundBorder(new LineBorder(OmaTheme.TERRACOTTA, 2), new EmptyBorder(7, 9, 7, 9));
        area.setBorder(normal);
        area.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                area.setBorder(fokus);
            }

            @Override
            public void focusLost(FocusEvent e) {
                area.setBorder(normal);
            }
        });
        return area;
    }

    public static <T> JComboBox<T> buatComboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(OmaTheme.FONT_BODY);
        combo.setBackground(OmaTheme.BG_PAPER);
        combo.setForeground(OmaTheme.INK);
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 36));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return combo;
    }

    public static void gayaInput(JComponent field) {
        field.setFont(OmaTheme.FONT_BODY);
        field.setForeground(OmaTheme.INK);
        field.setBackground(OmaTheme.BG_PAPER);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 36));
        Border normal = new CompoundBorder(new LineBorder(OmaTheme.BORDER_STRONG, 1), new EmptyBorder(6, 10, 6, 10));
        Border fokus = new CompoundBorder(new LineBorder(OmaTheme.TERRACOTTA, 2), new EmptyBorder(5, 9, 5, 9));
        field.setBorder(normal);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(fokus);
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normal);
            }
        });
    }

    public static JPanel buatGrupForm(String label, JComponent input) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(OmaTheme.FONT_LABEL);
        lbl.setForeground(OmaTheme.INK);
        lbl.setLabelFor(input);
        panel.add(lbl, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Banner pesan inline untuk error state, sukses, atau informasi.
     */
    public static class InlineBanner extends JPanel {
        private final JLabel lblPesan = new JLabel();

        public InlineBanner() {
            super(new BorderLayout());
            setBorder(new EmptyBorder(9, 12, 9, 12));
            lblPesan.setFont(OmaTheme.FONT_SMALL);
            add(lblPesan, BorderLayout.CENTER);
            setVisible(false);
        }

        public void tampilkanError(String pesan) {
            setBackground(OmaTheme.DANGER_BG);
            setBorder(new CompoundBorder(new LineBorder(OmaTheme.DANGER_BORDER, 1), new EmptyBorder(8, 12, 8, 12)));
            lblPesan.setForeground(OmaTheme.DANGER_FG);
            lblPesan.setText("Perhatian: " + pesan);
            setVisible(true);
            revalidate();
            repaint();
        }

        public void tampilkanSukses(String pesan) {
            setBackground(OmaTheme.SUCCESS_BG);
            setBorder(new CompoundBorder(new LineBorder(OmaTheme.SUCCESS_BORDER, 1), new EmptyBorder(8, 12, 8, 12)));
            lblPesan.setForeground(OmaTheme.SUCCESS_FG);
            lblPesan.setText(pesan);
            setVisible(true);
            revalidate();
            repaint();
        }

        public void tampilkanInfo(String pesan) {
            setBackground(OmaTheme.INFO_BG);
            setBorder(new CompoundBorder(new LineBorder(OmaTheme.INFO_BORDER, 1), new EmptyBorder(8, 12, 8, 12)));
            lblPesan.setForeground(OmaTheme.INFO_FG);
            lblPesan.setText(pesan);
            setVisible(true);
            revalidate();
            repaint();
        }

        public void sembunyikan() {
            setVisible(false);
        }
    }

    /**
     * Panel state terpadu untuk Empty State, Loading State, dan Error State (memenuhi R-27).
     */
    public static JPanel buatStatePanel(String judul, String deskripsi, String labelTombol, Runnable aksiTombol) {
        PaperCard card = new PaperCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 28, 32, 28));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(OmaTheme.FONT_SECTION);
        lblJudul.setForeground(OmaTheme.INK);
        lblJudul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html><div style='text-align:center; width:340px;'>" + deskripsi + "</div></html>");
        lblDesc.setFont(OmaTheme.FONT_BODY);
        lblDesc.setForeground(OmaTheme.MUTED);
        lblDesc.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(lblJudul);
        card.add(Box.createVerticalStrut(8));
        card.add(lblDesc);

        if (labelTombol != null && aksiTombol != null) {
            ActionButton btn = new ActionButton(labelTombol, ButtonVariant.SECONDARY);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.addActionListener(e -> aksiTombol.run());
            card.add(Box.createVerticalStrut(16));
            card.add(btn);
        }
        card.add(Box.createVerticalGlue());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(16, 0, 16, 0));
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    public static void gayaTabel(JTable tabel) {
        tabel.setFont(OmaTheme.FONT_BODY);
        tabel.setForeground(OmaTheme.INK);
        tabel.setBackground(OmaTheme.BG_PAPER);
        tabel.setRowHeight(36);
        tabel.setShowHorizontalLines(true);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(OmaTheme.BG_SUBTLE);
        tabel.setSelectionBackground(OmaTheme.FOREST_SOFT);
        tabel.setSelectionForeground(OmaTheme.INK);
        tabel.setFillsViewportHeight(true);

        JTableHeader header = tabel.getTableHeader();
        header.setFont(OmaTheme.FONT_LABEL);
        header.setBackground(OmaTheme.BG_SUBTLE);
        header.setForeground(OmaTheme.INK);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? OmaTheme.BG_PAPER : new Color(0xFA, 0xF8, 0xF3));
                    setForeground(OmaTheme.INK);
                }
                return this;
            }
        };
        tabel.setDefaultRenderer(Object.class, cellRenderer);
    }

    public static JScrollPane buatScrollPane(Component konten) {
        JScrollPane scroll = new JScrollPane(konten);
        scroll.setBorder(BorderFactory.createLineBorder(OmaTheme.BORDER, 1));
        scroll.getViewport().setBackground(OmaTheme.BG_PAPER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /**
     * Teks multi-baris read-only yang otomatis membungkus sesuai lebar wadah tanpa terpotong.
     */
    public static JTextArea buatTeksBungkus(String teks, java.awt.Font font, Color warna) {
        JTextArea area = new JTextArea(teks);
        area.setFont(font);
        area.setForeground(warna);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        return area;
    }

    /**
     * Panel yang selalu mengikuti lebar viewport JScrollPane agar tidak memunculkan scrollbar horizontal.
     */
    public static class ScrollableTrackPanel extends JPanel implements javax.swing.Scrollable {
        public ScrollableTrackPanel(java.awt.LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    public static void pasangShortcutEscape(JDialog dialog) {
        dialog.getRootPane().registerKeyboardAction(
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        dialog.dispose();
                    }
                },
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }
}
