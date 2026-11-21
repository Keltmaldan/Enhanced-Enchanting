package net.mcreator.enhancedenchanting.procedures;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables;

@EventBusSubscriber
public class SoulProtectionDoProcedure {
	@SubscribeEvent(priority = EventPriority.LOWEST) //calculate the armor before (normally)
	public static void onHit(LivingDamageEvent.Pre event) {
		LivingEntity entity = event.getEntity();
		var d = entity.getData(EnhancedEnchantingModVariables.PLAYER_VARIABLES);
		Holder<Enchantment> soulProtection = entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("enhanced_enchanting:soul_protection")));
		double enchantLvl = 0d;
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (!slot.isArmor())
				continue;
			enchantLvl += (double) entity.getItemBySlot(slot).getEnchantmentLevel(soulProtection);
		}
		//System.out.println(event.getOriginalDamage());
		if (enchantLvl != 0 && d.souls != 0d) {
			float reducing = (float) Double.max(d.souls, enchantLvl);
			float oldAmount = event.getOriginalDamage();
			event.setNewDamage((float) Double.max(oldAmount - reducing, 0));
			d.souls = (double) (int) Double.max(d.souls - Double.min(enchantLvl, oldAmount), 0);
			d.markSyncDirty();
			
		}
	}
}