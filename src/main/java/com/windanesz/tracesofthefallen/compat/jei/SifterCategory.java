package com.windanesz.tracesofthefallen.compat.jei;

import com.windanesz.tracesofthefallen.TracesOfTheFallen;
import com.windanesz.tracesofthefallen.entity.EntityAncestralSifter;
import com.windanesz.tracesofthefallen.init.ModBlocks;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IDrawableStatic;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.DimensionType;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidBlock;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class SifterCategory implements IRecipeCategory<SifterCategory.Wrapper> {

    public static final String UID = TracesOfTheFallen.MODID + ".sifter";

    private static final ResourceLocation FURNACE_TEXTURE = new ResourceLocation("textures/gui/container/furnace.png");

    private static final int SIFTER_SLOT = 0;
    private static final int FIRST_DROP_SLOT = 1;
    private static final int FLUID_SLOT = 0;

    private static final int WIDTH = 150;
    private static final int HEIGHT = 54;
    private static final int TEXT_COLOR = 0x404040;

    private static final int SLOT_SIZE = 18;
    private static final int SIFTER_X = 4;
    private static final int SIFTER_Y = 4;
    private static final int MEDIUM_Y = SIFTER_Y + SLOT_SIZE;
    private static final int ARROW_X = 28;
    private static final int ARROW_Y = 14;
    private static final int GRID_X = 54;
    private static final int GRID_Y = SIFTER_Y;
    private static final int GRID_COLUMNS = 5;
    private static final int GRID_ROWS = 2;
    static final int MAX_DROPS = GRID_COLUMNS * GRID_ROWS;
    private static final int PLACE_Y = 44;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableStatic slot;
    private final IDrawableStatic arrow;

    public SifterCategory(IGuiHelper guiHelper) {
        background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        icon = guiHelper.createDrawableIngredient(new ItemStack(ModBlocks.ancestral_sifter_golden));
        slot = guiHelper.getSlotDrawable();
        arrow = guiHelper.createDrawable(FURNACE_TEXTURE, 79, 34, 24, 17);
    }

    @Override
    public String getUid() {
        return UID;
    }

    @Override
    public String getTitle() {
        return I18n.format("jei.totf:sifter.title");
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
        slot.draw(minecraft, SIFTER_X, SIFTER_Y);
        for (int i = 0; i < MAX_DROPS; i++) {
            slot.draw(minecraft, dropX(i), dropY(i));
        }
        arrow.draw(minecraft, ARROW_X, ARROW_Y);
    }

    @Override
    public void setRecipe(IRecipeLayout layout, Wrapper wrapper, IIngredients ingredients) {
        IGuiItemStackGroup stacks = layout.getItemStacks();
        stacks.init(SIFTER_SLOT, true, SIFTER_X, SIFTER_Y);
        for (int i = 0; i < wrapper.drops.size(); i++) {
            stacks.init(FIRST_DROP_SLOT + i, false, dropX(i), dropY(i));
        }
        stacks.addTooltipCallback((slotIndex, input, ingredient, tooltip) -> {
            if (slotIndex == SIFTER_SLOT) {
                addSifterTooltip(tooltip);
            } else if (slotIndex >= FIRST_DROP_SLOT && slotIndex - FIRST_DROP_SLOT < wrapper.drops.size()) {
                addDropTooltip(tooltip, wrapper.drops.get(slotIndex - FIRST_DROP_SLOT).drop);
            }
        });
        stacks.set(ingredients);

        if (wrapper.fluid != null) {
            // Fluid slots have no padding, so they sit one pixel inside the frame like the items do
            IGuiFluidStackGroup fluids = layout.getFluidStacks();
            fluids.init(FLUID_SLOT, true, SIFTER_X + 1, MEDIUM_Y + 1, 16, 16, wrapper.fluid.amount, false, null);
            fluids.addTooltipCallback((slotIndex, input, ingredient, tooltip) ->
                    tooltip.add(TextFormatting.GRAY + wrapper.getMediumText()));
            fluids.set(ingredients);
        }
    }

    private static int dropX(int index) {
        return GRID_X + (index % GRID_COLUMNS) * SLOT_SIZE;
    }

    private static int dropY(int index) {
        return GRID_Y + (index / GRID_COLUMNS) * SLOT_SIZE;
    }

    private static void addSifterTooltip(List<String> tooltip) {
        tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:sifter.interval", formatSeconds(EntityAncestralSifter.getConfiguredLootInterval())));
        tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:sifter.durability", EntityAncestralSifter.getConfiguredDurability(),
                EntityAncestralSifter.REPAIR_FEATHER_COST, EntityAncestralSifter.REPAIR_STRING_COST));
        tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:sifter.collect", EntityAncestralSifter.getConfiguredSlots()));
    }

    private static void addDropTooltip(List<String> tooltip, SifterLootTables.Drop drop) {
        tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:sifter.chance", formatPercent(drop.chance)));
        if (drop.maxCount != drop.minCount) {
            tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:sifter.amount", drop.minCount, drop.maxCount));
        }
        if (drop.minRolls != 1 || drop.maxRolls != 1) {
            String rolls = drop.minRolls == drop.maxRolls ? String.valueOf(drop.minRolls) : drop.minRolls + "-" + drop.maxRolls;
            tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:sifter.rolls", rolls));
        }
        if (drop.conditional) {
            tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:sifter.conditional"));
        }
    }

    private static String formatSeconds(int ticks) {
        return ticks % 20 == 0 ? String.valueOf(ticks / 20) : String.format(Locale.ROOT, "%.1f", ticks / 20.0F);
    }

    static String formatPercent(double chance) {
        double percent = chance * 100.0D;
        if (percent >= 10.0D || percent == Math.rint(percent)) {
            return String.valueOf(Math.round(percent));
        }
        return String.format(Locale.ROOT, "%.1f", percent);
    }

    public static List<Wrapper> getRecipes(IGuiHelper guiHelper) {
        IDrawableStatic slot = guiHelper.getSlotDrawable();
        List<ItemStack> sifters = new ArrayList<>();
        for (Block block : Arrays.asList(ModBlocks.ancestral_sifter_golden, ModBlocks.ancestral_sifter_red)) {
            if (block != null) {
                sifters.add(new ItemStack(block));
            }
        }
        if (sifters.isEmpty()) {
            return Collections.emptyList();
        }

        List<Wrapper> wrappers = new ArrayList<>();
        for (SifterLootTables.Table table : SifterLootTables.load()) {
            FluidStack fluid = null;
            if (table.medium != SifterLootTables.Medium.AIR) {
                fluid = getFluid(table);
                if (fluid == null) {
                    continue; // a modded fluid that is not installed
                }
            }

            List<DisplayedDrop> drops = new ArrayList<>();
            for (SifterLootTables.Drop drop : table.drops) {
                Item item = Item.REGISTRY.getObject(drop.item);
                if (item != null) {
                    drops.add(new DisplayedDrop(drop, new ItemStack(item, drop.minCount, drop.meta)));
                }
            }
            // Tables with more drops than the grid holds continue on further pages
            for (int start = 0; start < drops.size(); start += MAX_DROPS) {
                wrappers.add(new Wrapper(table, fluid, sifters, slot, drops.subList(start, Math.min(drops.size(), start + MAX_DROPS))));
            }
        }
        return wrappers;
    }

    @Nullable
    private static FluidStack getFluid(SifterLootTables.Table table) {
        Fluid fluid;
        switch (table.medium) {
            case WATER:
                fluid = FluidRegistry.WATER;
                break;
            case LAVA:
                fluid = FluidRegistry.LAVA;
                break;
            default:
                if (table.fluidBlock == null || !Block.REGISTRY.containsKey(table.fluidBlock)) {
                    return null;
                }
                Block block = Block.REGISTRY.getObject(table.fluidBlock);
                fluid = FluidRegistry.lookupFluidForBlock(block);
                if (fluid == null && block instanceof IFluidBlock) {
                    fluid = ((IFluidBlock) block).getFluid();
                }
        }
        return fluid == null ? null : new FluidStack(fluid, Fluid.BUCKET_VOLUME);
    }

    private static final class DisplayedDrop {
        final SifterLootTables.Drop drop;
        final ItemStack stack;

        DisplayedDrop(SifterLootTables.Drop drop, ItemStack stack) {
            this.drop = drop;
            this.stack = stack;
        }
    }

    public static class Wrapper implements IRecipeWrapper {
        private final SifterLootTables.Table table;
        @Nullable
        private final FluidStack fluid;
        private final List<ItemStack> sifters;
        private final IDrawableStatic slot;
        private final List<DisplayedDrop> drops;
        // Built on first draw, once the language is loaded
        @Nullable
        private String place;

        Wrapper(SifterLootTables.Table table, @Nullable FluidStack fluid, List<ItemStack> sifters, IDrawableStatic slot, List<DisplayedDrop> drops) {
            this.table = table;
            this.fluid = fluid;
            this.sifters = sifters;
            this.slot = slot;
            this.drops = new ArrayList<>(drops);
        }

        @Override
        public void getIngredients(IIngredients ingredients) {
            ingredients.setInputLists(ItemStack.class, Collections.singletonList(sifters));
            if (fluid != null) {
                ingredients.setInput(FluidStack.class, fluid);
            }
            List<List<ItemStack>> outputs = new ArrayList<>();
            for (DisplayedDrop drop : drops) {
                outputs.add(Collections.singletonList(drop.stack));
            }
            ingredients.setOutputLists(ItemStack.class, outputs);
        }

        @Override
        public void drawInfo(Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
            if (fluid != null) {
                // Drawn here rather than in drawExtras, as a sifter in air has no medium slot
                slot.draw(minecraft, SIFTER_X, MEDIUM_Y);
            }
            FontRenderer font = minecraft.fontRenderer;
            String text = getDisplayedPlace(font, recipeWidth);
            font.drawString(text, (recipeWidth - font.getStringWidth(text)) / 2, PLACE_Y, TEXT_COLOR);
        }

        @Override
        public List<String> getTooltipStrings(int mouseX, int mouseY) {
            if (mouseY < PLACE_Y - 1) {
                return Collections.emptyList();
            }
            FontRenderer font = Minecraft.getMinecraft().fontRenderer;
            List<String> lines = new ArrayList<>();
            if (!getDisplayedPlace(font, WIDTH).equals(getPlace())) {
                lines.add(getPlace());
            }
            lines.add(TextFormatting.GRAY + getMediumText());
            lines.add(TextFormatting.GRAY + I18n.format(table.isDefault() ? "jei.totf:sifter.default.tooltip" : "jei.totf:sifter.specific.tooltip"));
            if (table.nothingChance >= 0) {
                lines.add(TextFormatting.GRAY + I18n.format("jei.totf:sifter.nothing", formatPercent(table.nothingChance)));
            }
            return lines;
        }

        String getMediumText() {
            if (fluid == null) {
                return I18n.format("jei.totf:sifter.medium.air");
            }
            return I18n.format("jei.totf:sifter.medium.fluid", fluid.getLocalizedName());
        }

        private String getDisplayedPlace(FontRenderer font, int width) {
            String full = getPlace();
            int maxWidth = width - 4;
            if (font.getStringWidth(full) <= maxWidth) {
                return full;
            }
            String ellipsis = "...";
            return font.trimStringToWidth(full, maxWidth - font.getStringWidth(ellipsis)) + ellipsis;
        }

        private String getPlace() {
            if (place == null) {
                place = buildPlace();
            }
            return place;
        }

        private String buildPlace() {
            List<String> parts = new ArrayList<>();
            if (table.biome != null) {
                Biome biome = Biome.REGISTRY.getObject(table.biome);
                parts.add(biome != null ? biome.getBiomeName() : table.biome.getPath());
            } else if (table.biomeType != null) {
                parts.add(I18n.format("jei.totf:sifter.biometype", capitalize(table.biomeType)));
            }
            if (table.dimension != null) {
                parts.add(getDimensionName(table.dimension));
            }
            return parts.isEmpty() ? I18n.format("jei.totf:sifter.anywhere") : String.join(", ", parts);
        }

        private static String getDimensionName(int id) {
            String key = "jei.totf:sifter.dimension." + id;
            if (I18n.hasKey(key)) {
                return I18n.format(key);
            }
            try {
                return capitalize(DimensionType.getById(id).getName().replace('_', ' '));
            } catch (IllegalArgumentException e) {
                return I18n.format("jei.totf:sifter.dimension", id);
            }
        }

        private static String capitalize(String text) {
            StringBuilder result = new StringBuilder();
            for (String word : text.split(" ")) {
                if (word.isEmpty()) {
                    continue;
                }
                if (result.length() > 0) {
                    result.append(' ');
                }
                result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase(Locale.ROOT));
            }
            return result.toString();
        }
    }
}
