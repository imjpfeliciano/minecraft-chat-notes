package com.imjpfeliciano.chatnotes.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Render entry point for the shared screens. 26.4 dropped the mouse and the partial tick from the
 * extract methods and put them on the extractor, so the override lives here rather than in shared.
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
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        paintScreen(graphics, graphics.mouseX(), graphics.mouseY());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        paintBackground(graphics);
    }
}
