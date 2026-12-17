package net.mcreator.enhancedenchanting.procedures;

import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.Event;

import javax.annotation.Nullable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

//Cutting is the old name of Harvester
@EventBusSubscriber
public class CuttingDoProcedure {
	private static final ResourceKey ENCHANT = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("enhanced_enchanting:harvester"));
	@SubscribeEvent
	public static void onBlockBreaking(PlayerEvent.BreakSpeed event) {
		if (event.getEntity().getItemBySlot(EquipmentSlot.MAINHAND).getEnchantmentLevel(
			event.getEntity().level().registryAccess().lookupOrThrow(
			Registries.ENCHANTMENT).getOrThrow(ENCHANT)) != 0
			&& (event.getState().is(Blocks.PUMPKIN) || event.getState().is(Blocks.MELON) || event.getState().is(Blocks.CARVED_PUMPKIN))
		)
		event.setNewSpeed(Float.MAX_VALUE);
	}
}