package sg.ec;

public final class GlyphMetrics {
   public final float u0;
   public final float planeLeft;
   public final float v0;
   public final float v1;
   public final float planeTop;
   public final float u1;
   public final float advance;
   public final float width;
   public final float height;

   public static GlyphMetrics empty(float var0) {
      return new GlyphMetrics(0.0F, 0.0F, 0.0F, 0.0F, var0, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public GlyphMetrics(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      this.width = var1;
      this.height = var2;
      this.planeLeft = var3;
      this.planeTop = var4;
      this.advance = var5;
      this.u0 = var6;
      this.v0 = var7;
      this.u1 = var8;
      this.v1 = var9;
   }
}
