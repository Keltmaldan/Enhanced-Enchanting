package net.mcreator.enhancedenchanting.block;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.enhancedenchanting.procedures.LavaWalkerDoProcedure;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import java.util.Map;
import java.util.HashMap;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import java.util.ArrayDeque;

@EventBusSubscriber
public class CrystalizedLavaBlock extends Block {
	public static Map<BlockPos, Integer> toKeep = new HashMap<>();
	public static CrystalizedLavaBlock current;
	public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 4);

	public CrystalizedLavaBlock() {
		super(BlockBehaviour.Properties.of().sound(SoundType.GLASS).strength(0.5f).requiresCorrectToolForDrops().noOcclusion().hasPostProcess((bs, br, bp) -> true).emissiveRendering((bs, br, bp) -> true).isRedstoneConductor((bs, br, bp) -> false));
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
		current = this;
	}

	@Override
	public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
		return adjacentBlockState.getBlock() == this ? true : super.skipRendering(state, adjacentBlockState, side);
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(AGE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		if (state == null)
			return null;
		return state.setValue(AGE, 0);
	}

	@Override
	public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
		return ItemStack.EMPTY;
	}

	@Override
	public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		world.scheduleTick(pos, this, 40);
		super.onPlace(state, world, pos, oldState, movedByPiston);
	}

	@SubscribeEvent
	public static void worldTick(Post event) {
		ArrayDeque<BlockPos> toRemove = new ArrayDeque<>();
		for (BlockPos pos : toKeep.keySet()) {
			toKeep.put(pos, toKeep.get(pos) + 1);
			if (toKeep.get(pos) == 20)
				toRemove.push(pos);
		}
		while (!toRemove.isEmpty()) {
			toKeep.remove(toRemove.pop());
		}
	}

	@Override
	public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		super.tick(state, world, pos, random);
		state = state.setValue(AGE, state.getValue(AGE) + 1);
		if (state.getValue(AGE) >= 4) {
			world.destroyBlock(pos, false, null, 0);
			world.setBlock(pos, Blocks.LAVA.defaultBlockState(), 0);
			toKeep.put(pos, 0);
		} else {
			world.setBlockAndUpdate(pos, state);
		}
		world.scheduleTick(pos, this, 40);
	}
}