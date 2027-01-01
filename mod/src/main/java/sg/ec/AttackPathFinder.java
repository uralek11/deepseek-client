package sg.ec;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class AttackPathFinder implements MinecraftAccess, AimRotationStrategy {
   private float currentPitch;
   private LivingEntity cachedTarget;
   private AABB cachedBox;
   private static final int HOLD_TICKS = 4;
   private List<Vec3> cachedPoints;
   private final Random random = new Random();
   private static final float YAW_JITTER_RANGE = 0.24F;
   private float currentYaw;
   private boolean rotationInitialized;
   private double cachedPlayerZ;
   private double cachedPlayerY;
   private double cachedPlayerX;
   private static final int ROTATION_PRIORITY = 1;

   private float randomRange(float var1, float var2) {
      return var1 + this.random.nextFloat() * (var2 - var1);
   }

   private static double easeOutQuart(double var0) {
      return 1.0 - Math.pow(1.0 - var0, 4.0);
   }

   private void clearCache() {
      this.cachedTarget = null;
      this.cachedBox = null;
      this.cachedPoints = null;
   }

   private static boolean isVisibleAtPitch(LivingEntity var0, float var1) {
      Vec3 var2 = eyeDirection(var0);
      float var3 = (float)Math.toDegrees(Math.atan2(var2.z, var2.x)) - 90.0F;
      return hasLineOfSight(var0, var3, var1);
   }

   private void ensureRotation() {
      if (!this.rotationInitialized) {
         this.initRotation();
      }
   }

   private static boolean hasLineOfSight(Vec3 var0) {
      if (mc.player != null && mc.level != null && var0 != null) {
         ClipContext var1 = new ClipContext(mc.player.getEyePosition(1.0F), var0, Block.COLLIDER, Fluid.NONE, CollisionContext.of(mc.player));
         return mc.level.clip(var1).getType() != Type.BLOCK;
      } else {
         return false;
      }
   }

   private static Vec3 eyeDirection(LivingEntity var0) {
      return var0.position().add(0.0, var0.getBbHeight() / 2.0F, 0.0).subtract(mc.player.getEyePosition(1.0F)).normalize();
   }

   private List<Vec3> hasLineOfSight(LivingEntity var1, AABB var2) {
      if (this.cachedTarget == var1
         && var2.equals(this.cachedBox)
         && mc.player.getX() == this.cachedPlayerX
         && mc.player.getY() == this.cachedPlayerY
         && mc.player.getZ() == this.cachedPlayerZ) {
         return this.cachedPoints;
      }

      AABB var3 = var2.inflate(-0.02);
      double var4 = var3.maxX - var3.minX;
      double var6 = var3.maxY - var3.minY;
      if (!(var4 <= 0.0) && !(var6 <= 0.0)) {
         double var8 = var3.minX + var4 / 2.0;
         double var10 = var3.minY;
         double var12 = var3.minZ + var4 / 2.0;
         double var14 = Math.sqrt(mc.player.distanceToSqr(var8, var10, var12));
         double var16 = Math.sqrt(mc.player.distanceToSqr(var8, mc.player.getY(), var12));
         float var18 = (1.0F - Math.min((float)(var14 / 5.0), 1.0F)) * Math.min((float)(var16 / 0.6), 1.0F);
         int var19 = 5 + (int)(9.0F * var18);
         int var20 = 9 + (int)(18.0F * var18);
         float var21 = var19 > 1 ? 1.0F / (var19 - 1) : 1.0F;
         float var22 = var20 > 1 ? 1.0F / (var20 - 1) : 1.0F;
         double var23 = mc.player.getY() + mc.player.getEyeHeight();
         double var25 = Math.sqrt(var4 * var4 * 3.0) / 2.0;
         double var27 = var25 * var25;
         List<Vec3> var29 = new ArrayList<>();

         for (int var30 = 0; var30 < var19; var30++) {
            boolean var31 = var30 == 0 || var30 == var19 - 1;
            double var32 = isVisibleAtPitch(var3.minX, var3.maxX, var30 * var21);

            for (int var34 = 0; var34 < var19; var34++) {
               boolean var35 = var34 == 0 || var34 == var19 - 1;
               double var36 = isVisibleAtPitch(var3.minZ, var3.maxZ, var34 * var21);

               for (int var38 = 0; var38 < var20; var38++) {
                  boolean var39 = var38 == 0 || var38 == var20 - 1;
                  if (var31 || var35 || var39) {
                     double var40 = isVisibleAtPitch(var3.minY, var3.maxY, var38 * var22);
                     double var42 = var32 - mc.player.getX();
                     double var44 = var40 - var23;
                     double var46 = var36 - mc.player.getZ();
                     if (!(var42 * var42 + var44 * var44 + var46 * var46 < var27)) {
                        Vec3 var48 = new Vec3(var32, var40, var36);
                        if (hasLineOfSight(var48)) {
                           var29.add(var48);
                        }
                     }
                  }
               }
            }
         }

         this.cachedTarget = var1;
         this.cachedBox = var2;
         this.cachedPlayerX = mc.player.getX();
         this.cachedPlayerY = mc.player.getY();
         this.cachedPlayerZ = mc.player.getZ();
         this.cachedPoints = var29;
         return var29;
      } else {
         return List.of();
      }
   }

   private static double bounceOut(double var0) {
      double var2 = 7.5625;
      double var4 = 2.75;
      if (var0 < 0.36363636363636365) {
         return 7.5625 * var0 * var0;
      } else if (var0 < 0.7272727272727273) {
         var0 -= 0.5454545454545454;
         return 7.5625 * var0 * var0 + 0.75;
      } else if (var0 < 0.9090909090909091) {
         var0 -= 0.8181818181818182;
         return 7.5625 * var0 * var0 + 0.9375;
      } else {
         var0 -= 0.9545454545454546;
         return 7.5625 * var0 * var0 + 0.984375;
      }
   }

   @Override
   public void aimAtTarget(AttackAura var1, LivingEntity var2) {
      if (mc.player != null && mc.level != null && var2 != null) {
         this.ensureRotation();
         float var3 = Math.max(3.0F, var1.getAttackRadius().get()) + var1.getDetectionRadius().get();
         Vec3 var4 = mc.player.getEyePosition(1.0F);
         float var5 = mc.player.getYRot();
         float var6 = mc.player.getXRot();
         Vec3 var7 = mc.player.calculateViewVector(var6, Mth.wrapDegrees(var5));
         double var8 = hasLineOfSight(var2, var4, var7, var3);
         Vec3 var10 = var4.add(var7.scale(mc.player.distanceTo(var2)));
         Vec3 var11 = CollisionHelper.clampToBox(var10, var2.getBoundingBox());
         Vec3 var12 = var8 <= 3.1 ? var11 : CollisionHelper.clampToBox(var4, var2.getBoundingBox());
         if (!hasLineOfSight(var11)) {
            var12 = this.findAimPoint(var2);
         }

         Angle var13 = Angle.fromVector(var12.subtract(var4));
         float var14 = var13.getYaw();
         float var15 = var13.getPitch();
         boolean var16 = hasLineOfSight(var2, Mth.wrapDegrees(var5));
         boolean var17 = isVisibleAtPitch(var2, this.currentPitch);
         if (var17 && var8 <= 3.1) {
            var15 = this.currentPitch;
         }

         float var18 = this.random.nextBoolean() ? this.randomRange(0.3F, 0.4F) : this.randomRange(0.6F, 0.8F);
         float var19 = Mth.lerp(this.random.nextFloat(), this.randomRange(40.0F, 45.0F), 0.1F) * var18;
         float var20 = this.randomRange(0.05F, 0.5F);
         if (var16) {
            var19 *= 0.5F;
         }

         var14 += this.randomRange(-0.24F, 0.24F);
         var15 += this.randomRange(-0.24F, 0.24F);
         float var21 = this.getAttackCooldownTracker().getChargeProgress();
         float var22 = Mth.wrapDegrees(var14 - var5);
         float var23 = var5 + var22 * (float)easeInOutBounce(var21);
         float var24 = Mth.wrapDegrees(var23 - var5) * this.randomRange(0.005F, 0.04F);
         float var25 = Mth.clamp(var15 + var24, -89.0F, 89.0F);
         this.currentYaw = var23;
         this.currentPitch = var25;
         var1.getRotationManager()
            .rotateTo(new Angle(this.currentYaw, this.currentPitch), var19, var20, this.randomRange(10.0F, 15.0F), this.randomRange(5.0F, 6.0F), 1, 4, false);
      }
   }

   public void aimAtTarget(AttackAura var1) {
      this.rotationInitialized = false;
      this.clearCache();
   }

   private static double easeInOutBounce(double var0) {
      return var0 < 0.5 ? (1.0 - bounceOut(1.0 - 2.0 * var0)) / 2.0 : (1.0 + bounceOut(2.0 * var0 - 1.0)) / 2.0;
   }

   private Vec3 findAimPoint(LivingEntity var1) {
      AABB var2 = var1.getBoundingBox();
      double var3 = var2.maxX - var2.minX;
      double var5 = var2.maxY - var2.minY;
      double var7 = var5 / 1.1;
      double var9 = var2.minX + var3 / 2.0;
      double var11 = var2.minY;
      double var13 = var2.minZ + var3 / 2.0;
      double var15 = mc.player.getY() - var11;
      double var17 = Math.hypot(mc.player.getX() - var9, mc.player.getZ() - var13);
      double var19 = Mth.clamp(easeOutQuart((var17 - var3 / 2.0) / (5.0 + var3 / 2.0)), 0.1, 0.95);
      double var21 = Mth.clamp(var19 * var19, 0.0, 1.0);
      double var23 = var7 / 2.0 * var21 + var7 / 2.0 * Mth.clamp(var15 + var21, 0.0, 1.0);
      var23 = Mth.clamp(var23, 0.0, var7);
      Vec3 var25 = new Vec3(var9, var11 + var23, var13);
      if (var5 <= 1.0) {
         return var25;
      } else {
         List<Vec3> var26 = this.hasLineOfSight(var1, var2);
         if (var26 != null && !var26.isEmpty()) {
            float var27 = 1.0F - Mth.clamp((float)((var17 - 2.0) / 3.0), 0.0F, 1.0F);
            double var28 = mc.player.getY() + 0.6 + isVisibleAtPitch(var23, var23 / 2.5, var27);
            Vec3 var30 = new Vec3(mc.player.getX(), var28, mc.player.getZ());
            var26.sort(Comparator.comparingDouble(var30::distanceTo));
            return var26.getFirst();
         } else {
            return var25;
         }
      }
   }

   @Override
   public void onEnable(AttackAura var1) {
      this.initRotation();
      this.clearCache();
   }

   private static boolean hasLineOfSight(LivingEntity var0, float var1) {
      Vec3 var2 = eyeDirection(var0);
      float var3 = (float)(-Math.toDegrees(Math.atan2(var2.y, Math.hypot(var2.x, var2.z))));
      return hasLineOfSight(var0, var1, var3);
   }

   private static boolean hasLineOfSight(LivingEntity var0, float var1, float var2) {
      Vec3 var3 = mc.player.getEyePosition(1.0F);
      Vec3 var4 = var3.add(mc.player.calculateViewVector(var2, var1).scale(6.0));
      AABB var5 = var0.getBoundingBox();
      return var5.contains(var3) || var5.clip(var3, var4).isPresent();
   }

   private void initRotation() {
      if (mc.player == null) {
         this.rotationInitialized = false;
      } else {
         this.currentYaw = mc.player.getYRot();
         this.currentPitch = mc.player.getXRot();
         this.rotationInitialized = true;
      }
   }

   private static double hasLineOfSight(LivingEntity var0, Vec3 var1, Vec3 var2, double var3) {
      AABB var5 = var0.getBoundingBox().inflate(var0.getPickRadius());
      Vec3 var6 = var1.add(var2.scale(var3));
      return var5.clip(var1, var6).<Double>map(var1::distanceTo).orElseGet(() -> var1.distanceTo(CollisionHelper.clampToBox(var1, var0.getBoundingBox())));
   }

   private static double isVisibleAtPitch(double var0, double var2, double var4) {
      return var0 + var4 * (var2 - var0);
   }
}
