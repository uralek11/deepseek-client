package sg.ec;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;

public class HoverUtil implements MinecraftAccess {
   private static final Random random = new Random();
   private static final double FALLBACK_FRAME_TIME = 0.016F;

   public static float roundToStep(float var0, float var1) {
      float var2 = Math.round(var0 / var1) * var1;
      BigDecimal var3 = BigDecimal.valueOf(var2);
      var3 = var3.setScale(2, RoundingMode.HALF_UP);
      return var3.floatValue();
   }

   public static double getFrameTime() {
      int var0 = mc.getFps();
      return var0 > 5 ? 1.0F / var0 : FALLBACK_FRAME_TIME;
   }

   public static boolean isHoveredPrecise(double var0, double var2, float var4, float var5, float var6, float var7) {
      return var0 > var4 && var0 < var4 + var6 && var2 > var5 && var2 < var5 + var7;
   }

   public static int randomInt(int var0, int var1) {
      return var0 + random.nextInt(var1 - var0 + 1);
   }

   public static int isHoveredPrecise(int var0, int var1, double var2) {
      return (int)(var0 + (var1 - var0) * var2);
   }

   public static double roundToStepDouble(double var0, double var2) {
      double var4 = Math.round(var0 / var2) * var2;
      BigDecimal var6 = new BigDecimal(var4);
      var6 = var6.setScale(2, RoundingMode.HALF_UP);
      return var6.doubleValue();
   }

   public static float randomFloat(float var0, float var1) {
      return var0 + random.nextFloat(var1 - var0 + 1.0F);
   }

   public static boolean isHovered(float var0, float var1, float var2, float var3, float var4, float var5) {
      return var0 > var2 && var0 < var2 + var4 && var1 > var3 && var1 < var3 + var5;
   }

   public static float lerp(float var0, float var1, float var2) {
      float var3 = Math.clamp((float)(getFrameTime() * var2), 0.0F, 1.0F);
      return (1.0F - var3) * var0 + var3 * var1;
   }
}
