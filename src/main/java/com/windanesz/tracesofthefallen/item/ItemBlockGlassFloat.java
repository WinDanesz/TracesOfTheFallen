package com.windanesz.tracesofthefallen.item;

import com.windanesz.tracesofthefallen.block.BlockGlassFloat;
import com.windanesz.tracesofthefallen.client.ClientProxy;
import com.windanesz.tracesofthefallen.entity.EntityGlassFloat;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemBlockGlassFloat extends ItemBlock {

	private final BlockGlassFloat glassFloat;

	public ItemBlockGlassFloat(Block block) {
		super(block);
		this.glassFloat = (BlockGlassFloat) block;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		super.addInformation(stack, worldIn, tooltip, flagIn);
		List<ItemStack> ropes = EntityGlassFloat.getRopeItemStacks();
		String rope = ropes.isEmpty() ? I18n.format("item.totf:glass_float.rope") : ropes.get(0).getDisplayName();
		ClientProxy.addMultiLineDescription(tooltip, TextFormatting.GRAY + I18n.format("item.totf:glass_float.desc", rope));
		ClientProxy.addMultiLineDescription(tooltip, TextFormatting.GRAY + I18n.format("item.totf:glass_float.desc2", new ItemStack(Items.IRON_NUGGET).getDisplayName()));
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		if (facing == EnumFacing.UP && BlockGlassFloat.isWaterSurface(world, pos)) {
			return placeOnWater(player, world, pos, hand, facing);
		}

		// Aiming at the block below shallow water: the target position is the water itself, which the
		// regular ItemBlock logic would treat as replaceable and overwrite.
		BlockPos targetPos = world.getBlockState(pos).getBlock().isReplaceable(world, pos) ? pos : pos.offset(facing);
		if (world.getBlockState(targetPos).getMaterial() == Material.WATER) {
			if (facing == EnumFacing.UP && BlockGlassFloat.isWaterSurface(world, targetPos)) {
				return placeOnWater(player, world, targetPos, hand, facing);
			}
			return EnumActionResult.FAIL;
		}

		return super.onItemUse(player, world, pos, hand, facing, hitX, hitY, hitZ);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		ItemStack stack = player.getHeldItem(hand);
		RayTraceResult result = this.rayTrace(world, player, true);

		if (result == null || result.typeOfHit != RayTraceResult.Type.BLOCK) {
			return new ActionResult<>(EnumActionResult.PASS, stack);
		}

		BlockPos pos = result.getBlockPos();
		if (!world.isBlockModifiable(player, pos) || !player.canPlayerEdit(pos.up(), EnumFacing.UP, stack)) {
			return new ActionResult<>(EnumActionResult.FAIL, stack);
		}

		if (BlockGlassFloat.isWaterSurface(world, pos)) {
			return new ActionResult<>(placeOnWater(player, world, pos, hand, EnumFacing.UP), stack);
		}

		return new ActionResult<>(EnumActionResult.PASS, stack);
	}

	private EnumActionResult placeOnWater(EntityPlayer player, World world, BlockPos waterPos, EnumHand hand, EnumFacing facing) {
		ItemStack stack = player.getHeldItem(hand);
		BlockPos placePos = waterPos.up();

		if (!world.isAirBlock(placePos) || !player.canPlayerEdit(placePos, facing, stack)) {
			return EnumActionResult.FAIL;
		}

		if (!world.isRemote) {
			EntityGlassFloat entity = new EntityGlassFloat(world, placePos, glassFloat.getVariant(), BlockGlassFloat.getRopeCapacity(world, waterPos));
			world.spawnEntity(entity);
		}

		SoundType soundtype = this.block.getSoundType(this.block.getDefaultState(), world, placePos, player);
		world.playSound(player, placePos, soundtype.getPlaceSound(), SoundCategory.BLOCKS,
				(soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);

		if (!player.capabilities.isCreativeMode) {
			stack.shrink(1);
		}

		return EnumActionResult.SUCCESS;
	}
}
