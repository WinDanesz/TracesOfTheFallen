package com.windanesz.tracesofthefallen.compat.jei;

import com.windanesz.tracesofthefallen.TracesOfTheFallen;
import com.windanesz.tracesofthefallen.init.ModBlocks;
import com.windanesz.tracesofthefallen.misc.PorcelainLiquids;
import com.windanesz.tracesofthefallen.tile.TileEntityPorcelainVessel;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IDrawableStatic;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class TeapotCategory implements IRecipeCategory<TeapotCategory.Wrapper> {

    public static final String UID = TracesOfTheFallen.MODID + ".teapot";

    private static final ResourceLocation FURNACE_TEXTURE = new ResourceLocation("textures/gui/container/furnace.png");

    private static final int FLUID_SLOT = 0;
    private static final int FIRST_INGREDIENT_SLOT = 1;

    private static final int WIDTH = 140;
    private static final int HEIGHT = 77;
    private static final int TEXT_COLOR = 0x404040;
    private static final int SUBTEXT_COLOR = 0x808080;

    private static final int SLOT_Y = 14;
    private static final int FLUID_X = 4;
    private static final int FIRST_INGREDIENT_X = 30;
    private static final int SLOT_SPACING = 18;
    private static final int ARROW_X = 90;
    private static final int OUTPUT_X = 118;
    // The pot standing on the heater, under the liquid slot and centred on it
    private static final int HEATER_X = FLUID_X + 9 - HeaterRenderer.WIDTH / 2;
    private static final int HEATER_Y = 34;
    private static final int HEAT_TEXT_X = 27;
    private static final int HEAT_TEXT_Y = 45;
    private static final int EFFECT_TEXT_Y = 66;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableStatic arrow;

    public TeapotCategory(IGuiHelper guiHelper) {
        background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        icon = guiHelper.createDrawableIngredient(new ItemStack(ModBlocks.porcelain_pot));
        arrow = guiHelper.createDrawable(FURNACE_TEXTURE, 79, 34, 24, 17);
    }

    @Override
    public String getUid() {
        return UID;
    }

    @Override
    public String getTitle() {
        return I18n.format("jei.totf:teapot.title");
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
        // The 17px arrow sits a pixel below the top of the 18px slot frames
        arrow.draw(minecraft, ARROW_X, SLOT_Y + 1);
    }

    @Override
    public void setRecipe(IRecipeLayout layout, Wrapper wrapper, IIngredients ingredients) {
        int ingredientCount = wrapper.getIngredientCount();
        int outputSlot = FIRST_INGREDIENT_SLOT + ingredientCount;
        // The highest index, so set(ingredients) does not fill it: the heater is not used up, it is set on its own below
        int heaterSlot = outputSlot + 1;

        IGuiItemStackGroup stacks = layout.getItemStacks();
        if (wrapper.fluid != null) {
            // Fluid slots have no padding, so they sit one pixel inside the frame like the items do
            IGuiFluidStackGroup fluids = layout.getFluidStacks();
            fluids.init(FLUID_SLOT, true, FLUID_X + 1, SLOT_Y + 1, 16, 16, wrapper.fluid.amount, false, null);
            fluids.addTooltipCallback((slotIndex, input, ingredient, tooltip) ->
                    tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:teapot.fluid.tooltip", TileEntityPorcelainVessel.getPortionMb())));
            fluids.set(ingredients);
        } else {
            // A base liquid with no registered Forge fluid, such as milk without a mod enabling it, shows its containers
            stacks.init(FLUID_SLOT, true, FLUID_X, SLOT_Y);
        }
        for (int i = 0; i < ingredientCount; i++) {
            stacks.init(FIRST_INGREDIENT_SLOT + i, true, ingredientX(i), SLOT_Y);
        }
        stacks.init(outputSlot, false, OUTPUT_X, SLOT_Y);
        stacks.init(heaterSlot, true, wrapper.heaters, HEATER_X, HEATER_Y, HeaterRenderer.WIDTH, HeaterRenderer.HEIGHT, 0, 0);
        stacks.addTooltipCallback((slotIndex, input, ingredient, tooltip) -> {
            if (slotIndex == FLUID_SLOT) {
                tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:teapot.fluid.tooltip", TileEntityPorcelainVessel.getPortionMb()));
            } else if (slotIndex >= FIRST_INGREDIENT_SLOT && slotIndex < outputSlot) {
                tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:teapot.ingredient.tooltip"));
            } else if (slotIndex == heaterSlot) {
                tooltip.add(TextFormatting.GRAY + I18n.format("jei.totf:teapot.heater.tooltip"));
            }
        });
        stacks.set(ingredients);
        stacks.set(heaterSlot, wrapper.heaters.getStacks());
    }

    private static int ingredientX(int index) {
        return FIRST_INGREDIENT_X + index * SLOT_SPACING;
    }

    public static List<Wrapper> getRecipes(IGuiHelper guiHelper, HeaterRenderer heaters) {
        IDrawableStatic slot = guiHelper.getSlotDrawable();
        List<Wrapper> wrappers = new ArrayList<>();
        for (PorcelainLiquids.LiquidDefinition definition : PorcelainLiquids.getDefinitions()) {
            Wrapper wrapper = new Wrapper(definition, slot, heaters);
            if (wrapper.isDisplayable()) {
                wrappers.add(wrapper);
            }
        }
        return wrappers;
    }

    static List<ItemStack> getVariants(Item item) {
        List<ItemStack> stacks = new ArrayList<>();
        try {
            NonNullList<ItemStack> variants = NonNullList.create();
            item.getSubItems(CreativeTabs.SEARCH, variants);
            for (ItemStack variant : variants) {
                if (variant.getItem() == item) {
                    stacks.add(variant.copy());
                }
            }
        } catch (Exception ignored) {
        }
        if (stacks.isEmpty()) {
            stacks.add(new ItemStack(item));
        }
        return stacks;
    }

    public static class Wrapper implements IRecipeWrapper {
        private final PorcelainLiquids.LiquidDefinition definition;
        private final IDrawableStatic slot;
        private final HeaterRenderer heaters;
        // Null if it's not a Forge fluid
        @Nullable
        private final FluidStack fluid;
        private final List<ItemStack> fluidContainers;
        private final List<List<ItemStack>> ingredientStacks;
        private final ItemStack output;

        Wrapper(PorcelainLiquids.LiquidDefinition definition, IDrawableStatic slot, HeaterRenderer heaters) {
            this.definition = definition;
            this.slot = slot;
            this.heaters = heaters;
            this.fluid = getFluid(definition.forgeFluidName);
            this.fluidContainers = fluid == null ? getFluidContainers(definition.forgeFluidName) : Collections.emptyList();
            this.ingredientStacks = getIngredientStacks(definition);
            this.output = TileEntityPorcelainVessel.createCupStack(definition.type);
        }

        boolean isDisplayable() {
            return (fluid != null || !fluidContainers.isEmpty()) && !ingredientStacks.isEmpty() && !output.isEmpty();
        }

        int getIngredientCount() {
            return ingredientStacks.size();
        }

        @Override
        public void getIngredients(IIngredients ingredients) {
            List<List<ItemStack>> inputs = new ArrayList<>();
            if (fluid != null) {
                ingredients.setInput(FluidStack.class, fluid);
            } else {
                inputs.add(fluidContainers);
            }
            inputs.addAll(ingredientStacks);
            ingredients.setInputLists(ItemStack.class, inputs);
            ingredients.setOutput(ItemStack.class, output);
        }

        @Override
        public void drawInfo(Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
            // A slot's position is the top left corner of its 18x18 frame, JEI draws the item one pixel inside it
            slot.draw(minecraft, FLUID_X, SLOT_Y);
            for (int i = 0; i < ingredientStacks.size(); i++) {
                slot.draw(minecraft, ingredientX(i), SLOT_Y);
            }
            slot.draw(minecraft, OUTPUT_X, SLOT_Y);

            minecraft.fontRenderer.drawString(I18n.format("jei.totf:teapot.heat"), HEAT_TEXT_X, HEAT_TEXT_Y, TEXT_COLOR);

            String effect = getEffectText();
            minecraft.fontRenderer.drawString(effect, (recipeWidth - minecraft.fontRenderer.getStringWidth(effect)) / 2, EFFECT_TEXT_Y, SUBTEXT_COLOR);
        }

        @Override
        public List<String> getTooltipStrings(int mouseX, int mouseY) {
            if (mouseX >= HEAT_TEXT_X - 1 && mouseY >= HEATER_Y && mouseY < HEATER_Y + HeaterRenderer.HEIGHT) {
                return Collections.singletonList(I18n.format("jei.totf:teapot.heat.tooltip"));
            }
            if (mouseY >= EFFECT_TEXT_Y - 1) {
                return Collections.singletonList(I18n.format("jei.totf:teapot.servings", TileEntityPorcelainVessel.getMaxServings()));
            }
            return Collections.emptyList();
        }

        private String getEffectText() {
            PotionEffect effect = new PotionEffect(definition.potion, definition.durationTicks, definition.amplifier);
            String name = I18n.format(definition.potion.getName());
            if (definition.amplifier > 0) {
                String level = "potion.potency." + definition.amplifier;
                name += " " + (I18n.hasKey(level) ? I18n.format(level) : String.valueOf(definition.amplifier + 1));
            }
            return name + " (" + net.minecraft.potion.Potion.getPotionDurationString(effect, 1.0F) + ")";
        }

        @Nullable
        private static FluidStack getFluid(String fluidName) {
            String name = fluidName == null || fluidName.isEmpty() ? "water" : fluidName.toLowerCase(Locale.ROOT);
            Fluid registered = FluidRegistry.getFluid(name);
            return registered == null ? null : new FluidStack(registered, TileEntityPorcelainVessel.CAPACITY_MB);
        }

        private static List<ItemStack> getFluidContainers(String fluidName) {
            String fluid = fluidName == null ? "" : fluidName.toLowerCase(Locale.ROOT);
            List<ItemStack> containers = new ArrayList<>();
            if (fluid.isEmpty() || fluid.equals("water")) {
                containers.add(PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM, TileEntityPorcelainVessel.getMaxServings()), PotionTypes.WATER));
                containers.add(new ItemStack(Items.WATER_BUCKET));
            } else if (fluid.equals("milk")) {
                containers.add(new ItemStack(Items.MILK_BUCKET));
            } else if (FluidRegistry.isFluidRegistered(fluid)) {
                Fluid registered = FluidRegistry.getFluid(fluid);
                ItemStack bucket = FluidUtil.getFilledBucket(new FluidStack(registered, Fluid.BUCKET_VOLUME));
                if (!bucket.isEmpty()) {
                    containers.add(bucket);
                }
            }
            return containers;
        }

        // Empty if any ingredient has no item, since then the drink can't be made
        private static List<List<ItemStack>> getIngredientStacks(PorcelainLiquids.LiquidDefinition definition) {
            List<List<ItemStack>> slots = new ArrayList<>();
            for (PorcelainLiquids.IngredientMatcher matcher : definition.ingredients) {
                List<ItemStack> stacks = getIngredientStacks(matcher);
                if (stacks.isEmpty()) {
                    return Collections.emptyList();
                }
                slots.add(stacks);
            }
            return slots;
        }

        private static List<ItemStack> getIngredientStacks(PorcelainLiquids.IngredientMatcher matcher) {
            Item item = Item.REGISTRY.getObject(new ResourceLocation(matcher.itemId));
            if (item == null) {
                return Collections.emptyList();
            }

            if (matcher.meta >= 0) {
                return Collections.singletonList(new ItemStack(item, 1, matcher.meta));
            }
            // Any damage value is accepted, so list every variant the item has
            return getVariants(item);
        }
    }
}
