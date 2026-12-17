package com.railswap.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Client-side hotbar helper. It sends NO custom or forged packets and never places anything itself:
 * it only changes the selected hotbar slot (exactly what scrolling the mouse wheel does), and your
 * own held right-click then uses the TNT minecart through the normal vanilla input path.
 */
public class RailSwapClient implements ClientModInitializer {
	private int countdown = -1;
	private BlockPos clicked;
	private BlockPos placedAt;

	@Override
	public void onInitializeClient() {
		RailSwapConfig.load();

		// Remember where a powered rail was used on. We verify the rail really exists before switching.
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (level.isClientSide() && RailSwapConfig.get().enabled
					&& player.getItemInHand(hand).is(Items.POWERED_RAIL)) {
				clicked = hit.getBlockPos();
				placedAt = hit.getBlockPos().relative(hit.getDirection());
				countdown = RailSwapConfig.get().delayTicks;
			}
			return InteractionResult.PASS; // never cancel or alter the vanilla interaction
		});

		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
	}

	private void tick(Minecraft mc) {
		if (countdown < 0) return;
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || !RailSwapConfig.get().enabled) { countdown = -1; return; }
		if (countdown-- > 0) return;
		countdown = -1;

		boolean railPlaced = mc.level.getBlockState(placedAt).is(Blocks.POWERED_RAIL)
				|| mc.level.getBlockState(clicked).is(Blocks.POWERED_RAIL);
		if (!railPlaced) return;

		for (int i = 0; i < 9; i++) {
			if (player.getInventory().getItem(i).is(Items.TNT_MINECART)) {
				player.getInventory().setSelectedSlot(i);
				return;
			}
		}
	}
}
