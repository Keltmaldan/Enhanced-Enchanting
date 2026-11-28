package net.mcreator.enhancedenchanting.procedures;

import net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables;
import net.mcreator.enhancedenchanting.init.EnhancedEnchantingModParticleTypes;
import net.mcreator.enhancedenchanting.init.EnhancedEnchantingModAttributes;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.minecraft.core.particles.SimpleParticleType;

@EventBusSubscriber
public class SoulDiggerDoProcedure {
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void execute(BreakEvent event) {
		if (event.getLevel() instanceof ServerLevel level && 
			event.getState().is(Blocks.SOUL_SAND) && event.getPlayer().getItemInHand(InteractionHand.MAIN_HAND).getEnchantmentLevel(
			event.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("enhanced_enchanting:soul_digger")))) != 0) {
				var data = event.getPlayer().getData(EnhancedEnchantingModVariables.PLAYER_VARIABLES);
				if (data.souls == event.getPlayer().getAttribute(EnhancedEnchantingModAttributes.MAX_SOULS).getValue())
					return;
				data.souls++;
				data.markSyncDirty();
				level.sendParticles((SimpleParticleType) (EnhancedEnchantingModParticleTypes.SOUL.get()), event.getPos().getX(), event.getPos().getY(), event.getPos().getZ(), 5, 1, 1, 1, 0);
				if (! event.getPlayer().getAbilities().instabuild) {
					event.setCanceled(true);
					level.setBlock(event.getPos(), Blocks.AIR.defaultBlockState(), 3);
					level.addFreshEntity(
						new ItemEntity(level, event.getPos().getX(), event.getPos().getY(), event.getPos().getZ(), new ItemStack(Blocks.SOUL_SOIL))
					);
				}
			}
	}
}