package com.windanesz.tracesofthefallen.client.model;

import com.windanesz.tracesofthefallen.entity.living.EntityMinecrawler;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.MathHelper;

/**
 * Made with Blockbench 5.1.4 by Foreck
 */
public class ModelMinecrawler extends ModelBase {
    private final ModelRenderer abdomen;
    private final ModelRenderer leg_right_1;
    private final ModelRenderer leg_left_1;
    private final ModelRenderer leg_right_2;
    private final ModelRenderer leg_left_2;
    private final ModelRenderer torax;
    private final ModelRenderer arm_left;
    private final ModelRenderer arm_right;
    private final ModelRenderer head;
    private final ModelRenderer madible_left;
    private final ModelRenderer madible_right;
    private final ModelRenderer knee_right_1;
    private final ModelRenderer knee_left_1;
    private final ModelRenderer knee_right_2;
    private final ModelRenderer knee_left_2;
    private final ModelRenderer knee_arm_left;
    private final ModelRenderer knee_arm_right;

    private static final float SWING_FRACTION = 0.45F;
    private static final float ARM_SWEEP = 0.40F;
    private static final float MID_SWEEP = 0.44F;
    private static final float REAR_SWEEP = 0.32F;
    private static final float LEG_LIFT = 0.45F;
    private static final float KNEE_FOLD = 0.75F;
    private static final float KNEE_REST = 0.7854F;
    private static final float ATTACK_RAISE_END = 8.0F;
    private static final float ATTACK_COIL_END = 10.0F;
    private static final float ATTACK_SLASH_END = 12.5F;
    private static final float ATTACK_RECOVER_START = 17.0F;
    private static final float SLASH_DEPTH = 0.7F;
    private static final float SLASH_LEAN = 0.4F;
    private static final float BITE_COIL_END = EntityMinecrawler.BITE_LUNGE_TICK - 3.0F;
    private static final float BITE_LUNGE_START = EntityMinecrawler.BITE_LUNGE_TICK;
    private static final float BITE_LUNGE_END = EntityMinecrawler.BITE_HIT_TICK;
    private static final float BITE_SNAP_START = EntityMinecrawler.BITE_CONTACT_START_TICK;
    private static final float BITE_SNAP_END = EntityMinecrawler.BITE_HIT_TICK;
    private static final float BITE_RECOVER_START = EntityMinecrawler.BITE_RECOVER_TICK;

