package net.liukrast.multipart;

import net.liukrast.multipart.client.MultipartHighlights;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * Utility class for handling temporary visualization of multipart block positions.
 *
 * <p>Use {@link #notify(BlockPos)} to request the rendering of a block highlight for a short time.</p>
 *
 * <p>This library is not a mod: it has no mod id and no entrypoint. The highlight hooks itself
 * on the Forge event bus the first time {@link #notify(BlockPos)} is called on the client.</p>
 */
public class MultipartAPI {

	private MultipartAPI() {}

	/**
	 * Requests to render a temporary red box around the given block position.
	 * The highlight will last for 60 ticks. Does nothing on a dedicated server.
	 *
	 * @param pos the block position to highlight
	 */
	public static void notify(BlockPos pos) {
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MultipartHighlights.add(pos));
	}
}
