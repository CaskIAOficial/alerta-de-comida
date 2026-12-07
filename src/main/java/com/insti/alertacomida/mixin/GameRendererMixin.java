package com.insti.alertacomida.mixin;

import com.insti.alertacomida.AlertaComidaMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Redibuja la alerta encima de pantallas abiertas (inventario, chat, menus). */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "render", at = @At("TAIL"))
	private void alertaSobrePantallas(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.currentScreen == null || !AlertaComidaMod.hayAlerta()) return;
		DrawContext ctx = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
		AlertaComidaMod.dibujar(ctx, mc);
		ctx.draw();
	}
}
