package net.mcreator.enhancedenchanting.procedures;

import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.Event;

import net.minecraft.world.entity.projectile.AbstractArrow;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;

@EventBusSubscriber
public class SoulArrowConstantSpeedProcedure {
	@SubscribeEvent
	public static void onEntityTick(EntityTickEvent.Pre event) {
		if (event.getEntity() instanceof AbstractArrow arrow && arrow.level() instanceof ServerLevel level &&
		net.mcreator.enhancedenchanting.ArrowVariable.getVars(level).get(arrow, "enhanced_enchanting:soul_arrow") != 0) {
			arrow.setDeltaMovement(arrow.getDeltaMovement().normalize().scale(0.8D));
		}
	}
}