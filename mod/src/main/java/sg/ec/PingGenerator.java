package sg.ec;

import java.util.SplittableRandom;

public final class PingGenerator {
   private final long[] longValue = new long[100];
   private final double baseLatency;
   private int historyIndex;
   private double lastPing = -1.0;
   private final double spikeChance;
   private final double driftAmplitude;
   private final double shapeParameter;
   private final double reversionRate;
   private double drift;
   private final double pullRate;
   private final SplittableRandom random;

   private double sampleGamma(double var1) {
      if (var1 < 1.0) {
         return this.sampleGamma(var1 + 1.0) * Math.pow(this.random.nextDouble(), 1.0 / var1);
      }

      double var3 = var1 - 0.3333333333333333;
      double var5 = 1.0 / Math.sqrt(9.0 * var3);

      while (true) {
         double var7 = this.random.nextGaussian();
         double var9 = 1.0 + var5 * var7;
         if (!(var9 <= 0.0)) {
            var9 = var9 * var9 * var9;
            double var11 = this.random.nextDouble();
            if (var11 < 1.0 - 0.0331 * var7 * var7 * var7 * var7 || Math.log(var11) < 0.5 * var7 * var7 + var3 * (1.0 - var9 + Math.log(var9))) {
               return var3 * var9;
            }
            continue;
         }
      }
   }

   public long getCurrentPing() {
      return this.longValue[this.historyIndex];
   }

   public void advance() {
      if (++this.historyIndex >= this.longValue.length) {
         this.refillHistory();
      }
   }

   public PingGenerator(long var1) {
      this.random = new SplittableRandom(var1);
      this.baseLatency = 505.0 + this.random.nextDouble() * 50.0;
      this.shapeParameter = 3.0 + this.random.nextDouble() * 6.0;
      this.spikeChance = 0.03 + this.random.nextDouble() * 0.07;
      this.driftAmplitude = 8.0 + this.random.nextDouble() * 12.0;
      this.pullRate = 0.06 + this.random.nextDouble() * 0.06;
      this.reversionRate = 0.15 + this.random.nextDouble() * 0.2;
      this.refillHistory();
   }

   private void refillHistory() {
      for (int var1 = 0; var1 < this.longValue.length; var1++) {
         this.drift = clamp(
            this.drift - this.pullRate * this.drift + this.random.nextGaussian() * this.driftAmplitude * 0.5, -this.driftAmplitude, this.driftAmplitude
         );
         double var2 = this.baseLatency + this.drift;
         double var4;
         if (this.random.nextDouble() < this.spikeChance) {
            var4 = 482.0 + this.random.nextDouble() * 16.0;
         } else {
            double var6 = clamp((var2 - 480.0) / 120.0, 0.08, 0.92);
            var4 = 480.0 + 120.0 * this.sampleBeta(1.0 + var6 * this.shapeParameter, 1.0 + (1.0 - var6) * this.shapeParameter);
            if (this.lastPing >= 0.0) {
               var4 = clamp(var4 + this.reversionRate * (this.lastPing - var2), 480.0, 600.0);
            }
         }

         this.lastPing = var4;
         this.longValue[var1] = Math.round(var4);
      }

      this.historyIndex = 0;
   }

   private static double clamp(double var0, double var2, double var4) {
      return var0 < var2 ? var2 : Math.min(var0, var4);
   }

   private double sampleBeta(double var1, double var3) {
      double var5 = this.sampleGamma(var1);
      return var5 / (var5 + this.sampleGamma(var3));
   }
}
