package com.hexasafio.mixin;

import com.hexasafio.SplashLogo;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Pantalla de carga.
 * 1) El fondo rojo de Mojang se cambia por negro/gris + tu foto.
 * 2) El logo de Mojang (dibujado en dos mitades) se cambia por AXIOM STUDIO + "CARGANDO".
 * require = 0: si algun dia no encaja con la version de Minecraft, se queda lo normal (no crashea).
 */
@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {

    /** Al empezar cada fotograma: todavia no se ha dibujado el fondo. */
    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void hexasafio$frameStart(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        SplashLogo.backgroundDrawn = false;
    }

    @Redirect(
        method = "render",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/client/gui/DrawContext;fill(Lnet/minecraft/client/render/RenderLayer;IIIII)V"),
        require = 0
    )
    private void hexasafio$background(DrawContext ctx, RenderLayer layer, int x1, int y1, int x2, int y2, int color) {
        int a = color >>> 24;
        ctx.fill(layer, x1, y1, x2, y2, (a << 24) | 0x0B0B0B);
        SplashLogo.drawBackground(ctx, x2, y2, a / 255f);
    }

    @Redirect(
        method = "render",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIIIFFIIII)V"),
        require = 0
    )
    private void hexasafio$splashLogo(DrawContext ctx, Identifier texture, int x, int y, int w, int h,
                                      float u, float v, int regionW, int regionH, int texW, int texH) {
        if (u < 0f) {
            // Al arrancar el juego Minecraft no dibuja el fondo con fill (solo limpia la pantalla en rojo):
            // en ese caso dibujamos nosotros el fondo negro/gris con la foto.
            if (!SplashLogo.backgroundDrawn) {
                SplashLogo.drawBackground(ctx, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(), 1f);
            }
            SplashLogo.draw(ctx, x, y, w, h);
        }
    }
}
