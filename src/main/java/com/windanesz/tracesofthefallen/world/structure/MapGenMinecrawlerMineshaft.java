package com.windanesz.tracesofthefallen.world.structure;

import com.windanesz.tracesofthefallen.Settings;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeMesa;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.structure.*;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MapGenMinecrawlerMineshaft extends MapGenMineshaft {
    // Private in vanilla
    private static final Method SAVE_START = findStartSaver();

    public MapGenMinecrawlerMineshaft(MapGenMineshaft original) {
        // In particular, retain the chance from customized/superflat generator options.
        super(Collections.singletonMap("chance", String.valueOf((Double) ReflectionHelper.getPrivateValue(
                MapGenMineshaft.class, original, new String[]{"chance", "field_82673_e"}))));
    }

    // Carve at chunk generation too, rooms carved only at population get lost when a chunk is saved mid-generation
    @Override
    public void generate(World world, int chunkX, int chunkZ, ChunkPrimer primer) {
        super.generate(world, chunkX, chunkZ, primer);
        if (primer == null || !containsDimension(world.provider.getDimension())) {
            return;
        }
        StructureBoundingBox chunk = new StructureBoundingBox(chunkX << 4, chunkZ << 4, (chunkX << 4) + 15, (chunkZ << 4) + 15);
        for (StructureStart start : structureMap.values()) {
            if (start.getComponents().isEmpty() || !start.getBoundingBox().intersectsWith(chunk)) continue;
            for (StructureComponent piece : start.getComponents()) {
                if (piece instanceof ChunkCarvedBranch && piece.getBoundingBox().intersectsWith(chunk)) {
                    ((ChunkCarvedBranch) piece).carveChunk(primer, chunkX, chunkZ);
                }
            }
        }
    }

    // Vanilla deletes pieces that hit liquid while populating, which left branches hanging over lava lakes. Put them back
    @Override
    public boolean generateStructure(World world, Random random, ChunkPos chunkPos) {
        int minX = (chunkPos.x << 4) + 8;
        int minZ = (chunkPos.z << 4) + 8;
        StructureBoundingBox region = new StructureBoundingBox(minX, minZ, minX + 15, minZ + 15);
        Map<StructureStart, List<StructureComponent>> before = new HashMap<>();
        if (containsDimension(world.provider.getDimension())) {
            initializeStructureData(world);
            for (StructureStart start : structureMap.values()) {
                if (start.getBoundingBox().intersectsWith(region)) {
                    before.put(start, new ArrayList<>(start.getComponents()));
                }
            }
        }
        boolean generated = super.generateStructure(world, random, chunkPos);
        for (Map.Entry<StructureStart, List<StructureComponent>> entry : before.entrySet()) {
            StructureStart start = entry.getKey();
            if (start.getComponents().size() == entry.getValue().size()) continue;
            start.getComponents().clear();
            start.getComponents().addAll(entry.getValue());
            // The vanilla pass saved the start without the deleted pieces.
            try {
                SAVE_START.invoke(this, start.getChunkPosX(), start.getChunkPosZ(), start);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not save mineshaft start", e);
            }
        }
        return generated;
    }

    @Override
    protected StructureStart getStructureStart(int chunkX, int chunkZ) {
        StructureStart start = super.getStructureStart(chunkX, chunkZ);
        if (!containsDimension(world.provider.getDimension())) {
            return start;
        }
        int nestFrequency = Settings.worldgenSettings.minecrawlerMineshaftFrequency;
        int shaftFrequency = Settings.worldgenSettings.minecrawlerBroodShaftFrequency;
        if (nestFrequency <= 0 && shaftFrequency <= 0) {
            return start;
        }
        // Do not advance the vanilla generator's random stream for our extra content.
        long seed = world.getSeed() ^ (chunkX * 341873128712L) ^ (chunkZ * 132897987541L);
        boolean mesa = world.getBiome(new BlockPos((chunkX << 4) + 8, 64, (chunkZ << 4) + 8)) instanceof BiomeMesa;
        int maxFloorY = world.getSeaLevel() - 8;
        if (nestFrequency > 0) {
            Random random = new Random(seed ^ 913174639L);
            // Sprawling shafts can hold a second infested branch; the rolls stay on our own random stream.
            if (random.nextInt(nestFrequency) == 0 && attachNest(world, start, random, mesa, maxFloorY)
                    && random.nextInt(3) == 0) {
                attachNest(world, start, random, mesa, maxFloorY);
            }
        }
        if (shaftFrequency > 0) {
            Random random = new Random(seed ^ 0x2545F4914F6CDD1DL);
            if (random.nextInt(shaftFrequency) == 0) {
                attachBroodShaft(world, start, random, mesa, maxFloorY);
            }
        }
        return start;
    }

    private static Method findStartSaver() {
        for (String name : new String[]{"setStructureStart", "func_143026_a"}) {
            try {
                Method method = MapGenStructure.class.getDeclaredMethod(name, int.class, int.class, StructureStart.class);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // Try the next mapping.
            }
        }
        throw new IllegalStateException("MapGenStructure.setStructureStart not found");
    }

    private static boolean containsDimension(int dimension) {
        for (int configured : Settings.worldgenSettings.dimensionList) {
            if (configured == dimension) return true;
        }
        return false;
    }

    static boolean attachNest(World world, StructureStart start, Random random, boolean mesa, int maxFloorY) {
        return attachBranch(world, start, random, 8, maxFloorY, (floor, facing, seed) ->
                new ComponentMinecrawlerNest(floor, facing, mesa, seed));
    }

    // Keeps the shaft floor above bedrock
    static boolean attachBroodShaft(World world, StructureStart start, Random random, boolean mesa, int maxFloorY) {
        return attachBranch(world, start, random, 8 + ComponentMinecrawlerShaft.DROP, maxFloorY, (floor, facing, seed) ->
                new ComponentMinecrawlerShaft(floor, facing, mesa, seed));
    }

    private interface BranchFactory {
        StructureComponent create(BlockPos entranceFloor, EnumFacing facing, long seed);
    }

    // Vanilla mineshafts can sit above the seabed under deep ocean, so skip branches near water biomes
    static boolean isExposedBiome(World world, StructureBoundingBox box) {
        int midX = (box.minX + box.maxX) / 2;
        int midZ = (box.minZ + box.maxZ) / 2;
        int[][] samples = {{midX, midZ}, {box.minX, box.minZ}, {box.maxX, box.minZ}, {box.minX, box.maxZ},
                {box.maxX, box.maxZ}, {midX, box.minZ}, {midX, box.maxZ}, {box.minX, midZ}, {box.maxX, midZ}};
        for (int[] sample : samples) {
            Biome biome = world.getBiome(new BlockPos(sample[0], 64, sample[1]));
            if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.OCEAN)
                    || BiomeDictionary.hasType(biome, BiomeDictionary.Type.RIVER)
                    || BiomeDictionary.hasType(biome, BiomeDictionary.Type.BEACH)) {
                return true;
            }
        }
        return false;
    }

    private static boolean attachBranch(World world, StructureStart start, Random random, int minFloorY, int maxFloorY,
                                        BranchFactory factory) {
        List<StructureComponent> candidates = new ArrayList<>(start.getComponents());
        Collections.shuffle(candidates, random);
        for (StructureComponent candidate : candidates) {
            if (!(candidate instanceof StructureMineshaftPieces.Corridor) || candidate.getCoordBaseMode() == null) continue;
            StructureBoundingBox box = candidate.getBoundingBox();
            if (box.minY - 1 < minFloorY || box.minY - 1 > maxFloorY) continue;

            // Both ends are already open in vanilla corridors. An occupied end fails the
            // intersection check, so this naturally extends an available dead end.
            EnumFacing forward = candidate.getCoordBaseMode();
            for (EnumFacing facing : new EnumFacing[]{forward, forward.getOpposite()}) {
                int x = (box.minX + box.maxX) / 2;
                int z = (box.minZ + box.maxZ) / 2;
                if (facing == EnumFacing.NORTH) z = box.minZ - 1;
                if (facing == EnumFacing.SOUTH) z = box.maxZ + 1;
                if (facing == EnumFacing.WEST) x = box.minX - 1;
                if (facing == EnumFacing.EAST) x = box.maxX + 1;
                StructureComponent branch = factory.create(new BlockPos(x, box.minY - 1, z), facing, random.nextLong());
                if (isExposedBiome(world, branch.getBoundingBox())) continue;
                if (StructureComponent.findIntersecting(start.getComponents(), branch.getBoundingBox()) == null) {
                    start.getComponents().add(branch);
                    start.getBoundingBox().expandTo(branch.getBoundingBox());
                    return true;
                }
            }
        }
        return false;
    }
}
