package net.mcreator.enhancedenchanting.procedures;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.Event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables;
import net.mcreator.enhancedenchanting.init.EnhancedEnchantingModAttributes;

import javax.annotation.Nullable;

@EventBusSubscriber
public class SoulRegenDoProcedure {
	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		execute(event, event.getEntity());
	}

	public static void execute(Entity entity) {
		execute(null, entity);
	}

	private static void execute(@Nullable Event event, Entity entity) {
		if (entity == null)
			return;
		double value = 0;
		if (entity.tickCount % 20 == 0)
			return;
		value = entity instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(EnhancedEnchantingModAttributes.SOUL_REGEN) ? _livingEntity0.getAttribute(EnhancedEnchantingModAttributes.SOUL_REGEN).getValue() : 0;
		if (value != 0) {
			{
				EnhancedEnchantingModVariables.PlayerVariables _vars = entity.getData(EnhancedEnchantingModVariables.PLAYER_VARIABLES);
				_vars.souls += value;
				_vars.markSyncDirty();
			}
		}
	}
}