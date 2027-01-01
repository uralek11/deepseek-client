package sg.ec;

import java.util.HashMap;
import java.util.Map;

public final class FontData {
   private static final Map<String, FontData> fontCache = new HashMap<>();
   public final GlyphMetrics[] glyphMetrics;
   public final String fontName;
   public final float lineHeight;
   public final int textureId;

   private FontData(String var1, FontAtlas var2) {
      this.fontName = var1;
      this.glyphMetrics = var2.glyphMetrics;
      this.lineHeight = var2.lineHeight;
      this.textureId = MsdfFontShader.drawText(var2.bufferedImage);
   }

   public static FontData getOrLoad(String var0) {
      FontData var1 = fontCache.get(var0);
      if (var1 != null) {
         return var1;
      }

      FontData var2 = new FontData(var0, MsdfFontLoader.loadFontAtlas(var0));
      fontCache.put(var0, var2);
      return var2;
   }
}
