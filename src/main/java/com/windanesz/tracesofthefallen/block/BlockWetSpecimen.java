package com.windanesz.tracesofthefallen.block;

import com.windanesz.tracesofthefallen.Settings;
import com.windanesz.tracesofthefallen.tile.TileEntityWetSpecimen;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Glass jar with a preserved vex. The vex is drawn by TileEntityWetSpecimenRenderer so the glass and liquid blend over it. */
public class BlockWetSpecimen extends BlockDecoration implements IRechargeableBlock {

	// Param is 1 if the poke pushes toward -X
	public static final int POKE_EVENT = 1;

	public BlockWetSpecimen() {
		super(Material.GLASS);
		setSoundType(SoundType.GLASS);
		setHardness(0.5F);
		setResistance(0.5F);
		setBoundingBox(new AxisAlignedBB(3 / 16D, 0.0D, 3 / 16D, 13 / 16D, 1.0D, 13 / 16D));
	}

	// Spent count lives in the tile entity, the item keeps it as metadata
	public static int maxUses() {
		return Settings.mobSettings.wetSpecimenUses;
	}

	@Override
	public int getMaxUses() {
		return maxUses();
	}

	@Override
	public int getUsesSpent(World world, BlockPos pos, IBlockState state) {
		TileEntity te = world.getTileEntity(pos);
		return te instanceof TileEntityWetSpecimen ? MathHelper.clamp(((TileEntityWetSpecimen) te).getUsesSpent(), 0, maxUses()) : 0;
	}

	@Override
	public void setUsesSpent(World world, BlockPos pos, IBlockState state, int spent) {
		TileEntity te = world.getTileEntity(pos);
		if (te instanceof TileEntityWetSpecimen) {
			((TileEntityWetSpecimen) te).setUsesSpent(MathHelper.clamp(spent, 0, maxUses()));
		}
	}

	@Override
	public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
		super.onBlockPlacedBy(world, pos, state, placer, stack);
		setUsesSpent(world, pos, state, stack.getMetadata());
	}

	private ItemStack getJarStack(IBlockAccess world, BlockPos pos) {
		TileEntity te = world.getTileEntity(pos);
		int spent = te instanceof TileEntityWetSpecimen ? MathHelper.clamp(((TileEntityWetSpecimen) te).getUsesSpent(), 0, maxUses()) : 0;
		return new ItemStack(this, 1, spent);
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		drops.add(getJarStack(world, pos));
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
		return getJarStack(world, pos);
	}

	// Keep the tile entity around until getDrops
	@Override
	public boolean removedByPlayer(IBlockState state, World world, BlockPos pos, EntityPlayer player, boolean willHarvest) {
		return willHarvest || super.removedByPlayer(state, world, pos, player, false);
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, BlockPos pos, IBlockState state, @Nullable TileEntity te, ItemStack stack) {
		super.harvestBlock(world, player, pos, state, te, stack);
		world.setBlockToAir(pos);
	}

	@Override
	public boolean canRenderInLayer(IBlockState state, BlockRenderLayer layer) {
		// Not via getRenderLayer(), that would disable depth writes for the held item and break the jar in hand
		return layer == BlockRenderLayer.TRANSLUCENT;
	}

	// Right-click pokes the jar, unless holding a block
	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
			EnumFacing side, float hitX, float hitY, float hitZ) {
		if (player.getHeldItem(hand).getItem() instanceof ItemBlock) {
			return false;
		}
		if (!world.isRemote) {
			// Which side of the specimen (its local +X or -X) the player is knocking from
			EnumFacing facing = state.getValue(FACING);
			double dx = player.posX - (pos.getX() + 0.5D);
			double dz = player.posZ - (pos.getZ() + 0.5D);
			double localX;
			switch (facing) {
				case WEST:
					localX = dz;
					break;
				case NORTH:
					localX = -dx;
					break;
				case EAST:
					localX = -dz;
					break;
				case SOUTH:
				default:
					localX = dx;
					break;
			}
			// Tilting positive rolls the specimen's top toward local -X, i.e. away from a player on the +X side
			world.addBlockEvent(pos, this, POKE_EVENT, localX >= 0 ? 1 : 0);
			world.playSound(null, pos, SoundEvents.BLOCK_GLASS_HIT, SoundCategory.BLOCKS, 0.5F, 1.4F + world.rand.nextFloat() * 0.3F);
		}
		return true;
	}

	// Forward the poke to the tile entity
	@Override
	public boolean eventReceived(IBlockState state, World world, BlockPos pos, int id, int param) {
		TileEntity te = world.getTileEntity(pos);
		return te != null && te.receiveClientEvent(id, param);
	}

	@Override
	public boolean hasTileEntity(IBlockState state) {
		return true;
	}

	@Nullable
	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityWetSpecimen();
	}
}
