package com.julimari.fletchingplus.client;

import com.julimari.fletchingplus.Fletching;

import net.fabricmc.api.ClientModInitializer;

import net.minecraft.client.gui.screens.MenuScreens;

public class FletchingClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {

		MenuScreens.register(
				Fletching.FLETCHING_MENU,
				FletchingScreen::new
		);

	}
}