    public ModelMinecrawler() {
        textureWidth = 128;
        textureHeight = 64;

        abdomen = new ModelRenderer(this);
        abdomen.setRotationPoint(0.0F, 16.0F, 15.0F);
        abdomen.cubeList.add(new ModelBox(abdomen, 0, 42, -6.0F, -10.0F, -16.0F, 12, 5, 17, 0.0F, false));
        abdomen.cubeList.add(new ModelBox(abdomen, 58, 40, -5.0F, -9.0F, -15.0F, 10, 9, 15, 0.0F, false));

        leg_right_1 = new ModelRenderer(this);
        leg_right_1.setRotationPoint(-6.0F, -3.0F, -13.3F);
        abdomen.addChild(leg_right_1);
        setRotationAngle(leg_right_1, 0.0F, -0.3927F, -0.3927F);
        leg_right_1.cubeList.add(new ModelBox(leg_right_1, 38, 36, -10.0F, -1.0F, -1.6F, 12, 3, 3, 0.0F, true));

        ModelRenderer cube_r1 = knee_right_1 = new ModelRenderer(this);
        cube_r1.setRotationPoint(-10.7071F, 1.1213F, 7.9F);
        leg_right_1.addChild(cube_r1);
        setRotationAngle(cube_r1, 0.0F, 0.0F, 0.7854F);
        cube_r1.cubeList.add(new ModelBox(cube_r1, 58, 42, -1.0F, -2.0F, -9.0F, 2, 8, 2, 0.0F, true));

        leg_left_1 = new ModelRenderer(this);
        leg_left_1.setRotationPoint(6.0F, -3.0F, -13.3F);
        abdomen.addChild(leg_left_1);
        setRotationAngle(leg_left_1, 0.0F, 0.3927F, 0.3927F);
        leg_left_1.cubeList.add(new ModelBox(leg_left_1, 38, 36, -2.0F, -1.0F, -1.6F, 12, 3, 3, 0.0F, false));

        ModelRenderer cube_r2 = knee_left_1 = new ModelRenderer(this);
        cube_r2.setRotationPoint(10.7071F, 1.1213F, 7.9F);
        leg_left_1.addChild(cube_r2);
        setRotationAngle(cube_r2, 0.0F, 0.0F, -0.7854F);
        cube_r2.cubeList.add(new ModelBox(cube_r2, 58, 42, -1.0F, -2.0F, -9.0F, 2, 8, 2, 0.0F, false));

        leg_right_2 = new ModelRenderer(this);
        leg_right_2.setRotationPoint(-6.0F, -3.0F, -2.6F);
        abdomen.addChild(leg_right_2);
        setRotationAngle(leg_right_2, 0.0F, 0.3927F, -0.3927F);
        leg_right_2.cubeList.add(new ModelBox(leg_right_2, 38, 36, -10.0F, -1.0F, -1.5F, 12, 3, 3, 0.0F, true));

        ModelRenderer cube_r3 = knee_right_2 = new ModelRenderer(this);
        cube_r3.setRotationPoint(-10.7071F, 1.1213F, 8.0F);
        leg_right_2.addChild(cube_r3);
        setRotationAngle(cube_r3, 0.0F, 0.0F, 0.7854F);
        cube_r3.cubeList.add(new ModelBox(cube_r3, 58, 42, -1.0F, -2.0F, -9.0F, 2, 8, 2, 0.0F, true));

        leg_left_2 = new ModelRenderer(this);
        leg_left_2.setRotationPoint(6.0F, -3.0F, -2.6F);
        abdomen.addChild(leg_left_2);
        setRotationAngle(leg_left_2, 0.0F, -0.3927F, 0.3927F);
        leg_left_2.cubeList.add(new ModelBox(leg_left_2, 38, 36, -2.0F, -1.0F, -1.5F, 12, 3, 3, 0.0F, false));

        ModelRenderer cube_r4 = knee_left_2 = new ModelRenderer(this);
        cube_r4.setRotationPoint(10.7071F, 1.1213F, 8.0F);
        leg_left_2.addChild(cube_r4);
        setRotationAngle(cube_r4, 0.0F, 0.0F, -0.7854F);
        cube_r4.cubeList.add(new ModelBox(cube_r4, 58, 42, -1.0F, -2.0F, -9.0F, 2, 8, 2, 0.0F, false));

        torax = new ModelRenderer(this);
        torax.setRotationPoint(0.0F, -2.0F, -15.0F);
        abdomen.addChild(torax);
        setRotationAngle(torax, -0.5236F, 0.0F, 0.0F);
        torax.cubeList.add(new ModelBox(torax, 0, 22, -4.0F, -7.0892F, -10.105F, 8, 8, 11, -0.5F, false));

        arm_left = new ModelRenderer(this);
        arm_left.setRotationPoint(2.6106F, -0.711F, -6.5118F);
        torax.addChild(arm_left);
        setRotationAngle(arm_left, -0.5002F, 0.8584F, -0.2327F);
        arm_left.cubeList.add(new ModelBox(arm_left, 38, 36, 0.2894F, -2.1534F, -1.4333F, 12, 3, 3, 0.0F, false));

        ModelRenderer cube_r5 = knee_arm_left = new ModelRenderer(this);
        cube_r5.setRotationPoint(7.8646F, -5.2193F, 2.4463F);
        arm_left.addChild(cube_r5);
        setRotationAngle(cube_r5, 0.0F, 0.0F, -0.7854F);
        cube_r5.cubeList.add(new ModelBox(cube_r5, 67, 43, -1.0391F, 13.2967F, -2.4796F, 2, 3, 0, 0.001F, false));
        cube_r5.cubeList.add(new ModelBox(cube_r5, 58, 42, -1.0391F, 5.2967F, -3.4796F, 2, 8, 2, 0.0F, false));

        arm_right = new ModelRenderer(this);
        arm_right.setRotationPoint(-2.6106F, -0.711F, -6.5118F);
        torax.addChild(arm_right);
        setRotationAngle(arm_right, -0.5002F, -0.8584F, 0.2327F);
        arm_right.cubeList.add(new ModelBox(arm_right, 38, 36, -12.2894F, -2.1534F, -1.4333F, 12, 3, 3, 0.0F, true));

        ModelRenderer cube_r6 = knee_arm_right = new ModelRenderer(this);
        cube_r6.setRotationPoint(-7.8646F, -5.2193F, 2.4463F);
        arm_right.addChild(cube_r6);
        setRotationAngle(cube_r6, 0.0F, 0.0F, 0.7854F);
        cube_r6.cubeList.add(new ModelBox(cube_r6, 67, 43, -0.9609F, 13.2967F, -2.4796F, 2, 3, 0, 0.001F, true));
        cube_r6.cubeList.add(new ModelBox(cube_r6, 58, 42, -0.9609F, 5.2967F, -3.4796F, 2, 8, 2, 0.0F, true));

        head = new ModelRenderer(this);
        head.setRotationPoint(0.0F, -4.4751F, -9.4023F);
        torax.addChild(head);
        setRotationAngle(head, -0.6109F, 0.0F, 0.0F);


        ModelRenderer cube_r7 = new ModelRenderer(this);
        cube_r7.setRotationPoint(0.0F, 0.1819F, 1.6206F);
        head.addChild(cube_r7);
        setRotationAngle(cube_r7, -0.1309F, 0.0F, 0.0F);
        cube_r7.cubeList.add(new ModelBox(cube_r7, 46, 13, -2.0F, 1.7274F, -4.0706F, 4, 4, 3, 0.0F, false));

        ModelRenderer cube_r8 = new ModelRenderer(this);
        cube_r8.setRotationPoint(0.0F, -11.0994F, 3.5172F);
        head.addChild(cube_r8);
        setRotationAngle(cube_r8, 0.2618F, 0.0F, 0.0F);
        cube_r8.cubeList.add(new ModelBox(cube_r8, 67, 11, -2.0F, 0.3468F, -10.8701F, 4, 5, 5, 0.0F, false));

        ModelRenderer cube_r9 = new ModelRenderer(this);
        cube_r9.setRotationPoint(0.0F, -6.7181F, 2.6206F);
        head.addChild(cube_r9);
        setRotationAngle(cube_r9, 0.2618F, 0.0F, 0.0F);
        cube_r9.cubeList.add(new ModelBox(cube_r9, 13, 6, -4.0F, 1.3468F, -8.8701F, 8, 8, 5, 0.0F, false));

        madible_left = new ModelRenderer(this);
        madible_left.setRotationPoint(2.5936F, -1.0929F, -1.4409F);
        head.addChild(madible_left);
        setRotationAngle(madible_left, 0.0F, 0.0F, -0.3927F);
        madible_left.cubeList.add(new ModelBox(madible_left, 0, 0, -1.4483F, 0.5586F, -1.0F, 3, 7, 2, 0.0F, false));
        madible_left.cubeList.add(new ModelBox(madible_left, 11, 0, -2.4483F, 7.5586F, -1.0F, 3, 2, 2, 0.0F, false));

        madible_right = new ModelRenderer(this);
        madible_right.setRotationPoint(-2.5936F, -1.0929F, -1.4409F);
        head.addChild(madible_right);
        setRotationAngle(madible_right, 0.0F, 0.0F, 0.3927F);
        madible_right.cubeList.add(new ModelBox(madible_right, 0, 0, -1.5517F, 0.5586F, -1.0F, 3, 7, 2, 0.0F, true));
        madible_right.cubeList.add(new ModelBox(madible_right, 11, 0, -0.5517F, 7.5586F, -1.0F, 3, 2, 2, 0.0F, true));
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        abdomen.render(f5);
    }

