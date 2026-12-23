package net.mcreator.enhancedenchanting.procedures;

import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.state.BlockState;


@EventBusSubscriber
public class MinerMindDoProcedure {
	private static final ResourceKey ENCHANT = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("enhanced_enchanting:miner_mind"));
	@SubscribeEvent
	public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
		Player player = event.getEntity();
		if (player.getItemBySlot(EquipmentSlot.HEAD).getEnchantmentLevel(
			player.level().registryAccess().lookupOrThrow(
			Registries.ENCHANTMENT).getOrThrow(ENCHANT)) != 0) {
				Inventory inventory = player.getInventory();
				BlockState state = player.level().getBlockState(event.getPos());
				if (inventory == null)
					return;
				for (int i = 0; i < 9; i++) {
					if (inventory.getItem(i).isCorrectToolForDrops(state)) {
						inventory.selected = i;
						return;
					}
				}
			}
	}
}