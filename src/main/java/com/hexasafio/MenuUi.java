package com.hexasafio;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Dibujo comun del menu principal y del menu de pausa (cabecera + logo + botones). */
final class MenuUi {
    private MenuUi() {}

    static final UiTex LOGO   = UiTex.of("textures/gui/logo.png");
    static final UiTex HEADER = UiTex.of("textures/gui/estudio.png");
    static final UiTex OPTIONS_BG = UiTex.of("options_bg.jpg");

    // proporciones de los PNG
    static final int LOGO_W = 1100, LOGO_H = 465;
    static final int HEADER_W = 556, HEADER_H = 101;

    static final class Btn {
        final UiTex tex;
        int tw = 1, th = 1;
        final Runnable action;
        float hover = 0f;
        int x, y, w, h;

        Btn(String png, Runnable action) {
            this.tex = UiTex.of("textures/gui/" + png + ".png");
            this.action = action;
        }

        boolean contains(double mx, double my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }

    /** Dibuja una imagen en el rectangulo (x,y,w,h) en coordenadas GUI, nitida a pixeles reales. */
    static void drawTex(DrawContext ctx, MinecraftClient mc, UiTex t, int x, int y, int w, int h) {
        double sc = mc.getWindow().getScaleFactor();
        int pw = (int) Math.round(w * sc);
        int ph = (int) Math.round(h * sc);
        Identifier id = t.get(mc, pw, ph);
        if (id == null) return;
        ctx.drawTexture(id, x, y, w, h, 0, 0, pw, ph, pw, ph);
    }

    /** Imagen a pantalla completa (modo "cubrir"), un poco oscurecida. */
    static void drawCover(DrawContext ctx, MinecraftClient mc, UiTex t, int sw, int sh) {
        if (!t.load(mc)) return;
        double sc = mc.getWindow().getScaleFactor();
        float ia = (float) t.width() / t.height();
        float sa = (float) sw / sh;
        int dw, dh;
        if (sa > ia) { dw = sw; dh = Math.round(sw / ia); } else { dh = sh; dw = Math.round(sh * ia); }
        int pw = Math.min((int) Math.round(dw * sc), t.width());
        int ph = Math.max(1, Math.round(pw / ia));
        Identifier id = t.get(mc, pw, ph);
        if (id == null) return;
        ctx.drawTexture(id, (sw - dw) / 2, (sh - dh) / 2, dw, dh, 0, 0, pw, ph, pw, ph);
        ctx.fill(0, 0, sw, sh, 0x55000000);
    }

    static void draw(MinecraftClient mc, DrawContext ctx, int width, int height, int mouseX, int mouseY, long now, float fade,
                     float cx, float headerY, float logoTop, float logoWFrac,
                     float[] btnY, float btnHFrac, Btn[] buttons) {
        float cxPx = width * cx;
        ctx.setShaderColor(1f, 1f, 1f, fade);

        // cabecera AXIOM STUDIO + gato
        float hh = height * 0.046f;
        float hw = hh * HEADER_W / HEADER_H;
        drawTex(ctx, mc, HEADER, Math.round(cxPx - hw / 2f), Math.round(height * headerY - hh / 2f),
                Math.round(hw), Math.round(hh));

        // logo
        float logoW = width * logoWFrac;
        float logoH = logoW * LOGO_H / LOGO_W;
        float maxH = height * 0.40f;
        if (logoH > maxH) {
            logoH = maxH;
            logoW = logoH * LOGO_W / LOGO_H;
        }
        float bob = (float) Math.sin(now / 900.0) * 2.5f;
        drawTex(ctx, mc, LOGO, Math.round(cxPx - logoW / 2f), Math.round(height * logoTop + bob),
                Math.round(logoW), Math.round(logoH));

        // botones: todos con el mismo alto de letra
        for (int i = 0; i < buttons.length; i++) {
            Btn b = buttons[i];
            if (!b.tex.load(mc)) continue;
            b.tw = b.tex.width();
            b.th = b.tex.height();
            float bh = height * btnHFrac;
            float bw = bh * b.tw / b.th;
            if (bw > width * 0.6f) {          // pantallas muy angostas
                bw = width * 0.6f;
                bh = bw * b.th / b.tw;
            }
            b.w = Math.round(bw);
            b.h = Math.round(bh);
            b.x = Math.round(cxPx - b.w / 2f);
            b.y = Math.round(height * btnY[i] - b.h / 2f);

            boolean over = b.contains(mouseX, mouseY);
            b.hover += ((over ? 1f : 0f) - b.hover) * 0.25f;
            float s = 1f + 0.10f * b.hover;

            ctx.getMatrices().push();
            ctx.getMatrices().translate(b.x + b.w / 2f, b.y + b.h / 2f, 0);
            ctx.getMatrices().scale(s, s, 1f);
            ctx.getMatrices().translate(-b.w / 2f, -b.h / 2f, 0);

            if (b.hover > 0.02f) {   // brillo al pasar el mouse
                ctx.setShaderColor(1f, 1f, 1f, fade * 0.45f * b.hover);
                ctx.getMatrices().push();
                ctx.getMatrices().translate(b.w / 2f, b.h / 2f, 0);
                ctx.getMatrices().scale(1.06f, 1.06f, 1f);
                ctx.getMatrices().translate(-b.w / 2f, -b.h / 2f, 0);
                drawTex(ctx, mc, b.tex, 0, 0, b.w, b.h);
                ctx.getMatrices().pop();
            }
            ctx.setShaderColor(1f, 1f, 1f, fade);
            drawTex(ctx, mc, b.tex, 0, 0, b.w, b.h);
            ctx.getMatrices().pop();
        }
        ctx.setShaderColor(1f, 1f, 1f, 1f);
    }

    static Btn hit(Btn[] buttons, double mx, double my) {
        if (buttons == null) return null;
        for (Btn b : buttons) if (b.contains(mx, my)) return b;
        return null;
    }
}
