package com.windanesz.tracesofthefallen.entity.living;

import com.windanesz.tracesofthefallen.Settings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityVex;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A vex from a Wet Specimen jar that fights for a player and vanishes when its time is up. */
public class EntityAlliedVex extends EntityVex implements IEntityOwnable {

	@Nullable
	private UUID ownerId;
	// <= 0 means no limit, e.g. summoned by command
	private int lifeTicks;

	public EntityAlliedVex(World world) {
		super(world);
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(Settings.mobSettings.wetSpecimenVexMaxHealth);
		this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(Settings.mobSettings.wetSpecimenVexAttackDamage);
	}

	// Vanilla setLimitedLife only starts starving the vex when time runs out, this removes it right away
	public void setLifetime(int ticks) {
		this.lifeTicks = ticks;
	}

	@Override
	protected void initEntityAI() {
		super.initEntityAI();
		removeTasks(this.targetTasks, EntityAINearestAttackableTarget.class);

		this.targetTasks.addTask(1, new AIDefendOwner(this));
		this.targetTasks.addTask(2, new AIAssistOwner(this));
		this.targetTasks.addTask(4, new EntityAINearestAttackableTarget<>(this, EntityLiving.class, 10, true, false,
				target -> target instanceof IMob && !(target instanceof EntityCreeper) && !isAlly(target)));
	}

	private static void removeTasks(EntityAITasks tasks, Class<? extends EntityAIBase> type) {
		List<EntityAIBase> toRemove = new ArrayList<>();
		for (EntityAITasks.EntityAITaskEntry entry : tasks.taskEntries) {
			if (type.isInstance(entry.action)) {
				toRemove.add(entry.action);
			}
		}
		toRemove.forEach(tasks::removeTask);
	}

	public void setOwnerPlayer(EntityPlayer player) {
		this.ownerId = player.getUniqueID();
	}

	@Nullable
	@Override
	public UUID getOwnerId() {
		return ownerId;
	}

	// getOwner() is the vanilla evoker owner and stays null
	@Nullable
	public EntityPlayer getOwnerPlayer() {
		return ownerId == null ? null : this.world.getPlayerEntityByUUID(ownerId);
	}

	public boolean isAlly(@Nullable Entity entity) {
		if (entity == null || ownerId == null) {
			return false;
		}
		return ownerId.equals(entity.getUniqueID())
				|| entity instanceof IEntityOwnable && ownerId.equals(((IEntityOwnable) entity).getOwnerId());
	}

	@Override
	public boolean isOnSameTeam(Entity entity) {
		return isAlly(entity) || super.isOnSameTeam(entity);
	}

	@Override
	public void setAttackTarget(@Nullable EntityLivingBase target) {
		super.setAttackTarget(isAlly(target) ? null : target);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return !isAlly(source.getTrueSource()) && super.attackEntityFrom(source, amount);
	}

	@Override
	protected boolean canDespawn() {
		return false;
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (!this.world.isRemote) {
			if (this.lifeTicks > 0 && --this.lifeTicks == 0) {
				// Normal death animation, sound and poof
				this.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
				if (this.getHealth() > 0.0F) {
					this.setDead(); // damage was somehow refused - don't leave it around forever
				}
				return;
			}
			EntityPlayer owner = getOwnerPlayer();
			if (owner != null) {
				// The vanilla wander AI roams around the bound origin - keep it on the owner
				this.setBoundOrigin(new BlockPos(owner).up(2));
			}
		}
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound compound) {
		super.writeEntityToNBT(compound);
		if (ownerId != null) {
			compound.setUniqueId("AllyOwner", ownerId);
		}
		compound.setInteger("AllyLifeTicks", lifeTicks);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound compound) {
		super.readEntityFromNBT(compound);
		if (compound.hasUniqueId("AllyOwner")) {
			ownerId = compound.getUniqueId("AllyOwner");
		}
		lifeTicks = compound.getInteger("AllyLifeTicks");
	}

	private static class AIDefendOwner extends EntityAITarget {
		private final EntityAlliedVex vex;
		private EntityLivingBase attacker;
		private int timestamp;

		AIDefendOwner(EntityAlliedVex vex) {
			super(vex, false);
			this.vex = vex;
			this.setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			EntityPlayer owner = vex.getOwnerPlayer();
			if (owner == null) {
				return false;
			}
			this.attacker = owner.getRevengeTarget();
			return owner.getRevengeTimer() != this.timestamp && this.isSuitableTarget(this.attacker, false);
		}

		@Override
		public void startExecuting() {
			this.taskOwner.setAttackTarget(this.attacker);
			EntityPlayer owner = vex.getOwnerPlayer();
			if (owner != null) {
				this.timestamp = owner.getRevengeTimer();
			}
			super.startExecuting();
		}
	}

	private static class AIAssistOwner extends EntityAITarget {
		private final EntityAlliedVex vex;
		private EntityLivingBase target;
		private int timestamp;

		AIAssistOwner(EntityAlliedVex vex) {
			super(vex, false);
			this.vex = vex;
			this.setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			EntityPlayer owner = vex.getOwnerPlayer();
			if (owner == null) {
				return false;
			}
			this.target = owner.getLastAttackedEntity();
			return owner.getLastAttackedEntityTime() != this.timestamp && this.isSuitableTarget(this.target, false);
		}

		@Override
		public void startExecuting() {
			this.taskOwner.setAttackTarget(this.target);
			EntityPlayer owner = vex.getOwnerPlayer();
			if (owner != null) {
				this.timestamp = owner.getLastAttackedEntityTime();
			}
			super.startExecuting();
		}
	}
}
