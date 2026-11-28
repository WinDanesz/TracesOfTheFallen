package com.windanesz.tracesofthefallen.tile;

import com.windanesz.tracesofthefallen.block.BlockWetSpecimen;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;

// Doesn't tick, the renderer animates from world time. Saves the spent charges, the last poke is client only
public class TileEntityWetSpecimen extends TileEntity {

	private static final String USES_SPENT_TAG = "UsesSpent";

	private int usesSpent = 0;

	private long pokeTime = Long.MIN_VALUE;
	// Which way along local X the poke pushed it
	private int pokeDirection = 1;

	@Override
	public boolean receiveClientEvent(int id, int type) {
		if (id == BlockWetSpecimen.POKE_EVENT) {
			if (world != null && world.isRemote) {
				pokeTime = world.getTotalWorldTime();
				pokeDirection = type > 0 ? 1 : -1;
			}
			return true;
		}
		return super.receiveClientEvent(id, type);
	}

	public int getUsesSpent() {
		return usesSpent;
	}

	public void setUsesSpent(int usesSpent) {
		this.usesSpent = Math.max(0, usesSpent);
		markDirty();
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		usesSpent = compound.getInteger(USES_SPENT_TAG);
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setInteger(USES_SPENT_TAG, usesSpent);
		return compound;
	}

	public long getPokeTime() {
		return pokeTime;
	}

	public int getPokeDirection() {
		return pokeDirection;
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return new AxisAlignedBB(pos);
	}
}
