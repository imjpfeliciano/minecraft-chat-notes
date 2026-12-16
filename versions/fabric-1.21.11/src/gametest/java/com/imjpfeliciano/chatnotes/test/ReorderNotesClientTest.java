package com.imjpfeliciano.chatnotes.test;

import com.imjpfeliciano.chatnotes.ui.GroupsScreen;
import com.imjpfeliciano.chatnotes.ui.NotesScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

import java.util.List;

/** Move up and down on the full list and inside one group. A search leaves both buttons inactive. */
@SuppressWarnings("UnstableApiUsage")
public final class ReorderNotesClientTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        ClientFlow flow = new ClientFlow(context);
        flow.prepareWindow();
        flow.inWorld(() -> {
            flow.openNotes();
            flow.addNote("Alpha", "alpha text");
            flow.addNote("Beta", "beta text");
            flow.selectRow(0);
            flow.click("screen.chatnotes.move_down");
            ClientFlow.check(flow.noteTitles().equals(List.of("Beta", "Alpha")), "After move down: " + flow.noteTitles());
            flow.click("screen.chatnotes.move_up");
            ClientFlow.check(flow.noteTitles().equals(List.of("Alpha", "Beta")), "After move up: " + flow.noteTitles());

            flow.click("screen.chatnotes.groups");
            flow.await(GroupsScreen.class);
            flow.addGroup("Shop");
            flow.click("gui.done");
            flow.await(NotesScreen.class);
            flow.cycleUntil("screen.chatnotes.group_filter", "Shop");
            flow.addNote("In1", "in one");
            flow.addNote("In2", "in two");
            flow.selectRow(0);
            flow.click("screen.chatnotes.move_down");
            ClientFlow.check(flow.noteTitles().equals(List.of("Alpha", "Beta", "In2", "In1")),
                    "Group reorder should swap only Shop. Titles: " + flow.noteTitles());

            flow.cycleUntil("screen.chatnotes.group_filter", "All groups");
            flow.typeInto("screen.chatnotes.search", "In");
            ClientFlow.check(flow.rowCount() == 2, "Search In should show the two Shop notes, saw " + flow.rowCount());
            flow.selectRow(0);
            ClientFlow.check(flow.buttonActive("screen.chatnotes.use"), "The search hit should be selectable");
            ClientFlow.check(!flow.buttonActive("screen.chatnotes.move_up"), "Move up should be inactive while searching");
            ClientFlow.check(!flow.buttonActive("screen.chatnotes.move_down"), "Move down should be inactive while searching");
        });
    }
}
