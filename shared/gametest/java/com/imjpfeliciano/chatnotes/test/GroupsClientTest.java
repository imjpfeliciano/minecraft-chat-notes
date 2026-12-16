package com.imjpfeliciano.chatnotes.test;

import com.imjpfeliciano.chatnotes.ui.GroupDeleteScreen;
import com.imjpfeliciano.chatnotes.ui.GroupEditScreen;
import com.imjpfeliciano.chatnotes.ui.GroupsScreen;
import com.imjpfeliciano.chatnotes.ui.NotesScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

import java.util.List;

/** Add, rename, and both delete choices: keep the notes, or delete them with the group. */
@SuppressWarnings("UnstableApiUsage")
public final class GroupsClientTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        ClientFlow flow = new ClientFlow(context);
        flow.prepareWindow();
        flow.inWorld(() -> {
            flow.openNotes();
            flow.click("screen.chatnotes.groups");
            flow.await(GroupsScreen.class);
            flow.addGroup("Shop");
            flow.selectRow(0);
            flow.click("screen.chatnotes.group_rename");
            flow.await(GroupEditScreen.class);
            flow.typeInto("screen.chatnotes.group_name", "Market");
            context.waitTick();
            flow.click("screen.chatnotes.save");
            flow.await(GroupsScreen.class);
            ClientFlow.check(flow.groupNames().equals(List.of("Market")), "Groups: " + flow.groupNames());

            flow.click("gui.done");
            flow.await(NotesScreen.class);
            flow.cycleUntil("screen.chatnotes.group_filter", "Market");
            flow.addNote("Kept", "kept text");
            flow.addNote("Gone", "gone text");

            flow.click("screen.chatnotes.groups");
            flow.await(GroupsScreen.class);
            flow.selectRow(0);
            flow.click("screen.chatnotes.group_delete");
            flow.await(GroupDeleteScreen.class);
            flow.click("screen.chatnotes.group_delete_move");
            flow.await(GroupsScreen.class);
            ClientFlow.check(flow.groupNames().isEmpty(), "Market should be gone: " + flow.groupNames());
            ClientFlow.check(flow.noteTitles().equals(List.of("Kept", "Gone")), "Notes: " + flow.noteTitles());
            ClientFlow.check(flow.groupIdOf("Kept") == null && flow.groupIdOf("Gone") == null,
                    "Kept and Gone should be ungrouped");

            flow.addGroup("Temp");
            flow.click("gui.done");
            flow.await(NotesScreen.class);
            flow.cycleUntil("screen.chatnotes.group_filter", "Temp");
            flow.addNote("Doomed", "doomed text");
            ClientFlow.check(flow.groupIdOf("Doomed") != null, "Doomed should be saved into Temp");

            flow.click("screen.chatnotes.groups");
            flow.await(GroupsScreen.class);
            flow.selectRow(0);
            flow.click("screen.chatnotes.group_delete");
            flow.await(GroupDeleteScreen.class);
            flow.click("screen.chatnotes.group_delete_notes");
            flow.await(GroupsScreen.class);
            ClientFlow.check(flow.groupNames().isEmpty(), "Temp should be gone: " + flow.groupNames());
            ClientFlow.check(flow.noteTitles().equals(List.of("Kept", "Gone")),
                    "Doomed should be deleted with Temp. Notes: " + flow.noteTitles());
        });
    }
}
