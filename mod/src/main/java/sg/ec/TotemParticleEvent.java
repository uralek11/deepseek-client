package sg.ec;


public class TotemParticleEvent extends CancellableEvent {
   private double x;
   private double z;
   private double velocityY;
   private double velocityZ;
   private double velocityX;
   private double y;

   public double getVelocityY() {
      return this.velocityY;
   }

   public double getVelocityZ() {
      return this.velocityZ;
   }

   public double getY() {
      return this.y;
   }

   public double getX() {
      return this.x;
   }

   public double getVelocityX() {
      return this.velocityX;
   }

   public double getZ() {
      return this.z;
   }

   public TotemParticleEvent(double var1, double var3, double var5, double var7, double var9, double var11) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
      this.velocityX = var7;
      this.velocityY = var9;
      this.velocityZ = var11;
   }
}
