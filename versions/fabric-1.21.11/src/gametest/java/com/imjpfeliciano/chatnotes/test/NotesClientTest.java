package com.imjpfeliciano.chatnotes.test;

import com.imjpfeliciano.chatnotes.ui.NoteEditScreen;
import com.imjpfeliciano.chatnotes.ui.NotesScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;

import java.util.List;

/** Add, edit, copy, use into an unsent chat draft, and delete. */
@SuppressWarnings("UnstableApiUsage")
public final class NotesClientTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        ClientFlow flow = new ClientFlow(context);
        flow.prepareWindow();
        flow.inWorld(() -> {
            flow.openNotes();
            flow.addNote("Hello", "hello text");
            flow.selectRow(0);
            flow.click("screen.chatnotes.edit");
            flow.await(NoteEditScreen.class);
            flow.typeInto("screen.chatnotes.field_title", "Hello edited");
            context.waitTick();
            flow.click("screen.chatnotes.save");
            flow.await(NotesScreen.class);
            ClientFlow.check(flow.noteTitles().equals(List.of("Hello edited")), "Titles: " + flow.noteTitles());
            ClientFlow.check("hello text".equals(flow.noteText("Hello edited")),
                    "Edit should keep the message. Text: " + flow.noteText("Hello edited"));

            flow.selectRow(0);
            flow.click("screen.chatnotes.copy");
            ClientFlow.check("hello text".equals(flow.clipboard()), "Clipboard: " + flow.clipboard());

            flow.click("screen.chatnotes.use");
            flow.await(ChatScreen.class);
            ClientFlow.check("hello text".equals(flow.chatDraft()), "Chat draft: " + flow.chatDraft());
            flow.pressEscape();
            context.waitForScreen(null);

            flow.openNotes();
            flow.selectRow(0);
            flow.click("screen.chatnotes.delete");
            flow.await(ConfirmScreen.class);
            flow.click("gui.yes");
            flow.await(NotesScreen.class);
            ClientFlow.check(flow.noteTitles().isEmpty(), "Notes after delete: " + flow.noteTitles());
        });
    }
}
