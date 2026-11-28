package com.windanesz.tracesofthefallen.compat.jei;

import com.windanesz.tracesofthefallen.Settings;
import com.windanesz.tracesofthefallen.init.ModBlocks;
import com.windanesz.tracesofthefallen.init.ModItems;
import com.windanesz.tracesofthefallen.tile.TileEntityPorcelainVessel;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.ISubtypeRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.IIngredientBlacklist;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@JEIPlugin
public class TOTFJeiPlugin implements IModPlugin {
    @Override
    public void registerItemSubtypes(ISubtypeRegistry subtypeRegistry) {
        // Cups of different drinks must not look like the same ingredient
        subtypeRegistry.registerSubtypeInterpreter(Item.getItemFromBlock(ModBlocks.porcelain_cup), stack -> {
            String content = TileEntityPorcelainVessel.getStoredCupContentType(stack);
            return content.isEmpty() ? ISubtypeRegistry.ISubtypeInterpreter.NONE : content;
        });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        registry.addRecipeCategories(
                new SpinningWheelCategory(registry.getJeiHelpers().getGuiHelper()),
                new SidheCategory(registry.getJeiHelpers().getGuiHelper()),
                new TeapotCategory(registry.getJeiHelpers().getGuiHelper()),
                new GlassFloatCategory(registry.getJeiHelpers().getGuiHelper()),
                new SifterCategory(registry.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void register(IModRegistry registry) {
        registry.addRecipes(SpinningWheelCategory.getRecipes(), SpinningWheelCategory.UID);
        registry.addRecipeCatalyst(new ItemStack(ModBlocks.spinning_wheel), SpinningWheelCategory.UID);
        registry.addRecipes(SidheCategory.getRecipes(), SidheCategory.UID);
        HeaterRenderer heaters = new HeaterRenderer(registry.getIngredientRegistry().getIngredientRenderer(ItemStack.class));
        registry.addRecipes(TeapotCategory.getRecipes(registry.getJeiHelpers().getGuiHelper(), heaters), TeapotCategory.UID);
        registry.addRecipeCatalyst(new ItemStack(ModBlocks.porcelain_pot), TeapotCategory.UID);
        for (ItemStack heater : heaters.getStacks()) {
            registry.addRecipeCatalyst(heater, TeapotCategory.UID);
        }
        registry.addRecipes(GlassFloatCategory.getRecipes(), GlassFloatCategory.UID);
        for (ItemStack glassFloat : GlassFloatCategory.getFloatStacks()) {
            registry.addRecipeCatalyst(glassFloat, GlassFloatCategory.UID);
        }

        registry.addRecipes(SifterCategory.getRecipes(registry.getJeiHelpers().getGuiHelper()), SifterCategory.UID);
        for (Block sifter : new Block[]{ModBlocks.ancestral_sifter_golden, ModBlocks.ancestral_sifter_red}) {
            if (sifter != null) {
                registry.addRecipeCatalyst(new ItemStack(sifter), SifterCategory.UID);
            }
        }

        IIngredientBlacklist blacklist = registry.getJeiHelpers().getIngredientBlacklist();
        if (Settings.clientSettings.hideTechnicalBlocks) {
            for (Block block : ModBlocks.getTechnicalBlocks()) {
                blacklist.addIngredientToBlacklist(new ItemStack(block));
            }
        }
        blacklist.addIngredientToBlacklist(new ItemStack(ModItems.sidhe_unknown_reward));

        registry.addRecipeCatalyst(new ItemStack(ModBlocks.brass_fabricator), mezz.jei.api.recipe.VanillaRecipeCategoryUid.CRAFTING);
        registry.addRecipeClickArea(com.windanesz.tracesofthefallen.client.gui.GuiBrassFabricator.class, 89, 35, 24, 17, mezz.jei.api.recipe.VanillaRecipeCategoryUid.CRAFTING);
        registry.getRecipeTransferRegistry().addRecipeTransferHandler(com.windanesz.tracesofthefallen.inventory.ContainerBrassFabricator.class, mezz.jei.api.recipe.VanillaRecipeCategoryUid.CRAFTING, 0, 9, 18, 36);
    }
}
