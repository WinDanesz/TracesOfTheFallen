package com.windanesz.tracesofthefallen.compat.jei;

import com.windanesz.tracesofthefallen.Settings;
import com.windanesz.tracesofthefallen.TracesOfTheFallen;
import com.windanesz.tracesofthefallen.entity.EntityGlassFloat;
import com.windanesz.tracesofthefallen.init.ModBlocks;
import com.windanesz.tracesofthefallen.init.ModItems;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IDrawableStatic;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GlassFloatCategory implements IRecipeCategory<GlassFloatCategory.Wrapper> {

    public static final String UID = TracesOfTheFallen.MODID + ".glass_float";

    private static final int FLOAT_SLOT = 0;
    private static final int ROPE_SLOT = 1;
    private static final int HOOK_SLOT = 2;
    private static final int CATCH_SLOT = 3;

    private static final int WIDTH = 140;
    private static final int HEIGHT = 50;
    private static final int TEXT_COLOR = 0x404040;

    private static final int SLOT_Y = 4;
    private static final int FLOAT_X = 4;
    private static final int ROPE_X = 30;
    private static final int HOOK_X = 50;
    private static final int ARROW_X = 80;
    private static final int CATCH_X = 114;
    private static final int LINE_1_Y = 28;
    private static final int LINE_2_Y = 40;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableStatic slot;
    private final IDrawableStatic arrow;

    public GlassFloatCategory(IGuiHelper guiHelper) {
        background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        icon = guiHelper.createDrawableIngredient(new ItemStack(ModBlocks.glass_float_clear_blue));
        slot = guiHelper.getSlotDrawable();
        arrow = guiHelper.createDrawable(new ResourceLocation("textures/gui/container/furnace.png"), 79, 34, 24, 17);
    }

    @Override
    public String getUid() {
        return UID;
    }

    @Override
    public String getTitle() {
        return I18n.format("jei.totf:glass_float.title");
    }

    @Override
    public String getModName() {
        return TracesOfTheFallen.MODNAME;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void drawExtras(Minecraft minecraft) {
        slot.draw(minecraft, FLOAT_X, SLOT_Y);
        slot.draw(minecraft, ROPE_X, SLOT_Y);
        slot.draw(minecraft, HOOK_X, SLOT_Y);
        slot.draw(minecraft, CATCH_X, SLOT_Y);
        arrow.draw(minecraft, ARROW_X, SLOT_Y + 1);
        minecraft.fontRenderer.drawString("+", FLOAT_X + 20, SLOT_Y + 5, TEXT_COLOR);
    }

    @Override
    public void setRecipe(IRecipeLayout layout, Wrapper wrapper, IIngredients ingredients) {
        IGuiItemStackGroup stacks = layout.getItemStacks();
        stacks.init(FLOAT_SLOT, true, FLOAT_X, SLOT_Y);
        stacks.init(ROPE_SLOT, true, ROPE_X, SLOT_Y);
        stacks.init(HOOK_SLOT, true, HOOK_X, SLOT_Y);
        stacks.init(CATCH_SLOT, false, CATCH_X, SLOT_Y);
        stacks.addTooltipCallback((slotIndex, input, ingredient, tooltip) -> {
            if (slotIndex == FLOAT_SLOT) {
                tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:glass_float.float.tooltip"));
            } else if (slotIndex == ROPE_SLOT) {
                tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:glass_float.rope.tooltip", Settings.miscSettings.glassFloatMaxRopeLength));
            } else if (slotIndex == HOOK_SLOT) {
                tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:glass_float.hook.tooltip"));
            } else if (slotIndex == CATCH_SLOT) {
                tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:glass_float.catch.tooltip", formatPercent(Settings.miscSettings.glassFloatFurredTroutChance)));
            }
        });
        stacks.set(ingredients);
    }

    private static String formatPercent(double chance) {
        double percent = chance * 100.0D;
        return percent == Math.floor(percent) ? String.valueOf((int) percent) : String.valueOf(percent);
    }

    public static List<Wrapper> getRecipes() {
        Wrapper wrapper = new Wrapper();
        return wrapper.isDisplayable() ? Collections.singletonList(wrapper) : Collections.<Wrapper>emptyList();
    }

    // Not the beached ones
    public static List<ItemStack> getFloatStacks() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Block block : Arrays.asList(ModBlocks.glass_float_clear_blue, ModBlocks.glass_float_wine_green,
                ModBlocks.glass_float_longing_blue, ModBlocks.glass_float_blood_red)) {
            if (block != null) {
                stacks.add(new ItemStack(block));
            }
        }
        return stacks;
    }

    public static class Wrapper implements IRecipeWrapper {
        private final List<ItemStack> floats;
        private final List<ItemStack> ropes;
        private final List<ItemStack> catches;

        Wrapper() {
            this.floats = getFloatStacks();
            this.ropes = new ArrayList<>();
            // One hook needs two rope segments
            for (ItemStack rope : EntityGlassFloat.getRopeItemStacks()) {
                ItemStack pair = rope.copy();
                pair.setCount(2);
                this.ropes.add(pair);
            }
            this.catches = new ArrayList<>();
            for (ItemFishFood.FishType type : ItemFishFood.FishType.values()) {
                this.catches.add(new ItemStack(Items.FISH, 1, type.getMetadata()));
            }
            if (ModItems.furred_trout != null) {
                this.catches.add(new ItemStack(ModItems.furred_trout));
            }
            this.catches.add(new ItemStack(Items.DYE, 1, 0)); // ink sac, from a caught squid
        }

        boolean isDisplayable() {
            return !floats.isEmpty() && !ropes.isEmpty();
        }

        @Override
        public void getIngredients(IIngredients ingredients) {
            List<List<ItemStack>> inputs = new ArrayList<>();
            inputs.add(floats);
            inputs.add(ropes);
            inputs.add(Collections.singletonList(new ItemStack(Items.IRON_NUGGET)));
            ingredients.setInputLists(ItemStack.class, inputs);
            ingredients.setOutputLists(ItemStack.class, Collections.singletonList(catches));
        }

        @Override
        public void drawInfo(Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
            drawCentered(minecraft, I18n.format("jei.totf:glass_float.water"), recipeWidth, LINE_1_Y, TEXT_COLOR);
            drawCentered(minecraft, I18n.format("jei.totf:glass_float.hooks"), recipeWidth, LINE_2_Y, TEXT_COLOR);
        }

        @Override
        public List<String> getTooltipStrings(int mouseX, int mouseY) {
            if (mouseY >= LINE_1_Y - 1 && mouseY < LINE_2_Y - 1) {
                return Collections.singletonList(I18n.format("jei.totf:glass_float.water.tooltip"));
            }
            if (mouseY >= LINE_2_Y - 1) {
                return Collections.singletonList(I18n.format("jei.totf:glass_float.hooks.tooltip", getMinSeconds(), getMaxSeconds()));
            }
            return Collections.emptyList();
        }

        private static void drawCentered(Minecraft minecraft, String text, int width, int y, int color) {
            minecraft.fontRenderer.drawString(text, (width - minecraft.fontRenderer.getStringWidth(text)) / 2, y, color);
        }

        // Same clamping as EntityGlassFloat.rollCatchDelay
        private static int getMinSeconds() {
            return Math.max(1, Settings.miscSettings.glassFloatMinCatchSeconds);
        }

        private static int getMaxSeconds() {
            return Math.max(getMinSeconds(), Settings.miscSettings.glassFloatMaxCatchSeconds);
        }
    }
}
