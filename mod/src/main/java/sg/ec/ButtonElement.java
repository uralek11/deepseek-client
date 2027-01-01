package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.phys.Vec2;

public class ButtonElement extends SettingElement {
   private static final float BUTTON_HEIGHT = 12.0F;
   private final ButtonSetting setting;
   private static final float PADDING_X = 12.0F;
   private final Animation hoverAnimation = new Animation(0.0F, 8.0F);
   private static final float CORNER_RADIUS = 2.5F;
   private static final float ELEMENT_HEIGHT = 16.0F;

   @Override
   public boolean isVisible() {
      return this.setting.isVisible();
   }

   public Animation getHoverAnimation() {
      return this.hoverAnimation;
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (var1.button() != 0) {
         return false;
      } else {
         Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
         if (this.isHovered(var3.x, var3.y)) {
            this.setting.press();
            return true;
         } else {
            return false;
         }
      }
   }

   public ButtonElement(ButtonSetting var1) {
      this.setting = var1;
      this.setHeight(16.0F);
   }

   public ButtonSetting getSetting() {
      return this.setting;
   }

   private boolean isHovered(float var1, float var2) {
      float var3 = this.getX() + 12.0F;
      float var4 = this.getWidth() - 24.0F;
      float var5 = this.getY() + 2.0F;
      return var1 >= var3 && var1 <= var3 + var4 && var2 >= var5 && var2 <= var5 + 12.0F;
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = FontManager.animatedFont[13];
      float var6 = this.getX() + 12.0F;
      float var7 = this.getWidth() - 24.0F;
      float var8 = this.getY() + 2.0F;
      boolean var9 = this.isHovered(var2, var3);
      if (var9) {
         CursorManager.requestHand(true);
      }

      this.hoverAnimation.update(var9 ? 1.0F : 0.0F);
      float var10 = this.hoverAnimation.getValue();
      RoundedRectShader.drawBlurRectUniformDefault(
         var6,
         var8,
         var7,
         12.0F,
         2.5F,
         ColorUtil.applyAlphaFactor(ColorUtil.rgb(ThemeColor.SETTING_BACKGROUND.getColor(), ThemeColor.SETTING_BACKGROUND_HOVER.getColor(), var10), var4)
      );
      RoundedRectShader.drawGlowRectCorners(var6, var8, var7, 12.0F, 2.5F, 0.5F, ThemeColor.SETTING_BORDER.getColor(), var4);
      String var11 = this.setting.getLabel();
      int var12 = ColorUtil.applyAlphaFactor(ColorUtil.rgb(ThemeColor.SETTING_TEXT_DIM.getColor(), ThemeColor.SETTING_TEXT.getColor(), var10), var4);
      var5.drawComponent(var1, var11, var6 + (var7 - var5.getStringWidth(var11)) / 2.0F, var8 + (12.0F - var5.getLineHeight()) / 2.0F, var12);
      this.setHeight(16.0F);
   }
}
