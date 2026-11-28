package com.windanesz.tracesofthefallen.compat.jei;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windanesz.tracesofthefallen.TracesOfTheFallen;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemAlreadyExistsException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

// Reads the bundled sifter loot tables. Folder layout matches what SifterLootResolver looks up
public final class SifterLootTables {

    private static final String BASE = "assets/" + TracesOfTheFallen.MODID + "/loot_tables/sifters";

    private SifterLootTables() {
    }

    public enum Medium {
        AIR, WATER, LAVA, FLUID
    }

    public static final class Table {
        public final String path;
        public final Medium medium;
        @Nullable
        public final ResourceLocation fluidBlock;
        @Nullable
        public final Integer dimension;
        @Nullable
        public final ResourceLocation biome;
        @Nullable
        public final String biomeType;
        public final List<Drop> drops = new ArrayList<>();
        // -1 when the table has more than one pool
        public double nothingChance = -1;

        Table(String path, Medium medium, @Nullable ResourceLocation fluidBlock, @Nullable Integer dimension,
                @Nullable ResourceLocation biome, @Nullable String biomeType) {
            this.path = path;
            this.medium = medium;
            this.fluidBlock = fluidBlock;
            this.dimension = dimension;
            this.biome = biome;
            this.biomeType = biomeType;
        }

        public boolean isDefault() {
            return dimension == null && biome == null && biomeType == null;
        }

        // Highest first: dimension + biome, dimension + biome type, dimension, biome, biome type, default
        int specificity() {
            if (dimension != null) {
                return biome != null ? 5 : biomeType != null ? 4 : 3;
            }
            return biome != null ? 2 : biomeType != null ? 1 : 0;
        }
    }

    public static final class Drop {
        public final ResourceLocation item;
        public final int meta;
        public final int minCount;
        public final int maxCount;
        public final double chance;
        public final int minRolls;
        public final int maxRolls;
        // Conditions aren't evaluated here
        public final boolean conditional;

        Drop(ResourceLocation item, int meta, int minCount, int maxCount, double chance, int minRolls, int maxRolls, boolean conditional) {
            this.item = item;
            this.meta = meta;
            this.minCount = minCount;
            this.maxCount = maxCount;
            this.chance = chance;
            this.minRolls = minRolls;
            this.maxRolls = maxRolls;
            this.conditional = conditional;
        }
    }

    public static List<Table> load() {
        List<Table> tables = new ArrayList<>();
        ModContainer mod = Loader.instance().getIndexedModList().get(TracesOfTheFallen.MODID);
        if (mod != null) {
            CraftingHelper.findFiles(mod, BASE, null, (root, file) -> {
                read(root, file, tables);
                return true;
            }, true, true);
        }
        if (tables.isEmpty()) {
            // In a dev environment the mod's source is the classes folder, while the assets sit in a separate resources folder
            readFromClasspath(tables);
        }
        tables.sort(Comparator.<Table>comparingInt(table -> table.medium.ordinal())
                .thenComparing(table -> table.fluidBlock == null ? "" : table.fluidBlock.toString())
                .thenComparingInt(Table::specificity)
                .thenComparing(table -> table.path));
        return tables;
    }

    private static void readFromClasspath(List<Table> tables) {
        try {
            URL url = SifterLootTables.class.getClassLoader().getResource(BASE);
            if (url == null) {
                return;
            }
            URI uri = url.toURI();
            if ("jar".equals(uri.getScheme())) {
                FileSystem fileSystem;
                boolean opened = false;
                try {
                    fileSystem = FileSystems.newFileSystem(uri, Collections.<String, Object>emptyMap());
                    opened = true;
                } catch (FileSystemAlreadyExistsException e) {
                    fileSystem = FileSystems.getFileSystem(uri);
                }
                try {
                    walk(fileSystem.getPath("/" + BASE), tables);
                } finally {
                    if (opened) {
                        fileSystem.close();
                    }
                }
            } else {
                walk(Paths.get(uri), tables);
            }
        } catch (Exception e) {
            TracesOfTheFallen.LOGGER.warn("Could not list the ancestral sifter loot tables for JEI", e);
        }
    }

