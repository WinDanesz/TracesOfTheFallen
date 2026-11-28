package com.windanesz.tracesofthefallen.item;

import com.windanesz.tracesofthefallen.Settings;
import com.windanesz.tracesofthefallen.client.ClientProxy;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityEvokerFangs;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

// A line of evoker fangs, or two rings around the user when sneaking
public class ItemFossilFangNecklace extends Item {

	private static final int LINE_LENGTH = 16;
	private static final int COOLDOWN = 50;

	public ItemFossilFangNecklace() {
		setMaxStackSize(1);
		setMaxDamage(Settings.miscSettings.fossilFangNecklaceUses);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		ItemStack stack = player.getHeldItem(hand);
		if (!world.isRemote) {
			if (player.isSneaking()) {
				castCircle(world, player);
			} else {
				castLine(world, player);
			}
			world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.EVOCATION_ILLAGER_CAST_SPELL, SoundCategory.PLAYERS, 1.0F, 1.0F);
			if (!player.capabilities.isCreativeMode) {
				int used = stack.getItemDamage() + 1;
				if (used >= stack.getMaxDamage()) {
					player.renderBrokenItemStack(stack);
					stack.shrink(1);
				} else {
					stack.setItemDamage(used);
				}
			}
		}
		player.getCooldownTracker().setCooldown(this, COOLDOWN);
		player.swingArm(hand);
		return new ActionResult<>(EnumActionResult.SUCCESS, stack);
	}

	private static void castLine(World world, EntityPlayer player) {
		// Same angle convention as the Evoker: atan2(dz, dx) of the casting direction
		float angle = (float) Math.toRadians(player.rotationYaw + 90.0F);
		double minY = player.posY - 1.0D;
		double maxY = player.posY + 1.0D;
		for (int i = 0; i < LINE_LENGTH; i++) {
			double dist = 1.25D * (i + 1);
			spawnFangs(world, player, player.posX + MathHelper.cos(angle) * dist, player.posZ + MathHelper.sin(angle) * dist, minY, maxY, angle, i);
		}
	}

	private static void castCircle(World world, EntityPlayer player) {
		float angle = (float) Math.toRadians(player.rotationYaw + 90.0F);
		double minY = player.posY - 1.0D;
		double maxY = player.posY + 1.0D;
		for (int i = 0; i < 5; i++) {
			float a = angle + i * (float) Math.PI * 0.4F;
			spawnFangs(world, player, player.posX + MathHelper.cos(a) * 1.5D, player.posZ + MathHelper.sin(a) * 1.5D, minY, maxY, a, 0);
		}
		for (int i = 0; i < 8; i++) {
			float a = angle + i * (float) Math.PI * 2.0F / 8.0F + 1.2566371F;
			spawnFangs(world, player, player.posX + MathHelper.cos(a) * 2.5D, player.posZ + MathHelper.sin(a) * 2.5D, minY, maxY, a, 3);
		}
	}

	// Same as the Evoker: the fang drops onto the first surface between maxY and minY
	private static void spawnFangs(World world, EntityPlayer caster, double x, double z, double minY, double maxY, float rotation, int delay) {
		BlockPos pos = new BlockPos(x, maxY, z);
		boolean found = false;
		double yOffset = 0.0D;
		while (true) {
			BlockPos below = pos.down();
			if (world.getBlockState(below).isSideSolid(world, below, EnumFacing.UP)) {
				if (!world.isAirBlock(pos)) {
					IBlockState state = world.getBlockState(pos);
					AxisAlignedBB box = state.getCollisionBoundingBox(world, pos);
					if (box != null) {
						yOffset = box.maxY;
					}
				}
				found = true;
				break;
			}
			pos = pos.down();
			if (pos.getY() < MathHelper.floor(minY) - 1) {
				break;
			}
		}
		if (found) {
			world.spawnEntity(new EntityEvokerFangs(world, x, pos.getY() + yOffset, z, rotation, delay, caster));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
		ClientProxy.addMultiLineDescription(tooltip, TextFormatting.GRAY + I18n.format("item.totf:fossil_fang_necklace.desc"));
		tooltip.add(TextFormatting.DARK_GRAY + I18n.format("item.totf:fossil_fang_necklace.uses",
				stack.getMaxDamage() - stack.getItemDamage(), stack.getMaxDamage()));
	}
}
