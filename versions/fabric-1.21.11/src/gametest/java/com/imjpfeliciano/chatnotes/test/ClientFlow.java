package com.imjpfeliciano.chatnotes.test;

import com.imjpfeliciano.chatnotes.core.data.Group;
import com.imjpfeliciano.chatnotes.core.data.Note;
import com.imjpfeliciano.chatnotes.fabric.FabricChatNotes;
import com.imjpfeliciano.chatnotes.fabric.KeyBindings;
import com.imjpfeliciano.chatnotes.ui.AbstractNoteEditScreen;
import com.imjpfeliciano.chatnotes.ui.NotesScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Drives the real client: a fresh flat world, the open-notes key, and the buttons and fields
 * already on the screens. Library wipes are fixture setup. Everything under test goes through
 * the widgets.
 */
public final class ClientFlow {

    private static final int WINDOW_WIDTH = 1280;
    private static final int WINDOW_HEIGHT = 720;

    private final ClientGameTestContext context;

    public ClientFlow(ClientGameTestContext context) {
        this.context = context;
    }

    public void prepareWindow() {
        context.runOnClient(client -> client.options.guiScale().set(1));
        context.getInput().resizeWindow(WINDOW_WIDTH, WINDOW_HEIGHT);
        context.waitTick();
    }

    /** K is ignored until a player exists. The title screen has to stay up. */
    public void assertKeyIgnoredOnTitle() {
        context.getInput().pressKey(KeyBindings.openNotes);
        Class<?> screen = context.computeOnClient(client -> client.screen == null ? null : client.screen.getClass());
        check(screen != null && !NotesScreen.class.isAssignableFrom(screen),
                "K on the title screen should leave that screen open, but it was " + screen);
    }

