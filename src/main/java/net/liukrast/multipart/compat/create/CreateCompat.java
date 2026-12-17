package net.liukrast.multipart.compat.create;

import com.simibubi.create.api.contraption.BlockMovementChecks;
import net.liukrast.multipart.block.IMultipartBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Makes the structures moved by Create take whole multipart blocks.
 * <p>
 * Create takes the blocks attached to the ones it moves. Each part of a multipart block is attached to the other parts
 * of the same block, so taking one part takes all of them instead of splitting the block.
 * <p><b>Internal use only.</b></p>
 */
public final class CreateCompat {
    private CreateCompat() {}

    public static void init(IEventBus bus) {
        bus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(CreateCompat::register));
    }

    private static void register() {
        BlockMovementChecks.registerAttachedCheck((state, level, pos, direction) -> {
            if (!(state.getBlock() instanceof IMultipartBlock multipart)) return BlockMovementChecks.CheckResult.PASS;
            BlockPos otherPos = pos.relative(direction);
            BlockState other = level.getBlockState(otherPos);
            return isSameMultipart(multipart, state, pos, other, otherPos)
                    ? BlockMovementChecks.CheckResult.SUCCESS : BlockMovementChecks.CheckResult.PASS;
        });
    }

    private static boolean isSameMultipart(IMultipartBlock multipart, BlockState state, BlockPos pos, BlockState other, BlockPos otherPos) {
        if (!other.is(state.getBlock())) return false;
        try {
            return multipart.getControllerPos(otherPos, other).equals(multipart.getControllerPos(pos, state));
        } catch (RuntimeException e) {
            // A block may not have the multipart properties in every state: it is not part of a multipart then
            return false;
        }
    }
}
