package com.windanesz.tracesofthefallen.entity.ai;

import com.windanesz.tracesofthefallen.entity.living.EntityMinecrawler;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AIMinecrawlerBite extends EntityAIBase {
    private static final double MIN_DISTANCE = 1.8D;
    private static final double MAX_DISTANCE = 4.0D;
    private static final double LUNGE_SPEED = 0.95D;
    private static final double LUNGE_LIFT = 0.10D;
    private static final int LUNGE_DRIVE_TICKS = 3;

    private final EntityMinecrawler crawler;
    private boolean bitten;
    private double lungeMotionX;
    private double lungeMotionZ;
    private boolean drivingLunge;
    private AxisAlignedBB previousBiteBounds;
    private boolean active;

    public AIMinecrawlerBite(EntityMinecrawler crawler) {
        this.crawler = crawler;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase target = this.crawler.getAttackTarget();
        if (target == null || !target.isEntityAlive() || !this.crawler.canStartBite() || !this.crawler.onGround) {
            return false;
        }
        double distSq = this.crawler.getDistanceSq(target);
        if (distSq < MIN_DISTANCE * MIN_DISTANCE || distSq > MAX_DISTANCE * MAX_DISTANCE) {
            return false;
        }
        return this.crawler.getEntitySenses().canSee(target) && this.crawler.getRNG().nextInt(6) == 0;
    }

    @Override
    public boolean shouldContinueExecuting() {
        EntityLivingBase target = this.crawler.getAttackTarget();
        return this.crawler.isBiting() && target != null && target.isEntityAlive();
    }

    @Override
    public void startExecuting() {
        this.active = true;
        this.bitten = false;
        this.drivingLunge = false;
        this.previousBiteBounds = this.crawler.getEntityBoundingBox();
        this.crawler.startBite();
        this.crawler.getNavigator().clearPath();
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = this.crawler.getAttackTarget();
        if (target == null) {
            return;
        }

        int elapsed = this.crawler.getBiteElapsedTicks();
        if (elapsed < EntityMinecrawler.BITE_LUNGE_TICK) {
            this.crawler.getNavigator().clearPath();
            this.crawler.getMoveHelper().strafe(0.0F, 0.0F);
            this.crawler.lockFacing(target);
        } else if (elapsed == EntityMinecrawler.BITE_LUNGE_TICK) {
            lunge(target);
        } else if (this.drivingLunge) {
            // Maintain a short committed burst against ground friction, without homing
            // after takeoff or continuing to drive into an obstacle or a bitten target.
            if (this.crawler.collidedHorizontally || this.bitten
                    || elapsed >= EntityMinecrawler.BITE_LUNGE_TICK + LUNGE_DRIVE_TICKS) {
                this.drivingLunge = false;
            } else {
                // The push is strongest at takeoff and eases off into the landing.
                driveLunge(1.0D - 0.10D * (elapsed - EntityMinecrawler.BITE_LUNGE_TICK));
            }
        }

    }

    public void resolveBiteAfterMovement() {
        EntityLivingBase target = this.crawler.getAttackTarget();
        if (!this.active || !this.crawler.isBiting() || target == null || !target.isEntityAlive()) {
            return;
        }
        int elapsed = this.crawler.getBiteElapsedTicks();
        if (!this.bitten && elapsed >= EntityMinecrawler.BITE_CONTACT_START_TICK
                && elapsed < EntityMinecrawler.BITE_RECOVER_TICK
                && intersectsBitePath(this.previousBiteBounds, this.crawler.getEntityBoundingBox(), target.getEntityBoundingBox())
                && this.crawler.canEntityBeSeen(target)) {
            this.bitten = this.crawler.biteEntity(target);
            if (this.bitten) {
                // Absorb contact instead of carrying the crawler through its victim.
                this.drivingLunge = false;
                this.crawler.motionX *= 0.5D;
                this.crawler.motionZ *= 0.5D;
                this.crawler.velocityChanged = true;
            }
        }
        this.previousBiteBounds = this.crawler.getEntityBoundingBox();
    }

    static boolean intersectsBitePath(AxisAlignedBB previous, AxisAlignedBB current, AxisAlignedBB target) {
        if (current.grow(0.6D, 0.3D, 0.6D).intersects(target)) {
            return true;
        }
        if (previous == null) {
            return false;
        }
        // Test the actual movement segment, not just its endpoint: a lunge can
        // cross the victim between AI updates. A diagonal bounding-box union
        // would also hit victims beside the path, so expand the target instead.
        AxisAlignedBB expanded = target.grow((current.maxX - current.minX) * 0.5D + 0.6D,
                (current.maxY - current.minY) * 0.5D + 0.3D,
                (current.maxZ - current.minZ) * 0.5D + 0.6D);
        Vec3d start = previous.getCenter();
        Vec3d end = current.getCenter();
        return expanded.contains(start) || expanded.calculateIntercept(start, end) != null;
    }

    private void lunge(EntityLivingBase target) {
        if (!this.crawler.onGround) {
            return;
        }
        double dx = target.posX - this.crawler.posX;
        double dz = target.posZ - this.crawler.posZ;
        double len = MathHelper.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4D) {
            return;
        }
        // Leave room for the bodies to meet. Nearby prey needs a short snap,
        // while distant prey gets the full push; direction is fixed at takeoff.
        double contactDistance = (this.crawler.width + target.width) * 0.5D;
        double speed = MathHelper.clamp((len - contactDistance) / LUNGE_DRIVE_TICKS, 0.25D, LUNGE_SPEED);
        this.lungeMotionX = dx / len * speed;
        this.lungeMotionZ = dz / len * speed;
        this.drivingLunge = true;
        driveLunge(1.0D);
        this.crawler.motionY = LUNGE_LIFT;
    }

    @Override
    public void resetTask() {
        this.active = false;
        this.drivingLunge = false;
        this.lungeMotionX = 0.0D;
        this.lungeMotionZ = 0.0D;
        this.previousBiteBounds = null;
    }

    private void driveLunge(double strength) {
        this.crawler.motionX = this.lungeMotionX * strength;
        this.crawler.motionZ = this.lungeMotionZ * strength;
        this.crawler.velocityChanged = true;
    }
}
