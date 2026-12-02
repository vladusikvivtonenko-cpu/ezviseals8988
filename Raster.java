package com.ezvisuals;

/**
 * Exact triangle filler built on rectangle fills (real screen pixels).
 * Triangles that share an edge never overlap and never leave a gap (pixel-centre sampling,
 * edges evaluated in a canonical order), so translucent meshes stay clean with no double-blended seams.
 */
public final class Raster {
    public interface Sink { void rect(int x0, int y0, int x1, int y1, int argb); }

    private final Sink sink;
    private final int w, h;
    private boolean occ;
    private int ox0, oy0, ox1, oy1;
    private final double[] ex0 = new double[3], ey0 = new double[3], ex1 = new double[3], ey1 = new double[3];
    private int runY, runH, runX0, runX1, runCol;

    public Raster(Sink sink, int w, int h) { this.sink = sink; this.w = w; this.h = h; }

    /** Pixels inside this rectangle are not drawn (something solid is in front). */
    public void occlude(int x0, int y0, int x1, int y1) { occ = true; ox0 = x0; oy0 = y0; ox1 = x1; oy1 = y1; }
    public void clearOcclusion() { occ = false; }

    public void rect(int x0, int y0, int x1, int y1, int col) {
        x0 = Math.max(0, x0); y0 = Math.max(0, y0); x1 = Math.min(w, x1); y1 = Math.min(h, y1);
        if (x1 <= x0 || y1 <= y0 || (col >>> 24) == 0) return;
        emit(x0, y0, x1, y1, col);
    }

    private void emit(int x0, int y0, int x1, int y1, int col) {
        if (!occ || x1 <= ox0 || x0 >= ox1 || y1 <= oy0 || y0 >= oy1) { sink.rect(x0, y0, x1, y1, col); return; }
        if (y0 < oy0) sink.rect(x0, y0, x1, oy0, col);
        if (y1 > oy1) sink.rect(x0, oy1, x1, y1, col);
        int ya = Math.max(y0, oy0), yb = Math.min(y1, oy1);
        if (x0 < ox0) sink.rect(x0, ya, Math.min(x1, ox0), yb, col);
        if (x1 > ox1) sink.rect(Math.max(x0, ox1), ya, x1, yb, col);
    }

    private void setEdge(int i, double ax, double ay, double bx, double by) {
        if (ay < by || (ay == by && ax <= bx)) { ex0[i] = ax; ey0[i] = ay; ex1[i] = bx; ey1[i] = by; }
        else { ex0[i] = bx; ey0[i] = by; ex1[i] = ax; ey1[i] = ay; }
    }

    private void flush() {
        if (runH > 0) emit(runX0, runY, runX1, runY + runH, runCol);
        runH = 0;
    }

    public void quad(double ax, double ay, double bx, double by, double cx, double cy, double dx, double dy, int col) {
        tri(ax, ay, bx, by, cx, cy, col);
        tri(ax, ay, cx, cy, dx, dy, col);
    }

    public void tri(double ax, double ay, double bx, double by, double cx, double cy, int col) {
        if ((col >>> 24) == 0) return;
        if (!fin(ax) || !fin(ay) || !fin(bx) || !fin(by) || !fin(cx) || !fin(cy)) return;
        double minY = Math.min(ay, Math.min(by, cy)), maxY = Math.max(ay, Math.max(by, cy));
        int y0 = (int) Math.max(0, Math.ceil(minY - 0.5));
        int y1 = (int) Math.min(h, Math.ceil(maxY - 0.5));
        if (y0 >= y1) return;
        setEdge(0, ax, ay, bx, by);
        setEdge(1, bx, by, cx, cy);
        setEdge(2, cx, cy, ax, ay);
        runH = 0;
        for (int y = y0; y < y1; y++) {
            double yc = y + 0.5, lo = Double.POSITIVE_INFINITY, hi = Double.NEGATIVE_INFINITY;
            int n = 0;
            for (int i = 0; i < 3; i++) {
                if (yc >= ey0[i] && yc < ey1[i]) {
                    double x = ex0[i] + (yc - ey0[i]) * (ex1[i] - ex0[i]) / (ey1[i] - ey0[i]);
                    if (x < lo) lo = x;
                    if (x > hi) hi = x;
                    n++;
                }
            }
            int px0 = 0, px1 = 0;
            if (n >= 2) {
                px0 = (int) Math.max(0, Math.min(w, Math.ceil(lo - 0.5)));
                px1 = (int) Math.max(0, Math.min(w, Math.ceil(hi - 0.5)));
            }
            if (px1 > px0) {
                if (runH > 0 && px0 == runX0 && px1 == runX1 && y == runY + runH) runH++;
                else { flush(); runY = y; runH = 1; runX0 = px0; runX1 = px1; runCol = col; }
            } else flush();
        }
        flush();
    }

    private static boolean fin(double v) { return !Double.isNaN(v) && Math.abs(v) < 1e6; }
}
