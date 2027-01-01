package sg.ec;


public class MovementPacketEvent extends CancellableEvent {
   private boolean onGround;
   private double posY;
   private float yaw;
   private boolean crouching;
   private double posZ;
   private double posX;
   private float pitch;
   private boolean sprinting;

   public void setCrouching(boolean var1) {
      this.crouching = var1;
   }

   public void setY(double var1) {
      this.posY = var1;
   }

   public boolean isSprinting() {
      return this.sprinting;
   }

   public double getY() {
      return this.posY;
   }

   public double getZ() {
      return this.posZ;
   }

   public double getX() {
      return this.posX;
   }

   @Override
   public String toString() {
      return "EventMotion(x="
         + this.getX()
         + ", y="
         + this.getY()
         + ", z="
         + this.getZ()
         + ", yaw="
         + this.getYaw()
         + ", pitch="
         + this.getPitch()
         + ", onGround="
         + this.isOnGround()
         + ", isCrouching="
         + this.isCrouching()
         + ", isSprinting="
         + this.isSprinting()
         + ")";
   }

   public void setZ(double var1) {
      this.posZ = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      long var3 = Double.doubleToLongBits(this.getX());
      var2 = var2 * 59 + (int)(var3 >>> 32 ^ var3);
      long var5 = Double.doubleToLongBits(this.getY());
      var2 = var2 * 59 + (int)(var5 >>> 32 ^ var5);
      long var7 = Double.doubleToLongBits(this.getZ());
      var2 = var2 * 59 + (int)(var7 >>> 32 ^ var7);
      var2 = var2 * 59 + Float.floatToIntBits(this.getYaw());
      var2 = var2 * 59 + Float.floatToIntBits(this.getPitch());
      var2 = var2 * 59 + (this.isOnGround() ? 79 : 97);
      var2 = var2 * 59 + (this.isCrouching() ? 79 : 97);
      return var2 * 59 + (this.isSprinting() ? 79 : 97);
   }

   public void setSprinting(boolean var1) {
      this.sprinting = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof MovementPacketEvent;
   }

   public float getPitch() {
      return this.pitch;
   }

   public void setPitch(float var1) {
      this.pitch = var1;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof MovementPacketEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else if (Double.compare(this.getX(), var2.getX()) != 0) {
         return false;
      } else if (Double.compare(this.getY(), var2.getY()) != 0) {
         return false;
      } else if (Double.compare(this.getZ(), var2.getZ()) != 0) {
         return false;
      } else if (Float.compare(this.getYaw(), var2.getYaw()) != 0) {
         return false;
      } else if (Float.compare(this.getPitch(), var2.getPitch()) != 0) {
         return false;
      } else if (this.isOnGround() != var2.isOnGround()) {
         return false;
      } else {
         return this.isCrouching() != var2.isCrouching() ? false : this.isSprinting() == var2.isSprinting();
      }
   }

   public boolean isCrouching() {
      return this.crouching;
   }

   public float getYaw() {
      return this.yaw;
   }

   public boolean isOnGround() {
      return this.onGround;
   }

   public void setOnGround(boolean var1) {
      this.onGround = var1;
   }

   public void setX(double var1) {
      this.posX = var1;
   }

   public MovementPacketEvent(double var1, double var3, double var5, float var7, float var8, boolean var9, boolean var10, boolean var11) {
      this.posX = var1;
      this.posY = var3;
      this.posZ = var5;
      this.yaw = var7;
      this.pitch = var8;
      this.onGround = var9;
      this.crouching = var10;
      this.sprinting = var11;
   }

   public void setYaw(float var1) {
      this.yaw = var1;
   }
}
