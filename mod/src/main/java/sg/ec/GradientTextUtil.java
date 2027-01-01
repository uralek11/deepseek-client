package sg.ec;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class GradientTextUtil {
   public static MutableComponent applyGradient(String var0, int var1, int var2) {
      MutableComponent var3 = Component.literal("");
      if (var0 != null && !var0.isEmpty()) {
         int var4 = var0.length();

         for (int var5 = 0; var5 < var4; var5++) {
            char var6 = var0.charAt(var5);
            float var7 = var4 == 1 ? 0.0F : (float)var5 / (var4 - 1);
            int var8 = ColorUtil.rgb(var2, var1, var7);
            MutableComponent var9 = Component.literal(String.valueOf(var6));
            var9.setStyle(Style.EMPTY.withColor(var8));
            var3.append(var9);
         }

         return var3;
      } else {
         return var3;
      }
   }

   public static MutableComponent applyGradient(String var0, int var1, int var2, int var3) {
      MutableComponent var4 = Component.literal("");
      if (var0 != null && !var0.isEmpty()) {
         int var5 = var0.length();

         for (int var6 = 0; var6 < var5; var6++) {
            char var7 = var0.charAt(var6);
            int var8 = ColorUtil.currentTimeBlend(var3, var6, var1, var2);
            MutableComponent var9 = Component.literal(String.valueOf(var7));
            var9.setStyle(Style.EMPTY.withColor(var8));
            var4.append(var9);
         }

         return var4;
      } else {
         return var4;
      }
   }

   public static MutableComponent applyGradient(String var0, int var1, int var2, int var3, float var4) {
      MutableComponent var5 = Component.literal("");
      if (var0 != null && !var0.isEmpty()) {
         int var6 = var0.length();

         for (int var7 = 0; var7 < var6; var7++) {
            char var8 = var0.charAt(var7);
            int var9 = (int)(var7 * var4);
            int var10 = ColorUtil.currentTimeBlend(var3, var9, var1, var2);
            MutableComponent var11 = Component.literal(String.valueOf(var8));
            var11.setStyle(Style.EMPTY.withColor(var10));
            var5.append(var11);
         }

         return var5;
      } else {
         return var5;
      }
   }
}
