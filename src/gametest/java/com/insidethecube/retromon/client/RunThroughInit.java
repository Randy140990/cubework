package com.insidethecube.retromon.client;

import net.fabricmc.api.ClientModInitializer;

/** The run-through starts from Minecraft's own title screen (the test runner waits for it), not Retromon's. */
public final class RunThroughInit implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		IntroScreen.minecraftTitle = true;
	}
}
