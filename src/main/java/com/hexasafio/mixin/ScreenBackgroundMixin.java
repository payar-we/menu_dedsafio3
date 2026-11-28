package com.hexasafio.mixin;

import com.hexasafio.MenuUiAccess;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fondo de la pantalla de Opciones (cuando se abre desde el menu principal): tu imagen de AXIOMSAFIO. */
@Mixin(Screen.class)
public abstract class ScreenBackgroundMixin {

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void hexasafio$optionsBackground(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Object self = this;
        if (self instanceof OptionsScreen || self instanceof GameOptionsScreen) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null) {
                MenuUiAccess.drawOptionsBackground(ctx, mc);
                ci.cancel();
            }
        }
    }
}
