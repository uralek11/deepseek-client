package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FontDescription.Resource;
import org.joml.Matrix3x2fc;

public abstract class MsdfFont implements MinecraftAccess {
   private static final String MINECRAFT_SYMBOLS = "minecraft:symbols";
   private static final float[] emptyWidths = new float[0];
   protected final float scale;
   private float[] advanceWidths = emptyWidths;
   protected final float glyphSpacing;
   private final Map<Integer, List<Character>> glyphsByPage = new HashMap<>();
   protected volatile float lineHeight;
   protected final String fontId;
   protected volatile FontData fontData;
   private volatile boolean loadFailed = false;

   private float getAdvance(char var1) {
      float[] var2 = this.advanceWidths;
      if (var2 == emptyWidths) {
         if (this.drawString() == null) {
            return this.glyphSpacing;
         }

         var2 = this.advanceWidths;
      }

      return var1 < var2.length ? var2[var1] : this.glyphSpacing;
   }

   protected float drawString(float var1, float var2, String var3, float var4, float var5, float var6, float var7, boolean var8) {
      for (int var9 = 0; var9 < var3.length(); var9++) {
         var1 += this.drawString(var3.charAt(var9), var1, var2, var4, var5, var6, var7, var8);
      }

      return var1;
   }

   public float drawString(Component var1) {
      Component var2 = ChatNameHighlighter.replaceNameInText(var1);
      float[] var3 = new float[]{0.0F};
      boolean[] var4 = new boolean[]{false};
      var2.getVisualOrderText().accept((var3x, var4x, var5) -> {
         if (this.drawString(var4x.getFont(), var5, var4)) {
            return true;
         } else {
            String var6 = RankGlyphLookup.registerColoredGlyph(var4x.getFont());
            if (var6 != null) {
               var3[0] += this.drawString(var6);
               return true;
            } else {
               var3[0] += this.drawString(var5);
               return true;
            }
         }
      });
      return var3[0] - this.glyphSpacing;
   }

   protected float drawString(char var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      GlyphMetrics var8 = this.getGlyph(var1);
      if (var8 == null) {
         return this.glyphSpacing;
      } else if (var8.width != 0.0F && var8.height != 0.0F) {
         float var9 = this.scale;
         float var10 = var2 + var8.planeLeft * var9;
         float var11 = var3 + var8.planeTop * var9;
         float var12 = var10 + var8.width * var9;
         float var13 = var11 + var8.height * var9;
         MsdfFontShader.runBatch(var10, var11, var12, var13, var4, var5, var6, var7, var8.u0, var8.v0, var8.u1, var8.v1);
         return var8.advance * var9 + this.glyphSpacing;
      } else {
         return var8.advance * this.scale + this.glyphSpacing;
      }
   }

   protected MsdfFont(String var1, int var2, float var3) {
      this.fontId = var1;
      this.glyphSpacing = var3;
      this.scale = var2 * 0.5F;
      this.lineHeight = 0.0F;
   }

   protected final GlyphMetrics getGlyph(char var1) {
      FontData var2 = this.drawString();
      if (var2 == null) {
         return null;
      }

      GlyphMetrics[] var3 = var2.glyphMetrics;
      return var1 < var3.length ? var3[var1] : null;
   }

   protected final FontData drawString() {
      if (this.fontData != null) {
         return this.fontData;
      }

      if (this.loadFailed) {
         return null;
      }

      synchronized (this) {
         if (this.fontData != null) {
            return this.fontData;
         }

         if (this.loadFailed) {
            return null;
         }

         FontData var10000;
         try {
            FontData var2_2 = FontData.getOrLoad(this.fontId);
            this.lineHeight = var2_2.lineHeight * this.scale;
            GlyphMetrics[] var3 = var2_2.glyphMetrics;
            float[] var4 = new float[var3.length];

            for (int var5 = 0; var5 < var3.length; var5++) {
               GlyphMetrics var6 = var3[var5];
               var4[var5] = var6 != null ? var6.advance * this.scale + this.glyphSpacing : this.glyphSpacing;
            }

            this.advanceWidths = var4;

            for (char var5_2 = '!'; var5_2 <= '~'; var5_2++) {
               GlyphMetrics var6 = var5_2 < var3.length ? var3[var5_2] : null;
               if (var6 != null && !(var6.width <= 0.0F) && !(var6.height <= 0.0F)) {
                  int var7 = (int)Math.ceil(var6.advance * this.scale);
                  this.glyphsByPage.computeIfAbsent(var7, var0 -> new ArrayList<>()).add(var5_2);
               }
            }

            this.fontData = var2_2;
            var10000 = var2_2;
         } catch (Exception var2) {
            this.loadFailed = true;
            return null;
         }

         return var10000;
      }
   }

   public float getScale() {
      return this.scale;
   }

