package net.mcreator.minigames.block;

import java.util.function.Function;
import net.mcreator.minigames.block.entity.SprucePewLeftBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;


















public class SprucePewLeftBlock extends Block
implements EntityBlock
{
public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
private final Function<BlockState, VoxelShape> shapes = this.makeShapes();
public SprucePewLeftBlock(BlockBehaviour.Properties properties) {
super(
properties
.sound(SoundType.WOOD)
.strength(1f, 10f)
.noOcclusion()
.isRedstoneConductor((bs, br, bp) -> false)
);
this.registerDefaultState(this.stateDefinition.any()
.setValue(FACING, Direction.NORTH)
);
}
private Function<BlockState, VoxelShape> makeShapes() {
return this.getShapeForEachState(state -> {
return switch (state.getValue(FACING)) {
case NORTH ->
Shapes.or(
box(0, 7, 4,
16, 8, 16)
,
box(15, 0, 3,
16, 14, 16)
,
box(15, 14, 12,
16, 26, 16)
)
;
case EAST ->
Shapes.or(
box(0, 7, 0,
12, 8, 16)
,
box(0, 0, 15,
13, 14, 16)
,
box(0, 14, 15,
4, 26, 16)
)
;
case WEST ->
Shapes.or(
box(4, 7, 0,
16, 8, 16)
,
box(3, 0, 0,
16, 14, 1)
,
box(12, 14, 0,
16, 26, 1)
)
;
default ->
Shapes.or(
box(0, 7, 0,
16, 8, 12)
,
box(0, 0, 0,
1, 14, 13)
,
box(0, 14, 0,
1, 26, 4)
)
;
}
;
}
);
}
@Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
return shapes.apply(state);
}
@Override protected RenderShape getRenderShape(BlockState state) {
return RenderShape.INVISIBLE;
}
@Override public boolean propagatesSkylightDown(BlockState state) {
return true;
}
@Override public int getLightDampening(BlockState state) {
return 0;
}
@Override public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
return Shapes.empty();
}
@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
super.createBlockStateDefinition(builder);
builder.add(FACING);
}
@Override public BlockState getStateForPlacement(BlockPlaceContext context) {
BlockState state = super.getStateForPlacement(context);
if (state == null) return null;
return state
.setValue(FACING, context.getHorizontalDirection().getOpposite())
;
}
public BlockState rotate(BlockState state, Rotation rot) {
return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
}
public BlockState mirror(BlockState state, Mirror mirrorIn) {
return state.rotate(mirrorIn.getRotation(state.getValue(FACING)));
}
@Override public MenuProvider getMenuProvider(BlockState state, Level worldIn, BlockPos pos) {
BlockEntity tileEntity = worldIn.getBlockEntity(pos);
return tileEntity instanceof MenuProvider menuProvider ? menuProvider : null;
}
@Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
return new SprucePewLeftBlockEntity(pos, state);
}
@Override
public boolean triggerEvent(BlockState state, Level world, BlockPos pos, int eventID, int eventParam) {
super.triggerEvent(state, world, pos, eventID, eventParam);
BlockEntity blockEntity = world.getBlockEntity(pos);
return blockEntity != null && blockEntity.triggerEvent(eventID, eventParam);
}
@Override protected void affectNeighborsAfterRemoval(BlockState blockstate, ServerLevel world, BlockPos blockpos, boolean flag) {
Containers.updateNeighboursAfterDestroy(blockstate, world, blockpos);
}
@Override public boolean hasAnalogOutputSignal(BlockState state) {
return true;
}
@Override public int getAnalogOutputSignal(BlockState blockState, Level world, BlockPos pos, Direction direction) {
BlockEntity tileentity = world.getBlockEntity(pos);
if (tileentity instanceof SprucePewLeftBlockEntity be)
return AbstractContainerMenu.getRedstoneSignalFromContainer(be);
else
return 0;
}
}