    public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float legSwingAmount = Math.min(1.0F, limbSwingAmount) * 0.95F;
        final float gaitFrequency = 1.05F;

        resetAnimatedPose();

        float phase = limbSwing * gaitFrequency;

        // Attack/taunt poses own the arms, so fade the arm gait out while they play.
        float attack = this.swingProgress;
        float tauntRaise = 0.0F;
        boolean slashRight = false;
        if (entityIn instanceof EntityMinecrawler) {
            EntityMinecrawler crawler = (EntityMinecrawler) entityIn;
            float partialTicks = ageInTicks - entityIn.ticksExisted;
            attack = crawler.getAttackAnimationProgress(partialTicks);
            tauntRaise = crawler.getTauntRaiseAmount(partialTicks);
            slashRight = crawler.isSlashingWithRightArm();
        }

        // Attack timeline (ticks): raise -> brief coil -> one arm slashes -> hold -> recover into the gait.
        // Damage lands at EntityMinecrawler.ATTACK_HIT_TICK, at the end of the slash.
        float attackTicks = attack * EntityMinecrawler.ATTACK_ANIMATION_DURATION;
        float attackWeight = 0.0F;
        float raise = 0.0F;
        float slash = 0.0F;
        float slashPose = 0.0F;
        if (attack > 0.0F) {
            float raiseT = MathHelper.clamp(attackTicks / ATTACK_RAISE_END, 0.0F, 1.0F);
            float slashT = MathHelper.clamp((attackTicks - ATTACK_COIL_END) / (ATTACK_SLASH_END - ATTACK_COIL_END), 0.0F, 1.0F);
            float recoverT = MathHelper.clamp((attackTicks - ATTACK_RECOVER_START)
                    / (EntityMinecrawler.ATTACK_ANIMATION_DURATION - ATTACK_RECOVER_START), 0.0F, 1.0F);
            float fade = 1.0F - recoverT * recoverT * (3.0F - 2.0F * recoverT);
            raise = MathHelper.sin(raiseT * ((float) Math.PI * 0.5F));
            slashPose = slashT * slashT * (3.0F - 2.0F * slashT);
            attackWeight = raise * fade;
            raise = attackWeight;
            slash = slashPose * fade;
        }

