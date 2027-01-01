package sg.ec;

import java.awt.image.BufferedImage;

public final class FontAtlas {
   public final int height;
   public final float lineHeight;
   public final BufferedImage bufferedImage;
   public final int width;
   public final GlyphMetrics[] glyphMetrics;

   public FontAtlas(int var1, int var2, float var3, GlyphMetrics[] var4, BufferedImage var5) {
      this.width = var1;
      this.height = var2;
      this.lineHeight = var3;
      this.glyphMetrics = var4;
      this.bufferedImage = var5;
   }
}
