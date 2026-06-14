package com.holocomm.ar;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.holocomm.announcements.Announcement;
import com.holocomm.models.ARInfoNode;
import com.holocomm.models.AirQualityInfo;
import com.holocomm.navigation.ActiveNavigation;

import java.util.ArrayList;
import java.util.List;

/**
 * AROverlayView — REAL-TIME VERSION
 *
 * Navigation arrow angle = gpsBearing − compassAzimuth (recalculated every frame)
 * No hardcoded angles. Arrow updates live as user moves or rotates phone.
 */
public class AROverlayView extends View {

    public static final int MODE_NAVIGATION = 0;
    public static final int MODE_INFO       = 1;
    public static final int MODE_ALERT      = 2;
    public static final int MODE_SCAN       = 3;

    // State
    private int    currentMode   = MODE_NAVIGATION;
    private double userLat = 0, userLng = 0;
    private float  compassAzimuth = 0f;
    private String detectedText   = "";
    private String areaName       = "";
    private AirQualityInfo aqiInfo = null;
    private ActiveNavigation activeNav = null;
    private boolean showArrived = false;

    private final List<ARInfoNode>    infoNodes     = new ArrayList<>();
    private final List<Announcement>  announcements = new ArrayList<>();
    private int  annIdx = 0;
    private long lastAnnSwitch = 0;
    private static final long ANN_INTERVAL = 5000L;

    // Animation
    private float scanY = 0f; private boolean scanDown = true;
    private float alertPulse = 0f; private boolean pulsing = true;
    private float arrowScale = 1f; private boolean scalingUp = false;

    // Paints (allocated once)
    private Paint arrowOutline, arrowFill, arrowGlow;
    private Paint infoBg, infoTitle, infoDetail;
    private Paint hudLine, hudText;
    private Paint scanLine, scanCorner, scanBorder, scanGlow;
    private Paint alertOverlay, alertBg, alertTitle, alertSub;
    private Paint compassBg, needleN, needleS, compassLabel, compassNorth;
    private Paint annBg, annTitle, annBody;
    private Paint pillBg, pillText;
    private Paint arrivedBg, arrivedText;

    private Typeface bold, mono;
    private final RectF rect = new RectF();
    private final Path  path = new Path();

