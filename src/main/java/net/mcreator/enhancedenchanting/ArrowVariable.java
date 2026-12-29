package net.mcreator.enhancedenchanting;

import net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables;

import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import java.util.Map;
import java.util.HashMap;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup.Provider;
import java.util.UUID;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import java.util.function.Predicate;

@EventBusSubscriber
public class ArrowVariable extends SavedData {
	//TODO fill
	private static final String[] ENCHANTS = {
		"enhanced_enchanting:velocity",
		"enhanced_enchanting:void_arrow"
	};
	private static final Map<String, Predicate<AbstractArrow>> PREDICATES = Map.of(
		"enhanced_enchanting:void_arrow", arrow -> {
			Entity owner = arrow.getOwner();
			if (owner == null)
				return false;
			EnhancedEnchantingModVariables.PlayerVariables vars = owner.getData(EnhancedEnchantingModVariables.PLAYER_VARIABLES);
			if (vars.souls < 0)
				return false;
			vars.souls--;
			vars.markSyncDirty();
			arrow.setNoGravity(true);
			return true;
		}
	);
	public static final SavedData.Factory<ArrowVariable> FACTORY = new SavedData.Factory<>(
		ArrowVariable::new, ArrowVariable::load, null
	);	
	public static ArrowVariable load(CompoundTag tag, Provider registries) {
		ArrowVariable vars = new ArrowVariable();
		long[] uuids = tag.getLongArray("eee_arrow_vars_uuids");
		{
			long most = 0;
			int i = 0;
			for (long least : uuids) {
				i %= 2;
				if (i == 0) {
					most = least;
				}
				else {
					UUID uuid = new UUID(most, least);
					Map<String, Integer> value = new HashMap<>();
					for (String var_name : ENCHANTS) {
						String location = "eee_arrow_vars_" + uuid.toString() + "_" + var_name;
						if (tag.contains(location))
							value.put(var_name, tag.getInt(location));
					}
					vars.values.put(uuid, value);
				}
				i++;
			}
		}
		return vars;
	}
	@Override
	public CompoundTag save(CompoundTag tag, Provider registries) {
		long[] uuids = new long[this.values.keySet().size() * 2];
		int i = 0;
		for (UUID uuid : this.values.keySet()) {
			uuids[i++] = uuid.getMostSignificantBits();
			uuids[i++] = uuid.getLeastSignificantBits();
			Map<String, Integer> value = this.values.get(uuid);
			for (String var_name : ENCHANTS) {
				if (value.keySet().contains(var_name))
					tag.putInt("eee_arrow_vars_" + uuid.toString() + "_" + var_name, value.get(var_name).intValue());
			}
		}
		tag.putLongArray("eee_arrow_vars_uuids", uuids);
		return tag;
	}
	public static ArrowVariable getVars(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(FACTORY, "eee_arrow_vars");
	}
	
	public Map<UUID, Map<String, Integer>> values = new HashMap<>();
	
	public void set(AbstractArrow arrow, String name, Integer value) {
		if (this.values.get(arrow.getUUID()) == null)
			this.values.put(arrow.getUUID(), new HashMap<String, Integer>());
		this.values.get(arrow.getUUID()).put(name, value);
		this.setDirty();
	}
	public int get(AbstractArrow arrow, String name) {
		return values.containsKey(arrow.getUUID()) && values.get(arrow.getUUID()).containsKey(name) ? values.get(arrow.getUUID()).get(name) : 0;
	}

	@SubscribeEvent
	public static void addArrow(EntityJoinLevelEvent event) {
		if (event.getEntity() instanceof AbstractArrow arrow && arrow.level() instanceof ServerLevel level) {
			ArrowVariable vars = getVars(level);
			if (arrow.getWeaponItem() == null)
				return;
			ItemEnchantments enchants = arrow.getWeaponItem().get(DataComponents.ENCHANTMENTS);
			for (Holder<Enchantment> enchant : enchants.keySet()) {
				String name = enchant.getRegisteredName();
				if (PREDICATES.containsKey(name) && !PREDICATES.get(name).test(arrow))
					continue;
				vars.set(arrow, name, enchants.getLevel(enchant));
			}
		}
	}
	@SubscribeEvent
	public static void removeArrow(EntityLeaveLevelEvent event) {
		if (event.getEntity() instanceof AbstractArrow arrow && arrow.level() instanceof ServerLevel level) {
			ArrowVariable vars = getVars(level);
			if (vars.values.keySet().contains(arrow.getUUID()))
				vars.values.remove(arrow.getUUID());
		}
	}
}