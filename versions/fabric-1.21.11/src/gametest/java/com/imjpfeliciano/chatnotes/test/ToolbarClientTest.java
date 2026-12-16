package com.imjpfeliciano.chatnotes.test;

import com.imjpfeliciano.chatnotes.ui.NoteEditScreen;
import com.imjpfeliciano.chatnotes.ui.NotesScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.ChatScreen;

/**
 * One lorem line, each word a different colour, then bold on the whole line. The editor and the
 * notes row paint that preview. Chat keeps the {@code &} codes for the server.
 */
@SuppressWarnings("UnstableApiUsage")
public final class ToolbarClientTest implements FabricClientGameTest {

    private static final String[] WORDS = {
            "Lorem", "ipsum", "dolor", "sit", "amet", "consectetur", "adipiscing", "elit"
    };
    private static final String[] COLOURS = {
            "screen.chatnotes.color_red",
            "screen.chatnotes.color_gold",
            "screen.chatnotes.color_yellow",
            "screen.chatnotes.color_green",
            "screen.chatnotes.color_aqua",
            "screen.chatnotes.color_blue",
            "screen.chatnotes.color_light_purple",
            "screen.chatnotes.color_white"
    };
    private static final String STORED =
            "&c&lLorem &6&lipsum &e&ldolor &a&lsit &b&lamet &9&lconsectetur &d&ladipiscing &f&lelit";

    @Override
    public void runTest(ClientGameTestContext context) {
        ClientFlow flow = new ClientFlow(context);
        flow.prepareWindow();
        flow.inWorld(() -> {
            flow.openNotes();
            flow.click("screen.chatnotes.add");
            flow.await(NoteEditScreen.class);
            flow.typeInto("screen.chatnotes.field_title", "Lorem");
            flow.clickWidget("screen.chatnotes.field_plain");
            for (int i = 0; i < WORDS.length; i++) {
                flow.clickSwatch(COLOURS[i]);
                String typed = i + 1 == WORDS.length ? WORDS[i] : WORDS[i] + " ";
                flow.typeChars(typed);
            }
            flow.tripleClick("screen.chatnotes.field_plain");
            flow.clickWidget("screen.chatnotes.format_bold");
            context.waitTick();
            flow.hold(3000);
            flow.click("screen.chatnotes.save");
            flow.await(NotesScreen.class);
            ClientFlow.check(STORED.equals(flow.noteText("Lorem")),
                    "Each word should keep its colour under bold. Text: " + flow.noteText("Lorem"));
            flow.hold(2500);

            flow.click("screen.chatnotes.use");
            flow.await(ChatScreen.class);
            ClientFlow.check(STORED.equals(flow.chatDraft()),
                    "Use should leave the codes in chat. Draft: " + flow.chatDraft());
        });
    }
}