   public float drawString(Matrix3x2fc var1, Component var2, double var3, double var5, int var7) {
      FontData var8 = this.drawString();
      if (var8 == null) {
         return 0.0F;
      }

      Component var9 = ChatNameHighlighter.replaceNameInText(var2);
      float var10 = (float)var3;
      float[] var11 = new float[]{var10};
      float var12 = (float)var5;
      int var13 = var7 >>> 24 & 0xFF;
      int var14 = var7 & 16777215;
      boolean[] var15 = new boolean[]{false};
      MsdfFontShader.drawText(
         var1,
         var8.textureId,
         () -> var9.getVisualOrderText()
            .accept(
               (var6x, var7x, var8x) -> {
                  if (this.drawString(var7x.getFont(), var8x, var15)) {
                     return true;
                  }

                  int var9x = var7x.getColor() != null ? var7x.getColor().getValue() & 16777215 : var14;
                  int var10x = var13 << 24 | var9x;
                  float var11x = ColorUtil.red(var10x) / 255.0F;
                  float var12x = ColorUtil.pulse(var10x) / 255.0F;
                  float var13x = ColorUtil.blue(var10x) / 255.0F;
                  float var14x = var13 / 255.0F;
                  String var15x = RankGlyphLookup.registerColoredGlyph(var7x.getFont());
                  if (var15x != null) {
                     int var16 = RankGlyphLookup.registerColoredGlyph(var7x.getFont(), var10x);
                     var11[0] = this.drawString(
                        var11[0],
                        var12,
                        var15x,
                        ColorUtil.red(var16) / 255.0F,
                        ColorUtil.pulse(var16) / 255.0F,
                        ColorUtil.blue(var16) / 255.0F,
                        var14x,
                        var7x.isObfuscated()
                     );
                     return true;
                  }

                  String var16_2 = RankGlyphLookup.getGlyph(var8x);
                  if (var16_2 == null) {
                     var11[0] += this.drawString((char)var8x, var11[0], var12, var11x, var12x, var13x, var14x, var7x.isObfuscated());
                     return true;
                  }

                  int var17 = var16_2.length();

                  for (int var18 = 0; var18 < var17; var18++) {
                     int var19 = RankGlyphLookup.registerColoredGlyph(var8x, var18, var17, var14x);
                     var11[0] += this.drawString(
                        var16_2.charAt(var18),
                        var11[0],
                        var12,
                        ColorUtil.red(var19) / 255.0F,
                        ColorUtil.pulse(var19) / 255.0F,
                        ColorUtil.blue(var19) / 255.0F,
                        ColorUtil.getAlpha(var19) / 255.0F,
                        var7x.isObfuscated()
                     );
                  }

                  return true;
               }
            )
      );
      return var11[0] - var10;
   }

   private float drawString(int var1) {
      String var2 = RankGlyphLookup.getGlyph(var1);
      if (var2 == null) {
         return this.getAdvance((char)var1);
      }

      float var3 = 0.0F;

      for (int var4 = 0; var4 < var2.length(); var4++) {
         var3 += this.getAdvance(var2.charAt(var4));
      }

      return var3;
   }

   private boolean drawString(FontDescription var1, int var2, boolean[] var3) {
      if (var1 instanceof Resource var4 && var4.id().toString().equals(MINECRAFT_SYMBOLS)) {
         var3[0] = true;
         return true;
      } else if (var3[0]) {
         var3[0] = false;
         return var2 == 32;
      } else {
         return false;
      }
   }

   public String getFontId() {
      return this.fontId;
   }

   private float drawString(String var1) {
      float var2 = 0.0F;

      for (int var3 = 0; var3 < var1.length(); var3++) {
         var2 += this.getAdvance(var1.charAt(var3));
      }

      return var2;
   }

   public float getGlyphSpacing() {
      return this.glyphSpacing;
   }

   public float getStringWidth(String var1) {
      var1 = ChatNameHighlighter.highlightText(var1);
      float var2 = 0.0F;
      int var3 = 0;

      while (var3 < var1.length()) {
         int var4 = var1.codePointAt(var3);
         var2 += this.drawString(var4);
         var3 += Character.charCount(var4);
      }

      return var2 - this.glyphSpacing;
   }

   protected float drawString(float var1, float var2, String var3, float var4, float var5, float var6, float var7) {
      return this.drawString(var1, var2, var3, var4, var5, var6, var7, false);
   }

   protected float drawString(char var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
      if (var8 && !Character.isWhitespace(var1) && !Character.isSpaceChar(var1)) {
         GlyphMetrics var9 = this.getGlyph(var1);
         if (var9 != null && !(var9.width <= 0.0F) && !(var9.height <= 0.0F)) {
            List<Character> var10 = this.glyphsByPage.get((int)Math.ceil(var9.advance * this.scale));
            if (var10 != null && !var10.isEmpty()) {
               char var11 = var10.get(ThreadLocalRandom.current().nextInt(var10.size()));
               float var12 = var9.advance * this.scale + this.glyphSpacing;
               float var13 = (var12 - this.getAdvance(var11)) * 0.5F;
               this.drawString(var11, var2 + var13, var3, var4, var5, var6, var7);
               return var12;
            } else {
               return this.drawString(var1, var2, var3, var4, var5, var6, var7);
            }
         } else {
            return this.drawString(var1, var2, var3, var4, var5, var6, var7);
         }
      } else {
         return this.drawString(var1, var2, var3, var4, var5, var6, var7);
      }
   }

   public float drawString(Matrix3x2fc var1, String var2, double var3, double var5, int var7) {
      FontData var8 = this.drawString();
      if (var8 == null) {
         return 0.0F;
      }

      String var9 = ChatNameHighlighter.highlightText(var2);
      float var10 = ColorUtil.red(var7) / 255.0F;
      float var11 = ColorUtil.pulse(var7) / 255.0F;
      float var12 = ColorUtil.blue(var7) / 255.0F;
      float var13 = ColorUtil.getAlpha(var7) / 255.0F;
      float var14 = (float)var3;
      float[] var15 = new float[]{var14};
      MsdfFontShader.drawText(var1, var8.textureId, () -> var15[0] = this.drawString(var14, (float)var5, var9, var10, var11, var12, var13));
      return var15[0] - var14;
   }

   public float getLineHeight() {
      if (this.lineHeight == 0.0F) {
         this.drawString();
      }

      return this.lineHeight != 0.0F ? this.lineHeight : this.scale;
   }
}
