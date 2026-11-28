package com.windanesz.tracesofthefallen.client.renderer;

import com.windanesz.tracesofthefallen.TracesOfTheFallen;
import com.windanesz.tracesofthefallen.block.BlockWetSpecimen;
import com.windanesz.tracesofthefallen.tile.TileEntityWetSpecimen;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.IRegistry;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import javax.vecmath.Matrix4f;
import java.util.ArrayList;
import java.util.List;

// Vex in the jar, drawn before the translucent layer so the glass and liquid blend over it
// Bob and twitch come from world time and position, so every client sees the same thing
@SideOnly(Side.CLIENT)
public class TileEntityWetSpecimenRenderer extends TileEntitySpecialRenderer<TileEntityWetSpecimen> {

	public static final ModelResourceLocation VEX_MODEL = new ModelResourceLocation(TracesOfTheFallen.MODID + ":wet_specimen_vex", "inventory");
	private static final ModelResourceLocation ITEM_MODEL = new ModelResourceLocation(TracesOfTheFallen.MODID + ":wet_specimen", "inventory");
	private static final String VEX_TEXTURE = TracesOfTheFallen.MODID + ":blocks/wet_specimen_vex";

	private static final int WIGGLE_WINDOW_TICKS = 40;
	// About one twitch every 5 minutes per jar
	private static final int WIGGLE_CHANCE_WINDOWS = 150;
	// Must be <= WIGGLE_WINDOW_TICKS
	private static final float WIGGLE_DURATION = 18.0F;

	// Only bob and roll, so the vex never swings into the front or back of the liquid. Re-check if the vex model changes

	private static final float BOB_AMPLITUDE = 0.3F / 16.0F;
	// Degrees
	private static final float IDLE_ROLL = 1.5F;
	// IDLE_ROLL + TWITCH_ROLL must stay <= ~6
	private static final float TWITCH_ROLL = 4.5F;
	private static final float POKE_ROLL = 4.5F;
	private static final float POKE_DURATION = 40.0F;
	// Keeps the vex inside the liquid
	private static final float MAX_ROLL = 6.0F;

	// Centre of the vex model
	private static final double PIVOT_X = 8.0D / 16.0D;
	private static final double PIVOT_Y = 7.33D / 16.0D;
	private static final double PIVOT_Z = 8.18D / 16.0D;

	@Override
	public void render(TileEntityWetSpecimen te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
		if (te.getWorld() == null) {
			return;
		}

		IBlockState state = te.getWorld().getBlockState(te.getPos());
		if (!(state.getBlock() instanceof BlockWetSpecimen)) {
			return;
		}

		IBakedModel model = Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getModelManager().getModel(VEX_MODEL);
		if (model == null) {
			return;
		}

		BlockPos pos = te.getPos();
		long worldTime = te.getWorld().getTotalWorldTime();
		float time = worldTime + partialTicks;
		float phase = (float) ((pos.getX() * 31L + pos.getY() * 17L + pos.getZ() * 47L) & 255L);

		// Idle drift - barely-there bob and tilt, as if suspended in liquid
		float bob = bob(time + phase);
		float roll = MathHelper.sin((time + phase) * 0.033F) * IDLE_ROLL;

		// The rare twitch
		long window = Math.floorDiv(worldTime, WIGGLE_WINDOW_TICKS);
		if (shouldWiggle(pos, window)) {
			float local = (worldTime - window * WIGGLE_WINDOW_TICKS) + partialTicks;
			if (local < WIGGLE_DURATION) {
				float decay = 1.0F - local / WIGGLE_DURATION;
				decay *= decay;
				roll += MathHelper.sin(local * 3.1F + 0.7F) * TWITCH_ROLL * decay;
			}
		}

		// A poke: swings away from the knock, then wobbles back and settles
		float sincePoke = (worldTime - te.getPokeTime()) + partialTicks;
		if (sincePoke >= 0.0F && sincePoke < POKE_DURATION) {
			float decay = 1.0F - sincePoke / POKE_DURATION;
			decay *= decay;
			roll += te.getPokeDirection() * MathHelper.sin(sincePoke * 0.55F) * POKE_ROLL * decay;
		}

		roll = MathHelper.clamp(roll, -MAX_ROLL, MAX_ROLL);

		int combinedLight = te.getWorld().getCombinedLight(pos, 0);
		int blockLight = combinedLight & 65535;
		int skyLight = combinedLight >> 16;

		GlStateManager.pushMatrix();
		GlStateManager.translate(x, y, z);

		// Match the blockstate's y rotation (about the block centre)
		GlStateManager.translate(0.5D, 0.0D, 0.5D);
		GlStateManager.rotate(getFacingAngle(state.getValue(BlockWetSpecimen.FACING)), 0.0F, 1.0F, 0.0F);
		GlStateManager.translate(-0.5D, bob, -0.5D);

		GlStateManager.translate(PIVOT_X, PIVOT_Y, PIVOT_Z);
		GlStateManager.rotate(roll, 0.0F, 0.0F, 1.0F);
		GlStateManager.translate(-PIVOT_X, -PIVOT_Y, -PIVOT_Z);

		bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
		GlStateManager.disableLighting();
		GlStateManager.enableRescaleNormal();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, blockLight, skyLight);
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
				GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelRenderer().renderModelBrightnessColor(model, 1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.disableBlend();
		GlStateManager.disableRescaleNormal();
		GlStateManager.enableLighting();
		GlStateManager.popMatrix();
	}

