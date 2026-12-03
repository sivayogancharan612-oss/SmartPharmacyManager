package com.pharmacy.ui;

import com.pharmacy.dsa.MergeSorter;
import com.pharmacy.dsa.PharmacyRouteGraph;
import com.pharmacy.model.InteractionEdge;
import com.pharmacy.model.MedicineBatch;
import com.pharmacy.model.PatientTicket;
import com.pharmacy.model.SaleRecord;
import com.pharmacy.service.PharmacyEngine;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

/**
 * SmartPharmacyManager — Organic Warm-Stone Clinical Editorial UI faithfully adapted from the uploaded template.
 * Features curved folder-tab header, floating top pill tabs, editorial vitals strip, rainbow timeline + acid-lime
 * wave charts, all 5 interactive PDSA dashboards, and floating bottom timeline dock.
 */
public class MainDashboard extends JFrame {

    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_INVENTORY = "INVENTORY";
    public static final String CARD_PATIENTS = "PATIENTS";
    public static final String CARD_POS = "POS";
    public static final String CARD_ROUTE = "ROUTE";
    public static final String CARD_AUDIT = "AUDIT";

    private final PharmacyEngine engine;
    private String currentCard = CARD_DASHBOARD;
    private String fefoFilter = "ALL"; // ALL, CRITICAL, SOON, SAFE

    // Top Navigation Pills & Hero Vitals
    private CardLayout contentCards;
    private JPanel contentArea;
    private Theme.TopNavPill navDashboard;
    private Theme.TopNavPill navInventory;
    private Theme.TopNavPill navPatients;
    private Theme.TopNavPill navPos;
    private Theme.TopNavPill navRoute;
    private Theme.TopNavPill navAudit;

    private JLabel lblHeroMode;
    private JLabel lblHeroBatches;
    private JLabel lblHeroUnits;
    private JLabel lblHeroExpiring;
    private JLabel lblHeroQueue;
    private JLabel lblProfileSub;
    private JLabel lblProfileName;

    private Theme.FilterChip chipAll;
    private Theme.FilterChip chipCritical;
    private Theme.FilterChip chipSoon;
    private Theme.FilterChip chipSafe;
    private BottomDockBar bottomDock;

    // View 1: FEFO Dynamics
    private DashboardCharts.FefoTimelineCanvas fefoTimelineCanvas;
    private DefaultTableModel fefoTableModel;
    private Theme.ModernTextField txtBatchId;
    private Theme.ModernTextField txtDrugName;
    private Theme.ModernTextField txtIngredient;
    private Theme.ModernTextField txtRack;
    private Theme.ModernTextField txtPrice;
    private Theme.ModernTextField txtQty;
    private Theme.ModernTextField txtExpiryDays;

    // View 2: Inventory & Fast Search
    private Theme.ModernTextField txtHashLookup;
    private Theme.RoundedPanel hashResultPanel;
    private JLabel lblHashResult;
    private Theme.ModernTextField txtPrefixSearch;
    private JComboBox<MergeSorter.SortBy> cmbSortBy;
    private Theme.PillBadge lblMatchCount;
    private DefaultTableModel inventoryTableModel;
    private DashboardCharts.RackStockChart rackStockChart;
    private JLabel lblInventoryValue;

    // View 3: Patients & Queue Management
    private DashboardCharts.CircularQueueDiagram circularQueueDiagram;
    private DefaultTableModel patientsTableModel;
    private Theme.ModernTextField txtPatientName;
    private JComboBox<MedicineBatch> cmbPatientMed;
    private JPanel selectedRxChipsPanel;
    private String[] selectedRxIds = new String[16];
    private int selectedRxCount = 0;
    private Theme.RoundedPanel patientStatusBanner;
    private JLabel lblPatientStatus;

    // View 4: POS Billing & Drug-Interaction Guard
    private JLabel lblCurrentPatient;
    private Theme.PillBadge lblCurrentTicketBadge;
    private JPanel waitingChipsPanel;
    private JComboBox<MedicineBatch> cmbPosMedicine;
    private Theme.ModernTextField txtPosQty;
    private DefaultTableModel cartTableModel;
    private JLabel lblCartItemCount;
    private JLabel lblCartSummaryPatient;
    private JLabel lblCartTotal;
    private Theme.RoundedPanel interactionCard;
    private JLabel lblInteractionIcon;
    private JLabel lblInteractionHeader;
    private JLabel lblInteractionDetail;
    private DashboardCharts.InteractionGraphDiagram interactionGraphDiagram;
    private JPanel dosageChipsPanel;
    private Theme.ModernButton btnUndo;
    private Theme.ModernButton btnRedo;
    private Theme.ModernButton btnCheckout;
    private Theme.ModernTextField txtWalkInName;

    // View 5: Dijkstra Pharmacy Route Map (LO4)
    private DashboardCharts.RouteMapPanel routeMapPanel;
    private JComboBox<PharmacyRouteGraph.LocationNode> cmbRouteStart;
    private JComboBox<PharmacyRouteGraph.LocationNode> cmbRouteTarget;
    private Theme.ModernButton btnToggleTraffic;
    private JLabel lblRouteDistVal;
    private JLabel lblRouteMeta;
    private JPanel routePathChipsPanel;
    private DefaultTableModel dijkstraTableModel;

    // View 6: Audit History & Big-O Benchmark
    private Theme.PillBadge lblRevenuePill;
    private Theme.PillBadge lblSalesCountPill;
    private DashboardCharts.RevenueAreaChart revenueAreaChart;
    private DashboardCharts.BenchmarkSpeedChart benchmarkSpeedChart;
    private DefaultTableModel salesTableModel;
    private boolean newestFirst = true;
    private Theme.PillBadge lblTraversalBadge;
    private DefaultTableModel benchmarkTableModel;
    private Theme.BenchmarkBarCellRenderer benchBarRenderer;

    public MainDashboard() {
        this.engine = new PharmacyEngine();
        configureDialogTheme();

        setTitle("SmartPharmacy — PDSA Clinical Suite");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1380, 860);
        setMinimumSize(new Dimension(1200, 740));
        setLocationRelativeTo(null);

        // Outer Dark Charcoal Shell matching the uploaded template frame (#5A5B56)
        getContentPane().setBackground(Theme.SHELL_DARK);
        setLayout(new BorderLayout());

        OrganicTemplateShell shell = new OrganicTemplateShell();
        shell.setLayout(new BorderLayout(0, 0));
        shell.setBorder(new EmptyBorder(10, 14, 12, 14));

        shell.add(buildTopCurvedBar(), BorderLayout.NORTH);

        JPanel innerCanvas = new JPanel(new BorderLayout(0, 8));
        innerCanvas.setOpaque(false);
        innerCanvas.setBorder(new EmptyBorder(4, 16, 8, 16));
        innerCanvas.add(buildHeroVitalsStrip(), BorderLayout.NORTH);
        innerCanvas.add(buildContentCards(), BorderLayout.CENTER);
        bottomDock = new BottomDockBar();
        innerCanvas.add(bottomDock, BorderLayout.SOUTH);

        shell.add(innerCanvas, BorderLayout.CENTER);
        add(shell, BorderLayout.CENTER);

