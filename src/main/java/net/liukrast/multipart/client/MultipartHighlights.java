package net.liukrast.multipart.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import org.jetbrains.annotations.ApiStatus;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client side of {@link net.liukrast.multipart.MultipartAPI#notify(BlockPos)}.
 * <p><b>Internal use only.</b></p>
 */
@ApiStatus.Internal
@OnlyIn(Dist.CLIENT)
public final class MultipartHighlights {
	private static final int DURATION = 60;
	private static final Map<BlockPos, Integer> STORED = new LinkedHashMap<>();
	private static boolean listening;

	private MultipartHighlights() {}

	/**
	 * Starts highlighting a position. Registers the tick and render listeners on the first call,
	 * so every copy of the library (it can be shaded in more than one mod) draws only its own boxes.
	 *
	 * @param pos the block position to highlight
	 */
	public static void add(BlockPos pos) {
		if (!listening) {
			listening = true;
			MinecraftForge.EVENT_BUS.addListener(MultipartHighlights::onClientTick);
			MinecraftForge.EVENT_BUS.addListener(MultipartHighlights::onRenderWorldLast);
		}
		STORED.put(pos.immutable(), DURATION);
	}

	private static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || STORED.isEmpty()) return;
		Iterator<Map.Entry<BlockPos, Integer>> iterator = STORED.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<BlockPos, Integer> entry = iterator.next();
			if (entry.getValue() <= 0) iterator.remove();
			else entry.setValue(entry.getValue() - 1);
		}
	}

	private static void onRenderWorldLast(RenderWorldLastEvent event) {
		if (STORED.isEmpty()) return;
		Minecraft mc = Minecraft.getInstance();
		Vector3d camPos = mc.gameRenderer.getMainCamera().getPosition();
		MatrixStack poseStack = event.getMatrixStack();
		IRenderTypeBuffer.Impl buffers = mc.renderBuffers().bufferSource();
		for (Map.Entry<BlockPos, Integer> entry : STORED.entrySet()) {
			AxisAlignedBB box = new AxisAlignedBB(entry.getKey()).move(-camPos.x, -camPos.y, -camPos.z);
			WorldRenderer.renderLineBox(
					poseStack,
					buffers.getBuffer(RenderType.lines()),
					box,
					1.0f, 0f, 0f, entry.getValue() / (float) DURATION
			);
		}
		buffers.endBatch(RenderType.lines());
	}
}
