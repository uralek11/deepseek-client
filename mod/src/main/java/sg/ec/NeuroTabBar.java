package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class NeuroTabBar {
   private static final String UE101 = "\ue101";
   private static final String RECORDING = "Запись";
   private static final String[] TAB_LABELS = new String[]{RECORDING, NeuroTabBar.TRAINING, NeuroTabBar.MODELS};
   private static final String[] STRING_TABLE = new String[]{NeuroTabBar.UE100, UE101, NeuroTabBar.UE102};
   private final Animation indicatorAnimation = new Animation(0.0F, 5.0F, Easing.easeOutCubic);
   private float x;
   private float width;
   private final Animation[] selectionAnimations;
   private static final String UE100 = "\ue100";
   private static final String UE102 = "\ue102";
   private static final String MODELS = "Модели";
   private final Animation[] animation = createAnimations(3);
   private float y;
   private static final String TRAINING = "Обучение";

   public NeuroTabBar() {
      this.selectionAnimations = createAnimations(3);
   }

   public void setBounds(float var1, float var2, float var3) {
      this.x = var1;
      this.y = var2;
      this.width = var3;
   }

   private static Animation[] createAnimations(int var0) {
      Animation[] var1 = new Animation[var0];

      for (int var2 = 0; var2 < var0; var2++) {
         var1[var2] = new Animation(0.0F, 7.0F, Easing.easeOutSine);
      }

      return var1;
   }

   public void selectTab(int var1) {
      this.indicatorAnimation.snapTo(var1);
      this.selectionAnimations[var1].snapTo(1.0F);
   }

   public void createAnimations(GuiGraphicsExtractor var1, float var2, float var3, int var4, boolean var5, float var6) {
      float var7 = (this.width - 20.0F) / 3.0F;

      for (int var8 = 0; var8 < 3; var8++) {
         float var9 = this.x + 10.0F + var7 * var8;
         boolean var10 = var5 && TextRenderer.drawRightAlignedText(var2, var3, var9, this.y + 33.0F, var7, 28.0F);
         this.animation[var8].update(var10 ? 1.0F : 0.0F);
         this.selectionAnimations[var8].update(var4 == var8 ? 1.0F : 0.0F);
         float var11 = this.selectionAnimations[var8].getValue();
         RoundedRectShader.drawBlurRectUniformDefault(
            var9, this.y + 36.0F, var7, 22.0F, 4.0F, TextRenderer.drawText(GuiTheme.getModuleBackground(), 0.8F * this.animation[var8].getValue(), var6)
         );
         int var12 = ColorUtil.rgb(GuiTheme.getInactiveText(), GuiTheme.getHeaderText(), var11);
         String var13 = TextRenderer.truncateText(TAB_LABELS[var8], var7 - 26.0F, 14);
         float var14 = FontManager.animatedFont[14].getStringWidth(var13) + 19.0F;
         float var15 = var9 + (var7 - var14) / 2.0F;
         TextRenderer.drawText(
            var1, STRING_TABLE[var8], var15 + 6.0F, this.y + 47.0F, 12, ColorUtil.rgb(GuiTheme.getInactiveText(), GuiTheme.drawBackground(), var11), 1.0F, var6
         );
         TextRenderer.drawText(var1, var13, var15 + 19.0F, this.y + 42.5F, 14, var12, var6);
         CursorManager.requestHand(var10);
      }

      RoundedRectShader.drawBlurRectUniformDefault(
         this.x + 18.0F + var7 * this.indicatorAnimation.getValue(),
         this.y + 61.0F,
         var7 - 16.0F,
         1.5F,
         0.75F,
         TextRenderer.drawText(GuiTheme.drawBackground(), 1.0F, var6)
      );
      TextRenderer.drawSeparator(this.x + 14.0F, this.y + 63.0F, this.width - 28.0F, var6);
   }

   public int createAnimations(float var1, float var2) {
      return !TextRenderer.drawRightAlignedText(var1, var2, this.x + 10.0F, this.y + 33.0F, this.width - 20.0F, 28.0F)
         ? -1
         : Math.min(2, (int)((var1 - this.x - 10.0F) / ((this.width - 20.0F) / 3.0F)));
   }

   public void setIndicatorTarget(int var1) {
      this.indicatorAnimation.update(var1);
   }
}
