package com.pharmacy.ui;

import com.pharmacy.dsa.PharmacyRouteGraph;
import com.pharmacy.model.InteractionEdge;
import com.pharmacy.model.MedicineBatch;
import com.pharmacy.model.PatientTicket;
import com.pharmacy.model.SaleRecord;
import com.pharmacy.service.PharmacyEngine;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.GeneralPath;
import javax.swing.JPanel;

/**
 * Pure Graphics2D Charts & Live DSA Diagrams faithfully styled to the Organic Warm-Stone Clinical Template.
 * Zero external libraries and zero java.util collections.
 */
public final class DashboardCharts {

    private DashboardCharts() {
    }

    private static void setupHQ(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // ==================== 1. SIGNATURE TIMELINE FLOW CANVAS (HERO MATCH TO TEMPLATE) ====================
    /**
     * Faithfully replicates the uploaded template's central visual architecture:
     * - Rainbow gradient horizontal track with glowing Acid-Lime (#E6FF2A) milestone circles & Charcoal (+) button
     * - Curved Bezier branch connectors flowing into White-Circle + Warm-Gray Medication Capsule Pills
     * - Soft Alabaster (#F3F3EE) rounded-26 cards featuring the Acid-Lime Wave Risk Chart (with Charcoal pill)
     *   and Live Binary Min-Heap Tree + Expiry ECG pulse.
     */
    public static class FefoTimelineCanvas extends JPanel {
        private MedicineBatch[] snapshot = new MedicineBatch[0];
        private int urgentCount = 0;
        private Runnable onAddBatchClick;
        private Runnable onDispenseClick;
        private Rectangle plusBtnBounds = new Rectangle();
        private Rectangle dispenseCardBounds = new Rectangle();

        public FefoTimelineCanvas() {
            setOpaque(false);
            setPreferredSize(new Dimension(960, 278));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (plusBtnBounds.contains(e.getPoint()) && onAddBatchClick != null) {
                        onAddBatchClick.run();
                    } else if (dispenseCardBounds.contains(e.getPoint()) && onDispenseClick != null) {
                        onDispenseClick.run();
                    }
                }
            });
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    boolean hand = plusBtnBounds.contains(e.getPoint()) || dispenseCardBounds.contains(e.getPoint());
                    setCursor(Cursor.getPredefinedCursor(hand ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                }
            });
        }

        public void setCallbacks(Runnable onAddBatchClick, Runnable onDispenseClick) {
            this.onAddBatchClick = onAddBatchClick;
            this.onDispenseClick = onDispenseClick;
        }

        public void updateData(MedicineBatch[] snapshot, int urgentCount) {
            this.snapshot = snapshot != null ? snapshot : new MedicineBatch[0];
            this.urgentCount = urgentCount;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            setupHQ(g2);

            int w = getWidth();
            int h = getHeight();
            int trackY = 26;

            // 1. Rainbow Clinical Timeline Gradient Line across full width
            LinearGradientPaint trackGrad = new LinearGradientPaint(
                    0, trackY, Math.max(1, w), trackY,
                    new float[]{0.0f, 0.35f, 0.68f, 1.0f},
                    new Color[]{Theme.GRAD_CORAL, Theme.GRAD_PEACH, Theme.GRAD_LIME, Theme.GRAD_MINT});
            g2.setPaint(trackGrad);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(0, trackY, w - 58, trackY);

            // Milestone positions
            int m1X = Math.max(70, (int) (w * 0.08));
            int m2X = Math.max(m1X + 420, (int) (w * 0.51));
            int plusX = w - 28;

            // Vertical subtle guide lines under milestones (exact template touch!)
            g2.setColor(new Color(255, 255, 255, 130));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawLine(m1X, trackY + 20, m1X, h - 8);
            g2.drawLine(m2X, trackY + 20, m2X, h - 8);

            // 2. Curved Bezier Branch Lines from milestones into the cards
            int branch1DropX = m1X + 92;
            int branch2DropX = m2X + 92;
            g2.setColor(Theme.CAPSULE_GRAY);
            g2.setStroke(new BasicStroke(1.2f));

            // Left branch stem from track down to capsule pill
            drawBranchCurve(g2, m1X + 20, trackY, branch1DropX, 98);
            // Right branch stem from track down to stacked capsule pills
            drawBranchCurve(g2, m2X + 20, trackY, branch2DropX, 98);

            // 3. Acid-Lime Glowing Milestone Circles
            drawLimeMilestone(g2, m1X, trackY);
            drawLimeMilestone(g2, m2X, trackY);

            // 4. Right-Side Deep Charcoal Circular (+) Action Button
            int plusR = 19;
            plusBtnBounds = new Rectangle(plusX - plusR, trackY - plusR, plusR * 2, plusR * 2);
            g2.setColor(Theme.CHARCOAL);
            g2.fillOval(plusBtnBounds.x, plusBtnBounds.y, plusBtnBounds.width, plusBtnBounds.height);
            new Theme.VectorIcon(Theme.IconType.PLUS, 16, Color.WHITE).paintIcon(this, g2, plusX - 8, trackY - 8);

            // 5. Section Labels ("FEFO Top" / "Priority Heap", matching template's "Aug / I Week", "Sep")
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.drawString("FEFO", m1X + 34, 66);
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("Priority #1", m1X + 34, 80);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.drawString("MinHeap", m2X + 34, 66);
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("Critical <=7d", m2X + 34, 80);

            // 6. LEFT BRANCH: Capsule Medication Pill(s) + Acid-Lime FEFO Risk Wave Card (clones "Blood Pressure" card!)
            MedicineBatch b0 = snapshot.length > 0 ? snapshot[0] : null;
            MedicineBatch b1 = snapshot.length > 1 ? snapshot[1] : null;
            int leftPillX = m1X + 26;
            int leftPillY = 98;
            int pillW = Math.min(182, Math.max(145, (m2X - m1X) / 2 - 44));

            if (b0 != null) {
                drawMedicationCapsule(g2, leftPillX, leftPillY, pillW, trimWord(b0.getDrugName(), 12), "x" + b0.getStockQty());
            }
            if (b1 != null) {
                drawMedicationCapsule(g2, leftPillX, leftPillY + 50, pillW, trimWord(b1.getDrugName(), 12), "x" + b1.getStockQty());
            }

            // Connector from left capsule to Wave Risk Card
            int card1X = leftPillX + pillW + 24;
            int card1W = Math.max(210, m2X - card1X - 28);
            int card1Y = 90;
            int card1H = h - card1Y - 8;

            g2.setColor(Theme.CAPSULE_GRAY);
            g2.setStroke(new BasicStroke(1.1f));
            g2.draw(new CubicCurve2D.Float(leftPillX + pillW, leftPillY + 21,
                    leftPillX + pillW + 14, leftPillY + 21,
                    card1X - 14, card1Y + 48, card1X, card1Y + 48));

            drawWaveRiskCard(g2, card1X, card1Y, card1W, card1H);
            dispenseCardBounds = new Rectangle(card1X, card1Y, card1W, card1H);

            // 7. RIGHT BRANCH: Stacked Critical Expiry Capsule Pills + Live Min-Heap Tree Card
            MedicineBatch crit1 = findExpiringBatch(0);
            MedicineBatch crit2 = findExpiringBatch(1);
            int rightPillX = m2X + 26;
            int rightPillW = pillW;
            if (crit1 != null) {
                drawMedicationCapsule(g2, rightPillX, leftPillY, rightPillW, trimWord(crit1.getDrugName(), 12), crit1.getDaysUntilExpiry() + "d");
            }
            if (crit2 != null) {
                drawMedicationCapsule(g2, rightPillX, leftPillY + 50, rightPillW, trimWord(crit2.getDrugName(), 12), crit2.getDaysUntilExpiry() + "d");
            }

            int card2X = rightPillX + rightPillW + 24;
            int card2W = Math.max(220, w - card2X - 16);
            int card2Y = 90;
            int card2H = h - card2Y - 8;

            g2.setColor(Theme.CAPSULE_GRAY);
            g2.setStroke(new BasicStroke(1.1f));
            g2.draw(new CubicCurve2D.Float(rightPillX + rightPillW, leftPillY + 21,
                    rightPillX + rightPillW + 14, leftPillY + 21,
                    card2X - 14, card2Y + 48, card2X, card2Y + 48));

            drawHeapTreeCard(g2, card2X, card2Y, card2W, card2H);

            g2.dispose();
        }

        private MedicineBatch findExpiringBatch(int rank) {
            int found = 0;
            for (int i = 0; i < snapshot.length; i++) {
                if (snapshot[i].getDaysUntilExpiry() <= 14) {
                    if (found == rank) {
                        return snapshot[i];
                    }
                    found++;
                }
            }
            return (rank + 2 < snapshot.length) ? snapshot[rank + 2] : (snapshot.length > rank ? snapshot[rank] : null);
        }

        private String trimWord(String s, int max) {
            if (s == null) {
                return "";
            }
            int sp = s.indexOf(' ');
            String w = sp > 2 ? s.substring(0, sp) : s;
            return w.length() > max ? w.substring(0, max - 1) + "…" : w;
        }

        private void drawBranchCurve(Graphics2D g2, int x1, int y1, int x2, int y2) {
            int r = 24;
            GeneralPath p = new GeneralPath();
            p.moveTo(x1, y1);
            p.lineTo(x2 - r, y1);
            p.quadTo(x2, y1, x2, y1 + r);
            p.lineTo(x2, y2);
            g2.draw(p);
        }

        private void drawLimeMilestone(Graphics2D g2, int cx, int cy) {
            // Soft outer glow halo
            g2.setColor(new Color(230, 255, 42, 75));
            g2.fillOval(cx - 21, cy - 21, 42, 42);
            g2.setColor(Theme.LIME);
            g2.fillOval(cx - 16, cy - 16, 32, 32);
            new Theme.VectorIcon(Theme.IconType.CLIPBOARD, 15, Theme.CHARCOAL).paintIcon(this, g2, cx - 7, cy - 7);
        }

        /**
         * Iconic white-circle + warm-gray capsule pill (exact replica of template's "[pill] Aspirin x2").
         */
        private void drawMedicationCapsule(Graphics2D g2, int x, int y, int w, String name, String qtyTag) {
            int h = 42;
            // Warm-gray capsule body
            g2.setColor(Theme.CAPSULE_GRAY);
            g2.fillRoundRect(x, y, w, h, h, h);

            // Pure white circular icon badge on left
            g2.setColor(Theme.BG_SURFACE_PURE);
            g2.fillOval(x + 2, y + 2, h - 4, h - 4);
            new Theme.VectorIcon(Theme.IconType.PILL, 17, Theme.CHARCOAL).paintIcon(this, g2, x + 12, y + 12);

            // Drug name in crisp white
            g2.setFont(Theme.FONT_BODY);
            g2.setColor(Color.WHITE);
            g2.drawString(name, x + h + 8, y + 26);

            // Right quantity tag
            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(new Color(0xECECE6));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(qtyTag, x + w - fm.stringWidth(qtyTag) - 14, y + 25);
        }

        /**
         * Exact adaptation of the template's "Blood Pressure" card into "FEFO Risk Score" wave card!
         */
        private void drawWaveRiskCard(Graphics2D g2, int x, int y, int w, int h) {
            // Soft alabaster card with generous 26px radius
            g2.setColor(new Color(30, 32, 30, 10));
            g2.fillRoundRect(x, y + 2, w, h, 26, 26);
            g2.setColor(Theme.BG_SURFACE);
            g2.fillRoundRect(x, y, w, h, 26, 26);
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, w, h, 26, 26);

            // Title + Top-Right Pure White Circle Icon
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 17));
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.drawString("FEFO Risk Wave", x + 20, y + 32);

            int icD = 34;
            g2.setColor(Theme.BG_SURFACE_PURE);
            g2.fillOval(x + w - icD - 14, y + 14, icD, icD);
            new Theme.VectorIcon(Theme.IconType.SCALE, 16, Theme.CHARCOAL)
                    .paintIcon(this, g2, x + w - icD - 5, y + 23);

            // Compute risk metrics
            double peak = 0;
            double avg = 0;
            double minR = 0;
            int n = Math.min(8, snapshot.length);
            if (n > 0) {
                peak = snapshot[0].getRiskScore();
                minR = snapshot[n - 1].getRiskScore();
                for (int i = 0; i < snapshot.length; i++) {
                    avg += snapshot[i].getRiskScore();
                }
                avg /= snapshot.length;
            }

            // Wave Chart Area
            int wx = x + 18;
            int wy = y + 58;
            int ww = w - 36;
            int wh = Math.max(46, h - 118);

            // Build upper & lower smooth wave paths
            int pts = Math.max(6, n);
            int[] xs = new int[pts];
            int[] yTop = new int[pts];
            int[] yBot = new int[pts];
            double maxScale = Math.max(100.0, peak * 1.12);
            for (int i = 0; i < pts; i++) {
                xs[i] = wx + (int) Math.round(ww * ((double) i / (pts - 1)));
                double val = (i < snapshot.length) ? snapshot[i].getRiskScore() : avg;
                double norm = Math.min(1.0, Math.max(0.15, val / maxScale));
                yTop[i] = wy + (int) Math.round((1.0 - norm) * (wh * 0.45));
                yBot[i] = wy + wh - (int) Math.round(norm * (wh * 0.28));
            }

            // Filled translucent stone band between waves
            Polygon band = new Polygon();
            for (int i = 0; i < pts; i++) {
                band.addPoint(xs[i], yTop[i]);
            }
            for (int i = pts - 1; i >= 0; i--) {
                band.addPoint(xs[i], yBot[i]);
            }
            g2.setPaint(new GradientPaint(wx, wy, new Color(230, 255, 42, 70), wx, wy + wh, new Color(141, 143, 137, 45)));
            g2.fillPolygon(band);

            // Acid-Lime Glowing Upper Wave Line (signature template stroke!)
            GeneralPath topWave = new GeneralPath();
            topWave.moveTo(xs[0], yTop[0]);
            for (int i = 1; i < pts; i++) {
                int cx = (xs[i - 1] + xs[i]) / 2;
                topWave.curveTo(cx, yTop[i - 1], cx, yTop[i], xs[i], yTop[i]);
            }
            g2.setColor(new Color(230, 255, 42, 110));
            g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(topWave);
            g2.setColor(Theme.LIME);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(topWave);

            // Lower Slate-Charcoal Wave Line
            GeneralPath botWave = new GeneralPath();
            botWave.moveTo(xs[0], yBot[0]);
            for (int i = 1; i < pts; i++) {
                int cx = (xs[i - 1] + xs[i]) / 2;
                botWave.curveTo(cx, yBot[i - 1], cx, yBot[i], xs[i], yBot[i]);
            }
            g2.setColor(Theme.CAPSULE_GRAY);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(botWave);

            // Center vertical marker & Deep Charcoal Peak Callout Pill (like "180 / 120" in template!)
            int midIdx = pts / 2;
            int pillCx = xs[midIdx];
            int pillCy = (yTop[midIdx] + yBot[midIdx]) / 2 + 2;
            g2.setColor(new Color(37, 39, 38, 80));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(pillCx, wy - 8, pillCx, wy + wh + 6);

            String topId = snapshot.length > 0 ? snapshot[0].getBatchId() : "Peak";
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(Theme.TEXT_MUTED);
            FontMetrics fmt = g2.getFontMetrics();
            g2.drawString(topId + " Top", pillCx - fmt.stringWidth(topId + " Top") / 2, wy - 11);

            String pillText = String.format("%d / %d", (int) Math.round(peak), (int) Math.round(minR));
            g2.setFont(Theme.FONT_SMALL_BOLD);
            FontMetrics fmp = g2.getFontMetrics();
            int pw = fmp.stringWidth(pillText) + 22;
            int ph = 24;
            g2.setColor(Theme.CHARCOAL);
            g2.fillRoundRect(pillCx - pw / 2, pillCy - ph / 2, pw, ph, ph, ph);
            g2.setColor(Color.WHITE);
            g2.drawString(pillText, pillCx - fmp.stringWidth(pillText) / 2, pillCy + 4);

            // Bottom Editorial Stats ("Average: 175 / 350"   "+4 alerts")
            int footY = y + h - 18;
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("Average:", x + 20, footY);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.drawString(String.format("%.0f", avg), x + 72, footY);
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("/ 350", x + 106, footY);

            String rightStat = "+" + urgentCount + " urgent";
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            g2.setColor(Theme.TEXT_PRIMARY);
            FontMetrics fmr = g2.getFontMetrics();
            int rx = x + w - fmr.stringWidth(rightStat) - 24;
            g2.drawString(rightStat, rx, footY);
            g2.setColor(Theme.DANGER);
            g2.fillOval(x + w - 20, footY - 11, 6, 6);
        }

        /**
         * Right Alabaster Card: Live 3-Level Binary Min-Heap Tree styled in the exact Warm Stone + Lime + Charcoal theme.
         */
        private void drawHeapTreeCard(Graphics2D g2, int x, int y, int w, int h) {
            g2.setColor(new Color(30, 32, 30, 10));
            g2.fillRoundRect(x, y + 2, w, h, 26, 26);
            g2.setColor(Theme.BG_SURFACE);
            g2.fillRoundRect(x, y, w, h, 26, 26);
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, w, h, 26, 26);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 17));
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.drawString("Binary Min-Heap", x + 20, y + 32);

            int icD = 34;
            g2.setColor(Theme.BG_SURFACE_PURE);
            g2.fillOval(x + w - icD - 14, y + 14, icD, icD);
            new Theme.VectorIcon(Theme.IconType.DNA, 16, Theme.CHARCOAL)
                    .paintIcon(this, g2, x + w - icD - 5, y + 23);

            int count = Math.min(7, snapshot.length);
            if (count == 0) {
                return;
            }
            int tx = x + 14;
            int tw = w - 28;
            int[] nx = new int[7];
            int[] ny = new int[7];
            nx[0] = tx + tw / 2;
            ny[0] = y + 66;
            nx[1] = tx + tw / 4;
            ny[1] = y + 116;
            nx[2] = tx + (tw * 3) / 4;
            ny[2] = y + 116;
            nx[3] = tx + tw / 8;
            ny[3] = y + h - 28;
            nx[4] = tx + (tw * 3) / 8;
            ny[4] = y + h - 28;
            nx[5] = tx + (tw * 5) / 8;
            ny[5] = y + h - 28;
            nx[6] = tx + (tw * 7) / 8;
            ny[6] = y + h - 28;

            g2.setStroke(new BasicStroke(1.3f));
            for (int i = 1; i < count; i++) {
                int p = (i - 1) / 2;
                g2.setColor(Theme.BORDER_STRONG);
                g2.drawLine(nx[p], ny[p], nx[i], ny[i]);
            }

            for (int i = 0; i < count; i++) {
                MedicineBatch b = snapshot[i];
                int nw = i == 0 ? 74 : (i <= 2 ? 62 : 52);
                int nh = i == 0 ? 32 : 28;
                int bx = nx[i] - nw / 2;
                int by = ny[i] - nh / 2;

                if (i == 0) {
                    g2.setColor(new Color(230, 255, 42, 130));
                    g2.fillRoundRect(bx - 4, by - 4, nw + 8, nh + 8, nh + 8, nh + 8);
                    g2.setColor(Theme.CHARCOAL);
                    g2.fillRoundRect(bx, by, nw, nh, nh, nh);
                } else {
                    g2.setColor(i <= 2 ? Theme.BG_SURFACE_PURE : Theme.BG_SURFACE_ALT);
                    g2.fillRoundRect(bx, by, nw, nh, nh, nh);
                    g2.setColor(Theme.BORDER_STRONG);
                    g2.drawRoundRect(bx, by, nw, nh, nh, nh);
                }

                g2.setFont(new Font("Consolas", Font.BOLD, i == 0 ? 11 : 10));
                g2.setColor(i == 0 ? Theme.LIME : Theme.TEXT_PRIMARY);
                String id = b.getBatchId();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(id, nx[i] - fm.stringWidth(id) / 2, by + 13);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                g2.setColor(i == 0 ? Color.WHITE : Theme.TEXT_MUTED);
                String sc = String.valueOf((int) Math.round(b.getRiskScore()));
                FontMetrics fms = g2.getFontMetrics();
                g2.drawString(sc, nx[i] - fms.stringWidth(sc) / 2, by + nh - 5);
            }
        }
    }

    // ==================== 2. RACK STOCK DISTRIBUTION CHART (INVENTORY) ====================
    public static class RackStockChart extends JPanel {
        private String[] rackZones = new String[0];
        private int[] zoneUnits = new int[0];

        public RackStockChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(260, 210));
        }

        public void updateData(MedicineBatch[] batches) {
            if (batches == null || batches.length == 0) {
                rackZones = new String[0];
                zoneUnits = new int[0];
                repaint();
                return;
            }
            String[] tempNames = new String[batches.length];
            int[] tempQty = new int[batches.length];
            int count = 0;

            for (int i = 0; i < batches.length; i++) {
                String rack = batches[i].getRackLocation();
                String zone = extractZone(rack);
                int idx = -1;
                for (int j = 0; j < count; j++) {
                    if (tempNames[j].equalsIgnoreCase(zone)) {
                        idx = j;
                        break;
                    }
                }
                if (idx == -1) {
                    tempNames[count] = zone;
                    tempQty[count] = batches[i].getStockQty();
                    count++;
                } else {
                    tempQty[idx] += batches[i].getStockQty();
                }
            }

            for (int i = 1; i < count; i++) {
                String kn = tempNames[i];
                int kq = tempQty[i];
                int j = i - 1;
                while (j >= 0 && tempNames[j].compareToIgnoreCase(kn) > 0) {
                    tempNames[j + 1] = tempNames[j];
                    tempQty[j + 1] = tempQty[j];
                    j--;
                }
                tempNames[j + 1] = kn;
                tempQty[j + 1] = kq;
            }

            rackZones = new String[count];
            zoneUnits = new int[count];
            for (int i = 0; i < count; i++) {
                rackZones[i] = tempNames[i];
                zoneUnits[i] = tempQty[i];
            }
            repaint();
        }

        private String extractZone(String rack) {
            if (rack == null || rack.trim().isEmpty()) {
                return "Other";
            }
            String trimmed = rack.trim();
            int dash = trimmed.indexOf('-');
            return dash > 0 ? trimmed.substring(0, dash).trim() : trimmed;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            setupHQ(g2);

            int w = getWidth();
            int h = getHeight();
            int count = rackZones.length;
            if (count == 0) {
                g2.dispose();
                return;
            }

            int maxVal = 1;
            for (int i = 0; i < count; i++) {
                if (zoneUnits[i] > maxVal) {
                    maxVal = zoneUnits[i];
                }
            }

            int rowH = Math.min(44, Math.max(30, (h - 8) / count));
            for (int i = 0; i < count; i++) {
                int y = 6 + i * rowH;
                g2.setFont(Theme.FONT_BODY_BOLD);
                g2.setColor(Theme.TEXT_PRIMARY);
                g2.drawString(rackZones[i], 2, y + 13);

                String unitStr = zoneUnits[i] + " pcs";
                g2.setFont(Theme.FONT_MONO_BOLD);
                g2.setColor(Theme.TEXT_SECONDARY);
                FontMetrics fmu = g2.getFontMetrics();
                g2.drawString(unitStr, w - fmu.stringWidth(unitStr) - 2, y + 13);

                int barY = y + 20;
                int barH = 9;
                g2.setColor(Theme.BG_SUBTLE);
                g2.fillRoundRect(2, barY, w - 4, barH, barH, barH);

                int fillW = Math.max(10, (int) Math.round((w - 4) * ((double) zoneUnits[i] / maxVal)));
                g2.setColor(zoneUnits[i] == maxVal ? Theme.CHARCOAL : Theme.CAPSULE_GRAY);
                g2.fillRoundRect(2, barY, fillW, barH, barH, barH);
                if (zoneUnits[i] == maxVal) {
                    g2.setColor(Theme.LIME);
                    g2.fillOval(2 + fillW - 7, barY + 1, 7, 7);
                }
            }
            g2.dispose();
        }
    }

    // ==================== 3. LIVE PATIENT CIRCULAR QUEUE DIAGRAM ====================
    public static class CircularQueueDiagram extends JPanel {
        private PatientTicket[] waiting = new PatientTicket[0];

        public CircularQueueDiagram() {
            setOpaque(false);
            setPreferredSize(new Dimension(700, 122));
        }

        public void updateData(PatientTicket[] waiting) {
            this.waiting = waiting != null ? waiting : new PatientTicket[0];
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            setupHQ(g2);

            int w = getWidth();
            int h = getHeight();
            int slots = Math.max(6, Math.min(8, waiting.length + 2));
            int padX = 18;
            int gap = 22;
            int availW = Math.max(200, w - padX * 2 - gap * (slots - 1));
            int boxW = Math.min(152, availW / slots);
            int boxH = 54;
            int totalRowW = boxW * slots + gap * (slots - 1);
            int startX = (w - totalRowW) / 2;
            int boxY = (h - boxH) / 2 + 8;

            for (int i = 0; i < slots; i++) {
                int x = startX + i * (boxW + gap);
                boolean filled = i < waiting.length;
                boolean isFront = filled && i == 0;
                boolean isRear = filled && i == Math.min(waiting.length, slots) - 1;

                if (i < slots - 1) {
                    int ax1 = x + boxW + 3;
                    int ax2 = x + boxW + gap - 4;
                    int ay = boxY + boxH / 2;
                    g2.setColor(i < waiting.length - 1 ? Theme.CHARCOAL : Theme.BORDER_STRONG);
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(ax1, ay, ax2, ay);
                    g2.drawLine(ax2 - 4, ay - 4, ax2, ay);
                    g2.drawLine(ax2 - 4, ay + 4, ax2, ay);
                }

                if (isFront) {
                    g2.setColor(new Color(230, 255, 42, 120));
                    g2.fillRoundRect(x - 4, boxY - 4, boxW + 8, boxH + 8, 22, 22);
                    g2.setColor(Theme.CHARCOAL);
                    g2.fillRoundRect(x, boxY, boxW, boxH, 18, 18);
                } else if (filled) {
                    g2.setColor(Theme.BG_SURFACE_PURE);
                    g2.fillRoundRect(x, boxY, boxW, boxH, 18, 18);
                    g2.setColor(Theme.BORDER_STRONG);
                    g2.setStroke(new BasicStroke(1.2f));
                    g2.drawRoundRect(x, boxY, boxW, boxH, 18, 18);
                } else {
                    g2.setColor(Theme.BG_SURFACE_ALT);
                    g2.fillRoundRect(x, boxY, boxW, boxH, 18, 18);
                    g2.setColor(Theme.BORDER_STRONG);
                    g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                            10f, new float[]{4f, 4f}, 0f));
                    g2.drawRoundRect(x, boxY, boxW, boxH, 18, 18);
                }

                if (isFront || isRear) {
                    String ptr = (isFront && isRear) ? "FRONT / REAR" : (isFront ? "FRONT (NEXT)" : "REAR");
                    Color pBg = isFront ? Theme.LIME : Theme.CAPSULE_GRAY;
                    Color pFg = isFront ? Theme.CHARCOAL : Color.WHITE;
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    FontMetrics fmp = g2.getFontMetrics();
                    int pw = fmp.stringWidth(ptr) + 14;
                    int ph = 18;
                    int px = x + (boxW - pw) / 2;
                    int py = boxY - ph - 6;
                    g2.setColor(pBg);
                    g2.fillRoundRect(px, py, pw, ph, ph, ph);
                    g2.setColor(pFg);
                    g2.drawString(ptr, px + 7, py + 13);
                }

                if (filled) {
                    PatientTicket t = waiting[i];
                    g2.setFont(new Font("Consolas", Font.BOLD, 12));
                    g2.setColor(isFront ? Theme.LIME : Theme.TEXT_MUTED);
                    String tk = t.getTicketNumber();
                    FontMetrics fmt = g2.getFontMetrics();
                    g2.drawString(tk, x + (boxW - fmt.stringWidth(tk)) / 2, boxY + 21);

                    String nm = t.getPatientName();
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    FontMetrics fmn = g2.getFontMetrics();
                    while (nm.length() > 3 && fmn.stringWidth(nm) > boxW - 14) {
                        nm = nm.substring(0, nm.length() - 1);
                    }
                    if (!nm.equals(t.getPatientName())) {
                        nm = nm + "…";
                    }
                    g2.setColor(isFront ? Color.WHITE : Theme.TEXT_PRIMARY);
                    g2.drawString(nm, x + (boxW - fmn.stringWidth(nm)) / 2, boxY + 41);
                } else {
                    g2.setFont(Theme.FONT_SMALL);
                    g2.setColor(Theme.TEXT_MUTED);
                    String emptyLbl = "Slot [" + i + "]";
                    FontMetrics fme = g2.getFontMetrics();
                    g2.drawString(emptyLbl, x + (boxW - fme.stringWidth(emptyLbl)) / 2, boxY + 32);
                }
            }

            // Circular ring-buffer wrap return line
            int arcY = boxY + boxH + 10;
            g2.setColor(Theme.CAPSULE_GRAY);
            g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    10f, new float[]{4f, 4f}, 0f));
            int leftMid = startX + boxW / 2;
            int rightMid = startX + totalRowW - boxW / 2;
            g2.drawLine(rightMid, boxY + boxH + 2, rightMid, arcY);
            g2.drawLine(rightMid, arcY, leftMid, arcY);
            g2.drawLine(leftMid, arcY, leftMid, boxY + boxH + 3);
            g2.drawLine(leftMid - 4, boxY + boxH + 7, leftMid, boxY + boxH + 3);
            g2.drawLine(leftMid + 4, boxY + boxH + 7, leftMid, boxY + boxH + 3);

            g2.dispose();
        }
    }

    // ==================== 4. LIVE CLINICAL INTERACTION GRAPH DIAGRAM (POS — BFS SHORTEST PATH) ====================
    public static class InteractionGraphDiagram extends JPanel {
        private String[] ingredients = new String[0];
        private InteractionEdge[] edges = new InteractionEdge[0];
        private String[] shortestPath = new String[0];

        public InteractionGraphDiagram() {
            setOpaque(false);
            setPreferredSize(new Dimension(340, 148));
        }

        public void updateData(PharmacyEngine.CartItem[] cartItems, InteractionEdge[] edges, String[] shortestPath) {
            if (cartItems == null || cartItems.length == 0) {
                this.ingredients = new String[0];
            } else {
                String[] temp = new String[cartItems.length];
                int n = 0;
                for (int i = 0; i < cartItems.length; i++) {
                    String ing = cartItems[i].getBatch().getActiveIngredient();
                    boolean exists = false;
                    for (int j = 0; j < n; j++) {
                        if (temp[j].equalsIgnoreCase(ing)) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        temp[n++] = ing;
                    }
                }
                this.ingredients = new String[n];
                for (int i = 0; i < n; i++) {
                    this.ingredients[i] = temp[i];
                }
            }
            this.edges = edges != null ? edges : new InteractionEdge[0];
            this.shortestPath = shortestPath != null ? shortestPath : new String[0];
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            setupHQ(g2);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(Theme.BORDER);
            for (int gx = 12; gx < w - 8; gx += 18) {
                for (int gy = 12; gy < h - 8; gy += 18) {
                    g2.fillOval(gx, gy, 2, 2);
                }
            }

            if (ingredients.length == 0) {
                drawDemoNetwork(g2, w, h);
                g2.dispose();
                return;
            }

            if (edges.length == 0 && shortestPath.length >= 3) {
                drawShortestChain(g2, w, h);
                g2.dispose();
                return;
            }

            int n = Math.min(6, ingredients.length);
            int[] px = new int[n];
            int[] py = new int[n];
            int cx = w / 2;
            int cy = (h - 20) / 2;

            if (n == 1) {
                px[0] = cx;
                py[0] = cy;
            } else if (n == 2) {
                px[0] = 64;
                py[0] = cy;
                px[1] = w - 64;
                py[1] = cy;
            } else {
                int rx = Math.max(70, w / 2 - 58);
                int ry = Math.max(28, (h - 24) / 2 - 22);
                for (int i = 0; i < n; i++) {
                    double angle = -Math.PI / 2.0 + (2.0 * Math.PI * i / n);
                    px[i] = cx + (int) Math.round(rx * Math.cos(angle));
                    py[i] = cy + (int) Math.round(ry * Math.sin(angle));
                }
            }

            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    InteractionEdge conflict = findEdge(ingredients[i], ingredients[j]);
                    if (conflict != null) {
                        boolean severe = InteractionEdge.SEVERE.equalsIgnoreCase(conflict.getSeverity());
                        g2.setColor(severe ? Theme.DANGER : Theme.WARNING);
                        g2.setStroke(new BasicStroke(severe ? 2.6f : 2.0f));
                        g2.drawLine(px[i], py[i], px[j], py[j]);

                        int mx = (px[i] + px[j]) / 2;
                        int my = (py[i] + py[j]) / 2;
                        String tag = conflict.getSeverity() + " • 1 HOP";
                        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                        FontMetrics fm = g2.getFontMetrics();
                        int tw = fm.stringWidth(tag) + 12;
                        g2.setColor(severe ? Theme.DANGER : Theme.WARNING);
                        g2.fillRoundRect(mx - tw / 2, my - 9, tw, 18, 14, 14);
                        g2.setColor(Color.WHITE);
                        g2.drawString(tag, mx - fm.stringWidth(tag) / 2, my + 4);
                    } else {
                        g2.setColor(Theme.SUCCESS_BORDER);
                        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                                10f, new float[]{4f, 4f}, 0f));
                        g2.drawLine(px[i], py[i], px[j], py[j]);
                    }
                }
            }

            for (int i = 0; i < n; i++) {
                boolean hasSevere = isNodeInSeverity(ingredients[i], InteractionEdge.SEVERE);
                boolean hasAny = isNodeInAnyEdge(ingredients[i]);
                Color fill = hasSevere ? Theme.DANGER_BG : (hasAny ? Theme.WARNING_BG : Theme.BG_SURFACE_PURE);
                Color border = hasSevere ? Theme.DANGER : (hasAny ? Theme.WARNING : Theme.CHARCOAL);
                Color fg = hasSevere ? Theme.DANGER : (hasAny ? Theme.WARNING : Theme.TEXT_PRIMARY);
                drawDrugNode(g2, px[i], py[i], ingredients[i], fill, border, fg);
            }

            drawShortestPathFooter(g2, w, h);
            g2.dispose();
        }

        private void drawShortestChain(Graphics2D g2, int w, int h) {
            int len = Math.min(4, shortestPath.length);
            int cy = (h - 22) / 2;
            int padX = 50;
            int span = Math.max(80, w - padX * 2);
            int[] xs = new int[len];
            for (int i = 0; i < len; i++) {
                xs[i] = padX + (int) Math.round(span * ((double) i / (len - 1)));
            }
            for (int i = 0; i < len - 1; i++) {
                g2.setColor(Theme.CHARCOAL);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        10f, new float[]{5f, 4f}, 0f));
                g2.drawLine(xs[i], cy, xs[i + 1], cy);
            }
            for (int i = 0; i < len; i++) {
                boolean mid = (i > 0 && i < len - 1);
                drawDrugNode(g2, xs[i], cy, shortestPath[i],
                        mid ? Theme.LIME : Theme.BG_SURFACE_PURE,
                        Theme.CHARCOAL,
                        Theme.CHARCOAL);
            }
            drawShortestPathFooter(g2, w, h);
        }

        private void drawDrugNode(Graphics2D g2, int cx, int cy, String rawLabel, Color fill, Color border, Color fg) {
            String label = rawLabel.length() > 12 ? rawLabel.substring(0, 11) + "…" : rawLabel;
            g2.setFont(Theme.FONT_SMALL_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            int nw = Math.max(66, fm.stringWidth(label) + 20);
            int nh = 28;
            int x = cx - nw / 2;
            int y = cy - nh / 2;

            g2.setColor(fill);
            g2.fillRoundRect(x, y, nw, nh, nh, nh);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(x, y, nw, nh, nh, nh);
            g2.setColor(fg);
            g2.drawString(label, cx - fm.stringWidth(label) / 2, y + 18);
        }

        private void drawShortestPathFooter(Graphics2D g2, int w, int h) {
            String footerText;
            Color fg;
            if (shortestPath.length >= 2) {
                int hops = shortestPath.length - 1;
                StringBuilder sb = new StringBuilder("Shortest Path: ");
                for (int i = 0; i < shortestPath.length; i++) {
                    if (i > 0) {
                        sb.append(" -> ");
                    }
                    sb.append(shortestPath[i]);
                }
                sb.append(" (").append(hops).append(hops == 1 ? " hop)" : " hops)");
                footerText = sb.toString();
                fg = edges.length > 0 ? (isAnySevere() ? Theme.DANGER : Theme.WARNING) : Theme.TEXT_PRIMARY;
            } else {
                footerText = "BFS Shortest Path: No conflict path between cart drugs";
                fg = Theme.SUCCESS;
            }
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            while (footerText.length() > 10 && fm.stringWidth(footerText) > w - 12) {
                footerText = footerText.substring(0, footerText.length() - 2) + "…";
            }
            g2.setColor(fg);
            g2.drawString(footerText, (w - fm.stringWidth(footerText)) / 2, h - 6);
        }

        private boolean isAnySevere() {
            for (int i = 0; i < edges.length; i++) {
                if (InteractionEdge.SEVERE.equalsIgnoreCase(edges[i].getSeverity())) {
                    return true;
                }
            }
            return false;
        }

        private void drawDemoNetwork(Graphics2D g2, int w, int h) {
            int cx = w / 2;
            int cy = h / 2 - 8;
            int x1 = cx - 94;
            int x2 = cx + 94;

            g2.setColor(Theme.CAPSULE_GRAY);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, new float[]{4f, 4f}, 0f));
            g2.drawLine(x1, cy, x2, cy);

            drawDrugNode(g2, x1, cy, "Warfarin", Theme.BG_SURFACE_PURE, Theme.BORDER_STRONG, Theme.TEXT_MUTED);
            drawDrugNode(g2, x2, cy, "Aspirin", Theme.BG_SURFACE_PURE, Theme.BORDER_STRONG, Theme.TEXT_MUTED);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            String tag = "1 HOP • BFS";
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(tag) + 14;
            g2.setColor(Theme.LIME);
            g2.fillRoundRect(cx - tw / 2, cy - 9, tw, 18, 14, 14);
            g2.setColor(Theme.CHARCOAL);
            g2.drawString(tag, cx - fm.stringWidth(tag) / 2, cy + 4);

            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_MUTED);
            String hint = "Add medicines or call patient to trace BFS shortest path";
            FontMetrics fmh = g2.getFontMetrics();
            g2.drawString(hint, cx - fmh.stringWidth(hint) / 2, h - 7);
        }

        private InteractionEdge findEdge(String a, String b) {
            for (int i = 0; i < edges.length; i++) {
                InteractionEdge e = edges[i];
                if ((e.getDrugA().equalsIgnoreCase(a) && e.getDrugB().equalsIgnoreCase(b))
                        || (e.getDrugA().equalsIgnoreCase(b) && e.getDrugB().equalsIgnoreCase(a))) {
                    return e;
                }
            }
            return null;
        }

        private boolean isNodeInSeverity(String ing, String sev) {
            for (int i = 0; i < edges.length; i++) {
                InteractionEdge e = edges[i];
                if (sev.equalsIgnoreCase(e.getSeverity())
                        && (e.getDrugA().equalsIgnoreCase(ing) || e.getDrugB().equalsIgnoreCase(ing))) {
                    return true;
                }
            }
            return false;
        }

        private boolean isNodeInAnyEdge(String ing) {
            for (int i = 0; i < edges.length; i++) {
                InteractionEdge e = edges[i];
                if (e.getDrugA().equalsIgnoreCase(ing) || e.getDrugB().equalsIgnoreCase(ing)) {
                    return true;
                }
            }
            return false;
        }
    }

    // ==================== 5. SALES REVENUE WAVE CHART (TEMPLATE ACID-LIME WAVE STYLE) ====================
    public static class RevenueAreaChart extends JPanel {
        private SaleRecord[] sales = new SaleRecord[0];

        public RevenueAreaChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(380, 155));
        }

        public void updateData(SaleRecord[] chronologicalSales) {
            this.sales = chronologicalSales != null ? chronologicalSales : new SaleRecord[0];
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            setupHQ(g2);

            int w = getWidth();
            int h = getHeight();
            int padL = 46;
            int padR = 26;
            int padT = 22;
            int padB = 26;
            int chartW = Math.max(40, w - padL - padR);
            int chartH = Math.max(40, h - padT - padB);
            int plotInset = 24;
            int plotW = Math.max(20, chartW - plotInset * 2);

            double maxAmt = 20.0;
            for (int i = 0; i < sales.length; i++) {
                if (sales[i].getTotalAmount() > maxAmt) {
                    maxAmt = sales[i].getTotalAmount();
                }
            }
            maxAmt = Math.ceil(maxAmt / 10.0) * 10.0;

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int step = 0; step <= 3; step++) {
                int gy = padT + chartH - (int) (chartH * (step / 3.0));
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, step == 0 ? null : new float[]{3f, 3f}, 0f));
                g2.drawLine(padL, gy, padL + chartW, gy);

                String lbl = "$" + (int) Math.round(maxAmt * (step / 3.0));
                g2.setColor(Theme.TEXT_MUTED);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(lbl, padL - fm.stringWidth(lbl) - 6, gy + 4);
            }

            int n = sales.length;
            if (n == 0) {
                g2.dispose();
                return;
            }

            int[] xs = new int[n];
            int[] ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = n == 1 ? padL + chartW / 2 : padL + plotInset + (int) Math.round(plotW * ((double) i / (n - 1)));
                ys[i] = padT + chartH - (int) Math.round(chartH * (sales[i].getTotalAmount() / maxAmt));
            }

            if (n >= 2) {
                Polygon area = new Polygon();
                area.addPoint(xs[0], padT + chartH);
                for (int i = 0; i < n; i++) {
                    area.addPoint(xs[i], ys[i]);
                }
                area.addPoint(xs[n - 1], padT + chartH);
                g2.setPaint(new GradientPaint(0, padT, new Color(230, 255, 42, 110),
                        0, padT + chartH, new Color(141, 143, 137, 15)));
                g2.fillPolygon(area);

                GeneralPath path = new GeneralPath();
                path.moveTo(xs[0], ys[0]);
                for (int i = 1; i < n; i++) {
                    int mx = (xs[i - 1] + xs[i]) / 2;
                    path.curveTo(mx, ys[i - 1], mx, ys[i], xs[i], ys[i]);
                }
                g2.setColor(Theme.CHARCOAL);
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(path);
            }

            for (int i = 0; i < n; i++) {
                g2.setColor(Theme.LIME);
                g2.fillOval(xs[i] - 5, ys[i] - 5, 10, 10);
                g2.setColor(Theme.CHARCOAL);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(xs[i] - 5, ys[i] - 5, 10, 10);

                String amt = String.format("$%.2f", sales[i].getTotalAmount());
                g2.setFont(Theme.FONT_SMALL_BOLD);
                FontMetrics fma = g2.getFontMetrics();
                int pw = fma.stringWidth(amt) + 12;
                g2.setColor(Theme.CHARCOAL);
                g2.fillRoundRect(xs[i] - pw / 2, ys[i] - 25, pw, 17, 14, 14);
                g2.setColor(Color.WHITE);
                g2.drawString(amt, xs[i] - fma.stringWidth(amt) / 2, ys[i] - 13);

                String inv = sales[i].getInvoiceId();
                g2.setFont(new Font("Consolas", Font.BOLD, 11));
                g2.setColor(Theme.TEXT_MUTED);
                FontMetrics fmi = g2.getFontMetrics();
                g2.drawString(inv, xs[i] - fmi.stringWidth(inv) / 2, padT + chartH + 17);
            }

            g2.dispose();
        }
    }

    // ==================== 6. BIG-O BENCHMARK SPEED BAR CHART (AUDIT) ====================
    public static class BenchmarkSpeedChart extends JPanel {
        private PharmacyEngine.BenchmarkRow[] rows = new PharmacyEngine.BenchmarkRow[0];

        public BenchmarkSpeedChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(480, 155));
        }

        public void updateData(PharmacyEngine.BenchmarkRow[] rows) {
            this.rows = rows != null ? rows : new PharmacyEngine.BenchmarkRow[0];
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            setupHQ(g2);

            int w = getWidth();
            int h = getHeight();
            int padL = 12;
            int padR = 12;
            int padT = 22;
            int padB = 36;
            int chartW = Math.max(40, w - padL - padR);
            int chartH = Math.max(40, h - padT - padB);

            int n = rows.length;
            if (n == 0) {
                g2.dispose();
                return;
            }

            double maxLog = 1.0;
            for (int i = 0; i < n; i++) {
                double lg = Math.log10(Math.max(10.0, rows[i].getDurationNs()));
                if (lg > maxLog) {
                    maxLog = lg;
                }
            }

            g2.setColor(Theme.BORDER);
            g2.drawLine(padL, padT + chartH, padL + chartW, padT + chartH);

            int slotW = chartW / n;
            int barW = Math.min(28, Math.max(12, slotW - 10));
            String[] shortLabels = {"DynList", "MinHeap", "Merge", "BinSrch", "HashTbl", "Stack", "CircQ", "DLL", "BFS", "Topo", "Dijkstra"};

            for (int i = 0; i < n; i++) {
                double lg = Math.log10(Math.max(10.0, rows[i].getDurationNs()));
                int barH = Math.max(10, (int) Math.round((lg / maxLog) * chartH));
                int bx = padL + i * slotW + (slotW - barW) / 2;
                int by = padT + chartH - barH;

                String bigO = rows[i].getBigO();
                Color barCol = bigO.contains("O(1)") ? Theme.CHARCOAL
                        : (bigO.contains("log n") ? Theme.CAPSULE_GRAY : Theme.SHELL_DARK);

                g2.setColor(barCol);
                g2.fillRoundRect(bx, by, barW, barH, 10, 10);
                if (bigO.contains("O(1)")) {
                    g2.setColor(Theme.LIME);
                    g2.fillRoundRect(bx + 3, by + 3, barW - 6, 5, 4, 4);
                }

                long ns = rows[i].getDurationNs();
                String valStr = ns >= 1_000_000 ? String.format("%.1fms", ns / 1_000_000.0)
                        : (ns >= 1000 ? (ns / 1000) + "µs" : ns + "ns");
                g2.setFont(new Font("Consolas", Font.BOLD, 10));
                g2.setColor(Theme.TEXT_PRIMARY);
                FontMetrics fmv = g2.getFontMetrics();
                g2.drawString(valStr, bx + (barW - fmv.stringWidth(valStr)) / 2, by - 5);

                String lbl = i < shortLabels.length ? shortLabels[i] : ("D" + (i + 1));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.setColor(Theme.TEXT_SECONDARY);
                FontMetrics fml = g2.getFontMetrics();
                g2.drawString(lbl, bx + (barW - fml.stringWidth(lbl)) / 2, padT + chartH + 15);

                String oTag = bigO.contains("O(1)") ? "O(1)" : (bigO.contains("V+E") && bigO.contains("log") ? "E log V"
                        : (bigO.contains("n log") ? "n log n" : (bigO.contains("log") ? "log n" : "V+E")));
                g2.setFont(new Font("Consolas", Font.BOLD, 10));
                g2.setColor(Theme.TEXT_MUTED);
                FontMetrics fmo = g2.getFontMetrics();
                g2.drawString(oTag, bx + (barW - fmo.stringWidth(oTag)) / 2, padT + chartH + 29);
            }

            g2.dispose();
        }
    }

    // ==================== 7. WARM-STONE STYLIZED VECTOR DIJKSTRA ROUTE MAP ====================
    /**
     * Interactive custom Graphics2D demo city & pharmacy district map styled in the exact
     * Organic Warm-Stone + Acid-Lime + Charcoal aesthetic. Clicking any node recalculates Dijkstra live!
     */
    public static class RouteMapPanel extends JPanel {
        public interface NodeClickListener {
            void onLocationClicked(int nodeId);
        }

        private PharmacyRouteGraph graph;
        private PharmacyRouteGraph.DijkstraResult result;
        private NodeClickListener clickListener;
        private int hoveredNodeId = -1;

        public RouteMapPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(760, 440));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int hit = hitTestNode(e.getX(), e.getY());
                    if (hit != -1 && clickListener != null) {
                        clickListener.onLocationClicked(hit);
                    }
                }
            });
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int hit = hitTestNode(e.getX(), e.getY());
                    if (hit != hoveredNodeId) {
                        hoveredNodeId = hit;
                        setCursor(Cursor.getPredefinedCursor(hit != -1 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                        repaint();
                    }
                }
            });
        }

        public void setNodeClickListener(NodeClickListener listener) {
            this.clickListener = listener;
        }

        public void updateData(PharmacyRouteGraph graph, PharmacyRouteGraph.DijkstraResult result) {
            this.graph = graph;
            this.result = result;
            repaint();
        }

        private int nodeScreenX(double normX, int w) {
            return 48 + (int) Math.round((w - 96) * normX);
        }

        private int nodeScreenY(double normY, int h) {
            return 46 + (int) Math.round((h - 102) * normY);
        }

        private int hitTestNode(int mx, int my) {
            if (graph == null) {
                return -1;
            }
            PharmacyRouteGraph.LocationNode[] locs = graph.getAllLocations();
            int w = getWidth();
            int h = getHeight();
            for (int i = 0; i < locs.length; i++) {
                int cx = nodeScreenX(locs[i].getNormX(), w);
                int cy = nodeScreenY(locs[i].getNormY(), h);
                int dx = mx - cx;
                int dy = my - cy;
                if (dx * dx + dy * dy <= 24 * 24) {
                    return locs[i].getId();
                }
            }
            return -1;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            setupHQ(g2);

            int w = getWidth();
            int h = getHeight();

            // 1. Stylized Warm-Stone Urban Map Backdrop (blocks, gentle park zones & waterway)
            g2.setColor(new Color(0xEFEFE8));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 20, 20);

            // Subtle architectural city district blocks
            g2.setColor(new Color(0xE6E6DD));
            g2.fillRoundRect(24, 24, (int) (w * 0.24), (int) (h * 0.30), 18, 18);
            g2.fillRoundRect((int) (w * 0.44), 22, (int) (w * 0.22), (int) (h * 0.26), 18, 18);
            g2.fillRoundRect((int) (w * 0.72), (int) (h * 0.44), (int) (w * 0.22), (int) (h * 0.32), 18, 18);
            g2.fillRoundRect(30, (int) (h * 0.62), (int) (w * 0.28), (int) (h * 0.24), 18, 18);

            // Soft organic canal / greenbelt ribbon across district
            GeneralPath river = new GeneralPath();
            river.moveTo(0, h * 0.72);
            river.curveTo(w * 0.28, h * 0.58, w * 0.56, h * 0.90, w, h * 0.66);
            g2.setColor(new Color(0xDFE4DE));
            g2.setStroke(new BasicStroke(24f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(river);

            // Subtle coordinate gridlines
            g2.setColor(new Color(0xE0E0D7));
            g2.setStroke(new BasicStroke(1f));
            for (int gx = 80; gx < w - 40; gx += 95) {
                g2.drawLine(gx, 16, gx, h - 46);
            }
            for (int gy = 70; gy < h - 55; gy += 85) {
                g2.drawLine(16, gy, w - 16, gy);
            }

            if (graph == null) {
                g2.dispose();
                return;
            }

            PharmacyRouteGraph.LocationNode[] locs = graph.getAllLocations();
            PharmacyRouteGraph.RoadEdge[] roads = graph.getAllRoads();
            boolean trafficOn = graph.isTrafficCongestionActive();
            int[] pathIds = (result != null) ? result.getPathNodeIds() : new int[0];

            // 2. Draw all weighted district roads (non-path baseline roads first)
            for (int i = 0; i < roads.length; i++) {
                PharmacyRouteGraph.RoadEdge r = roads[i];
                if (isEdgeOnPath(r.getFromId(), r.getToId(), pathIds)) {
                    continue;
                }
                int x1 = nodeScreenX(locs[r.getFromId()].getNormX(), w);
                int y1 = nodeScreenY(locs[r.getFromId()].getNormY(), h);
                int x2 = nodeScreenX(locs[r.getToId()].getNormX(), w);
                int y2 = nodeScreenY(locs[r.getToId()].getNormY(), h);

                boolean congested = trafficOn && r.isTrafficSensitive();
                if (congested) {
                    g2.setColor(new Color(214, 69, 69, 45));
                    g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x1, y1, x2, y2);
                    g2.setColor(Theme.DANGER);
                    g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                            10f, new float[]{6f, 5f}, 0f));
                    g2.drawLine(x1, y1, x2, y2);
                } else {
                    g2.setColor(new Color(0xD3D3C9));
                    g2.setStroke(new BasicStroke(7.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x1, y1, x2, y2);
                    g2.setColor(new Color(0xF8F8F4));
                    g2.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x1, y1, x2, y2);
                }

                double wt = r.getEffectiveWeight(trafficOn);
                drawWeightTag(g2, (x1 + x2) / 2, (y1 + y2) / 2,
                        congested ? String.format("%.1f km !", wt) : String.format("%.1f km", wt),
                        congested ? Theme.DANGER_BG : Theme.BG_SURFACE_PURE,
                        congested ? Theme.DANGER : Theme.TEXT_MUTED,
                        congested ? Theme.DANGER_BORDER : Theme.BORDER);
            }

            // 3. Draw Dijkstra's Optimal Shortest Path (Acid-Lime Glow Halo + Deep Charcoal Route + Arrows!)
            for (int i = 0; i < pathIds.length - 1; i++) {
                int u = pathIds[i];
                int v = pathIds[i + 1];
                int x1 = nodeScreenX(locs[u].getNormX(), w);
                int y1 = nodeScreenY(locs[u].getNormY(), h);
                int x2 = nodeScreenX(locs[v].getNormX(), w);
                int y2 = nodeScreenY(locs[v].getNormY(), h);

                // Acid-lime outer halo
                g2.setColor(new Color(230, 255, 42, 165));
                g2.setStroke(new BasicStroke(13f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x1, y1, x2, y2);

                // Deep charcoal crisp route core
                g2.setColor(Theme.CHARCOAL);
                g2.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x1, y1, x2, y2);

                // Directional chevron at 32% along edge
                double angle = Math.atan2(y2 - y1, x2 - x1);
                int ax = x1 + (int) ((x2 - x1) * 0.30);
                int ay = y1 + (int) ((y2 - y1) * 0.30);
                drawArrowHead(g2, ax, ay, angle);

                double wt = findRoadWeight(roads, u, v, trafficOn);
                drawWeightTag(g2, (x1 + x2) / 2, (y1 + y2) / 2,
                        String.format("%.1f km", wt), Theme.CHARCOAL, Theme.LIME, null);
            }

            // 4. Draw Location Nodes
            int srcId = result != null ? result.getSourceId() : 0;
            int dstId = result != null ? result.getTargetId() : -1;

            for (int i = 0; i < locs.length; i++) {
                PharmacyRouteGraph.LocationNode node = locs[i];
                int cx = nodeScreenX(node.getNormX(), w);
                int cy = nodeScreenY(node.getNormY(), h);
                boolean isSrc = (node.getId() == srcId);
                boolean isDst = (node.getId() == dstId);
                boolean onPath = isNodeOnPath(node.getId(), pathIds);
                boolean isHover = (node.getId() == hoveredNodeId);

                int r = (isSrc || isDst) ? 17 : (onPath ? 14 : 12);
                if (isHover) {
                    g2.setColor(new Color(37, 39, 38, 30));
                    g2.fillOval(cx - r - 6, cy - r - 6, (r + 6) * 2, (r + 6) * 2);
                }

                if (isSrc) {
                    g2.setColor(new Color(230, 255, 42, 160));
                    g2.fillOval(cx - r - 5, cy - r - 5, (r + 5) * 2, (r + 5) * 2);
                    g2.setColor(Theme.CHARCOAL);
                    g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                    new Theme.VectorIcon(Theme.IconType.CROSS, 14, Color.WHITE).paintIcon(this, g2, cx - 7, cy - 7);
                } else if (isDst) {
                    g2.setColor(new Color(37, 39, 38, 35));
                    g2.fillOval(cx - r - 4, cy - r - 4, (r + 4) * 2, (r + 4) * 2);
                    g2.setColor(Theme.LIME);
                    g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                    g2.setColor(Theme.CHARCOAL);
                    g2.setStroke(new BasicStroke(2.2f));
                    g2.drawOval(cx - r, cy - r, r * 2, r * 2);
                    new Theme.VectorIcon(Theme.IconType.MAP_PIN, 14, Theme.CHARCOAL).paintIcon(this, g2, cx - 7, cy - 7);
                } else if (onPath) {
                    g2.setColor(Theme.BG_SURFACE_PURE);
                    g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                    g2.setColor(Theme.CHARCOAL);
                    g2.setStroke(new BasicStroke(2.2f));
                    g2.drawOval(cx - r, cy - r, r * 2, r * 2);
                    g2.fillOval(cx - 3, cy - 3, 6, 6);
                } else {
                    g2.setColor(Theme.BG_SURFACE_PURE);
                    g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                    g2.setColor(Theme.CAPSULE_GRAY);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawOval(cx - r, cy - r, r * 2, r * 2);
                    if ("PHARMACY".equalsIgnoreCase(node.getCategory())) {
                        g2.setColor(Theme.SUCCESS);
                        g2.fillOval(cx - 3, cy - 3, 6, 6);
                    }
                }

                // Node Label Pill cleanly positioned above or below node
                String lbl = node.getName();
                g2.setFont((isSrc || isDst || onPath) ? Theme.FONT_SMALL_BOLD : Theme.FONT_SMALL);
                FontMetrics fm = g2.getFontMetrics();
                int lw = fm.stringWidth(lbl) + 14;
                int lh = 20;
                int lx = Math.max(8, Math.min(w - lw - 8, cx - lw / 2));
                int ly = (node.getNormY() < 0.25) ? (cy + r + 5) : (cy - r - lh - 5);

                g2.setColor((isSrc || isDst) ? Theme.CHARCOAL : new Color(255, 255, 255, 235));
                g2.fillRoundRect(lx, ly, lw, lh, lh, lh);
                if (!isSrc && !isDst) {
                    g2.setColor(onPath ? Theme.CHARCOAL : Theme.BORDER_STRONG);
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(lx, ly, lw, lh, lh, lh);
                }
                g2.setColor((isSrc || isDst) ? Color.WHITE : Theme.TEXT_PRIMARY);
                g2.drawString(lbl, lx + 7, ly + 14);
            }

            // 5. Top-Right Compass Badge
            int compX = w - 34;
            int compY = 30;
            g2.setColor(Theme.BG_SURFACE_PURE);
            g2.fillOval(compX - 18, compY - 18, 36, 36);
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.drawOval(compX - 18, compY - 18, 36, 36);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(Theme.CHARCOAL);
            g2.drawString("N", compX - 4, compY - 4);
            Polygon needle = new Polygon(
                    new int[]{compX, compX - 4, compX + 4},
                    new int[]{compY - 1, compY + 9, compY + 9}, 3);
            g2.setColor(Theme.DANGER);
            g2.fillPolygon(needle);

            // 6. Bottom Map Legend & Floating Optimal Route Summary Pill
            int barY = h - 32;
            drawLegendDot(g2, 18, barY, Theme.CHARCOAL, "Start (HQ)");
            drawLegendDot(g2, 108, barY, Theme.LIME, "Destination");
            drawLegendDot(g2, 206, barY, Theme.SUCCESS, "Partner Pharmacy");
            if (trafficOn) {
                drawLegendDot(g2, 336, barY, Theme.DANGER, "Traffic Jam");
            }

            if (result != null && pathIds.length >= 2) {
                String sum = String.format("Dijkstra Optimal: %.1f km  •  ~%d min  •  %,d ns",
                        result.getTotalDistanceKm(), result.getEstimatedMinutes(), result.getDurationNs());
                g2.setFont(Theme.FONT_SMALL_BOLD);
                FontMetrics fms = g2.getFontMetrics();
                int sw = fms.stringWidth(sum) + 36;
                int sx = w - sw - 14;
                int sy = h - 36;
                g2.setColor(Theme.CHARCOAL);
                g2.fillRoundRect(sx, sy, sw, 26, 26, 26);
                g2.setColor(Theme.LIME);
                g2.fillOval(sx + 10, sy + 9, 8, 8);
                g2.setColor(Color.WHITE);
                g2.drawString(sum, sx + 24, sy + 17);
            }

            // Crisp border around map
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);
            g2.dispose();
        }

        private void drawLegendDot(Graphics2D g2, int x, int y, Color col, String text) {
            g2.setColor(col);
            g2.fillOval(x, y, 9, 9);
            g2.setColor(Theme.CHARCOAL);
            g2.setStroke(new BasicStroke(0.8f));
            g2.drawOval(x, y, 9, 9);
            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.drawString(text, x + 13, y + 8);
        }

        private void drawArrowHead(Graphics2D g2, int x, int y, double angle) {
            Graphics2D ga = (Graphics2D) g2.create();
            ga.translate(x, y);
            ga.rotate(angle);
            Polygon tri = new Polygon(new int[]{6, -5, -5}, new int[]{0, -5, 5}, 3);
            ga.setColor(Theme.LIME);
            ga.fillPolygon(tri);
            ga.setColor(Theme.CHARCOAL);
            ga.setStroke(new BasicStroke(1.2f));
            ga.drawPolygon(tri);
            ga.dispose();
        }

        private void drawWeightTag(Graphics2D g2, int cx, int cy, String text, Color bg, Color fg, Color border) {
            g2.setFont(new Font("Consolas", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            int pw = fm.stringWidth(text) + 10;
            int ph = 17;
            int px = cx - pw / 2;
            int py = cy - ph / 2;
            g2.setColor(bg);
            g2.fillRoundRect(px, py, pw, ph, ph, ph);
            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(0.9f));
                g2.drawRoundRect(px, py, pw, ph, ph, ph);
            }
            g2.setColor(fg);
            g2.drawString(text, px + 5, py + 12);
        }

        private boolean isEdgeOnPath(int u, int v, int[] path) {
            for (int i = 0; i < path.length - 1; i++) {
                if ((path[i] == u && path[i + 1] == v) || (path[i] == v && path[i + 1] == u)) {
                    return true;
                }
            }
            return false;
        }

        private boolean isNodeOnPath(int id, int[] path) {
            for (int i = 0; i < path.length; i++) {
                if (path[i] == id) {
                    return true;
                }
            }
            return false;
        }

        private double findRoadWeight(PharmacyRouteGraph.RoadEdge[] roads, int u, int v, boolean trafficOn) {
            for (int i = 0; i < roads.length; i++) {
                if ((roads[i].getFromId() == u && roads[i].getToId() == v)
                        || (roads[i].getFromId() == v && roads[i].getToId() == u)) {
                    return roads[i].getEffectiveWeight(trafficOn);
                }
            }
            return 0.0;
        }
    }
}
