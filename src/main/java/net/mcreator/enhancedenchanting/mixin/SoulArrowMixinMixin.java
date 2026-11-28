package net.mcreator.enhancedenchanting.mixin;

import net.mcreator.enhancedenchanting.network.EnhancedEnchantingModVariables;

import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.world.entity.projectile.AbstractArrow;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@Mixin(AbstractArrow.class)
public abstract class SoulArrowMixinMixin {
	private boolean isSoul() {
		return ((AbstractArrow) (Object) this).getData(EnhancedEnchantingModVariables.PLAYER_VARIABLES).isSoulArrow;
	}
	@WrapOperation(
		method = "tick",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
	))
	private VoxelShape ignoreShape(BlockState state, BlockGetter getter, BlockPos pos, Operation<VoxelShape> original) {
		if (isSoul())
			return Shapes.empty();
		return original.call(state, getter, pos);
	}
	@WrapOperation(
		method = "tick",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"
	))
	private BlockHitResult ignoreResult(Level level, ClipContext context, Operation<BlockHitResult> original) {
		if (isSoul())
			return BlockHitResult.miss(context.getTo(), Direction.getNearest(context.getTo().subtract(context.getFrom())), BlockPos.ZERO);
		return original.call(level, context);
	}
}