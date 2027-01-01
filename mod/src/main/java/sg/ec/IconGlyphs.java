package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class IconGlyphs {
   public static final String UE103 = "\ue103";
   public static final String UE108 = "\ue108";
   public static final String UE107 = "\ue107";
   public static final String UE101 = "\ue101";
   public static final String UE109 = "\ue109";
   public static final String UE100 = "\ue100";
   public static final String UE104 = "\ue104";
   public static final String UE106 = "\ue106";
   public static final String UE102 = "\ue102";
   public static final String UE105 = "\ue105";

   private IconGlyphs() {
   }

   public static void drawGlyph(GuiGraphicsExtractor var0, String var1, float var2, float var3, int var4, int var5) {
      FontManager.trainedIcons[var4 * 2].drawComponent(var0, var1, var2 - var4 / 2.0F, var3 - var4 / 2.0F, var5);
   }
}
