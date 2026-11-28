package com.windanesz.tracesofthefallen.item;

import com.windanesz.tracesofthefallen.Settings;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

// Hidden from the creative tab and search by listing nothing. Search only updates after a resource reload
public class ItemBlockTechnical extends ItemBlock {

	public ItemBlockTechnical(Block block) {
		super(block);
	}

	@Override
	public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
		if (!Settings.clientSettings.hideTechnicalBlocks) {
			super.getSubItems(tab, items);
		}
	}
}
