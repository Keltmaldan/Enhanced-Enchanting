/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.enhancedenchanting.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;

import net.mcreator.enhancedenchanting.EnhancedEnchantingMod;

@EventBusSubscriber
public class EnhancedEnchantingModAttributes {
	public static final DeferredRegister<Attribute> REGISTRY = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, EnhancedEnchantingMod.MODID);
	public static final DeferredHolder<Attribute, Attribute> SOUL_GATHERING = REGISTRY.register("soul_gathering", () -> new RangedAttribute("attribute.enhanced_enchanting.soul_gathering", 0d, 0d, 10d).setSyncable(true));
	public static final DeferredHolder<Attribute, Attribute> MAX_SOULS = REGISTRY.register("max_souls", () -> new RangedAttribute("attribute.enhanced_enchanting.max_souls", 10d, 0d, 64d).setSyncable(true));
	public static final DeferredHolder<Attribute, Attribute> SOUL_REGEN = REGISTRY.register("soul_regen", () -> new RangedAttribute("attribute.enhanced_enchanting.soul_regen", 0d, 0d, 255d).setSyncable(true));

	@SubscribeEvent
	public static void addAttributes(EntityAttributeModificationEvent event) {
		event.add(EntityType.PLAYER, SOUL_GATHERING);
		event.add(EntityType.PLAYER, MAX_SOULS);
		event.add(EntityType.PLAYER, SOUL_REGEN);
	}
}