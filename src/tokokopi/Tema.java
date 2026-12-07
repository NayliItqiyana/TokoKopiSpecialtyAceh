package tokokopi;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.TexturePaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Tema tampilan "Kopi Gayo Aceh": palet warna cokelat kopi dan emas, motif latar
 * (biji kopi dan belah ketupat), pita "pucuk rebung" khas ornamen Aceh, serta komponen
 * bergaya (tombol, tabel, tab). Class ini hanya mengurus tampilan, tidak ada logika toko.
 */
public final class Tema {

    /** Cokelat paling gelap, seperti espresso. */
    public static final Color ESPRESSO = new Color(0x2B1810);
    /** Cokelat tua. */
    public static final Color BROWN = new Color(0x4E2F1D);
    /** Cokelat sedang, seperti mocha. */
    public static final Color MOCHA = new Color(0x6F4A32);
    /** Cokelat karamel. */
    public static final Color CARAMEL = new Color(0xB07A45);
    /** Emas khas ornamen Aceh. */
    public static final Color GOLD = new Color(0xD4A24C);
    /** Krem terang untuk latar. */
    public static final Color CREAM = new Color(0xF6EBDD);
    /** Krem susu yang sedikit lebih gelap. */
    public static final Color LATTE = new Color(0xEADBC6);
    /** Putih kertas hangat untuk tabel dan kartu. */
    public static final Color PAPER = new Color(0xFFF9F0);
    /** Merah bata untuk pesan kesalahan dan tombol hapus. */
    public static final Color RED = new Color(0x9E2A1F);

    private static final Color GARIS = new Color(0xD9C3A5);
    private static final Color SELEKSI = new Color(0x8B5A36);
    private static final int UBIN = 72;
    private static BufferedImage ubinLatar;

    private Tema() {
    }

    /** Gaya tombol. */
    public enum Gaya {
        /** Cokelat, untuk aksi biasa. */
        UTAMA,
        /** Emas, untuk aksi terpenting (login, checkout, terima). */
        EMAS,
        /** Merah bata, untuk aksi menghapus. */
        BAHAYA,
        /** Krem berbingkai karamel, untuk aksi pendukung. */
        SEKUNDER,
        /** Hanya bingkai emas, untuk latar gelap (tombol logout). */
        GARIS_EMAS
    }

