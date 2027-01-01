package sg.ec;

import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fc;

public final class AnimatedFont extends MsdfFont {
   public float drawComponent(GuiGraphicsExtractor var1, Component var2, double var3, double var5, int var7) {
      float[] var8 = RoundedRectShader.drawGlowRectCorners((float)var3, (float)var5);
      return this.drawString(var1.pose(), var2, var8[0], var8[1], var7);
   }

   private void drawComponent(Matrix3x2fc var1, String var2, double var3, double var5, int var7, int var8, float var9, int var10, float var11) {
      FontData var12 = this.drawString();
      if (var12 != null) {
         String var13 = ChatNameHighlighter.highlightText(var2);
         float[] var14 = new float[]{(float)var3};
         float var15 = (float)var5;
         long var16 = System.currentTimeMillis();
         MsdfFontShader.drawText(var1, var12.textureId, () -> {
            for (int var11x = 0; var11x < var13.length(); var11x++) {
               int var12x = ColorUtil.rgb(var16, var10, (int)(var11x * var11), var7, var8);
               float var13x = ColorUtil.red(var12x) / 255.0F;
               float var14x = ColorUtil.pulse(var12x) / 255.0F;
               float var15x = ColorUtil.blue(var12x) / 255.0F;
               var14[0] += this.drawString(var13.charAt(var11x), var14[0], var15, var13x, var14x, var15x, var9);
            }
         });
      }
   }

   private void drawComponent(Matrix3x2fc var1, Component var2, double var3, double var5, int var7, int var8, float var9, int var10, float var11) {
      FontData var12 = this.drawString();
      if (var12 != null) {
         Component var13 = ChatNameHighlighter.replaceNameInText(var2);
         float var14 = (float)var5;
         float[] var15 = new float[]{(float)var3};
         long var16 = System.currentTimeMillis();
         int[] var18 = new int[]{0};
         MsdfFontShader.drawText(var1, var12.textureId, () -> var13.getVisualOrderText().accept((var11xx, var12x, var13x) -> {
            int var14x = ColorUtil.rgb(var16, var10, (int)(var18[0] * var11), var7, var8);
            float var15x = ColorUtil.red(var14x) / 255.0F;
            float var16x = ColorUtil.pulse(var14x) / 255.0F;
            float var17 = ColorUtil.blue(var14x) / 255.0F;
            var15[0] += this.drawString((char)var13x, var15[0], var14, var15x, var16x, var17, var9, var12x.isObfuscated());
            var18[0]++;
            return true;
         }));
      }
   }

   public float drawComponent(GuiGraphicsExtractor var1, String var2, double var3, double var5, int var7, float var8) {
      float[] var9 = RoundedRectShader.drawGlowRectCorners((float)var3, (float)var5);
      return this.drawComponent(var1.pose(), var2, var9[0], var9[1], var7, var8);
   }

   public void drawComponent(
      GuiGraphicsExtractor var1, String var2, double var3, double var5, float var7, int var8, boolean var9, AnimatedFont.TextScrollState var10
   ) {
      float[] var11 = RoundedRectShader.drawGlowRectCorners((float)var3, (float)var5);
      this.drawComponent(var1.pose(), var2, var11[0], var11[1], var7, var8, var9, var10);
   }

   public void drawComponent(GuiGraphicsExtractor var1, String var2, double var3, double var5, int var7, float var8, AnimatedFont.TextFadeState var9) {
      if (!Objects.equals(var2, var9.currentText)) {
         var9.previousText = var9.currentText;
         var9.currentText = var2;
         if (var9.previousText != null) {
            var9.fadeAnimation.snapTo(0.0F);
         }
      }

      var9.fadeAnimation.update(1.0F);
      float var10 = var9.fadeAnimation.getValue();
      float var11 = this.getLineHeight();
      float var12 = ColorUtil.getAlpha(var7) / 255.0F;
      float[] var13 = RoundedRectShader.drawGlowRectCorners((float)var3, (float)var5);
      ScissorStack.push(var13[0] - var8, var13[1] - 0.5F, var8 + 1.0F, var11 + 1.0F);
      float var14 = var12 * Math.clamp((var10 - 0.4F) / 0.6F, 0.0F, 1.0F);
      double var15 = var13[0] - this.getStringWidth(var2);
      double var17 = var13[1] - var11 * (1.0F - var10);
      this.drawString(var1.pose(), var2, var15, var17, ColorUtil.applyAlphaFactor(var7, var14));
      if (var9.previousText != null && var10 < 1.0F) {
         float var19 = var12 * Math.max(0.0F, 1.0F - var10 / 0.45F);
         double var20 = var13[0] - this.getStringWidth(var9.previousText);
         double var22 = var13[1] + var11 * var10;
         this.drawString(var1.pose(), var9.previousText, var20, var22, ColorUtil.applyAlphaFactor(var7, var19));
      }

      ScissorStack.pop();
   }

