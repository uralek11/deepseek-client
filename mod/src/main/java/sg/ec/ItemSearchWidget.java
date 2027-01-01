package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public final class ItemSearchWidget {
   private static final String PLACEHOLDER = "Найти предмет...";
   private float x;
   private final Animation typingGlow;
   private String query;
   private float width;
   private final Animation focusAnimation;
   private final Animation hoverAnimation = new Animation(0.0F, 5.0F, Easing.easeOutSine);
   private static final String UE005 = "\ue005";
   private static final String FIND_ITEM_PLACEHOLDER = "Найти предмет...";
   private float y;
   private float height;
   private boolean focused;

   public boolean handleInput(KeyEvent var1) {
      if (!this.focused) {
         return false;
      }

      if (var1.key() == 256 || var1.key() == 257) {
         this.focused = false;
         return true;
      }

      if (var1.key() == 259) {
         if (!this.query.isEmpty()) {
            this.query = (var1.modifiers() & 2) != 0 ? "" : this.query.substring(0, this.query.length() - 1);
         }

         this.typingGlow.snapTo(1.0F);
         return true;
      } else {
         return false;
      }
   }

   public void setBounds(float var1, float var2, float var3, float var4) {
      this.x = var1;
      this.y = var2;
      this.width = var3;
      this.height = var4;
   }

   public String getQuery() {
      return this.query;
   }

   public boolean handleInput(CharacterEvent var1) {
      if (this.focused && var1.isAllowedChatCharacter()) {
         if (this.query.length() < 40) {
            this.query = this.query + var1.codepointAsString();
         }

         this.typingGlow.snapTo(1.0F);
         return true;
      } else {
         return false;
      }
   }

   public void clearFocus() {
      this.focused = false;
   }

   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      boolean var5 = HoverUtil.isHovered(var2, var3, this.x, this.y, this.width, this.height);
      this.hoverAnimation.update(var5 ? 1.0F : 0.0F);
      this.focusAnimation.update(this.focused ? 1.0F : 0.0F);
      this.typingGlow.update(0.0F);
      float var6 = this.hoverAnimation.getValue();
      float var7 = this.focusAnimation.getValue();
      GuiTheme.getPanelBackground(this.x, this.y, this.width, this.height, 4.5F, 0.0F, var4);
      RoundedRectShader.drawBlurRectUniformDefault(
         this.x, this.y, this.width, this.height, 4.5F, ColorUtil.applyAlphaFactor(GuiTheme.getModuleBackground(), var4 * var6 * 0.9F)
      );
      RoundedRectShader.drawBlurRectUniformDefault(
         this.x, this.y, this.width, this.height, 4.5F, ColorUtil.applyAlphaFactor(GuiTheme.drawBackground(), var4 * (var7 * 0.14F + var6 * 0.045F))
      );
      RoundedRectShader.drawGlowRectCorners(this.x, this.y, this.width, this.height, 4.5F, 0.55F, GuiTheme.drawBackground(), var4 * var7);
      RoundedRectShader.drawGlowRectCorners(
         this.x, this.y, this.width, this.height, 4.5F, 0.55F, GuiTheme.drawBackground(), var4 * this.typingGlow.getValue() * 0.45F
      );
      CosmeticIcons.drawIcon(var1, UE005, this.x + 7.0F, this.y + 5.0F, 16, ColorUtil.applyAlphaFactor(GuiTheme.getInactiveText(), var4));
      CosmeticIcons.drawIcon(
         var1, UE005, this.x + 7.0F, this.y + 5.0F, 16, ColorUtil.applyAlphaFactor(GuiTheme.drawBackground(), var4 * Math.max(var7, var6 * 0.42F))
      );
      boolean var8 = this.query.isEmpty() && !this.focused;
      String var9 = this.focused && (System.currentTimeMillis() / 500L & 1L) == 0L ? "_" : "";
      String var10 = var8 ? FIND_ITEM_PLACEHOLDER : this.query + var9;
      float var11 = this.x + 20.0F;
      float var12 = this.width - 25.0F;
      var11 -= Math.max(0.0F, FontManager.semiboldFont[14].getStringWidth(this.query + "_") - var12);
      ScissorStack.push(this.x + 19.0F, this.y, var12, this.height);
      int var13 = var8 ? GuiTheme.getInactiveText() : ThemeColor.SEARCH_TEXT.getColor();
      FontManager.semiboldFont[14].drawComponent(var1, var10, var11, this.y + 5.0F, ColorUtil.applyAlphaFactor(var13, var4));
      if (var8) {
         FontManager.semiboldFont[14]
            .drawComponent(var1, var10, var11, this.y + 5.0F, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var4 * Math.max(var7, var6 * 0.48F)));
      }

      ScissorStack.pop();
      CursorManager.setHandCursor(var5);
   }

   public ItemSearchWidget() {
      this.focusAnimation = new Animation(0.0F, 4.5F, Easing.easeOutSine);
      this.typingGlow = new Animation(0.0F, 5.0F, Easing.easeOutCubic);
      this.query = "";
   }

   public boolean setBounds(float var1, float var2) {
      this.focused = HoverUtil.isHovered(var1, var2, this.x, this.y, this.width, this.height);
      return this.focused;
   }
}
