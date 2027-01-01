package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.phys.Vec2;

public class IntSliderElement extends SettingElement {
   private static final float COLOR_PREVIEW_SIZE = 8.0F;
   private static final float ELEMENT_HEIGHT = 13.0F;
   private static final float COLOR_PREVIEW_ROUNDING = 2.0F;
   private final ColorPickerWidget colorPicker = new ColorPickerWidget();
   private final IntSetting setting;

   @Override
   public void close() {
      this.colorPicker.closeImmediately();
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      if (var1.button() == 2) {
         if (!this.containsPoint(var3.x, var3.y)) {
            return false;
         }

         DeepSeekClient.getInstance().getConfigManager().resetSetting(this.setting);
         return true;
      } else {
         float var4 = this.getX() + this.getWidth() - 5.0F - 8.0F - 7.0F;
         float var5 = this.getY() + 2.5F + 0.5F;
         if (!HoverUtil.isHovered(var3.x, var3.y, var4, var5, 8.0F, 8.0F)) {
            return false;
         } else if (var1.button() != 0) {
            return false;
         } else if (this.colorPicker.isOpen()) {
            this.colorPicker.close();
            return true;
         } else {
            this.colorPicker.open(var4, var5 + 8.0F + 2.0F, this.setting);
            return true;
         }
      }
   }

   public ColorPickerWidget getColorPicker() {
      return this.colorPicker;
   }

   @Override
   public boolean handleMouseScrolled(double var1, double var3, double var5, double var7) {
      if (this.colorPicker.isOpen()) {
         this.colorPicker.close();
      }

      return false;
   }

   @Override
   public boolean isPointHovered(float var1, float var2) {
      float var3 = this.getX() + this.getWidth() - 5.0F - 8.0F - 7.0F;
      float var4 = this.getY() + 2.5F + 0.5F;
      return HoverUtil.isHovered(var1, var2, var3, var4, 8.0F, 8.0F) || this.colorPicker.isMouseOver(var1, var2);
   }

   public IntSetting getSetting() {
      return this.setting;
   }

   @Override
   public void renderOverlay(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      this.colorPicker.updateOpenAnimation();
      if (this.colorPicker.isOpen() || this.colorPicker.getOpenAnimation().getValue() > 0.01F) {
         this.colorPicker.render(var1, var2, var3, var4);
      }
   }

   public IntSliderElement(IntSetting var1) {
      this.setting = var1;
      this.setHeight(13.0F);
   }

   @Override
   public boolean handleMouseScrolled(MouseButtonEvent var1, double var2, double var4) {
      if (!this.colorPicker.isOpen()) {
         return false;
      }

      Vec2 var6 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      this.colorPicker.handleDrag(var6.x, var6.y);
      return true;
   }

   @Override
   public boolean isVisible() {
      return this.setting.isVisible();
   }

   @Override
   public boolean handleMouseScrolled(MouseButtonEvent var1) {
      if (!this.colorPicker.isOpen()) {
         return false;
      }

      Vec2 var2 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      this.colorPicker.stopDragging(var2.x, var2.y);
      return false;
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = FontManager.animatedFont[14];
      float var6 = this.getX() + 12.0F;
      float var7 = this.getX() + this.getWidth() - 5.0F;
      float var8 = var7 - 8.0F - 7.0F;
      float var9 = this.getY() + 2.5F + 0.5F;
      float var10 = var8 - 7.0F;
      boolean var11 = this.containsPoint(var2, var3);
      int var12 = ColorUtil.applyAlphaFactor(-1, var4);
      float var13 = this.getY() + (13.0F - var5.getLineHeight()) / 2.0F;
      var5.drawComponent(var1, this.setting.getName(), var6, var13, var10 - var6, var12, var11, this.getFont());
      int var14 = this.setting.get();
      float var15 = ColorUtil.getAlpha(var14) / 255.0F * var4;
      int var16 = ColorUtil.applyAlphaFactor(var14, var15);
      RoundedRectShader.drawBlurRectUniformDefault(var8, var9, 8.0F, 8.0F, 2.0F, var16);
      RoundedRectShader.drawGlowRectCorners(var8, var9, 8.0F, 8.0F, 2.0F, 0.6F, var14, var15);
      this.colorPicker.setPosition(var8 + 8.0F + 2.0F, var9);
      this.setHeight(13.0F);
   }

   @Override
   public boolean handleMouseScrolled(MouseButtonEvent var1, boolean var2) {
      if (!this.colorPicker.isOpen()) {
         return false;
      }

      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      if (this.colorPicker.isMouseOver(var3.x, var3.y)) {
         this.colorPicker.mousePressed(var3.x, var3.y);
         return true;
      }

      float var4 = this.getX() + this.getWidth() - 5.0F - 8.0F - 7.0F;
      float var5 = this.getY() + 2.5F + 0.5F;
      if (!HoverUtil.isHovered(var3.x, var3.y, var4, var5, 8.0F, 8.0F)) {
         this.colorPicker.close();
      }

      return false;
   }
}
