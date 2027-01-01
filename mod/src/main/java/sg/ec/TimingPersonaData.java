package sg.ec;

final class TimingPersonaData {
   final float[] dwellCurve;
   final String label;
   final int chargeTicks;
   final float earlyProbability;
   final float[] earlyCooldownCurve;

   double sampleDwell(double var1) {
      return sampleCurve(this.dwellCurve, var1);
   }

   private static double sampleCurve(float[] var0, double var1) {
      if (var0 != null && var0.length != 0) {
         if (var0.length == 1) {
            return var0[0];
         }

         double var3 = var1 * (var0.length - 1);
         int var5 = (int)Math.floor(var3);
         if (var5 >= var0.length - 1) {
            return var0[var0.length - 1];
         }

         double var6 = var3 - var5;
         return var0[var5] * (1.0 - var6) + var0[var5 + 1] * var6;
      } else {
         return 0.0;
      }
   }

   float sampleCurve(double var1) {
      return (float)sampleCurve(this.earlyCooldownCurve, var1);
   }

   TimingPersonaData(String var1, float var2, int var3, float[] var4, float[] var5) {
      this.label = var1;
      this.earlyProbability = var2;
      this.chargeTicks = var3;
      this.dwellCurve = var4;
      this.earlyCooldownCurve = var5;
   }
}
