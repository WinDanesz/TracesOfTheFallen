package com.windanesz.tracesofthefallen.entity.living;

import com.windanesz.tracesofthefallen.Settings;
import com.windanesz.tracesofthefallen.entity.ai.AISlugClimbHunt;
import com.windanesz.tracesofthefallen.entity.ai.AISlugIdleClimb;
import com.windanesz.tracesofthefallen.entity.ai.AISlugMeleeAttack;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Base for slugs: they crawl on walls and ceilings, drop onto a target's back, and switch to melee once hurt. */
public abstract class EntitySlug extends EntityMob {

	// UP means on the ground or falling
	private static final DataParameter<EnumFacing> CLIMB_FACING = EntityDataManager.createKey(EntitySlug.class, DataSerializers.FACING);
	private static final DataParameter<Boolean> REVEALED = EntityDataManager.createKey(EntitySlug.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Boolean> ATTACHED = EntityDataManager.createKey(EntitySlug.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Integer> ATTACHED_TARGET_ID = EntityDataManager.createKey(EntitySlug.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> ATTACK_ANIMATION_TICKS = EntityDataManager.createKey(EntitySlug.class, DataSerializers.VARINT);
	private static final int ATTACK_ANIMATION_DURATION = 14;

	// Gives up on stealth after stalling this long with nothing to climb
	private static final int GROUND_STALL_GIVE_UP_TICKS = 100;

	private EntityLivingBase attachedTarget;
	private int attachTicks;
	private boolean dropAttacking;
	private int groundStallTicks;
	private boolean restoreClimbSurface;

	protected EntitySlug(World worldIn) {
		super(worldIn);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		this.dataManager.register(CLIMB_FACING, EnumFacing.UP);
		this.dataManager.register(REVEALED, false);
		this.dataManager.register(ATTACHED, false);
		this.dataManager.register(ATTACHED_TARGET_ID, -1);
		this.dataManager.register(ATTACK_ANIMATION_TICKS, 0);
	}

	@Override
	protected void initEntityAI() {
		this.tasks.addTask(0, new EntityAISwimming(this));
		this.tasks.addTask(1, new AISlugMeleeAttack(this));
		this.tasks.addTask(2, new AISlugClimbHunt(this, Settings.mobSettings.slugClimbSpeed));
		this.tasks.addTask(3, new AISlugIdleClimb(this, Settings.mobSettings.slugClimbSpeed));
		this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
		this.tasks.addTask(7, new EntityAILookIdle(this));

		this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
		this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(24.0D);
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(this.getMeleeSpeed());
	}

	protected abstract double getMeleeSpeed();

	@Override
	public void writeEntityToNBT(NBTTagCompound compound) {
		super.writeEntityToNBT(compound);
		compound.setInteger("SlugClimbFacing", this.getClimbFacing().getIndex());
		compound.setBoolean("SlugRevealed", this.isRevealed());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound compound) {
		super.readEntityFromNBT(compound);
		this.setRevealed(compound.getBoolean("SlugRevealed"));
		int index = compound.hasKey("SlugClimbFacing", 99) ? compound.getInteger("SlugClimbFacing") : EnumFacing.UP.getIndex();
		EnumFacing facing = index >= 0 && index < EnumFacing.values().length ? EnumFacing.byIndex(index) : EnumFacing.UP;
		if (this.isRevealed()) {
			facing = EnumFacing.UP;
		}
		// Restore synchronized orientation without snapping or querying chunks during entity loading.
		this.dataManager.set(CLIMB_FACING, facing);
		this.restoreClimbSurface = facing != EnumFacing.UP || (!compound.hasKey("SlugClimbFacing", 99)
				&& compound.getBoolean("NoGravity") && !this.isRevealed());
		this.setNoGravity(this.restoreClimbSurface);
		this.attachedTarget = null;
		this.dataManager.set(ATTACHED, false);
		this.dataManager.set(ATTACHED_TARGET_ID, -1);
		this.noClip = false;
		this.dropAttacking = false;
	}

	// === Synced state accessors ===

	public EnumFacing getClimbFacing() {
		return this.dataManager.get(CLIMB_FACING);
	}

	public boolean isClimbing() {
		return this.getClimbFacing() != EnumFacing.UP;
	}

	public void setClimbFacing(EnumFacing facing) {
		if (this.getClimbFacing() != facing) {
			this.dataManager.set(CLIMB_FACING, facing);
			if (facing != EnumFacing.UP) {
				this.snapToSurface(facing);
			}
		}
	}

	// Not setPosition, that fires Forge's chunk hook which isn't meant for every tick
	private void snapToSurface(EnumFacing facing) {
		BlockPos center = this.getCenterPos();
		double halfWidth = this.width * 0.5D;
		double x = this.posX, y = this.posY, z = this.posZ;
		switch (facing) {
			case EAST:
				x = center.getX() + halfWidth;
				break;
			case WEST:
				x = center.getX() + 1.0D - halfWidth;
				break;
			case SOUTH:
				z = center.getZ() + halfWidth;
				break;
			case NORTH:
				z = center.getZ() + 1.0D - halfWidth;
				break;
			case DOWN:
				y = center.getY() + 1.0D - this.height;
				break;
			default:
				return;
		}
		this.posX = x;
		this.posY = y;
		this.posZ = z;
		this.setEntityBoundingBox(new AxisAlignedBB(x - halfWidth, y, z - halfWidth, x + halfWidth, y + this.height, z + halfWidth));
	}

	public boolean isRevealed() {
		return this.dataManager.get(REVEALED);
	}

	public void setRevealed(boolean revealed) {
		this.dataManager.set(REVEALED, revealed);
	}

	public boolean isAttached() {
		return this.dataManager.get(ATTACHED);
	}

	// Works on both sides so rendering follows the victim without lag
	public EntityLivingBase getAttachedTarget() {
		if (!this.isAttached()) {
			return null;
		}
		if (!this.world.isRemote) {
			return this.attachedTarget;
		}
		Entity target = this.world.getEntityByID(this.dataManager.get(ATTACHED_TARGET_ID));
		return target instanceof EntityLivingBase ? (EntityLivingBase) target : null;
	}

	// Movement AI must stand down while this is true
	public boolean isAttachedActive() {
		return this.attachedTarget != null && this.attachedTarget.isEntityAlive() && this.dataManager.get(ATTACHED);
	}

	// Timer is synced so clients see the same wind-up
	public void startAttackAnimation() {
		this.dataManager.set(ATTACK_ANIMATION_TICKS, ATTACK_ANIMATION_DURATION);
	}

	public float getAttackAnimationProgress(float partialTicks) {
		int ticks = this.dataManager.get(ATTACK_ANIMATION_TICKS);
		if (ticks <= 0) {
			return 0.0F;
		}
		float elapsed = ATTACK_ANIMATION_DURATION - (ticks - partialTicks);
		return MathHelper.clamp(elapsed / ATTACK_ANIMATION_DURATION, 0.0F, 1.0F);
	}

	// === Climbing helpers used by AISlugClimbHunt ===

	public static boolean isClimbableSurface(World world, BlockPos pos) {
		IBlockState state = world.getBlockState(pos);
		return !state.getBlock().isAir(state, world, pos) && state.getMaterial().isSolid();
	}

	public boolean isSurfaceStillSolid(EnumFacing facing) {
		BlockPos against = this.getCenterPos().offset(facing.getOpposite());
		return isClimbableSurface(this.world, against);
	}

	public BlockPos getCenterPos() {
		return new BlockPos(this.posX, this.posY + this.height * 0.5D, this.posZ);
	}

	// Tries the current face, then the perpendicular ones. Null means the slug should fall
	public EnumFacing findSupportingFace(EnumFacing current) {
		if (this.isSurfaceStillSolid(current)) {
			return current;
		}
		BlockPos center = this.getCenterPos();
		for (EnumFacing candidate : EnumFacing.values()) {
			if (candidate == current || candidate == current.getOpposite()) {
				continue;
			}
			if (isClimbableSurface(this.world, center.offset(candidate.getOpposite()))) {
				return candidate;
			}
		}
		return null;
	}

	private static final EnumFacing[] HORIZONTALS = {EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST};

	public EnumFacing findAdjacentWall() {
		BlockPos center = this.getCenterPos();
		for (EnumFacing dir : HORIZONTALS) {
			if (isClimbableSurface(this.world, center.offset(dir))) {
				return dir.getOpposite();
			}
		}
		return null;
	}

	public boolean hasClimbableCeilingAbove() {
		return isClimbableSurface(this.world, this.getCenterPos().up());
	}

	// Returns the open spot below the ceiling, or null
	public static BlockPos findCeilingPerch(World world, BlockPos base, int minHeight, int maxHeight) {
		for (int dy = minHeight; dy <= maxHeight; dy++) {
			BlockPos above = base.up(dy);
			if (isClimbableSurface(world, above)) {
				BlockPos perchPos = above.down();
				return !isClimbableSurface(world, perchPos) ? perchPos : null;
			}
		}
		return null;
	}

	public static BlockPos findNearbyWallPerch(World world, BlockPos base, int minRadius, int maxRadius) {
		for (int r = minRadius; r <= maxRadius; r++) {
			for (EnumFacing dir : HORIZONTALS) {
				for (int dy = 0; dy <= 2; dy++) {
					BlockPos wallPos = base.up(dy).offset(dir, r);
					if (isClimbableSurface(world, wallPos)) {
						BlockPos perchPos = wallPos.offset(dir.getOpposite());
						if (!isClimbableSurface(world, perchPos)) {
							return perchPos;
						}
					}
				}
			}
		}
		return null;
	}

	// Holds position when goal is null
	public void tickClimbMovement(EnumFacing facing, BlockPos goal, double speed) {
		this.setNoGravity(true);
		this.fallDistance = 0.0F;

		// Re-assert flush contact every tick rather than trusting collision to maintain it on its own: moving
		// along a wall means the tiny constant adhesion into it is deliberately clipped to ~0 by collision
		// every single tick, which is exactly the condition vanilla's step-up assist (Entity#move) treats as
		// "maybe I should climb over this" - it can't tell a full wall we're pressing into on purpose apart
		// from a genuine half-block step, and nudges the entity's position while trying to find out. Snapping
		// back to the correct flush position afterwards sidesteps that entirely instead of fighting it.
		this.snapToSurface(facing);

		double nx = facing.getXOffset();
		double ny = facing.getYOffset();
		double nz = facing.getZOffset();

		double mx = 0.0D, my = 0.0D, mz = 0.0D;
		if (goal != null) {
			double dx = (goal.getX() + 0.5D) - this.posX;
			double dy = (goal.getY() + 0.5D) - this.posY;
			double dz = (goal.getZ() + 0.5D) - this.posZ;
			// project the desired direction onto the plane perpendicular to the surface normal
			double dot = dx * nx + dy * ny + dz * nz;
			dx -= dot * nx;
			dy -= dot * ny;
			dz -= dot * nz;
			double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
			if (len > 0.05D) {
				mx = dx / len * speed;
				my = dy / len * speed;
				mz = dz / len * speed;
				this.updateYawForMovement(mx, my, mz, facing);
			}
		}

		// gentle constant adhesion into the surface, mainly to resist getting shoved off by incidental pushes
		// (e.g. other entities bumping into it) between the per-tick snaps above
		mx -= nx * 0.03D;
		my -= ny * 0.03D;
		mz -= nz * 0.03D;

		this.motionX = mx;
		this.motionY = my;
		this.motionZ = mz;
	}

	@Override
	public void move(MoverType type, double x, double y, double z) {
		EnumFacing facing = this.getClimbFacing();
		if (!this.world.isRemote && this.isClimbing() && this.getAttackTarget() == null
				&& !this.isRevealed() && this.isSurfaceStillSolid(facing)) {
			// Check the whole move, including pushes, before an idle slug can cross an unsupported edge.
			// Keep adhesion along the normal but stop travel along the surface when the path has a gap.
			int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z))) / 0.25D));
			for (int step = 1; step <= steps; step++) {
				double fraction = (double) step / steps;
				BlockPos center = new BlockPos(this.posX + x * fraction,
						this.posY + this.height * 0.5D + y * fraction, this.posZ + z * fraction);
				if (!isClimbableSurface(this.world, center.offset(facing.getOpposite()))) {
					if (facing.getAxis() != EnumFacing.Axis.X) this.motionX = x = 0.0D;
					if (facing.getAxis() != EnumFacing.Axis.Y) this.motionY = y = 0.0D;
					if (facing.getAxis() != EnumFacing.Axis.Z) this.motionZ = z = 0.0D;
					break;
				}
			}
		}
		super.move(type, x, y, z);
	}

	private static final float MAX_CLIMB_TURN_PER_TICK = 12.0F;

	// Undoes the tip RenderSlug applies so the model faces the crawl direction
	// Turn is rate-limited since the heading jumps around when right above the target
	private void updateYawForMovement(double mx, double my, double mz, EnumFacing facing) {
		if (mx * mx + my * my + mz * mz > 1.0E-5D) {
			double dx, dz;
			switch (facing) {
				case DOWN:
					dx = mx;
					dz = -mz;
					break;
				case NORTH:
					dx = mx;
					dz = my;
					break;
				case SOUTH:
					dx = mx;
					dz = -my;
					break;
				case EAST:
					dx = -my;
					dz = mz;
					break;
				case WEST:
					dx = my;
					dz = mz;
					break;
				default:
					dx = mx;
					dz = mz;
					break;
			}
			float targetYaw = (float) (MathHelper.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
			float delta = MathHelper.clamp(MathHelper.wrapDegrees(targetYaw - this.rotationYaw),
					-MAX_CLIMB_TURN_PER_TICK, MAX_CLIMB_TURN_PER_TICK);
			float yaw = this.rotationYaw + delta;
			this.rotationYaw = yaw;
			this.renderYawOffset = yaw;
		}
	}

	public void releaseSurface() {
		this.setClimbFacing(EnumFacing.UP);
		this.setNoGravity(false);
	}

	public void beginDropAttack(EntityLivingBase target) {
		this.releaseSurface();
		this.dropAttacking = true;
		double dx = target.posX - this.posX;
		double dz = target.posZ - this.posZ;
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len > 1.0E-4D) {
			this.motionX = dx / len * 0.12D;
			this.motionZ = dz / len * 0.12D;
		}
		this.motionY = Math.min(this.motionY, 0.0D);
	}

	public boolean isDropAttacking() {
		return this.dropAttacking;
	}

	public void cancelDropAttack() {
		this.dropAttacking = false;
	}

	public void attachTo(EntityLivingBase target) {
		this.attachedTarget = target;
		this.attachTicks = 0;
		this.dropAttacking = false;
		this.dataManager.set(ATTACHED_TARGET_ID, target.getEntityId());
		this.dataManager.set(ATTACHED, true);
		this.setClimbFacing(EnumFacing.UP);
		this.setNoGravity(true);
		this.motionX = this.motionY = this.motionZ = 0.0D;
		this.noClip = true;
		this.getNavigator().clearPath();
		this.playSound(this.getAttachSound(), 1.0F, 0.9F + this.rand.nextFloat() * 0.2F);
	}

	public void detach() {
		this.attachedTarget = null;
		this.dataManager.set(ATTACHED, false);
		this.dataManager.set(ATTACHED_TARGET_ID, -1);
		this.noClip = false;
		this.setNoGravity(false);
		this.motionX = this.motionY = this.motionZ = 0.0D;
		this.fallDistance = 0.0F;
	}

	private void updateAttached() {
		EntityLivingBase target = this.attachedTarget;
		if (target == null || !target.isEntityAlive() || target.world != this.world || this.getDistanceSq(target) > 400.0D) {
			this.detach();
			return;
		}

		this.attachTicks++;
		this.motionX = this.motionY = this.motionZ = 0.0D;
		this.fallDistance = 0.0F;

		float yaw = target.renderYawOffset;
		float yawRad = yaw * ((float) Math.PI / 180F);
		double backOffset = target.width * 0.5D + this.width * 0.35D;
		this.setPosition(target.posX + MathHelper.sin(yawRad) * backOffset,
				target.posY + target.height * 0.55D,
				target.posZ - MathHelper.cos(yawRad) * backOffset);
		this.rotationYaw = yaw;
		this.renderYawOffset = yaw;
		this.rotationYawHead = yaw;

		int interval = Math.max(1, Settings.mobSettings.slugAttachDamageInterval);
		if (this.attachTicks % interval == 0) {
			target.attackEntityFrom(DamageSource.causeMobDamage(this), (float) Settings.mobSettings.slugAttachDamageAmount);
			this.onAttachDamageTick(target);
		}

		if (this.attachTicks >= Settings.mobSettings.slugMaxAttachDuration) {
			this.detach();
			this.setRevealed(true);
		}
	}

	protected void onAttachDamageTick(EntityLivingBase target) {
	}

	protected net.minecraft.util.SoundEvent getAttachSound() {
		return net.minecraft.init.SoundEvents.ENTITY_SLIME_ATTACK;
	}

	@Override
	protected boolean isMovementBlocked() {
		return this.isAttachedActive() || super.isMovementBlocked();
	}

	@Override
	public void fall(float distance, float damageMultiplier) {
		if (this.dropAttacking) {
			this.fallDistance = 0.0F;
			return;
		}
		super.fall(distance, damageMultiplier);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		boolean wasAttached = this.isAttachedActive();
		boolean hurt = super.attackEntityFrom(source, amount);
		if (hurt && !this.world.isRemote && !this.isRevealed()) {
			this.setRevealed(true);
			if (wasAttached) {
				this.detach();
			}
			if (this.isClimbing()) {
				this.releaseSurface();
			}
		}
		return hurt;
	}

	@Override
	public void onLivingUpdate() {
		if (!this.world.isRemote && this.restoreClimbSurface) {
			this.restoreClimbSurface = false;
			// Older saves have NoGravity but no facing. Recover their ceiling/wall once the world is ready.
			EnumFacing support = this.findSupportingFace(this.isClimbing() ? this.getClimbFacing() : EnumFacing.DOWN);
			if (support != null && support != EnumFacing.UP) {
				this.setClimbFacing(support);
				this.setNoGravity(true);
			} else {
				this.releaseSurface();
			}
		}
		super.onLivingUpdate();
		if (!this.world.isRemote) {
			int attackTicks = this.dataManager.get(ATTACK_ANIMATION_TICKS);
			if (attackTicks > 0) {
				this.dataManager.set(ATTACK_ANIMATION_TICKS, attackTicks - 1);
			}
			if (this.isAttachedActive()) {
				this.updateAttached();
			} else if (this.dropAttacking && this.onGround) {
				this.cancelDropAttack();
			}

			// Watchdog against sitting idle with a target but no climbable surface in reach: this is tracked
			// here (driven by real per-tick state) rather than inside the hunting AI task itself, so a brief
			// target-acquisition hiccup restarting that task can't silently reset the countdown forever.
			if (!this.isRevealed() && !this.isAttachedActive() && !this.isClimbing() && !this.dropAttacking
					&& this.getAttackTarget() != null) {
				if (++this.groundStallTicks > GROUND_STALL_GIVE_UP_TICKS) {
					this.setRevealed(true);
				}
			} else {
				this.groundStallTicks = 0;
			}
		}
	}

	@Override
	public boolean attackEntityAsMob(Entity entityIn) {
		this.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
		return super.attackEntityAsMob(entityIn);
	}
}