        switchView(CARD_DASHBOARD);
        refreshAllViews();
    }

    private void configureDialogTheme() {
        UIManager.put("OptionPane.background", Theme.BG_SURFACE);
        UIManager.put("Panel.background", Theme.BG_SURFACE);
        UIManager.put("OptionPane.messageForeground", Theme.TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", Theme.FONT_BODY);
    }

    // ==================== SIGNATURE LIQUID-CURVE WARM STONE SHELL ====================
    private static class OrganicTemplateShell extends JPanel {
        public OrganicTemplateShell() {
            setOpaque(true);
            setBackground(Theme.SHELL_DARK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int padX = 12;
            int padBot = 12;
            int topY = 12;
            int shelfY = 74;
            int r = 28;
            int notchEnd = 296;
            int curveSpan = 82;

            // Paint the iconic Warm Limestone (#E4E4DC) folder-tab sheet with liquid S-curve!
            GeneralPath sheet = new GeneralPath();
            // Start bottom-left above bottom corner
            sheet.moveTo(padX, h - padBot - r);
            // Left vertical edge going up to top-left curve
            sheet.lineTo(padX, topY + r);
            sheet.quadTo(padX, topY, padX + r, topY);
            // Top-left folder tab edge around "SmartPharmacy"
            sheet.lineTo(notchEnd, topY);
            // Silky liquid S-curve dipping down to shelfY
            sheet.curveTo(notchEnd + curveSpan * 0.55, topY,
                    notchEnd + curveSpan * 0.45, shelfY,
                    notchEnd + curveSpan, shelfY);
            // Right top shelf edge under the floating pill navigation bar
            sheet.lineTo(w - padX - r, shelfY);
            sheet.quadTo(w - padX, shelfY, w - padX, shelfY + r);
            // Right edge down to bottom-right corner
            sheet.lineTo(w - padX, h - padBot - r);
            sheet.quadTo(w - padX, h - padBot, w - padX - r, h - padBot);
            // Bottom edge back to bottom-left corner
            sheet.lineTo(padX + r, h - padBot);
            sheet.quadTo(padX, h - padBot, padX, h - padBot - r);
            sheet.closePath();

            g2.setColor(Theme.BG_CANVAS);
            g2.fill(sheet);
            g2.dispose();
        }
    }

    // ==================== TOP BAR (NOTCH BRAND + FLOATING PILL NAV) ====================
    private JPanel buildTopCurvedBar() {
        JPanel topBar = new JPanel(new BorderLayout(16, 0));
        topBar.setOpaque(false);
        topBar.setPreferredSize(new Dimension(0, 64));
        topBar.setBorder(new EmptyBorder(4, 12, 4, 10));

        // Left Notch Area: Pure white circular home/logo button + editorial title "SmartPharmacy"
        JPanel leftNotch = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        leftNotch.setOpaque(false);
        leftNotch.setPreferredSize(new Dimension(320, 56));

        Theme.CircleIconButton homeCircle = new Theme.CircleIconButton(
                Theme.IconType.CROSS, 40, Theme.BG_SURFACE_PURE, Theme.NAV_PILL_INACTIVE, Theme.CHARCOAL);
        homeCircle.setToolTipText("Return to FEFO Dynamics");
        homeCircle.addActionListener(e -> switchView(CARD_DASHBOARD));

        JLabel title = new JLabel("SmartPharmacy");
        title.setFont(Theme.FONT_HERO_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        leftNotch.add(homeCircle);
        leftNotch.add(title);

        // Right Charcoal Shelf: 6 Floating Pill Nav Tabs (exact 6-pill match to template!)
        JPanel navPills = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 8));
        navPills.setOpaque(false);

        navDashboard = new Theme.TopNavPill("FEFO Dynamics", Theme.IconType.SEARCH);
        navInventory = new Theme.TopNavPill("Inventory", Theme.IconType.PILL);
        navPatients = new Theme.TopNavPill("Patients", Theme.IconType.CLIPBOARD);
        navPos = new Theme.TopNavPill("POS Guard", Theme.IconType.ALERT_STAR);
        navRoute = new Theme.TopNavPill("Route Map", Theme.IconType.MAP_PIN);
        navAudit = new Theme.TopNavPill("Audit & Big-O", Theme.IconType.FLASK);

        navDashboard.addActionListener(e -> switchView(CARD_DASHBOARD));
        navInventory.addActionListener(e -> switchView(CARD_INVENTORY));
        navPatients.addActionListener(e -> switchView(CARD_PATIENTS));
        navPos.addActionListener(e -> switchView(CARD_POS));
        navRoute.addActionListener(e -> switchView(CARD_ROUTE));
        navAudit.addActionListener(e -> switchView(CARD_AUDIT));

        navPills.add(navDashboard);
        navPills.add(navInventory);
        navPills.add(navPatients);
        navPills.add(navPos);
        navPills.add(navRoute);
        navPills.add(navAudit);

        topBar.add(leftNotch, BorderLayout.WEST);
        topBar.add(navPills, BorderLayout.CENTER);
        return topBar;
    }

    // ==================== HERO EDITORIAL VITALS STRIP (MATCHES TIFFANY WOODWARD + VITALS + CHIPS) ====================
    private JPanel buildHeroVitalsStrip() {
        JPanel hero = new JPanel(new BorderLayout(24, 0));
        hero.setOpaque(false);
        hero.setBorder(new EmptyBorder(6, 4, 2, 4));

        // Left Soft Alabaster Pill Profile Card (exact match to template's patient card!)
        Theme.RoundedPanel profileCard = new Theme.RoundedPanel(28, new Color(0xECECE5), false);
        profileCard.setBorderColor(new Color(0xE0E0D7));
        profileCard.setLayout(new BorderLayout(14, 0));
        profileCard.setBorder(new EmptyBorder(10, 14, 10, 18));
        profileCard.setPreferredSize(new Dimension(266, 86));

        JPanel avatarMark = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.CHARCOAL);
                g2.fillOval(2, 2, 58, 58);
                g2.setColor(Theme.LIME);
                g2.fillOval(42, 42, 16, 16);
                new Theme.VectorIcon(Theme.IconType.CROSS, 24, Color.WHITE).paintIcon(this, g2, 19, 19);
                g2.dispose();
            }
        };
        avatarMark.setOpaque(false);
        avatarMark.setPreferredSize(new Dimension(62, 62));

        JPanel profileText = new JPanel();
        profileText.setOpaque(false);
        profileText.setLayout(new BoxLayout(profileText, BoxLayout.Y_AXIS));
        lblProfileSub = new JLabel("PDSA Clinical Suite • Java 17");
        lblProfileSub.setFont(Theme.FONT_SMALL);
        lblProfileSub.setForeground(Theme.TEXT_MUTED);
        lblProfileName = new JLabel("<html><b>Walk-In</b><br>Counter Ready</html>");
        lblProfileName.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblProfileName.setForeground(Theme.TEXT_PRIMARY);
        profileText.add(Box.createVerticalGlue());
        profileText.add(lblProfileSub);
        profileText.add(Box.createVerticalStrut(2));
        profileText.add(lblProfileName);
        profileText.add(Box.createVerticalGlue());

        profileCard.add(avatarMark, BorderLayout.WEST);
        profileCard.add(profileText, BorderLayout.CENTER);

        // Right Area: Top Editorial Vitals Row + Bottom Filter Chips Row
        JPanel rightStack = new JPanel(new BorderLayout(0, 8));
        rightStack.setOpaque(false);

        JPanel vitalsRow = new JPanel(new GridLayout(1, 5, 16, 0));
        vitalsRow.setOpaque(false);
        lblHeroMode = new JLabel("FEFO Priority");
        lblHeroBatches = new JLabel("10");
        lblHeroUnits = new JLabel("850");
        lblHeroExpiring = new JLabel("4");
        lblHeroQueue = new JLabel("4");

        vitalsRow.add(createVitalBlock("Active Engine", lblHeroMode, ""));
        vitalsRow.add(createVitalBlock("Active Batches", lblHeroBatches, "batches"));
        vitalsRow.add(createVitalBlock("Total Stock", lblHeroUnits, "units"));
        vitalsRow.add(createVitalBlock("Expiring <=14d", lblHeroExpiring, "urgent"));
        vitalsRow.add(createVitalBlock("Patients Waiting", lblHeroQueue, "in queue"));

        // Filter & Quick-Action Pill Bar (exact match to template's "[sliders] Office Visits | Medications | Labs ...")
        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipRow.setOpaque(false);

        Theme.CircleIconButton sliderIcon = new Theme.CircleIconButton(
                Theme.IconType.SLIDERS, 32, Theme.BG_SURFACE_PURE, Theme.BG_SURFACE, Theme.CHARCOAL);
        sliderIcon.setToolTipText("Reset FEFO filter to All Batches");
        sliderIcon.addActionListener(e -> setFefoFilter("ALL"));

        chipAll = new Theme.FilterChip("All Batches");
        chipCritical = new Theme.FilterChip("Critical <=7d");
        chipSoon = new Theme.FilterChip("Soon 8-14d");
        chipSafe = new Theme.FilterChip("Safe >14d");
        Theme.FilterChip chipDispense = new Theme.FilterChip("Dispense Min");
        Theme.FilterChip chipPosQuick = new Theme.FilterChip("POS Checkout");
        Theme.FilterChip chipBenchQuick = new Theme.FilterChip("Run Benchmark");

        chipAll.setSelectedChip(true);
        chipAll.addActionListener(e -> setFefoFilter("ALL"));
        chipCritical.addActionListener(e -> setFefoFilter("CRITICAL"));
        chipSoon.addActionListener(e -> setFefoFilter("SOON"));
        chipSafe.addActionListener(e -> setFefoFilter("SAFE"));
        chipDispense.addActionListener(e -> triggerPriorityDispense());
        chipPosQuick.addActionListener(e -> switchView(CARD_POS));
        chipBenchQuick.addActionListener(e -> {
            runAndDisplayBenchmark();
            switchView(CARD_AUDIT);
        });

        chipRow.add(sliderIcon);
        chipRow.add(chipAll);
        chipRow.add(chipCritical);
        chipRow.add(chipSoon);
        chipRow.add(chipSafe);
        chipRow.add(chipDispense);
        chipRow.add(chipPosQuick);
        chipRow.add(chipBenchQuick);

        rightStack.add(vitalsRow, BorderLayout.NORTH);
        rightStack.add(chipRow, BorderLayout.SOUTH);

        hero.add(profileCard, BorderLayout.WEST);
        hero.add(rightStack, BorderLayout.CENTER);
        return hero;
    }

    private JPanel createVitalBlock(String caption, JLabel valueLabel, String unit) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel cap = new JLabel(caption);
        cap.setFont(Theme.FONT_SMALL);
        cap.setForeground(Theme.TEXT_MUTED);

        JPanel valLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        valLine.setOpaque(false);
        valLine.setAlignmentX(LEFT_ALIGNMENT);
        valueLabel.setFont(Theme.FONT_VITAL_VAL);
        valueLabel.setForeground(Theme.TEXT_PRIMARY);
        valLine.add(valueLabel);

        if (!unit.isEmpty()) {
            JLabel u = new JLabel(unit);
            u.setFont(Theme.FONT_VITAL_UNIT);
            u.setForeground(Theme.TEXT_MUTED);
            valLine.add(u);
        }

        cap.setAlignmentX(LEFT_ALIGNMENT);
        p.add(cap);
        p.add(Box.createVerticalStrut(1));
        p.add(valLine);
        return p;
    }

    private void setFefoFilter(String filter) {
        this.fefoFilter = filter;
        chipAll.setSelectedChip("ALL".equals(filter));
        chipCritical.setSelectedChip("CRITICAL".equals(filter));
        chipSoon.setSelectedChip("SOON".equals(filter));
        chipSafe.setSelectedChip("SAFE".equals(filter));
        refreshFefoTable();
        if (!CARD_DASHBOARD.equals(currentCard)) {
            switchView(CARD_DASHBOARD);
        }
    }

    private void triggerPriorityDispense() {
        MedicineBatch extracted = engine.extractPriorityBatch();
        if (extracted == null) {
            JOptionPane.showMessageDialog(this, "No batches in FEFO heap.", "Empty Heap", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Dispensed 1 unit from highest-risk batch:\n"
                            + extracted.getBatchId() + " (" + extracted.getDrugName() + ")\n"
                            + "Rack: " + extracted.getRackLocation()
                            + " | Remaining Stock: " + extracted.getStockQty(),
                    "FEFO Extract-Min", JOptionPane.INFORMATION_MESSAGE);
            refreshAllViews();
        }
    }

    private JPanel buildContentCards() {
        contentCards = new CardLayout();
        contentArea = new JPanel(contentCards);
        contentArea.setOpaque(false);

        contentArea.add(buildTab1Dashboard(), CARD_DASHBOARD);
        contentArea.add(buildTab2Inventory(), CARD_INVENTORY);
        contentArea.add(buildTabPatients(), CARD_PATIENTS);
        contentArea.add(buildTab3Pos(), CARD_POS);
        contentArea.add(buildTabRouteMap(), CARD_ROUTE);
        contentArea.add(buildTab4AuditBenchmark(), CARD_AUDIT);
        return contentArea;
    }

    public void switchView(String cardKey) {
        this.currentCard = cardKey;
        contentCards.show(contentArea, cardKey);
        navDashboard.setActive(CARD_DASHBOARD.equals(cardKey));
        navInventory.setActive(CARD_INVENTORY.equals(cardKey));
        navPatients.setActive(CARD_PATIENTS.equals(cardKey));
        navPos.setActive(CARD_POS.equals(cardKey));
        navRoute.setActive(CARD_ROUTE.equals(cardKey));
        navAudit.setActive(CARD_AUDIT.equals(cardKey));

        if (CARD_DASHBOARD.equals(cardKey)) {
            lblHeroMode.setText("FEFO Priority");
        } else if (CARD_INVENTORY.equals(cardKey)) {
            lblHeroMode.setText("O(1) Search");
        } else if (CARD_PATIENTS.equals(cardKey)) {
            lblHeroMode.setText("FIFO Queue");
        } else if (CARD_POS.equals(cardKey)) {
            lblHeroMode.setText("BFS Guard");
        } else if (CARD_ROUTE.equals(cardKey)) {
            lblHeroMode.setText("Dijkstra Map");
        } else if (CARD_AUDIT.equals(cardKey)) {
            lblHeroMode.setText("Audit & Big-O");
        }
        if (bottomDock != null) {
            bottomDock.setActiveCard(cardKey);
        }
    }

    // ==================== VIEW 1: FEFO DYNAMICS (HERO TIMELINE + WAVE + HEAP + TABLE) ====================
    private JPanel buildTab1Dashboard() {
        JPanel root = new JPanel(new BorderLayout(12, 10));
        root.setOpaque(false);

        // Top: Signature Organic Rainbow Timeline + Acid-Lime Milestones + Capsule Pills + Wave Card + MinHeap Card!
        fefoTimelineCanvas = new DashboardCharts.FefoTimelineCanvas();
        fefoTimelineCanvas.setCallbacks(
                () -> txtBatchId.requestFocusInWindow(),
                this::triggerPriorityDispense
        );
        root.add(fefoTimelineCanvas, BorderLayout.NORTH);

        // Bottom: Left FEFO Priority Queue Table + Right Compact 2-Col Add Medicine Batch Form
        JPanel bottom = new JPanel(new BorderLayout(14, 0));
        bottom.setOpaque(false);

        Theme.RoundedPanel heapCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        heapCard.setLayout(new BorderLayout(10, 8));
        heapCard.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel heapHeader = new JPanel(new BorderLayout(10, 0));
        heapHeader.setOpaque(false);
        JPanel heapTitleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        heapTitleGroup.setOpaque(false);
        JLabel heapTitle = new JLabel("ExpiryMinHeap — FEFO Priority Queue");
        heapTitle.setFont(Theme.FONT_SECTION);
        heapTitle.setForeground(Theme.TEXT_PRIMARY);
        heapTitleGroup.add(heapTitle);
        heapTitleGroup.add(new Theme.PillBadge("Extract-Min O(log n)", Theme.LIME, Theme.CHARCOAL));

        Theme.ModernButton btnExtract = new Theme.ModernButton("Dispense Priority", Theme.CHARCOAL, Theme.CHARCOAL_HOVER);
        btnExtract.setIcon(new Theme.VectorIcon(Theme.IconType.PLAY, 12, Theme.LIME));
        btnExtract.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnExtract.addActionListener(e -> triggerPriorityDispense());
        heapHeader.add(heapTitleGroup, BorderLayout.WEST);
        heapHeader.add(btnExtract, BorderLayout.EAST);

        fefoTableModel = new DefaultTableModel(
                new String[]{"Batch", "Drug Name", "Ingredient", "Rack", "Qty", "Expiry", "Risk Score"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable fefoTable = new JTable(fefoTableModel);
        Theme.styleTable(fefoTable);
        fefoTable.setRowHeight(35);
        TableColumnModel fcm = fefoTable.getColumnModel();
        fcm.getColumn(0).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.MONO_ID));
        fcm.getColumn(3).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.RACK));
        fcm.getColumn(5).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.EXPIRY_DAYS));
        fcm.getColumn(6).setCellRenderer(new Theme.RiskBarCellRenderer());
        fcm.getColumn(0).setPreferredWidth(80);
        fcm.getColumn(1).setPreferredWidth(140);
        fcm.getColumn(2).setPreferredWidth(116);
        fcm.getColumn(3).setPreferredWidth(104);
        fcm.getColumn(4).setPreferredWidth(60);
        fcm.getColumn(5).setPreferredWidth(118);
        fcm.getColumn(6).setPreferredWidth(142);

        heapCard.add(heapHeader, BorderLayout.NORTH);
        heapCard.add(Theme.wrapTable(fefoTable), BorderLayout.CENTER);

        // Right Compact Add Batch Alabaster Card
        Theme.RoundedPanel formCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        formCard.setLayout(new BorderLayout(0, 8));
        formCard.setBorder(new EmptyBorder(12, 16, 12, 16));
        formCard.setPreferredSize(new Dimension(350, 0));

        JPanel formHead = new JPanel(new BorderLayout());
        formHead.setOpaque(false);
        JLabel formTitle = new JLabel("Add Medicine Batch");
        formTitle.setFont(Theme.FONT_SECTION);
        formTitle.setForeground(Theme.TEXT_PRIMARY);
        formHead.add(formTitle, BorderLayout.WEST);
        formHead.add(new Theme.PillBadge("Syncs 3 DSAs", Theme.BG_SURFACE_PURE, Theme.TEXT_SECONDARY, Theme.BORDER), BorderLayout.EAST);

        JPanel formBody = new JPanel(new GridBagLayout());
        formBody.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.gridx = 0;
        gc.insets = new Insets(0, 0, 5, 0);

        txtBatchId = Theme.createTextField(8, "B-111");
        txtRack = Theme.createTextField(8, "Rack C-03");
        txtDrugName = Theme.createTextField(8, "Augmentin 625mg");
        txtIngredient = Theme.createTextField(8, "Amoxicillin");
        txtPrice = Theme.createTextField(6, "12.50");
        txtQty = Theme.createTextField(6, "50");
        txtExpiryDays = Theme.createTextField(8, "14");
        Dimension fieldSz = new Dimension(100, 32);
        txtBatchId.setPreferredSize(fieldSz);
        txtRack.setPreferredSize(fieldSz);
        txtDrugName.setPreferredSize(fieldSz);
        txtIngredient.setPreferredSize(fieldSz);
        txtPrice.setPreferredSize(fieldSz);
        txtQty.setPreferredSize(fieldSz);
        txtExpiryDays.setPreferredSize(fieldSz);

        gc.gridy = 0;
        formBody.add(createTwoColRow("Batch ID", txtBatchId, "Rack Location", txtRack), gc);
        gc.gridy = 1;
        formBody.add(createTwoColRow("Drug Name", txtDrugName, "Active Ingredient", txtIngredient), gc);

        JPanel threeCol = new JPanel(new GridLayout(1, 3, 8, 0));
        threeCol.setOpaque(false);
        threeCol.add(createFieldGroup("Price ($)", txtPrice));
        threeCol.add(createFieldGroup("Stock Qty", txtQty));
        threeCol.add(createFieldGroup("Expiry (d)", txtExpiryDays));
        gc.gridy = 2;
        formBody.add(threeCol, gc);

        JPanel formBtns = new JPanel(new BorderLayout(8, 0));
        formBtns.setOpaque(false);
        Theme.ModernButton btnClear = Theme.ModernButton.secondary("Clear");
        btnClear.setBorder(new EmptyBorder(7, 14, 7, 14));
        btnClear.addActionListener(e -> clearBatchForm());
        Theme.ModernButton btnAdd = new Theme.ModernButton("Insert Batch", Theme.CHARCOAL, Theme.CHARCOAL_HOVER);
        btnAdd.setIcon(new Theme.VectorIcon(Theme.IconType.PLUS, 13, Theme.LIME));
        btnAdd.setBorder(new EmptyBorder(7, 14, 7, 14));
        btnAdd.addActionListener(e -> handleAddBatch());
        formBtns.add(btnClear, BorderLayout.WEST);
        formBtns.add(btnAdd, BorderLayout.CENTER);

        formCard.add(formHead, BorderLayout.NORTH);
        formCard.add(formBody, BorderLayout.CENTER);
        formCard.add(formBtns, BorderLayout.SOUTH);

        bottom.add(heapCard, BorderLayout.CENTER);
        bottom.add(formCard, BorderLayout.EAST);
        root.add(bottom, BorderLayout.CENTER);
        return root;
    }

    private JPanel createTwoColRow(String l1, Theme.ModernTextField f1, String l2, Theme.ModernTextField f2) {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        p.setOpaque(false);
        p.add(createFieldGroup(l1, f1));
        p.add(createFieldGroup(l2, f2));
        return p;
    }

    private JPanel createFieldGroup(String labelText, Theme.ModernTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_MUTED);
        p.add(lbl, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void clearBatchForm() {
        txtBatchId.setText("");
        txtDrugName.setText("");
        txtIngredient.setText("");
        txtRack.setText("");
        txtPrice.setText("");
        txtQty.setText("");
        txtExpiryDays.setText("");
    }

    private void handleAddBatch() {
        try {
            String id = txtBatchId.getText().trim();
            String name = txtDrugName.getText().trim();
            String ing = txtIngredient.getText().trim();
            String rack = txtRack.getText().trim();
            double price = Double.parseDouble(txtPrice.getText().trim());
            int qty = Integer.parseInt(txtQty.getText().trim());
            int days = Integer.parseInt(txtExpiryDays.getText().trim());

            if (id.isEmpty() || name.isEmpty() || ing.isEmpty() || rack.isEmpty() || price < 0 || qty < 0) {
                JOptionPane.showMessageDialog(this, "Please fill all fields with valid positive values.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            MedicineBatch batch = new MedicineBatch(id, name, ing, rack, price, qty, days);
            if (!engine.addBatch(batch)) {
                JOptionPane.showMessageDialog(this, "Batch ID already exists in MedicineHashTable.", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                return;
            }
            clearBatchForm();
            refreshAllViews();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price, Quantity, and Days Until Expiry must be numeric.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== VIEW 2: INVENTORY & FAST SEARCH ====================
    private JPanel buildTab2Inventory() {
        JPanel root = new JPanel(new BorderLayout(14, 12));
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(6, 0, 0, 0));

        JPanel topRow = new JPanel(new GridLayout(1, 2, 14, 0));
        topRow.setOpaque(false);

        // Card A: HashTable O(1) Lookup
        Theme.RoundedPanel hashCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        hashCard.setLayout(new BorderLayout(10, 10));
        hashCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel hashHeader = new JPanel(new BorderLayout());
        hashHeader.setOpaque(false);
        JLabel hashTitle = new JLabel("MedicineHashTable — Rack Finder");
        hashTitle.setFont(Theme.FONT_SECTION);
        hashTitle.setForeground(Theme.TEXT_PRIMARY);
        hashHeader.add(hashTitle, BorderLayout.WEST);
        hashHeader.add(new Theme.PillBadge("O(1) Hash Lookup", Theme.LIME, Theme.CHARCOAL), BorderLayout.EAST);

        JPanel hashInputRow = new JPanel(new BorderLayout(10, 0));
        hashInputRow.setOpaque(false);
        txtHashLookup = Theme.createTextField(14, "Enter Batch ID (e.g. B-101)...");
        Theme.ModernButton btnLookup = new Theme.ModernButton("Find Rack", Theme.CHARCOAL, Theme.CHARCOAL_HOVER);
        btnLookup.setIcon(new Theme.VectorIcon(Theme.IconType.SEARCH, 14, Theme.LIME));
        btnLookup.addActionListener(e -> performHashLookup());
        txtHashLookup.addActionListener(e -> performHashLookup());
        hashInputRow.add(txtHashLookup, BorderLayout.CENTER);
        hashInputRow.add(btnLookup, BorderLayout.EAST);

        hashResultPanel = new Theme.RoundedPanel(14, Theme.BG_SURFACE_PURE, false);
        hashResultPanel.setLayout(new BorderLayout());
        hashResultPanel.setBorder(new EmptyBorder(8, 12, 8, 12));
        lblHashResult = new JLabel("Enter a Batch ID or click any inventory row for instant O(1) lookup.");
        lblHashResult.setFont(Theme.FONT_BODY);
        lblHashResult.setForeground(Theme.TEXT_MUTED);
        hashResultPanel.add(lblHashResult, BorderLayout.CENTER);

        hashCard.add(hashHeader, BorderLayout.NORTH);
        hashCard.add(hashInputRow, BorderLayout.CENTER);
        hashCard.add(hashResultPanel, BorderLayout.SOUTH);

        // Card B: PrefixBinarySearch & MergeSorter
        Theme.RoundedPanel searchCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        searchCard.setLayout(new BorderLayout(10, 10));
        searchCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel searchHeader = new JPanel(new BorderLayout());
        searchHeader.setOpaque(false);
        JLabel searchTitle = new JLabel("PrefixBinarySearch & MergeSorter");
        searchTitle.setFont(Theme.FONT_SECTION);
        searchTitle.setForeground(Theme.TEXT_PRIMARY);
        JPanel searchBadges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBadges.setOpaque(false);
        searchBadges.add(new Theme.PillBadge("O(log n + k)", Theme.BG_SURFACE_PURE, Theme.TEXT_PRIMARY, Theme.BORDER));
        searchBadges.add(new Theme.PillBadge("O(n log n)", Theme.CHARCOAL, Color.WHITE));
        searchHeader.add(searchTitle, BorderLayout.WEST);
        searchHeader.add(searchBadges, BorderLayout.EAST);

        JPanel searchControls = new JPanel(new BorderLayout(10, 0));
        searchControls.setOpaque(false);
        txtPrefixSearch = Theme.createTextField(16, "Filter drug prefix (e.g. Am, Lip, Pan)...");
        txtPrefixSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshInventoryTable(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refreshInventoryTable(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refreshInventoryTable(); }
        });

        cmbSortBy = Theme.createComboBox(MergeSorter.SortBy.values());
        cmbSortBy.setPreferredSize(new Dimension(126, 36));
        cmbSortBy.addActionListener(e -> refreshInventoryTable());

        JPanel sortWrap = new JPanel(new BorderLayout(6, 0));
        sortWrap.setOpaque(false);
        JLabel lblSort = new JLabel("Sort");
        lblSort.setForeground(Theme.TEXT_MUTED);
        lblSort.setFont(Theme.FONT_SMALL_BOLD);
        sortWrap.add(lblSort, BorderLayout.WEST);
        sortWrap.add(cmbSortBy, BorderLayout.CENTER);

        searchControls.add(txtPrefixSearch, BorderLayout.CENTER);
        searchControls.add(sortWrap, BorderLayout.EAST);

        JPanel searchFooter = new JPanel(new BorderLayout(10, 0));
        searchFooter.setOpaque(false);
        JLabel searchHint = new JLabel("Live binary prefix filter with custom MergeSort.");
        searchHint.setFont(Theme.FONT_SMALL);
        searchHint.setForeground(Theme.TEXT_MUTED);
        lblMatchCount = new Theme.PillBadge("0 batches", Theme.BG_SURFACE_PURE, Theme.TEXT_PRIMARY, Theme.BORDER);
        searchFooter.add(searchHint, BorderLayout.CENTER);
        searchFooter.add(lblMatchCount, BorderLayout.EAST);

        searchCard.add(searchHeader, BorderLayout.NORTH);
        searchCard.add(searchControls, BorderLayout.CENTER);
        searchCard.add(searchFooter, BorderLayout.SOUTH);

        topRow.add(hashCard);
        topRow.add(searchCard);
        root.add(topRow, BorderLayout.NORTH);

        // Center Split: Master Table + Rack Stock Bar Chart
        JPanel mainSplit = new JPanel(new BorderLayout(14, 0));
        mainSplit.setOpaque(false);

        Theme.RoundedPanel tableCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        tableCard.setLayout(new BorderLayout(10, 10));
        tableCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel tblTitle = new JLabel("Master Inventory Catalog");
        tblTitle.setFont(Theme.FONT_SECTION);
        tblTitle.setForeground(Theme.TEXT_PRIMARY);
        JLabel tblHint = new JLabel("Click any row to trigger O(1) HashTable lookup");
        tblHint.setFont(Theme.FONT_SMALL);
        tblHint.setForeground(Theme.TEXT_MUTED);
        tableHeader.add(tblTitle, BorderLayout.WEST);
        tableHeader.add(tblHint, BorderLayout.EAST);

        inventoryTableModel = new DefaultTableModel(
                new String[]{"Batch", "Drug Name", "Ingredient", "Rack", "Price", "Qty", "Expiry", "Risk Score"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable invTable = new JTable(inventoryTableModel);
        Theme.styleTable(invTable);
        TableColumnModel icm = invTable.getColumnModel();
        icm.getColumn(0).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.MONO_ID));
        icm.getColumn(3).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.RACK));
        icm.getColumn(4).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.PRICE_BOLD));
        icm.getColumn(6).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.EXPIRY_DAYS));
        icm.getColumn(7).setCellRenderer(new Theme.RiskBarCellRenderer());

        icm.getColumn(0).setPreferredWidth(78);
        icm.getColumn(1).setPreferredWidth(134);
        icm.getColumn(2).setPreferredWidth(112);
        icm.getColumn(3).setPreferredWidth(104);
        icm.getColumn(4).setPreferredWidth(72);
        icm.getColumn(5).setPreferredWidth(58);
        icm.getColumn(6).setPreferredWidth(116);
        icm.getColumn(7).setPreferredWidth(132);

        invTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = invTable.getSelectedRow();
                if (r >= 0) {
                    String batchId = inventoryTableModel.getValueAt(r, 0).toString();
                    txtHashLookup.setText(batchId);
                    performHashLookup();
                }
            }
        });

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(Theme.wrapTable(invTable), BorderLayout.CENTER);

        Theme.RoundedPanel rackCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        rackCard.setLayout(new BorderLayout(0, 10));
        rackCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        rackCard.setPreferredSize(new Dimension(280, 0));

        JPanel rackTop = new JPanel(new BorderLayout(0, 4));
        rackTop.setOpaque(false);
        JLabel rackTitle = new JLabel("Stock by Rack Zone");
        rackTitle.setFont(Theme.FONT_SECTION);
        rackTitle.setForeground(Theme.TEXT_PRIMARY);
        rackTop.add(rackTitle, BorderLayout.WEST);
        rackTop.add(new Theme.CircleIconButton(Theme.IconType.SCALE, 30, Theme.BG_SURFACE_PURE, Theme.BG_SURFACE_ALT, Theme.CHARCOAL), BorderLayout.EAST);

        rackStockChart = new DashboardCharts.RackStockChart();

        Theme.RoundedPanel valBox = new Theme.RoundedPanel(18, Theme.CHARCOAL, false);
        valBox.setBorderColor(null);
        valBox.setLayout(new BorderLayout(0, 2));
        valBox.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel valCap = new JLabel("TOTAL VALUATION");
        valCap.setFont(Theme.FONT_SMALL_BOLD);
        valCap.setForeground(Theme.LIME);
        lblInventoryValue = new JLabel("$0.00");
        lblInventoryValue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblInventoryValue.setForeground(Color.WHITE);
        valBox.add(valCap, BorderLayout.NORTH);
        valBox.add(lblInventoryValue, BorderLayout.CENTER);

        rackCard.add(rackTop, BorderLayout.NORTH);
        rackCard.add(rackStockChart, BorderLayout.CENTER);
        rackCard.add(valBox, BorderLayout.SOUTH);

        mainSplit.add(tableCard, BorderLayout.CENTER);
        mainSplit.add(rackCard, BorderLayout.EAST);
        root.add(mainSplit, BorderLayout.CENTER);
        return root;
    }

    private void performHashLookup() {
        String id = txtHashLookup.getText().trim();
        if (id.isEmpty()) {
            hashResultPanel.setFillColor(Theme.WARNING_BG);
            hashResultPanel.setBorderColor(Theme.WARNING_BORDER);
            lblHashResult.setForeground(Theme.WARNING);
            lblHashResult.setText("Please enter a Batch ID (e.g. B-101).");
            return;
        }
        long start = System.nanoTime();
        MedicineBatch found = engine.lookupByBatchId(id);
        long elapsed = System.nanoTime() - start;

        if (found == null) {
            hashResultPanel.setFillColor(Theme.DANGER_BG);
            hashResultPanel.setBorderColor(Theme.DANGER_BORDER);
            lblHashResult.setForeground(Theme.DANGER);
            lblHashResult.setText("Batch '" + id + "' not found (" + elapsed + " ns).");
        } else {
            hashResultPanel.setFillColor(Theme.SUCCESS_BG);
            hashResultPanel.setBorderColor(Theme.SUCCESS_BORDER);
            lblHashResult.setForeground(Theme.SUCCESS);
            lblHashResult.setText(String.format("FOUND in %d ns  •  %s  |  %s  |  Qty: %d  |  $%.2f",
                    elapsed, found.getDrugName(), found.getRackLocation(), found.getStockQty(), found.getUnitPrice()));
        }
    }

    // ==================== VIEW 3: PATIENTS & QUEUE MANAGEMENT ====================
    private JPanel buildTabPatients() {
        JPanel root = new JPanel(new BorderLayout(14, 12));
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(6, 0, 0, 0));

        // Top: Live PatientCircularQueue Diagram Card
        Theme.RoundedPanel diagramCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        diagramCard.setLayout(new BorderLayout(0, 4));
        diagramCard.setBorder(new EmptyBorder(12, 18, 10, 18));
        diagramCard.setPreferredSize(new Dimension(0, 164));

        JPanel dHead = new JPanel(new BorderLayout());
        dHead.setOpaque(false);
        JLabel dTitle = new JLabel("Live PatientCircularQueue Diagram");
        dTitle.setFont(Theme.FONT_SECTION);
        dTitle.setForeground(Theme.TEXT_PRIMARY);
        dHead.add(dTitle, BorderLayout.WEST);
        dHead.add(new Theme.PillBadge("O(1) FIFO Ring Buffer", Theme.LIME, Theme.CHARCOAL), BorderLayout.EAST);

        circularQueueDiagram = new DashboardCharts.CircularQueueDiagram();
        diagramCard.add(dHead, BorderLayout.NORTH);
        diagramCard.add(circularQueueDiagram, BorderLayout.CENTER);
        root.add(diagramCard, BorderLayout.NORTH);

        // Bottom Split: Queue Table + Add New Patient Card
        JPanel bottom = new JPanel(new BorderLayout(14, 0));
        bottom.setOpaque(false);

        Theme.RoundedPanel queueTableCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        queueTableCard.setLayout(new BorderLayout(10, 10));
        queueTableCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel qHeader = new JPanel(new BorderLayout(10, 0));
        qHeader.setOpaque(false);
        JPanel qTitleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        qTitleWrap.setOpaque(false);
        JLabel qTitle = new JLabel("Waiting Patient Queue");
        qTitle.setFont(Theme.FONT_SECTION);
        qTitle.setForeground(Theme.TEXT_PRIMARY);
        qTitleWrap.add(qTitle);
        qTitleWrap.add(new Theme.PillBadge("FIFO Order", Theme.BG_SURFACE_PURE, Theme.TEXT_SECONDARY, Theme.BORDER));

        Theme.ModernButton btnCallToPos = new Theme.ModernButton("Call Next Patient to POS", Theme.CHARCOAL, Theme.CHARCOAL_HOVER);
        btnCallToPos.setIcon(new Theme.VectorIcon(Theme.IconType.PLAY, 12, Theme.LIME));
        btnCallToPos.addActionListener(e -> {
            PatientTicket next = engine.callNextPatient();
            if (next == null) {
                JOptionPane.showMessageDialog(this, "No patients waiting in the queue.", "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            engine.clearCart();
            String[] req = next.getRequestedBatchIds();
            for (int i = 0; i < req.length; i++) {
                engine.addToCart(req[i], 1);
            }
            refreshAllViews();
            switchView(CARD_POS);
        });
        qHeader.add(qTitleWrap, BorderLayout.WEST);
        qHeader.add(btnCallToPos, BorderLayout.EAST);

        patientsTableModel = new DefaultTableModel(
                new String[]{"Pos", "Ticket", "Patient Name", "Prescribed Medicines", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable patientsTable = new JTable(patientsTableModel);
        Theme.styleTable(patientsTable);
        TableColumnModel pcm = patientsTable.getColumnModel();
        pcm.getColumn(1).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.MONO_ID));
        pcm.getColumn(4).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.QUEUE_STATUS));
        pcm.getColumn(0).setPreferredWidth(54);
        pcm.getColumn(1).setPreferredWidth(86);
        pcm.getColumn(2).setPreferredWidth(175);
        pcm.getColumn(3).setPreferredWidth(300);
        pcm.getColumn(4).setPreferredWidth(105);

        queueTableCard.add(qHeader, BorderLayout.NORTH);
        queueTableCard.add(Theme.wrapTable(patientsTable), BorderLayout.CENTER);

        // Right: Add New Patient Form
        Theme.RoundedPanel addPatientCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        addPatientCard.setLayout(new BorderLayout(0, 10));
        addPatientCard.setBorder(new EmptyBorder(14, 18, 14, 18));
        addPatientCard.setPreferredSize(new Dimension(410, 0));

        JPanel formHead = new JPanel(new BorderLayout());
        formHead.setOpaque(false);
        JLabel formTitle = new JLabel("Add New Patient");
        formTitle.setFont(Theme.FONT_SECTION);
        formTitle.setForeground(Theme.TEXT_PRIMARY);
        formHead.add(formTitle, BorderLayout.WEST);
        formHead.add(new Theme.CircleIconButton(Theme.IconType.USERS, 30, Theme.BG_SURFACE_PURE, Theme.BG_SURFACE_ALT, Theme.CHARCOAL), BorderLayout.EAST);

        JPanel formBody = new JPanel(new GridBagLayout());
        formBody.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.gridx = 0;
        gc.insets = new Insets(0, 0, 8, 0);

        txtPatientName = Theme.createTextField(16, "Enter patient full name (e.g. Kasun Perera)");
        txtPatientName.addActionListener(e -> handleRegisterPatient());
        gc.gridy = 0;
        formBody.add(createFieldGroup("Patient Full Name", txtPatientName), gc);

        JPanel rxSelectGroup = new JPanel(new BorderLayout(0, 4));
        rxSelectGroup.setOpaque(false);
        JLabel rxLbl = new JLabel("Prescription Medicines (Optional)");
        rxLbl.setFont(Theme.FONT_SMALL_BOLD);
        rxLbl.setForeground(Theme.TEXT_MUTED);

        JPanel rxRow = new JPanel(new BorderLayout(8, 0));
        rxRow.setOpaque(false);
        cmbPatientMed = Theme.createComboBox(new MedicineBatch[0]);
        cmbPatientMed.setPreferredSize(new Dimension(220, 36));
        Theme.ModernButton btnAddRx = Theme.ModernButton.secondary("+ Add");
        btnAddRx.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnAddRx.addActionListener(e -> {
            MedicineBatch sel = (MedicineBatch) cmbPatientMed.getSelectedItem();
            if (sel != null) {
                addSelectedRx(sel.getBatchId());
            }
        });
        rxRow.add(cmbPatientMed, BorderLayout.CENTER);
        rxRow.add(btnAddRx, BorderLayout.EAST);
        rxSelectGroup.add(rxLbl, BorderLayout.NORTH);
        rxSelectGroup.add(rxRow, BorderLayout.CENTER);
        gc.gridy = 1;
        formBody.add(rxSelectGroup, gc);

        Theme.RoundedPanel rxBox = new Theme.RoundedPanel(16, Theme.BG_SURFACE_PURE, false);
        rxBox.setLayout(new BorderLayout());
        rxBox.setBorder(new EmptyBorder(6, 8, 6, 8));
        selectedRxChipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        selectedRxChipsPanel.setOpaque(false);
        rxBox.add(Theme.wrapScroll(selectedRxChipsPanel), BorderLayout.CENTER);

        gc.gridy = 2;
        gc.weighty = 1.0;
        gc.fill = GridBagConstraints.BOTH;
        formBody.add(rxBox, gc);

        patientStatusBanner = new Theme.RoundedPanel(14, Theme.BG_SURFACE_PURE, false);
        patientStatusBanner.setLayout(new BorderLayout());
        patientStatusBanner.setBorder(new EmptyBorder(7, 10, 7, 10));
        lblPatientStatus = new JLabel("Add a name and optional medicines, then register.");
        lblPatientStatus.setFont(Theme.FONT_SMALL);
        lblPatientStatus.setForeground(Theme.TEXT_MUTED);
        patientStatusBanner.add(lblPatientStatus, BorderLayout.CENTER);

        gc.gridy = 3;
        gc.weighty = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 2, 0);
        formBody.add(patientStatusBanner, gc);

        JPanel formBtns = new JPanel(new BorderLayout(8, 0));
        formBtns.setOpaque(false);
        Theme.ModernButton btnReset = Theme.ModernButton.secondary("Clear");
        btnReset.addActionListener(e -> {
            txtPatientName.setText("");
            selectedRxCount = 0;
            refreshSelectedRxChips();
        });
        Theme.ModernButton btnReg = new Theme.ModernButton("Register & Add to Queue", Theme.CHARCOAL, Theme.CHARCOAL_HOVER);
        btnReg.setIcon(new Theme.VectorIcon(Theme.IconType.PLUS, 14, Theme.LIME));
        btnReg.addActionListener(e -> handleRegisterPatient());
        formBtns.add(btnReset, BorderLayout.WEST);
        formBtns.add(btnReg, BorderLayout.CENTER);

        addPatientCard.add(formHead, BorderLayout.NORTH);
        addPatientCard.add(formBody, BorderLayout.CENTER);
        addPatientCard.add(formBtns, BorderLayout.SOUTH);

        bottom.add(queueTableCard, BorderLayout.CENTER);
        bottom.add(addPatientCard, BorderLayout.EAST);
        root.add(bottom, BorderLayout.CENTER);

        refreshSelectedRxChips();
        return root;
    }

    private void addSelectedRx(String batchId) {
        for (int i = 0; i < selectedRxCount; i++) {
            if (selectedRxIds[i].equalsIgnoreCase(batchId)) {
                return;
            }
        }
        if (selectedRxCount == selectedRxIds.length) {
            String[] next = new String[selectedRxIds.length * 2];
            for (int i = 0; i < selectedRxCount; i++) {
                next[i] = selectedRxIds[i];
            }
            selectedRxIds = next;
        }
        selectedRxIds[selectedRxCount++] = batchId;
        refreshSelectedRxChips();
    }

    private void removeSelectedRx(int index) {
        if (index < 0 || index >= selectedRxCount) {
            return;
        }
        for (int i = index; i < selectedRxCount - 1; i++) {
            selectedRxIds[i] = selectedRxIds[i + 1];
        }
        selectedRxIds[--selectedRxCount] = null;
        refreshSelectedRxChips();
    }

    private void refreshSelectedRxChips() {
        if (selectedRxChipsPanel == null) {
            return;
        }
        selectedRxChipsPanel.removeAll();
        if (selectedRxCount == 0) {
            JLabel empty = new JLabel("No medicines selected (Walk-in consultation)");
            empty.setFont(Theme.FONT_SMALL);
            empty.setForeground(Theme.TEXT_MUTED);
            selectedRxChipsPanel.add(empty);
        } else {
            for (int i = 0; i < selectedRxCount; i++) {
                final int idx = i;
                MedicineBatch b = engine.lookupByBatchId(selectedRxIds[i]);
                String text = (b != null ? b.getBatchId() + " " + b.getDrugName() : selectedRxIds[i]) + "  ×";
                Theme.PillBadge chip = new Theme.PillBadge(text, Theme.CAPSULE_GRAY, Color.WHITE);
                chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                chip.setToolTipText("Click to remove from prescription");
                chip.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        removeSelectedRx(idx);
                    }
                });
                selectedRxChipsPanel.add(chip);
            }
        }
        selectedRxChipsPanel.revalidate();
        selectedRxChipsPanel.repaint();
    }

    private void handleRegisterPatient() {
        String name = txtPatientName.getText().trim();
        if (name.isEmpty()) {
            patientStatusBanner.setFillColor(Theme.WARNING_BG);
            patientStatusBanner.setBorderColor(Theme.WARNING_BORDER);
            lblPatientStatus.setForeground(Theme.WARNING);
            lblPatientStatus.setText("Please enter the patient's full name first.");
            txtPatientName.requestFocusInWindow();
            return;
        }
        String[] rx = new String[selectedRxCount];
        for (int i = 0; i < selectedRxCount; i++) {
            rx[i] = selectedRxIds[i];
        }
        engine.enqueueWalkInPatient(name, rx);
        PatientTicket[] allWaiting = engine.getWaitingPatients();
        String ticketNo = allWaiting.length > 0 ? allWaiting[allWaiting.length - 1].getTicketNumber() : "New Ticket";

        txtPatientName.setText("");
        int rxAdded = selectedRxCount;
        selectedRxCount = 0;
        refreshSelectedRxChips();
        refreshAllViews();

        patientStatusBanner.setFillColor(Theme.SUCCESS_BG);
        patientStatusBanner.setBorderColor(Theme.SUCCESS_BORDER);
        lblPatientStatus.setForeground(Theme.SUCCESS);
        lblPatientStatus.setText("Added " + ticketNo + " • " + name
                + (rxAdded > 0 ? " (" + rxAdded + " medicines)" : " (Walk-in)") + " to queue!");
    }

    // ==================== VIEW 4: POS BILLING & BFS SHORTEST PATH GUARD ====================
    private JPanel buildTab3Pos() {
        JPanel root = new JPanel(new BorderLayout(14, 10));
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(4, 0, 0, 0));

        // Top: Patient CircularQueue Bar
        Theme.RoundedPanel queueCard = new Theme.RoundedPanel(22, Theme.BG_SURFACE);
        queueCard.setLayout(new BorderLayout(14, 4));
        queueCard.setBorder(new EmptyBorder(10, 16, 10, 16));

        JPanel queueLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        queueLeft.setOpaque(false);
        lblCurrentTicketBadge = new Theme.PillBadge("WALK-IN", Theme.LIME, Theme.CHARCOAL);
        lblCurrentPatient = new JLabel("Walk-In Counter");
        lblCurrentPatient.setFont(Theme.FONT_SECTION);
        lblCurrentPatient.setForeground(Theme.TEXT_PRIMARY);
        waitingChipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        waitingChipsPanel.setOpaque(false);
        queueLeft.add(lblCurrentTicketBadge);
        queueLeft.add(lblCurrentPatient);
        queueLeft.add(waitingChipsPanel);

        JPanel queueActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        queueActions.setOpaque(false);
        txtWalkInName = Theme.createTextField(12, "Walk-in name...");
        Theme.ModernButton btnEnqueue = Theme.ModernButton.secondary("Enqueue");
        btnEnqueue.setBorder(new EmptyBorder(7, 14, 7, 14));
        btnEnqueue.addActionListener(e -> {
            String name = txtWalkInName.getText().trim();
            if (!name.isEmpty()) {
                engine.enqueueWalkInPatient(name, new String[0]);
                txtWalkInName.setText("");
                refreshAllViews();
            }
        });
        Theme.ModernButton btnCallNext = new Theme.ModernButton("Call Next", Theme.CHARCOAL, Theme.CHARCOAL_HOVER);
        btnCallNext.setIcon(new Theme.VectorIcon(Theme.IconType.USERS, 14, Theme.LIME));
        btnCallNext.setBorder(new EmptyBorder(7, 14, 7, 14));
        btnCallNext.addActionListener(e -> {
            PatientTicket next = engine.callNextPatient();
            if (next == null) {
                JOptionPane.showMessageDialog(this, "Patient queue is empty.", "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
            } else {
                engine.clearCart();
                String[] req = next.getRequestedBatchIds();
                for (int i = 0; i < req.length; i++) {
                    engine.addToCart(req[i], 1);
                }
            }
            refreshAllViews();
        });
        queueActions.add(txtWalkInName);
        queueActions.add(btnEnqueue);
        queueActions.add(btnCallNext);

        queueCard.add(queueLeft, BorderLayout.CENTER);
        queueCard.add(queueActions, BorderLayout.EAST);
        root.add(queueCard, BorderLayout.NORTH);

        // Main Split: Left Cart Workspace, Right BFS Shortest-Path Guard + Graph + Topo + Checkout
        JPanel split = new JPanel(new BorderLayout(14, 0));
        split.setOpaque(false);

        Theme.RoundedPanel cartCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        cartCard.setLayout(new BorderLayout(10, 10));
        cartCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel cartTopBar = new JPanel(new BorderLayout(8, 8));
        cartTopBar.setOpaque(false);

        JPanel cartTitleRow = new JPanel(new BorderLayout());
        cartTitleRow.setOpaque(false);
        JLabel cartTitle = new JLabel("Prescription Cart & ActionStack");
        cartTitle.setFont(Theme.FONT_SECTION);
        cartTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel stackBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        stackBtns.setOpaque(false);
        btnUndo = Theme.ModernButton.secondary("Undo");
        btnUndo.setIcon(new Theme.VectorIcon(Theme.IconType.UNDO, 14, Theme.CHARCOAL));
        btnUndo.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnUndo.addActionListener(e -> { engine.undoLastAction(); refreshPosState(); });
        btnRedo = Theme.ModernButton.secondary("Redo");
        btnRedo.setIcon(new Theme.VectorIcon(Theme.IconType.REDO, 14, Theme.CHARCOAL));
        btnRedo.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnRedo.addActionListener(e -> { engine.redoLastAction(); refreshPosState(); });
        stackBtns.add(btnUndo);
        stackBtns.add(btnRedo);
        cartTitleRow.add(cartTitle, BorderLayout.WEST);
        cartTitleRow.add(stackBtns, BorderLayout.EAST);

        JPanel addRow = new JPanel(new BorderLayout(10, 0));
        addRow.setOpaque(false);
        cmbPosMedicine = Theme.createComboBox(new MedicineBatch[0]);
        cmbPosMedicine.setPreferredSize(new Dimension(280, 36));

        JPanel qtyAndBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        qtyAndBtns.setOpaque(false);
        JLabel lblQty = new JLabel("Qty:");
        lblQty.setFont(Theme.FONT_SMALL_BOLD);
        lblQty.setForeground(Theme.TEXT_MUTED);
        txtPosQty = Theme.createTextField(4, "1");
        txtPosQty.setText("1");
        txtPosQty.setPreferredSize(new Dimension(54, 36));

        Theme.ModernButton btnAddCart = new Theme.ModernButton("Add to Cart", Theme.CHARCOAL, Theme.CHARCOAL_HOVER);
        btnAddCart.setIcon(new Theme.VectorIcon(Theme.IconType.PLUS, 13, Theme.LIME));
        btnAddCart.addActionListener(e -> {
            MedicineBatch selected = (MedicineBatch) cmbPosMedicine.getSelectedItem();
            if (selected == null) {
                return;
            }
            try {
                int qty = Integer.parseInt(txtPosQty.getText().trim());
                if (!engine.addToCart(selected.getBatchId(), qty)) {
                    JOptionPane.showMessageDialog(this, "Insufficient stock or invalid quantity.", "Stock Alert", JOptionPane.WARNING_MESSAGE);
                }
                refreshPosState();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Quantity must be an integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        qtyAndBtns.add(lblQty);
        qtyAndBtns.add(txtPosQty);
        qtyAndBtns.add(btnAddCart);
        addRow.add(cmbPosMedicine, BorderLayout.CENTER);
        addRow.add(qtyAndBtns, BorderLayout.EAST);

        cartTopBar.add(cartTitleRow, BorderLayout.NORTH);
        cartTopBar.add(addRow, BorderLayout.SOUTH);

        cartTableModel = new DefaultTableModel(
                new String[]{"Batch", "Drug Name", "Ingredient", "Unit Price", "Qty", "Line Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable cartTable = new JTable(cartTableModel);
        Theme.styleTable(cartTable);
        TableColumnModel ccm = cartTable.getColumnModel();
        ccm.getColumn(0).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.MONO_ID));
        ccm.getColumn(3).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.PRICE_BOLD));
        ccm.getColumn(5).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.PRICE_BOLD));
        ccm.getColumn(0).setPreferredWidth(80);
        ccm.getColumn(1).setPreferredWidth(150);
        ccm.getColumn(2).setPreferredWidth(120);
        ccm.getColumn(3).setPreferredWidth(85);
        ccm.getColumn(4).setPreferredWidth(54);
        ccm.getColumn(5).setPreferredWidth(90);

        JPanel cartFooter = new JPanel(new BorderLayout());
        cartFooter.setOpaque(false);
        JLabel cartTip = new JLabel("Select a row to remove (Undo/Redo supported via ActionStack)");
        cartTip.setFont(Theme.FONT_SMALL);
        cartTip.setForeground(Theme.TEXT_MUTED);
        Theme.ModernButton btnRemoveSelected = new Theme.ModernButton(
                "Remove Selected", Theme.DANGER_BG, Theme.DANGER_BG_HOVER, Theme.DANGER, Theme.DANGER_BORDER);
        btnRemoveSelected.setIcon(new Theme.VectorIcon(Theme.IconType.TRASH, 14, Theme.DANGER));
        btnRemoveSelected.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnRemoveSelected.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row >= 0) {
                String batchId = (String) cartTableModel.getValueAt(row, 0);
                int qty = Integer.parseInt(cartTableModel.getValueAt(row, 4).toString());
                engine.removeFromCart(batchId, qty);
                refreshPosState();
            }
        });
        cartFooter.add(cartTip, BorderLayout.WEST);
        cartFooter.add(btnRemoveSelected, BorderLayout.EAST);

        cartCard.add(cartTopBar, BorderLayout.NORTH);
        cartCard.add(Theme.wrapTable(cartTable), BorderLayout.CENTER);
        cartCard.add(cartFooter, BorderLayout.SOUTH);

        // Right Column: Guard Card + Live BFS Shortest Path Graph + Topo Sort + Summary
        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setPreferredSize(new Dimension(396, 0));

        interactionCard = new Theme.RoundedPanel(22, Theme.SUCCESS_BG);
        interactionCard.setBorderColor(Theme.SUCCESS_BORDER);
        interactionCard.setLayout(new BorderLayout(10, 4));
        interactionCard.setBorder(new EmptyBorder(10, 14, 10, 14));
        interactionCard.setPreferredSize(new Dimension(396, 108));
        interactionCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 134));

        JPanel interTop = new JPanel(new BorderLayout(8, 0));
        interTop.setOpaque(false);
        lblInteractionIcon = new JLabel(new Theme.VectorIcon(Theme.IconType.SHIELD_OK, 19, Theme.SUCCESS));
        lblInteractionHeader = new JLabel("Interaction Guard — SAFE");
        lblInteractionHeader.setFont(Theme.FONT_BODY_BOLD);
        lblInteractionHeader.setForeground(Theme.SUCCESS);
        interTop.add(lblInteractionIcon, BorderLayout.WEST);
        interTop.add(lblInteractionHeader, BorderLayout.CENTER);

        lblInteractionDetail = new JLabel("<html><body style='width:274px'>No drug interactions detected via DrugInteractionGraph BFS.</body></html>");
        lblInteractionDetail.setFont(Theme.FONT_SMALL);
        lblInteractionDetail.setForeground(Theme.TEXT_SECONDARY);
        lblInteractionDetail.setVerticalAlignment(SwingConstants.TOP);

        interactionCard.add(interTop, BorderLayout.NORTH);
        interactionCard.add(lblInteractionDetail, BorderLayout.CENTER);

        Theme.RoundedPanel graphCard = new Theme.RoundedPanel(22, Theme.BG_SURFACE);
        graphCard.setLayout(new BorderLayout(0, 4));
        graphCard.setBorder(new EmptyBorder(10, 14, 8, 14));
        graphCard.setPreferredSize(new Dimension(396, 168));
        graphCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        JPanel gHead = new JPanel(new BorderLayout());
        gHead.setOpaque(false);
        JLabel gTitle = new JLabel("Drug Interaction Graph");
        gTitle.setFont(Theme.FONT_BODY_BOLD);
        gTitle.setForeground(Theme.TEXT_PRIMARY);
        gHead.add(gTitle, BorderLayout.WEST);
        gHead.add(new Theme.PillBadge("BFS Shortest Path", Theme.LIME, Theme.CHARCOAL), BorderLayout.EAST);
        interactionGraphDiagram = new DashboardCharts.InteractionGraphDiagram();
        graphCard.add(gHead, BorderLayout.NORTH);
        graphCard.add(interactionGraphDiagram, BorderLayout.CENTER);

        Theme.RoundedPanel dosageCard = new Theme.RoundedPanel(22, Theme.BG_SURFACE);
        dosageCard.setLayout(new BorderLayout(0, 4));
        dosageCard.setBorder(new EmptyBorder(10, 14, 8, 14));
        dosageCard.setPreferredSize(new Dimension(396, 86));
        dosageCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));
        JPanel dHead = new JPanel(new BorderLayout());
        dHead.setOpaque(false);
        JLabel dTitle = new JLabel("Safe Dosage Sequence");
        dTitle.setFont(Theme.FONT_BODY_BOLD);
        dTitle.setForeground(Theme.TEXT_PRIMARY);
        dHead.add(dTitle, BorderLayout.WEST);
        dHead.add(new Theme.PillBadge("Topo Sort", Theme.BG_SURFACE_PURE, Theme.TEXT_SECONDARY, Theme.BORDER), BorderLayout.EAST);
        dosageChipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        dosageChipsPanel.setOpaque(false);
        dosageCard.add(dHead, BorderLayout.NORTH);
        dosageCard.add(dosageChipsPanel, BorderLayout.CENTER);

        Theme.RoundedPanel summaryCard = new Theme.RoundedPanel(22, Theme.BG_SURFACE);
        summaryCard.setLayout(new BorderLayout(0, 8));
        summaryCard.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel sumLines = new JPanel();
        sumLines.setOpaque(false);
        sumLines.setLayout(new BoxLayout(sumLines, BoxLayout.Y_AXIS));

        lblCartSummaryPatient = new JLabel("Walk-In Counter");
        lblCartSummaryPatient.setFont(Theme.FONT_BODY_BOLD);
        lblCartSummaryPatient.setForeground(Theme.TEXT_PRIMARY);
        lblCartItemCount = new JLabel("0 lines");
        lblCartItemCount.setFont(Theme.FONT_BODY_BOLD);
        lblCartItemCount.setForeground(Theme.TEXT_PRIMARY);
        lblCartTotal = new JLabel("$0.00");
        lblCartTotal.setFont(Theme.FONT_KPI);
        lblCartTotal.setForeground(Theme.TEXT_PRIMARY);

        JPanel r1 = createSummaryRow("Patient", lblCartSummaryPatient);
        r1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        JPanel r2 = createSummaryRow("Items", lblCartItemCount);
        r2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        JPanel r3 = createSummaryRow("Total Payable", lblCartTotal);
        r3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        sumLines.add(r1);
        sumLines.add(Box.createVerticalStrut(4));
        sumLines.add(r2);
        sumLines.add(Box.createVerticalStrut(6));
        sumLines.add(sep);
        sumLines.add(Box.createVerticalStrut(6));
        sumLines.add(r3);
        sumLines.add(Box.createVerticalGlue());

        btnCheckout = new Theme.ModernButton("Complete Checkout & Print", Theme.CHARCOAL, Theme.CHARCOAL_HOVER);
        btnCheckout.setIcon(new Theme.VectorIcon(Theme.IconType.CHECK, 15, Theme.LIME));
        btnCheckout.setPreferredSize(new Dimension(0, 40));
        btnCheckout.addActionListener(e -> handleCheckout());

        summaryCard.add(sumLines, BorderLayout.CENTER);
        summaryCard.add(btnCheckout, BorderLayout.SOUTH);

        rightCol.add(interactionCard);
        rightCol.add(Box.createVerticalStrut(8));
        rightCol.add(graphCard);
        rightCol.add(Box.createVerticalStrut(8));
        rightCol.add(dosageCard);
        rightCol.add(Box.createVerticalStrut(8));
        rightCol.add(summaryCard);

        split.add(cartCard, BorderLayout.CENTER);
        split.add(rightCol, BorderLayout.EAST);
        root.add(split, BorderLayout.CENTER);
        return root;
    }

    private JPanel createSummaryRow(String label, JLabel value) {
        JPanel r = new JPanel(new BorderLayout());
        r.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_BODY);
        l.setForeground(Theme.TEXT_MUTED);
        r.add(l, BorderLayout.WEST);
        r.add(value, BorderLayout.EAST);
        return r;
    }

    private void handleCheckout() {
        String[] seq = engine.getCartDosageSequence();
        SaleRecord sale = engine.checkout(null);
        if (sale == null) {
            JOptionPane.showMessageDialog(this, "Cart is empty or blocked by a SEVERE drug interaction.", "Checkout Blocked", JOptionPane.ERROR_MESSAGE);
            return;
        }
        StringBuilder seqText = new StringBuilder();
        for (int i = 0; i < seq.length; i++) {
            if (i > 0) {
                seqText.append("  ->  ");
            }
            seqText.append(seq[i]);
        }
        JOptionPane.showMessageDialog(this,
                "Invoice: " + sale.getInvoiceId()
                        + "\nPatient: " + sale.getPatientName()
                        + "\nItems: " + sale.getDrugsSummary()
                        + String.format("\nTotal Paid: $%.2f", sale.getTotalAmount())
                        + "\n\nRecommended Dosage Sequence (Topological Sort):\n"
                        + (seqText.length() > 0 ? seqText.toString() : "Standard Administration"),
                "Checkout Complete", JOptionPane.INFORMATION_MESSAGE);
        refreshAllViews();
    }

    // ==================== VIEW 5: DIJKSTRA PHARMACY ROUTE MAP (LEARNING OUTCOME 4) ====================
    private JPanel buildTabRouteMap() {
        JPanel root = new JPanel(new BorderLayout(14, 0));
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(6, 0, 0, 0));

        // Left: Interactive Stylized Warm-Stone City & Pharmacy Map Card
        Theme.RoundedPanel mapCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        mapCard.setLayout(new BorderLayout(0, 10));
        mapCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel mapHeader = new JPanel(new BorderLayout(10, 0));
        mapHeader.setOpaque(false);
        JPanel mapTitleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        mapTitleWrap.setOpaque(false);
        JLabel mapTitle = new JLabel("Medical District Delivery & Closest Pharmacy Map");
        mapTitle.setFont(Theme.FONT_SECTION);
        mapTitle.setForeground(Theme.TEXT_PRIMARY);
        mapTitleWrap.add(mapTitle);
        mapTitleWrap.add(new Theme.PillBadge("Dijkstra O((V+E) log V)", Theme.LIME, Theme.CHARCOAL));

        JLabel mapTip = new JLabel("Click any location pin to recalculate shortest route");
        mapTip.setFont(Theme.FONT_SMALL);
        mapTip.setForeground(Theme.TEXT_MUTED);
        mapHeader.add(mapTitleWrap, BorderLayout.WEST);
        mapHeader.add(mapTip, BorderLayout.EAST);

        routeMapPanel = new DashboardCharts.RouteMapPanel();
        routeMapPanel.setNodeClickListener(nodeId -> {
            PharmacyRouteGraph.LocationNode start = (PharmacyRouteGraph.LocationNode) cmbRouteStart.getSelectedItem();
            if (start != null && start.getId() == nodeId) {
                return;
            }
            for (int i = 0; i < cmbRouteTarget.getItemCount(); i++) {
                if (cmbRouteTarget.getItemAt(i).getId() == nodeId) {
                    cmbRouteTarget.setSelectedIndex(i);
                    break;
                }
            }
            refreshRouteMap();
        });

        mapCard.add(mapHeader, BorderLayout.NORTH);
        mapCard.add(routeMapPanel, BorderLayout.CENTER);

        // Right: Dijkstra Controls, Closest Pharmacy Finder, Traffic Toggle & Distance Table
        Theme.RoundedPanel ctrlCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        ctrlCard.setLayout(new BorderLayout(0, 10));
        ctrlCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        ctrlCard.setPreferredSize(new Dimension(396, 0));

        JPanel ctrlTop = new JPanel(new GridBagLayout());
        ctrlTop.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.gridx = 0;
        gc.insets = new Insets(0, 0, 8, 0);

        JPanel headRow = new JPanel(new BorderLayout());
        headRow.setOpaque(false);
        JLabel ctrlTitle = new JLabel("Dijkstra Shortest-Path Inspector");
        ctrlTitle.setFont(Theme.FONT_SECTION);
        ctrlTitle.setForeground(Theme.TEXT_PRIMARY);
        headRow.add(ctrlTitle, BorderLayout.WEST);
        headRow.add(new Theme.CircleIconButton(Theme.IconType.MAP_PIN, 28, Theme.BG_SURFACE_PURE, Theme.BG_SURFACE_ALT, Theme.CHARCOAL), BorderLayout.EAST);
        gc.gridy = 0;
        ctrlTop.add(headRow, gc);

        PharmacyRouteGraph.LocationNode[] allLocs = engine.getRouteGraph().getAllLocations();
        cmbRouteStart = Theme.createComboBox(allLocs);
        cmbRouteTarget = Theme.createComboBox(allLocs);
        if (allLocs.length > 5) {
            cmbRouteStart.setSelectedIndex(0);  // SmartPharmacy HQ
            cmbRouteTarget.setSelectedIndex(5); // General Hospital
        }
        cmbRouteStart.addActionListener(e -> refreshRouteMap());
        cmbRouteTarget.addActionListener(e -> refreshRouteMap());

        JPanel comboGrid = new JPanel(new GridLayout(1, 2, 8, 0));
        comboGrid.setOpaque(false);
        JPanel pStart = new JPanel(new BorderLayout(0, 2));
        pStart.setOpaque(false);
        JLabel lStart = new JLabel("Start Location");
        lStart.setFont(Theme.FONT_SMALL_BOLD);
        lStart.setForeground(Theme.TEXT_MUTED);
        pStart.add(lStart, BorderLayout.NORTH);
        pStart.add(cmbRouteStart, BorderLayout.CENTER);

        JPanel pTarget = new JPanel(new BorderLayout(0, 2));
        pTarget.setOpaque(false);
        JLabel lTarget = new JLabel("Destination");
        lTarget.setFont(Theme.FONT_SMALL_BOLD);
        lTarget.setForeground(Theme.TEXT_MUTED);
        pTarget.add(lTarget, BorderLayout.NORTH);
        pTarget.add(cmbRouteTarget, BorderLayout.CENTER);

        comboGrid.add(pStart);
        comboGrid.add(pTarget);
        gc.gridy = 1;
        ctrlTop.add(comboGrid, gc);

        // Quick Action Row: Closest Partner Pharmacy + Simulate Traffic Reroute
        JPanel actionRow = new JPanel(new GridLayout(1, 2, 8, 0));
        actionRow.setOpaque(false);

        Theme.ModernButton btnNearest = new Theme.ModernButton("Closest Pharmacy", Theme.CHARCOAL, Theme.CHARCOAL_HOVER);
        btnNearest.setIcon(new Theme.VectorIcon(Theme.IconType.MAP_PIN, 13, Theme.LIME));
        btnNearest.setBorder(new EmptyBorder(7, 10, 7, 10));
        btnNearest.addActionListener(e -> {
            PharmacyRouteGraph.LocationNode src = (PharmacyRouteGraph.LocationNode) cmbRouteStart.getSelectedItem();
            int srcId = src != null ? src.getId() : 0;
            PharmacyRouteGraph.DijkstraResult closest = engine.findClosestPartnerPharmacy(srcId);
            for (int i = 0; i < cmbRouteTarget.getItemCount(); i++) {
                if (cmbRouteTarget.getItemAt(i).getId() == closest.getTargetId()) {
                    cmbRouteTarget.setSelectedIndex(i);
                    break;
                }
            }
            refreshRouteMap();
        });

        btnToggleTraffic = new Theme.ModernButton("Traffic: OFF", Theme.BG_SURFACE_PURE, Theme.BG_SURFACE_ALT, Theme.TEXT_PRIMARY, Theme.BORDER_STRONG);
        btnToggleTraffic.setBorder(new EmptyBorder(7, 10, 7, 10));
        btnToggleTraffic.addActionListener(e -> {
            boolean next = !engine.getRouteGraph().isTrafficCongestionActive();
            engine.getRouteGraph().setTrafficCongestionActive(next);
            if (next) {
                btnToggleTraffic.setText("Traffic: ON (+6km)");
                btnToggleTraffic.setButtonColors(Theme.DANGER_BG, Theme.DANGER_BG_HOVER, Theme.DANGER_BORDER);
            } else {
                btnToggleTraffic.setText("Traffic: OFF");
                btnToggleTraffic.setButtonColors(Theme.BG_SURFACE_PURE, Theme.BG_SURFACE_ALT, Theme.BORDER_STRONG);
            }
            refreshRouteMap();
        });

        actionRow.add(btnNearest);
        actionRow.add(btnToggleTraffic);
        gc.gridy = 2;
        ctrlTop.add(actionRow, gc);

        // Dark Charcoal Optimal Distance & Path Summary Card
        Theme.RoundedPanel summaryBox = new Theme.RoundedPanel(18, Theme.CHARCOAL, false);
        summaryBox.setBorderColor(null);
        summaryBox.setLayout(new BorderLayout(0, 6));
        summaryBox.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel distTop = new JPanel(new BorderLayout());
        distTop.setOpaque(false);
        lblRouteDistVal = new JLabel("0.0 km");
        lblRouteDistVal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblRouteDistVal.setForeground(Theme.LIME);
        lblRouteMeta = new JLabel("~0 min • 0 stops");
        lblRouteMeta.setFont(Theme.FONT_SMALL_BOLD);
        lblRouteMeta.setForeground(new Color(0xD8D8CF));
        distTop.add(lblRouteDistVal, BorderLayout.WEST);
        distTop.add(lblRouteMeta, BorderLayout.EAST);

        routePathChipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        routePathChipsPanel.setOpaque(false);

        summaryBox.add(distTop, BorderLayout.NORTH);
        summaryBox.add(routePathChipsPanel, BorderLayout.CENTER);
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 2, 0);
        ctrlTop.add(summaryBox, gc);

        // Shortest Distance Table (dist[] & prev[] from Dijkstra)
        dijkstraTableModel = new DefaultTableModel(
                new String[]{"Location", "Dist (km)", "Previous"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable dijkstraTable = new JTable(dijkstraTableModel);
        Theme.styleTable(dijkstraTable);
        dijkstraTable.setRowHeight(30);
        TableColumnModel dcm = dijkstraTable.getColumnModel();
        dcm.getColumn(0).setPreferredWidth(145);
        dcm.getColumn(1).setPreferredWidth(76);
        dcm.getColumn(2).setPreferredWidth(135);

        ctrlCard.add(ctrlTop, BorderLayout.NORTH);
        ctrlCard.add(Theme.wrapTable(dijkstraTable), BorderLayout.CENTER);

        root.add(mapCard, BorderLayout.CENTER);
        root.add(ctrlCard, BorderLayout.EAST);

        refreshRouteMap();
        return root;
    }

    private void refreshRouteMap() {
        if (routeMapPanel == null || cmbRouteStart == null || cmbRouteTarget == null) {
            return;
        }
        PharmacyRouteGraph.LocationNode src = (PharmacyRouteGraph.LocationNode) cmbRouteStart.getSelectedItem();
        PharmacyRouteGraph.LocationNode dst = (PharmacyRouteGraph.LocationNode) cmbRouteTarget.getSelectedItem();
        if (src == null || dst == null) {
            return;
        }
        PharmacyRouteGraph.DijkstraResult res = engine.computeShortestDeliveryRoute(src.getId(), dst.getId());
        routeMapPanel.updateData(engine.getRouteGraph(), res);

        if (Double.isInfinite(res.getTotalDistanceKm())) {
            lblRouteDistVal.setText("Unreachable");
            lblRouteMeta.setText("No path");
        } else {
            lblRouteDistVal.setText(String.format("%.1f km", res.getTotalDistanceKm()));
            lblRouteMeta.setText(String.format("~%d min • %d stops • %,d ns",
                    res.getEstimatedMinutes(), res.getPathNodeIds().length, res.getDurationNs()));
        }

        routePathChipsPanel.removeAll();
        String[] names = res.getPathNames();
        for (int i = 0; i < names.length; i++) {
            if (i > 0) {
                JLabel arr = new JLabel("→");
                arr.setFont(Theme.FONT_SMALL_BOLD);
                arr.setForeground(Theme.LIME);
                routePathChipsPanel.add(arr);
            }
            String shortLbl = names[i].replace("SmartPharmacy ", "").replace(" Pharmacy", " Rx");
            Theme.PillBadge chip = new Theme.PillBadge(shortLbl, new Color(0x3A3D3B), Color.WHITE);
            chip.setBorder(new EmptyBorder(2, 8, 2, 8));
            routePathChipsPanel.add(chip);
        }
        routePathChipsPanel.revalidate();
        routePathChipsPanel.repaint();

        dijkstraTableModel.setRowCount(0);
        PharmacyRouteGraph.LocationNode[] locs = engine.getRouteGraph().getAllLocations();
        double[] dists = res.getAllDistances();
        int[] prevs = res.getAllPredecessors();
        for (int i = 0; i < locs.length; i++) {
            String dStr = Double.isInfinite(dists[i]) ? "∞" : String.format("%.1f km", dists[i]);
            String pStr = (prevs[i] >= 0 && prevs[i] < locs.length) ? locs[prevs[i]].getName() : "— (Start)";
            dijkstraTableModel.addRow(new Object[]{locs[i].getName(), dStr, pStr});
        }
    }

    // ==================== VIEW 5: AUDIT HISTORY & BIG-O BENCHMARK ====================
    private JPanel buildTab4AuditBenchmark() {
        JPanel root = new JPanel(new BorderLayout(14, 12));
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(6, 0, 0, 0));

        JPanel chartsTop = new JPanel(new GridBagLayout());
        chartsTop.setOpaque(false);
        chartsTop.setPreferredSize(new Dimension(0, 194));

        Theme.RoundedPanel revChartCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        revChartCard.setLayout(new BorderLayout(0, 4));
        revChartCard.setBorder(new EmptyBorder(12, 16, 10, 16));

        JPanel revHead = new JPanel(new BorderLayout(8, 0));
        revHead.setOpaque(false);
        JLabel revTitle = new JLabel("Sales Revenue Wave");
        revTitle.setFont(Theme.FONT_SECTION);
        revTitle.setForeground(Theme.TEXT_PRIMARY);
        JPanel revPills = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        revPills.setOpaque(false);
        lblSalesCountPill = new Theme.PillBadge("0 Invoices", Theme.BG_SURFACE_PURE, Theme.TEXT_SECONDARY, Theme.BORDER);
        lblRevenuePill = new Theme.PillBadge("$0.00", Theme.LIME, Theme.CHARCOAL);
        revPills.add(lblSalesCountPill);
        revPills.add(lblRevenuePill);
        revHead.add(revTitle, BorderLayout.WEST);
        revHead.add(revPills, BorderLayout.EAST);

        revenueAreaChart = new DashboardCharts.RevenueAreaChart();
        revChartCard.add(revHead, BorderLayout.NORTH);
        revChartCard.add(revenueAreaChart, BorderLayout.CENTER);

        Theme.RoundedPanel speedChartCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        speedChartCard.setLayout(new BorderLayout(0, 4));
        speedChartCard.setBorder(new EmptyBorder(12, 16, 10, 16));

        JPanel speedHead = new JPanel(new BorderLayout(8, 0));
        speedHead.setOpaque(false);
        JLabel speedTitle = new JLabel("11 Custom DSA Speed Comparison (Log Scale)");
        speedTitle.setFont(Theme.FONT_SECTION);
        speedTitle.setForeground(Theme.TEXT_PRIMARY);
        Theme.ModernButton btnRunBench = new Theme.ModernButton("Run Benchmark", Theme.CHARCOAL, Theme.CHARCOAL_HOVER);
        btnRunBench.setIcon(new Theme.VectorIcon(Theme.IconType.PLAY, 12, Theme.LIME));
        btnRunBench.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnRunBench.addActionListener(e -> runAndDisplayBenchmark());
        speedHead.add(speedTitle, BorderLayout.WEST);
        speedHead.add(btnRunBench, BorderLayout.EAST);

        benchmarkSpeedChart = new DashboardCharts.BenchmarkSpeedChart();
        speedChartCard.add(speedHead, BorderLayout.NORTH);
        speedChartCard.add(benchmarkSpeedChart, BorderLayout.CENTER);

        GridBagConstraints cg = new GridBagConstraints();
        cg.fill = GridBagConstraints.BOTH;
        cg.gridy = 0;
        cg.weighty = 1.0;
        cg.gridx = 0;
        cg.weightx = 0.42;
        cg.insets = new Insets(0, 0, 0, 7);
        chartsTop.add(revChartCard, cg);
        cg.gridx = 1;
        cg.weightx = 0.58;
        cg.insets = new Insets(0, 7, 0, 0);
        chartsTop.add(speedChartCard, cg);
        root.add(chartsTop, BorderLayout.NORTH);

        JPanel split = new JPanel(new GridBagLayout());
        split.setOpaque(false);

        Theme.RoundedPanel salesCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        salesCard.setLayout(new BorderLayout(10, 8));
        salesCard.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel salesHeader = new JPanel(new BorderLayout(8, 0));
        salesHeader.setOpaque(false);
        JPanel salesTitleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        salesTitleWrap.setOpaque(false);
        JLabel salesTitle = new JLabel("Sales Audit Ledger (SalesDoublyLinkedList)");
        salesTitle.setFont(Theme.FONT_SECTION);
        salesTitle.setForeground(Theme.TEXT_PRIMARY);
        lblTraversalBadge = new Theme.PillBadge("Tail -> Head", Theme.BG_SURFACE_PURE, Theme.TEXT_PRIMARY, Theme.BORDER);
        salesTitleWrap.add(salesTitle);
        salesTitleWrap.add(lblTraversalBadge);

        Theme.ModernButton btnToggleOrder = Theme.ModernButton.secondary("Flip Order");
        btnToggleOrder.setIcon(new Theme.VectorIcon(Theme.IconType.SWAP, 13, Theme.CHARCOAL));
        btnToggleOrder.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnToggleOrder.addActionListener(e -> {
            newestFirst = !newestFirst;
            lblTraversalBadge.setText(newestFirst ? "Tail -> Head" : "Head -> Tail");
            refreshSalesTable();
        });
        salesHeader.add(salesTitleWrap, BorderLayout.WEST);
        salesHeader.add(btnToggleOrder, BorderLayout.EAST);

        salesTableModel = new DefaultTableModel(
                new String[]{"Invoice", "Patient", "Drugs Dispensed", "Total", "Timestamp"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable salesTable = new JTable(salesTableModel);
        Theme.styleTable(salesTable);
        salesTable.setRowHeight(34);
        TableColumnModel scm = salesTable.getColumnModel();
        scm.getColumn(0).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.MONO_ID));
        scm.getColumn(3).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.PRICE_BOLD));
        scm.getColumn(0).setPreferredWidth(92);
        scm.getColumn(1).setPreferredWidth(115);
        scm.getColumn(2).setPreferredWidth(180);
        scm.getColumn(3).setPreferredWidth(76);
        scm.getColumn(4).setPreferredWidth(115);

        salesCard.add(salesHeader, BorderLayout.NORTH);
        salesCard.add(Theme.wrapTable(salesTable), BorderLayout.CENTER);

        Theme.RoundedPanel benchCard = new Theme.RoundedPanel(24, Theme.BG_SURFACE);
        benchCard.setLayout(new BorderLayout(10, 8));
        benchCard.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel benchHeader = new JPanel(new BorderLayout(8, 0));
        benchHeader.setOpaque(false);
        JLabel benchTitle = new JLabel("Live DSA Big-O Benchmark Table (N = 1,000 Operations)");
        benchTitle.setFont(Theme.FONT_SECTION);
        benchTitle.setForeground(Theme.TEXT_PRIMARY);
        benchHeader.add(benchTitle, BorderLayout.WEST);
        benchHeader.add(new Theme.PillBadge("Zero java.util Collections", Theme.LIME, Theme.CHARCOAL), BorderLayout.EAST);

        benchmarkTableModel = new DefaultTableModel(
                new String[]{"Data Structure", "Benchmark Workload", "Complexity", "Elapsed (ns)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable benchTable = new JTable(benchmarkTableModel);
        Theme.styleTable(benchTable);
        benchTable.setRowHeight(34);
        benchBarRenderer = new Theme.BenchmarkBarCellRenderer();
        TableColumnModel bcm = benchTable.getColumnModel();
        bcm.getColumn(2).setCellRenderer(new Theme.PillTableCellRenderer(Theme.PillTableCellRenderer.Mode.BIG_O));
        bcm.getColumn(3).setCellRenderer(benchBarRenderer);
        bcm.getColumn(0).setPreferredWidth(155);
        bcm.getColumn(1).setPreferredWidth(190);
        bcm.getColumn(2).setPreferredWidth(150);
        bcm.getColumn(3).setPreferredWidth(175);

        benchCard.add(benchHeader, BorderLayout.NORTH);
        benchCard.add(Theme.wrapTable(benchTable), BorderLayout.CENTER);

        GridBagConstraints sg = new GridBagConstraints();
        sg.fill = GridBagConstraints.BOTH;
        sg.gridy = 0;
        sg.weighty = 1.0;
        sg.gridx = 0;
        sg.weightx = 0.46;
        sg.insets = new Insets(0, 0, 0, 7);
        split.add(salesCard, sg);
        sg.gridx = 1;
        sg.weightx = 0.54;
        sg.insets = new Insets(0, 7, 0, 0);
        split.add(benchCard, sg);

        root.add(split, BorderLayout.CENTER);
        runAndDisplayBenchmark();
        return root;
    }

    private void runAndDisplayBenchmark() {
        benchmarkTableModel.setRowCount(0);
        PharmacyEngine.BenchmarkRow[] rows = engine.runLiveBenchmark();
        long maxNs = 1L;
        for (int i = 0; i < rows.length; i++) {
            if (rows[i].getDurationNs() > maxNs) {
                maxNs = rows[i].getDurationNs();
            }
        }
        benchBarRenderer.setMaxDuration(maxNs);
        benchmarkSpeedChart.updateData(rows);
        for (int i = 0; i < rows.length; i++) {
            benchmarkTableModel.addRow(new Object[]{
                rows[i].getStructureName(),
                rows[i].getOperation(),
                rows[i].getBigO(),
                String.format("%,d ns", rows[i].getDurationNs())
            });
        }
    }

    // ==================== SIGNATURE BOTTOM FLOATING TIMELINE DOCK ====================
    /**
     * Exact match to the template's bottom white pill timeline dock with dark charcoal right capsule
     * and acid-lime (#E6FF2A) mini numeric badges! Clicking dock sections navigates views live.
     */
    private class BottomDockBar extends JPanel {
        private int batchesCount;
        private int expiringCount;
        private int queueCount;
        private int salesCount;
        private String activeCardKey = CARD_DASHBOARD;
        private final Rectangle[] hitZones = new Rectangle[6];
        private final String[] zoneCards = {CARD_DASHBOARD, CARD_INVENTORY, CARD_PATIENTS, CARD_POS, CARD_ROUTE, CARD_AUDIT};

        public BottomDockBar() {
            setOpaque(false);
            setPreferredSize(new Dimension(0, 48));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    for (int i = 0; i < hitZones.length; i++) {
                        if (hitZones[i] != null && hitZones[i].contains(e.getPoint())) {
                            switchView(zoneCards[i]);
                            return;
                        }
                    }
                }
            });
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    boolean over = false;
                    for (int i = 0; i < hitZones.length; i++) {
                        if (hitZones[i] != null && hitZones[i].contains(e.getPoint())) {
                            over = true;
                            break;
                        }
                    }
                    setCursor(Cursor.getPredefinedCursor(over ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                }
            });
        }

        public void setActiveCard(String card) {
            this.activeCardKey = card;
            repaint();
        }

        public void updateStats(int batches, int expiring, int queue, int sales) {
            this.batchesCount = batches;
            this.expiringCount = expiring;
            this.queueCount = queue;
            this.salesCount = sales;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = 42;
            int y = 4;

            // Pure white floating pill dock
            g2.setColor(new Color(30, 32, 30, 12));
            g2.fillRoundRect(2, y + 2, w - 4, h, h, h);
            g2.setColor(Theme.BG_SURFACE_PURE);
            g2.fillRoundRect(2, y, w - 4, h, h, h);

            // Far-left circular dark charcoal calendar emblem
            g2.setColor(Theme.CHARCOAL);
            g2.fillOval(5, y + 3, 36, 36);
            new Theme.VectorIcon(Theme.IconType.CALENDAR, 16, Color.WHITE).paintIcon(this, g2, 15, y + 13);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.drawString("PDSA", 50, y + 19);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("2026", 50, y + 31);

            // Left-to-middle subtle timeline markers & icon chips with Acid-Lime badges
            String[] labels = {"FEFO", "Inventory", "Patients", "POS Guard", "Route Map"};
            Theme.IconType[] icons = {Theme.IconType.CLIPBOARD, Theme.IconType.PILL, Theme.IconType.USERS, Theme.IconType.ALERT_STAR, Theme.IconType.MAP_PIN};
            int[] counts = {expiringCount, batchesCount, queueCount, 0, engine.getRouteGraph().getLocationCount()};

            int darkCapW = Math.min(315, Math.max(240, w / 4));
            int darkCapX = w - darkCapW - 6;

            int usableW = darkCapX - 104;
            int step = usableW / 5;
            for (int i = 0; i < 5; i++) {
                int cx = 100 + i * step + 16;
                hitZones[i] = new Rectangle(cx - 16, y + 2, step - 8, h - 4);
                boolean isSel = zoneCards[i].equals(activeCardKey);

                g2.setColor(isSel ? Theme.BG_CANVAS : Theme.BG_SURFACE);
                g2.fillOval(cx - 14, y + 7, 28, 28);
                if (isSel) {
                    g2.setColor(Theme.CHARCOAL);
                    g2.setStroke(new BasicStroke(1.3f));
                    g2.drawOval(cx - 14, y + 7, 28, 28);
                }
                new Theme.VectorIcon(icons[i], 14, Theme.CHARCOAL).paintIcon(this, g2, cx - 7, y + 14);

                if (counts[i] > 0) {
                    String bTxt = String.valueOf(counts[i]);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                    FontMetrics fm = g2.getFontMetrics();
                    int bw = Math.max(15, fm.stringWidth(bTxt) + 6);
                    g2.setColor(Theme.LIME);
                    g2.fillRoundRect(cx + 6, y + 4, bw, 14, 14, 14);
                    g2.setColor(Theme.CHARCOAL);
                    g2.drawString(bTxt, cx + 6 + (bw - fm.stringWidth(bTxt)) / 2, y + 14);
                }

                g2.setFont(isSel ? Theme.FONT_SMALL_BOLD : Theme.FONT_SMALL);
                g2.setColor(isSel ? Theme.TEXT_PRIMARY : Theme.TEXT_MUTED);
                g2.drawString(labels[i], cx + 22, y + 25);
            }

            // Right-side Signature Dark Charcoal Active Capsule (exact replica of template's bottom-right dark dock!)
            hitZones[5] = new Rectangle(darkCapX, y + 3, darkCapW, h - 6);
            g2.setColor(Theme.CHARCOAL);
            g2.fillRoundRect(darkCapX, y + 3, darkCapW, h - 6, h - 6, h - 6);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(Color.WHITE);
            g2.drawString("Audit & Big-O", darkCapX + 18, y + 25);

            // Mini icons inside dark capsule with Acid-Lime count badges (just like "4", "2", "6" in template!)
            int rx1 = darkCapX + darkCapW - 114;
            int rx2 = darkCapX + darkCapW - 72;
            int rx3 = darkCapX + darkCapW - 30;
            drawDarkDockIcon(g2, rx1, y + 21, Theme.IconType.FLASK, "11");
            drawDarkDockIcon(g2, rx2, y + 21, Theme.IconType.DNA, String.valueOf(salesCount));
            drawDarkDockIcon(g2, rx3, y + 21, Theme.IconType.ALERT_STAR, String.valueOf(expiringCount));

            g2.dispose();
        }

        private void drawDarkDockIcon(Graphics2D g2, int cx, int cy, Theme.IconType icon, String badge) {
            g2.setColor(new Color(255, 255, 255, 22));
            g2.fillOval(cx - 12, cy - 12, 24, 24);
            new Theme.VectorIcon(icon, 13, Color.WHITE).paintIcon(this, g2, cx - 6, cy - 6);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
            FontMetrics fm = g2.getFontMetrics();
            int bw = Math.max(14, fm.stringWidth(badge) + 6);
            g2.setColor(Theme.LIME);
            g2.fillRoundRect(cx + 4, cy - 14, bw, 13, 13, 13);
            g2.setColor(Theme.CHARCOAL);
            g2.drawString(badge, cx + 4 + (bw - fm.stringWidth(badge)) / 2, cy - 4);
        }
    }

    // ==================== REFRESH HELPERS ====================
    private void refreshAllViews() {
        int batchCount = engine.getBatchCount();
        int totalUnits = engine.getTotalInventoryUnits();
        int expiringCount = engine.getExpiringSoonCount(14);
        int waitingCount = engine.getWaitingPatientCount();

        lblHeroBatches.setText(String.valueOf(batchCount));
        lblHeroUnits.setText(String.format("%,d", totalUnits));
        lblHeroExpiring.setText(String.valueOf(expiringCount));
        lblHeroQueue.setText(String.valueOf(waitingCount));

        navInventory.setBadge(String.valueOf(batchCount));
        navPatients.setBadge(waitingCount > 0 ? String.valueOf(waitingCount) : null);

        PatientTicket cur = engine.getCurrentPatient();
        if (cur != null) {
            lblProfileSub.setText("Serving Ticket • " + cur.getTicketNumber());
            lblProfileName.setText("<html><b>" + cur.getPatientName() + "</b><br>Active at POS</html>");
        } else {
            lblProfileSub.setText("PDSA Clinical Suite • Java 17");
            lblProfileName.setText("<html><b>Walk-In</b><br>Counter Ready</html>");
        }

        bottomDock.updateStats(batchCount, expiringCount, waitingCount, engine.getSalesCount());

        refreshFefoTable();
        refreshInventoryTable();
        refreshPosCombo();
        refreshPatientsView();
        refreshPosState();
        refreshSalesTable();
    }

    private void refreshFefoTable() {
        fefoTableModel.setRowCount(0);
        MedicineBatch[] snap = engine.getPrioritySnapshot();
        int urgent = 0;
        for (int i = 0; i < snap.length; i++) {
            MedicineBatch b = snap[i];
            int d = b.getDaysUntilExpiry();
            if (d <= 14) {
                urgent++;
            }
            boolean include = "ALL".equals(fefoFilter)
                    || ("CRITICAL".equals(fefoFilter) && d <= 7)
                    || ("SOON".equals(fefoFilter) && d > 7 && d <= 14)
                    || ("SAFE".equals(fefoFilter) && d > 14);
            if (include) {
                fefoTableModel.addRow(new Object[]{
                    b.getBatchId(),
                    b.getDrugName(),
                    b.getActiveIngredient(),
                    b.getRackLocation(),
                    b.getStockQty(),
                    d,
                    String.format("%.2f", b.getRiskScore())
                });
            }
        }
        fefoTimelineCanvas.updateData(snap, urgent);
    }

    private void refreshInventoryTable() {
        inventoryTableModel.setRowCount(0);
        String prefix = txtPrefixSearch != null ? txtPrefixSearch.getText().trim() : "";
        MedicineBatch[] batches = prefix.isEmpty()
                ? engine.getSortedBatches((MergeSorter.SortBy) cmbSortBy.getSelectedItem())
                : MergeSorter.sort(engine.searchByPrefix(prefix), (MergeSorter.SortBy) cmbSortBy.getSelectedItem());

        double totalVal = 0.0;
        for (int i = 0; i < batches.length; i++) {
            MedicineBatch b = batches[i];
            totalVal += b.getUnitPrice() * b.getStockQty();
            inventoryTableModel.addRow(new Object[]{
                b.getBatchId(),
                b.getDrugName(),
                b.getActiveIngredient(),
                b.getRackLocation(),
                String.format("%.2f", b.getUnitPrice()),
                b.getStockQty(),
                b.getDaysUntilExpiry(),
                String.format("%.2f", b.getRiskScore())
            });
        }
        if (lblMatchCount != null) {
            lblMatchCount.setText("Showing " + batches.length + " of " + engine.getBatchCount());
        }
        if (rackStockChart != null) {
            rackStockChart.updateData(batches);
        }
        if (lblInventoryValue != null) {
            lblInventoryValue.setText(String.format("$%,.2f", totalVal));
        }
    }

    private void refreshPosCombo() {
        cmbPosMedicine.removeAllItems();
        if (cmbPatientMed != null) {
            cmbPatientMed.removeAllItems();
        }
        MedicineBatch[] all = engine.getSortedBatches(MergeSorter.SortBy.NAME);
        for (int i = 0; i < all.length; i++) {
            if (all[i].getStockQty() > 0) {
                cmbPosMedicine.addItem(all[i]);
                if (cmbPatientMed != null) {
                    cmbPatientMed.addItem(all[i]);
                }
            }
        }
    }

    private void refreshPatientsView() {
        if (patientsTableModel == null) {
            return;
        }
        PatientTicket[] waiting = engine.getWaitingPatients();
        circularQueueDiagram.updateData(waiting);
        patientsTableModel.setRowCount(0);
        for (int i = 0; i < waiting.length; i++) {
            PatientTicket t = waiting[i];
            String[] req = t.getRequestedBatchIds();
            StringBuilder medList = new StringBuilder();
            if (req.length == 0) {
                medList.append("Walk-in Consultation");
            } else {
                for (int j = 0; j < req.length; j++) {
                    if (j > 0) {
                        medList.append(", ");
                    }
                    MedicineBatch b = engine.lookupByBatchId(req[j]);
                    medList.append(b != null ? b.getDrugName() : req[j]);
                }
            }
            patientsTableModel.addRow(new Object[]{
                "#" + (i + 1),
                t.getTicketNumber(),
                t.getPatientName(),
                medList.toString(),
                i == 0 ? "Next Up" : "Waiting"
            });
        }
    }

    private void refreshPosState() {
        PatientTicket current = engine.getCurrentPatient();
        if (current != null) {
            lblCurrentTicketBadge.setText(current.getTicketNumber());
            lblCurrentTicketBadge.setBadgeColors(Theme.CHARCOAL, Theme.LIME, null);
            lblCurrentPatient.setText(current.getPatientName());
            lblCartSummaryPatient.setText(current.getTicketNumber() + " • " + current.getPatientName());
        } else {
            lblCurrentTicketBadge.setText("WALK-IN");
            lblCurrentTicketBadge.setBadgeColors(Theme.LIME, Theme.CHARCOAL, null);
            lblCurrentPatient.setText("Walk-In Counter");
            lblCartSummaryPatient.setText("Walk-In Patient");
        }

        waitingChipsPanel.removeAll();
        PatientTicket[] waiting = engine.getWaitingPatients();
        int maxVisible = Math.min(waiting.length, 3);
        for (int i = 0; i < maxVisible; i++) {
            String fullName = waiting[i].getPatientName();
            int sp = fullName.indexOf(' ');
            String shortName = sp > 0 ? fullName.substring(0, sp) : fullName;
            Theme.PillBadge chip = new Theme.PillBadge(
                    waiting[i].getTicketNumber() + " " + shortName,
                    i == 0 ? Theme.BG_SURFACE_PURE : Theme.BG_SURFACE_ALT,
                    Theme.TEXT_PRIMARY,
                    Theme.BORDER);
            chip.setBorder(new EmptyBorder(3, 8, 3, 8));
            waitingChipsPanel.add(chip);
        }
        if (waiting.length > maxVisible) {
            Theme.PillBadge more = new Theme.PillBadge("+" + (waiting.length - maxVisible),
                    Theme.BG_SURFACE_ALT, Theme.TEXT_MUTED, Theme.BORDER);
            more.setBorder(new EmptyBorder(3, 7, 3, 7));
            waitingChipsPanel.add(more);
        }
        waitingChipsPanel.revalidate();
        waitingChipsPanel.repaint();

        cartTableModel.setRowCount(0);
        PharmacyEngine.CartItem[] items = engine.getCartItems();
        int totalUnits = 0;
        for (int i = 0; i < items.length; i++) {
            MedicineBatch b = items[i].getBatch();
            totalUnits += items[i].getQuantity();
            cartTableModel.addRow(new Object[]{
                b.getBatchId(),
                b.getDrugName(),
                b.getActiveIngredient(),
                String.format("%.2f", b.getUnitPrice()),
                items[i].getQuantity(),
                String.format("%.2f", items[i].getLineTotal())
            });
        }

        lblCartItemCount.setText(items.length + " lines (" + totalUnits + " units)");
        lblCartTotal.setText(String.format("$%.2f", engine.getCartTotal()));
        btnUndo.setEnabled(engine.canUndo());
        btnRedo.setEnabled(engine.canRedo());

        // Real-time DrugInteractionGraph BFS Shortest Path & Conflict Check
        InteractionEdge[] edges = engine.getCartInteractions();
        boolean severe = engine.hasSevereCartInteraction();
        String[] shortestPath = engine.getCartShortestInteractionPath();
        interactionGraphDiagram.updateData(items, edges, shortestPath);

        String pathLine = "";
        if (shortestPath.length >= 2) {
            int hops = shortestPath.length - 1;
            StringBuilder pb = new StringBuilder();
            for (int i = 0; i < shortestPath.length; i++) {
                if (i > 0) {
                    pb.append(" &rarr; ");
                }
                pb.append(shortestPath[i]);
            }
            pb.append(" (").append(hops).append(hops == 1 ? " hop)" : " hops)");
            pathLine = pb.toString();
        }

        if (edges.length == 0) {
            interactionCard.setFillColor(Theme.SUCCESS_BG);
            interactionCard.setBorderColor(Theme.SUCCESS_BORDER);
            lblInteractionIcon.setIcon(new Theme.VectorIcon(Theme.IconType.SHIELD_OK, 19, Theme.SUCCESS));
            lblInteractionHeader.setForeground(Theme.SUCCESS);
            lblInteractionHeader.setText("Interaction Guard — SAFE");
            if (!pathLine.isEmpty()) {
                lblInteractionDetail.setText("<html><body style='width:274px'>No direct conflict.<br><b>Shortest Graph Path (BFS):</b> " + pathLine + "</body></html>");
            } else {
                lblInteractionDetail.setText("<html><body style='width:274px'>No clinical drug interactions detected (BFS shortest-path verified).</body></html>");
            }
        } else if (severe) {
            interactionCard.setFillColor(Theme.DANGER_BG);
            interactionCard.setBorderColor(Theme.DANGER_BORDER);
            lblInteractionIcon.setIcon(new Theme.VectorIcon(Theme.IconType.SHIELD_DANGER, 19, Theme.DANGER));
            lblInteractionHeader.setForeground(Theme.DANGER);
            lblInteractionHeader.setText("CHECKOUT BLOCKED — SEVERE");
            String directPath = edges[0].getDrugA() + " &rarr; " + edges[0].getDrugB() + " (1 hop)";
            lblInteractionDetail.setText("<html><body style='width:274px'><b>Shortest Interaction Path (BFS):</b> " + directPath + "<br>" + edges[0].getWarningMessage() + "</body></html>");
        } else {
            interactionCard.setFillColor(Theme.WARNING_BG);
            interactionCard.setBorderColor(Theme.WARNING_BORDER);
            lblInteractionIcon.setIcon(new Theme.VectorIcon(Theme.IconType.SHIELD_WARN, 19, Theme.WARNING));
            lblInteractionHeader.setForeground(Theme.WARNING);
            lblInteractionHeader.setText("CLINICAL CAUTION — " + edges[0].getSeverity());
            String directPath = edges[0].getDrugA() + " &rarr; " + edges[0].getDrugB() + " (1 hop)";
            lblInteractionDetail.setText("<html><body style='width:274px'><b>Shortest Interaction Path (BFS):</b> " + directPath + "<br>" + edges[0].getWarningMessage() + "</body></html>");
        }

        btnCheckout.setEnabled(items.length > 0 && !severe);

        dosageChipsPanel.removeAll();
        String[] seq = engine.getCartDosageSequence();
        if (seq.length == 0) {
            JLabel emptySeq = new JLabel("Add medicines to cart to compute administration order.");
            emptySeq.setFont(Theme.FONT_SMALL);
            emptySeq.setForeground(Theme.TEXT_MUTED);
            dosageChipsPanel.add(emptySeq);
        } else {
            for (int i = 0; i < seq.length; i++) {
                if (i > 0) {
                    JLabel arrow = new JLabel("→");
                    arrow.setFont(Theme.FONT_BODY_BOLD);
                    arrow.setForeground(Theme.TEXT_MUTED);
                    dosageChipsPanel.add(arrow);
                }
                dosageChipsPanel.add(new Theme.PillBadge((i + 1) + ". " + seq[i], Theme.CAPSULE_GRAY, Color.WHITE));
            }
        }
        dosageChipsPanel.revalidate();
        dosageChipsPanel.repaint();
    }

    private void refreshSalesTable() {
        salesTableModel.setRowCount(0);
        SaleRecord[] records = engine.getSalesHistory(newestFirst);
        double totalRev = 0.0;
        for (int i = 0; i < records.length; i++) {
            SaleRecord r = records[i];
            totalRev += r.getTotalAmount();
            salesTableModel.addRow(new Object[]{
                r.getInvoiceId(),
                r.getPatientName(),
                r.getDrugsSummary(),
                String.format("%.2f", r.getTotalAmount()),
                r.getTimestamp()
            });
        }
        if (lblSalesCountPill != null) {
            lblSalesCountPill.setText(records.length + " Invoices");
            lblRevenuePill.setText(String.format("$%.2f Total", totalRev));
        }
        if (revenueAreaChart != null) {
            revenueAreaChart.updateData(engine.getSalesHistory(false));
        }
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            MainDashboard frame = new MainDashboard();
            frame.setVisible(true);
        });
    }
}
