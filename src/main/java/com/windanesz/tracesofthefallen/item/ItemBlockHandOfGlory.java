package com.windanesz.tracesofthefallen.item;

import com.windanesz.tracesofthefallen.block.BlockHandOfGlory;
import com.windanesz.tracesofthefallen.client.ClientProxy;
import net.minecraft.block.Block;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemBlockHandOfGlory extends ItemBlock {

	public ItemBlockHandOfGlory(Block block) {
		super(block);
		setMaxStackSize(1);
		setMaxDamage(BlockHandOfGlory.MAX_USES);
	}

	@Override
	public int getMetadata(int damage) {
		return damage;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		ItemStack stack = player.getHeldItem(hand);
		if (stack.getItemDamage() >= BlockHandOfGlory.MAX_USES) {
			return new ActionResult<>(EnumActionResult.PASS, stack); // spent: decoration only
		}
		if (!world.isRemote) {
			BlockHandOfGlory.activate(world, player, player.isSneaking());
			if (!player.capabilities.isCreativeMode) {
				int used = stack.getItemDamage() + 1;
				if (used >= BlockHandOfGlory.MAX_USES) {
					BlockHandOfGlory.burnOut(world, player.posX, player.posY + 1.0D, player.posZ);
				}
				stack.setItemDamage(used);
			}
		}
		player.getCooldownTracker().setCooldown(this, 20);
		player.swingArm(hand);
		return new ActionResult<>(EnumActionResult.SUCCESS, stack);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
		if (stack.getItemDamage() >= BlockHandOfGlory.MAX_USES) {
			tooltip.add(TextFormatting.DARK_GRAY + I18n.format("tile.totf:hand_of_glory.spent"));
			return;
		}
		ClientProxy.addMultiLineDescription(tooltip, TextFormatting.GRAY + I18n.format("tile.totf:hand_of_glory.desc"));
		tooltip.add(TextFormatting.DARK_GRAY + I18n.format("tile.totf:hand_of_glory.uses",
				BlockHandOfGlory.MAX_USES - stack.getItemDamage(), BlockHandOfGlory.MAX_USES));
	}
}