    private static void walk(Path root, List<Table> tables) throws java.io.IOException {
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(Files::isRegularFile).forEach(file -> read(root, file, tables));
        }
    }

    private static void read(Path root, Path file, List<Table> tables) {
        String relative = root.relativize(file).toString().replace('\\', '/');
        if (!relative.endsWith(".json")) {
            return;
        }
        relative = relative.substring(0, relative.length() - ".json".length());
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Table table = parse(relative, new JsonParser().parse(reader).getAsJsonObject());
            if (table != null) {
                tables.add(table);
            }
        } catch (Exception e) {
            TracesOfTheFallen.LOGGER.warn("Could not read the ancestral sifter loot table {} for JEI", relative, e);
        }
    }

    // Null if the resolver never looks up this path
    @Nullable
    static Table parse(String path, JsonObject json) {
        Table table = parsePath(path);
        if (table == null) {
            return null;
        }

        JsonArray pools = json.has("pools") ? json.getAsJsonArray("pools") : new JsonArray();
        for (JsonElement poolElement : pools) {
            JsonObject pool = poolElement.getAsJsonObject();
            int[] rolls = range(pool, "rolls", 1);
            boolean poolConditional = hasConditions(pool);
            JsonArray entries = pool.has("entries") ? pool.getAsJsonArray("entries") : new JsonArray();

            int totalWeight = 0;
            int emptyWeight = 0;
            for (JsonElement entryElement : entries) {
                JsonObject entry = entryElement.getAsJsonObject();
                int weight = weight(entry);
                totalWeight += weight;
                if ("empty".equals(type(entry))) {
                    emptyWeight += weight;
                }
            }
            if (totalWeight <= 0) {
                continue;
            }
            if (pools.size() == 1 && rolls[0] == 1 && rolls[1] == 1) {
                table.nothingChance = emptyWeight / (double) totalWeight;
            }

            for (JsonElement entryElement : entries) {
                JsonObject entry = entryElement.getAsJsonObject();
                if (!"item".equals(type(entry)) || !entry.has("name")) {
                    continue;
                }
                int[] count = {1, 1};
                int meta = 0;
                if (entry.has("functions")) {
                    for (JsonElement functionElement : entry.getAsJsonArray("functions")) {
                        JsonObject function = functionElement.getAsJsonObject();
                        String name = function.has("function") ? function.get("function").getAsString() : "";
                        if (name.equals("set_count") || name.equals("minecraft:set_count")) {
                            count = range(function, "count", 1);
                        } else if (name.equals("set_data") || name.equals("minecraft:set_data")) {
                            meta = range(function, "data", 0)[0];
                        }
                    }
                }
                table.drops.add(new Drop(new ResourceLocation(entry.get("name").getAsString()), meta,
                        Math.max(1, count[0]), Math.max(1, count[1]), weight(entry) / (double) totalWeight,
                        rolls[0], rolls[1], poolConditional || hasConditions(entry)));
            }
        }
        return table;
    }

    @Nullable
    private static Table parsePath(String path) {
        String[] parts = path.split("/");
        int i;
        Medium medium;
        ResourceLocation fluidBlock = null;
        if (parts[0].equals("fluid")) {
            if (parts.length < 3) {
                return null;
            }
            medium = Medium.FLUID;
            fluidBlock = new ResourceLocation(parts[1], parts[2]);
            i = 3;
        } else if (parts[0].equals("air")) {
            medium = Medium.AIR;
            i = 1;
        } else if (parts[0].equals("water")) {
            medium = Medium.WATER;
            i = 1;
        } else if (parts[0].equals("lava")) {
            medium = Medium.LAVA;
            i = 1;
        } else {
            return null;
        }

        Integer dimension = null;
        ResourceLocation biome = null;
        String biomeType = null;
        try {
            if (i == parts.length - 1 && parts[i].equals("default")) {
                return new Table(path, medium, fluidBlock, null, null, null);
            }
            if (i + 1 < parts.length && parts[i].equals("dimension")) {
                dimension = Integer.parseInt(parts[i + 1]);
                i += 2;
            }
            if (i + 2 < parts.length && parts[i].equals("biome")) {
                biome = new ResourceLocation(parts[i + 1], parts[i + 2]);
                i += 3;
            } else if (i + 1 < parts.length && parts[i].equals("biometype")) {
                biomeType = parts[i + 1];
                i += 2;
            }
        } catch (NumberFormatException e) {
            return null;
        }
        if (i != parts.length || (dimension == null && biome == null && biomeType == null)) {
            return null;
        }
        return new Table(path, medium, fluidBlock, dimension, biome, biomeType);
    }

    private static String type(JsonObject entry) {
        String type = entry.has("type") ? entry.get("type").getAsString() : "item";
        return type.startsWith("minecraft:") ? type.substring("minecraft:".length()) : type;
    }

    private static int weight(JsonObject entry) {
        return entry.has("weight") ? Math.max(0, entry.get("weight").getAsInt()) : 1;
    }

    private static boolean hasConditions(JsonObject object) {
        return object.has("conditions") && object.getAsJsonArray("conditions").size() > 0;
    }

    private static int[] range(JsonObject object, String key, int fallback) {
        if (!object.has(key)) {
            return new int[]{fallback, fallback};
        }
        JsonElement element = object.get(key);
        if (element.isJsonObject()) {
            JsonObject range = element.getAsJsonObject();
            int min = range.has("min") ? (int) Math.floor(range.get("min").getAsFloat()) : fallback;
            int max = range.has("max") ? (int) Math.floor(range.get("max").getAsFloat()) : min;
            return new int[]{min, Math.max(min, max)};
        }
        int value = (int) Math.floor(element.getAsFloat());
        return new int[]{value, value};
    }
}
