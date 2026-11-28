package com.windanesz.tracesofthefallen.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** For blocks that use BlockTechnicalBlock proxies for multiblock structures. */
public interface IProxyMainBlock {
    boolean isMainBlockForProxy(IBlockAccess world, BlockPos mainPos, BlockPos proxyPos);

    // Bounding box of a proxy cell in local 0-1 coordinates, NULL_AABB for empty cells
    AxisAlignedBB getProxyCellAABB(IBlockState state, IBlockAccess world, BlockPos mainPos, BlockPos proxyPos);
}
