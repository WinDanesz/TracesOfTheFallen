package com.windanesz.tracesofthefallen.item;

import com.windanesz.tracesofthefallen.Settings;
import com.windanesz.tracesofthefallen.TracesOfTheFallen;
import com.windanesz.tracesofthefallen.block.IRechargeableBlock;
import com.windanesz.tracesofthefallen.client.ClientProxy;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Recharging is done in the right-click event, since these blocks handle right-click themselves
@Mod.EventBusSubscriber(modid = TracesOfTheFallen.MODID)
public class ItemMinecrawlerGland extends Item {

	// Registry name -> fraction of max charges restored
	private static Map<ResourceLocation, Double> rechargeFractions = null;

	public static void clearRechargeCache() {
		rechargeFractions = null;
	}

	private static Map<ResourceLocation, Double> getRechargeFractions() {
		if (rechargeFractions == null) {
			rechargeFractions = new HashMap<>();
			for (String entry : Settings.miscSettings.minecrawlerGlandRechargeableBlocks) {
				String[] parts = entry.split(",");
				if (parts.length != 2) {
					continue;
				}
				try {
					double fraction = Double.parseDouble(parts[1].trim());
					if (fraction > 0) {
						rechargeFractions.put(new ResourceLocation(parts[0].trim().toLowerCase(Locale.ROOT)), Math.min(fraction, 1.0D));
					}
				} catch (NumberFormatException ignored) {}
			}
		}
		return rechargeFractions;
	}

	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		ItemStack stack = event.getItemStack();
		if (!(stack.getItem() instanceof ItemMinecrawlerGland)) {
			return;
		}
		World world = event.getWorld();
		BlockPos pos = event.getPos();
		IBlockState state = world.getBlockState(pos);
		Double fraction = getRechargeFractions().get(state.getBlock().getRegistryName());
		if (fraction == null || !(state.getBlock() instanceof IRechargeableBlock)) {
			return;
		}
		IRechargeableBlock block = (IRechargeableBlock) state.getBlock();
		int spent = block.getUsesSpent(world, pos, state);
		if (spent <= 0) {
			return; // already full: let the block handle the click as usual
		}

		// Cancelling on the client still sends the click to the server, which makes the same check
		event.setCanceled(true);
		event.setCancellationResult(EnumActionResult.SUCCESS);
		EntityPlayer player = event.getEntityPlayer();
		if (world.isRemote) {
			TracesOfTheFallen.proxy.renderItemActivation(stack.copy());
			return;
		}

		int restored = Math.max(1, (int) Math.round(fraction * block.getMaxUses()));
		block.setUsesSpent(world, pos, state, Math.max(0, spent - restored));
		if (!player.capabilities.isCreativeMode) {
			stack.shrink(1);
		}
		world.playSound(null, pos, SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.BLOCKS, 1.0F, 0.8F);
		if (world instanceof WorldServer) {
			((WorldServer) world).spawnParticle(EnumParticleTypes.SPELL_WITCH, pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, 15, 0.3D, 0.3D, 0.3D, 0.0D);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
		ClientProxy.addMultiLineDescription(tooltip, TextFormatting.GRAY + I18n.format("item.totf:minecrawler_gland.desc"));
	}
}
