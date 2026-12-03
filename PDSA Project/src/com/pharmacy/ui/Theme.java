package com.pharmacy.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Organic Warm-Stone Clinical Editorial design system faithfully matched to the uploaded template.
 * Palette: Charcoal Shell (#5A5B56), Warm Limestone Canvas (#E4E4DC), Soft Alabaster Cards (#F2F2EC),
 * Acid Neon Lime (#E6FF2A), Deep Matte Charcoal (#252726), Warm Capsule Gray (#8D8F89).
 */
public final class Theme {

    // ---- Core Template Shell & Surfaces ----
    public static final Color SHELL_DARK = new Color(0x5A5B56);
    public static final Color SHELL_DARKER = new Color(0x4A4B47);
    public static final Color BG_CANVAS = new Color(0xE4E4DC);
    public static final Color BG_SURFACE = new Color(0xF3F3EE);
    public static final Color BG_SURFACE_PURE = new Color(0xFFFFFF);
    public static final Color BG_SURFACE_ALT = new Color(0xECECE5);
    public static final Color BG_SUBTLE = new Color(0xDDDDD4);
    public static final Color TABLE_ROW_ALT = new Color(0xEEEEE8);
    public static final Color BORDER = new Color(0xD8D8CF);
    public static final Color BORDER_STRONG = new Color(0xC6C6BC);

    // ---- Iconic Template Accents ----
    public static final Color LIME = new Color(0xE6FF2A);
    public static final Color LIME_SOFT = new Color(0xF2FF8A);
    public static final Color LIME_DARK = new Color(0x708000);
    public static final Color CHARCOAL = new Color(0x252726);
    public static final Color CHARCOAL_HOVER = new Color(0x373A38);
    public static final Color CAPSULE_GRAY = new Color(0x8D8F89);
    public static final Color CAPSULE_GRAY_HOVER = new Color(0x7B7D77);
    public static final Color NAV_PILL_INACTIVE = new Color(0xE9E9E3);
    public static final Color NAV_PILL_HOVER = new Color(0xF6F6F2);

    // ---- Timeline Rainbow Gradient Stops ----
    public static final Color GRAD_CORAL = new Color(0xF28B7A);
    public static final Color GRAD_PEACH = new Color(0xF4B776);
    public static final Color GRAD_LIME = new Color(0xDCEB34);
    public static final Color GRAD_MINT = new Color(0x6ED4A6);

    // ---- Semantic Clinical Accents (Harmonized with Warm Stone) ----
    public static final Color PRIMARY = CHARCOAL;
    public static final Color PRIMARY_HOVER = CHARCOAL_HOVER;
    public static final Color PRIMARY_LIGHT = LIME;
    public static final Color PRIMARY_SOFT = new Color(0xD6D6CC);
    public static final Color PRIMARY_TINT = new Color(0xE9E9E1);

    public static final Color SUCCESS = new Color(0x1D8A56);
    public static final Color SUCCESS_BG = new Color(0xE6F5EC);
    public static final Color SUCCESS_BORDER = new Color(0xB8E2C8);

    public static final Color WARNING = new Color(0xC27803);
    public static final Color WARNING_BG = new Color(0xFDF4DC);
    public static final Color WARNING_BORDER = new Color(0xF2D794);

    public static final Color DANGER = new Color(0xD64545);
    public static final Color DANGER_HOVER = new Color(0xB93232);
    public static final Color DANGER_BG = new Color(0xFCE8E6);
    public static final Color DANGER_BG_HOVER = new Color(0xF8D5D2);
    public static final Color DANGER_BORDER = new Color(0xF2B8B3);

    public static final Color INFO = new Color(0x3B6E8C);
    public static final Color INFO_BG = new Color(0xE7F0F5);
    public static final Color INFO_BORDER = new Color(0xC4DAE6);

    public static final Color VIOLET = new Color(0x6B5CA5);
    public static final Color VIOLET_SOFT = new Color(0xEEEBF7);
    public static final Color VIOLET_BORDER = new Color(0xD3CBEB);

    // ---- Typography Colors ----
    public static final Color TEXT_PRIMARY = new Color(0x1E201E);
    public static final Color TEXT_SECONDARY = new Color(0x4E504B);
    public static final Color TEXT_MUTED = new Color(0x7B7D76);

    // ---- Typography Hierarchy (Clean Airy Editorial Scale) ----
    public static final Font FONT_HERO_TITLE = new Font("Segoe UI", Font.PLAIN, 26);
    public static final Font FONT_VITAL_VAL = new Font("Segoe UI", Font.PLAIN, 22);
    public static final Font FONT_VITAL_UNIT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_KPI = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_MONO_BOLD = new Font("Consolas", Font.BOLD, 12);

    private Theme() {
    }

    // ==================== VECTOR ICONS (THIN EDITORIAL LINE STYLE) ====================
    public enum IconType {
        CROSS,
        SEARCH,
        CLIPBOARD,
        PILL,
        FLASK,
        ALERT_STAR,
        DNA,
        SLIDERS,
        SCALE,
        PLUS,
        CLOSE,
        CALENDAR,
        USERS,
        SHIELD_OK,
        SHIELD_WARN,
        SHIELD_DANGER,
        UNDO,
        REDO,
        SWAP,
        PLAY,
        TRASH,
        CHECK,
        MAP_PIN
    }

    public static class VectorIcon implements Icon {
        private final IconType type;
        private final int size;
        private Color color;

        public VectorIcon(IconType type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        public void setColor(Color color) {
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.setColor(color);
            float stroke = Math.max(1.3f, size / 12.0f);
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int s = size;
            int m = s / 2;

            switch (type) {
                case CROSS: {
                    int w = Math.max(3, s / 4);
                    g2.fillRoundRect(m - w / 2, 2, w, s - 4, 2, 2);
                    g2.fillRoundRect(2, m - w / 2, s - 4, w, 2, 2);
                    break;
                }
                case SEARCH: {
                    int r = s - 7;
                    g2.drawOval(2, 2, r, r);
                    g2.drawLine(2 + r - 1, 2 + r - 1, s - 2, s - 2);
                    break;
                }
                case CLIPBOARD: {
                    g2.drawRoundRect(4, 4, s - 8, s - 6, 3, 3);
                    g2.drawRoundRect(m - 3, 2, 6, 3, 2, 2);
                    g2.drawLine(7, 9, s - 7, 9);
                    g2.drawLine(7, 13, s - 8, 13);
                    break;
                }
                case PILL: {
                    Graphics2D gp = (Graphics2D) g2.create();
                    gp.rotate(Math.toRadians(-45), m, m);
                    int pw = s - 5;
                    int ph = Math.max(6, s / 2 - 2);
                    int px = m - pw / 2;
                    int py = m - ph / 2;
                    gp.drawRoundRect(px, py, pw, ph, ph, ph);
                    gp.drawLine(m, py, m, py + ph);
                    gp.dispose();
                    break;
                }
                case FLASK: {
                    g2.drawLine(m - 3, 2, m + 3, 2);
                    g2.drawLine(m - 2, 2, m - 2, 7);
                    g2.drawLine(m + 2, 2, m + 2, 7);
                    g2.drawLine(m - 2, 7, 3, s - 3);
                    g2.drawLine(m + 2, 7, s - 3, s - 3);
                    g2.drawLine(3, s - 3, s - 3, s - 3);
                    g2.drawLine(5, s - 6, s - 5, s - 6);
                    break;
                }
                case ALERT_STAR: {
                    g2.drawOval(5, 5, s - 10, s - 10);
                    g2.drawLine(m, 2, m, 5);
                    g2.drawLine(m, s - 5, m, s - 2);
                    g2.drawLine(2, m, 5, m);
                    g2.drawLine(s - 5, m, s - 2, m);
                    g2.drawLine(4, 4, 6, 6);
                    g2.drawLine(s - 4, s - 4, s - 6, s - 6);
                    break;
                }
                case DNA: {
                    g2.drawArc(3, 2, s - 6, m, -90, 180);
                    g2.drawArc(3, m - 1, s - 6, m, 90, 180);
                    g2.drawLine(5, 5, s - 5, 5);
                    g2.drawLine(5, s - 5, s - 5, s - 5);
                    break;
                }
                case SLIDERS: {
                    g2.drawLine(4, 3, 4, s - 3);
                    g2.drawLine(m, 3, m, s - 3);
                    g2.drawLine(s - 4, 3, s - 4, s - 3);
                    g2.fillOval(2, 6, 4, 4);
                    g2.fillOval(m - 2, s - 9, 4, 4);
                    g2.fillOval(s - 6, 8, 4, 4);
                    break;
                }
                case SCALE: {
                    g2.drawLine(m, 3, m, s - 3);
                    g2.drawLine(m - 4, s - 3, m + 4, s - 3);
                    g2.drawLine(4, 6, s - 4, 6);
                    g2.drawArc(2, 9, 5, 4, 180, 180);
                    g2.drawArc(s - 7, 9, 5, 4, 180, 180);
                    g2.drawLine(4, 6, 4, 11);
                    g2.drawLine(s - 4, 6, s - 4, 11);
                    break;
                }
                case PLUS: {
                    g2.drawLine(m, 3, m, s - 3);
                    g2.drawLine(3, m, s - 3, m);
                    break;
                }
                case CLOSE: {
                    g2.drawLine(4, 4, s - 4, s - 4);
                    g2.drawLine(s - 4, 4, 4, s - 4);
                    break;
                }
                case CALENDAR: {
                    g2.drawRoundRect(3, 4, s - 6, s - 7, 3, 3);
                    g2.drawLine(3, 8, s - 3, 8);
                    g2.drawLine(6, 2, 6, 5);
                    g2.drawLine(s - 6, 2, s - 6, 5);
                    break;
                }
                case USERS: {
                    g2.drawOval(m - 3, 3, 6, 6);
                    g2.drawArc(3, 11, s - 6, s - 8, 0, 180);
                    break;
                }
                case SHIELD_OK:
                case SHIELD_WARN:
                case SHIELD_DANGER: {
                    Polygon p = new Polygon(
                            new int[]{m, s - 3, s - 4, m, 4, 3},
                            new int[]{2, 5, s - 7, s - 2, s - 7, 5}, 6);
                    g2.drawPolygon(p);
                    if (type == IconType.SHIELD_OK) {
                        g2.drawLine(m - 3, m, m - 1, m + 3);
                        g2.drawLine(m - 1, m + 3, m + 4, m - 3);
                    } else if (type == IconType.SHIELD_WARN) {
                        g2.drawLine(m, 6, m, m + 1);
                        g2.fillOval(m - 1, m + 3, 2, 2);
                    } else {
                        g2.drawLine(m - 3, m - 3, m + 3, m + 3);
                        g2.drawLine(m + 3, m - 3, m - 3, m + 3);
                    }
                    break;
                }
                case UNDO: {
                    g2.drawArc(4, 5, s - 7, s - 8, -40, 210);
                    g2.drawLine(4, 5, 4, 10);
                    g2.drawLine(4, 9, 9, 9);
                    break;
                }
                case REDO: {
                    g2.drawArc(3, 5, s - 7, s - 8, 10, 210);
                    g2.drawLine(s - 4, 5, s - 4, 10);
                    g2.drawLine(s - 4, 9, s - 9, 9);
                    break;
                }
                case SWAP: {
                    g2.drawLine(3, m - 3, s - 3, m - 3);
                    g2.drawLine(s - 6, m - 6, s - 3, m - 3);
                    g2.drawLine(s - 6, m, s - 3, m - 3);
                    g2.drawLine(3, m + 3, s - 3, m + 3);
                    g2.drawLine(6, m, 3, m + 3);
                    g2.drawLine(6, m + 6, 3, m + 3);
                    break;
                }
                case PLAY: {
                    Polygon tri = new Polygon(new int[]{5, s - 3, 5}, new int[]{3, m, s - 3}, 3);
                    g2.fillPolygon(tri);
                    break;
                }
                case TRASH: {
                    g2.drawLine(3, 5, s - 3, 5);
                    g2.drawLine(m - 2, 3, m + 2, 3);
                    g2.drawRoundRect(5, 5, s - 10, s - 8, 2, 2);
                    break;
                }
                case CHECK: {
                    g2.drawLine(3, m, m - 1, s - 4);
                    g2.drawLine(m - 1, s - 4, s - 3, 4);
                    break;
                }
                case MAP_PIN: {
                    int r = s - 8;
                    g2.drawOval(m - r / 2, 2, r, r);
                    g2.fillOval(m - 2, 2 + r / 2 - 2, 4, 4);
                    g2.drawLine(m - r / 2 + 1, 2 + r - 1, m, s - 2);
                    g2.drawLine(m + r / 2 - 1, 2 + r - 1, m, s - 2);
                    break;
                }
                default:
                    break;
            }
            g2.dispose();
        }
    }

    // ==================== SOFT ORGANIC ROUNDED CARD ====================
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color fillColor;
        private Color borderColor;
        private boolean elevated;

        public RoundedPanel(int radius, Color fillColor) {
            this(radius, fillColor, true);
        }

        public RoundedPanel(int radius, Color fillColor, boolean elevated) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = BORDER;
            this.elevated = elevated;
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

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int pad = elevated ? 2 : 0;
            int w = getWidth() - pad * 2 - 1;
            int h = getHeight() - pad * 2 - 1;

            if (elevated) {
                g2.setColor(new Color(30, 32, 30, 8));
                g2.fillRoundRect(pad, pad + 3, w, h, radius, radius);
                g2.setColor(new Color(30, 32, 30, 12));
                g2.fillRoundRect(pad, pad + 1, w, h, radius, radius);
            }

            RoundRectangle2D shape = new RoundRectangle2D.Float(pad, pad, w, h, radius, radius);
            g2.setColor(fillColor);
            g2.fill(shape);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================== TOP PILL NAVIGATION BUTTON (TEMPLATE HEADER) ====================
    public static class TopNavPill extends JButton {
        private final VectorIcon iconRef;
        private boolean active;
        private boolean hovered;
        private String badgeText;

        public TopNavPill(String title, IconType iconType) {
            super(title);
            this.iconRef = new VectorIcon(iconType, 16, TEXT_PRIMARY);
            setIcon(iconRef);
            setIconTextGap(8);
            setFont(FONT_BODY);
            setForeground(TEXT_PRIMARY);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));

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
        }

        public void setActive(boolean active) {
            this.active = active;
            setFont(active ? FONT_BODY_BOLD : FONT_BODY);
            repaint();
        }

        public void setBadge(String text) {
            this.badgeText = text;
            setBorder(new EmptyBorder(9, 16, 9, (text != null && !text.isEmpty()) ? 30 : 16));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int arc = h;

            if (active) {
                g2.setColor(BG_SURFACE_PURE);
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            } else if (hovered) {
                g2.setColor(NAV_PILL_HOVER);
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            } else {
                g2.setColor(NAV_PILL_INACTIVE);
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            }
            g2.dispose();

            super.paintComponent(g);

            if (badgeText != null && !badgeText.isEmpty()) {
                Graphics2D gb = (Graphics2D) g.create();
                gb.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                gb.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics fm = gb.getFontMetrics();
                int tw = fm.stringWidth(badgeText);
                int d = Math.max(18, tw + 8);
                int bx = w - d - 8;
                int by = (h - d) / 2;
                gb.setColor(LIME);
                gb.fillRoundRect(bx, by, d, d, d, d);
                gb.setColor(CHARCOAL);
                gb.drawString(badgeText, bx + (d - tw) / 2, by + ((d - fm.getHeight()) / 2) + fm.getAscent());
                gb.dispose();
            }
        }
    }

    // ==================== FILTER CHIP PILL (UNDER VITALS STRIP) ====================
    public static class FilterChip extends JButton {
        private boolean selected;
        private boolean hovered;

        public FilterChip(String text) {
            super(text);
            setFont(FONT_SMALL_BOLD);
            setForeground(TEXT_SECONDARY);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(7, 15, 7, 15));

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
        }

        public void setSelectedChip(boolean selected) {
            this.selected = selected;
            setForeground(selected ? TEXT_PRIMARY : TEXT_MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = getHeight();
            if (selected) {
                g2.setColor(BG_SURFACE_PURE);
            } else if (hovered) {
                g2.setColor(BG_SURFACE);
            } else {
                g2.setColor(BG_SURFACE_ALT);
            }
            g2.fillRoundRect(0, 0, getWidth() - 1, h - 1, h, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================== CIRCULAR ICON BUTTON (WHITE / CHARCOAL / LIME) ====================
    public static class CircleIconButton extends JButton {
        private Color fillColor;
        private Color hoverColor;
        private boolean hovered;

        public CircleIconButton(IconType iconType, int diameter, Color fillColor, Color hoverColor, Color iconColor) {
            super();
            this.fillColor = fillColor;
            this.hoverColor = hoverColor;
            setIcon(new VectorIcon(iconType, Math.max(14, diameter / 2 - 2), iconColor));
            setPreferredSize(new Dimension(diameter, diameter));
            setMinimumSize(new Dimension(diameter, diameter));
            setMaximumSize(new Dimension(diameter, diameter));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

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
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? hoverColor : fillColor);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================== PILL BADGE ====================
    public static class PillBadge extends JLabel {
        private Color bgColor;
        private Color borderColor;

        public PillBadge(String text, Color bgColor, Color fgColor) {
            this(text, bgColor, fgColor, null);
        }

        public PillBadge(String text, Color bgColor, Color fgColor, Color borderColor) {
            super(text);
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setForeground(fgColor);
            setFont(FONT_SMALL_BOLD);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(4, 11, 4, 11));
        }

        public void setBadgeColors(Color bg, Color fg, Color border) {
            this.bgColor = bg;
            this.borderColor = border;
            setForeground(fg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = getHeight();
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================== MODERN PILL BUTTON ====================
    public static class ModernButton extends JButton {
        private Color baseColor;
        private Color hoverColor;
        private Color borderColor;
        private final Color enabledTextColor;
        private boolean hovered;
        private boolean pressed;

        public ModernButton(String text, Color baseColor, Color hoverColor) {
            this(text, baseColor, hoverColor, Color.WHITE, null);
        }

        public ModernButton(String text, Color baseColor, Color hoverColor, Color textColor, Color borderColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.enabledTextColor = textColor;
            this.borderColor = borderColor;
            setFont(FONT_BODY_BOLD);
            setForeground(textColor);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setIconTextGap(8);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 18, 8, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        public static ModernButton secondary(String text) {
            return new ModernButton(text, BG_SURFACE_PURE, BG_SURFACE_ALT, TEXT_PRIMARY, BORDER_STRONG);
        }

        public void setButtonColors(Color base, Color hover, Color border) {
            this.baseColor = base;
            this.hoverColor = hover;
            this.borderColor = border;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill;
            if (!isEnabled()) {
                fill = BG_SUBTLE;
                setForeground(TEXT_MUTED);
            } else {
                setForeground(enabledTextColor);
                if (pressed) {
                    fill = hoverColor.darker();
                } else if (hovered) {
                    fill = hoverColor;
                } else {
                    fill = baseColor;
                }
            }

            int arc = getHeight();
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);

            if (borderColor != null && isEnabled()) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================== MODERN TEXT FIELD (ORGANIC SOFT PILL) ====================
    public static class ModernTextField extends JTextField {
        private String placeholder;
        private boolean focused;

        public ModernTextField(int columns, String placeholder) {
            super(columns);
            this.placeholder = placeholder;
            setOpaque(false);
            setBackground(BG_SURFACE_PURE);
            setForeground(TEXT_PRIMARY);
            setCaretColor(CHARCOAL);
            setFont(FONT_BODY);
            setBorder(new EmptyBorder(6, 12, 6, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = Math.min(20, getHeight() - 2);
            g2.setColor(isEnabled() ? BG_SURFACE_PURE : BG_SUBTLE);
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);

            if (focused) {
                g2.setColor(CHARCOAL);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
            } else {
                g2.setColor(BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
            }
            g2.dispose();

            super.paintComponent(g);

            if (placeholder != null && !placeholder.isEmpty() && getText().isEmpty()) {
                Graphics2D gp = (Graphics2D) g.create();
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setColor(TEXT_MUTED);
                gp.setFont(getFont());
                Insets ins = getInsets();
                FontMetrics fm = gp.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gp.drawString(placeholder, ins.left + 1, y);
                gp.dispose();
            }
        }
    }

    public static ModernTextField createTextField(int columns, String placeholder) {
        return new ModernTextField(columns, placeholder);
    }

    // ==================== MODERN COMBOBOX ====================
    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        box.setBackground(BG_SURFACE_PURE);
        box.setForeground(TEXT_PRIMARY);
        box.setFont(FONT_BODY);
        box.setFocusable(false);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(2, 8, 2, 4)
        ));
        box.setUI(new BasicComboBoxUI() {
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(BG_SURFACE_PURE);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(BG_SURFACE_PURE);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.setColor(TEXT_MUTED);
                        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setContentAreaFilled(false);
                arrow.setPreferredSize(new Dimension(24, 24));
                return arrow;
            }
        });
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                lbl.setFont(FONT_BODY);
                if (isSelected) {
                    lbl.setBackground(BG_CANVAS);
                    lbl.setForeground(TEXT_PRIMARY);
                } else {
                    lbl.setBackground(BG_SURFACE_PURE);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                return lbl;
            }
        });
        return box;
    }

    // ==================== WARM EDITORIAL TABLE STYLING ====================
    public static void styleTable(JTable table) {
        table.setBackground(BG_SURFACE_PURE);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY);
        table.setRowHeight(38);
        table.setGridColor(new Color(0xEAEAE2));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(0xF5F8D8));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_SURFACE);
        header.setForeground(TEXT_MUTED);
        header.setFont(FONT_SMALL_BOLD);
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setText(value != null ? value.toString().toUpperCase() : "");
                lbl.setBackground(BG_SURFACE);
                lbl.setForeground(TEXT_MUTED);
                lbl.setFont(FONT_SMALL_BOLD);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        });

        DefaultTableCellRenderer baseRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_SURFACE_PURE : TABLE_ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(new Color(0xF5F8D8));
                    c.setForeground(TEXT_PRIMARY);
                }
                c.setBorder(new EmptyBorder(0, 12, 0, 12));
                c.setFont(FONT_BODY);
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, baseRenderer);
    }

    public static class PillTableCellRenderer extends DefaultTableCellRenderer {
        public enum Mode {
            MONO_ID,
            RACK,
            EXPIRY_DAYS,
            BIG_O,
            PRICE_BOLD,
            QUEUE_STATUS
        }

        private final Mode mode;
        private Color pillBg;
        private Color pillFg;
        private Color pillBorder;
        private String displayText;
        private boolean drawPill;

        public PillTableCellRenderer(Mode mode) {
            this.mode = mode;
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setOpaque(true);
            setBackground(isSelected ? new Color(0xF5F8D8) : (row % 2 == 0 ? BG_SURFACE_PURE : TABLE_ROW_ALT));
            String raw = value == null ? "" : value.toString();
            displayText = raw;
            drawPill = true;

            switch (mode) {
                case MONO_ID:
                    pillBg = CHARCOAL;
                    pillFg = Color.WHITE;
                    pillBorder = null;
                    setFont(FONT_MONO_BOLD);
                    break;
                case RACK:
                    pillBg = CAPSULE_GRAY;
                    pillFg = Color.WHITE;
                    pillBorder = null;
                    setFont(FONT_SMALL_BOLD);
                    break;
                case EXPIRY_DAYS: {
                    int days = 999;
                    try {
                        days = Integer.parseInt(raw.trim());
                    } catch (NumberFormatException ignored) {
                    }
                    if (days <= 7) {
                        displayText = days + "d • Critical";
                        pillBg = DANGER_BG;
                        pillFg = DANGER;
                        pillBorder = DANGER_BORDER;
                    } else if (days <= 14) {
                        displayText = days + "d • Soon";
                        pillBg = WARNING_BG;
                        pillFg = WARNING;
                        pillBorder = WARNING_BORDER;
                    } else {
                        displayText = days + "d • Safe";
                        pillBg = SUCCESS_BG;
                        pillFg = SUCCESS;
                        pillBorder = SUCCESS_BORDER;
                    }
                    setFont(FONT_SMALL_BOLD);
                    break;
                }
                case BIG_O: {
                    if (raw.contains("O(1)")) {
                        pillBg = LIME;
                        pillFg = CHARCOAL;
                        pillBorder = null;
                    } else if (raw.contains("log n")) {
                        pillBg = INFO_BG;
                        pillFg = INFO;
                        pillBorder = INFO_BORDER;
                    } else {
                        pillBg = CHARCOAL;
                        pillFg = Color.WHITE;
                        pillBorder = null;
                    }
                    setFont(FONT_MONO_BOLD);
                    break;
                }
                case PRICE_BOLD:
                    drawPill = false;
                    setForeground(TEXT_PRIMARY);
                    setFont(FONT_BODY_BOLD);
                    setText("$" + raw);
                    setBorder(new EmptyBorder(0, 12, 0, 12));
                    return this;
                case QUEUE_STATUS:
                    if (raw.toLowerCase().contains("next")) {
                        pillBg = LIME;
                        pillFg = CHARCOAL;
                        pillBorder = null;
                    } else {
                        pillBg = BG_SURFACE_ALT;
                        pillFg = TEXT_SECONDARY;
                        pillBorder = BORDER;
                    }
                    setFont(FONT_SMALL_BOLD);
                    break;
                default:
                    break;
            }
            setText("");
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!drawPill || displayText == null || displayText.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int px = 8;
            int maxW = Math.max(24, getWidth() - px * 2);
            String drawText = displayText;
            int tw = fm.stringWidth(drawText);
            if (tw + 14 > maxW) {
                while (drawText.length() > 3 && fm.stringWidth(drawText + "…") + 14 > maxW) {
                    drawText = drawText.substring(0, drawText.length() - 1);
                }
                drawText = drawText + "…";
                tw = fm.stringWidth(drawText);
            }
            int pw = Math.min(maxW, tw + 18);
            int ph = 24;
            int py = (getHeight() - ph) / 2;

            g2.setColor(pillBg);
            g2.fillRoundRect(px, py, pw, ph, ph, ph);
            if (pillBorder != null) {
                g2.setColor(pillBorder);
                g2.drawRoundRect(px, py, pw, ph, ph, ph);
            }
            g2.setColor(pillFg);
            g2.drawString(drawText, px + 9, py + ((ph - fm.getHeight()) / 2) + fm.getAscent());
            g2.dispose();
        }
    }

    public static class RiskBarCellRenderer extends DefaultTableCellRenderer {
        private double score;
        private String scoreText = "";

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setOpaque(true);
            setBackground(isSelected ? new Color(0xF5F8D8) : (row % 2 == 0 ? BG_SURFACE_PURE : TABLE_ROW_ALT));
            scoreText = value == null ? "0.00" : value.toString();
            try {
                score = Double.parseDouble(scoreText);
            } catch (NumberFormatException e) {
                score = 0;
            }
            setText("");
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color barColor;
            if (score >= 220) {
                barColor = DANGER;
            } else if (score >= 150) {
                barColor = CHARCOAL;
            } else {
                barColor = CAPSULE_GRAY;
            }

            int padX = 10;
            int textW = 54;
            int barW = Math.max(24, getWidth() - padX * 2 - textW - 8);
            int barH = 7;
            int barY = (getHeight() - barH) / 2;

            g2.setColor(BG_SUBTLE);
            g2.fillRoundRect(padX, barY, barW, barH, barH, barH);

            double ratio = Math.min(1.0, Math.max(0.08, score / 350.0));
            g2.setColor(barColor);
            g2.fillRoundRect(padX, barY, (int) (barW * ratio), barH, barH, barH);

            g2.setFont(FONT_MONO_BOLD);
            g2.setColor(TEXT_PRIMARY);
            FontMetrics fm = g2.getFontMetrics();
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(scoreText, padX + barW + 8, ty);
            g2.dispose();
        }
    }

    public static class BenchmarkBarCellRenderer extends DefaultTableCellRenderer {
        private long maxDuration = 1L;
        private long currentDuration = 0L;
        private String formatted = "";

        public void setMaxDuration(long maxDuration) {
            this.maxDuration = Math.max(1L, maxDuration);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setOpaque(true);
            setBackground(isSelected ? new Color(0xF5F8D8) : (row % 2 == 0 ? BG_SURFACE_PURE : TABLE_ROW_ALT));
            formatted = value == null ? "0 ns" : value.toString();
            String digits = formatted.replaceAll("[^0-9]", "");
            try {
                currentDuration = digits.isEmpty() ? 0L : Long.parseLong(digits);
            } catch (NumberFormatException e) {
                currentDuration = 0L;
            }
            setText("");
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padX = 10;
            g2.setFont(FONT_MONO_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            int textW = 92;
            int barW = Math.max(20, getWidth() - padX * 2 - textW - 8);
            int barH = 8;
            int barY = (getHeight() - barH) / 2;

            g2.setColor(BG_SUBTLE);
            g2.fillRoundRect(padX, barY, barW, barH, barH, barH);

            double ratio = Math.min(1.0, Math.max(0.06, (double) currentDuration / (double) maxDuration));
            int fillW = (int) (barW * ratio);
            g2.setPaint(new GradientPaint(padX, barY, CHARCOAL, padX + Math.max(1, fillW), barY, CAPSULE_GRAY));
            g2.fillRoundRect(padX, barY, fillW, barH, barH, barH);

            g2.setColor(TEXT_PRIMARY);
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(formatted, padX + barW + 8, ty);
            g2.dispose();
        }
    }

    // ==================== CUSTOM THIN SCROLLPANE ====================
    public static JScrollPane wrapTable(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        styleScrollPane(sp);
        sp.getViewport().setBackground(BG_SURFACE_PURE);
        sp.setBackground(BG_SURFACE_PURE);
        JPanel corner = new JPanel();
        corner.setBackground(BG_SURFACE);
        corner.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        sp.setCorner(JScrollPane.UPPER_RIGHT_CORNER, corner);
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        return sp;
    }

    public static JScrollPane wrapScroll(JComponent view) {
        JScrollPane sp = new JScrollPane(view);
        styleScrollPane(sp);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        return sp;
    }

    private static void styleScrollPane(JScrollPane sp) {
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(7, 7));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(7, 7));
        sp.getVerticalScrollBar().setUnitIncrement(16);
    }

    private static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = BORDER_STRONG;
            trackColor = BG_SURFACE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? CAPSULE_GRAY : thumbColor);
            g2.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 6, 6);
            g2.dispose();
        }
    }
}
