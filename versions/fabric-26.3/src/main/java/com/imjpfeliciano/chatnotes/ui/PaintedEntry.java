package com.imjpfeliciano.chatnotes.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;

/** Render entry point for a list row. 26.4 drops the mouse and the partial tick from this call. */
abstract class PaintedEntry<E extends PaintedEntry<E>> extends ObjectSelectionList.Entry<E> {

    protected abstract void paintContent(GuiGraphicsExtractor graphics, boolean hovering);

    @Override
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTick) {
        paintContent(graphics, hovering);
    }
}
