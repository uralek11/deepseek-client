package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class TextButton {
   private float height;
   private final Animation ghostAnimation;
   private boolean ghost;
   private String displayedIcon;
   private boolean visible;
   private final TextButton.ButtonAction buttonAction;
   private final Animation textFadeAnimation;
   private String displayedLabel;
   private float y;
   private float alpha;
   private float x;
   private float width;
   private final Animation enabledAnimation;
   private String targetLabel;
   private boolean flat;
   private String targetIcon;
   private final Animation hoverAnimation = new Animation(0.0F, 8.0F, Easing.easeOutSine);
   private boolean enabled;

   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      if (this.visible) {
         boolean var5 = this.enabled && this.alpha > 0.01F && this.isMouseOver(var2, var3);
         this.hoverAnimation.update(var5 ? 1.0F : 0.0F);
         this.enabledAnimation.update(this.enabled ? 1.0F : 0.38F);
         this.ghostAnimation.update(this.ghost ? 1.0F : 0.0F);
         this.textFadeAnimation.update(this.targetLabel.equals(this.displayedLabel) ? 1.0F : 0.0F);
         if (this.textFadeAnimation.getValue() <= 0.001F) {
            this.displayedLabel = this.targetLabel;
            this.displayedIcon = this.targetIcon;
         }

         float var6 = this.enabledAnimation.getValue() * this.alpha;
         float var7 = this.hoverAnimation.getValue();
         float var8 = this.ghostAnimation.getValue();
         if (!this.flat || var7 > 0.001F) {
            RoundedRectShader.drawBlurRectUniformDefault(
               this.x,
               this.y,
               this.width,
               this.height,
               4.0F,
               TextRenderer.drawText(
                  ColorUtil.rgb(GuiTheme.getModuleBackground(), GuiTheme.drawBackground(), var8), var6 * (this.flat ? var7 : 0.85F + 0.15F * var7), var4
               )
            );
            if (!this.flat) {
               RoundedRectShader.drawGlowRectCorners(
                  this.x, this.y, this.width, this.height, 4.0F, 0.5F, GuiTheme.getBorder(), var4 * var6 * (1.0F - var8) * (0.65F + 0.25F * var7)
               );
            }
         }

         int var9 = GuiTheme.drawBackground();
         float var10 = ((var9 >> 16 & 0xFF) * 0.299F + (var9 >> 8 & 0xFF) * 0.587F + (var9 & 0xFF) * 0.114F) / 255.0F;
         int var11 = this.flat
            ? ColorUtil.rgb(GuiTheme.getInactiveText(), GuiTheme.getHeaderText(), var7)
            : ColorUtil.rgb(GuiTheme.getHeaderText(), var10 > 0.62F ? -15263975 : -1, var8);
         AnimatedFont var12 = FontManager.animatedFont[14];
         String var13 = TextRenderer.truncateText(this.displayedLabel, this.width - 34.0F, 14);
         float var14 = var13.isEmpty() ? 12.0F : var12.getStringWidth(var13) + 19.0F;
         float var15 = this.x + (this.width - var14) / 2.0F;
         TextRenderer.drawText(var1, this.displayedIcon, var15 + 6.0F, this.y + this.height / 2.0F, 12, var11, var6 * this.textFadeAnimation.getValue(), var4);
         if (!var13.isEmpty()) {
            var12.drawComponent(
               var1,
               var13,
               var15 + 19.0F,
               this.y + (this.height - var12.getLineHeight()) / 2.0F,
               TextRenderer.drawText(var11, var6 * this.textFadeAnimation.getValue(), var4)
            );
         }

         CursorManager.requestHand(var5);
      }
   }

   public boolean isMouseOver(float var1, float var2) {
      return TextRenderer.drawRightAlignedText(var1, var2, this.x, this.y, this.width, this.height);
   }

   public TextButton(String var1, String var2, TextButton.ButtonAction var3) {
      this.enabledAnimation = new Animation(1.0F, 7.0F, Easing.easeOutSine);
      this.ghostAnimation = new Animation(0.0F, 7.0F, Easing.easeOutSine);
      this.textFadeAnimation = new Animation(1.0F, 10.0F, Easing.easeInOutSine);
      this.alpha = 1.0F;
      this.enabled = true;
      this.targetLabel = this.displayedLabel = var1;
      this.targetIcon = this.displayedIcon = var2;
      this.buttonAction = var3;
   }

   public void setBounds(float var1, float var2, float var3, float var4) {
      this.x = var1;
      this.y = var2;
      this.width = var3;
      this.height = var4;
      this.visible = true;
   }

   public void setText(String var1) {
      this.targetLabel = var1;
   }

   public boolean canClick(float var1, float var2) {
      return this.visible && this.enabled && this.alpha > 0.01F && this.isMouseOver(var1, var2);
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public void setAlpha(float var1) {
      this.alpha = var1;
   }

   public void hide() {
      this.visible = false;
      this.alpha = 1.0F;
   }

   public void runAction() throws Exception {
      this.buttonAction.execute();
   }

   public void setIcon(String var1) {
      this.targetIcon = var1;
   }

   public void setGhost(boolean var1) {
      this.ghost = var1;
   }

   public void setText(boolean var1) {
      this.flat = var1;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   @FunctionalInterface
   public interface ButtonAction {
      void execute() throws Exception;
   }
}
