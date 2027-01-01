package sg.ec;

import net.minecraft.world.phys.Vec3;

public class TravelEvent extends CancellableEvent {
   private Vec3 baseMotion;
   private float floatValue;
   private double descentPullFactor;
   private Vec3 motion;
   private double gravity;
   private double horizontalDrag;
   private Vec3 lookAngle;
   private double motionScaleZ;
   private double liftFactor;
   private double motionScaleY;
   private float pitch;
   private double liftVerticalFactor;
   private double gravityFactor;
   private double motionScaleX;

   public TravelEvent(Vec3 var1, Vec3 var2, Vec3 var3, float var4, float var5, double var6) {
      this.motion = var1;
      this.baseMotion = var2;
      this.lookAngle = var3;
      this.pitch = var4;
      this.floatValue = var5;
      this.gravity = var6;
      this.gravityFactor = 0.75;
      this.descentPullFactor = -0.1;
      this.liftFactor = 0.04;
      this.liftVerticalFactor = 3.2;
      this.horizontalDrag = 0.1;
      this.motionScaleX = 0.99;
      this.motionScaleY = 0.98;
      this.motionScaleZ = 0.99;
   }

   public void setHorizontalDrag(double var1) {
      this.horizontalDrag = var1;
   }

   public void setMotionScaleX(double var1) {
      this.motionScaleX = var1;
   }

   public void setMotionScaleZ(double var1) {
      this.motionScaleZ = var1;
   }

   public float getYaw() {
      return this.floatValue;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof TravelEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (Float.compare(this.getPitch(), var2.getPitch()) != 0) {
            return false;
         }

         if (Float.compare(this.getYaw(), var2.getYaw()) != 0) {
            return false;
         }

         if (Double.compare(this.getGravity(), var2.getGravity()) != 0) {
            return false;
         }

         if (Double.compare(this.getGravityFactor(), var2.getGravityFactor()) != 0) {
            return false;
         }

         if (Double.compare(this.getDescentPullFactor(), var2.getDescentPullFactor()) != 0) {
            return false;
         }

         if (Double.compare(this.getLiftFactor(), var2.getLiftFactor()) != 0) {
            return false;
         }

         if (Double.compare(this.getLiftVerticalFactor(), var2.getLiftVerticalFactor()) != 0) {
            return false;
         }

         if (Double.compare(this.getHorizontalDrag(), var2.getHorizontalDrag()) != 0) {
            return false;
         }

         if (Double.compare(this.getMotionScaleX(), var2.getMotionScaleX()) != 0) {
            return false;
         }

         if (Double.compare(this.getMotionScaleY(), var2.getMotionScaleY()) != 0) {
            return false;
         }

         if (Double.compare(this.getMotionScaleZ(), var2.getMotionScaleZ()) != 0) {
            return false;
         }

         Object var3 = this.getMotion();
         Object var4 = var2.getMotion();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getBaseMotion();
            Object var6 = var2.getBaseMotion();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.setLookAngle();
               Object var8 = var2.setLookAngle();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public double getGravityFactor() {
      return this.gravityFactor;
   }

   public void setLookAngle(Vec3 var1) {
      this.lookAngle = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getPitch());
      var2 = var2 * 59 + Float.floatToIntBits(this.getYaw());
      long var3 = Double.doubleToLongBits(this.getGravity());
      var2 = var2 * 59 + (int)(var3 >>> 32 ^ var3);
      long var5 = Double.doubleToLongBits(this.getGravityFactor());
      var2 = var2 * 59 + (int)(var5 >>> 32 ^ var5);
      long var7 = Double.doubleToLongBits(this.getDescentPullFactor());
      var2 = var2 * 59 + (int)(var7 >>> 32 ^ var7);
      long var9 = Double.doubleToLongBits(this.getLiftFactor());
      var2 = var2 * 59 + (int)(var9 >>> 32 ^ var9);
      long var11 = Double.doubleToLongBits(this.getLiftVerticalFactor());
      var2 = var2 * 59 + (int)(var11 >>> 32 ^ var11);
      long var13 = Double.doubleToLongBits(this.getHorizontalDrag());
      var2 = var2 * 59 + (int)(var13 >>> 32 ^ var13);
      long var15 = Double.doubleToLongBits(this.getMotionScaleX());
      var2 = var2 * 59 + (int)(var15 >>> 32 ^ var15);
      long var17 = Double.doubleToLongBits(this.getMotionScaleY());
      var2 = var2 * 59 + (int)(var17 >>> 32 ^ var17);
      long var19 = Double.doubleToLongBits(this.getMotionScaleZ());
      var2 = var2 * 59 + (int)(var19 >>> 32 ^ var19);
      Object var21 = this.getMotion();
      var2 = var2 * 59 + (var21 == null ? 43 : var21.hashCode());
      Object var22 = this.getBaseMotion();
      var2 = var2 * 59 + (var22 == null ? 43 : var22.hashCode());
      Object var23 = this.setLookAngle();
      return var2 * 59 + (var23 == null ? 43 : var23.hashCode());
   }

   public double getGravity() {
      return this.gravity;
   }

   public void setYaw(float var1) {
      this.floatValue = var1;
   }

   public Vec3 setLookAngle() {
      return this.lookAngle;
   }

   public double getMotionScaleY() {
      return this.motionScaleY;
   }

   public void setLiftFactor(double var1) {
      this.liftFactor = var1;
   }

   public float getPitch() {
      return this.pitch;
   }

   public double getLiftVerticalFactor() {
      return this.liftVerticalFactor;
   }

   public void setGravityFactor(double var1) {
      this.gravityFactor = var1;
   }

   public void setLiftVerticalFactor(double var1) {
      this.liftVerticalFactor = var1;
   }

   public double getMotionScaleZ() {
      return this.motionScaleZ;
   }

   public double getHorizontalDrag() {
      return this.horizontalDrag;
   }

   @Override
   public String toString() {
      return "EventElytraFlying(motion="
         + this.getMotion()
         + ", baseMotion="
         + this.getBaseMotion()
         + ", lookAngle="
         + this.setLookAngle()
         + ", pitch="
         + this.getPitch()
         + ", yaw="
         + this.getYaw()
         + ", gravity="
         + this.getGravity()
         + ", gravityReductionFactor="
         + this.getGravityFactor()
         + ", fallConversionFactor="
         + this.getDescentPullFactor()
         + ", liftFactor="
         + this.getLiftFactor()
         + ", liftYMultiplier="
         + this.getLiftVerticalFactor()
         + ", straighteningFactor="
         + this.getHorizontalDrag()
         + ", dragX="
         + this.getMotionScaleX()
         + ", dragY="
         + this.getMotionScaleY()
         + ", dragZ="
         + this.getMotionScaleZ()
         + ")";
   }

   public double getDescentPullFactor() {
      return this.descentPullFactor;
   }

   public Vec3 getBaseMotion() {
      return this.baseMotion;
   }

   public void getBaseMotion(Vec3 var1) {
      this.baseMotion = var1;
   }

   public void setLookAngle(double var1) {
      this.gravity = var1;
   }

   public Vec3 getMotion() {
      return this.motion;
   }

   public void getMotion(Vec3 var1) {
      this.motion = var1;
   }

   public double getLiftFactor() {
      return this.liftFactor;
   }

   public void setPitch(float var1) {
      this.pitch = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof TravelEvent;
   }

   public void setDescentPullFactor(double var1) {
      this.descentPullFactor = var1;
   }

   public void setMotionScaleY(double var1) {
      this.motionScaleY = var1;
   }

   public double getMotionScaleX() {
      return this.motionScaleX;
   }
}
