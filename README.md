# Alerta de comida

Mod de Minecraft **1.21.1 (Fabric)**, solo cliente. Si te faltan **2 corazones enteros o mas** (4 puntos de vida) y tu vida **no se esta recuperando sola**, sale arriba en el centro de la pantalla, pegado al borde, un **boton rojo alargado y parpadeante** (estilo boton de Minecraft) que dice **COME QUE TE MUERES**. Se dibuja por encima de todo (HUD, inventario, chat y menus).

## Cuando salta

- Te faltan 2 corazones o mas, **y**
- llevas 15 segundos sin subir nada de vida (la regeneracion natural cura cada 4 s o menos, asi que si no cura es que tienes hambre).

Se quita solo en cuanto vuelves a curarte o te faltan menos de 2 corazones. No sale en creativo ni espectador.

## Instalacion

1. Instala [Fabric Loader](https://fabricmc.net/) para Minecraft 1.21.1.
2. Mete `alerta-de-comida-x.y.z.jar` en `.minecraft/mods`.
3. No necesita Fabric API.

## Compilar

Java 21: `./gradlew build`. El jar queda en `build/libs/`.
