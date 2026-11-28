package com.windanesz.tracesofthefallen.tile;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

// No item handler capability on purpose, so hoppers can't get at the item
public class TileEntityClayPot extends TileEntity {

	public static final String STORED_ITEM_TAG = "StoredItem";

	private ItemStack storedItem = ItemStack.EMPTY;

	public ItemStack getStoredItem() {
		return storedItem;
	}

	public void setStoredItem(ItemStack storedItem) {
		this.storedItem = storedItem;
		this.markDirty();
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		this.storedItem = compound.hasKey(STORED_ITEM_TAG)
				? new ItemStack(compound.getCompoundTag(STORED_ITEM_TAG))
				: ItemStack.EMPTY;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		if (!this.storedItem.isEmpty()) {
			compound.setTag(STORED_ITEM_TAG, this.storedItem.writeToNBT(new NBTTagCompound()));
		}
		return compound;
	}
}
