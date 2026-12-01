package dev.sugar.combatesupremo;

import java.net.URI;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

public final class CombateSupremoMainMenu extends Screen {
    private static final String YOUTUBE_URL = "https://youtube.com/@donutlab11";

    public CombateSupremoMainMenu() {
        super(Component.literal("CombateSupremo"));
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(340, this.width - 36);
        int buttonHeight = 34;
        int gap = 6;
        int x = (this.width - buttonWidth) / 2;
        int y = Math.max(92, (int) (this.height * 0.31));

        addMenuButton(Component.literal("▶   Jugar"), x, y, buttonWidth, buttonHeight,
                b -> Minecraft.getInstance().setScreen(new SelectWorldScreen(this)));
        y += buttonHeight + gap;
        addMenuButton(Component.literal("◆   Kits"), x, y, buttonWidth, buttonHeight,
                b -> Minecraft.getInstance().setScreen(new CombateSupremoInfoScreen(this,
                        "Kits", "Usa /kits dentro de tu mundo para ver los kits disponibles.")));
        y += buttonHeight + gap;
        addMenuButton(Component.literal("♜   Armaduras"), x, y, buttonWidth, buttonHeight,
                b -> Minecraft.getInstance().setScreen(new CombateSupremoInfoScreen(this,
                        "Armaduras", "Encuentra los conjuntos preparados en la pestaña creativa CombateSupremo.")));
        y += buttonHeight + gap;
        addMenuButton(Component.literal("⚔   Armas"), x, y, buttonWidth, buttonHeight,
                b -> Minecraft.getInstance().setScreen(new CombateSupremoInfoScreen(this,
                        "Armas", "Lanza, maza, gancho de impulso y equipo de combate.")));
        y += buttonHeight + gap;
        addMenuButton(Component.literal("⚙   Ajustes..."), x, y, buttonWidth, buttonHeight,
                b -> Minecraft.getInstance().setScreen(new OptionsScreen(this, Minecraft.getInstance().options)));
        y += buttonHeight + gap;

        if (FabricLoader.getInstance().isModLoaded("modmenu")) {
            addMenuButton(Component.literal("▦   Mod Menu"), x, y, buttonWidth, buttonHeight,
                    b -> openModMenu());
            y += buttonHeight + gap;
        }

        addMenuButton(Component.literal("▶   YouTube: DonutLab"), x, y, buttonWidth, buttonHeight,
                b -> Util.getPlatform().openUri(URI.create(YOUTUBE_URL)));

        addRenderableWidget(Button.builder(Component.literal("Salir del juego"),
                b -> Minecraft.getInstance().stop())
                .bounds(x, this.height - 30, buttonWidth, 22).build());
    }

    private void addMenuButton(Component label, int x, int y, int w, int h, Button.OnPress action) {
        if (y + h < this.height - 32) {
            addRenderableWidget(Button.builder(label, action).bounds(x, y, w, h).build());
        }
    }

    private void openModMenu() {
        try {
            Class<?> screenClass = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
            Object screen = screenClass.getConstructor(Screen.class).newInstance(this);
            if (screen instanceof Screen modScreen) {
                Minecraft.getInstance().setScreen(modScreen);
            }
        } catch (ReflectiveOperationException | LinkageError exception) {
            Minecraft.getInstance().setScreen(new CombateSupremoInfoScreen(this,
                    "Mod Menu", "No se pudo abrir la pantalla de Mod Menu en esta versión."));
        }
    }

    /**
     * Draw a plain background instead of Minecraft's blur pass.
     * Screen.render invokes this once before drawing widgets; calling it manually
     * from render() caused the "Can only blur once per frame" crash.
     */
    @Override
    protected void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xFF101421);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Screen.render draws our overridden background and the buttons exactly once.
        super.render(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        graphics.drawCenteredString(this.font, Component.literal("MINECRAFT"), centerX, 24, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal("COMBATESUPREMO"), centerX, 48, 0xFFFF343E);
        String tagline = "Lucha. Mejora y conquista!";
        graphics.drawString(this.font, Component.literal(tagline),
                this.width - this.font.width(tagline) - 12, 16, 0xFFEAF4FF);
        graphics.drawString(this.font, Component.literal("Minecraft 1.21.11"),
                8, this.height - 14, 0xFFFFFFFF);
        String version = "CombateSupremo v0.1.0";
        graphics.drawString(this.font, Component.literal(version),
                this.width - this.font.width(version) - 8, this.height - 14, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(new TitleScreen());
    }
}
