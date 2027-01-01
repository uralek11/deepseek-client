package sg.ec;


public class MovementInputEvent extends Event {
   private boolean forwardPressed;
   private boolean backPressed;
   private boolean leftPressed;
   private float strafeImpulse;
   private boolean rightPressed;
   private float forwardImpulse;
   private boolean sneakPressed;
   private boolean jumpPressed;

   public boolean isBackPressed() {
      return this.backPressed;
   }

   public boolean isForwardPressed() {
      return this.forwardPressed;
   }

   public boolean isRightPressed() {
      return this.rightPressed;
   }

   public void setSneakPressed(boolean var1) {
      this.sneakPressed = var1;
   }

   public void setJumpPressed(boolean var1) {
      this.jumpPressed = var1;
   }

   public void setBackPressed(boolean var1) {
      this.backPressed = var1;
   }

   public float getStrafeImpulse() {
      return this.strafeImpulse;
   }

   public void setForwardPressed(boolean var1) {
      this.forwardPressed = var1;
   }

   public void setStrafeImpulse(float var1) {
      this.strafeImpulse = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof MovementInputEvent;
   }

   @Override
   public String toString() {
      return "EventInput(forward="
         + this.getForwardImpulse()
         + ", strafe="
         + this.getStrafeImpulse()
         + ", forwardKeyDown="
         + this.isForwardPressed()
         + ", backKeyDown="
         + this.isBackPressed()
         + ", leftKeyDown="
         + this.isLeftPressed()
         + ", rightKeyDown="
         + this.isRightPressed()
         + ", jump="
         + this.isJumpPressed()
         + ", sneak="
         + this.isSneakPressed()
         + ")";
   }

   public void setLeftPressed(boolean var1) {
      this.leftPressed = var1;
   }

   public MovementInputEvent(float var1, float var2, boolean var3, boolean var4, boolean var5, boolean var6, boolean var7, boolean var8) {
      this.forwardImpulse = var1;
      this.strafeImpulse = var2;
      this.forwardPressed = var3;
      this.backPressed = var4;
      this.leftPressed = var5;
      this.rightPressed = var6;
      this.jumpPressed = var7;
      this.sneakPressed = var8;
   }

   public void setForwardImpulse(float var1) {
      this.forwardImpulse = var1;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof MovementInputEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else if (Float.compare(this.getForwardImpulse(), var2.getForwardImpulse()) != 0) {
         return false;
      } else if (Float.compare(this.getStrafeImpulse(), var2.getStrafeImpulse()) != 0) {
         return false;
      } else if (this.isForwardPressed() != var2.isForwardPressed()) {
         return false;
      } else if (this.isBackPressed() != var2.isBackPressed()) {
         return false;
      } else if (this.isLeftPressed() != var2.isLeftPressed()) {
         return false;
      } else if (this.isRightPressed() != var2.isRightPressed()) {
         return false;
      } else {
         return this.isJumpPressed() != var2.isJumpPressed() ? false : this.isSneakPressed() == var2.isSneakPressed();
      }
   }

   public boolean isJumpPressed() {
      return this.jumpPressed;
   }

   public float getForwardImpulse() {
      return this.forwardImpulse;
   }

   public boolean isLeftPressed() {
      return this.leftPressed;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getForwardImpulse());
      var2 = var2 * 59 + Float.floatToIntBits(this.getStrafeImpulse());
      var2 = var2 * 59 + (this.isForwardPressed() ? 79 : 97);
      var2 = var2 * 59 + (this.isBackPressed() ? 79 : 97);
      var2 = var2 * 59 + (this.isLeftPressed() ? 79 : 97);
      var2 = var2 * 59 + (this.isRightPressed() ? 79 : 97);
      var2 = var2 * 59 + (this.isJumpPressed() ? 79 : 97);
      return var2 * 59 + (this.isSneakPressed() ? 79 : 97);
   }

   public boolean isSneakPressed() {
      return this.sneakPressed;
   }

   public void setRightPressed(boolean var1) {
      this.rightPressed = var1;
   }
}
