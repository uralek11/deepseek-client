package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class TextFieldWidget implements MinecraftAccess {
   private final Animation focusAnimation = new Animation(0.0F, 7.0F, Easing.easeOutSine);
   private float scrollOffset;
   private final Animation hoverAnimation = new Animation(0.0F, 7.0F, Easing.easeOutSine);
   private float positionX;
   private boolean enabled;
   private float positionY;
   private final Animation enabledAnimation = new Animation(1.0F, 7.0F, Easing.easeOutSine);
   private final TextFieldWidget.NumericEditBox editBox;
   private float width;

   public String getValue() {
      return this.editBox.getValue();
   }

   public void setBounds(float var1, float var2, float var3) {
      this.positionX = var1;
      this.positionY = var2;
      this.width = var3;
   }

   public void setFocused(boolean var1) {
      this.editBox.setFocused(var1 && this.enabled);
   }

   public boolean charTyped(CharacterEvent var1) {
      return this.editBox.charTyped(var1);
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
      this.editBox.setEditable(var1);
      if (!var1) {
         this.setFocused(false);
      }
   }

   public boolean setBounds(KeyEvent var1) {
      return this.editBox.keyPressed(var1);
   }

   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = FontManager.animatedFont[15];
      boolean var6 = this.isHovered(var2, var3) && this.enabled;
      this.focusAnimation.update(this.isFocused() ? 1.0F : 0.0F);
      this.hoverAnimation.update(var6 ? 1.0F : 0.0F);
      this.enabledAnimation.update(this.enabled ? 1.0F : 0.45F);
      float var7 = var4 * this.enabledAnimation.getValue();
      RoundedRectShader.drawBlurRectUniformDefault(
         this.positionX, this.positionY, this.width, 25.0F, 4.0F, ColorUtil.applyAlphaFactor(GuiTheme.getModuleBackground(), var7 * 0.8F)
      );
      RoundedRectShader.drawBlurRectUniformDefault(
         this.positionX,
         this.positionY,
         this.width,
         25.0F,
         4.0F,
         ColorUtil.applyAlphaFactor(GuiTheme.drawBackground(), var7 * (this.focusAnimation.getValue() * 0.045F + this.hoverAnimation.getValue() * 0.045F))
      );
      RoundedRectShader.drawGlowRectCorners(this.positionX, this.positionY, this.width, 25.0F, 4.0F, 0.5F, GuiTheme.getBorder(), var7 * 0.75F);
      RoundedRectShader.drawGlowRectCorners(
         this.positionX, this.positionY, this.width, 25.0F, 4.0F, 0.6F, GuiTheme.drawBackground(), var7 * this.focusAnimation.getValue() * 0.85F
      );
      String var8 = this.getValue();
      int var9 = this.editBox.getCursorPosition();
      int var10 = Math.min(var8.length(), this.editBox.highlightPosition);
      float var11 = var5.getStringWidth(var8.substring(0, var9));
      float var12 = Math.max(1.0F, this.width - 17.0F);
      if (!this.isFocused() && this.focusAnimation.getValue() < 0.001F) {
         this.scrollOffset = 0.0F;
      } else {
         this.scrollOffset = Math.max(0.0F, Math.min(Math.max(this.scrollOffset, var11 - var12), var11));
      }

      float var13 = this.positionX + 8.0F - this.scrollOffset;
      float var14 = this.positionY + (25.0F - var5.getLineHeight()) / 2.0F;
      ScissorStack.push(this.positionX + 6.0F, this.positionY + 1.0F, Math.max(1.0F, this.width - 12.0F), 23.0);
      if (this.focusAnimation.getValue() > 0.001F && var9 != var10) {
         float var15 = var5.getStringWidth(var8.substring(0, Math.min(var9, var10)));
         float var16 = var5.getStringWidth(var8.substring(0, Math.max(var9, var10)));
         RoundedRectShader.drawBlurRectUniformDefault(
            var13 + var15,
            this.positionY + 5.0F,
            var16 - var15,
            15.0F,
            1.0F,
            ColorUtil.applyAlphaFactor(GuiTheme.drawBackground(), var7 * this.focusAnimation.getValue() * 0.3F)
         );
      }

      var5.drawComponent(var1, var8, var13, var14, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var7));
      if (this.focusAnimation.getValue() > 0.001F) {
         float var15 = 0.55F + 0.45F * (float)Math.cos(System.nanoTime() / 1.0E9 * Math.PI * 2.0);
         RoundedRectShader.drawBlurRectUniformDefault(
            var13 + var11,
            this.positionY + 7.0F,
            0.7F,
            11.0F,
            ColorUtil.applyAlphaFactor(GuiTheme.drawBackground(), var7 * this.focusAnimation.getValue() * var15)
         );
      }

      ScissorStack.pop();
      CursorManager.requestHand(var6);
   }

   public boolean isHovered(float var1, float var2) {
      return var1 >= this.positionX && var1 <= this.positionX + this.width && var2 >= this.positionY && var2 <= this.positionY + 25.0F;
   }

   public TextFieldWidget(String var1, String var2, int var3, boolean var4) {
      this.enabled = true;
      this.editBox = new TextFieldWidget.NumericEditBox(var1, var4);
      this.editBox.setMaxLength(var3);
      this.editBox.setValue(var2);
   }

   public boolean isFocused() {
      return this.editBox.isFocused();
   }

   public void moveCursorToMouse(float var1) {
      if (this.isFocused()) {
         this.editBox.moveCursorTo(this.getCursorIndexAt(var1), true);
      }
   }

   public void setValue(String var1) {
      this.editBox.setValue(var1);
   }

   private int getCursorIndexAt(float var1) {
      AnimatedFont var2 = FontManager.animatedFont[15];
      String var3 = this.getValue();
      float var4 = var1 - this.positionX - 8.0F + this.scrollOffset;
      int var5 = 0;

      while (var5 < var3.length()) {
         int var6 = var3.offsetByCodePoints(var5, 1);
         float var7 = (var2.getStringWidth(var3.substring(0, var5)) + var2.getStringWidth(var3.substring(0, var6))) / 2.0F;
         if (var4 < var7) {
            return var5;
         }

         var5 = var6;
      }

      return var3.length();
   }

   public boolean mouseClicked(float var1, float var2, boolean var3, boolean var4) {
      if (this.enabled && this.isHovered(var1, var2)) {
         this.setFocused(true);
         if (var4) {
            this.editBox.moveCursorToEnd(false);
            this.editBox.setHighlightPos(0);
         } else {
            this.editBox.moveCursorTo(this.getCursorIndexAt(var1), var3);
         }

         return true;
      } else {
         return false;
      }
   }

   private static final class NumericEditBox extends EditBox {
      private final boolean digitsOnly;
      private int highlightPosition;

      public void setHighlightPos(int var1) {
         super.setHighlightPos(var1);
         this.highlightPosition = Math.max(0, Math.min(this.getValue().length(), var1));
      }

      public void insertText(String var1) {
         if (!this.digitsOnly || var1.matches("[0-9]*")) {
            super.insertText(var1);
         }
      }

      private NumericEditBox(String var1, boolean var2) {
         super(MinecraftAccess.mc.font, 200, 25, Component.literal(var1));
         this.digitsOnly = var2;
      }
   }
}
