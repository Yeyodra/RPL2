package view;

import model.Game;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;
import service.GameService;
import service.ReportService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * VIEW - jendela utama (Swing) dengan tema Obsidian Slate & Emerald.
 *  - "Home"        : card carousel "HOT NOW" + Sorotan Game Terpilih.
 *  - "Kelola Game" : tabel + form CRUD.
 */
@Component
@Lazy
public class MainFrame extends JFrame {

    private static final int PER_PAGE = 4;
    private static final int GAP = 14;

    // ---- Palet Obsidian Slate & Emerald (Atelier HANDOFF.md) ----
    private static final Color BG = new Color(15, 18, 22);                  // #0F1216
    private static final Color WELL = new Color(20, 24, 31);                // #14181F
    private static final Color PANEL = new Color(26, 32, 41);               // #1A2029
    private static final Color CONTROL = new Color(35, 43, 54);             // #232B36
    private static final Color ZEBRA = new Color(23, 28, 36);               // #171C24
    private static final Color ROW_SELECTED = new Color(21, 44, 38);        // #152C26
    private static final Color BORDER = new Color(40, 49, 62);              // #28313E
    private static final Color BORDER_STRONG = new Color(59, 72, 92);       // #3B485C
    private static final Color INK_PRIMARY = new Color(241, 245, 249);      // #F1F5F9
    private static final Color INK_SECONDARY = new Color(168, 181, 199);    // #A8B5C7
    private static final Color INK_MUTED = new Color(133, 148, 168);        // #8594A8
    private static final Color EMERALD = new Color(34, 197, 139);           // #22C58B
    private static final Color EMERALD_BRIGHT = new Color(52, 211, 153);    // #34D399
    private static final Color EMERALD_ON_PRIMARY = new Color(7, 26, 19);   // #071A13
    private static final Color EMERALD_SOFT_BG = new Color(18, 43, 36);     // #122B24
    private static final Color EMERALD_SOFT_INK = new Color(92, 225, 176);  // #5CE1B0
    private static final Color SKY_BG = new Color(21, 40, 59);              // #15283B
    private static final Color SKY_INK = new Color(124, 196, 250);          // #7CC4FA
    private static final Color AMBER_BG = new Color(45, 35, 20);            // #2D2314
    private static final Color AMBER_INK = new Color(244, 199, 107);        // #F4C76B
    private static final Color DANGER_BG = new Color(54, 25, 32);           // #361920
    private static final Color DANGER_BORDER = new Color(127, 47, 61);      // #7F2F3D
    private static final Color DANGER_INK = new Color(255, 153, 166);       // #FF99A6

    private static final Font FONT_UI = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_UI_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private final GameService gameService;
    private final ReportService reportService;

    private JPanel content;
    private CardLayout cardLayout;
    private JButton navHome;
    private JButton navManage;
    private final JLabel navCountLabel = new JLabel("0 Game");
    private final JLabel statusLeftLabel = new JLabel("SQLite terhubung");

    // ---- Home ----
    private final JPanel cardsRow = new JPanel(null) {
        @Override public void doLayout() { layoutCards(); }
    };
    private final JLabel pageLabel = new JLabel();
    private final JButton prev = new JButton("\u2039");
    private final JButton next = new JButton("\u203A");
    private final CardPanel[] slots = new CardPanel[PER_PAGE];
    private List<Game> homeGames = new ArrayList<>();
    private Game highlightedGame;
    private int page = 0;

    // Home — Sorotan Game Terpilih
    private final JLabel heroPoster = new JLabel("Pilih game", SwingConstants.CENTER);
    private final JLabel heroGenrePill = new JLabel("Genre");
    private final JLabel heroExePill = new JLabel("EXE Belum Diatur");
    private final JLabel heroTitle = new JLabel("Belum ada game");
    private final JTextArea heroDesc = new JTextArea();
    private final JLabel heroExePath = new JLabel("-");
    private final JLabel heroMeta = new JLabel("ID Data: -   |   Steam AppID: -");
    private final JButton heroLaunchBtn = new JButton("\u25B6  Jalankan Game");
    private final JButton heroEditBtn = new JButton("Ubah di Kelola Game");
    private final JLabel statTotalVal = new JLabel("0");
    private final JLabel statReadyVal = new JLabel("0");
    private final JLabel statMissingVal = new JLabel("0");

    // ---- Kelola Game ----
    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"ID", "AppID", "Judul", "Genre", "EXE"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable table = new JTable(tableModel);
    private final JLabel tableCountLabel = new JLabel("0 data \u00B7 SQLite");
    private final JLabel formModeLabel = new JLabel("Mode Tambah");
    private final JTextField fAppId = new JTextField();
    private final JTextField fTitle = new JTextField();
    private final JTextField fGenre = new JTextField();
    private final JTextArea fDesc = new JTextArea(3, 20);
    private final JTextField fExe = new JTextField();
    private final JLabel preview = new JLabel("Preview gambar", SwingConstants.CENTER);
    private int selectedId = -1;

