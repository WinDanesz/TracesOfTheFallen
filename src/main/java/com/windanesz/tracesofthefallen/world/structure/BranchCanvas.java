package com.windanesz.tracesofthefallen.world.structure;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.structure.StructureBoundingBox;

// Branches are carved both at chunk generation and at population, so a lost population write doesn't disconnect them
interface BranchCanvas {
    boolean contains(BlockPos pos);

    IBlockState get(BlockPos pos);

    // Tile entities and unbreakable rock
    boolean isProtected(IBlockState state, BlockPos pos);

    void set(BlockPos pos, IBlockState state);

    static BranchCanvas of(World world, StructureBoundingBox region) {
        return new BranchCanvas() {
            @Override
            public boolean contains(BlockPos pos) {
                return region.isVecInside(pos);
            }

            @Override
            public IBlockState get(BlockPos pos) {
                return world.getBlockState(pos);
            }

            @Override
            public boolean isProtected(IBlockState state, BlockPos pos) {
                return state.getBlock().hasTileEntity(state) || state.getBlockHardness(world, pos) < 0;
            }

            @Override
            public void set(BlockPos pos, IBlockState state) {
                world.setBlockState(pos, state, 2);
            }
        };
    }

    static BranchCanvas of(ChunkPrimer primer, int chunkX, int chunkZ) {
        return new BranchCanvas() {
            @Override
            public boolean contains(BlockPos pos) {
                return pos.getX() >> 4 == chunkX && pos.getZ() >> 4 == chunkZ && pos.getY() >= 0 && pos.getY() < 256;
            }

            @Override
            public IBlockState get(BlockPos pos) {
                return primer.getBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
            }

            @Override
            public boolean isProtected(IBlockState state, BlockPos pos) {
                // Raw terrain holds no tile entities, and bedrock is the only unbreakable block it can contain.
                return state.getBlock() == Blocks.BEDROCK;
            }

            @Override
            public void set(BlockPos pos, IBlockState state) {
                primer.setBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15, state);
            }
        };
    }
}
