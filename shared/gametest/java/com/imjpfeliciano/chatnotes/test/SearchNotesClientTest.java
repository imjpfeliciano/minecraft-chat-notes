package com.imjpfeliciano.chatnotes.test;

import com.imjpfeliciano.chatnotes.ui.GroupsScreen;
import com.imjpfeliciano.chatnotes.ui.NoteEditScreen;
import com.imjpfeliciano.chatnotes.ui.NotesScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Search narrows the list, clearing it restores the list, and a group filter stacks with the query. */
@SuppressWarnings("UnstableApiUsage")
public final class SearchNotesClientTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        ClientFlow flow = new ClientFlow(context);
        flow.prepareWindow();
        flow.inWorld(() -> {
            flow.openNotes();
            flow.addNote("Alpha kit", "swords");
            flow.addNote("Beta shop", "potions");
            flow.typeInto("screen.chatnotes.search", "kit");
            ClientFlow.check(flow.rowCount() == 1, "kit should match one note, saw " + flow.rowCount());
            flow.typeInto("screen.chatnotes.search", "");
            ClientFlow.check(flow.rowCount() == 2, "Clearing search should show both notes, saw " + flow.rowCount());

            flow.click("screen.chatnotes.groups");
            flow.await(GroupsScreen.class);
            flow.addGroup("Kits");
            flow.click("gui.done");
            flow.await(NotesScreen.class);
            flow.selectRow(0);
            flow.click("screen.chatnotes.edit");
            flow.await(NoteEditScreen.class);
            flow.cycleUntil("screen.chatnotes.field_group", "Kits");
            flow.click("screen.chatnotes.save");
            flow.await(NotesScreen.class);

            flow.cycleUntil("screen.chatnotes.group_filter", "Kits");
            flow.typeInto("screen.chatnotes.search", "kit");
            ClientFlow.check(flow.rowCount() == 1, "Kits + kit should show Alpha, saw " + flow.rowCount());
            flow.typeInto("screen.chatnotes.search", "potions");
            ClientFlow.check(flow.rowCount() == 0, "Kits + potions should show nothing, saw " + flow.rowCount());
            flow.cycleUntil("screen.chatnotes.group_filter", "All groups");
            ClientFlow.check(flow.rowCount() == 1, "All groups + potions should show Beta, saw " + flow.rowCount());
        });
    }
}
