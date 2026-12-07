package com.insti.alertacomida;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

public class AlertaComidaMod implements ClientModInitializer {
	/** 2 corazones enteros = 4 puntos de vida. */
	private static final float FALTA_MINIMA = 4.0f;
	/** Ticks sin subir vida para decir que no se recupera solo (10 s; la regeneracion natural cura cada 4 s o menos). */
	private static final int TICKS_SIN_CURAR = 200;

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

	/** Dibuja el circulo rojo parpadeante pegado al borde de arriba, en el centro. */
	public static void dibujar(DrawContext ctx, MinecraftClient mc) {
		if (!alerta) return;
		boolean encendido = (System.currentTimeMillis() / 350) % 2 == 0;
		int color = encendido ? 0xFFE01010 : 0xFF700808;
		int borde = encendido ? 0xFFFFFFFF : 0xFFAA6666;
		int r = 30;
		int cx = ctx.getScaledWindowWidth() / 2;
		int cy = r + 1; // pegado al borde de arriba
		ctx.getMatrices().push();
		ctx.getMatrices().translate(0, 0, 1000); // por encima de todo
		circulo(ctx, cx, cy, r, borde);
		circulo(ctx, cx, cy, r - 2, color);
		String[] lineas = {"COME", "QUE TE", "MUERES"};
		int alto = lineas.length * 10;
		int y = cy - alto / 2 + 1;
		for (String l : lineas) {
			int w = mc.textRenderer.getWidth(l);
			ctx.drawText(mc.textRenderer, l, cx - w / 2, y, 0xFFFFFFFF, true);
			y += 10;
		}
		ctx.getMatrices().pop();
	}

	private static void circulo(DrawContext ctx, int cx, int cy, int r, int color) {
		for (int dy = -r; dy <= r; dy++) {
			int dx = (int) Math.floor(Math.sqrt((double) r * r - (double) dy * dy));
			ctx.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
		}
	}
}
