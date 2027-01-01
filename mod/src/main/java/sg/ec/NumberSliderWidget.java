package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

public class NumberSliderWidget extends SettingElement {
   private static final float KNOB_SIZE = 5.5F;
   private boolean dragging = false;
   private float animatedFill = -1.0F;
   private final AnimatedFont.TextFadeState valueTextState = new AnimatedFont.TextFadeState();
   private static final float TRACK_OFFSET_Y = 12.5F;
   private final NumberSetting setting;
   private static final float TRACK_HEIGHT = 3.5F;
   private static final float TRACK_CORNER_RADIUS = 0.5F;

   @Override
   public boolean mouseReleased(MouseButtonEvent var1, double var2, double var4) {
      if (!this.dragging) {
         return false;
      }

      Vec2 var6 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      this.applyDragValue(var6.x, this.getX() + 12.5F, this.getWidth() - 26.5F);
      return true;
   }

   public NumberSetting getSetting() {
      return this.setting;
   }

   private String formatValue(float var1) {
      float var2 = this.setting.step;
      if (var2 >= 1.0F && var2 == (int)var2) {
         return String.valueOf(Math.round(var1));
      }

      String var3 = String.valueOf(var2);
      int var4 = var3.indexOf(46);
      int var5 = var4 < 0 ? 1 : var3.substring(var4 + 1).replaceAll("0+$", "").length();
      return String.format("%." + Math.max(1, var5) + "f", var1);
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      float var4 = this.getX() + 12.0F;
      float var5 = this.getWidth() - 24.0F;
      float var6 = this.getY() + 12.5F;
      boolean var7 = var3.x >= var4 - 2.0F && var3.x <= var4 + var5 + 2.0F && var3.y >= var6 - 3.0F && var3.y <= var6 + 3.5F + 3.0F;
      if (var1.button() == 2) {
         if (!var7) {
            return false;
         }

         DeepSeekClient.getInstance().getConfigManager().resetSetting(this.setting);
         return true;
      } else if (var1.button() != 0) {
         return false;
      } else if (var7) {
         this.dragging = true;
         this.applyDragValue(var3.x, var4, var5);
         return true;
      } else {
         return false;
      }
   }

   public boolean isDragging() {
      return this.dragging;
   }

   @Override
   public boolean mouseReleased(double var1, double var3, double var5, double var7) {
      boolean var9 = KeyName.isKeyDown(341) || KeyName.isKeyDown(345);
      if (var9 && this.containsPoint((float)var1, (float)var3)) {
         float var10 = Mth.clamp(this.setting.get() + (float)var7 * this.setting.step, this.setting.min, this.setting.max);
         this.setting.setClamped(HoverUtil.roundToStep(var10, this.setting.step));
         return true;
      } else {
         return false;
      }
   }

   public float getAnimatedFill() {
      return this.animatedFill;
   }

   public AnimatedFont.TextFadeState formatValue() {
      return this.valueTextState;
   }

   public NumberSliderWidget(NumberSetting var1) {
      this.setting = var1;
      this.setHeight(20.5F);
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = FontManager.animatedFont[14];
      AnimatedFont var6 = FontManager.animatedFont[13];
      float var7 = this.getX() + 12.0F;
      float var8 = this.getX() + this.getWidth() - 5.0F;
      float var9 = var8 - 7.0F;
      int var10 = ThemeColor.SETTING_TEXT.applyAlpha(var4);
      boolean var11 = this.containsPoint(var2, var3);
      var5.drawComponent(var1, this.setting.getName(), var7, this.getY(), var9 - var7 - 25.0F, var10, var11, this.getFont());
      float var12 = var7;
      float var13 = this.getWidth() - 24.0F;
      float var14 = this.getY() + 12.5F;
      float var15 = this.setting.min;
      float var16 = this.setting.max;
      float var17 = this.setting.get();
      float var18 = var16 > var15 ? var13 * Mth.clamp((var17 - var15) / (var16 - var15), 0.0F, 1.0F) : 0.0F;
      if (this.animatedFill < 0.0F) {
         this.animatedFill = var18;
      }

      this.animatedFill = HoverUtil.lerp(this.animatedFill, var18, 20.0F);
      RoundedRectShader.drawBlurRectUniformDefault(var12, var14, var13, 3.5F, 0.5F, ThemeColor.SLIDER_TRACK.applyAlpha(var4));
      if (this.animatedFill > 0.0F) {
         RoundedRectShader.drawBlurRectUniformDefault(var12, var14, this.animatedFill, 3.5F, 0.5F, ThemeColor.SLIDER_FILL.applyAlpha(var4));
      }

      float var19 = var12 + this.animatedFill - 2.75F;
      float var20 = var14 + 1.75F - 2.75F;
      RoundedRectShader.drawBlurRectUniformDefault(var19, var20, 5.5F, 5.5F, 1.5F, ThemeColor.SLIDER_KNOB.applyAlpha(var4));
      String var21 = this.formatValue(var17);
      float var22 = var6.getStringWidth(var21);
      var6.drawComponent(var1, var21, var9, this.getY() + 0.5F, var10, var22 + 4.0F, this.valueTextState);
      this.setHeight(20.5F);
   }

   @Override
   public boolean isVisible() {
      return this.setting.isVisible();
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent var1) {
      if (this.dragging) {
         this.dragging = false;
         return true;
      } else {
         return false;
      }
   }

   private void applyDragValue(float var1, float var2, float var3) {
      float var4 = Mth.clamp((var1 - var2) / var3, 0.0F, 1.0F);
      this.setting.setClamped(this.setting.min + var4 * (this.setting.max - this.setting.min));
   }
}
