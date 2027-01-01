package sg.ec;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class RotationJitter implements AimRotationStrategy, MinecraftAccess {
   private long lastJitterTime;
   private float visibleYawJitter;
   private float occludedPitchJitter;
   private float occludedYawJitter;

   private Vec3 computeAimVector(LivingEntity var1) {
      Vec3 var2 = mc.player.getEyePosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
      double var3 = Mth.clamp(mc.player.getEyeY() - var1.getY(), 0.15, var1.getEyeHeight());
      Vec3 var5 = var1.position().add(0.0, var3, 0.0).subtract(var2);
      if (var5.lengthSqr() < 1.0E-6) {
         AABB var6 = var1.getBoundingBox();
         var5 = new Vec3(Mth.clamp(var2.x, var6.minX, var6.maxX), Mth.clamp(var2.y, var6.minY, var6.maxY), Mth.clamp(var2.z, var6.minZ, var6.maxZ))
            .subtract(var2);
      }

      return var5;
   }

   @Override
   public void aimAtTarget(AttackAura var1, LivingEntity var2) {
      if (mc.player == null || mc.level == null || var2 == null) {
         this.resetJitter();
      } else if (var1.shouldMinePath(var2)) {
         this.computeAimVector(var1, var2);
      } else {
         Angle var3 = Angle.fromVector(this.computeAimVector(var2));
         this.updateJitter();
         boolean var4 = !VisibilityUtil.hasLineOfSight(var2) && !mc.player.isFallFlying();
         float var5 = var3.getYaw() + (var4 ? this.visibleYawJitter : this.occludedYawJitter);
         float var6 = var3.getPitch() + (var4 ? 0.0F : this.occludedPitchJitter);
         float var7 = randomBetween(155.0F, 180.0F);
         Angle var8 = new Angle(mc.player);
         float var9 = Math.abs(Mth.wrapDegrees(var5 - var8.getYaw()));
         float var10 = Math.abs(var6 - var8.getPitch());
         float var11 = var9 + var10;
         float var12 = var11 == 0.0F ? 0.0F : var9 / var11 * var7;
         float var13 = var11 == 0.0F ? 0.0F : var10 / var11 * var7;
         var1.getRotationManager().rotateTo(new Angle(var5, var6), var12, var13, 6);
      }
   }

   private void computeAimVector(AttackAura var1, LivingEntity var2) {
      Vec3 var4 = CollisionHelper.getVectorToEntity(var2);
      Angle var3;
      if (var1.canAttackNow() && var4.length() <= var1.getAttackRadius().get().floatValue()) {
         var3 = Angle.fromVector(var4);
      } else {
         var3 = new Angle(RotationHandler.getYaw(), RotationHandler.getPitch());
      }

      var1.getRotationManager().rotateTo(var3, 255.0F, 255.0F, 6);
   }

   private void updateJitter() {
      long var1 = System.currentTimeMillis();
      if (var1 - this.lastJitterTime >= 50L) {
         this.lastJitterTime = var1;
         float var3 = randomBetween(0.0F, 3.0F);
         float var4 = randomBetween(0.0F, 2.0F);
         this.occludedYawJitter = randomBetween(-var3, var3);
         this.occludedPitchJitter = randomBetween(-var4, var4);
         this.visibleYawJitter = (float)Math.ceil(ThreadLocalRandom.current().nextInt(-17, 6) * Math.cos(var1 / 60.0));
      }
   }

   private static float randomBetween(float var0, float var1) {
      return var0 + ThreadLocalRandom.current().nextFloat() * (var1 - var0);
   }

   private void resetJitter() {
      this.occludedYawJitter = 0.0F;
      this.occludedPitchJitter = 0.0F;
      this.visibleYawJitter = 0.0F;
      this.lastJitterTime = 0L;
   }
}
