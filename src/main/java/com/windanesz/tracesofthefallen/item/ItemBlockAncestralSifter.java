package com.windanesz.tracesofthefallen.item;

import com.windanesz.tracesofthefallen.Settings;
import com.windanesz.tracesofthefallen.block.BlockAncestralSifter;
import com.windanesz.tracesofthefallen.entity.EntityAncestralSifter;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class ItemBlockAncestralSifter extends ItemBlock {

	private final BlockAncestralSifter sifterBlock;

	public ItemBlockAncestralSifter(Block block) {
		super(block);
		this.sifterBlock = (BlockAncestralSifter) block;
	}

	@Override
	public boolean hasCustomEntity(ItemStack stack) {
		return true;
	}

	@Override
	public Entity createEntity(World world, Entity location, ItemStack stack) {
		EntitySifterItem item = new EntitySifterItem(world, location.posX, location.posY, location.posZ, stack);
		item.motionX = location.motionX;
		item.motionY = location.motionY;
		item.motionZ = location.motionZ;
		item.setPickupDelay(location.writeToNBT(new NBTTagCompound()).getShort("PickupDelay"));
		return item;
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		IBlockState state = worldIn.getBlockState(pos);
		BlockPos placementPos = state.getBlock().isReplaceable(worldIn, pos) ? pos : pos.offset(facing);
		EnumFacing entityFacing = player.getHorizontalFacing().getOpposite();

		if (!canPlaceAt(worldIn, placementPos, entityFacing) || !player.canPlayerEdit(placementPos, facing, player.getHeldItem(hand))) {
			return EnumActionResult.FAIL;
		}

		if (isChunkLimitReached(worldIn, placementPos)) {
			if (!worldIn.isRemote) {
				player.sendStatusMessage(new TextComponentTranslation("totf:ancestral_sifter.chunk_limit", Math.max(1, Settings.miscSettings.siftersPerChunk)), true);
			}
			return EnumActionResult.FAIL;
		}

		if (!worldIn.isRemote) {
			EntityAncestralSifter sifter = new EntityAncestralSifter(worldIn, placementPos, sifterBlock.getVariant(), entityFacing);
			worldIn.spawnEntity(sifter);
		}

		SoundType soundType = block.getSoundType(block.getDefaultState(), worldIn, placementPos, player);
		worldIn.playSound(player, placementPos, soundType.getPlaceSound(), SoundCategory.BLOCKS,
				(soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);

		if (!player.capabilities.isCreativeMode) {
			player.getHeldItem(hand).shrink(1);
		}

		return EnumActionResult.SUCCESS;
	}

	private boolean isChunkLimitReached(World world, BlockPos pos) {
		int minX = (pos.getX() >> 4) << 4;
		int minZ = (pos.getZ() >> 4) << 4;
		AxisAlignedBB chunkBounds = new AxisAlignedBB(minX, 0, minZ, minX + 16, world.getHeight(), minZ + 16);
		int count = world.getEntitiesWithinAABB(EntityAncestralSifter.class, chunkBounds, entity -> entity != null && !entity.isDead).size();
		return count >= Math.max(1, Settings.miscSettings.siftersPerChunk);
	}

	private boolean canPlaceAt(World world, BlockPos pos, EnumFacing facing) {
		BlockPos supportPos = pos.down();
		if (!world.getBlockState(supportPos).isSideSolid(world, supportPos, EnumFacing.UP)) {
			return false;
		}

		AxisAlignedBB bounds = EntityAncestralSifter.getPlacementBounds(pos, facing);
		return world.getCollisionBoxes(null, bounds).isEmpty()
				&& world.getEntitiesWithinAABB(EntityAncestralSifter.class, bounds, entity -> entity != null && !entity.isDead).isEmpty();
	}

	public static class EntitySifterItem extends EntityItem {

		public EntitySifterItem(World world) {
			super(world);
			this.isImmuneToFire = true;
		}

		public EntitySifterItem(World world, double x, double y, double z, ItemStack stack) {
			super(world, x, y, z, stack);
			this.isImmuneToFire = true;
		}
	}
}
