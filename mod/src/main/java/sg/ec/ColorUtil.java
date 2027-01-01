package sg.ec;

import java.awt.Color;
import net.minecraft.util.Mth;

public class ColorUtil {
   public static int rgb(int var0, int var1, int var2) {
      return rgb(var0, var1, var2, 255);
   }

   public static int getAlpha(int var0) {
      return var0 >> 24 & 0xFF;
   }

   public static float[] rgb(int var0) {
      return new float[]{red(var0) / 255.0F, pulse(var0) / 255.0F, blue(var0) / 255.0F, getAlpha(var0) / 255.0F};
   }

   public static int red(int var0) {
      return var0 >> 16 & 0xFF;
   }

   public static int currentTimeBlend(int var0, int var1, int var2, int var3) {
      return rgb(System.currentTimeMillis(), var0, var1, var2, var3);
   }

   public static int pulse(int var0, int var1) {
      return currentTimeBlend(var0, var1, 0.4F);
   }

   public static int rgb(long var0, int var2, int var3, int var4, int var5) {
      int var6 = (int)((var0 / var2 + var3) % 360L);
      var6 = (var6 > 180 ? 360 - var6 : var6) + 180;
      return rgb(var4, var5, (var6 - 180) / 180.0F);
   }

   public static int parseHex(String var0) {
      String var1 = var0.trim().replace("#", "").replaceFirst("^0x", "");
      if (var1.length() == 3 || var1.length() == 4) {
         var1 = ""
            + var1.charAt(0)
            + var1.charAt(0)
            + var1.charAt(1)
            + var1.charAt(1)
            + var1.charAt(2)
            + var1.charAt(2)
            + (var1.length() == 4 ? var1.charAt(3) + var1.charAt(3) : "FF");
      }

      int var2 = Integer.parseInt(var1.substring(0, 2), 16);
      int var3 = Integer.parseInt(var1.substring(2, 4), 16);
      int var4 = Integer.parseInt(var1.substring(4, 6), 16);
      int var5 = var1.length() == 8 ? Integer.parseInt(var1.substring(6, 8), 16) : 255;
      return rgb(var2, var3, var4, var5);
   }

   public static int currentTimeBlend(int var0, int var1, float var2) {
      return currentTimeBlend(var1, 0, var0, parseHex(var0, Mth.clamp(var2, 0.0F, 1.0F)));
   }

   public static int rgb(int var0, int var1, float var2) {
      var2 = Mth.clamp(var2, 0.0F, 1.0F);
      return rgb(
         HoverUtil.isHoveredPrecise(red(var0), red(var1), var2),
         HoverUtil.isHoveredPrecise(pulse(var0), pulse(var1), var2),
         HoverUtil.isHoveredPrecise(blue(var0), blue(var1), var2),
         HoverUtil.isHoveredPrecise(getAlpha(var0), getAlpha(var1), var2)
      );
   }

   public static int parseHex(int var0, float var1) {
      float[] var2 = rgb(var0);
      float[] var3 = Color.RGBtoHSB((int)(var2[0] * 255.0F), (int)(var2[1] * 255.0F), (int)(var2[2] * 255.0F), null);
      var3[2] = Mth.clamp(var3[2] * var1, 0.0F, 1.0F);
      return withAlpha(Color.HSBtoRGB(var3[0], var3[1], var3[2]), (int)(var2[3] * 255.0F));
   }

   public static int rgb(int var0, int var1, int var2, int var3) {
      return Mth.clamp(var3, 0, 255) << 24 | Mth.clamp(var0, 0, 255) << 16 | Mth.clamp(var1, 0, 255) << 8 | Mth.clamp(var2, 0, 255);
   }

   public static int blue(int var0) {
      return var0 & 0xFF;
   }

   public static int applyAlphaFactor(int var0, float var1) {
      return withAlpha(var0, (int)(Mth.clamp(var1, 0.0F, 1.0F) * 255.0F));
   }

   public static int pulse(int var0) {
      return var0 >> 8 & 0xFF;
   }

   public static int withAlpha(int var0, int var1) {
      return rgb(red(var0), pulse(var0), blue(var0), var1);
   }
}
