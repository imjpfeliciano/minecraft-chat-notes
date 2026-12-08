package com.imjpfeliciano.chatnotes.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;

/** Render entry point for a list row. 26.4 passes only the extractor and the hover flag. */
abstract class PaintedEntry<E extends PaintedEntry<E>> extends ObjectSelectionList.Entry<E> {

    protected abstract void paintContent(GuiGraphicsExtractor graphics, boolean hovering);

    @Override
    public void extractContent(GuiGraphicsExtractor graphics, boolean hovering) {
        paintContent(graphics, hovering);
    }
}