	private static float bob(float time) {
		return MathHelper.sin(time * 0.045F) * BOB_AMPLITUDE;
	}

	private static boolean shouldWiggle(BlockPos pos, long window) {
		long h = pos.toLong() ^ (window * 0x9E3779B97F4A7C15L);
		h ^= h >>> 33;
		h *= 0xFF51AFD7ED558CCDL;
		h ^= h >>> 33;
		h *= 0xC4CEB9FE1A85EC53L;
		h ^= h >>> 33;
		return (h >>> 1) % WIGGLE_CHANCE_WINDOWS == 0;
	}

	private static float getFacingAngle(EnumFacing facing) {
		switch (facing) {
			case WEST:
				return -90.0F;
			case NORTH:
				return -180.0F;
			case EAST:
				return -270.0F;
			case SOUTH:
			default:
				return 0.0F;
		}
	}

	// Held, dropped and framed jars bob the vex too, the GUI icon stays still
	public static void wrapItemModel(IRegistry<ModelResourceLocation, IBakedModel> registry) {
		IBakedModel model = registry.getObject(ITEM_MODEL);
		if (model != null) {
			registry.putObject(ITEM_MODEL, new BobbingItemModel(model));
		}
	}

	private static class BobbingItemModel extends BakedModelWrapper<IBakedModel> {

		BobbingItemModel(IBakedModel model) {
			super(model);
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
			List<BakedQuad> quads = originalModel.getQuads(state, side, rand);
			Minecraft mc = Minecraft.getMinecraft();
			if (mc.world == null || quads.isEmpty()) {
				return quads;
			}
			float offset = bob(mc.world.getTotalWorldTime() + mc.getRenderPartialTicks());
			List<BakedQuad> moved = new ArrayList<>(quads.size());
			for (BakedQuad quad : quads) {
				moved.add(VEX_TEXTURE.equals(quad.getSprite().getIconName()) ? shiftUp(quad, offset) : quad);
			}
			return moved;
		}

		@Override
		public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
			Pair<? extends IBakedModel, Matrix4f> pair = originalModel.handlePerspective(type);
			return type == ItemCameraTransforms.TransformType.GUI ? pair : Pair.of(this, pair.getRight());
		}

		private static BakedQuad shiftUp(BakedQuad quad, float dy) {
			VertexFormat format = quad.getFormat();
			int[] data = quad.getVertexData().clone();
			int stride = format.getIntegerSize();
			for (int vertex = 0; vertex < 4; vertex++) {
				// Position is the first element, so y is the second int
				int y = vertex * stride + 1;
				data[y] = Float.floatToRawIntBits(Float.intBitsToFloat(data[y]) + dy);
			}
			return new BakedQuad(data, quad.getTintIndex(), quad.getFace(), quad.getSprite(), quad.shouldApplyDiffuseLighting(), format);
		}
	}
}
