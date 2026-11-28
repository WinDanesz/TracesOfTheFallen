package com.windanesz.tracesofthefallen.misc;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

public class PosUtils {

	// Null if nothing within maxDistance
	public static BlockPos findNearbyAirSpace(World world, BlockPos startPos, int maxDistance) {
		Random random = new Random();

		for (int i = 0; i < 100; i++) { // Limit search attempts
			int x = startPos.getX() + random.nextInt(maxDistance * 2 + 1) - maxDistance;
			int z = startPos.getZ() + random.nextInt(maxDistance * 2 + 1) - maxDistance;

			// Search from the start Y level up and down a bit
			for (int yOffset = 0; yOffset <= 5; yOffset++) {
				if (tryPos(world, new BlockPos(x, startPos.getY() + yOffset, z))) {
					return new BlockPos(x, startPos.getY() + yOffset, z);
				}
				if (yOffset != 0 && tryPos(world, new BlockPos(x, startPos.getY() - yOffset, z))) {
					return new BlockPos(x, startPos.getY() - yOffset, z);
				}
			}
		}

		return null;
	}

	// Solid ground with two air blocks above
	private static boolean tryPos(World world, BlockPos pos) {
		IBlockState groundState = world.getBlockState(pos.down());
		IBlockState feetState = world.getBlockState(pos);
		IBlockState headState = world.getBlockState(pos.up());

		// Check for solid ground and two blocks of air for the entity
		return groundState.isSideSolid(world, pos.down(), EnumFacing.UP) &&
				feetState.getBlock().isAir(feetState, world, pos) &&
				headState.getBlock().isAir(headState, world, pos.up());
	}

}
