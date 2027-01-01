package sg.ec;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class TextRenderer {
   private static final String WHITESPACE_REGEX = "\\s+";

   public static List<String> wrapText(String var0, float var1, int var2) {
      List<String> var3 = new ArrayList<>();
      String var4 = "";

      for (String var8 : var0.split(WHITESPACE_REGEX)) {
         String var9 = var4.isEmpty() ? var8 : var4 + " " + var8;
         if (!var4.isEmpty() && FontManager.animatedFont[var2].getStringWidth(var9) > var1) {
            var3.add(truncateText(var4, var1, var2));
            var4 = var8;
         } else {
            var4 = var9;
         }
      }

      if (!var4.isEmpty()) {
         var3.add(truncateText(var4, var1, var2));
      }

      return var3;
   }

   public static void drawText(GuiGraphicsExtractor var0, String var1, float var2, float var3, int var4, int var5, float var6) {
      FontManager.animatedFont[var4].drawComponent(var0, var1, var2, var3, drawText(var5, 1.0F, var6));
   }

   public static String truncateText(String var0, float var1, int var2) {
      if (var0.isEmpty()) {
         return var0;
      }

      AnimatedFont var3 = FontManager.animatedFont[var2];
      if (var3.getStringWidth(var0) <= var1) {
         return var0;
      }

      while (!var0.isEmpty() && var3.getStringWidth(var0 + "...") > var1) {
         var0 = var0.substring(0, var0.offsetByCodePoints(var0.length(), -1));
      }

      return var0 + "...";
   }

   public static void drawText(GuiGraphicsExtractor var0, String var1, String var2, float var3, float var4, float var5, float var6) {
      float var7 = FontManager.animatedFont[15].getStringWidth(var2);
      boolean var8 = FontManager.animatedFont[15].getStringWidth(var1) + var7 + 9.0F <= var5;
      drawText(var0, truncateText(var1, var8 ? var5 - var7 - 9.0F : var5, 15), var3, var4, 15, GuiTheme.getInactiveText(), var6);
      if (var8) {
         drawRightAlignedText(var0, var2, var3 + var5, var4, 15, GuiTheme.getDimmedText(), var6);
      }
   }

   public static void drawText(GuiGraphicsExtractor var0, String var1, float var2, float var3, int var4, int var5, float var6, float var7) {
      IconGlyphs.drawGlyph(var0, var1, var2, var3, var4, drawText(var5, var6, var7));
   }

   public static void drawRightAlignedText(GuiGraphicsExtractor var0, String var1, float var2, float var3, int var4, int var5, float var6) {
      drawText(var0, var1, var2 - FontManager.animatedFont[var4].getStringWidth(var1), var3, var4, var5, var6);
   }

   public static void drawSeparator(float var0, float var1, float var2, float var3) {
      RoundedRectShader.drawBlurRectUniformDefault(var0, var1, var2, 0.5F, drawText(GuiTheme.getOutline(), 1.0F, var3));
   }

   public static int drawText(int var0, float var1, float var2) {
      return ColorUtil.applyAlphaFactor(var0, Math.clamp(var2 * var1, 0.0F, 1.0F));
   }

   private TextRenderer() {
   }

   public static boolean drawRightAlignedText(float var0, float var1, float var2, float var3, float var4, float var5) {
      return var0 >= var2 && var0 <= var2 + var4 && var1 >= var3 && var1 <= var3 + var5;
   }
}
