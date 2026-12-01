package dev.sugar.combatesupremo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CombateSupremoInfoScreen extends Screen {
    private final Screen parent;
    private final String heading;
    private final String message;

    public CombateSupremoInfoScreen(Screen parent, String heading, String message) {
        super(Component.literal(heading));
        this.parent = parent;
        this.heading = heading;
        this.message = message;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Volver"),
                button -> Minecraft.getInstance().setScreen(parent))
                .bounds(this.width / 2 - 100, this.height - 42, 200, 24).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(0, 0, this.width, this.height, 0xAA08111F);
        graphics.drawCenteredString(this.font, Component.literal(heading), this.width / 2,
                this.height / 3, 0xFF56C9FF);
        graphics.drawCenteredString(this.font, Component.literal(message), this.width / 2,
                this.height / 3 + 30, 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
