package sg.ec;


public class MouseClickEvent extends CancellableEvent {
   private final int button;
   private final double x;
   private final double y;

   public int getButton() {
      return this.button;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getButton();
      long var3 = Double.doubleToLongBits(this.getX());
      var2 = var2 * 59 + (int)(var3 >>> 32 ^ var3);
      long var5 = Double.doubleToLongBits(this.getY());
      return var2 * 59 + (int)(var5 >>> 32 ^ var5);
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof MouseClickEvent;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof MouseClickEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else if (this.getButton() != var2.getButton()) {
         return false;
      } else {
         return Double.compare(this.getX(), var2.getX()) != 0 ? false : Double.compare(this.getY(), var2.getY()) == 0;
      }
   }

   public MouseClickEvent(int var1, double var2, double var4) {
      this.button = var1;
      this.x = var2;
      this.y = var4;
   }

   @Override
   public String toString() {
      return "EventMouseReleased(key=" + this.getButton() + ", mouseX=" + this.getX() + ", mouseY=" + this.getY() + ")";
   }
}
