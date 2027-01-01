package sg.ec;


public class GammaEvent extends Event {
   private double gamma;

   protected boolean canEqual(Object var1) {
      return var1 instanceof GammaEvent;
   }

   public double getGamma() {
      return this.gamma;
   }

   @Override
   public String toString() {
      return "EventGamma(gamma=" + this.getGamma() + ")";
   }

   public GammaEvent() {
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof GammaEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : Double.compare(this.getGamma(), var2.getGamma()) == 0;
      }
   }

   public GammaEvent(double var1) {
      this.gamma = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      long var3 = Double.doubleToLongBits(this.getGamma());
      return var2 * 59 + (int)(var3 >>> 32 ^ var3);
   }

   public void setGamma(double var1) {
      this.gamma = var1;
   }
}
