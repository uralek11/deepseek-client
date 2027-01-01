package sg.ec;

import java.util.Random;

public class PerlinNoise {
   private final float persistence;
   private final float lacunarity;
   private final int intValue;
   private final int[] permutation = new int[512];
   private final float noiseScale;

   public float fractalNoise(float var1, float var2, float var3) {
      float var4 = 0.0F;
      float var5 = 1.0F;
      float var6 = 1.0F;
      float var7 = 0.0F;

      for (int var8 = 0; var8 < 2; var8++) {
         var4 += this.noise(var1 * var5, var2 * var5, var3 * var5) * var6;
         var7 += var6 * 0.9F;
         var6 *= this.persistence * 2.0F;
         var5 *= this.lacunarity * 6.0F;
      }

      return var4 / var7;
   }

   public PerlinNoise(int var1, int var2, float var3, float var4, float var5) {
      this.intValue = var2;
      this.persistence = var3;
      this.lacunarity = var4;
      this.noiseScale = var5;
      int[] var6 = new int[256];
      int var7 = 0;

      while (var7 < 256) {
         var6[var7] = var7++;
      }

      Random var7_2 = new Random(var1);

      for (int var8 = 255; var8 > 0; var8--) {
         int var9 = var7_2.nextInt(var8 + 1);
         int var10 = var6[var8];
         var6[var8] = var6[var9];
         var6[var9] = var10;
      }

      for (int var8 = 0; var8 < this.permutation.length; var8++) {
         this.permutation[var8] = var6[var8 % 256];
      }
   }

   private float grad(int var1, float var2, float var3, float var4) {
      int var5 = var1 & 15;
      float var6 = var5 < 8 ? var2 : var3;
      float var7 = var5 < 4 ? var3 : (var5 != 12 && var5 != 14 ? var4 : var2);
      return ((var5 & 1) == 0 ? var6 : -var6) + ((var5 & 2) == 0 ? var7 : -var7);
   }

   private float lerp(float var1, float var2, float var3) {
      return var1 + var3 * (var2 - var1);
   }

   private float fade(float var1) {
      return var1 * var1 * var1 * (var1 * (var1 * 6.0F - 15.0F) + 10.0F);
   }

   public float noise(float var1, float var2, float var3) {
      int var4 = (int)Math.floor(var1) & 0xFF;
      int var5 = (int)Math.floor(var2) & 0xFF;
      int var6 = (int)Math.floor(var3) & 0xFF;
      var1 -= (float)Math.floor(var1);
      var2 -= (float)Math.floor(var2);
      var3 -= (float)Math.floor(var3);
      float var7 = this.fade(var1);
      float var8 = this.fade(var2);
      float var9 = this.fade(var3);
      int var10 = this.permutation[var4] + var5;
      int var11 = this.permutation[var10] + var6;
      int var12 = this.permutation[var10 + 1] + var6;
      int var13 = this.permutation[var4 + 1] + var5;
      int var14 = this.permutation[var13] + var6;
      int var15 = this.permutation[var13 + 1] + var6;
      return this.lerp(
         this.lerp(
            this.lerp(this.grad(this.permutation[var11], var1, var2, var3), this.grad(this.permutation[var14], var1 - 1.0F, var2, var3), var7),
            this.lerp(this.grad(this.permutation[var12], var1, var2 - 1.0F, var3), this.grad(this.permutation[var15], var1 - 1.0F, var2 - 1.0F, var3), var7),
            var8
         ),
         this.lerp(
            this.lerp(
               this.grad(this.permutation[var11 + 1], var1, var2, var3 - 1.0F), this.grad(this.permutation[var14 + 1], var1 - 1.0F, var2, var3 - 1.0F), var7
            ),
            this.lerp(
               this.grad(this.permutation[var12 + 1], var1, var2 - 1.0F, var3 - 1.0F),
               this.grad(this.permutation[var15 + 1], var1 - 1.0F, var2 - 1.0F, var3 - 1.0F),
               var7
            ),
            var8
         ),
         var9
      );
   }
}
