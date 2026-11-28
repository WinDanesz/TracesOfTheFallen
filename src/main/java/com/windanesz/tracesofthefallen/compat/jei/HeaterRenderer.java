package com.windanesz.tracesofthefallen.compat.jei;

import com.windanesz.tracesofthefallen.init.ModBlocks;
import com.windanesz.tracesofthefallen.tile.TileEntityPorcelainVessel;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HeaterRenderer implements IIngredientRenderer<ItemStack> {

    public static final int WIDTH = 22;
    public static final int HEIGHT = 28;
    // Item icons use 10, bigger here so the pot reads well
    private static final float SCALE = 16;
    // Where the block's centre falls in the scene, which leaves room above it for the pot
    private static final float CENTER_X = WIDTH / 2F;
    private static final float CENTER_Y = 15;

    private final IIngredientRenderer<ItemStack> itemRenderer;
    private final List<ItemStack> stacks = new ArrayList<>();
    private final List<IBlockState> states = new ArrayList<>();
    private final ItemStack potStack = new ItemStack(ModBlocks.porcelain_pot);

    public HeaterRenderer(IIngredientRenderer<ItemStack> itemRenderer) {
        this.itemRenderer = itemRenderer;
        // Block registry order, so the vanilla furnace comes first
        for (Block block : Block.REGISTRY) {
            IBlockState heatingState = TileEntityPorcelainVessel.getHeatingState(block);
            if (heatingState == null) {
                continue;
            }
            for (ItemStack stack : getBlockStacks(block)) {
                if (getIndex(stack) < 0) {
                    stacks.add(stack);
                    states.add(heatingState);
                }
            }
        }
    }

    public List<ItemStack> getStacks() {
        return stacks;
    }

    @Override
    public void render(Minecraft minecraft, int xPosition, int yPosition, @Nullable ItemStack heater) {
        if (heater == null) {
            return;
        }
        int index = getIndex(heater);
        IBlockState heaterState = index < 0 ? null : states.get(index);

        ITextureObject blocksTexture = minecraft.getTextureManager().getTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        minecraft.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        blocksTexture.setBlurMipmap(false, false);
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();

        // The view of a block's item icon (RenderItem.renderItemModelIntoGUI with the block model's gui transform), larger
        GlStateManager.translate(xPosition + CENTER_X, yPosition + CENTER_Y, 100.0F);
        GlStateManager.scale(SCALE, -SCALE, SCALE);
        GlStateManager.rotate(30.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(225.0F, 0.0F, 1.0F, 0.0F);
        renderBlock(minecraft, heaterState, heater);

        // The pot stands on the block's top face, turned the way its own icon shows it
        GlStateManager.translate(0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
        renderBlock(minecraft, ModBlocks.porcelain_pot.getDefaultState(), potStack);

        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        blocksTexture.restoreLastBlurMipmap();
    }

    @Override
    public List<String> getTooltip(Minecraft minecraft, ItemStack ingredient, ITooltipFlag tooltipFlag) {
        return itemRenderer.getTooltip(minecraft, ingredient, tooltipFlag);
    }

    @Override
    public FontRenderer getFontRenderer(Minecraft minecraft, ItemStack ingredient) {
        return itemRenderer.getFontRenderer(minecraft, ingredient);
    }

    // Falls back to the item model if there's no block model
    private static void renderBlock(Minecraft minecraft, @Nullable IBlockState state, ItemStack fallback) {
        if (state != null && state.getRenderType() == EnumBlockRenderType.MODEL) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            // renderBlockBrightness first turns the block a quarter around its corner, undo that
            GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
            minecraft.getBlockRendererDispatcher().renderBlockBrightness(state, 1.0F);
            GlStateManager.popMatrix();
        } else {
            // Item models are drawn centred on the origin already
            RenderItem renderItem = minecraft.getRenderItem();
            renderItem.renderItem(fallback, renderItem.getItemModelWithOverrides(fallback, null, null));
        }
    }

    private int getIndex(ItemStack stack) {
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack listed = stacks.get(i);
            if (ItemStack.areItemsEqual(listed, stack) && ItemStack.areItemStackTagsEqual(listed, stack)) {
                return i;
            }
        }
        return -1;
    }

    private static List<ItemStack> getBlockStacks(Block block) {
        Item item = Item.getItemFromBlock(block);
        if (item != Items.AIR) {
            return TeapotCategory.getVariants(item);
        }
        // Blocks without an item of their own, such as the lit furnace, show the item they are picked as
        try {
            ItemStack picked = block.getItem(null, BlockPos.ORIGIN, block.getDefaultState());
            if (!picked.isEmpty()) {
                return Collections.singletonList(picked);
            }
        } catch (Exception ignored) {
        }
        return Collections.emptyList();
    }
}
