package sg.ec;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class ModelStatusOverlay {
   private float tooltipX;
   private static final String FAILED = "не удалось";
   private float tooltipWidth;
   private float panelX;
   private float panelY;
   private float width;
   private final Animation expandAnimation = new Animation(0.0F, 7.0F, Easing.easeOutSine);
   private static final String SELECT_MODEL = "Выбери модель";
   private static final String ERROR_PATTERN = "ошиб";
   private float height;
   private static final String NO_MODEL_SELECTED = "Модель не выбрана";

   public void render(GuiGraphicsExtractor var1, float var2, float var3, String var4, String var5, boolean var6, boolean var7, float var8) {
      float var9 = this.panelY + this.height - 22.0F;
      TextRenderer.drawSeparator(this.panelX + 14.0F, var9 - 4.0F, this.width - 28.0F, var8);
      String var10 = var5.isEmpty() ? var4 : var5;
      if (var10.startsWith(SELECT_MODEL)) {
         var10 = NO_MODEL_SELECTED;
      }

      String var11 = var10.toLowerCase(Locale.ROOT);
      int var12 = var5.isEmpty() && !var6 && !var11.contains(ERROR_PATTERN) && !var11.startsWith(FAILED) ? GuiTheme.getInactiveText() : -1602420;
      TextRenderer.drawText(var1, TextRenderer.truncateText(var10, this.width - 62.0F, 13), this.panelX + 14.0F, var9 + 4.0F, 14, var12, var8);
      TextRenderer.drawRightAlignedText(var1, "Esc", this.panelX + this.width - 14.0F, var9 + 4.0F, 14, GuiTheme.getDimmedText(), var8);
      this.expandAnimation
         .update(
            var7
                  && FontManager.animatedFont[13].getStringWidth(var10) > this.width - 62.0F
                  && TextRenderer.drawRightAlignedText(var2, var3, this.panelX + 12.0F, var9, this.width - 50.0F, 22.0F)
               ? 1.0F
               : 0.0F
         );
      if (this.expandAnimation.getValue() > 0.001F) {
         var8 *= this.expandAnimation.getValue();
         List<String> var14 = TextRenderer.wrapText(var10, this.tooltipWidth - 18.0F, 12);
         float var15 = Math.min(6, var14.size()) * 11 + 16;
         float var16 = var9 - var15 - 7.0F;
         RoundedRectShader.drawBlurRectUniformDefault(
            this.tooltipX, var16, this.tooltipWidth, var15, 4.0F, TextRenderer.drawText(GuiTheme.getModuleBackground(), 1.0F, var8)
         );

         for (int var17 = 0; var17 < Math.min(6, var14.size()); var17++) {
            TextRenderer.drawText(var1, var14.get(var17), this.tooltipX + 9.0F, var16 + 8.0F + 11 * var17, 12, var12, var8);
         }
      }
   }

   public void setBounds(float var1, float var2, float var3, float var4, float var5) {
      this.panelX = var1;
      this.panelY = var2;
      this.width = var3;
      this.height = var4;
      this.tooltipX = var5;
      this.tooltipWidth = var3 - 28.0F;
   }
}
