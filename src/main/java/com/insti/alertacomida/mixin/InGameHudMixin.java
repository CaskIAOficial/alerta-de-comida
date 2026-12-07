package com.insti.alertacomida.mixin;

import com.insti.alertacomida.AlertaComidaMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
	@Inject(method = "tick()V", at = @At("TAIL"))
	private void alertaTick(CallbackInfo ci) {
		AlertaComidaMod.tick(MinecraftClient.getInstance());
	}

	@Inject(method = "render", at = @At("TAIL"))
	private void alertaRender(DrawContext ctx, RenderTickCounter tickCounter, CallbackInfo ci) {
		AlertaComidaMod.dibujar(ctx, MinecraftClient.getInstance());
	}
}
