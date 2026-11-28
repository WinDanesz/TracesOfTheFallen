package com.windanesz.tracesofthefallen.world.structure;

import net.minecraft.world.chunk.ChunkPrimer;

// Carved at chunk generation, ahead of population
interface ChunkCarvedBranch {
    void carveChunk(ChunkPrimer primer, int chunkX, int chunkZ);
}
