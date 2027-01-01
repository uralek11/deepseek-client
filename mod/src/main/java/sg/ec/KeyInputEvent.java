package sg.ec;


public class KeyInputEvent extends Event {
   private boolean flag;
   private int keyCode;
   private boolean released;
   private boolean flag2;

   public void setKeyCode(int var1) {
      this.keyCode = var1;
   }

   public void setReleased(boolean var1) {
      this.released = var1;
   }

   public boolean isPressed() {
      return this.flag2;
   }

   protected boolean isPressed(Object var1) {
      return var1 instanceof KeyInputEvent;
   }

   public boolean setReleased() {
      return this.released;
   }

   public void setKeyCode(boolean var1) {
      this.flag = var1;
   }

   public KeyInputEvent(int var1, boolean var2) {
      this(var1, var2, var2, !var2);
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof KeyInputEvent var2)) {
         return false;
      } else if (!var2.isPressed(this)) {
         return false;
      } else if (this.getKeyCode() != var2.getKeyCode()) {
         return false;
      } else if (this.isPressed() != var2.isPressed()) {
         return false;
      } else {
         return this.setKeyCode() != var2.setKeyCode() ? false : this.setReleased() == var2.setReleased();
      }
   }

   public int getKeyCode() {
      return this.keyCode;
   }

   @Override
   public String toString() {
      return "EventKey(key=" + this.getKeyCode() + ", isHold=" + this.isPressed() + ", pressed=" + this.setKeyCode() + ", released=" + this.setReleased() + ")";
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getKeyCode();
      var2 = var2 * 59 + (this.isPressed() ? 79 : 97);
      var2 = var2 * 59 + (this.setKeyCode() ? 79 : 97);
      return var2 * 59 + (this.setReleased() ? 79 : 97);
   }

   public void isPressed(boolean var1) {
      this.flag2 = var1;
   }

   public boolean setKeyCode() {
      return this.flag;
   }

   public KeyInputEvent(int var1) {
      this(var1, false, false, false);
   }

   public KeyInputEvent(int var1, boolean var2, boolean var3, boolean var4) {
      this.keyCode = var1;
      this.flag2 = var2;
      this.flag = var3;
      this.released = var4;
   }
}
