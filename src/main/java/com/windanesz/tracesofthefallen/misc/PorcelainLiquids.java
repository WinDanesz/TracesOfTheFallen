package com.windanesz.tracesofthefallen.misc;

import com.windanesz.tracesofthefallen.Settings;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class PorcelainLiquids {

	public static final int MAX_INGREDIENTS = 3;

	private static final String DEFAULT_TEA_TYPE = "tea";
	private static final int DEFAULT_TEA_COLOR = 0xC07A3A;
	private static final String DEFAULT_TEA_ITEM = "totf:spirited_away_tea_leaves";
	private static final String DEFAULT_TEA_EFFECT = "minecraft:regeneration";
	private static final int DEFAULT_TEA_AMPLIFIER = 0;
	private static final int DEFAULT_TEA_DURATION = 300;

	private PorcelainLiquids() {
	}

	// Negative meta accepts any damage value
	public static final class IngredientMatcher {
		public final String itemId;
		public final int meta;

		private IngredientMatcher(String itemId, int meta) {
			this.itemId = itemId;
			this.meta = meta;
		}

		public boolean matches(ItemStack stack) {
			if (stack.isEmpty()) {
				return false;
			}
			ResourceLocation itemName = stack.getItem().getRegistryName();
			if (itemName == null || !itemName.toString().equals(itemId)) {
				return false;
			}
			return meta < 0 || meta == stack.getMetadata();
		}
	}

	public static final class LiquidDefinition {
		public final String type;
		public final List<IngredientMatcher> ingredients;
		public final String forgeFluidName;
		public final int color;
		public final Potion potion;
		public final int amplifier;
		public final int durationTicks;

		private LiquidDefinition(String type, List<IngredientMatcher> ingredients, String forgeFluidName, int color, Potion potion, int amplifier,
				int durationTicks) {
			this.type = type;
			this.ingredients = Collections.unmodifiableList(new ArrayList<>(ingredients));
			this.forgeFluidName = normalize(forgeFluidName);
			this.color = color;
			this.potion = potion;
			this.amplifier = Math.max(0, amplifier);
			this.durationTicks = Math.max(1, durationTicks);
		}

		public boolean usesIngredient(ItemStack stack) {
			for (IngredientMatcher ingredient : ingredients) {
				if (ingredient.matches(stack)) {
					return true;
				}
			}
			return false;
		}

		public boolean acceptsBaseFluid(String baseFluid) {
			return forgeFluidName.isEmpty() || forgeFluidName.equals(normalize(baseFluid));
		}

		// Any order
		public boolean isMadeFrom(List<ItemStack> stacks) {
			return stacks.size() == ingredients.size() && canAssign(stacks, 0, new boolean[ingredients.size()]);
		}

		public boolean canBeExtendedFrom(List<ItemStack> stacks) {
			return stacks.size() < ingredients.size() && canAssign(stacks, 0, new boolean[ingredients.size()]);
		}

		private boolean canAssign(List<ItemStack> stacks, int index, boolean[] used) {
			if (index == stacks.size()) {
				return true;
			}
			for (int i = 0; i < ingredients.size(); i++) {
				if (!used[i] && ingredients.get(i).matches(stacks.get(index))) {
					used[i] = true;
					if (canAssign(stacks, index + 1, used)) {
						return true;
					}
					used[i] = false;
				}
			}
			return false;
		}
	}

	public static Collection<LiquidDefinition> getDefinitions() {
		return buildDefinitions().values();
	}

	@Nullable
	public static LiquidDefinition getByType(@Nullable String type) {
		if (type == null) {
			return null;
		}
		return buildDefinitions().get(normalize(type));
	}

	@Nullable
	public static LiquidDefinition getForIngredient(ItemStack stack) {
		for (LiquidDefinition definition : buildDefinitions().values()) {
			if (definition.usesIngredient(stack)) {
				return definition;
			}
		}
		return null;
	}

	@Nullable
	public static LiquidDefinition getForIngredient(ItemStack stack, String baseFluid) {
		for (LiquidDefinition definition : buildDefinitions().values()) {
			if (definition.usesIngredient(stack) && definition.acceptsBaseFluid(baseFluid)) {
				return definition;
			}
		}
		return null;
	}

	@Nullable
	public static LiquidDefinition findCompleted(String baseFluid, List<ItemStack> ingredients) {
		for (LiquidDefinition definition : buildDefinitions().values()) {
			if (definition.acceptsBaseFluid(baseFluid) && definition.isMadeFrom(ingredients)) {
				return definition;
			}
		}
		return null;
	}

	public static boolean canImprove(String baseFluid, List<ItemStack> ingredients) {
		for (LiquidDefinition definition : buildDefinitions().values()) {
			if (definition.acceptsBaseFluid(baseFluid) && definition.canBeExtendedFrom(ingredients)) {
				return true;
			}
		}
		return false;
	}

	public static int getColor(@Nullable String type) {
		LiquidDefinition definition = getByType(type);
		return definition == null ? DEFAULT_TEA_COLOR : definition.color;
	}

	private static Map<String, LiquidDefinition> buildDefinitions() {
		Map<String, LiquidDefinition> definitions = new LinkedHashMap<>();
		if (Settings.miscSettings.porcelainLiquidDefinitions != null) {
			for (String entry : Settings.miscSettings.porcelainLiquidDefinitions) {
				LiquidDefinition definition = parseDefinition(entry);
				if (definition != null) {
					definitions.put(definition.type, definition);
				}
			}
		}

		if (!definitions.containsKey(DEFAULT_TEA_TYPE)) {
			Potion teaPotion = getPotion(DEFAULT_TEA_EFFECT);
			if (teaPotion != null) {
				definitions.put(DEFAULT_TEA_TYPE, new LiquidDefinition(
						DEFAULT_TEA_TYPE,
						Collections.singletonList(new IngredientMatcher(DEFAULT_TEA_ITEM, -1)),
						"water",
						DEFAULT_TEA_COLOR,
						teaPotion,
						DEFAULT_TEA_AMPLIFIER,
						DEFAULT_TEA_DURATION
				));
			}
		}
		return definitions;
	}

	@Nullable
	private static LiquidDefinition parseDefinition(@Nullable String entry) {
		if (entry == null) {
			return null;
		}

		String trimmed = entry.trim();
		if (trimmed.isEmpty()) {
			return null;
		}

		String[] parts = trimmed.split("\\|");
		if (parts.length != 6 && parts.length != 7) {
			return null;
		}

		String type = normalize(parts[0]);
		String acceptedItemsRaw = parts[1].trim();
		String forgeFluidName = parts.length == 7 ? parts[2].trim() : "";
		int color = parseColor(parts.length == 7 ? parts[3] : parts[2]);
		Potion potion = getPotion(parts.length == 7 ? parts[4] : parts[3]);
		int amplifier = parseInt(parts.length == 7 ? parts[5] : parts[4], 0);
		int durationTicks = parseInt(parts.length == 7 ? parts[6] : parts[5], DEFAULT_TEA_DURATION);
		if (type.isEmpty() || acceptedItemsRaw.isEmpty() || potion == null) {
			return null;
		}

		List<IngredientMatcher> ingredients = parseIngredients(acceptedItemsRaw);
		if (ingredients == null) {
			return null;
		}

		return new LiquidDefinition(type, ingredients, forgeFluidName, color, potion, amplifier, durationTicks);
	}

	// Format: item[@meta][+item[@meta]...]. Null if empty, too long or an item is unknown
	@Nullable
	private static List<IngredientMatcher> parseIngredients(String acceptedItemsRaw) {
		String[] itemEntries = acceptedItemsRaw.split("\\+");
		if (itemEntries.length > MAX_INGREDIENTS) {
			return null;
		}

		List<IngredientMatcher> ingredients = new ArrayList<>();
		for (String itemEntry : itemEntries) {
			String itemId = parseItemId(itemEntry);
			ResourceLocation itemLocation = toResourceLocation(itemId);
			if (itemLocation == null || Item.REGISTRY.getObject(itemLocation) == null) {
				return null;
			}
			ingredients.add(new IngredientMatcher(itemId, parseMeta(itemEntry)));
		}
		return ingredients;
	}

	private static String parseItemId(String acceptedItemRaw) {
		int atIndex = acceptedItemRaw.indexOf('@');
		return atIndex < 0 ? acceptedItemRaw.trim() : acceptedItemRaw.substring(0, atIndex).trim();
	}

	private static int parseMeta(String acceptedItemRaw) {
		int atIndex = acceptedItemRaw.indexOf('@');
		if (atIndex < 0 || atIndex >= acceptedItemRaw.length() - 1) {
			return -1;
		}
		return parseInt(acceptedItemRaw.substring(atIndex + 1), -1);
	}

	private static int parseColor(String colorRaw) {
		String cleaned = colorRaw.trim();
		if (cleaned.startsWith("#")) {
			cleaned = cleaned.substring(1);
		}
		try {
			return Integer.parseInt(cleaned, 16) & 0xFFFFFF;
		} catch (NumberFormatException e) {
			return DEFAULT_TEA_COLOR;
		}
	}

	@Nullable
	private static Potion getPotion(String potionName) {
		String cleaned = potionName == null ? "" : potionName.trim();
		if (cleaned.isEmpty()) {
			return null;
		}
		ResourceLocation potionLocation = toResourceLocation(cleaned);
		return potionLocation == null ? null : Potion.REGISTRY.getObject(potionLocation);
	}

	private static int parseInt(String value, int fallback) {
		try {
			return Integer.parseInt(value.trim());
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	private static String normalize(String value) {
		return value.trim().toLowerCase(Locale.ROOT);
	}

	@Nullable
	private static ResourceLocation toResourceLocation(String value) {
		try {
			return new ResourceLocation(value);
		} catch (IllegalArgumentException ignored) {
			return null;
		}
	}
}
