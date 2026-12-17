package net.mcreator.enhancedenchanting.procedures;

import net.mcreator.enhancedenchanting.init.EnhancedEnchantingModBlocks;
import net.mcreator.enhancedenchanting.block.CrystalizedLavaBlock;

import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.Event;

import javax.annotation.Nullable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@EventBusSubscriber
public class LavaWalkerDoProcedure {
	private static BlockState STATE;
	@SubscribeEvent
	public static void initState(FMLCommonSetupEvent event) {
		STATE = EnhancedEnchantingModBlocks.CRYSTALIZED_LAVA.get().defaultBlockState();
	}
	@SubscribeEvent
	public static void onEntityTick(EntityTickEvent.Pre event) {
		if (event.getEntity() instanceof LivingEntity entity && entity.tickCount % 5 == 0) {
			Level world = entity.level();
			if (STATE == null)
				return;
			int level = entity.getItemBySlot(EquipmentSlot.FEET)
				.getEnchantmentLevel(world.registryAccess().lookupOrThrow(
					Registries.ENCHANTMENT).getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("enhanced_enchanting:lava_walker"))));
			if (level != 0) {
				BlockPos playerPos = entity.blockPosition();
				for (int i = -2 - level; i <= 2 + level; i++) {
					for (int j = -2 - level; j <= 2 + level; j++) {
						BlockPos pos = playerPos.offset(i, -1, j);
						if (CrystalizedLavaBlock.toKeep.keySet().contains(pos))
							continue;
						if (world.getBlockState(pos).getBlock() == Blocks.LAVA) {	
							world.setBlock(pos, STATE, 1);
						}
					}
				}
			}
		}
	}
}