    public void inWorld(Runnable scenario) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            wipeLibrary();
            scenario.run();
        }
    }

    public void openNotes() {
        context.getInput().pressKey(KeyBindings.openNotes);
        await(NotesScreen.class);
    }

    public void click(String translationKey) {
        context.clickScreenButton(translationKey);
    }

    public void await(Class<? extends Screen> screen) {
        context.waitForScreen(screen);
    }

    public void addGroup(String name) {
        click("screen.chatnotes.group_add");
        await(com.imjpfeliciano.chatnotes.ui.GroupEditScreen.class);
        typeInto("screen.chatnotes.group_name", name);
        context.waitTick();
        click("screen.chatnotes.save");
        await(com.imjpfeliciano.chatnotes.ui.GroupsScreen.class);
    }

    public void addNote(String title, String text) {
        click("screen.chatnotes.add");
        await(com.imjpfeliciano.chatnotes.ui.NoteEditScreen.class);
        typeInto("screen.chatnotes.field_title", title);
        typeInto("screen.chatnotes.field_plain", text);
        context.waitTick();
        click("screen.chatnotes.save");
        await(NotesScreen.class);
    }

    /** Clicks the field, clears it, and types. */
    public void typeInto(String translationKey, String text) {
        int[] bounds = widgetBounds(translationKey);
        clickAt(bounds[0] + bounds[2] / 2, bounds[1] + bounds[3] / 2);
        context.getInput().pressKey(GLFW.GLFW_KEY_END);
        int guard = 0;
        while (textLength(translationKey) > 0) {
            context.getInput().pressKey(GLFW.GLFW_KEY_BACKSPACE);
            if (++guard > 80) {
                throw new AssertionError("Could not clear " + translationKey);
            }
        }
        if (!text.isEmpty()) {
            context.getInput().typeChars(text);
        }
    }

    /** Leaves the current screen up. The client keeps drawing while the test thread waits. */
    public void hold(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Interrupted", e);
        }
    }

    /** Clicks a drawn colour swatch. The swatch is not a widget; the editor hit-tests its box. */
    public void clickSwatch(String nameKey) {
        int[] center = swatchCenter(nameKey);
        clickAt(center[0], center[1]);
    }

    /**
     * Presses a button with a real click so the editor can read the current selection first.
     * {@link ClientGameTestContext#clickScreenButton} calls the button directly and skips that.
     */
    public void clickWidget(String translationKey) {
        int[] bounds = widgetBounds(translationKey);
        clickAt(bounds[0] + bounds[2] / 2, bounds[1] + bounds[3] / 2);
    }

    /** Three clicks inside the field's own 400ms window. The third selects the whole message. */
    public void tripleClick(String translationKey) {
        int[] bounds = widgetBounds(translationKey);
        int x = bounds[0] + bounds[2] / 2;
        int y = bounds[1] + bounds[3] / 2;
        clickAt(x, y);
        clickAtNow(x, y);
        clickAtNow(x, y);
    }

    public void typeChars(String text) {
        context.getInput().typeChars(text);
    }

    public void selectRow(int index) {
        int[] point = context.computeOnClient(client -> rowCenter(client, index));
        clickAt(point[0], point[1]);
    }

    public int rowCount() {
        return context.computeOnClient(client -> list(client).children().size());
    }

    /** Clicks a cycle button until its current label contains {@code labelPart}. */
    public void cycleUntil(String translationKey, String labelPart) {
        for (int i = 0; i < 12; i++) {
            if (cycleLabel().contains(labelPart)) {
                return;
            }
            click(translationKey);
        }
        throw new AssertionError("Filter never showed \"" + labelPart + "\". Last label: " + cycleLabel());
    }

    public boolean buttonActive(String translationKey) {
        return context.computeOnClient(client -> findButton(client, translationKey).active);
    }

    public List<String> noteTitles() {
        return context.computeOnClient(client -> {
            List<String> titles = new ArrayList<>();
            for (Note note : FabricChatNotes.store().notes()) {
                titles.add(note.title());
            }
            return titles;
        });
    }

    public List<String> groupNames() {
        return context.computeOnClient(client -> {
            List<String> names = new ArrayList<>();
            for (Group group : FabricChatNotes.store().groups()) {
                names.add(group.name());
            }
            return names;
        });
    }

    public String groupIdOf(String title) {
        return context.computeOnClient(client -> {
            for (Note note : FabricChatNotes.store().notes()) {
                if (title.equals(note.title())) {
                    return note.groupId();
                }
            }
            throw new AssertionError("No note titled " + title);
        });
    }

    public String noteText(String title) {
        return context.computeOnClient(client -> {
            for (Note note : FabricChatNotes.store().notes()) {
                if (title.equals(note.title())) {
                    return note.text();
                }
            }
            throw new AssertionError("No note titled " + title);
        });
    }

    public String clipboard() {
        return context.computeOnClient(client -> client.keyboardHandler.getClipboard());
    }

    public String chatDraft() {
        return context.computeOnClient(client -> {
            if (client.screen == null) {
                throw new AssertionError("Expected the chat screen");
            }
            for (GuiEventListener child : client.screen.children()) {
                if (child instanceof EditBox box) {
                    return box.getValue();
                }
            }
            throw new AssertionError("Chat screen has no text field");
        });
    }

    public void pressEscape() {
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
    }

    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private void wipeLibrary() {
        context.runOnClient(client -> {
            var store = FabricChatNotes.store();
            for (Note note : store.notes()) {
                store.delete(note.id());
            }
            for (Group group : store.groups()) {
                store.deleteGroup(group.id(), true);
            }
            store.setDefaultGroupFilter(null);
        });
    }

    /**
     * The client treats any second click on the same screen within 250ms as a double-click,
     * wherever it lands. A double-click on a note Uses it, and on a group opens the editor.
     */
    private static void pausePastDoubleClick() {
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Interrupted", e);
        }
    }

    private void clickAt(int guiX, int guiY) {
        pausePastDoubleClick();
        clickAtNow(guiX, guiY);
    }

    private void clickAtNow(int guiX, int guiY) {
        double scale = context.computeOnClient(client -> client.getWindow().getGuiScale());
        context.getInput().setCursorPos(guiX * scale, guiY * scale);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
    }

    /** The swatch records are private, so their accessors need an explicit open. */
    private static Object read(Object target, String name) throws ReflectiveOperationException {
        Method method = target.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }

    /** Swatches are 14px. The centre of that box is inside the editor's hit test. */
    private int[] swatchCenter(String nameKey) {
        return context.computeOnClient(client -> {
            if (!(client.screen instanceof AbstractNoteEditScreen editor)) {
                throw new AssertionError("Colour swatches are on the note editor");
            }
            try {
                Field field = AbstractNoteEditScreen.class.getDeclaredField("swatches");
                field.setAccessible(true);
                for (Object swatch : (List<?>) field.get(editor)) {
                    Object swatchSpec = read(swatch, "spec");
                    String key = (String) read(swatchSpec, "nameKey");
                    if (!nameKey.equals(key)) {
                        continue;
                    }
                    int x = (Integer) read(swatch, "x");
                    int y = (Integer) read(swatch, "y");
                    return new int[] {x + 7, y + 7};
                }
            } catch (ReflectiveOperationException e) {
                throw new AssertionError("Could not read swatch " + nameKey, e);
            }
            throw new AssertionError("No swatch " + nameKey);
        });
    }

    private int[] widgetBounds(String translationKey) {
        return context.computeOnClient(client -> {
            AbstractWidget widget = findWidget(client, translationKey);
            return new int[] {widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight()};
        });
    }

    private int textLength(String translationKey) {
        return context.computeOnClient(client -> {
            AbstractWidget widget = findWidget(client, translationKey);
            if (widget instanceof EditBox box) {
                return box.getValue() == null ? 0 : box.getValue().length();
            }
            if (widget instanceof MultiLineEditBox box) {
                String value = box.getValue();
                return value == null ? 0 : value.length();
            }
            throw new AssertionError(translationKey + " is not a text field");
        });
    }

    private String cycleLabel() {
        return context.computeOnClient(client -> {
            Screen screen = requireScreen(client);
            for (GuiEventListener child : screen.children()) {
                if (child instanceof CycleButton<?> cycle) {
                    return cycle.getMessage().getString();
                }
            }
            throw new AssertionError("No cycle button on " + screen.getClass().getSimpleName());
        });
    }

    private static AbstractWidget findWidget(Minecraft client, String translationKey) {
        String label = Component.translatable(translationKey).getString();
        Screen screen = requireScreen(client);
        for (GuiEventListener child : screen.children()) {
            if (child instanceof AbstractWidget widget && label.equals(widget.getMessage().getString())) {
                return widget;
            }
        }
        throw new AssertionError("No widget \"" + label + "\" on " + screen.getClass().getSimpleName());
    }

    private static Button findButton(Minecraft client, String translationKey) {
        AbstractWidget widget = findWidget(client, translationKey);
        if (widget instanceof Button button) {
            return button;
        }
        throw new AssertionError(translationKey + " is not a button");
    }

    @SuppressWarnings("rawtypes")
    private static ObjectSelectionList<?> list(Minecraft client) {
        Screen screen = requireScreen(client);
        for (GuiEventListener child : screen.children()) {
            if (child instanceof ObjectSelectionList<?> selection) {
                return selection;
            }
        }
        throw new AssertionError("No list on " + screen.getClass().getSimpleName());
    }

    private static int[] rowCenter(Minecraft client, int index) {
        ObjectSelectionList<?> selection = list(client);
        if (index < 0 || index >= selection.children().size()) {
            throw new AssertionError("Row " + index + " is outside a list of " + selection.children().size());
        }
        int x = selection.getRowLeft() + selection.getRowWidth() / 2;
        int top = selection.getRowTop(index);
        int bottom = selection.getRowBottom(index);
        return new int[] {x, (top + bottom) / 2};
    }

    private static Screen requireScreen(Minecraft client) {
        if (client.screen == null) {
            throw new AssertionError("No screen is open");
        }
        return client.screen;
    }
}
