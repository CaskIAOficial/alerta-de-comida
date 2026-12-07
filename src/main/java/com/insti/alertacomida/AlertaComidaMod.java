package com.insti.alertacomida;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

public class AlertaComidaMod implements ClientModInitializer {
	/** 2 corazones enteros = 4 puntos de vida. */
	private static final float FALTA_MINIMA = 4.0f;
	/** Ticks sin subir vida para decir que no se recupera solo (15 s; la regeneracion natural cura cada 4 s o menos). */
	private static final int TICKS_SIN_CURAR = 300;

	private static float ultimaVida = -1f;
	private static int ticksSinCurar = 0;
	private static boolean alerta = false;

	@Override
	public void onInitializeClient() {
		// El control de estado se hace desde el render (ver mixins), una vez por tick de cliente.
	}

	/** Se llama una vez por tick de juego (desde InGameHudMixin). */
	public static void tick(MinecraftClient mc) {
		ClientPlayerEntity p = mc.player;
		if (p == null || !p.isAlive() || p.isCreative() || p.isSpectator()) {
			alerta = false;
			ultimaVida = -1f;
			ticksSinCurar = 0;
			return;
		}
		float vida = p.getHealth();
		float falta = p.getMaxHealth() - vida;
		if (falta < FALTA_MINIMA || ultimaVida < 0f || vida > ultimaVida) {
			ticksSinCurar = 0;
		} else {
			ticksSinCurar++;
		}
		ultimaVida = vida;
		alerta = falta >= FALTA_MINIMA && ticksSinCurar >= TICKS_SIN_CURAR;
	}

	public static boolean hayAlerta() {
		return alerta;
	}

	/** Dibuja un boton rojo alargado y parpadeante (estilo boton de Minecraft) pegado al borde de arriba, en el centro. */
	public static void dibujar(DrawContext ctx, MinecraftClient mc) {
		if (!alerta) return;
		boolean encendido = (System.currentTimeMillis() / 350) % 2 == 0;
		int base = encendido ? 0xFFD81818 : 0xFF6E0A0A;
		int claro = encendido ? 0xFFFF6A6A : 0xFFA03030;
		int oscuro = encendido ? 0xFF8A0808 : 0xFF420505;
		String texto = "COME QUE TE MUERES";
		int w = mc.textRenderer.getWidth(texto) + 28;
		int h = 20;
		int x = ctx.getScaledWindowWidth() / 2 - w / 2;
		int y = 1; // pegado al borde de arriba
		ctx.getMatrices().push();
		ctx.getMatrices().translate(0, 0, 1000); // por encima de todo
		// borde negro con esquinas cortadas (forma ovalada alargada)
		ctx.fill(x + 2, y, x + w - 2, y + h, 0xFF000000);
		ctx.fill(x, y + 2, x + w, y + h - 2, 0xFF000000);
		ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF000000);
		// cuerpo
		ctx.fill(x + 3, y + 1, x + w - 3, y + h - 1, base);
		ctx.fill(x + 1, y + 3, x + w - 1, y + h - 3, base);
		ctx.fill(x + 2, y + 2, x + w - 2, y + h - 2, base);
		// brillo arriba y sombra abajo, como un boton de Minecraft
		ctx.fill(x + 3, y + 1, x + w - 3, y + 3, claro);
		ctx.fill(x + 3, y + h - 3, x + w - 3, y + h - 1, oscuro);
		int tx = x + (w - mc.textRenderer.getWidth(texto)) / 2;
		ctx.drawText(mc.textRenderer, texto, tx, y + 6, 0xFFFFFFFF, true);
		ctx.getMatrices().pop();
	}
}
