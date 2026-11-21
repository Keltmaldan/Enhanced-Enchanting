package net.mcreator.enhancedenchanting.procedures;

import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.Event;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.BlockPos;

import net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables;
import net.mcreator.enhancedenchanting.init.EnhancedEnchantingModParticleTypes;
import net.mcreator.enhancedenchanting.init.EnhancedEnchantingModAttributes;

import javax.annotation.Nullable;

@EventBusSubscriber
public class EntityKilledProcedure {
	@SubscribeEvent
	public static void onEntityDeath(LivingDeathEvent event) {
		if (event.getEntity() != null) {
			execute(event, event.getEntity().level(), event.getEntity(), event.getSource().getEntity());
		}
	}

	public static void execute(LevelAccessor world, Entity entity, Entity sourceentity) {
		execute(null, world, entity, sourceentity);
	}

	private static void execute(@Nullable Event event, LevelAccessor world, Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return;
		double sg = 0;
		double ms = 0;
		sg = sourceentity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(EnhancedEnchantingModAttributes.SOUL_GATHERING)
				? _livingEntity1.getAttribute(EnhancedEnchantingModAttributes.SOUL_GATHERING).getValue()
				: 0;
		ms = sourceentity instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(EnhancedEnchantingModAttributes.MAX_SOULS) ? _livingEntity2.getAttribute(EnhancedEnchantingModAttributes.MAX_SOULS).getValue() : 0;
		if (sg != 0) {
			var d = sourceentity.getData(EnhancedEnchantingModVariables.PLAYER_VARIABLES);
			d.souls = Double.min(d.souls + sg, ms);
			BlockPos pos = entity.blockPosition();
			if (world instanceof ServerLevel _level)
				_level.sendParticles((SimpleParticleType) (EnhancedEnchantingModParticleTypes.SOUL.get()), pos.getX(), pos.getY(), pos.getZ(), 5, 1, 1, 1, 0);
			d.markSyncDirty();
		}
	}
}