package sg.ec;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import sg.mx.LocalPlayerMixin4;

public class Angle implements MinecraftAccess {
   private float yaw;
   private float pitch;

   public static Angle fromVector(Vec3 var0) {
      float var1 = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var0.z, var0.x)) - 90.0);
      float var2 = (float)(-Math.toDegrees(Math.atan2(var0.y, Math.hypot(var0.x, var0.z))));
      return new Angle(var1, var2);
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof Angle;
   }

   public Angle(float var1, float var2) {
      this.yaw = var1;
      this.pitch = var2;
   }

   public static float clampPitch(float var0) {
      return Mth.clamp(var0, -90.0F, 90.0F);
   }

   public static float lerpAngle(float var0, float var1) {
      return var0 + Mth.wrapDegrees(var1 - var0) * 0.5F;
   }

   public static Angle fromVector() {
      LocalPlayerMixin4 var0 = (LocalPlayerMixin4)mc.player;
      return new Angle(var0.getYRotLast(), var0.getXRotLast());
   }

   @Override
   public String toString() {
      return "Rotation(yaw=" + this.getYaw() + ", pitch=" + this.getPitch() + ")";
   }

   public float getYaw() {
      return this.yaw;
   }

   public static float stepToward(float var0, float var1, float var2) {
      float var3 = Mth.wrapDegrees(var1 - var0);
      return var0 + Mth.clamp(var3, -var2, var2);
   }

   public Angle(Entity var1) {
      this.yaw = var1.getYRot();
      this.pitch = var1.getXRot();
   }

   public static Vec2 lerpVector(Vec2 var0, Vec2 var1) {
      return new Vec2(lerpAngle(var0.x, var1.x), lerpAngle(var0.y, var1.y));
   }

   public void setPitch(float var1) {
      this.pitch = var1;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof Angle var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else {
         return Float.compare(this.getYaw(), var2.getYaw()) != 0 ? false : Float.compare(this.getPitch(), var2.getPitch()) == 0;
      }
   }

   public double lerpVector(Angle var1) {
      if (var1 == null) {
         return 0.0;
      }

      double var2 = Mth.wrapDegrees(var1.getYaw() - this.yaw);
      double var4 = var1.getPitch() - this.pitch;
      return Math.hypot(Math.abs(var2), Math.abs(var4));
   }

   public float getPitch() {
      return this.pitch;
   }

   public static Angle lerpVector() {
      return new Angle(RotationHandler.getYaw(), RotationHandler.getPitch());
   }

   public void setYaw(float var1) {
      this.yaw = var1;
   }

   public static float smoothTowards(float var0, float var1) {
      return var0 + var1 * 0.15F;
   }

   public static float quantizeToMouseStep(float var0, float var1) {
      double var2 = (Double)mc.options.sensitivity().get();
      float var4 = (float)(Math.pow(var2 * 0.6F + 0.2F, 3.0) * 8.0);
      float var5 = (float)(var4 * 0.15);
      float var6 = var1 - var0;
      float var7 = Math.round(var6 / var5) * var5;
      return var0 + var7;
   }

   public Angle() {
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getYaw());
      return var2 * 59 + Float.floatToIntBits(this.getPitch());
   }
}