        // Bite timeline: crouch and draw back with jaws spread -> thrust forward and snap shut -> recover.
        // The server lunges at EntityMinecrawler.BITE_LUNGE_TICK and bites at BITE_HIT_TICK.
        float bite = entityIn instanceof EntityMinecrawler
                ? ((EntityMinecrawler) entityIn).getBiteAnimationProgress(ageInTicks - entityIn.ticksExisted) : 0.0F;
        float biteTicks = bite * EntityMinecrawler.BITE_ANIMATION_DURATION;
        float biteWeight = 0.0F;
        float biteBack = 0.0F;
        float biteLunge = 0.0F;
        float biteJaw = 0.0F;
        float biteClamp = 0.0F;
        float bitePush = 0.0F;
        float biteLanding = 0.0F;
        if (bite > 0.0F) {
            float rearT = MathHelper.clamp(biteTicks / BITE_COIL_END, 0.0F, 1.0F);
            float lungeT = MathHelper.clamp((biteTicks - BITE_LUNGE_START) / (BITE_LUNGE_END - BITE_LUNGE_START), 0.0F, 1.0F);
            float snapT = MathHelper.clamp((biteTicks - BITE_SNAP_START) / (BITE_SNAP_END - BITE_SNAP_START), 0.0F, 1.0F);
            float recoverT = MathHelper.clamp((biteTicks - BITE_RECOVER_START)
                    / (EntityMinecrawler.BITE_ANIMATION_DURATION - BITE_RECOVER_START), 0.0F, 1.0F);
            float fade = 1.0F - recoverT * recoverT * (3.0F - 2.0F * recoverT);
            float rear = rearT * rearT * (3.0F - 2.0F * rearT);
            biteLunge = lungeT * lungeT * (3.0F - 2.0F * lungeT);
            biteWeight = rear * fade;
            biteBack = biteWeight * (1.0F - biteLunge);
            float landT = MathHelper.clamp((biteTicks - BITE_LUNGE_END) / 4.0F, 0.0F, 1.0F);
            // Rear legs extend first; the chest and jaws follow through a tick later.
            float pushT = MathHelper.clamp(biteTicks - BITE_LUNGE_START, 0.0F, 1.0F);
            bitePush = pushT * pushT * (3.0F - 2.0F * pushT)
                    * (1.0F - landT * landT * (3.0F - 2.0F * landT));
            if (entityIn.onGround) {
                biteLanding = MathHelper.sin(landT * (float) Math.PI);
            }
            biteLunge *= fade;
            float snap = snapT * snapT * (3.0F - 2.0F * snapT);
            biteJaw = biteWeight * (1.0F - snap);
            biteClamp = snap * fade;
            legSwingAmount *= 1.0F - biteWeight;
        }
        float armGait = legSwingAmount * (1.0F - tauntRaise) * (1.0F - attackWeight);

