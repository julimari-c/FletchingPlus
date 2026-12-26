package com.julimari.fletchingplus;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;

public class Fletching implements ModInitializer {
	public static final String MOD_ID = "fletching";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// Retain the original potion when Infused adds a second effect.
	// This component travels with the stack and enables exact restoration
	// when the grindstone removes Infused.
	public static final DataComponentType<PotionContents> PRIMARY_POTION =
			Registry.register(
					BuiltInRegistries.DATA_COMPONENT_TYPE,
					id("primary_potion"),
					DataComponentType.<PotionContents>builder()
							.persistent(PotionContents.CODEC)
							.networkSynchronized(PotionContents.STREAM_CODEC)
							.build()
			);

	public static final MenuType<FletchingMenu> FLETCHING_MENU =
			Registry.register(
					BuiltInRegistries.MENU,
					id("fletching_table"),
					new MenuType<>(
							FletchingMenu::new,
							FeatureFlagSet.of()
					)
			);

	@Override
	public void onInitialize() {

		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {

			if (hand != InteractionHand.MAIN_HAND
					|| player.isSpectator()
					|| player.isShiftKeyDown()) {
				return InteractionResult.PASS;
			}

			if (level.getBlockState(hitResult.getBlockPos()).getBlock()
					!= Blocks.FLETCHING_TABLE) {
				return InteractionResult.PASS;
			}

			if (player instanceof ServerPlayer serverPlayer) {

				serverPlayer.openMenu(new SimpleMenuProvider(
						(containerId, inventory, menuPlayer) ->
								new FletchingMenu(
										containerId,
										inventory,
										ContainerLevelAccess.create(
												level,
												hitResult.getBlockPos()
										)
								),
						Component.literal("Fletching Table")
				));
			}

			return InteractionResult.SUCCESS;
		});

		LOGGER.info("Fletching+ initialized successfully!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
