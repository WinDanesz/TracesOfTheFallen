package com.windanesz.tracesofthefallen.block;

import com.windanesz.tracesofthefallen.Settings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

/** A withered hand with a few charges. Use for invisibility, sneak-use to disarm nearby trapped chests. */
public class BlockHandOfGlory extends Block implements IRechargeableBlock {

	public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
	// Spent charges, the last value means the hand is used up
	public static final PropertyInteger USED = PropertyInteger.create("used", 0, 3);
	public static final int MAX_USES = 3;

	private static final AxisAlignedBB AABB_NORTH = new AxisAlignedBB(2 / 16D, 0, 3 / 16D, 14 / 16D, 14 / 16D, 15 / 16D);
	private static final AxisAlignedBB AABB_SOUTH = new AxisAlignedBB(2 / 16D, 0, 1 / 16D, 14 / 16D, 14 / 16D, 13 / 16D);
	private static final AxisAlignedBB AABB_EAST = new AxisAlignedBB(1 / 16D, 0, 2 / 16D, 13 / 16D, 14 / 16D, 14 / 16D);
	private static final AxisAlignedBB AABB_WEST = new AxisAlignedBB(3 / 16D, 0, 2 / 16D, 15 / 16D, 14 / 16D, 14 / 16D);

	public BlockHandOfGlory() {
		super(Material.WOOD);
		setHardness(0.5F);
		setSoundType(SoundType.WOOD);
		setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(USED, 0));
	}

	@Override
	public int getUsesSpent(World world, BlockPos pos, IBlockState state) {
		return state.getValue(USED);
	}

	@Override
	public void setUsesSpent(World world, BlockPos pos, IBlockState state, int spent) {
		world.setBlockState(pos, state.withProperty(USED, Math.max(0, Math.min(MAX_USES, spent))), 3);
	}

	@Override
	public int getMaxUses() {
		return MAX_USES;
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		if (hand != EnumHand.MAIN_HAND || state.getValue(USED) >= MAX_USES) {
			return false; // a spent hand is only a decoration
		}
		if (!world.isRemote) {
			activate(world, player, player.isSneaking());
			if (!player.capabilities.isCreativeMode) {
				int used = state.getValue(USED) + 1;
				if (used >= MAX_USES) {
					burnOut(world, pos.getX() + 0.5D, pos.getY() + 0.3D, pos.getZ() + 0.5D);
				}
				world.setBlockState(pos, state.withProperty(USED, used), 3);
			}
		}
		return true;
	}

	// Server side only
	public static void activate(World world, EntityPlayer player, boolean sneaking) {
		if (sneaking) {
			int disarmed = disarmTrappedChests(world, player.getPosition(), Settings.miscSettings.handOfGloryChestRadius);
			world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.BLOCK_CHEST_LOCKED, SoundCategory.PLAYERS, 1.0F, disarmed > 0 ? 0.6F : 1.4F);
		} else {
			player.addPotionEffect(new PotionEffect(MobEffects.INVISIBILITY, Settings.miscSettings.handOfGloryInvisibilityDuration));
			world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.6F, 0.6F);
			if (world instanceof WorldServer) {
				((WorldServer) world).spawnParticle(EnumParticleTypes.SPELL_MOB_AMBIENT, player.posX, player.posY + 1.0D, player.posZ, 30, 0.4D, 0.6D, 0.4D, 0.0D);
			}
		}
	}

	public static void burnOut(World world, double x, double y, double z) {
		world.playSound(null, x, y, z, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1.0F, 0.8F);
		if (world instanceof WorldServer) {
			((WorldServer) world).spawnParticle(EnumParticleTypes.SMOKE_LARGE, x, y, z, 12, 0.2D, 0.2D, 0.2D, 0.02D);
		}
	}

	// Returns how many chests were disarmed
	public static int disarmTrappedChests(World world, BlockPos center, int radius) {
		double maxDistSq = (double) radius * radius;
		List<BlockPos> targets = new ArrayList<>();
		for (int cx = (center.getX() - radius) >> 4; cx <= (center.getX() + radius) >> 4; cx++) {
			for (int cz = (center.getZ() - radius) >> 4; cz <= (center.getZ() + radius) >> 4; cz++) {
				if (!world.isBlockLoaded(new ChunkPos(cx, cz).getBlock(0, 0, 0))) {
					continue;
				}
				Chunk chunk = world.getChunk(cx, cz);
				for (TileEntity te : chunk.getTileEntityMap().values()) {
					if (te instanceof TileEntityChest && te.getPos().distanceSq(center) <= maxDistSq
							&& world.getBlockState(te.getPos()).getBlock() == Blocks.TRAPPED_CHEST) {
						targets.add(te.getPos());
					}
				}
			}
		}

		for (BlockPos pos : targets) {
			disarm(world, pos);
		}
		return targets.size();
	}

	private static void disarm(World world, BlockPos pos) {
		IBlockState old = world.getBlockState(pos);
		TileEntity oldTile = world.getTileEntity(pos);
		if (old.getBlock() != Blocks.TRAPPED_CHEST || !(oldTile instanceof TileEntityChest)) {
			return;
		}
		NBTTagCompound data = oldTile.writeToNBT(new NBTTagCompound());
		// Empty the old chest first, otherwise replacing the block spills its contents
		((TileEntityChest) oldTile).clear();
		world.setBlockState(pos, Blocks.CHEST.getDefaultState().withProperty(BlockChest.FACING, old.getValue(BlockChest.FACING)), 3);
		TileEntity newTile = world.getTileEntity(pos);
		if (newTile instanceof TileEntityChest) {
			newTile.readFromNBT(data);
			newTile.markDirty();
		}
		if (world instanceof WorldServer) {
			((WorldServer) world).spawnParticle(EnumParticleTypes.SMOKE_NORMAL, pos.getX() + 0.5D, pos.getY() + 0.9D, pos.getZ() + 0.5D, 8, 0.3D, 0.1D, 0.3D, 0.01D);
		}
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
		return getDefaultState()
				.withProperty(FACING, placer.getHorizontalFacing().getOpposite())
				.withProperty(USED, Math.max(0, Math.min(MAX_USES, meta)));
	}

	@Override
	public int damageDropped(IBlockState state) {
		return state.getValue(USED);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		switch (state.getValue(FACING)) {
			case SOUTH:
				return AABB_SOUTH;
			case EAST:
				return AABB_EAST;
			case WEST:
				return AABB_WEST;
			case NORTH:
			default:
				return AABB_NORTH;
		}
	}

	@Override
	public boolean isFullBlock(IBlockState state) {
		return false;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state) {
		return false;
	}

	@Override
	public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
		return BlockFaceShape.UNDEFINED;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer() {
		return BlockRenderLayer.CUTOUT;
	}

	@Override
	public IBlockState withRotation(IBlockState state, Rotation rot) {
		return state.withProperty(FACING, rot.rotate(state.getValue(FACING)));
	}

	@Override
	public IBlockState withMirror(IBlockState state, Mirror mirror) {
		return state.withRotation(mirror.toRotation(state.getValue(FACING)));
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(FACING).getHorizontalIndex() | (state.getValue(USED) << 2);
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		return getDefaultState()
				.withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
				.withProperty(USED, (meta >> 2) & 3);
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, FACING, USED);
	}
}
