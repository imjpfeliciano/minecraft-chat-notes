package com.imjpfeliciano.chatnotes.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Render entry point for the shared screens. Through 26.3 the extract methods take the mouse and
 * the partial tick as parameters; 26.4 reads them off the extractor, so the override lives here.
 */
abstract class PaintedScreen extends Screen {

    protected PaintedScreen(Component title) {
        super(title);
    }

    /** Painted over the widgets. */
    protected void paintScreen(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}

    /** Painted under the widgets, so they stay visible and clickable. */
    protected void paintBackground(GuiGraphicsExtractor graphics) {}

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        paintScreen(graphics, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        paintBackground(graphics);
    }
}
