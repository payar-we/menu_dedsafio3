package com.hexasafio;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

/** Pantalla de carga de Minecraft: fondo negro/gris con tu foto + logo AXIOM STUDIO + "CARGANDO". */
public final class SplashLogo {
    private SplashLogo() {}

    private static final class Img {
        Identifier id;
        int w, h;
        boolean ok;
    }

    private static final Img BG = new Img();
    private static final Img LOGO = new Img();
    private static final Img LABEL = new Img();
    private static boolean loaded = false;
    private static int screenW = 0, screenH = 0;
    /** true si en este fotograma ya se dibujo el fondo (lo reinicia el mixin al empezar cada fotograma). */
    public static boolean backgroundDrawn = false;

    private static void loadAll(MinecraftClient mc) {
        loaded = true;
        load(mc, BG, "splash/bg.jpg", "splash_bg");
        load(mc, LOGO, "splash/logo.png", "splash_logo");
        load(mc, LABEL, "splash/cargando.png", "splash_label");
    }

    /** Se lee directo del .jar del mod: durante la carga el gestor de recursos aun no esta listo. */
    private static void load(MinecraftClient mc, Img t, String res, String name) {
        try (InputStream in = SplashLogo.class.getResourceAsStream("/assets/hexasafio/" + res)) {
            BufferedImage bi = ImageIO.read(in);
            t.w = bi.getWidth();
            t.h = bi.getHeight();
            int[] argb = bi.getRGB(0, 0, t.w, t.h, null, 0, t.w);
            NativeImage img = new NativeImage(NativeImage.Format.RGBA, t.w, t.h, false);
            for (int y = 0; y < t.h; y++) {
                for (int x = 0; x < t.w; x++) {
                    int p = argb[y * t.w + x];
                    img.setColor(x, y, (p & 0xFF00FF00) | ((p & 0xFF) << 16) | ((p >> 16) & 0xFF));
                }
            }
            t.id = Identifier.of("hexasafio", "dynamic/" + name);
            NativeImageBackedTexture tex = new NativeImageBackedTexture(img);
            mc.getTextureManager().registerTexture(t.id, tex);
            tex.setFilter(true, false);
            t.ok = true;
        } catch (Exception e) {
            System.err.println("[Axiom] No se pudo cargar " + res + ": " + e);
        }
    }

    /** Fondo: tu foto a pantalla completa, oscurecida hacia negro/gris. alpha = transparencia del fundido de Minecraft. */
    public static void drawBackground(DrawContext ctx, int sw, int sh, float alpha) {
        screenW = sw;
        screenH = sh;
        backgroundDrawn = true;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!loaded) loadAll(mc);
        if (!BG.ok) return;

        float ia = (float) BG.w / BG.h;
        float sa = (float) sw / sh;
        int dw, dh;
        if (sa > ia) { dw = sw; dh = Math.round(sw / ia); } else { dh = sh; dw = Math.round(sh * ia); }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        ctx.setShaderColor(1f, 1f, 1f, alpha);
        ctx.drawTexture(BG.id, (sw - dw) / 2, (sh - dh) / 2 - Math.round(dh * 0.04f), dw, dh, 0, 0, BG.w, BG.h, BG.w, BG.h);
        ctx.setShaderColor(1f, 1f, 1f, 1f);

        // oscurecido: gris arriba -> negro abajo
        int top = ((int) (alpha * 0x8C) << 24) | 0x2A2A2A;
        int bottom = ((int) (alpha * 0xE6) << 24) | 0x000000;
        ctx.fillGradient(0, 0, sw, sh, top, bottom);
    }

    /** (x, y, w, h) = mitad izquierda del logo de Mojang; en su lugar dibujamos nuestro logo, mas grande. */
    public static void draw(DrawContext ctx, int x, int y, int w, int h) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!loaded) loadAll(mc);
        int sw = screenW > 0 ? screenW : mc.getWindow().getScaledWidth();
        int sh = screenH > 0 ? screenH : mc.getWindow().getScaledHeight();

        if (LOGO.ok) {
            int dw = Math.min(Math.round(w * 2.6f), Math.round(sw * 0.6f));
            int dh = Math.round(dw * (float) LOGO.h / LOGO.w);
            int cy = Math.round(sh * 0.42f);
            ctx.drawTexture(LOGO.id, (sw - dw) / 2, cy - dh / 2, dw, dh, 0, 0, LOGO.w, LOGO.h, LOGO.w, LOGO.h);
        }
        if (LABEL.ok) {
            int lw = Math.min(Math.round(w * 1.0f), Math.round(sw * 0.3f));
            int lh = Math.round(lw * (float) LABEL.h / LABEL.w);
            int ly = Math.round(sh * 0.60f);
            ctx.drawTexture(LABEL.id, (sw - lw) / 2, ly - lh / 2, lw, lh, 0, 0, LABEL.w, LABEL.h, LABEL.w, LABEL.h);

            // tres puntitos animados
            int active = (int) ((Util.getMeasuringTimeMs() / 350L) % 3L);
            int dotsY = ly + lh / 2 + 6;
            for (int i = 0; i < 3; i++) {
                int dx = sw / 2 - 11 + i * 9;
                ctx.fill(dx, dotsY, dx + 4, dotsY + 4, i == active ? 0xFFFFFFFF : 0x55FFFFFF);
            }
        }
    }
}
