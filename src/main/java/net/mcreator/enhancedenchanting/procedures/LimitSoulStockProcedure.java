package net.mcreator.enhancedenchanting.procedures;

import net.mcreator.enhancedenchanting.init.EnhancedEnchantingModAttributes;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.Event;

import javax.annotation.Nullable;
import net.minecraft.world.entity.player.Player;

@EventBusSubscriber
public class LimitSoulStockProcedure {
	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		Player player = event.getEntity();
		int maxSouls = (int) player.getAttribute(EnhancedEnchantingModAttributes.MAX_SOULS).getValue();
		var d = player.getData(net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables.PLAYER_VARIABLES);
		if (d.souls > maxSouls)
			d.souls = maxSouls;
	}
}