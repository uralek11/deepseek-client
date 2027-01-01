package sg.ec;

import java.util.Random;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class LegitAimRotation implements MinecraftAccess, AimRotationStrategy {
   private float targetPitch;
   private static final int ROTATION_PRIORITY = 4;
   private final Random random = new Random();
   private float targetYaw;
   private boolean flag;
   private int deviationDirection;
   private float snapshotYaw;
   private float snapshotPitch;

   private void ensureInitialized() {
      if (!this.flag) {
         this.captureRotation();
      }
   }

   private float randomRange(float var1, float var2) {
      return var1 + this.random.nextFloat() * (var2 - var1);
   }

   private Vec3 onAttack(LivingEntity var1) {
      return var1.position().add(0.0, var1.getBbHeight() / 2.0F, 0.0).subtract(mc.player.getEyePosition(1.0F)).normalize();
   }

   private boolean isTargetVisible(LivingEntity var1, float var2, float var3) {
      Vec3 var4 = mc.player.getEyePosition(1.0F);
      return VisibilityUtil.canSee(var4, var2, var3, 6.0, var1, false);
   }

   @Override
   public void onEnable(AttackAura var1) {
      this.captureRotation();
   }

   private boolean isVisibleAtYaw(LivingEntity var1, float var2) {
      Vec3 var3 = this.onAttack(var1);
      float var4 = (float)Math.toDegrees(Math.atan2(var3.z, var3.x)) - 90.0F;
      return this.isTargetVisible(var1, var4, var2);
   }

   private static float[] calculateAngles(Vec3 var0, Vec3 var1) {
      double var2 = var1.x - var0.x;
      double var4 = (var1.y - var0.y) * -1.0;
      double var6 = var1.z - var0.z;
      double var8 = Math.sqrt(var2 * var2 + var6 * var6);
      float var10 = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var6, var2)) - 90.0);
      float var11 = (float)Mth.clamp(Mth.wrapDegrees(Math.toDegrees(Math.atan2(var4, var8))), -90.0, 90.0);
      return new float[]{var10, var11};
   }

   private boolean onAimReleased(LivingEntity var1, float var2) {
      Vec3 var3 = this.onAttack(var1);
      float var4 = (float)(-Math.toDegrees(Math.atan2(var3.y, Math.hypot(var3.x, var3.z))));
      return this.isTargetVisible(var1, var2, var4);
   }

   private static Vec3 onAimReleased(Vec3 var0, AABB var1) {
      return new Vec3(Mth.clamp(var0.x, var1.minX, var1.maxX), Mth.clamp(var0.y, var1.minY, var1.maxY), Mth.clamp(var0.z, var1.minZ, var1.maxZ));
   }

   public void aimAtTarget(AttackAura var1) {
      this.captureRotation();
   }

   @Override
   public void onAimReleased(AttackAura var1) {
      this.captureRotation();
   }

   private void captureRotation() {
      if (mc.player == null) {
         this.flag = false;
      } else {
         this.targetYaw = mc.player.getYRot();
         this.targetPitch = mc.player.getXRot();
         this.flag = true;
      }
   }

   @Override
   public boolean isLegitAim() {
      return true;
   }

   @Override
   public void aimAtTarget(AttackAura var1, LivingEntity var2) {
      if (mc.player != null && mc.level != null && var2 != null) {
         this.ensureInitialized();
         var1.enablePingTiming();
         double var3 = CollisionHelper.getVectorToEntity(var2).length();
         if (var3 <= var1.getAttackRadius().get().floatValue()) {
            var1.canAttackNow();
         }

         boolean var5 = this.getAttackCooldownTracker().isCoolingDown();
         Vec3 var6 = mc.player.getEyePosition(1.0F);
         Vec3 var7 = var6.add(this.onEnable().scale(mc.player.distanceTo(var2)));
         Vec3 var8 = onAimReleased(var7, var2.getBoundingBox().inflate(-0.05F));
         float[] var9 = calculateAngles(var6, var8);
         double[] var10 = this.calculateAngles(var1.canAttackTarget(var2), var5);
         float var11 = this.random.nextBoolean() ? this.randomRange(0.3F, 0.4F) : this.randomRange(0.6F, 0.8F);
         float var12 = Mth.lerp(this.random.nextFloat(), this.randomRange(40.0F, 45.0F), 0.1F) * var11;
         float var13 = this.randomRange(0.1F, 1.0F);
         if (this.onAimReleased(var2, Mth.wrapDegrees(mc.player.getYRot()))) {
            var12 /= 2.0F;
         }

         if (this.isVisibleAtYaw(var2, this.targetPitch)) {
            var9[1] = this.targetPitch;
         }

         float var14 = Mth.clamp(1.0F - (this.getAttackCooldownTracker().getChargeProgress() + 0.25F), 0.0F, 1.0F);
         if (var5) {
            var9[0] = this.snapshotYaw;
            var9[1] = this.snapshotPitch;
         }

         var9[0] += this.randomRange(-0.4F, 0.4F);
         var9[1] += this.randomRange(-0.4F, 0.4F);
         float var15 = this.deviationDirection == 0 ? -1.0F : 1.0F;
         this.targetYaw = var9[0] + this.randomRange(30.0F, 35.0F) * var14 * var15;
         this.targetPitch = var9[1] + this.randomRange(10.0F, 12.0F) * var14 * var15;
         this.targetYaw = this.targetYaw + (float)(var10[0] * var14);
         this.targetPitch = this.targetPitch + (float)(var10[1] * var14);
         this.getRotationManager()
            .rotateWithGcd(new Angle(this.targetYaw, this.targetPitch), var12, var13, this.randomRange(30.0F, 35.0F), this.randomRange(30.0F, 35.0F), 1, 4);
      }
   }

   private void captureSnapshot() {
      if (mc.player != null) {
         this.snapshotYaw = Mth.wrapDegrees(mc.player.getYRot());
         this.snapshotPitch = mc.player.getXRot();
      }
   }

   @Override
   public void onAttack(AttackAura var1) {
      this.captureSnapshot();
      this.deviationDirection = (this.deviationDirection + 1) % 2;
   }

   private double[] calculateAngles(boolean var1, boolean var2) {
      double var3 = System.currentTimeMillis() / 1000.0;
      double var5 = 12.75 * var3 - 3.541666666666667 * Math.cos(1.2 * var3);
      double var7 = var3 * 0.3;
      double var9 = (var1 ? 0.1F : (var2 ? 12.0 : 9.0)) + Math.sin(var3 * 0.8);
      return new double[]{Math.cos(var5 - var7) * var9, Math.sin(var5 + var7) * var9 * 0.28};
   }

   private Vec3 onEnable() {
      float var1 = (float)Math.toRadians(Mth.wrapDegrees(mc.player.getYRot()));
      float var2 = (float)Math.toRadians(mc.player.getXRot());
      double var3 = -Math.cos(var2) * Math.sin(var1);
      double var5 = -Math.sin(var2);
      double var7 = Math.cos(var2) * Math.cos(var1);
      return new Vec3(var3, var5, var7);
   }
}
