package com.ezvisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Alt Manager: add nicknames, click one to log in (offline), x removes it. */
public class AltScreen extends Screen {
    private static final int ROW = 24;
    private final Screen parent;
    private TextFieldWidget input;
    private double scroll;
    private String msg = "";
    private boolean msgOk = true;
    private long msgAt;

    public AltScreen(Screen parent) {
        super(Text.literal("Alt Manager"));
        this.parent = parent;
        AltManager.load();
    }

    private int px() { return width / 2 - 140; }
    private int top() { return 78; }
    private int bottom() { return height - 40; }

    @Override
    protected void init() {
        int cx = width / 2;
        input = new TextFieldWidget(textRenderer, cx - 140, 38, 150, 20, Text.literal("Nickname"));
        input.setMaxLength(16);
        input.setPlaceholder(Text.literal("Nickname"));
        addDrawableChild(input);
        setInitialFocus(input);
        addDrawableChild(ButtonWidget.builder(Text.literal("Add"), b -> addCurrent()).dimensions(cx + 16, 38, 56, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Random"), b -> { input.setText(AltManager.random()); }).dimensions(cx + 76, 38, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close()).dimensions(cx - 50, height - 30, 100, 20).build());
    }

    private void flash(String s, boolean ok) { msg = s; msgOk = ok; msgAt = System.currentTimeMillis(); }

    private void addCurrent() {
        String err = AltManager.add(input.getText());
        if (err == null) { flash("Added " + input.getText().trim(), true); input.setText(""); }
        else flash(err, false);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) && input != null && input.isFocused()) {
            addCurrent();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll -= verticalAmount * ROW;
        clampScroll();
        return true;
    }

    private void clampScroll() {
        double max = Math.max(0, AltManager.ALTS.size() * ROW - (bottom() - top()));
        scroll = Math.max(0, Math.min(max, scroll));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && mx >= px() && mx < px() + 280 && my >= top() && my < bottom()) {
            List<String> l = AltManager.ALTS;
            int i = (int) ((my - top() + scroll) / ROW);
            if (i >= 0 && i < l.size()) {
                String n = l.get(i);
                if (mx >= px() + 280 - 24) { AltManager.remove(n); flash("Removed " + n, true); clampScroll(); }
                else {
                    String err = AltManager.login(n);
                    if (err == null) flash("Logged in as " + n, true); else flash(err, false);
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        int cx = width / 2;
        Draw.textC(c, "Alt Manager", cx, 12, 0xFFFFFFFF);
        Draw.textC(c, "Account: " + AltManager.current(), cx, 24, Theme.cur().accent);

        int x = px(), y0 = top(), y1 = bottom();
        Draw.rrect(c, x - 4, y0 - 4, 288, y1 - y0 + 8, 6, 0x90101018);
        c.enableScissor(x, y0, x + 280, y1);
        List<String> l = AltManager.ALTS;
        String cur = AltManager.current();
        for (int i = 0; i < l.size(); i++) {
            int ry = (int) (y0 + i * ROW - scroll);
            if (ry + ROW < y0 || ry > y1) continue;
            String n = l.get(i);
            boolean hov = mx >= x && mx < x + 280 && my >= Math.max(ry, y0) && my < Math.min(ry + ROW, y1);
            boolean active = n.equals(cur);
            Draw.rrect(c, x, ry + 1, 280, ROW - 2, 5, active ? Draw.alpha(Theme.cur().accent, 70) : hov ? 0xB02B2D3B : 0x90202230);
            Draw.text(c, n, x + 8, ry + 8, 0xFFFFFFFF);
            if (active) Draw.text(c, "active", x + 8 + Draw.w(n) + 8, ry + 8, 0xFF7CFF9B);
            boolean xh = hov && mx >= x + 256;
            Draw.textR(c, "x", x + 272, ry + 8, xh ? 0xFFFF6A6A : 0xFF9AA0B0);
        }
        if (l.isEmpty()) Draw.textC(c, "No accounts yet - type a nickname and press Add", cx, y0 + 16, 0xFF9AA0B0);
        c.disableScissor();

        if (!msg.isEmpty() && System.currentTimeMillis() - msgAt < 4000)
            Draw.textC(c, msg, cx, 64, msgOk ? 0xFF7CFF9B : 0xFFFF6A6A);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
