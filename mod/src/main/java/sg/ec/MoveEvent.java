package sg.ec;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MoveEvent extends CancellableEvent {
   private final boolean onGround;
   private final AABB aABB;
   private final Vec3 position;
   private final MoveEvent.MotionVector motion;

   public AABB getBoundingBox() {
      return this.aABB;
   }

   public boolean isOnGround() {
      return this.onGround;
   }

   public MoveEvent(MoveEvent.MotionVector var1, Vec3 var2, AABB var3, boolean var4) {
      this.motion = var1;
      this.position = var2;
      this.aABB = var3;
      this.onGround = var4;
   }

   public Vec3 getPosition() {
      return this.position;
   }

   public double getHorizontalSpeed() {
      return Math.sqrt(this.motion.x * this.motion.x + this.motion.z * this.motion.z);
   }

   public MoveEvent.MotionVector getMotion() {
      return this.motion;
   }

   public static class MotionVector {
      public double z;
      public double x;
      public double y;

      public MotionVector(double var1, double var3, double var5) {
         this.x = var1;
         this.y = var3;
         this.z = var5;
      }
   }
}