    public AROverlayView(Context context) { super(context); init(); }
    public AROverlayView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        setLayerType(LAYER_TYPE_HARDWARE, null);
        bold = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD);
        mono = Typeface.create("monospace", Typeface.NORMAL);
        buildPaints();
    }

    private void buildPaints() {
        arrowOutline = mkStroke(0xFF00E5FF, 5f);
        arrowFill    = mkFill(0x3300E5FF);
        arrowGlow    = mkStroke(0x4400E5FF, 20f);
        arrowGlow.setMaskFilter(new BlurMaskFilter(20f, BlurMaskFilter.Blur.NORMAL));

        infoBg    = mkFill(0xDD0D1B2A);
        infoTitle = mkText(0xFF00E5FF, 30f, bold);
        infoDetail = mkText(0xFFCCE5FF, 24f, null);

        hudLine = mkStroke(0x4400E5FF, 1f);
        hudText = mkText(0xFF00E5FF, 22f, mono);

        scanLine   = mkStroke(0xFF00FF88, 2.5f);
        scanCorner = mkStroke(0xFF00FF88, 5f);
        scanCorner.setStrokeCap(Paint.Cap.ROUND);
        scanBorder = mkStroke(0x6600FF88, 1.5f);
        scanGlow   = mkFill(0x1100FF88);

        alertOverlay = mkFill(0x22FF0000);
        alertBg      = mkFill(0xEE0A0005);
        alertTitle   = mkText(0xFFFF1744, 38f, bold);
        alertTitle.setTextAlign(Paint.Align.CENTER);
        alertSub     = mkText(0xFFFF8A80, 26f, null);
        alertSub.setTextAlign(Paint.Align.CENTER);

        compassBg    = mkFill(0xBB0A1520);
        needleN      = mkStroke(0xFFFF1744, 4f);
        needleN.setStrokeCap(Paint.Cap.ROUND);
        needleS      = mkStroke(0x99FFFFFF, 3f);
        needleS.setStrokeCap(Paint.Cap.ROUND);
        compassLabel = mkText(0xFFFFFFFF, 20f, bold);
        compassLabel.setTextAlign(Paint.Align.CENTER);
        compassNorth = mkText(0xFFFF1744, 20f, bold);
        compassNorth.setTextAlign(Paint.Align.CENTER);

        annBg    = mkFill(0xEE001020);
        annTitle = mkText(0xFF00E5FF, 28f, bold);
        annBody  = mkText(0xFFCCE5FF, 22f, null);

        pillBg   = mkFill(0xFF00E5FF);
        pillText = mkText(0xFF000000, 26f, bold);
        pillText.setTextAlign(Paint.Align.CENTER);

        arrivedBg   = mkFill(0xCC00E676);
        arrivedText = mkText(0xFF003300, 36f, bold);
        arrivedText.setTextAlign(Paint.Align.CENTER);
    }

    // ── Public setters ─────────────────────────────────────────────────────

    public void setMode(int mode) { currentMode = mode; postInvalidate(); }

    /** Primary update: real GPS + compass. Recalculates nav arrow instantly. */
    public void updateLocationData(double lat, double lng, float azimuth) {
        userLat        = lat;
        userLng        = lng;
        compassAzimuth = azimuth;
        if (activeNav != null) {
            activeNav.update(lat, lng, azimuth);   // Haversine recalc
            showArrived = activeNav.isArrived();
        }
        postInvalidate();
    }

    public void startNavigation(ActiveNavigation nav) {
        activeNav   = nav;
        showArrived = false;
        currentMode = MODE_NAVIGATION;
        postInvalidate();
    }

    public void stopNavigation() { activeNav = null; showArrived = false; postInvalidate(); }
    public void updateDetectedText(String t) { detectedText = t; postInvalidate(); }
    public void updateAreaName(String name) { areaName = name != null ? name : ""; postInvalidate(); }
    public void updateAQI(AirQualityInfo info) { aqiInfo = info; postInvalidate(); }
    public void setInfoNodes(List<ARInfoNode> nodes) { infoNodes.clear(); if (nodes != null) infoNodes.addAll(nodes); postInvalidate(); }
    public void setAnnouncements(List<Announcement> list) { announcements.clear(); if (list != null) announcements.addAll(list); annIdx = 0; postInvalidate(); }

    // ── Draw ───────────────────────────────────────────────────────────────

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        tick();

        drawHUD(canvas, w, h);

        switch (currentMode) {
            case MODE_NAVIGATION: drawNav(canvas, w, h);   break;
            case MODE_INFO:       drawInfo(canvas, w, h);  break;
            case MODE_ALERT:      drawAlert(canvas, w, h); break;
            case MODE_SCAN:       drawScan(canvas, w, h);  break;
        }

        if (currentMode != MODE_ALERT && !announcements.isEmpty())
            drawAnnouncement(canvas, w, h);

        if (showArrived) drawArrived(canvas, w, h);

        drawCompass(canvas, w, h);
        drawLocationBar(canvas, w, h);

        postInvalidateDelayed(16);
    }

    // ── HUD ────────────────────────────────────────────────────────────────
    private void drawHUD(Canvas canvas, int w, int h) {
        float i = 52f, cl = 30f;
        corner(canvas, i,     i,     cl, cl,  1,  1);
        corner(canvas, w - i, i,     cl, cl, -1,  1);
        corner(canvas, i,     h - i, cl, cl,  1, -1);
        corner(canvas, w - i, h - i, cl, cl, -1, -1);
        float cx = w / 2f, cy = h / 2f;
        canvas.drawLine(cx - 16, cy, cx + 16, cy, hudLine);
        canvas.drawLine(cx, cy - 16, cx, cy + 16, hudLine);
    }

    private void corner(Canvas canvas, float x, float y, float lx, float ly, int sx, int sy) {
        canvas.drawLine(x, y, x + sx * lx, y, hudLine);
        canvas.drawLine(x, y, x, y + sy * ly, hudLine);
    }

    // ── NAVIGATION MODE ────────────────────────────────────────────────────
    private void drawNav(Canvas canvas, int w, int h) {
        if (activeNav == null) {
            drawPrompt(canvas, w, h);
        } else {
            drawArrow(canvas, w / 2f, h / 2f - 70f, activeNav.getScreenAngle());
            drawNavLabel(canvas, w / 2f, h / 2f + 80f,
                    activeNav.getDestination().getCategoryIcon() + " " + activeNav.getDestination().getName(),
                    activeNav.getFormattedDistance(), w);
        }
        for (ARInfoNode n : infoNodes)
            drawBubble(canvas, n.title, n.detail, w * n.xRatio, h * n.yRatio);
    }

    /** Real GPS-driven arrow. screenAngle = gpsBearing − azimuth. */
    private void drawArrow(Canvas canvas, float cx, float cy, float screenAngle) {
        canvas.save();
        canvas.rotate(screenAngle, cx, cy);

        float len = 85f * arrowScale, hw = 24f;
        path.reset();
        path.moveTo(cx, cy - len);
        path.lineTo(cx - hw, cy + 5);
        path.lineTo(cx - hw * 0.44f, cy + 5);
        path.lineTo(cx - hw * 0.44f, cy + len * 0.5f);
        path.lineTo(cx + hw * 0.44f, cy + len * 0.5f);
        path.lineTo(cx + hw * 0.44f, cy + 5);
        path.lineTo(cx + hw, cy + 5);
        path.close();

        canvas.drawPath(path, arrowGlow);
        canvas.drawPath(path, arrowFill);
        canvas.drawPath(path, arrowOutline);
        canvas.restore();
    }

    private void drawNavLabel(Canvas canvas, float cx, float labelY,
            String label, String dist, int w) {
        float bw = Math.min(w * 0.82f, 420f), bh = 86f;
        float bx = cx - bw / 2f;
        rect.set(bx, labelY, bx + bw, labelY + bh);
        canvas.drawRoundRect(rect, 14f, 14f, infoBg);
        canvas.drawRoundRect(bx, labelY, bx + 5f, labelY + bh, 3f, 3f, mkFill(0xFF00E5FF));

        infoTitle.setTextAlign(Paint.Align.LEFT);
        infoTitle.setTextSize(28f);
        canvas.drawText(label, bx + 14f, labelY + 36f, infoTitle);

        float pw = 106f, ph = 34f;
        float px = bx + bw - pw - 10f, py = labelY + (bh - ph) / 2f;
        rect.set(px, py, px + pw, py + ph);
        canvas.drawRoundRect(rect, 17f, 17f, pillBg);
        canvas.drawText(dist, px + pw / 2f, py + ph * 0.68f, pillText);
    }

    private void drawPrompt(Canvas canvas, int w, int h) {
        Paint p1 = mkText(0xFF00E5FF, 28f, bold); p1.setTextAlign(Paint.Align.CENTER);
        Paint p2 = mkText(0xFFAAAAFF, 22f, null); p2.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("📷  Point camera at any sign", w / 2f, h / 2f - 20f, p1);
        canvas.drawText("HoloComm will auto-navigate", w / 2f, h / 2f + 22f, p2);
    }

    // ── INFO MODE ──────────────────────────────────────────────────────────
    private void drawInfo(Canvas canvas, int w, int h) {
        for (ARInfoNode n : infoNodes)
            drawBubble(canvas, n.title, n.detail, w * n.xRatio, h * n.yRatio);
        if (aqiInfo != null) drawAQI(canvas, 14f, h * 0.55f);
    }

    private void drawBubble(Canvas canvas, String title, String detail, float cx, float cy) {
        float bw = 265f, bh = 90f;
        float bx = cx - bw / 2f, by = cy - bh / 2f;
        rect.set(bx + 3, by + 3, bx + bw + 3, by + bh + 3);
        canvas.drawRoundRect(rect, 14f, 14f, mkFill(0x44000000));
        rect.set(bx, by, bx + bw, by + bh);
        canvas.drawRoundRect(rect, 14f, 14f, infoBg);
        canvas.drawRoundRect(bx, by, bx + 4f, by + bh, 2f, 2f, mkFill(0xFF00E5FF));
        infoTitle.setTextAlign(Paint.Align.LEFT); infoTitle.setTextSize(26f);
        canvas.drawText(title, bx + 12f, by + 30f, infoTitle);
        infoDetail.setTextAlign(Paint.Align.LEFT);
        String[] lines = detail.split("\n");
        canvas.drawText(lines[0], bx + 12f, by + 58f, infoDetail);
        if (lines.length > 1) canvas.drawText(lines[1], bx + 12f, by + 80f, infoDetail);
        canvas.drawCircle(cx, cy, 5f, mkFill(0xFF00E5FF));
    }

    private void drawAQI(Canvas canvas, float x, float y) {
        float cw = 230f, ch = 76f;
        rect.set(x, y, x + cw, y + ch);
        canvas.drawRoundRect(rect, 12f, 12f, infoBg);
        int col = aqiInfo.aqi <= 50 ? 0xFF00E676 : aqiInfo.aqi <= 100 ? 0xFFFFE600 : 0xFFFF9100;
        canvas.drawRoundRect(x, y, x + 4f, y + ch, 2f, 2f, mkFill(col));
        Paint tp = mkText(col, 24f, bold);
        canvas.drawText(String.format("AQI %.0f · %s", aqiInfo.aqi, aqiInfo.getAQILabel()), x + 12f, y + 28f, tp);
        Paint tp2 = mkText(0xFFCCCCCC, 20f, null);
        canvas.drawText(String.format("PM2.5 %.1f  Temp %.0f°C", aqiInfo.pm25, aqiInfo.tempC), x + 12f, y + 56f, tp2);
    }

    // ── ALERT MODE ─────────────────────────────────────────────────────────
    private void drawAlert(Canvas canvas, int w, int h) {
        int a = (int)(0x22 + 0x22 * alertPulse);
        alertOverlay.setColor((a << 24) | 0x000020);
        canvas.drawRect(0, 0, w, h, alertOverlay);

        float bh = 170f, by = h * 0.28f;
        rect.set(0, by, w, by + bh);
        canvas.drawRect(rect, alertBg);
        Paint border = mkStroke(0xFFFF1744, 3f);
        canvas.drawLine(0, by, w, by, border);
        canvas.drawLine(0, by + bh, w, by + bh, border);

        canvas.drawText("🚨 EMERGENCY ALERT", w / 2f, by + 52f, alertTitle);
        canvas.drawText("Follow evacuation route below", w / 2f, by + 92f, alertSub);
        canvas.drawText("Exit via Staircase B → East Wing", w / 2f, by + 130f, alertSub);

        drawEvacPath(canvas, w, h);
    }

    private void drawEvacPath(Canvas canvas, int w, int h) {
        Paint pp = mkStroke(0xFFFF6600, 6f);
        float offset = (System.currentTimeMillis() / 40f) % 33f;
        pp.setPathEffect(new DashPathEffect(new float[]{22f, 11f}, offset));
        Path ep = new Path();
        float sx = w / 2f, sy = h * 0.72f;
        ep.moveTo(sx, sy); ep.lineTo(sx + 110f, sy - 55f); ep.lineTo(w - 65f, sy - 45f);
        canvas.drawPath(ep, pp);

        Paint lp = mkText(0xFFFF6600, 22f, bold); lp.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("→  EXIT EAST · 30 m", w / 2f + 50f, sy + 28f, lp);
    }

    // ── SCAN MODE ──────────────────────────────────────────────────────────
    private void drawScan(Canvas canvas, int w, int h) {
        float l = 65f, r = w - 65f, t = h * 0.18f, b = h * 0.76f, cl = 40f;
        rect.set(l, t, r, b);
        canvas.drawRoundRect(rect, 5f, 5f, scanBorder);

        sc(canvas, l, t,  cl,  1,  1);
        sc(canvas, r, t,  cl, -1,  1);
        sc(canvas, l, b,  cl,  1, -1);
        sc(canvas, r, b,  cl, -1, -1);

        float sy2 = t + scanY * (b - t);
        LinearGradient g = new LinearGradient(l, sy2, r, sy2,
                new int[]{0x0000FF88, 0xFF00FF88, 0x0000FF88}, null, Shader.TileMode.CLAMP);
        scanLine.setShader(g);
        canvas.drawLine(l, sy2, r, sy2, scanLine);

        rect.set(l, sy2 - 16f, r, sy2 + 16f);
        canvas.drawRect(rect, scanGlow);

        if (!detectedText.isEmpty()) {
            String preview = detectedText.length() > 36 ? detectedText.substring(0, 36) + "…" : detectedText;
            float ty = b + 50f;
            rect.set(l, ty - 32f, r, ty + 20f);
            canvas.drawRoundRect(rect, 8f, 8f, mkFill(0xCC001A0D));
            Paint tp = mkText(0xFF00FF88, 24f, bold); tp.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("🔍  " + preview, (l + r) / 2f, ty, tp);
        }
    }

    private void sc(Canvas canvas, float x, float y, float len, int sx, int sy) {
        canvas.drawLine(x, y, x + sx * len, y, scanCorner);
        canvas.drawLine(x, y, x, y + sy * len, scanCorner);
    }

    // ── ANNOUNCEMENT ───────────────────────────────────────────────────────
    private void drawAnnouncement(Canvas canvas, int w, int h) {
        long now = System.currentTimeMillis();
        if (now - lastAnnSwitch > ANN_INTERVAL) {
            annIdx = (annIdx + 1) % Math.max(announcements.size(), 1);
            lastAnnSwitch = now;
        }
        Announcement ann = announcements.get(annIdx);
        int col = ann.getBorderColor();

        float bh = 96f, by = h - bh - 76f, bx = 12f, bw = w - 24f;
        rect.set(bx, by, bx + bw, by + bh);
        canvas.drawRoundRect(rect, 12f, 12f, annBg);
        canvas.drawLine(bx, by, bx + bw, by, mkStroke(col, 3f));

        annTitle.setColor(col); annTitle.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(ann.getTypeIcon() + "  " + ann.getTitle(), bx + 12f, by + 34f, annTitle);
        annBody.setTextAlign(Paint.Align.LEFT);
        String body = ann.getBody().length() > 54 ? ann.getBody().substring(0, 54) + "…" : ann.getBody();
        canvas.drawText(body, bx + 12f, by + 68f, annBody);

        int total = announcements.size();
        if (total > 1) {
            for (int d = 0; d < total; d++) {
                canvas.drawCircle(bx + bw - total * 14f + d * 14f, by + 10f, 4f,
                        mkFill(d == annIdx ? col : 0x44FFFFFF));
            }
        }
    }

    // ── COMPASS ────────────────────────────────────────────────────────────
    private void drawCompass(Canvas canvas, int w, int h) {
        float cx = w - 85f, cy = 95f, r = 48f;
        canvas.drawCircle(cx, cy, r, compassBg);

        double rad = Math.toRadians(compassAzimuth);
        float nx = cx + (float) Math.sin(rad)  * (r - 11f);
        float ny = cy - (float) Math.cos(rad)  * (r - 11f);
        float sx2 = cx - (float) Math.sin(rad) * (r - 18f);
        float sy2 = cy + (float) Math.cos(rad) * (r - 18f);
        canvas.drawLine(cx, cy, nx, ny, needleN);
        canvas.drawLine(cx, cy, sx2, sy2, needleS);
        canvas.drawCircle(cx, cy, 4f, mkFill(0xFFFFFFFF));

        canvas.drawText("N", cx, cy - r + 20f, compassNorth);
        canvas.drawText("S", cx, cy + r - 3f,  compassLabel);
        canvas.drawText("E", cx + r - 7f, cy + 7f, compassLabel);
        canvas.drawText("W", cx - r + 7f, cy + 7f, compassLabel);

        Paint bp = mkText(0xFF00E5FF, 16f, mono); bp.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(String.format("%.0f°", compassAzimuth), cx, cy + r + 18f, bp);
    }

    // ── LOCATION BAR ───────────────────────────────────────────────────────
    private void drawLocationBar(Canvas canvas, int w, int h) {
        String txt = areaName.isEmpty()
                ? String.format("📍 %.4f°N  %.4f°E", userLat, userLng)
                : "📍 " + areaName + String.format("  %.4f°N %.4f°E", userLat, userLng);
        canvas.drawText(txt, 58f, h - 84f, hudText);
    }

    // ── ARRIVED ────────────────────────────────────────────────────────────
    private void drawArrived(Canvas canvas, int w, int h) {
        float cw = w * 0.82f, ch = 96f;
        float cx = (w - cw) / 2f, cy = h * 0.38f;
        rect.set(cx, cy, cx + cw, cy + ch);
        canvas.drawRoundRect(rect, 18f, 18f, arrivedBg);
        canvas.drawText("✅  YOU HAVE ARRIVED!", cx + cw / 2f, cy + 40f, arrivedText);
        if (activeNav != null) {
            Paint sp = mkText(0xFF003300, 24f, null); sp.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(activeNav.getDestination().getName(), cx + cw / 2f, cy + 74f, sp);
        }
    }

    // ── ANIMATION ──────────────────────────────────────────────────────────
    private void tick() {
        // Scan
        if (scanDown) { scanY += 0.006f; if (scanY >= 1f) { scanY = 1f; scanDown = false; } }
        else          { scanY -= 0.006f; if (scanY <= 0f) { scanY = 0f; scanDown = true; } }
        // Alert pulse
        if (pulsing) { alertPulse += 0.04f; if (alertPulse >= 1f) { alertPulse = 1f; pulsing = false; } }
        else         { alertPulse -= 0.04f; if (alertPulse <= 0f) { alertPulse = 0f; pulsing = true; } }
        // Arrow scale
        if (scalingUp) { arrowScale += 0.018f; if (arrowScale >= 1.12f) { arrowScale = 1.12f; scalingUp = false; } }
        else           { arrowScale -= 0.018f; if (arrowScale <= 0.90f) { arrowScale = 0.90f; scalingUp = true; } }
    }

    // ── Paint helpers ──────────────────────────────────────────────────────
    private Paint mkFill(int c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setStyle(Paint.Style.FILL); p.setColor(c); return p;
    }
    private Paint mkStroke(int c, float w) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setStyle(Paint.Style.STROKE); p.setColor(c); p.setStrokeWidth(w); return p;
    }
    private Paint mkText(int c, float s, Typeface tf) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setColor(c); p.setTextSize(s);
        if (tf != null) p.setTypeface(tf); return p;
    }
}
