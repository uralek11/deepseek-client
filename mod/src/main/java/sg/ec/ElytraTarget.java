package sg.ec;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ElytraTarget extends Module {
   private static final float degToRadPitch = (float) (Math.PI / 180.0);
   private static final String ELYTRA_TARGET = "Elytra Target";
   private static final String SHOW_PREDICT = "Показывать предикт";
   private static final String PREDICT_STRENGTH = "Сила предикта";
   private static final String FLIGHT_AURA_AIM = "Постоянное наведение Attack Aura в полете";
   public final NumberSetting predictStrength;
   private static final String SMOOTH = "Плавная";
   public final BooleanSetting showPredict;
   private static final String SHARP = "Резкая";
   public final ModeSetting predictPointMode;
   private static final String PREDICT_POINT_MODE = "Режим точки предикта";
   private static final float degToRadYaw = (float) (Math.PI / 180.0);

   private Vec3 predictFlightPosition(LivingEntity var1, Vec3 var2, float var3) {
      double var4 = var1.getX() - var1.xOld;
      double var6 = var1.getY() - var1.yOld;
      double var8 = var1.getZ() - var1.zOld;
      if (Math.hypot(var4, var8) * 20.0 <= 5.0 && var6 * 20.0 <= 5.0) {
         return var2;
      }

      float var10 = var1.xRotO * degToRadPitch;
      float var11 = -var1.yHeadRotO * degToRadYaw;
      float var12 = Mth.cos(var11);
      float var13 = Mth.sin(var11);
      float var14 = Mth.cos(var10);
      float var15 = Mth.sin(var10);
      Vec3 var16 = new Vec3(var13 * var14, -var15, var12 * var14);
      Vec3 var17 = var1.getLookAngle();
      double var18 = var16.horizontalDistance();
      double var20 = var17.horizontalDistance();
      double var22 = var17.y <= 0.0 && var1.hasEffect(MobEffects.SLOW_FALLING) ? 0.01 : 0.08;
      double var24 = Math.cos(var10) * Math.cos(var10);
      var17 = var17.add(0.0, var22 * (-1.0 + var24 * 0.75), 0.0);
      if (var17.y < 0.0 && var18 > 0.0) {
         double var26 = var17.y * -0.1 * var24;
         var17 = var17.add(var16.x * var26 / var18, var26, var16.z * var26 / var18);
      }

      if (var10 < 0.0 && var18 > 0.0) {
         double var26 = var20 * -Mth.sin(var10) * 0.04;
         var17 = var17.add(-var16.x * var26 / var18, var26 * 3.2, -var16.z * var26 / var18);
      }

      if (var18 > 0.0) {
         var17 = var17.add((var16.x / var18 * var20 - var17.x) * 0.1, 0.0, (var16.z / var18 * var20 - var17.z) * 0.1);
      }

      return var2.add(var17.multiply(0.99, 0.98, 0.99).scale(var3)).add(0.0, 0.35, 0.0);
   }

   public Vec3 predictFlightPosition(LivingEntity var1, Vec3 var2) {
      if (var1 == null) {
         return Vec3.ZERO;
      }

      Vec3 var3 = var2 == null ? var1.getDeltaMovement() : var2;
      Vec3 var4 = var1.getLookAngle().normalize();
      Vec3 var5 = var3.lengthSqr() > 0.001 ? var3.normalize() : var4;
      double var6 = Math.acos(Mth.clamp(var4.dot(var5), -1.0, 1.0));
      double var8 = Math.min(1.0, var6 / Math.toRadians(90.0));
      return var5.lerp(var4, var8).normalize();
   }

   public Vec3 predictFlightPosition(LivingEntity var1, Vec3 var2, Vec3 var3) {
      if (this.isEnabled() && var1 != null && var2 != null && var1.isFallFlying()) {
         Vec3 var4 = var3 == null ? var1.getDeltaMovement() : var3;
         Vec3 var5 = this.predictFlightPosition(var1, var4);
         return var2.add(var5.scale(var4.length() * this.predictStrength.get().floatValue()));
      } else {
         return var2;
      }
   }

   public void aimAtTarget(AttackAura var1, LivingEntity var2) {
      if (var2 != null && mc.player != null) {
         Vec3 var3 = CollisionHelper.getVectorToEntity(var2);
         Vec3 var4;
         if (!var2.isFallFlying()) {
            var4 = var3;
         } else if (this.predictPointMode.isMode(SMOOTH)) {
            var4 = this.predictFlightPosition(var2, var3, this.predictStrength.get());
         } else {
            var4 = var2.position()
               .add(0.0, var2.getBbHeight() * 0.5, 0.0)
               .add(var2.getLookAngle().scale(this.predictStrength.get().floatValue()))
               .subtract(mc.player.getEyePosition());
         }

         var1.getRotationManager().rotateTo(Angle.fromVector(var4), 999.0F, 2);
      }
   }

   public ElytraTarget() {
      super(ELYTRA_TARGET, FLIGHT_AURA_AIM, Category.Movement);
      this.predictPointMode = new ModeSetting(PREDICT_POINT_MODE, SMOOTH, SMOOTH, SHARP);
      this.predictStrength = new NumberSetting(PREDICT_STRENGTH, 2.5F, 0.5F, 5.0F, 0.5F);
      this.showPredict = new BooleanSetting(SHOW_PREDICT, true);
      this.addSettings(this.predictPointMode, this.predictStrength, this.showPredict);
   }
}
