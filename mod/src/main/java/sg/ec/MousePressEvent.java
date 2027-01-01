package sg.ec;


public class MousePressEvent extends CancellableEvent {
   private final int intValue;
   private final float x;
   private final float y;

   @Override
   public String toString() {
      return "EventMouseClicked(key=" + this.getButton() + ", mouseX=" + this.getX() + ", mouseY=" + this.getY() + ")";
   }

   public float getX() {
      return this.x;
   }

   public MousePressEvent(int var1, float var2, float var3) {
      this.intValue = var1;
      this.x = var2;
      this.y = var3;
   }

   public float getY() {
      return this.y;
   }

   public int getButton() {
      return this.intValue;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof MousePressEvent;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getButton();
      var2 = var2 * 59 + Float.floatToIntBits(this.getX());
      return var2 * 59 + Float.floatToIntBits(this.getY());
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof MousePressEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else if (this.getButton() != var2.getButton()) {
         return false;
      } else {
         return Float.compare(this.getX(), var2.getX()) != 0 ? false : Float.compare(this.getY(), var2.getY()) == 0;
      }
   }
}
