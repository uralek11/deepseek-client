package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.phys.Vec2;

public class TextSettingElement extends SettingElement implements MinecraftAccess {
   private final TextSetting textSetting;
   private static TextSettingElement focusedElement;
   private final Animation animation = new Animation(0.0F, 8.0F);
   private boolean focused;
   private final boolean labelVisible;

   public boolean isLabelVisible() {
      return this.labelVisible;
   }

   @Override
   public boolean isVisible() {
      return this.textSetting.isVisible();
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      if (var1.button() == 2) {
         if (!this.isHovered(var3.x, var3.y)) {
            return false;
         }

         DeepSeekClient.getInstance().getConfigManager().resetSetting(this.textSetting);
         return true;
      } else {
         if (var1.button() != 0) {
            return false;
         }

         if (this.isHovered(var3.x, var3.y)) {
            if (focusedElement != null) {
               focusedElement.focused = false;
            }

            focusedElement = this;
            this.focused = true;
            return true;
         } else {
            if (focusedElement == this) {
               focusedElement = null;
            }

            this.focused = false;
            return false;
         }
      }
   }

   public TextSetting mouseReleased() {
      return this.textSetting;
   }

   public TextSettingElement(TextSetting var1) {
      this(var1, true);
   }

   public TextSettingElement(TextSetting var1, boolean var2) {
      this.textSetting = var1;
      this.labelVisible = var2;
      this.setHeight(this.getLabelOffset() + 12.0F);
   }

   public void clearFocus() {
      if (focusedElement == this) {
         focusedElement = null;
      }

      this.focused = false;
   }

   public boolean isFocused() {
      return this.focused;
   }

   private float getLabelOffset() {
      return this.labelVisible ? 10.0F : 0.0F;
   }

   @Override
   public boolean handleCharTyped(CharacterEvent var1) {
      if (!this.focused) {
         return false;
      }

      if (!var1.isAllowedChatCharacter()) {
         return false;
      }

      this.textSetting.setValue(this.textSetting.get() + var1.codepointAsString());
      return true;
   }

   @Override
   public boolean handleKeyPressed(KeyEvent var1) {
      if (!this.focused) {
         return false;
      }

      int var2 = var1.key();
      boolean var3 = (var1.modifiers() & 2) != 0;
      switch (var2) {
         case 86:
            if (var3) {
               this.textSetting.setValue(this.textSetting.get() + mc.keyboardHandler.getClipboard());
            }
            break;
         case 256:
         case 257:
         case 335:
            if (focusedElement == this) {
               focusedElement = null;
            }

            this.focused = false;
            break;
         case 259:
            String var4 = this.textSetting.get();
            if (!var4.isEmpty()) {
               this.textSetting.setValue(var3 ? "" : var4.substring(0, var4.length() - 1));
            }
      }

      return true;
   }

   public Animation getAnimation() {
      return this.animation;
   }

   protected boolean isHovered(float var1, float var2) {
      float var3 = this.getX() + 12.0F;
      float var4 = this.getWidth() - 24.0F;
      float var5 = this.getY() + this.getLabelOffset();
      return var1 >= var3 && var1 <= var3 + var4 && var2 >= var5 && var2 <= var5 + 12.0F;
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = FontManager.animatedFont[14];
      AnimatedFont var6 = FontManager.animatedFont[13];
      float var7 = this.getX() + 12.0F;
      float var8 = this.getWidth() - 24.0F;
      float var9 = this.getY();
      if (this.labelVisible) {
         var5.drawComponent(var1, this.textSetting.getName(), var7, var9, var8, ThemeColor.SETTING_TEXT.applyAlpha(var4), false, this.getFont());
      }

      float var10 = var9 + this.getLabelOffset();
      if (this.isHovered(var2, var3)) {
         CursorManager.requestHand(true);
      }

      this.animation.update(this.focused ? 1.0F : 0.0F);
      float var11 = this.animation.getValue();
      RoundedRectShader.drawBlurRectUniformDefault(var7, var10, var8, 12.0F, 2.5F, ThemeColor.SETTING_BACKGROUND.applyAlpha(var4));
      RoundedRectShader.drawGlowRectCorners(
         var7, var10, var8, 12.0F, 2.5F, 0.5F, ColorUtil.rgb(ThemeColor.SETTING_BORDER.getColor(), ThemeColor.SETTING_ACCENT.getColor(), var11), var4
      );
      String var12 = this.textSetting.get();
      boolean var13 = this.focused && System.currentTimeMillis() / 500L % 2L == 0L;
      String var14 = var12 + (var13 ? "_" : "");
      float var15 = var8 - 5.0F;
      float var16 = var6.getStringWidth(var14);
      float var17 = var7 + 2.5F;
      if (var16 > var15) {
         var17 -= var16 - var15;
      }

      int var18 = ColorUtil.applyAlphaFactor(ColorUtil.rgb(ThemeColor.SETTING_TEXT_DIM.getColor(), ThemeColor.SETTING_TEXT.getColor(), var11), var4);
      ScissorStack.push(var7 + 2.5F, var10, var15, 12.0);
      var6.drawComponent(var1, var14, var17, var10 + (12.0F - var6.getLineHeight()) / 2.0F, var18);
      ScissorStack.pop();
      this.setHeight(this.getLabelOffset() + 12.0F);
   }
}
