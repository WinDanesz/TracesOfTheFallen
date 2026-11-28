package com.windanesz.tracesofthefallen.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** A block with charges that a Minecrawler Gland can recharge. */
public interface IRechargeableBlock {

	int getMaxUses();

	int getUsesSpent(World world, BlockPos pos, IBlockState state);

	void setUsesSpent(World world, BlockPos pos, IBlockState state, int spent);
}
