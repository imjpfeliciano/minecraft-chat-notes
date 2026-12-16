package com.imjpfeliciano.chatnotes.test;

import com.imjpfeliciano.chatnotes.ui.GroupsScreen;
import com.imjpfeliciano.chatnotes.ui.NoteEditScreen;
import com.imjpfeliciano.chatnotes.ui.NotesScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** A note saved on All can be moved into a group from the editor, and the filter follows it. */
@SuppressWarnings("UnstableApiUsage")
public final class MoveNotesClientTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        ClientFlow flow = new ClientFlow(context);
        flow.prepareWindow();
        flow.inWorld(() -> {
            flow.openNotes();
            flow.click("screen.chatnotes.groups");
            flow.await(GroupsScreen.class);
            flow.addGroup("Shop");
            flow.click("gui.done");
            flow.await(NotesScreen.class);

            flow.addNote("Loose", "loose text");
            ClientFlow.check(flow.groupIdOf("Loose") == null, "Loose should start ungrouped");
            flow.selectRow(0);
            flow.click("screen.chatnotes.edit");
            flow.await(NoteEditScreen.class);
            flow.cycleUntil("screen.chatnotes.field_group", "Shop");
            flow.click("screen.chatnotes.save");
            flow.await(NotesScreen.class);

            String shopId = flow.groupIdOf("Loose");
            ClientFlow.check(shopId != null, "Loose should now belong to Shop");
            ClientFlow.check(flow.rowCount() == 1, "All should still list Loose");

            flow.cycleUntil("screen.chatnotes.group_filter", "Shop");
            ClientFlow.check(flow.rowCount() == 1, "Shop should list Loose");
            flow.cycleUntil("screen.chatnotes.group_filter", "Ungrouped");
            ClientFlow.check(flow.rowCount() == 0, "Ungrouped should hide Loose");
            flow.cycleUntil("screen.chatnotes.group_filter", "All groups");
            ClientFlow.check(flow.rowCount() == 1, "All groups should show Loose again");
        });
    }
}