        // Tripod gait: front-left/right-mid/rear-left (A) alternate with front-right/left-mid/rear-right (B).
        float cycleA = phase / ((float) Math.PI * 2.0F);
        cycleA -= MathHelper.floor(cycleA);
        float cycleB = (cycleA + 0.5F) % 1.0F;

        poseLeg(arm_left, knee_arm_left, -1.0F, cycleA, ARM_SWEEP, legSwingAmount, armGait);
        poseLeg(leg_right_1, knee_right_1, 1.0F, cycleA, MID_SWEEP, legSwingAmount, legSwingAmount);
        poseLeg(leg_left_2, knee_left_2, -1.0F, cycleA, REAR_SWEEP, legSwingAmount, legSwingAmount);

        poseLeg(arm_right, knee_arm_right, 1.0F, cycleB, ARM_SWEEP, legSwingAmount, armGait);
        poseLeg(leg_left_1, knee_left_1, -1.0F, cycleB, MID_SWEEP, legSwingAmount, legSwingAmount);
        poseLeg(leg_right_2, knee_right_2, 1.0F, cycleB, REAR_SWEEP, legSwingAmount, legSwingAmount);

        // Subtle body bob for smoother movement.
        abdomen.rotationPointY = 16.0F + MathHelper.cos(phase * 2.0F) * legSwingAmount * 0.45F;
        torax.rotateAngleY += MathHelper.sin(phase) * legSwingAmount * 0.08F;

        float mandibleOpen = getRandomMandibleOpen(entityIn, ageInTicks) * (1.0F - biteWeight) + 2.4F * biteJaw;
        madible_left.rotateAngleZ -= 0.34F * mandibleOpen;
        madible_right.rotateAngleZ += 0.34F * mandibleOpen;
        madible_left.rotateAngleZ += 0.25F * biteClamp;
        madible_right.rotateAngleZ -= 0.25F * biteClamp;

        float idleHeadTurn = getRandomHeadTurn(entityIn, ageInTicks);
        float idleHeadShake = getRandomHeadShake(entityIn, ageInTicks);
        head.rotateAngleY += (idleHeadTurn + idleHeadShake) * (1.0F - biteWeight);
        head.rotateAngleZ += idleHeadShake * 0.28F * (1.0F - biteWeight);