   public AnimatedFont(String var1, int var2, float var3) {
      super(var1, var2, var3);
   }

   public void drawComponent(Matrix3x2fc var1, String var2, double var3, double var5, float var7, int var8, boolean var9, AnimatedFont.TextScrollState var10) {
      float var11 = this.getStringWidth(var2);
      float var12 = this.getLineHeight();
      ScissorStack.push(var3, var5 - 1.0, var7, var12 + 3.0F);
      long var13 = System.currentTimeMillis();
      float var15 = 40.0F;
      float var16 = var11 + 10.0F;
      float var17 = var16 / var15 * 1000.0F;
      float var18 = 600.0F;
      float var19 = var17 + var18;
      float var20 = 0.0F;
      boolean var21 = var11 > var7;
      if (var21) {
         if (var9 && !var10.isScrolling) {
            var10.scrollStartMillis = var13;
            var10.isScrolling = true;
         }

         if (var10.isScrolling) {
            long var22 = var13 - var10.scrollStartMillis;
            if ((float)var22 < var19) {
               var20 = (float)var22 < var17 ? (float)var22 / 1000.0F * var15 : 0.0F;
            } else {
               var10.isScrolling = false;
            }
         }
      }

      this.drawString(var1, var2, var3 - var20, var5, var8);
      if (var21 && var20 > 0.0F) {
         this.drawString(var1, var2, var3 - var20 + var11 + 10.0, var5, var8);
      }

      ScissorStack.pop();
   }

   public float drawComponent(Matrix3x2fc var1, String var2, double var3, double var5, int var7, float var8) {
      FontData var9 = this.drawString();
      if (var9 == null) {
         return 0.0F;
      }

      String var10 = ChatNameHighlighter.highlightText(var2);
      float var11 = ColorUtil.red(var7) / 255.0F;
      float var12 = ColorUtil.pulse(var7) / 255.0F;
      float var13 = ColorUtil.blue(var7) / 255.0F;
      float var14 = ColorUtil.getAlpha(var7) / 255.0F;
      float var15 = GuiScaleHelper.getScale();
      float var16 = Math.max(0.001F, var8 * var15);
      float var17 = (float)((var3 + var8) * var15);
      float var18 = (float)var3;
      float[] var19 = new float[]{var18};
      MsdfFontShader.drawText(var1, var9.textureId, true, var17, var16, () -> var19[0] = this.drawString(var18, (float)var5, var10, var11, var12, var13, var14));
      return var19[0] - var18;
   }

   public float drawComponent(GuiGraphicsExtractor var1, String var2, double var3, double var5, int var7) {
      float[] var8 = RoundedRectShader.drawGlowRectCorners((float)var3, (float)var5);
      return this.drawString(var1.pose(), var2, var8[0], var8[1], var7);
   }

   public void drawComponent(GuiGraphicsExtractor var1, String var2, double var3, double var5, int var7, int var8, float var9, int var10, float var11) {
      float[] var12 = RoundedRectShader.drawGlowRectCorners((float)var3, (float)var5);
      this.drawComponent(var1.pose(), var2, var12[0], var12[1], var7, var8, var9, var10, var11);
   }

   public void drawComponent(GuiGraphicsExtractor var1, Component var2, double var3, double var5, int var7, int var8, float var9, int var10, float var11) {
      float[] var12 = RoundedRectShader.drawGlowRectCorners((float)var3, (float)var5);
      this.drawComponent(var1.pose(), var2, var12[0], var12[1], var7, var8, var9, var10, var11);
   }

   public static class TextFadeState {
      public String previousText;
      public final Animation fadeAnimation;
      public String currentText = null;

      public TextFadeState() {
         this.previousText = null;
         this.fadeAnimation = new Animation(1.0F, 5.0F);
      }
   }

   public static class TextScrollState {
      public long scrollStartMillis;
      public boolean isScrolling = false;

      public TextScrollState() {
         this.scrollStartMillis = 0L;
      }
   }
}
