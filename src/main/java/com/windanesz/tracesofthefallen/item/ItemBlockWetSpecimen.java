package com.windanesz.tracesofthefallen.item;

import com.windanesz.tracesofthefallen.Settings;
import com.windanesz.tracesofthefallen.block.BlockWetSpecimen;
import com.windanesz.tracesofthefallen.entity.living.EntityAlliedVex;
import net.minecraft.block.Block;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

// Use places the jar, sneak-use releases allied vexes. Metadata is the number of charges spent
public class ItemBlockWetSpecimen extends ItemBlock {

	public ItemBlockWetSpecimen(Block block) {
		super(block);
		setHasSubtypes(true);
		setMaxDamage(0);
	}

	@Override
	public int getMetadata(int damage) {
		return damage;
	}

	public static int getUsesSpent(ItemStack stack) {
		return MathHelper.clamp(stack.getMetadata(), 0, BlockWetSpecimen.maxUses());
	}

	public static boolean hasCharges(ItemStack stack) {
		return getUsesSpent(stack) < BlockWetSpecimen.maxUses();
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing,
			float hitX, float hitY, float hitZ) {
		if (player.isSneaking() && hasCharges(player.getHeldItem(hand))) {
			release(world, player, hand);
			return EnumActionResult.SUCCESS;
		}
		// Not sneaking, or spent: behave like any block item
		return super.onItemUse(player, world, pos, hand, facing, hitX, hitY, hitZ);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		ItemStack stack = player.getHeldItem(hand);
		if (player.isSneaking() && hasCharges(stack)) {
			release(world, player, hand);
			return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
		}
		return new ActionResult<>(EnumActionResult.PASS, stack);
	}

	private void release(World world, EntityPlayer player, EnumHand hand) {
		player.swingArm(hand);
		if (world.isRemote) {
			return;
		}

		summonVexes(world, player);
		spendCharge(player, hand);
		player.addStat(StatList.getObjectUseStats(this));
		// Set server-side only; the tracker syncs it (and the cooldown overlay) to the client
		player.getCooldownTracker().setCooldown(this, Settings.mobSettings.wetSpecimenCooldownSeconds * 20);
	}

	private static void spendCharge(EntityPlayer player, EnumHand hand) {
		if (player.capabilities.isCreativeMode) {
			return;
		}
		ItemStack held = player.getHeldItem(hand);
		int spent = getUsesSpent(held) + 1;

		if (held.getCount() == 1) {
			held.setItemDamage(spent);
		} else {
			// Only one jar of the stack is used; it splits off with its own charge count
			held.shrink(1);
			ItemStack used = new ItemStack(held.getItem(), 1, spent);
			if (!player.inventory.addItemStackToInventory(used)) {
				player.dropItem(used, false);
			}
		}

		if (spent >= BlockWetSpecimen.maxUses()) {
			player.sendStatusMessage(new TextComponentTranslation("item.totf:wet_specimen.spent_message"), true);
		}
	}

	private static void summonVexes(World world, EntityPlayer player) {
		double x = player.posX;
		double y = player.posY + 1.0D;
		double z = player.posZ;

		world.playSound(null, x, y, z, SoundEvents.BLOCK_GLASS_HIT, SoundCategory.PLAYERS, 0.8F, 0.8F);
		world.playSound(null, x, y, z, SoundEvents.EVOCATION_ILLAGER_PREPARE_SUMMON, SoundCategory.PLAYERS, 1.0F, 1.0F);
		if (world instanceof WorldServer) {
			((WorldServer) world).spawnParticle(EnumParticleTypes.SPELL_WITCH, x, y, z, 20, 0.6D, 0.6D, 0.6D, 0.0D);
		}

		BlockPos playerPos = new BlockPos(player);
		int lifetime = Settings.mobSettings.wetSpecimenVexLifetimeSeconds * 20;
		for (int i = 0; i < Settings.mobSettings.wetSpecimenSummonCount; i++) {
			EntityAlliedVex vex = new EntityAlliedVex(world);
			// Same placement and equipment (iron sword) as an evoker's summon
			BlockPos spawnPos = playerPos.add(-2 + world.rand.nextInt(5), 1, -2 + world.rand.nextInt(5));
			vex.moveToBlockPosAndAngles(spawnPos, 0.0F, 0.0F);
			vex.onInitialSpawn(world.getDifficultyForLocation(spawnPos), null);
			vex.setOwnerPlayer(player);
			vex.setBoundOrigin(spawnPos);
			vex.setLifetime(lifetime);
			world.spawnEntity(vex);
		}
	}

	@Override
	public boolean showDurabilityBar(ItemStack stack) {
		int spent = getUsesSpent(stack);
		return spent > 0 && spent < BlockWetSpecimen.maxUses();
	}

	@Override
	public double getDurabilityForDisplay(ItemStack stack) {
		return getUsesSpent(stack) / (double) BlockWetSpecimen.maxUses();
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
		super.addInformation(stack, world, tooltip, flag);
		tooltip.add(TextFormatting.GRAY + "" + TextFormatting.ITALIC + I18n.format("item.totf:wet_specimen.tooltip"));
		if (hasCharges(stack)) {
			int left = BlockWetSpecimen.maxUses() - getUsesSpent(stack);
			tooltip.add(TextFormatting.GRAY + I18n.format("item.totf:wet_specimen.uses", left, BlockWetSpecimen.maxUses()));
			tooltip.add(TextFormatting.DARK_GRAY + I18n.format("item.totf:wet_specimen.usage"));
		} else {
			tooltip.add(TextFormatting.DARK_GRAY + "" + TextFormatting.ITALIC + I18n.format("item.totf:wet_specimen.spent"));
		}
	}
}
