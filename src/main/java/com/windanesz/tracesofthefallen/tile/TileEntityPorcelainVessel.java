package com.windanesz.tracesofthefallen.tile;

import com.windanesz.tracesofthefallen.block.BlockPorcelainPiece;
import com.windanesz.tracesofthefallen.misc.PorcelainLiquids;
import com.windanesz.tracesofthefallen.Settings;
import com.windanesz.tracesofthefallen.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.FluidTankProperties;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TileEntityPorcelainVessel extends TileEntity implements ITickable {

	// ==== NBT keys / constants ====
	public static final String STACK_DATA_KEY = "PorcelainData";

	public static final int CAPACITY_MB = 1000;

	private static final int HEAT_TIME_TICKS = 20 * 15;
	// This much or less counts as empty
	private static final int RESIDUAL_FLUID_MB = 1;

	private static final String FLUID_AMOUNT_KEY = "FluidAmount";
	private static final String BASE_FLUID_KEY = "BaseFluid";
	private static final String HEATED_KEY = "Heated";
	private static final String HEATING_TICKS_KEY = "HeatingTicks";
	private static final String INGREDIENTS_KEY = "Ingredients";
	private static final String BREW_LIQUID_TYPE_KEY = "BrewLiquidType";
	private static final String CUP_CONTENT_KEY = "CupContent";

	// Pots saved before the fluid was measured in mB counted whole bottles (3 = full) and servings separately
	private static final String LEGACY_FLUID_LEVEL_KEY = "FluidLevel";
	private static final int LEGACY_FLUID_LEVEL_FULL = 3;
	private static final String LEGACY_BREW_SERVINGS_KEY = "BrewServings";

	// ==== Runtime state ====
	private int fluidAmount;
	private String baseFluidType = "";
	private int heatingTicks;
	private boolean heated;
	private final List<ItemStack> ingredients = new ArrayList<>();
	// Empty until the ingredients make a drink
	private String brewedLiquidType = "";
	private String cupContent = "";

	private final IFluidHandler fluidHandler = new PotFluidHandler();

	public enum IngredientResult {
		NOT_HEATED,
		// Doesn't fit any drink that can still be made
		REJECTED,
		NEEDS_MORE,
		READY,
		// More ingredients would make a better drink
		READY_CAN_IMPROVE
	}

	// ==== Tick / heating ====
	@Override
	public void update() {
		if (world == null || world.isRemote || !isPotBlock()) {
			return;
		}

		// The pot only has to be heated until the first ingredient goes in
		if (hasStartedBrewing()) {
			return;
		}

		if (!isFull()) {
			if (heatingTicks > 0 || heated) {
				heatingTicks = 0;
				heated = false;
				onContentsChanged();
			}
			return;
		}

		if (heated) {
			return;
		}

		if (isHeatedByActiveFurnace()) {
			heatingTicks = Math.min(HEAT_TIME_TICKS, heatingTicks + 1);
			if (heatingTicks >= HEAT_TIME_TICKS) {
				heated = true;
				onContentsChanged();
			} else if (heatingTicks % 20 == 0) {
				markDirty();
			}
		} else if (heatingTicks > 0) {
			heatingTicks = 0;
			onContentsChanged();
		}
	}

	// ==== Portions ====
	// A cup or a water bottle's worth
	public static int getPortionMb() {
		return Math.max(1, Math.min(CAPACITY_MB, Settings.miscSettings.porcelainPotPortionMb));
	}

	public static int getMaxServings() {
		return CAPACITY_MB / getPortionMb();
	}

	// Can be below capacity if portions don't divide it evenly
	public static int getFullAmountMb() {
		return getMaxServings() * getPortionMb();
	}

	// ==== Pot fluid / brew API ====
	public boolean canAcceptFluid(String fluidName, int amount) {
		String normalizedFluid = normalizeFluid(fluidName);
		return isPotBlock()
				&& !hasStartedBrewing()
				&& !normalizedFluid.isEmpty()
				&& amount > 0
				&& fluidAmount + amount <= CAPACITY_MB
				&& (baseFluidType.isEmpty() || baseFluidType.equals(normalizedFluid));
	}

	public boolean addFluid(String fluidName, int amount) {
		if (!canAcceptFluid(fluidName, amount)) {
			return false;
		}
		fluidAmount += amount;
		baseFluidType = normalizeFluid(fluidName);
		resetHeating();
		onContentsChanged();
		return true;
	}

	// Server only. The caller takes the item from the player
	public IngredientResult addIngredient(ItemStack ingredientStack) {
		if (!isPotBlock() || !heated || ingredientStack.isEmpty()) {
			return IngredientResult.NOT_HEATED;
		}
		if (ingredients.size() >= PorcelainLiquids.MAX_INGREDIENTS) {
			return IngredientResult.REJECTED;
		}

		ItemStack single = ingredientStack.copy();
		single.setCount(1);
		List<ItemStack> candidate = new ArrayList<>(ingredients);
		candidate.add(single);

		PorcelainLiquids.LiquidDefinition completed = PorcelainLiquids.findCompleted(baseFluidType, candidate);
		boolean canImprove = PorcelainLiquids.canImprove(baseFluidType, candidate);
		if (completed == null && !canImprove) {
			return IngredientResult.REJECTED;
		}

		ingredients.add(single);
		brewedLiquidType = completed == null ? "" : normalizeId(completed.type);
		onContentsChanged();

		if (completed == null) {
			return IngredientResult.NEEDS_MORE;
		}
		return canImprove ? IngredientResult.READY_CAN_IMPROVE : IngredientResult.READY;
	}

	public boolean canPourBrew() {
		return isPotBlock() && isBrewReady();
	}

	public boolean pourBrewIntoCup() {
		if (!canPourBrew()) {
			return false;
		}

		fluidAmount -= getPortionMb();
		if (fluidAmount < getPortionMb() || shouldVoidResidue(fluidAmount)) {
			clearPotContents();
		} else {
			onContentsChanged();
		}
		return true;
	}

	// ==== Cup ====
	public boolean hasCupContent() {
		return !cupContent.isEmpty();
	}

	public String getCupContent() {
		return cupContent;
	}

	public void setCupContent(String content) {
		cupContent = normalizeId(content);
		onContentsChanged();
	}

	// ==== Pot/cup state getters ====
	public int getFluidAmount() {
		return fluidAmount;
	}

	public String getBaseFluidType() {
		return baseFluidType;
	}

	public int getHeatingTicks() {
		return heatingTicks;
	}

	public boolean isHeated() {
		return heated;
	}

	public boolean isFull() {
		return fluidAmount >= getFullAmountMb();
	}

	public List<ItemStack> getIngredients() {
		return Collections.unmodifiableList(ingredients);
	}

	// Once brewing starts the pot takes no more fluid
	public boolean hasStartedBrewing() {
		return !ingredients.isEmpty() || !brewedLiquidType.isEmpty();
	}

	public boolean isBrewReady() {
		return getBrewServings() > 0;
	}

	public boolean needsMoreIngredients() {
		return !ingredients.isEmpty() && brewedLiquidType.isEmpty();
	}

	public boolean canImproveBrew() {
		return !ingredients.isEmpty()
				&& ingredients.size() < PorcelainLiquids.MAX_INGREDIENTS
				&& PorcelainLiquids.canImprove(baseFluidType, ingredients);
	}

	public int getBrewServings() {
		return brewedLiquidType.isEmpty() ? 0 : fluidAmount / getPortionMb();
	}

	public String getBrewedLiquidType() {
		return brewedLiquidType;
	}

	public boolean isHeatingInProgress() {
		return !heated && !hasStartedBrewing() && isFull() && (heatingTicks > 0 || isHeatedByActiveFurnace());
	}

	public int getRequiredHeatTime() {
		return HEAT_TIME_TICKS;
	}

	public boolean isSteaming() {
		return isPotBlock() && fluidAmount > 0 && (heated || isBrewReady());
	}

	public boolean isActivelyHeated() {
		return isPotBlock() && isHeatedByActiveFurnace();
	}

	public boolean hasStoredPotData() {
		return fluidAmount > 0
				|| heatingTicks > 0
				|| heated
				|| !ingredients.isEmpty()
				|| !baseFluidType.isEmpty()
				|| !brewedLiquidType.isEmpty();
	}

	public boolean hasStoredCupData() {
		return hasCupContent();
	}

	public IFluidHandler getFluidHandler() {
		return fluidHandler;
	}

	// ==== Capabilities ====
	@Override
	public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing facing) {
		return (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY && isPotBlock()) || super.hasCapability(capability, facing);
	}

	@Nullable
	@Override
	public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing facing) {
		if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY && isPotBlock()) {
			return CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(fluidHandler);
		}
		return super.getCapability(capability, facing);
	}

	// ==== Stack conversion (TE <-> ItemStack) ====
	public ItemStack createStack(Block block) {
		Item item = Item.getItemFromBlock(block);
		if (item == null) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = new ItemStack(item);
		writeStackData(stack);
		return stack;
	}

	public void readStackData(ItemStack stack) {
		NBTTagCompound vesselData = getStackData(stack);
		if (vesselData == null) {
			clearAllData(false);
			syncVisualState();
			return;
		}

		readCommonData(vesselData);
		syncVisualState();
	}

	public void writeStackData(ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}

		if (!hasStoredDataForStack(stack)) {
			if (stack.hasTagCompound()) {
				stack.getTagCompound().removeTag(STACK_DATA_KEY);
			}
			return;
		}

		NBTTagCompound stackTag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
		NBTTagCompound vesselData = new NBTTagCompound();
		writeCommonData(vesselData);
		stackTag.setTag(STACK_DATA_KEY, vesselData);
		stack.setTagCompound(stackTag);
	}

	// ==== Static stack queries / actions ====
	public static boolean isPlainPorcelainCup(ItemStack stack) {
		return isStackForBlock(stack, ModBlocks.porcelain_cup) && !hasStoredData(stack);
	}

	public static boolean isPlainPorcelainPot(ItemStack stack) {
		return isStackForBlock(stack, ModBlocks.porcelain_pot) && !hasStoredData(stack);
	}

	public static boolean hasStoredCupContent(ItemStack stack) {
		return isStackForBlock(stack, ModBlocks.porcelain_cup) && !getStoredCupContent(stack).isEmpty();
	}

	public static String getStoredCupContentType(ItemStack stack) {
		return getStoredCupContent(stack);
	}

	public static boolean hasStoredData(ItemStack stack) {
		NBTTagCompound data = getStackData(stack);
		return data != null
				&& (readFluidAmount(data) > 0
				|| data.getInteger(HEATING_TICKS_KEY) > 0
				|| !normalizeFluid(data.getString(BASE_FLUID_KEY)).isEmpty()
				|| data.getBoolean(HEATED_KEY)
				|| data.getTagList(INGREDIENTS_KEY, 10).tagCount() > 0
				|| !getStoredBrewLiquidType(data).isEmpty()
				|| !getStoredCupContent(data).isEmpty());
	}

	public static int getStoredFluidAmount(ItemStack stack) {
		NBTTagCompound data = getStackData(stack);
		return data == null ? 0 : readFluidAmount(data);
	}

	public static String getStoredBaseFluidType(ItemStack stack) {
		NBTTagCompound data = getStackData(stack);
		return data == null ? "" : normalizeFluid(data.getString(BASE_FLUID_KEY));
	}

	public static boolean isStoredHeated(ItemStack stack) {
		NBTTagCompound data = getStackData(stack);
		return data != null && data.getBoolean(HEATED_KEY);
	}

	public static List<ItemStack> getStoredIngredients(ItemStack stack) {
		NBTTagCompound data = getStackData(stack);
		return data == null ? Collections.<ItemStack>emptyList() : readIngredients(data);
	}

	public static boolean isStoredBrewReady(ItemStack stack) {
		return getStoredBrewServings(stack) > 0;
	}

	public static int getStoredBrewServings(ItemStack stack) {
		NBTTagCompound data = getStackData(stack);
		if (data == null || getStoredBrewLiquidType(data).isEmpty()) {
			return 0;
		}
		return readFluidAmount(data) / getPortionMb();
	}

	public static String getStoredBrewLiquidType(ItemStack stack) {
		return getStoredBrewLiquidType(getStackData(stack));
	}

	public static boolean canStoredPotPourLiquid(ItemStack stack) {
		return isStackForBlock(stack, ModBlocks.porcelain_pot)
				&& isStoredBrewReady(stack)
				&& !getStoredBrewLiquidType(stack).isEmpty();
	}

	public static boolean pourLiquidFromStoredPot(ItemStack stack) {
		NBTTagCompound data = getStackData(stack);
		if (!canStoredPotPourLiquid(stack) || data == null) {
			return false;
		}

		int remaining = readFluidAmount(data) - getPortionMb();
		if (remaining < getPortionMb() || shouldVoidResidue(remaining)) {
			clearStoredBrewData(stack, data);
			return true;
		}

		data.setInteger(FLUID_AMOUNT_KEY, remaining);
		data.removeTag(LEGACY_FLUID_LEVEL_KEY);
		data.removeTag(LEGACY_BREW_SERVINGS_KEY);
		return true;
	}

	public static ItemStack createCupStack(String content) {
		Item item = Item.getItemFromBlock(ModBlocks.porcelain_cup);
		if (item == null) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = new ItemStack(item);
		NBTTagCompound stackTag = new NBTTagCompound();
		NBTTagCompound vesselData = new NBTTagCompound();
		vesselData.setString(CUP_CONTENT_KEY, normalizeId(content));
		stackTag.setTag(STACK_DATA_KEY, vesselData);
		stack.setTagCompound(stackTag);
		return stack;
	}

	// ==== NBT / networking ====
	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		writeCommonData(compound);
		return compound;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		readCommonData(compound);
		syncVisualState();
	}

	@Override
	public NBTTagCompound getUpdateTag() {
		return writeToNBT(new NBTTagCompound());
	}

	@Nullable
	@Override
	public SPacketUpdateTileEntity getUpdatePacket() {
		return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
	}

	@Override
	public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
		readFromNBT(pkt.getNbtCompound());
	}

	@Override
	public void handleUpdateTag(NBTTagCompound tag) {
		readFromNBT(tag);
	}

	@Override
	public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
		return oldState.getBlock() != newState.getBlock();
	}

	// ==== Internal helpers ====
	private void writeCommonData(NBTTagCompound tag) {
		tag.setInteger(FLUID_AMOUNT_KEY, fluidAmount);
		tag.setString(BASE_FLUID_KEY, baseFluidType);
		tag.setInteger(HEATING_TICKS_KEY, heatingTicks);
		tag.setBoolean(HEATED_KEY, heated);
		tag.setString(BREW_LIQUID_TYPE_KEY, brewedLiquidType);
		tag.setString(CUP_CONTENT_KEY, cupContent);

		NBTTagList ingredientList = new NBTTagList();
		for (ItemStack ingredient : ingredients) {
			ingredientList.appendTag(ingredient.writeToNBT(new NBTTagCompound()));
		}
		tag.setTag(INGREDIENTS_KEY, ingredientList);
	}

	private void readCommonData(NBTTagCompound tag) {
		fluidAmount = readFluidAmount(tag);
		baseFluidType = normalizeFluid(tag.getString(BASE_FLUID_KEY));
		heatingTicks = tag.getInteger(HEATING_TICKS_KEY);
		heated = tag.getBoolean(HEATED_KEY);
		brewedLiquidType = getStoredBrewLiquidType(tag);
		cupContent = getStoredCupContent(tag);
		ingredients.clear();
		ingredients.addAll(readIngredients(tag));
	}

	private static int readFluidAmount(NBTTagCompound tag) {
		if (tag.hasKey(FLUID_AMOUNT_KEY)) {
			return Math.max(0, Math.min(CAPACITY_MB, tag.getInteger(FLUID_AMOUNT_KEY)));
		}

		// A ready legacy pot keeps its fluid level at full and counts servings down instead
		if (tag.hasKey(LEGACY_BREW_SERVINGS_KEY) && !getStoredBrewLiquidType(tag).isEmpty()) {
			return Math.min(CAPACITY_MB, tag.getInteger(LEGACY_BREW_SERVINGS_KEY) * getPortionMb());
		}
		int legacyLevel = tag.getInteger(LEGACY_FLUID_LEVEL_KEY);
		return legacyLevel >= LEGACY_FLUID_LEVEL_FULL ? getFullAmountMb() : Math.max(0, legacyLevel) * getPortionMb();
	}

	private static List<ItemStack> readIngredients(NBTTagCompound tag) {
		NBTTagList ingredientList = tag.getTagList(INGREDIENTS_KEY, 10);
		List<ItemStack> result = new ArrayList<>();
		for (int i = 0; i < ingredientList.tagCount() && result.size() < PorcelainLiquids.MAX_INGREDIENTS; i++) {
			ItemStack ingredient = new ItemStack(ingredientList.getCompoundTagAt(i));
			if (!ingredient.isEmpty()) {
				result.add(ingredient);
			}
		}
		return result;
	}

	private static void clearStoredBrewData(ItemStack stack, NBTTagCompound data) {
		data.removeTag(FLUID_AMOUNT_KEY);
		data.removeTag(BASE_FLUID_KEY);
		data.removeTag(HEATED_KEY);
		data.removeTag(HEATING_TICKS_KEY);
		data.removeTag(INGREDIENTS_KEY);
		data.removeTag(BREW_LIQUID_TYPE_KEY);
		data.removeTag(LEGACY_FLUID_LEVEL_KEY);
		data.removeTag(LEGACY_BREW_SERVINGS_KEY);
		data.removeTag("BrewReady");
		data.removeTag("BrewTicksRemaining");
		if (data.getSize() == 0 && stack.hasTagCompound()) {
			stack.getTagCompound().removeTag(STACK_DATA_KEY);
			if (stack.getTagCompound().getSize() == 0) {
				stack.setTagCompound(null);
			}
		}
	}

	private static String getStoredCupContent(ItemStack stack) {
		return getStoredCupContent(getStackData(stack));
	}

	private static String getStoredCupContent(@Nullable NBTTagCompound data) {
		if (data == null) {
			return "";
		}
		return normalizeId(data.getString(CUP_CONTENT_KEY));
	}

	private static String getStoredBrewLiquidType(@Nullable NBTTagCompound data) {
		if (data == null) {
			return "";
		}
		return normalizeId(data.getString(BREW_LIQUID_TYPE_KEY));
	}

	private static boolean shouldVoidResidue(int amount) {
		return Settings.miscSettings.porcelainPotVoidResidualFluid && amount > 0 && amount <= RESIDUAL_FLUID_MB;
	}

	private void resetHeating() {
		heatingTicks = 0;
		heated = false;
		ingredients.clear();
		brewedLiquidType = "";
	}

	private void clearPotContents() {
		fluidAmount = 0;
		baseFluidType = "";
		resetHeating();
		onContentsChanged();
	}

	private void clearAllData(boolean sync) {
		fluidAmount = 0;
		baseFluidType = "";
		heatingTicks = 0;
		heated = false;
		ingredients.clear();
		brewedLiquidType = "";
		cupContent = "";
		if (sync) {
			onContentsChanged();
		}
	}

	private boolean isPotBlock() {
		return world != null && world.getBlockState(pos).getBlock() == ModBlocks.porcelain_pot;
	}

	private boolean hasStoredDataForStack(ItemStack stack) {
		return isStackForBlock(stack, ModBlocks.porcelain_pot) ? hasStoredPotData() : hasStoredCupData();
	}

	private static boolean isStackForBlock(ItemStack stack, Block block) {
		return !stack.isEmpty() && stack.getItem() == Item.getItemFromBlock(block);
	}

	@Nullable
	private static NBTTagCompound getStackData(ItemStack stack) {
		return stack.hasTagCompound() && stack.getTagCompound().hasKey(STACK_DATA_KEY, 10)
				? stack.getTagCompound().getCompoundTag(STACK_DATA_KEY)
				: null;
	}

	private boolean isHeatedByActiveFurnace() {
		if (world == null) {
			return false;
		}

		IBlockState belowState = world.getBlockState(pos.down());
		Block belowBlock = belowState.getBlock();
		if (belowBlock == Blocks.LIT_FURNACE) {
			TileEntity tileEntity = world.getTileEntity(pos.down());
			if (tileEntity instanceof TileEntityFurnace) {
				TileEntityFurnace furnace = (TileEntityFurnace) tileEntity;
				return !furnace.getStackInSlot(0).isEmpty();
			}
			return true;
		}

		// A configured heat source heats once it is in its heating state
		return belowState.equals(toHeatingState(belowState));
	}

	// Null if the block never heats a pot
	@Nullable
	public static IBlockState getHeatingState(Block block) {
		return block == Blocks.LIT_FURNACE ? block.getDefaultState() : toHeatingState(block.getDefaultState());
	}

	@Nullable
	private static IBlockState toHeatingState(IBlockState state) {
		String requiredStates = getRequiredHeatStates(state.getBlock().getRegistryName());
		if (requiredStates == null) {
			return null;
		}
		if (requiredStates.isEmpty()) {
			return state;
		}
		for (String stateName : requiredStates.split("[,|]")) {
			String trimmed = stateName.trim();
			if ("*".equals(trimmed) || "any".equalsIgnoreCase(trimmed)) {
				return state;
			}
			for (IProperty<?> prop : state.getPropertyKeys()) {
				if (prop instanceof PropertyBool && prop.getName().equalsIgnoreCase(trimmed)) {
					return state.withProperty((PropertyBool) prop, true);
				}
			}
		}
		return null;
	}

	@Nullable
	private static String getRequiredHeatStates(@Nullable ResourceLocation regName) {
		if (regName == null) {
			return null;
		}
		String fullReg = regName.toString().toLowerCase(Locale.ROOT);
		for (Map.Entry<String, String> entry : getHeatSourcesMap().entrySet()) {
			if (!entry.getKey().isEmpty() && fullReg.contains(entry.getKey())) {
				return entry.getValue();
			}
		}
		return null;
	}

	private static Map<String, String> heatSourcesCache = null;

	public static void clearHeatSourcesCache() {
		heatSourcesCache = null;
	}

	public static Map<String, String> getHeatSourcesMap() {
		if (heatSourcesCache == null) {
			heatSourcesCache = new LinkedHashMap<>();
			for (String entry : Settings.miscSettings.porcelainHeatSources) {
				if (entry != null && (entry.contains(",") || entry.contains("="))) {
					String[] parts = entry.split("[,=]", 2);
					if (parts.length == 2) {
						heatSourcesCache.put(parts[0].trim().toLowerCase(Locale.ROOT), parts[1].trim().toLowerCase(Locale.ROOT));
					}
				} else if (entry != null && !entry.trim().isEmpty()) {
					heatSourcesCache.put(entry.trim().toLowerCase(Locale.ROOT), "*");
				}
			}
		}
		return heatSourcesCache;
	}

	public static boolean isConfiguredHeatSource(ResourceLocation regName) {
		return getRequiredHeatStates(regName) != null;
	}

	private void onContentsChanged() {
		markDirty();
		syncVisualState();
		syncToClient();
	}

	private void syncVisualState() {
		if (world == null) {
			return;
		}
		BlockPorcelainPiece.syncFilledState(world, pos, this);
	}

	private void syncToClient() {
		if (world == null || world.isRemote) {
			return;
		}
		world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
	}

	private static String normalizeId(@Nullable String value) {
		return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
	}

	private static String normalizeFluid(@Nullable String fluidName) {
		return normalizeId(fluidName);
	}

	// Only the plain fluid can move in or out, before brewing. Drinks have no Forge fluid so they stay until poured
	private class PotFluidHandler implements IFluidHandler {

		@Override
		public IFluidTankProperties[] getTankProperties() {
			return new IFluidTankProperties[] {new FluidTankProperties(getFluidContents(), CAPACITY_MB, isPotBlock() && !hasStartedBrewing(), canDrainFluid())};
		}

		@Override
		public int fill(FluidStack resource, boolean doFill) {
			if (resource == null || resource.getFluid() == null) {
				return 0;
			}

			String fluidName = resource.getFluid().getName();
			int accepted = Math.min(resource.amount, CAPACITY_MB - fluidAmount);
			if (!canAcceptFluid(fluidName, accepted)) {
				return 0;
			}
			if (doFill) {
				addFluid(fluidName, accepted);
			}
			return accepted;
		}

		@Nullable
		@Override
		public FluidStack drain(FluidStack resource, boolean doDrain) {
			FluidStack contents = getFluidContents();
			if (resource == null || contents == null || !contents.isFluidEqual(resource)) {
				return null;
			}
			return drain(resource.amount, doDrain);
		}

		@Nullable
		@Override
		public FluidStack drain(int maxDrain, boolean doDrain) {
			FluidStack contents = getFluidContents();
			if (contents == null || maxDrain <= 0 || !canDrainFluid()) {
				return null;
			}

			int drained = Math.min(maxDrain, fluidAmount);
			if (doDrain) {
				fluidAmount -= drained;
				if (fluidAmount <= 0 || shouldVoidResidue(fluidAmount)) {
					clearPotContents();
				} else {
					resetHeating();
					onContentsChanged();
				}
			}
			return new FluidStack(contents.getFluid(), drained);
		}

		private boolean canDrainFluid() {
			return isPotBlock() && !hasStartedBrewing() && getFluidContents() != null;
		}

		// Null if empty or not a Forge fluid (milk usually isn't)
		@Nullable
		private FluidStack getFluidContents() {
			if (fluidAmount <= 0 || baseFluidType.isEmpty() || !FluidRegistry.isFluidRegistered(baseFluidType)) {
				return null;
			}
			Fluid fluid = FluidRegistry.getFluid(baseFluidType);
			return fluid == null ? null : new FluidStack(fluid, fluidAmount);
		}
	}
}
