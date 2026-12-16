package com.imjpfeliciano.chatnotes.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** The title screen ignores K. In a world, K opens the library and a saved note sticks. */
@SuppressWarnings("UnstableApiUsage")
public final class OpenNotesClientTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        ClientFlow flow = new ClientFlow(context);
        flow.prepareWindow();
        flow.assertKeyIgnoredOnTitle();
        flow.inWorld(() -> {
            flow.openNotes();
            flow.addNote("Spike", "spike text");
            ClientFlow.check(flow.noteTitles().equals(java.util.List.of("Spike")),
                    "Saved titles: " + flow.noteTitles());
            ClientFlow.check("spike text".equals(flow.noteText("Spike")),
                    "Saved text: " + flow.noteText("Spike"));
            ClientFlow.check(flow.groupIdOf("Spike") == null, "A new note on All should be ungrouped");
        });
    }
}
