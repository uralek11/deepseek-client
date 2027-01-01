package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.phys.Vec2;

public class BooleanToggleElement extends SettingElement {
   private final BooleanSetting setting;
   private final Animation toggleAnimation = new Animation(0.0F, 8.0F);

   public BooleanToggleElement(BooleanSetting var1) {
      this.setting = var1;
      this.setHeight(13.0F);
   }

   public BooleanSetting mouseClicked() {
      return this.setting;
   }

   public Animation getToggleAnimation() {
      return this.toggleAnimation;
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = FontManager.animatedFont[14];
      float var6 = this.getX() + 12.0F;
      float var7 = this.getX() + this.getWidth() - 5.0F;
      float var8 = var7 - 8.0F - 7.0F;
      float var9 = var8 - 7.0F;
      boolean var10 = this.containsPoint(var2, var3);
      int var11 = ThemeColor.SETTING_TEXT.applyAlpha(var4);
      float var12 = this.getY() + (13.0F - var5.getLineHeight()) / 2.0F;
      var5.drawComponent(var1, this.setting.getName(), var6, var12, var9 - var6, var11, var10, this.getFont());
      this.toggleAnimation.update(this.setting.get() ? 1.0F : 0.0F);
      int var13 = ColorUtil.rgb(ThemeColor.TOGGLE_OFF.getColor(), ThemeColor.TOGGLE_ON.getColor(), this.toggleAnimation.getValue());
      float var14 = this.getY() + 2.5F + 0.5F;
      RoundedRectShader.drawBlurRectUniformDefault(var8, var14, 8.0F, 8.0F, 1.5F, ColorUtil.applyAlphaFactor(var13, var4));
      AnimatedFont var15 = FontManager.guiIcons[9];
      float var16 = var15.getLineHeight();
      float var17 = this.toggleAnimation.getValue();
      String var18 = "h";
      float var19 = var15.getStringWidth(var18);
      var15.drawComponent(var1, var18, var8 + (8.0F - var19) / 2.0F, var14 + (8.0F - var16) / 2.0F, ThemeColor.TOGGLE_ICON.applyAlpha(var4 * (1.0F - var17)));
      String var20 = "i";
      float var21 = var15.getStringWidth(var20);
      var15.drawComponent(var1, var20, var8 + (8.0F - var21) / 2.0F, var14 + (8.0F - var16) / 2.0F, ThemeColor.TOGGLE_ICON.applyAlpha(var4 * var17));
      this.setHeight(13.0F);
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
      } else if (var1.button() != 0) {
         return false;
      } else if (this.containsPoint(var3.x, var3.y)) {
         this.setting.setValue(!this.setting.get());
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean isVisible() {
      return this.setting.isVisible();
   }
}
