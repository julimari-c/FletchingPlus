package com.julimari.fletchingplus.client;

import com.julimari.fletchingplus.Fletching;

import net.fabricmc.api.ClientModInitializer;

import net.minecraft.client.gui.screens.MenuScreens;

import net.minecraft.client.core.registries.BuiltInClientRegistries;

import net.minecraft.core.WritableRegistry;

public class FletchingClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {

		MenuScreens.register(
				(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>)
						BuiltInClientRegistries.MENU_SCREEN,
				Fletching.FLETCHING_MENU,
				FletchingScreen::new
		);

	}
}