    private static final String ALL_GENRES = "(Semua genre)";
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> genreFilter = new JComboBox<>();

    public MainFrame(GameService gameService, ReportService reportService) {
        this.gameService = gameService;
        this.reportService = reportService;

        setTitle("Yeyodra");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 740);
        setMinimumSize(new Dimension(1024, 620));
        setLocationRelativeTo(null);

        JPanel homePanel = buildHome();
        JPanel managePanel = buildManage();

        cardLayout = new CardLayout();
        content = new JPanel(cardLayout);
        content.setBackground(BG);
        content.add(homePanel, "home");
        content.add(managePanel, "manage");

        JPanel navBar = buildNavBar();
        JPanel statusBar = buildStatusBar();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(navBar, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(statusBar, BorderLayout.SOUTH);
        setContentPane(root);
        setNavActive(true);

        refreshGenres();
        reloadHome();
        reloadTable();
        clearForm();
    }

    private JPanel buildNavBar() {
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(PANEL);
        navBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel brandIcon = new JLabel("Y", SwingConstants.CENTER);
        brandIcon.setPreferredSize(new Dimension(28, 28));
        brandIcon.setOpaque(true);
        brandIcon.setBackground(EMERALD_SOFT_BG);
        brandIcon.setForeground(EMERALD_BRIGHT);
        brandIcon.setFont(new Font("Segoe UI", Font.BOLD, 14));
        brandIcon.setBorder(BorderFactory.createLineBorder(EMERALD));

        JLabel brand = new JLabel("Yeyodra");
        brand.setForeground(INK_PRIMARY);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 15));

        navHome = navButton("Home");
        navManage = navButton("Kelola Game");
        navHome.addActionListener(e -> { cardLayout.show(content, "home"); setNavActive(true); });
        navManage.addActionListener(e -> { cardLayout.show(content, "manage"); setNavActive(false); });

        left.add(brandIcon);
        left.add(brand);
        left.add(Box.createHorizontalStrut(12));
        left.add(navHome);
        left.add(navManage);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        navCountLabel.setOpaque(true);
        navCountLabel.setBackground(WELL);
        navCountLabel.setForeground(EMERALD_SOFT_INK);
        navCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        navCountLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        JButton navReport = new JButton("Cetak Laporan");
        styleSecondaryButton(navReport);
        navReport.addActionListener(e -> openReport(navReport));

        right.add(navCountLabel);
        right.add(navReport);

        navBar.add(left, BorderLayout.WEST);
        navBar.add(right, BorderLayout.EAST);
        return navBar;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
                BorderFactory.createEmptyBorder(6, 20, 6, 20)));

        statusLeftLabel.setForeground(INK_MUTED);
        statusLeftLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel right = new JLabel("Yeyodra Desktop \u00B7 Java Swing + Spring + Hibernate");
        right.setForeground(INK_MUTED);
        right.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        bar.add(statusLeftLabel, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(INK_SECONDARY);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return b;
    }

    private void setNavActive(boolean homeActive) {
        navHome.setForeground(homeActive ? EMERALD_BRIGHT : INK_SECONDARY);
        navHome.setBorder(homeActive
                ? BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, EMERALD),
                        BorderFactory.createEmptyBorder(6, 10, 4, 10))
                : BorderFactory.createEmptyBorder(6, 10, 6, 10));

        navManage.setForeground(homeActive ? INK_SECONDARY : EMERALD_BRIGHT);
        navManage.setBorder(!homeActive
                ? BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, EMERALD),
                        BorderFactory.createEmptyBorder(6, 10, 4, 10))
                : BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    private void stylePrimaryButton(JButton b) {
        b.setBackground(EMERALD);
        b.setForeground(EMERALD_ON_PRIMARY);
        b.setFont(FONT_UI_BOLD);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
    }

    private void styleSecondaryButton(JButton b) {
        b.setBackground(CONTROL);
        b.setForeground(INK_PRIMARY);
        b.setFont(FONT_UI_BOLD);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_STRONG),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
    }

    private void styleLaunchButton(JButton b) {
        b.setBackground(EMERALD_SOFT_BG);
        b.setForeground(EMERALD_SOFT_INK);
        b.setFont(FONT_UI_BOLD);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EMERALD),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
    }

    private void styleDangerButton(JButton b) {
        b.setBackground(DANGER_BG);
        b.setForeground(DANGER_INK);
        b.setFont(FONT_UI_BOLD);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DANGER_BORDER),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
    }

    private void stylePill(JLabel l, Color bg, Color fg) {
        l.setOpaque(true);
        l.setBackground(bg);
        l.setForeground(fg);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
    }

    // =====================================================================
    //  HOME (carousel + Sorotan Game Terpilih)
    // =====================================================================

    private JPanel buildHome() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        // Header HOT NOW
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleWrap.setOpaque(false);
        JLabel title = new JLabel("HOT NOW");
        title.setForeground(INK_PRIMARY);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel subtitle = new JLabel("Pilih kartu untuk melihat detail dan menjalankan game");
        subtitle.setForeground(INK_MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleWrap.add(title);
        titleWrap.add(subtitle);
        header.add(titleWrap, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        pageLabel.setForeground(INK_SECONDARY);
        pageLabel.setFont(FONT_MONO);
        styleArrow(prev);
        styleArrow(next);
        prev.addActionListener(e -> { if (page > 0) { page--; refreshCards(); } });
        next.addActionListener(e -> { if (page < maxPage()) { page++; refreshCards(); } });
        right.add(pageLabel);
        right.add(prev);
        right.add(next);
        header.add(right, BorderLayout.EAST);

        // Carousel row
        cardsRow.setOpaque(false);
        cardsRow.setPreferredSize(new Dimension(0, 175));
        for (int i = 0; i < PER_PAGE; i++) {
            final int slotIdx = i;
            slots[i] = new CardPanel();
            slots[i].addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int idx = page * PER_PAGE + slotIdx;
                    if (idx < homeGames.size()) {
                        selectHighlightedGame(homeGames.get(idx));
                    }
                }
            });
            cardsRow.add(slots[i]);
        }

        JPanel topSection = new JPanel(new BorderLayout(0, 10));
        topSection.setOpaque(false);
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(cardsRow, BorderLayout.CENTER);
        root.add(topSection, BorderLayout.NORTH);

        // Sorotan Game Terpilih
        JPanel heroCard = buildHeroPanel();
        root.add(heroCard, BorderLayout.CENTER);

        // Stat cards bottom
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statsRow.setOpaque(false);
        statsRow.add(buildStatCard("Total Game di Pustaka", statTotalVal, INK_PRIMARY));
        statsRow.add(buildStatCard("Siap Dijalankan (.exe terisi)", statReadyVal, EMERALD_BRIGHT));
        statsRow.add(buildStatCard("Perlu Atur Path .exe", statMissingVal, AMBER_INK));
        root.add(statsRow, BorderLayout.SOUTH);

        return root;
    }

    private JPanel buildHeroPanel() {
        JPanel card = new JPanel(new BorderLayout(20, 0));
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        // Left: Poster + Meta
        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(340, 0));

        heroPoster.setOpaque(true);
        heroPoster.setBackground(WELL);
        heroPoster.setForeground(INK_MUTED);
        heroPoster.setBorder(BorderFactory.createLineBorder(BORDER_STRONG));
        heroPoster.setPreferredSize(new Dimension(340, 165));

        heroMeta.setForeground(INK_MUTED);
        heroMeta.setFont(FONT_MONO);

        left.add(heroPoster, BorderLayout.CENTER);
        left.add(heroMeta, BorderLayout.SOUTH);

        // Right: Details + Actions
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JPanel pills = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pills.setOpaque(false);
        pills.setAlignmentX(LEFT_ALIGNMENT);
        stylePill(heroGenrePill, EMERALD_SOFT_BG, EMERALD_SOFT_INK);
        stylePill(heroExePill, AMBER_BG, AMBER_INK);
        pills.add(heroGenrePill);
        pills.add(heroExePill);

        heroTitle.setForeground(INK_PRIMARY);
        heroTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heroTitle.setAlignmentX(LEFT_ALIGNMENT);

        heroDesc.setEditable(false);
        heroDesc.setLineWrap(true);
        heroDesc.setWrapStyleWord(true);
        heroDesc.setOpaque(false);
        heroDesc.setForeground(INK_SECONDARY);
        heroDesc.setFont(FONT_UI);
        heroDesc.setAlignmentX(LEFT_ALIGNMENT);
        heroDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JPanel exeBox = new JPanel(new BorderLayout(0, 3));
        exeBox.setBackground(WELL);
        exeBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        exeBox.setAlignmentX(LEFT_ALIGNMENT);
        exeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        JLabel exeLbl = new JLabel("Path Executable (.exe)");
        exeLbl.setForeground(INK_MUTED);
        exeLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        heroExePath.setForeground(INK_PRIMARY);
        heroExePath.setFont(FONT_MONO);
        exeBox.add(exeLbl, BorderLayout.NORTH);
        exeBox.add(heroExePath, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(LEFT_ALIGNMENT);
        stylePrimaryButton(heroLaunchBtn);
        styleSecondaryButton(heroEditBtn);
        heroLaunchBtn.addActionListener(e -> {
            if (highlightedGame != null) runExePath(highlightedGame.getExePath());
        });
        heroEditBtn.addActionListener(e -> {
            if (highlightedGame != null) openInManage(highlightedGame);
        });
        actions.add(heroLaunchBtn);
        actions.add(heroEditBtn);

        right.add(pills);
        right.add(Box.createVerticalStrut(8));
        right.add(heroTitle);
        right.add(Box.createVerticalStrut(6));
        right.add(heroDesc);
        right.add(Box.createVerticalStrut(10));
        right.add(exeBox);
        right.add(Box.createVerticalStrut(14));
        right.add(actions);

        card.add(left, BorderLayout.WEST);
        card.add(right, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatCard(String labelText, JLabel valueLabel, Color accent) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel l = new JLabel(labelText);
        l.setForeground(INK_SECONDARY);
        l.setFont(FONT_UI);
        valueLabel.setForeground(accent);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        p.add(l, BorderLayout.WEST);
        p.add(valueLabel, BorderLayout.EAST);
        return p;
    }

    private void styleArrow(JButton b) {
        b.setPreferredSize(new Dimension(34, 32));
        b.setFocusPainted(false);
        b.setBackground(CONTROL);
        b.setForeground(INK_PRIMARY);
        b.setBorder(BorderFactory.createLineBorder(BORDER_STRONG));
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private int maxPage() {
        return Math.max(0, (int) Math.ceil(homeGames.size() / (double) PER_PAGE) - 1);
    }

    private void reloadHome() {
        homeGames = gameService.getAllGames();
        page = 0;
        updateStats();
        if (!homeGames.isEmpty()) {
            if (highlightedGame == null) {
                selectHighlightedGame(homeGames.get(0));
            } else {
                Game refreshed = homeGames.stream()
                        .filter(g -> g.getId() == highlightedGame.getId())
                        .findFirst()
                        .orElse(homeGames.get(0));
                selectHighlightedGame(refreshed);
            }
        } else {
            selectHighlightedGame(null);
        }
        refreshCards();
    }

    private void updateStats() {
        int total = homeGames.size();
        int ready = 0;
        for (Game g : homeGames) {
            if (g.getExePath() != null && !g.getExePath().trim().isEmpty()) ready++;
        }
        int missing = total - ready;
        statTotalVal.setText(String.valueOf(total));
        statReadyVal.setText(String.valueOf(ready));
        statMissingVal.setText(String.valueOf(missing));
        navCountLabel.setText("\u25CF  " + total + " Game");
        statusLeftLabel.setText("\u25CF  SQLite terhubung \u00B7 " + total + " game tersimpan \u00B7 " + ready + " siap dijalankan");
    }

    private void selectHighlightedGame(Game g) {
        this.highlightedGame = g;
        for (CardPanel slot : slots) {
            slot.setSelected(g != null && slot.game != null && slot.game.getId() == g.getId());
        }
        if (g == null) {
            heroTitle.setText("Belum ada game");
            heroDesc.setText("Tambahkan game baru melalui tab Kelola Game.");
            heroExePath.setText("-");
            heroMeta.setText("ID Data: -   |   Steam AppID: -");
            heroPoster.setIcon(null);
            heroPoster.setText("Belum ada poster");
            heroLaunchBtn.setEnabled(false);
            return;
        }
        heroTitle.setText(g.getTitle());
        String desc = (g.getDescription() == null || g.getDescription().isBlank())
                ? "Belum ada deskripsi untuk game ini." : g.getDescription();
        heroDesc.setText(desc);

        String genre = (g.getGenre() == null || g.getGenre().isBlank()) ? "Umum" : g.getGenre();
        heroGenrePill.setText(genre);
        applyGenrePillStyle(heroGenrePill, genre);

        boolean hasExe = g.getExePath() != null && !g.getExePath().trim().isEmpty();
        heroExePill.setText(hasExe ? "EXE Siap" : "EXE Belum Diatur");
        stylePill(heroExePill, hasExe ? EMERALD_SOFT_BG : AMBER_BG, hasExe ? EMERALD_SOFT_INK : AMBER_INK);
        heroExePath.setText(hasExe ? g.getExePath() : "Belum diatur \u2014 klik 'Ubah di Kelola Game' untuk memilih file .exe");
        heroLaunchBtn.setEnabled(hasExe);
        heroMeta.setText("ID Data: #" + g.getId() + "   |   Steam AppID: " + g.getAppId());

        heroPoster.setIcon(null);
        heroPoster.setText("Memuat poster\u2026");
        final Game target = g;
        new SwingWorker<BufferedImage, Void>() {
            @Override protected BufferedImage doInBackground() {
                return SteamImage.load(SteamImage.cardUrls(target));
            }
            @Override protected void done() {
                try {
                    BufferedImage img = get();
                    if (highlightedGame == target && img != null) {
                        heroPoster.setText("");
                        heroPoster.setIcon(new ImageIcon(img.getScaledInstance(340, 165, Image.SCALE_SMOOTH)));
                    } else if (highlightedGame == target) {
                        heroPoster.setText("Poster tidak tersedia");
                    }
                } catch (Exception ignored) {
                    if (highlightedGame == target) heroPoster.setText("Gagal memuat poster");
                }
            }
        }.execute();
    }

    private void applyGenrePillStyle(JLabel pill, String genre) {
        String low = genre == null ? "" : genre.toLowerCase();
        if (low.contains("action")) {
            stylePill(pill, SKY_BG, SKY_INK);
        } else if (low.contains("adventure")) {
            stylePill(pill, AMBER_BG, AMBER_INK);
        } else {
            stylePill(pill, EMERALD_SOFT_BG, EMERALD_SOFT_INK);
        }
    }

    private void openInManage(Game g) {
        cardLayout.show(content, "manage");
        setNavActive(false);
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int id = Integer.parseInt(String.valueOf(tableModel.getValueAt(i, 0)));
            if (id == g.getId()) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                break;
            }
        }
    }

    private void refreshCards() {
        for (int i = 0; i < PER_PAGE; i++) {
            int idx = page * PER_PAGE + i;
            Game g = idx < homeGames.size() ? homeGames.get(idx) : null;
            slots[i].setGame(g);
            slots[i].setSelected(g != null && highlightedGame != null && g.getId() == highlightedGame.getId());
        }
        pageLabel.setText((page + 1) + " / " + (maxPage() + 1));
        prev.setEnabled(page > 0);
        next.setEnabled(page < maxPage());
        cardsRow.revalidate();
        cardsRow.repaint();
    }

    private void layoutCards() {
        int w = cardsRow.getWidth();
        int rowH = cardsRow.getHeight();
        if (w <= 0 || rowH <= 0) return;
        int cardW = (w - GAP * (PER_PAGE - 1)) / PER_PAGE;
        int cardH = (int) Math.round(cardW * 215.0 / 460.0);
        int h = Math.min(Math.max(cardH, 140), rowH);
        for (int i = 0; i < PER_PAGE; i++) {
            int x = i * (cardW + GAP);
            java.awt.Rectangle cur = slots[i].getBounds();
            if (cur.x != x || cur.y != 0 || cur.width != cardW || cur.height != h) {
                slots[i].setBounds(x, 0, cardW, h);
            }
        }
    }

    // =====================================================================
    //  KELOLA GAME (CRUD)
    // =====================================================================

    private JPanel buildManage() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        // Toolbar card
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(PANEL);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JPanel tbLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tbLeft.setOpaque(false);
        JLabel t = new JLabel("KELOLA GAME");
        t.setForeground(INK_PRIMARY);
        t.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JButton btnNew = new JButton("+ Tambah Baru");
        JButton btnRefresh = new JButton("Refresh");
        stylePrimaryButton(btnNew);
        styleSecondaryButton(btnRefresh);
        btnNew.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> reloadTable());
        tbLeft.add(t);
        tbLeft.add(Box.createHorizontalStrut(8));
        tbLeft.add(btnNew);
        tbLeft.add(btnRefresh);

        JPanel tbRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tbRight.setOpaque(false);
        JLabel cariLabel = new JLabel("Cari:");
        cariLabel.setForeground(INK_SECONDARY);
        cariLabel.setFont(FONT_LABEL);
        searchField.setPreferredSize(new Dimension(200, 32));
        styleField(searchField);
        searchField.setToolTipText("Cari judul atau AppID...");

        JLabel genreLabel = new JLabel("Genre:");
        genreLabel.setForeground(INK_SECONDARY);
        genreLabel.setFont(FONT_LABEL);
        genreFilter.setPreferredSize(new Dimension(150, 32));
        genreFilter.setBackground(CONTROL);
        genreFilter.setForeground(INK_PRIMARY);
        genreFilter.setFont(FONT_UI);

        tbRight.add(cariLabel);
        tbRight.add(searchField);
        tbRight.add(Box.createHorizontalStrut(6));
        tbRight.add(genreLabel);
        tbRight.add(genreFilter);

        toolbar.add(tbLeft, BorderLayout.WEST);
        toolbar.add(tbRight, BorderLayout.EAST);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void removeUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void changedUpdate(DocumentEvent e) { reloadTable(); }
        });
        genreFilter.addActionListener(e -> reloadTable());

        root.add(toolbar, BorderLayout.NORTH);

        // Left: Table panel
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(PANEL);
        tableCard.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel tableHeaderBar = new JPanel(new BorderLayout());
        tableHeaderBar.setBackground(PANEL);
        tableHeaderBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        JLabel tableTitle = new JLabel("Daftar Game");
        tableTitle.setForeground(INK_PRIMARY);
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableCountLabel.setForeground(INK_MUTED);
        tableCountLabel.setFont(FONT_MONO);
        tableHeaderBar.add(tableTitle, BorderLayout.WEST);
        tableHeaderBar.add(tableCountLabel, BorderLayout.EAST);

        table.setRowHeight(36);
        table.setFont(FONT_UI);
        table.setBackground(WELL);
        table.setForeground(INK_PRIMARY);
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(INK_PRIMARY);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(CONTROL);
        table.getTableHeader().setForeground(INK_SECONDARY);
        table.getTableHeader().setFont(FONT_LABEL);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getColumnModel().getColumn(0).setMaxWidth(48);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(210);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                c.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    c.setBackground(ROW_SELECTED);
                    c.setForeground(INK_PRIMARY);
                } else {
                    c.setBackground(row % 2 == 0 ? WELL : ZEBRA);
                    c.setForeground(INK_PRIMARY);
                }
                if (col == 0 || col == 1) {
                    c.setFont(FONT_MONO);
                    c.setForeground(isSelected ? EMERALD_BRIGHT : INK_SECONDARY);
                } else if (col == 2) {
                    c.setFont(FONT_UI_BOLD);
                } else if (col == 3) {
                    c.setFont(FONT_LABEL);
                    String g = value == null ? "" : value.toString().toLowerCase();
                    if (g.contains("action")) c.setForeground(SKY_INK);
                    else if (g.contains("adventure")) c.setForeground(AMBER_INK);
                    else c.setForeground(EMERALD_SOFT_INK);
                } else if (col == 4) {
                    c.setFont(FONT_LABEL);
                    boolean ready = value != null && !value.toString().trim().isEmpty();
                    c.setText(ready ? "Siap" : "Belum diatur");
                    c.setForeground(ready ? EMERALD_SOFT_INK : AMBER_INK);
                }
                return c;
            }
        });

        table.getSelectionModel().addListSelectionListener(this::onRowSelected);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(WELL);
        scroll.getViewport().setBackground(WELL);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        tableCard.add(tableHeaderBar, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel form = buildForm();
        form.setPreferredSize(new Dimension(400, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableCard, form);
        split.setResizeWeight(1.0);
        split.setDividerSize(10);
        split.setBorder(null);
        split.setOpaque(false);
        root.add(split, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel();
        form.setBackground(PANEL);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel h = new JLabel("Data Game");
        h.setForeground(INK_PRIMARY);
        h.setFont(new Font("Segoe UI", Font.BOLD, 15));
        stylePill(formModeLabel, EMERALD_SOFT_BG, EMERALD_SOFT_INK);
        header.add(h, BorderLayout.WEST);
        header.add(formModeLabel, BorderLayout.EAST);
        form.add(header);
        form.add(Box.createVerticalStrut(12));

        form.add(label("Steam AppID (untuk gambar)"));
        styleField(fAppId);
        fAppId.setFont(FONT_MONO);
        form.add(fAppId);
        form.add(Box.createVerticalStrut(8));

        form.add(label("Judul"));
        styleField(fTitle);
        form.add(fTitle);
        form.add(Box.createVerticalStrut(8));

        form.add(label("Genre"));
        styleField(fGenre);
        form.add(fGenre);
        form.add(Box.createVerticalStrut(8));

        form.add(label("Deskripsi"));
        fDesc.setLineWrap(true);
        fDesc.setWrapStyleWord(true);
        fDesc.setBackground(WELL);
        fDesc.setForeground(INK_PRIMARY);
        fDesc.setCaretColor(EMERALD);
        fDesc.setFont(FONT_UI);
        fDesc.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane descScroll = new JScrollPane(fDesc);
        descScroll.setBorder(BorderFactory.createLineBorder(BORDER_STRONG));
        descScroll.setAlignmentX(LEFT_ALIGNMENT);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        form.add(descScroll);
        form.add(Box.createVerticalStrut(8));

        form.add(label("Path .exe (untuk tombol Jalankan)"));
        JPanel exeRow = new JPanel(new BorderLayout(6, 0));
        exeRow.setOpaque(false);
        exeRow.setAlignmentX(LEFT_ALIGNMENT);
        styleField(fExe);
        fExe.setFont(FONT_MONO);
        JButton browse = new JButton("Pilih\u2026");
        styleSecondaryButton(browse);
        browse.addActionListener(e -> browseExe());
        exeRow.add(fExe, BorderLayout.CENTER);
        exeRow.add(browse, BorderLayout.EAST);
        exeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        form.add(exeRow);
        form.add(Box.createVerticalStrut(10));

        preview.setPreferredSize(new Dimension(350, 150));
        preview.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        preview.setAlignmentX(LEFT_ALIGNMENT);
        preview.setOpaque(true);
        preview.setBackground(WELL);
        preview.setForeground(INK_MUTED);
        preview.setBorder(BorderFactory.createLineBorder(BORDER_STRONG));
        form.add(preview);
        form.add(Box.createVerticalStrut(12));

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.setAlignmentX(LEFT_ALIGNMENT);
        JButton btnPreview = new JButton("Lihat Gambar");
        JButton btnSave = new JButton("Simpan");
        JButton btnDelete = new JButton("Hapus");
        JButton btnRun = new JButton("\u25B6  Jalankan Game");
        styleSecondaryButton(btnPreview);
        stylePrimaryButton(btnSave);
        styleDangerButton(btnDelete);
        styleLaunchButton(btnRun);
        btnPreview.addActionListener(e -> loadPreview());
        btnSave.addActionListener(e -> saveGame());
        btnDelete.addActionListener(e -> deleteGame());
        btnRun.addActionListener(e -> runGame());
        buttons.add(btnPreview);
        buttons.add(btnSave);
        buttons.add(btnDelete);
        buttons.add(btnRun);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        form.add(buttons);

        return form;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(INK_SECONDARY);
        l.setFont(FONT_LABEL);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 3, 0));
        return l;
    }

    private void styleField(JTextField f) {
        f.setBackground(WELL);
        f.setForeground(INK_PRIMARY);
        f.setCaretColor(EMERALD);
        f.setFont(FONT_UI);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_STRONG),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        f.setAlignmentX(LEFT_ALIGNMENT);
    }

    private void reloadTable() {
        String keyword = searchField.getText().trim();
        String genre = "";
        Object sel = genreFilter.getSelectedItem();
        if (sel != null && !ALL_GENRES.equals(sel.toString())) {
            genre = sel.toString();
        }
        tableModel.setRowCount(0);
        List<Game> rows = gameService.searchGames(keyword, genre);
        for (Game g : rows) {
            tableModel.addRow(new Object[]{g.getId(), g.getAppId(), g.getTitle(), g.getGenre(), g.getExePath()});
        }
        tableCountLabel.setText(rows.size() + " data \u00B7 SQLite");
    }

    /** Isi ulang dropdown genre dari data terbaru. */
    private void refreshGenres() {
        Object current = genreFilter.getSelectedItem();
        genreFilter.removeAllItems();
        genreFilter.addItem(ALL_GENRES);
        for (String g : gameService.getAllGenres()) {
            genreFilter.addItem(g);
        }
        if (current != null) {
            for (int i = 0; i < genreFilter.getItemCount(); i++) {
                if (genreFilter.getItemAt(i).equals(current.toString())) {
                    genreFilter.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void onRowSelected(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
        Game g = gameService.getGame(id);
        if (g == null) return;
        selectedId = g.getId();
        formModeLabel.setText("Mode Edit \u00B7 ID #" + selectedId);
        stylePill(formModeLabel, EMERALD_SOFT_BG, EMERALD_SOFT_INK);
        fAppId.setText(g.getAppId());
        fTitle.setText(g.getTitle());
        fGenre.setText(g.getGenre());
        fDesc.setText(g.getDescription());
        fExe.setText(g.getExePath());
        loadPreview();
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        formModeLabel.setText("Mode Tambah");
        stylePill(formModeLabel, CONTROL, INK_SECONDARY);
        fAppId.setText("");
        fTitle.setText("");
        fGenre.setText("");
        fDesc.setText("");
        fExe.setText("");
        preview.setIcon(null);
        preview.setText("Preview gambar");
        fTitle.requestFocus();
    }

    private void saveGame() {
        boolean isNew = selectedId < 0;
        Game g = new Game();
        g.setId(selectedId);
        g.setAppId(fAppId.getText().trim());
        g.setTitle(fTitle.getText().trim());
        g.setGenre(fGenre.getText().trim());
        g.setDescription(fDesc.getText().trim());
        g.setExePath(fExe.getText().trim());
        try {
            if (isNew) {
                gameService.addGame(g);
            } else {
                gameService.updateGame(g);
            }
            refreshGenres();
            reloadTable();
            reloadHome();
            clearForm();
            JOptionPane.showMessageDialog(this,
                    isNew ? "Game ditambahkan." : "Game diperbarui.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteGame() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih dulu game di tabel yang mau dihapus.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus game ini dari database?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            gameService.deleteGame(selectedId);
            refreshGenres();
            reloadTable();
            reloadHome();
            clearForm();
        }
    }

    private void browseExe() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih file .exe game");
        chooser.setFileFilter(new FileNameExtensionFilter("Aplikasi (*.exe)", "exe"));
        File pf = new File("C:\\Program Files");
        if (pf.exists()) chooser.setCurrentDirectory(pf);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            fExe.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void runGame() {
        runExePath(fExe.getText());
    }

    private void runExePath(String rawPath) {
        String exe = rawPath == null ? "" : rawPath.trim();
        if (exe.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Path .exe belum diisi.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        File f = new File(exe);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(this, "File tidak ditemukan:\n" + exe,
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            new ProcessBuilder(exe).directory(f.getParentFile()).start();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menjalankan game:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openReport(JButton trigger) {
        trigger.setEnabled(false);
        String originalText = trigger.getText();
        trigger.setText("Memuat Laporan\u2026");

        new SwingWorker<JasperPrint, Void>() {
            @Override
            protected JasperPrint doInBackground() throws Exception {
                return reportService.buildGameReport();
            }

            @Override
            protected void done() {
                trigger.setEnabled(true);
                trigger.setText(originalText);
                try {
                    JasperPrint print = get();
                    JasperViewer viewer = new JasperViewer(print, false);
                    viewer.setTitle("Laporan Daftar Game - Yeyodra");
                    viewer.setVisible(true);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Gagal membuka laporan:\n" + cause.getMessage(),
                            "Error Laporan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void loadPreview() {
        String appId = fAppId.getText().trim();
        if (appId.isEmpty()) {
            preview.setIcon(null);
            preview.setText("Isi AppID dulu");
            return;
        }
        Game g = new Game(appId, fTitle.getText(), fGenre.getText());
        preview.setIcon(null);
        preview.setText("Memuat gambar\u2026");
        new SwingWorker<BufferedImage, Void>() {
            @Override protected BufferedImage doInBackground() {
                return SteamImage.load(SteamImage.cardUrls(g));
            }
            @Override protected void done() {
                try {
                    BufferedImage img = get();
                    if (img != null) {
                        preview.setText("");
                        preview.setIcon(new ImageIcon(
                                img.getScaledInstance(350, 150, Image.SCALE_SMOOTH)));
                    } else {
                        preview.setText("Gambar tidak ditemukan");
                    }
                } catch (Exception ex) {
                    preview.setText("Gagal memuat gambar");
                }
            }
        }.execute();
    }

    // =====================================================================
    //  Kartu carousel
    // =====================================================================

    static class CardPanel extends JComponent {
        Game game;
        private BufferedImage img;
        private boolean hover = false;
        private boolean selected = false;

        CardPanel() {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        void setGame(Game g) {
            this.game = g;
            this.img = null;
            repaint();
            if (g == null) return;
            final Game target = g;
            new SwingWorker<BufferedImage, Void>() {
                @Override protected BufferedImage doInBackground() {
                    return SteamImage.load(SteamImage.cardUrls(target));
                }
                @Override protected void done() {
                    try { if (game == target) { img = get(); repaint(); } }
                    catch (Exception ignored) {}
                }
            }.execute();
        }

        @Override protected void paintComponent(Graphics g) {
            if (game == null) return;
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.clip(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));

            g2.setColor(WELL);
            g2.fillRect(0, 0, w, h);

            if (img != null) {
                double ir = img.getWidth() / (double) img.getHeight();
                double tr = w / (double) h;
                int dw, dh;
                if (ir > tr) { dh = h; dw = (int) (h * ir); }
                else { dw = w; dh = (int) (w / ir); }
                g2.drawImage(img, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
            } else {
                g2.setColor(INK_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.drawString("Memuat\u2026", 12, h / 2);
            }

            if (hover) {
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRect(0, 0, w, h);
            }

            // Dark scrim bottom
            g2.setPaint(new GradientPaint(0, h / 2f, new Color(15, 18, 22, 0), 0, h, new Color(15, 18, 22, 235)));
            g2.fillRect(0, h / 2, w, h - h / 2);

            // Top-right EXE status badge
            boolean hasExe = game.getExePath() != null && !game.getExePath().trim().isEmpty();
            String exeText = hasExe ? "EXE Siap" : "EXE Belum Diatur";
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            FontMetrics fmExe = g2.getFontMetrics();
            int ew = fmExe.stringWidth(exeText) + 14;
            int eh = 20;
            g2.setColor(new Color(15, 18, 22, 225));
            g2.fillRoundRect(w - ew - 10, 10, ew, eh, 10, 10);
            g2.setColor(hasExe ? EMERALD_SOFT_INK : AMBER_INK);
            g2.drawString(exeText, w - ew - 3, 10 + fmExe.getAscent() + 3);

            // Bottom-left genre pill with dark backdrop
            if (game.getGenre() != null && !game.getGenre().isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics fmG = g2.getFontMetrics();
                int gw = fmG.stringWidth(game.getGenre()) + 14;
                int gh = 19;
                int gy = h - 38 - gh;
                g2.setColor(new Color(15, 18, 22, 230));
                g2.fillRoundRect(12, gy, gw, gh, 10, 10);
                String low = game.getGenre().toLowerCase();
                g2.setColor(low.contains("action") ? SKY_INK : low.contains("adventure") ? AMBER_INK : EMERALD_SOFT_INK);
                g2.drawString(game.getGenre(), 19, gy + fmG.getAscent() + 2);
            }

            // Title
            g2.setColor(INK_PRIMARY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(game.getTitle(), 12, h - 14);
            g2.dispose();

            // Border
            Graphics2D g3 = (Graphics2D) g.create();
            g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g3.setColor(selected ? EMERALD : hover ? BORDER_STRONG : BORDER);
            g3.drawRoundRect(1, 1, w - 2, h - 2, 14, 14);
            g3.dispose();
        }
    }
}
