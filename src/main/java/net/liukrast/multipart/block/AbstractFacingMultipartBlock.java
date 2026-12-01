package net.liukrast.multipart.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Abstract base class for multipart blocks with horizontal facing.
 * Extends {@link AbstractMultipartBlock} and adds horizontal orientation support.
 * Check {@link net.liukrast.multipart.example.ExampleFacingMultipartBlock} for an example usage
 */
@SuppressWarnings({"unused", "deprecation"})
public abstract class AbstractFacingMultipartBlock extends AbstractMultipartBlock {
    /**
     * The horizontal facing direction property (NORTH, SOUTH, EAST, WEST).
     */
    public static final DirectionProperty FACING = HorizontalBlock.FACING;

    /**
     * Constructs a new facing multipart block.
     * @param properties the block properties.
     */
    public AbstractFacingMultipartBlock(Properties properties) {
        super(properties);
    }

    /**
     * Returns the horizontal-facing direction of the block.
     * @param state the current block state.
     * @return the direction the block is facing.
     */
    @Override
    public @NotNull Direction getDirection(BlockState state) {
        return state.getValue(FACING);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockItemUseContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.@NotNull Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public @NotNull BlockState mirror(@NotNull BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
}
