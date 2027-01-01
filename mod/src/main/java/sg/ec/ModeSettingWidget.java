package sg.ec;

import java.util.HashMap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.phys.Vec2;

public class ModeSettingWidget extends SettingElement {
   private final ModeSetting setting;
   private static final float LABEL_OFFSET = 10.0F;
   private boolean expanded;
   private final HashMap<String, Animation> modeAnimations = new HashMap<>();
   private static final float BOX_ROUNDING = 2.5F;
   private static final float OPTION_HEIGHT = 7.5F;
   private static ModeSettingWidget openWidget;
   private final Animation expandAnimation = new Animation(0.0F, 8.0F);
   private static final float COLLAPSED_HEIGHT = 12.0F;
   private static final float HORIZONTAL_PADDING = 12.0F;
   private static final float TEXT_PADDING_X = 2.5F;

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      float var4 = this.getX() + 12.0F;
      float var5 = this.getWidth() - 24.0F;
      float var6 = this.getY() + 10.0F;
      if (var1.button() == 2) {
         if (!setY(var3.x, var3.y, var4, var6, var5, 12.0F)) {
            return false;
         }

         DeepSeekClient.getInstance().getConfigManager().resetSetting(this.setting);
         return true;
      } else {
         if (var1.button() != 0) {
            return false;
         }

         if (setY(var3.x, var3.y, var4, var6, var5, 12.0F)) {
            this.expanded = !this.expanded;
            if (this.expanded) {
               if (openWidget != null && openWidget != this) {
                  openWidget.expanded = false;
               }

               openWidget = this;
            } else if (openWidget == this) {
               openWidget = null;
            }

            return true;
         } else {
            if (!this.expanded) {
               return false;
            }

            float var7 = var6 + 12.0F + getOptionTextOffset();

            for (String var11 : this.setting.modes) {
               if (setY(var3.x, var3.y, var4, var7, var5, 7.5F)) {
                  this.setting.setValue(var11);
                  this.expanded = false;
                  if (openWidget == this) {
                     openWidget = null;
                  }

                  return true;
               }

               var7 += 7.5F;
            }

            return false;
         }
      }
   }

   private static float getOptionTextOffset() {
      return (7.5F - FontManager.animatedFont[13].getLineHeight()) / 2.0F;
   }

   public ModeSettingWidget(ModeSetting var1) {
      this.setting = var1;
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = FontManager.animatedFont[14];
      AnimatedFont var6 = FontManager.animatedFont[13];
      float var7 = this.getX() + 12.0F;
      float var8 = this.getWidth() - 24.0F;
      float var9 = this.getY();
      String var10 = this.setting.get();
      float var11 = var6.getStringWidth(var10);
      var6.drawComponent(var1, var10, var7 + var8 - var11, var9, ThemeColor.SETTING_TEXT_DIM.applyAlpha(var4));
      var5.drawComponent(var1, this.setting.getName(), var7, var9, var8 - var11 - 6.0F, ThemeColor.SETTING_TEXT.applyAlpha(var4), false, this.getFont());
      float var12 = var9 + 10.0F;
      if (setY(var2, var3, var7, var12, var8, 12.0F)) {
         CursorManager.requestHand(true);
      }

      this.expandAnimation.update(this.expanded ? 1.0F : 0.0F);
      float var13 = this.expandAnimation.getValue();
      String[] var14 = this.setting.modes;
      float var15 = getOptionTextOffset();
      float var16 = (var15 * 2.0F + var14.length * 7.5F + 2.0F) * var13;
      float var17 = 12.0F + var16;
      RoundedRectShader.drawBlurRectUniformDefault(var7, var12, var8, var17, 2.5F, ThemeColor.SETTING_BACKGROUND.applyAlpha(var4));
      RoundedRectShader.drawGlowRectCorners(var7, var12, var8, var17, 2.5F, 0.5F, ThemeColor.SETTING_BORDER.getColor(), var4);
      var6.drawComponent(var1, var10, var7 + 2.5F, var12 + (12.0F - var6.getLineHeight()) / 2.0F, ThemeColor.SETTING_TEXT.applyAlpha(var4));
      this.setHeight(10.0F + var17);
      if (!(var13 <= 0.001F)) {
         ScissorStack.push(var7, var12 + 12.0F, var8, var16);
         float var18 = var12 + 12.0F + var15;

         for (String var22 : var14) {
            boolean var23 = this.expanded && setY(var2, var3, var7, var18, var8, 7.5F);
            if (var23) {
               CursorManager.requestHand(true);
            }

            Animation var24 = this.modeAnimations.computeIfAbsent(var22, var0 -> new Animation(0.0F, 8.0F));
            var24.update(!var23 && !this.setting.isMode(var22) ? 0.0F : 1.0F);
            float var25 = var24.getValue();
            if (var25 > 0.01F) {
               RoundedRectShader.drawBlurRectUniformDefault(
                  var7 + 1.5F, var18, var8 - 3.0F, 7.5F, 2.5F, ThemeColor.SETTING_BACKGROUND.applyAlpha(var4 * var13 * var25)
               );
            }

            var6.drawComponent(
               var1,
               var22,
               var7 + 2.5F,
               var18 + (7.5F - var6.getLineHeight()) / 2.0F,
               ColorUtil.applyAlphaFactor(ColorUtil.rgb(ThemeColor.SETTING_TEXT_DIM.getColor(), ThemeColor.SETTING_TEXT.getColor(), var25), var4 * var13)
            );
            var18 += 7.5F;
         }

         ScissorStack.pop();
      }
   }

   private static boolean setY(float var0, float var1, float var2, float var3, float var4, float var5) {
      return var0 >= var2 && var0 <= var2 + var4 && var1 >= var3 && var1 <= var3 + var5;
   }

   public Animation getExpandAnimation() {
      return this.expandAnimation;
   }

   @Override
   public boolean isVisible() {
      return this.setting.isVisible();
   }

   public ModeSetting getSetting() {
      return this.setting;
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   public HashMap<String, Animation> getAnimations() {
      return this.modeAnimations;
   }
}
