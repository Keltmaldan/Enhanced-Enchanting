package net.mcreator.enhancedenchanting.procedures;

import net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent.Pre;
import net.minecraft.world.entity.projectile.AbstractArrow;

@EventBusSubscriber
public class SoulArrowConstantSpeedProcedure {
	@SubscribeEvent
	public static void onTick(Pre event) {
		if (event.getEntity() instanceof AbstractArrow arrow && arrow.getData(EnhancedEnchantingModVariables.PLAYER_VARIABLES).isSoulArrow)
			arrow.setDeltaMovement(arrow.getDeltaMovement().normalize().scale(0.45D));
	}
}