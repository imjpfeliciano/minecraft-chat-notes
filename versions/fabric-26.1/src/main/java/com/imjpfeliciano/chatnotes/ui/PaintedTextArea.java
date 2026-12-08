package com.imjpfeliciano.chatnotes.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.network.chat.Component;

/** Render entry point for a text field. 26.4 drops the mouse and the partial tick from this call. */
abstract class PaintedTextArea extends MultiLineEditBox {

    protected PaintedTextArea(
            Font font,
            int x,
            int y,
            int width,
            int height,
            Component placeholder,
            Component message,
            int textColor,
            boolean textShadow,
            int cursorColor,
            boolean showBackground,
            boolean showDecorations) {
        super(font, x, y, width, height, placeholder, message, textColor, textShadow, cursorColor,
                showBackground, showDecorations);
    }

    /** Returns false to let vanilla paint the contents. */
    protected abstract boolean paintContents(GuiGraphicsExtractor graphics);

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (!paintContents(graphics)) {
            super.extractContents(graphics, mouseX, mouseY, partialTick);
        }
    }
}