        if (entityIn instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) entityIn;
            if (living.hurtTime > 0) {
                float hurt = MathHelper.clamp(living.hurtTime / 10.0F, 0.0F, 1.0F);
                float hurtShake = MathHelper.sin((ageInTicks + entityIn.ticksExisted) * 2.8F) * 0.42F * hurt;
                head.rotateAngleY += hurtShake;
                head.rotateAngleZ += hurtShake * 0.45F;
            }
        }

        if (tauntRaise > 0.0F) {
            float leftRaiseX = -0.5002F, leftRaiseY = 0.8584F, leftRaiseZ = -0.2327F;
            float rightRaiseX = leftRaiseX, rightRaiseY = -leftRaiseY, rightRaiseZ = -leftRaiseZ;

            arm_left.rotateAngleX = lerp(arm_left.rotateAngleX, leftRaiseX, tauntRaise);
            arm_left.rotateAngleY = lerp(arm_left.rotateAngleY, leftRaiseY, tauntRaise);
            arm_left.rotateAngleZ = lerp(arm_left.rotateAngleZ, leftRaiseZ, tauntRaise);

            arm_right.rotateAngleX = lerp(arm_right.rotateAngleX, rightRaiseX, tauntRaise);
            arm_right.rotateAngleY = lerp(arm_right.rotateAngleY, rightRaiseY, tauntRaise);
            arm_right.rotateAngleZ = lerp(arm_right.rotateAngleZ, rightRaiseZ, tauntRaise);

            torax.rotateAngleX += -0.15F * tauntRaise;
        }

        if (attack > 0.0F) {
            // Target poses from user-provided Blockbench angles (converted with this model's sign convention):
            // Raise (left):  28.6593, -49.1827, -13.3327 -> code: -0.5002, 0.8584, -0.2327
            // Slash (left): -41.0037, -40.5333,  73.2256 -> code:  0.7157, 0.7074,  1.2780
            float leftRaiseX = -0.5002F, leftRaiseY = 0.8584F, leftRaiseZ = -0.2327F;
            float leftSlashX = 0.7157F, leftSlashY = 0.7074F, leftSlashZ = 1.2780F;

            float rightRaiseX = leftRaiseX, rightRaiseY = -leftRaiseY, rightRaiseZ = -leftRaiseZ;
            float rightSlashX = leftSlashX, rightSlashY = -leftSlashY, rightSlashZ = -leftSlashZ;

            // Both arms rise together, only one follows through; the other draws back slightly.
            float leftSlash = slashRight ? 0.0F : slashPose * SLASH_DEPTH;
            float rightSlash = slashRight ? slashPose * SLASH_DEPTH : 0.0F;
            float leftDrawBack = slashRight ? 0.15F * slashPose : 0.0F;
            float rightDrawBack = slashRight ? 0.0F : 0.15F * slashPose;

            arm_left.rotateAngleX = lerp(arm_left.rotateAngleX, lerp(leftRaiseX, leftSlashX, leftSlash) - leftDrawBack, attackWeight);
            arm_left.rotateAngleY = lerp(arm_left.rotateAngleY, lerp(leftRaiseY, leftSlashY, leftSlash), attackWeight);
            arm_left.rotateAngleZ = lerp(arm_left.rotateAngleZ, lerp(leftRaiseZ, leftSlashZ, leftSlash), attackWeight);

            arm_right.rotateAngleX = lerp(arm_right.rotateAngleX, lerp(rightRaiseX, rightSlashX, rightSlash) - rightDrawBack, attackWeight);
            arm_right.rotateAngleY = lerp(arm_right.rotateAngleY, lerp(rightRaiseY, rightSlashY, rightSlash), attackWeight);
            arm_right.rotateAngleZ = lerp(arm_right.rotateAngleZ, lerp(rightRaiseZ, rightSlashZ, rightSlash), attackWeight);

            torax.rotateAngleX += -0.25F * raise + SLASH_LEAN * slash;
            torax.rotateAngleY += (slashRight ? -0.22F : 0.22F) * slash;
            head.rotateAngleX += 0.16F * slash;
        }

        if (biteWeight > 0.0F) {
            // Keep the forelegs low and spread as the body loads up behind the jaws.
            arm_left.rotateAngleX = lerp(arm_left.rotateAngleX, 0.6586F, biteWeight);
            arm_left.rotateAngleY = lerp(arm_left.rotateAngleY, 0.3132F, biteWeight);
            arm_left.rotateAngleZ = lerp(arm_left.rotateAngleZ, 0.9528F, biteWeight);
            arm_right.rotateAngleX = lerp(arm_right.rotateAngleX, 0.6586F, biteWeight);
            arm_right.rotateAngleY = lerp(arm_right.rotateAngleY, -0.3132F, biteWeight);
            arm_right.rotateAngleZ = lerp(arm_right.rotateAngleZ, -0.9528F, biteWeight);

            // Compress in place, then straighten the rear legs without sweeping them
            // sideways. The entity's forward burst supplies the travel.
            leg_right_2.rotateAngleZ += 0.10F * biteBack - 0.06F * bitePush;
            leg_left_2.rotateAngleZ -= 0.10F * biteBack - 0.06F * bitePush;
            knee_right_2.rotateAngleZ += 0.28F * biteBack - 0.15F * bitePush;
            knee_left_2.rotateAngleZ -= 0.28F * biteBack - 0.15F * bitePush;
            leg_right_1.rotateAngleZ += 0.08F * biteBack;
            leg_left_1.rotateAngleZ -= 0.08F * biteBack;
            knee_right_1.rotateAngleZ += 0.16F * biteBack + 0.08F * biteLanding;
            knee_left_1.rotateAngleZ -= 0.16F * biteBack + 0.08F * biteLanding;

            // Front feet brace during the load, then reach to catch the landing.
            arm_left.rotateAngleY += 0.12F * bitePush;
            arm_right.rotateAngleY -= 0.12F * bitePush;
            knee_arm_left.rotateAngleZ -= 0.16F * biteBack + 0.14F * biteLanding;
            knee_arm_right.rotateAngleZ += 0.16F * biteBack + 0.14F * biteLanding;

            abdomen.rotationPointY += 1.6F * biteBack + 0.65F * biteLanding;
            float bodyPitch = 0.05F * biteBack;
            abdomen.rotateAngleX += bodyPitch;
            // Actual entity movement carries the lunge; only a small neck extension
            // accents it. Counter pitch keeps the jaws pointing toward the target.
            torax.rotationPointZ += 0.8F * biteBack - 0.6F * biteLunge;
            float chestPitch = -0.14F * biteBack + 0.08F * biteLunge;
            torax.rotateAngleX += chestPitch;
            head.rotateAngleX -= bodyPitch + chestPitch;
        }
    }

    private void poseLeg(ModelRenderer upper, ModelRenderer knee, float side, float cycle, float sweepAmp, float sweepScale, float liftScale) {
        float stance = 1.0F - SWING_FRACTION;
        float sweep;
        float lift;
        if (cycle < stance) {
            sweep = 1.0F - 2.0F * cycle / stance;
            lift = 0.0F;
        } else {
            float s = (cycle - stance) / SWING_FRACTION;
            sweep = -1.0F + 2.0F * (s * s * (3.0F - 2.0F * s));
            lift = MathHelper.sin(s * (float) Math.PI);
        }
        upper.rotateAngleY -= side * sweep * sweepAmp * sweepScale;
        upper.rotateAngleZ += side * lift * LEG_LIFT * liftScale;
        knee.rotateAngleZ -= side * lift * KNEE_FOLD * liftScale;
    }

    private void resetAnimatedPose() {
        abdomen.rotateAngleX = 0.0F;
        abdomen.rotateAngleY = 0.0F;
        abdomen.rotateAngleZ = 0.0F;
        knee_right_1.rotateAngleZ = KNEE_REST;
        knee_right_2.rotateAngleZ = KNEE_REST;
        knee_arm_right.rotateAngleZ = KNEE_REST;
        knee_left_1.rotateAngleZ = -KNEE_REST;
        knee_left_2.rotateAngleZ = -KNEE_REST;
        knee_arm_left.rotateAngleZ = -KNEE_REST;

        abdomen.rotationPointY = 16.0F;
        abdomen.rotationPointZ = 15.0F;

        leg_right_1.rotateAngleX = 0.0F;
        leg_right_1.rotateAngleY = -0.3927F;
        leg_right_1.rotateAngleZ = -0.3927F;

        leg_left_1.rotateAngleX = 0.0F;
        leg_left_1.rotateAngleY = 0.3927F;
        leg_left_1.rotateAngleZ = 0.3927F;

        leg_right_2.rotateAngleX = 0.0F;
        leg_right_2.rotateAngleY = 0.3927F;
        leg_right_2.rotateAngleZ = -0.3927F;

        leg_left_2.rotateAngleX = 0.0F;
        leg_left_2.rotateAngleY = -0.3927F;
        leg_left_2.rotateAngleZ = 0.3927F;

        arm_left.rotateAngleX = 0.6586F;
        arm_left.rotateAngleY = 0.3132F;
        arm_left.rotateAngleZ = 0.9528F;

        arm_right.rotateAngleX = 0.6586F;
        arm_right.rotateAngleY = -0.3132F;
        arm_right.rotateAngleZ = -0.9528F;

        torax.rotateAngleX = -0.5236F;
        torax.rotationPointZ = -15.0F;
        torax.rotateAngleY = 0.0F;
        torax.rotateAngleZ = 0.0F;

        head.rotateAngleX = -0.6109F;
        head.rotateAngleY = 0.0F;
        head.rotateAngleZ = 0.0F;

        madible_left.rotateAngleZ = -0.3927F;
        madible_right.rotateAngleZ = 0.3927F;
    }

    private static float lerp(float from, float to, float alpha) {
        return from + (to - from) * MathHelper.clamp(alpha, 0.0F, 1.0F);
    }

    private static float getRandomMandibleOpen(Entity entity, float partialTicks) {
        float t = entity.ticksExisted + partialTicks;
        int id = entity.getEntityId();
        int windowLength = 18; // short bite-like open/close beats
        int window = MathHelper.floor((t + id * 7.0F) / windowLength);
        int phaseTicks = MathHelper.floor((t + id * 7.0F) % windowLength);

        // Deterministic pseudo-random gate per window: ~35% of windows animate.
        int hash = hash(window * 7349 + id * 193);
        boolean shouldOpen = (hash & 7) < 3;
        if (!shouldOpen) {
            return 0.0F;
        }

        float phase = phaseTicks / (float) windowLength;
        return MathHelper.sin(phase * (float) Math.PI);
    }

    private static float getRandomHeadTurn(Entity entity, float partialTicks) {
        float t = entity.ticksExisted + partialTicks;
        int id = entity.getEntityId();
        int windowLength = 32;
        int window = MathHelper.floor((t + id * 11.0F) / windowLength);
        int phaseTicks = MathHelper.floor((t + id * 11.0F) % windowLength);

        int hash = hash(window * 9187 + id * 241);
        boolean active = (hash & 7) < 2; // occasional side turns
        if (!active) {
            return 0.0F;
        }

        float phase = phaseTicks / (float) windowLength;
        return MathHelper.sin(phase * (float) Math.PI) * 0.18F;
    }

    private static float getRandomHeadShake(Entity entity, float partialTicks) {
        float t = entity.ticksExisted + partialTicks;
        int id = entity.getEntityId();
        int windowLength = 20;
        int window = MathHelper.floor((t + id * 5.0F) / windowLength);
        int phaseTicks = MathHelper.floor((t + id * 5.0F) % windowLength);

        int hash = hash(window * 1237 + id * 97);
        boolean active = (hash & 15) < 3; // rarer idle shake bursts
        if (!active) {
            return 0.0F;
        }

        float phase = phaseTicks / (float) windowLength;
        return MathHelper.sin(phase * (float) Math.PI * 6.0F) * 0.08F;
    }

    private static int hash(int x) {
        x ^= (x << 13);
        x ^= (x >>> 17);
        x ^= (x << 5);
        return x;
    }
}