    /**
     * Memasang look and feel Nimbus dengan warna kopi. Panggil sekali sebelum membuat jendela.
     */
    public static void pasang() {
        UIManager.put("nimbusBase", MOCHA);
        UIManager.put("nimbusBlueGrey", new Color(0xB59A7E));
        UIManager.put("control", CREAM);
        UIManager.put("nimbusLightBackground", PAPER);
        UIManager.put("text", ESPRESSO);
        UIManager.put("nimbusSelectionBackground", CARAMEL);
        UIManager.put("nimbusSelectedText", Color.WHITE);
        UIManager.put("nimbusFocus", GOLD);
        UIManager.put("nimbusOrange", GOLD);
        UIManager.put("info", PAPER);
        UIManager.put("defaultFont", new FontUIResource(Font.SANS_SERIF, Font.PLAIN, 14));
        try {
            for (UIManager.LookAndFeelInfo i : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(i.getName())) {
                    UIManager.setLookAndFeel(i.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // jika Nimbus tidak ada, pakai tampilan bawaan Swing
        }
        UIManager.put("Panel.background", CREAM);
        UIManager.put("OptionPane.background", CREAM);
        UIManager.put("TabbedPane.tabsOpaque", Boolean.TRUE);
    }

    private static void halus(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // ------------------------------------------------------------ gambar dasar

    /** Menggambar sebuah biji kopi dengan garis tengah berbentuk S. */
    private static void biji(Graphics2D g, double cx, double cy, double panjang, double putar,
            Color isi, Color garis) {
        double lebar = panjang * 0.72;
        AffineTransform lama = g.getTransform();
        g.translate(cx, cy);
        g.rotate(putar);
        g.setColor(isi);
        g.fill(new Ellipse2D.Double(-panjang / 2, -lebar / 2, panjang, lebar));
        g.setColor(garis);
        g.setStroke(new BasicStroke((float) Math.max(1.0, panjang / 11), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        Path2D p = new Path2D.Double();
        p.moveTo(-panjang * 0.36, 0);
        p.curveTo(-panjang * 0.12, -lebar * 0.34, panjang * 0.12, lebar * 0.34, panjang * 0.36, 0);
        g.draw(p);
        g.setTransform(lama);
    }

    /**
     * Ikon aplikasi: biji kopi emas di dalam lingkaran cokelat bercincin emas.
     *
     * @param ukuran sisi gambar dalam piksel
     * @return gambar ikon
     */
    public static Image ikon(int ukuran) {
        BufferedImage img = new BufferedImage(ukuran, ukuran, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        halus(g);
        double s = ukuran;
        g.setPaint(new GradientPaint(0, 0, MOCHA, 0, ukuran, ESPRESSO));
        g.fill(new Ellipse2D.Double(s * 0.02, s * 0.02, s * 0.96, s * 0.96));
        g.setColor(GOLD);
        g.setStroke(new BasicStroke((float) (s * 0.045)));
        g.draw(new Ellipse2D.Double(s * 0.08, s * 0.08, s * 0.84, s * 0.84));
        biji(g, s / 2, s / 2, s * 0.56, -0.6, GOLD, ESPRESSO);
        g.dispose();
        return img;
    }

    private static synchronized BufferedImage ubin() {
        if (ubinLatar == null) {
            BufferedImage img = new BufferedImage(UBIN, UBIN, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            halus(g);
            double t = UBIN;
            g.setColor(new Color(176, 122, 69, 36));
            g.setStroke(new BasicStroke(1f));
            g.draw(belahKetupat(t / 2, t / 2, t / 2));
            g.draw(belahKetupat(t / 2, t / 2, t * 0.30));
            biji(g, t / 2, t / 2, 17, -0.6, new Color(111, 74, 50, 46), new Color(246, 235, 221, 170));
            g.setColor(new Color(212, 162, 76, 80));
            double[][] sudut = {{0, 0}, {t, 0}, {0, t}, {t, t}};
            for (double[] c : sudut) {
                g.fill(new Ellipse2D.Double(c[0] - 2.5, c[1] - 2.5, 5, 5));
            }
            g.dispose();
            ubinLatar = img;
        }
        return ubinLatar;
    }

    private static Path2D belahKetupat(double cx, double cy, double r) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy - r);
        p.lineTo(cx + r, cy);
        p.lineTo(cx, cy + r);
        p.lineTo(cx - r, cy);
        p.closePath();
        return p;
    }

    /** Menggambar deretan segitiga "pucuk rebung" (ornamen tradisional Aceh/Melayu). */
    private static void pucukRebung(Graphics2D g, int lebar, int y, int tinggi, Color emas, Color dasar) {
        int alas = (int) Math.round(tinggi * 1.5);
        for (int x = 0; x < lebar; x += alas) {
            Path2D luar = new Path2D.Double();
            luar.moveTo(x, y + tinggi);
            luar.lineTo(x + alas / 2.0, y);
            luar.lineTo(x + alas, y + tinggi);
            luar.closePath();
            g.setColor(emas);
            g.fill(luar);
            double d = tinggi * 0.45;
            Path2D dalam = new Path2D.Double();
            dalam.moveTo(x + alas / 2.0 - d * 0.75, y + tinggi);
            dalam.lineTo(x + alas / 2.0, y + tinggi - d);
            dalam.lineTo(x + alas / 2.0 + d * 0.75, y + tinggi);
            dalam.closePath();
            g.setColor(dasar);
            g.fill(dalam);
        }
    }

    private static void tengah(Graphics2D g, String teks, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(teks, cx - fm.stringWidth(teks) / 2, y);
    }

    // ---------------------------------------------------------------- panel

    /**
     * Panel dengan latar krem bermotif biji kopi dan belah ketupat.
     *
     * @param layout tata letak panel
     * @return panel bermotif
     */
    public static JPanel panelLatar(LayoutManager layout) {
        return new PanelLatar(layout);
    }

    private static class PanelLatar extends JPanel {
        private static final long serialVersionUID = 1L;

        PanelLatar(LayoutManager layout) {
            super(layout);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, CREAM, 0, getHeight(), LATTE));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setPaint(new TexturePaint(ubin(), new Rectangle(0, 0, UBIN, UBIN)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    /** Panel kepala jendela: gradasi espresso ke cokelat dengan biji kopi samar di kanan. */
    public static class PanelHeader extends JPanel {
        private static final long serialVersionUID = 1L;

        /**
         * @param layout tata letak panel
         */
        public PanelHeader(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 16, 10, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            halus(g2);
            g2.setPaint(new GradientPaint(0, 0, ESPRESSO, getWidth(), 0, BROWN));
            g2.fillRect(0, 0, getWidth(), getHeight());
            int h = getHeight();
            biji(g2, getWidth() - 150, h * 0.55, 54, 0.5, new Color(212, 162, 76, 26), new Color(43, 24, 16, 60));
            biji(g2, getWidth() - 260, h * 0.35, 34, -0.4, new Color(212, 162, 76, 20), new Color(43, 24, 16, 60));
            biji(g2, getWidth() - 340, h * 0.70, 26, 0.9, new Color(212, 162, 76, 16), new Color(43, 24, 16, 60));
            g2.dispose();
        }
    }

    /**
     * Pita ornamen "pucuk rebung" setinggi 14 piksel, biasanya dipasang di bawah header.
     *
     * @return komponen pita
     */
    public static JComponent pita() {
        return new Pita();
    }

    private static class Pita extends JComponent {
        private static final long serialVersionUID = 1L;
        private static final Color DASAR = new Color(0x1F110B);

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(10, 14);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            halus(g2);
            g2.setColor(DASAR);
            g2.fillRect(0, 0, getWidth(), getHeight());
            pucukRebung(g2, getWidth(), 2, getHeight() - 2, GOLD, DASAR);
            g2.dispose();
        }
    }

    /** Panel merek di sisi kiri halaman login. */
    public static class PanelMerek extends JPanel {
        private static final long serialVersionUID = 1L;

        public PanelMerek() {
            setOpaque(true);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(340, 500);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            halus(g2);
            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;
            g2.setPaint(new GradientPaint(0, 0, ESPRESSO, 0, h, new Color(0x3A2214)));
            g2.fillRect(0, 0, w, h);

            Color samar = new Color(212, 162, 76, 22);
            Color retak = new Color(43, 24, 16, 70);
            biji(g2, 48, 150, 70, 0.6, samar, retak);
            biji(g2, w - 40, 220, 90, -0.5, samar, retak);
            biji(g2, 60, 420, 80, -0.3, samar, retak);
            biji(g2, w - 70, 90, 46, 0.9, samar, retak);
            biji(g2, w - 60, 430, 56, 0.4, samar, retak);

            g2.drawImage(ikon(124), cx - 62, 56, 124, 124, null);

            g2.setColor(GOLD);
            g2.setFont(getFont().deriveFont(Map.of(TextAttribute.TRACKING, 0.35f)).deriveFont(Font.BOLD, 14f));
            tengah(g2, "TOKO KOPI", cx, 228);

            g2.setColor(CREAM);
            g2.setFont(new Font(Font.SERIF, Font.BOLD, 36));
            tengah(g2, "Specialty Aceh", cx, 272);

            g2.setColor(GOLD);
            g2.fillRect(cx - 30, 292, 60, 3);

            g2.setColor(CREAM);
            g2.setFont(new Font(Font.SERIF, Font.PLAIN, 17));
            tengah(g2, "Kopi Gayo  ·  Ulee Kareng", cx, 328);

            g2.setColor(new Color(0xD8C3A5));
            g2.setFont(new Font(Font.SERIF, Font.ITALIC, 14));
            tengah(g2, "Dari dataran tinggi Gayo,", cx, 366);
            tengah(g2, "Takengon, Aceh Tengah", cx, 386);

            pucukRebung(g2, w, h - 22, 22, GOLD, new Color(0x3A2214));
            g2.dispose();
        }
    }

    /** Panel kartu putih kertas dengan sudut membulat, bayangan halus, dan garis emas di atas. */
    public static class Kartu extends JPanel {
        private static final long serialVersionUID = 1L;

        /**
         * @param layout tata letak isi kartu
         */
        public Kartu(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(30, 36, 30, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            halus(g2);
            int w = getWidth();
            int h = getHeight();
            for (int i = 6; i >= 1; i--) {
                g2.setColor(new Color(43, 24, 16, 9));
                g2.fillRoundRect(6 - i, 4 - i + 4, w - 12 + 2 * i, h - 12 + 2 * i, 20 + i, 20 + i);
            }
            RoundRectangle2D kartu = new RoundRectangle2D.Double(6, 4, w - 12, h - 12, 20, 20);
            g2.setColor(PAPER);
            g2.fill(kartu);
            g2.setClip(kartu);
            g2.setPaint(new GradientPaint(0, 0, GOLD, w, 0, CARAMEL));
            g2.fillRect(6, 4, w - 12, 6);
            g2.setClip(null);
            g2.setColor(GARIS);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(kartu);
            g2.dispose();
        }
    }

    // --------------------------------------------------------------- tombol

    /**
     * Membuat tombol bergaya {@link Gaya#UTAMA}.
     *
     * @param teks tulisan pada tombol
     * @return tombol
     */
    public static JButton tombol(String teks) {
        return new TombolKopi(teks, Gaya.UTAMA);
    }

    /**
     * Membuat tombol dengan gaya tertentu.
     *
     * @param teks tulisan pada tombol
     * @param gaya gaya tampilan
     * @return tombol
     */
    public static JButton tombol(String teks, Gaya gaya) {
        return new TombolKopi(teks, gaya);
    }

    private static class TombolKopi extends JButton {
        private static final long serialVersionUID = 1L;
        private final transient Gaya gaya;
        private boolean hover;

        TombolKopi(String teks, Gaya gaya) {
            super(teks);
            this.gaya = gaya;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(getFont().deriveFont(Font.BOLD, 13.5f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 20, 9, 20));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            halus(g2);
            int w = getWidth();
            int h = getHeight();
            boolean tekan = getModel().isPressed();
            Color atas;
            Color bawah;
            Color teks;
            Color bingkai = null;
            switch (gaya) {
                case EMAS:
                    atas = tekan ? new Color(0xB7821F) : hover ? new Color(0xF0C873) : new Color(0xE6B85C);
                    bawah = tekan ? new Color(0x9C6D15) : hover ? new Color(0xD79B3A) : new Color(0xC98F2F);
                    teks = ESPRESSO;
                    break;
                case BAHAYA:
                    atas = tekan ? new Color(0x7A1F15) : hover ? new Color(0xC24535) : new Color(0xB23A2B);
                    bawah = tekan ? new Color(0x601810) : hover ? new Color(0x9A2C20) : new Color(0x8A241A);
                    teks = Color.WHITE;
                    break;
                case SEKUNDER:
                    atas = tekan ? new Color(0xD9C3A5) : hover ? new Color(0xF1E3CC) : PAPER;
                    bawah = tekan ? new Color(0xCDB391) : hover ? new Color(0xE0CBAC) : LATTE;
                    teks = BROWN;
                    bingkai = CARAMEL;
                    break;
                case GARIS_EMAS:
                    atas = hover ? new Color(212, 162, 76, 60) : new Color(0, 0, 0, 0);
                    bawah = atas;
                    teks = GOLD;
                    bingkai = GOLD;
                    break;
                default:
                    atas = tekan ? new Color(0x3A2214) : hover ? new Color(0x85593B) : MOCHA;
                    bawah = tekan ? ESPRESSO : hover ? new Color(0x5C3924) : BROWN;
                    teks = CREAM;
                    break;
            }
            if (!isEnabled()) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            }
            RoundRectangle2D bentuk = new RoundRectangle2D.Double(0.5, 0.5, w - 1.5, h - 1.5, 14, 14);
            g2.setPaint(new GradientPaint(0, 0, atas, 0, h, bawah));
            g2.fill(bentuk);
            if (bingkai != null) {
                g2.setColor(bingkai);
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(bentuk);
            }
            g2.setColor(teks);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                    (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // --------------------------------------------------------------- tab

    private static class TabKopi extends BasicTabbedPaneUI {

        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(8, 24, 8, 24);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(10, 14, 0, 14);
            contentBorderInsets = new Insets(4, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
                boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            halus(g2);
            int atasY = isSelected ? y : y + 5;
            g2.clipRect(x, atasY, w, y + h + 1 - atasY);
            if (isSelected) {
                g2.setPaint(new GradientPaint(0, y, MOCHA, 0, y + h, BROWN));
            } else {
                g2.setPaint(new GradientPaint(0, y, new Color(0xE4D0B4), 0, y + h, new Color(0xD3BB9A)));
            }
            g2.fillRoundRect(x + 2, atasY, w - 4, h + 16, 16, 16);
            g2.dispose();
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
                boolean isSelected) {
            // tanpa bingkai
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex,
                Rectangle iconRect, Rectangle textRect, boolean isSelected) {
            // tanpa penanda fokus
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics, int tabIndex,
                String title, Rectangle textRect, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            halus(g2);
            g2.setFont(font);
            g2.setColor(isSelected ? CREAM : BROWN);
            g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            g2.dispose();
        }

        @Override
        protected void paintContentBorderTopEdge(Graphics g, int tabPlacement, int selectedIndex, int x, int y,
                int w, int h) {
            g.setColor(GOLD);
            g.fillRect(x, y, w, 3);
        }

        @Override
        protected void paintContentBorderLeftEdge(Graphics g, int tabPlacement, int selectedIndex, int x, int y,
                int w, int h) {
            // tanpa bingkai
        }

        @Override
        protected void paintContentBorderBottomEdge(Graphics g, int tabPlacement, int selectedIndex, int x, int y,
                int w, int h) {
            // tanpa bingkai
        }

        @Override
        protected void paintContentBorderRightEdge(Graphics g, int tabPlacement, int selectedIndex, int x, int y,
                int w, int h) {
            // tanpa bingkai
        }
    }

    // -------------------------------------------------------------- tabel

    private static class RenderBaris extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private static final Color GENAP = new Color(0xF6EAD8);

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setOpaque(true);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setBackground(isSelected ? SELEKSI : (row % 2 == 0 ? PAPER : GENAP));
            setForeground(isSelected ? Color.WHITE : ESPRESSO);
            setHorizontalAlignment(value instanceof Number ? RIGHT : LEFT);
            return this;
        }
    }

    private static class RenderHeader extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setOpaque(true);
            setBackground(BROWN);
            setForeground(CREAM);
            setFont(getFont().deriveFont(Font.BOLD));
            setHorizontalAlignment(LEFT);
            setBorder(new CompoundBorder(new MatteBorder(0, 0, 3, 0, GOLD), new EmptyBorder(0, 10, 0, 10)));
            return this;
        }
    }

    /** Lebar relatif kolom berdasarkan namanya: ID/angka sempit, nama dan detail lebar. */
    private static int bobotKolom(String nama) {
        switch (nama) {
            case "ID":
            case "Stok":
            case "Jumlah":
                return 1;
            case "Nama":
            case "Barang":
                return 5;
            case "Detail":
            case "Pelanggan":
                return 4;
            default:
                return 2;
        }
    }

    /**
     * Memberi tabel tampilan kopi: baris belang krem, header cokelat bergaris emas.
     *
     * @param t tabel yang dihias
     */
    public static void hiasTabel(JTable t) {
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(PAPER);
        t.setForeground(ESPRESSO);
        t.setSelectionBackground(SELEKSI);
        t.setSelectionForeground(Color.WHITE);
        t.setFillsViewportHeight(true);
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(60 * bobotKolom(t.getColumnName(i)));
        }
        RenderBaris baris = new RenderBaris();
        t.setDefaultRenderer(Object.class, baris);
        t.setDefaultRenderer(Number.class, baris);
        t.setDefaultRenderer(Integer.class, baris);
        t.setDefaultRenderer(Long.class, baris);
        JTableHeader h = t.getTableHeader();
        h.setDefaultRenderer(new RenderHeader());
        h.setPreferredSize(new Dimension(0, 34));
        h.setReorderingAllowed(false);
    }

    // ------------------------------------------------------------ rapikan

    /**
     * Menerapkan tema ke komponen dan seluruh isinya: panel dibuat transparan agar motif latar
     * terlihat, tab, tabel, scroll, dan area teks diberi warna kopi. Panggil setelah isi jendela dibuat.
     *
     * @param akar komponen paling luar yang akan dirapikan
     */
    public static void rapikan(Component akar) {
        terapkan(akar);
        if (akar instanceof Container) {
            for (Component anak : ((Container) akar).getComponents()) {
                rapikan(anak);
            }
        }
    }

    private static void terapkan(Component k) {
        if (k instanceof JTabbedPane) {
            JTabbedPane tabs = (JTabbedPane) k;
            tabs.setOpaque(false);
            tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 14f));
            tabs.setUI(new TabKopi());
        } else if (k instanceof JSplitPane) {
            JSplitPane s = (JSplitPane) k;
            s.setOpaque(false);
            s.setBorder(null);
            s.setDividerSize(10);
        } else if (k instanceof JTable) {
            hiasTabel((JTable) k);
        } else if (k instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) k;
            sp.setOpaque(false);
            sp.getViewport().setBackground(PAPER);
            sp.setBorder(BorderFactory.createLineBorder(GARIS));
        } else if (k instanceof JTextArea) {
            k.setBackground(PAPER);
            k.setForeground(ESPRESSO);
        } else if (k instanceof JPanel) {
            ((JPanel) k).setOpaque(false);
        }
    }
}
