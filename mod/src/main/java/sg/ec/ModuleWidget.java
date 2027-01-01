package sg.ec;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public class ModuleWidget extends SettingElement {
   private boolean visible;
   private final Animation widgetHoverAnimation;
   private final Module ownedModule;
   private float contentHeight;
   private final Animation keybindHighlightAnimation;
   public boolean expanded;
   private final Animation expandAnimation;
   private final ObjectArrayList<SettingElement> settingElements = new ObjectArrayList();
   private final Animation settingsFadeAnimation;
   private boolean waitingForKeybind;
   private final Animation visibilityAnimation;

   public float getContentHeight() {
      return this.contentHeight;
   }

   @Override
   public boolean handleMouseScrolled(MouseButtonEvent var1, double var2, double var4) {
      for (int var6 = this.settingElements.size() - 1; var6 >= 0; var6--) {
         if (((SettingElement)this.settingElements.get(var6)).isVisible()
            && ((SettingElement)this.settingElements.get(var6)).handleMouseScrolled(var1, var2, var4)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean keyReleased(KeyEvent var1) {
      if (!this.expanded) {
         return false;
      }

      for (int var2 = this.settingElements.size() - 1; var2 >= 0; var2--) {
         if (((SettingElement)this.settingElements.get(var2)).isVisible() && ((SettingElement)this.settingElements.get(var2)).keyReleased(var1)) {
            return true;
         }
      }

      return super.keyReleased(var1);
   }

   public Animation getHoverAnimation() {
      return this.widgetHoverAnimation;
   }

   public void setVisible(boolean var1) {
      this.visible = var1;
   }

   public boolean isWaitingForKeybind() {
      return this.waitingForKeybind;
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (this.waitingForKeybind) {
         this.ownedModule.setBind(1000 + var1.button());
         this.waitingForKeybind = false;
         return true;
      }

      if (!this.expanded) {
         return false;
      }

      for (int var3 = this.settingElements.size() - 1; var3 >= 0; var3--) {
         if (((SettingElement)this.settingElements.get(var3)).isVisible() && ((SettingElement)this.settingElements.get(var3)).mouseClicked(var1, var2)) {
            return true;
         }
      }

      return false;
   }

   public ObjectArrayList<SettingElement> getSettingElements() {
      return this.settingElements;
   }

   public void updateVisibilityAnimation() {
      this.visibilityAnimation.update(this.visible ? 1.0F : 0.0F);
   }

   private boolean isAltDown() {
      return KeyName.isKeyDown(342) || KeyName.isKeyDown(346);
   }

   @Override
   public boolean handleCharTyped(CharacterEvent var1) {
      if (!this.expanded) {
         return false;
      }

      for (int var2 = this.settingElements.size() - 1; var2 >= 0; var2--) {
         if (((SettingElement)this.settingElements.get(var2)).isVisible() && ((SettingElement)this.settingElements.get(var2)).handleCharTyped(var1)) {
            return true;
         }
      }

      return super.handleCharTyped(var1);
   }

   public Animation getVisibilityAnimation() {
      return this.visibilityAnimation;
   }

   @Override
   public boolean handleMouseScrolled(MouseButtonEvent var1, boolean var2) {
      for (int var3 = this.settingElements.size() - 1; var3 >= 0; var3--) {
         if (((SettingElement)this.settingElements.get(var3)).isVisible() && ((SettingElement)this.settingElements.get(var3)).handleMouseScrolled(var1, var2)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isPointHovered(float var1, float var2) {
      return this.isMouseOver(var1, var2, this.getCategoryPanel().getModuleHeaderHeight() + this.getCategoryPanel().getModuleHeaderPadding());
   }

   public void setWaitingForKeybind(boolean var1) {
      this.waitingForKeybind = var1;
   }

   @Override
   public void close() {
      ObjectListIterator var1 = this.settingElements.iterator();

      while (var1.hasNext()) {
         SettingElement var2 = (SettingElement)var1.next();
         var2.close();
      }

      this.waitingForKeybind = false;
   }

   public Animation getSettingsFadeAnimation() {
      return this.settingsFadeAnimation;
   }

   private void getSettingElements(GuiGraphicsExtractor var1, float var2, float var3, float var4, float var5) {
      this.ownedModule.getAnimation().update(this.ownedModule.isEnabled() ? 1.0F : 0.0F);
      boolean var6 = this.waitingForKeybind || this.isAltDown() && this.ownedModule.getBind() != -100;
      this.keybindHighlightAnimation.update(var6 ? 1.0F : 0.0F);
      float var7 = this.ownedModule.getAnimation().getValue();
      int var8 = ThemeColor.HUD_BACKGROUND.applyAlpha(var4);
      int var9 = HudBackgroundRenderer.getAccentColor();
      float var10 = this.getCategoryPanel().getModuleHeaderHeight();
      AnimatedFont var11 = FontManager.animatedFont[14];
      float var12 = this.getHeight();
      RoundedRectShader.drawBlurRectUniformDefault(
         this.getX() + 7.0F,
         this.getY(),
         this.getWidth() - 14.0F,
         var12,
         4.5F,
         ColorUtil.applyAlphaFactor(var8, var4 - 0.06F),
         ColorUtil.applyAlphaFactor(var8, var4 - 0.4F),
         0.0F,
         var5
      );
      RoundedRectShader.drawBlurRectUniformDefault(
         this.getX() + 7.0F, this.getY(), this.getWidth() - 14.0F, var12, 4.5F, ColorUtil.applyAlphaFactor(var9, 0.02F * var5)
      );
      int var13 = ColorUtil.applyAlphaFactor(ColorUtil.rgb(ThemeColor.MODULE_TEXT_OFF.getColor(), ThemeColor.ACCENT.getColor(), var7), var5);
      float var14 = this.getY() + (var10 - var11.getLineHeight()) / 2.0F;
      var11.drawComponent(var1, this.ownedModule.getName(), this.getX() + 12.0F, var14, var13);
      float var15 = 13.5F;
      float var16 = 8.5F;
      float var17 = this.getX() + this.getWidth() - 24.0F;
      float var18 = this.getY() + (var10 - var16) / 2.0F;
      float var19 = this.keybindHighlightAnimation.getValue();
      int var20 = ColorUtil.rgb(ThemeColor.MODULE_TRACK_OFF.getColor(), ThemeColor.ACCENT.getColor(), var7);
      ScissorStack.push(var17 - 17.0F, this.getY(), 34.0, var10);
      RoundedRectShader.drawBlurRectUniformDefault(
         var17, var18 - 14.0F * var19, var15, var16, 3.0F, ColorUtil.applyAlphaFactor(var20, var5 * (1.0F - var19 * 0.45F))
      );
      float var21 = 7.5F;
      float var22 = var17 + 0.5F + 5.0F * var7;
      int var23 = ColorUtil.rgb(ThemeColor.MODULE_KNOB_OFF.getColor(), ThemeColor.MODULE_KNOB_ON.getColor(), var7);
      RoundedRectShader.drawBlurRectUniformDefault(
         var22, var18 + 0.5F - 14.0F * var19, var21, var21, 3.0F, ColorUtil.applyAlphaFactor(var23, var5 * (1.0F - var19 * 0.45F))
      );
      AnimatedFont var24 = FontManager.animatedFont[13];
      String var25 = this.waitingForKeybind ? "..." : KeyName.getKeyLabel(this.ownedModule.getBind());
      float var26 = var17 + var15 / 2.0F - var24.getStringWidth(var25) / 2.0F;
      float var27 = this.getY() + (var10 - var24.getLineHeight()) / 2.0F + 11.0F * (1.0F - var19);
      var24.drawComponent(var1, var25, var26, var27, ColorUtil.applyAlphaFactor(ThemeColor.SETTING_TEXT.getColor(), var5 * var19));
      ScissorStack.pop();
   }

   @Override
   public boolean handleMouseScrolled(double var1, double var3, double var5, double var7) {
      for (int var9 = this.settingElements.size() - 1; var9 >= 0; var9--) {
         if (((SettingElement)this.settingElements.get(var9)).isVisible()
            && ((SettingElement)this.settingElements.get(var9)).handleMouseScrolled(var1, var3, var5, var7)) {
            return true;
         }
      }

      return false;
   }

   public void setContentHeight(float var1) {
      this.contentHeight = var1;
   }

   @Override
   public boolean mouseReleased(CharacterEvent var1) {
      for (int var2 = this.settingElements.size() - 1; var2 >= 0; var2--) {
         if (((SettingElement)this.settingElements.get(var2)).isVisible() && ((SettingElement)this.settingElements.get(var2)).mouseReleased(var1)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean handleMouseScrolled(MouseButtonEvent var1) {
      for (int var2 = this.settingElements.size() - 1; var2 >= 0; var2--) {
         if (((SettingElement)this.settingElements.get(var2)).isVisible() && ((SettingElement)this.settingElements.get(var2)).handleMouseScrolled(var1)) {
            return true;
         }
      }

      return false;
   }

   public Animation getKeybindHighlightAnimation() {
      return this.keybindHighlightAnimation;
   }

   public void setExpanded(boolean var1) {
      this.expanded = var1;
   }

   public ModuleWidget(Module var1) {
      this.expandAnimation = new Animation(0.0F, 10.0F);
      this.settingsFadeAnimation = new Animation(0.0F, 10.0F);
      this.widgetHoverAnimation = new Animation(0.0F, 6.0F);
      this.visibilityAnimation = new Animation(1.0F, 8.0F, Easing.easeOutExpo);
      this.keybindHighlightAnimation = new Animation(0.0F, 10.0F, Easing.easeOutExpo);
      this.visible = true;
      this.contentHeight = 0.0F;
      this.ownedModule = var1;

      for (Setting<?> var3 : var1.getSettings()) {
         SettingElement var4 = null;
         if (var3 instanceof BooleanSetting var5_2) {
            var4 = new BooleanToggleElement(var5_2);
         }

         if (var3 instanceof NumberSetting var5) {
            var4 = new NumberSliderWidget(var5);
         }

         if (var3 instanceof ModeSetting var5_6) {
            var4 = new ModeSettingWidget(var5_6);
         }

         if (var3 instanceof BooleanGroupSetting var5_4) {
            var4 = new BooleanGroupElement(var5_4);
         }

         if (var3 instanceof KeybindSetting var5_5) {
            var4 = new KeybindElement(var5_5);
         }

         if (var3 instanceof IntSetting var5_3) {
            var4 = new IntSliderElement(var5_3);
         }

         if (var3 instanceof TextSetting var5_7) {
            var4 = new TextSettingElement(var5_7);
         }

         if (var3 instanceof ButtonSetting var5_8) {
            var4 = new ButtonElement(var5_8);
         }

         if (var4 != null) {
            var4.setModule(var1);
            this.settingElements.add(var4);
         }
      }
   }

   @Override
   public boolean isVisible() {
      return this.visible;
   }

   @Override
   public void renderOverlay(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      ObjectListIterator var5 = this.settingElements.iterator();

      while (var5.hasNext()) {
         SettingElement var6 = (SettingElement)var5.next();
         var6.renderOverlay(var1, var2, var3, var4);
      }
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      if (this.visible || !(this.visibilityAnimation.getValue() <= 0.01F)) {
         float var5 = this.visibilityAnimation.getValue();
         float var6 = var4 * var5;
         this.getSettingElements(var1, var2, var3, var4, var6);
         this.getWidth(var1, var2, var3, var6);
         super.render(var1, var2, var3, var4);
      }
   }

   @Override
   public boolean handleKeyReleased(KeyEvent var1) {
      for (int var2 = this.settingElements.size() - 1; var2 >= 0; var2--) {
         if (((SettingElement)this.settingElements.get(var2)).isVisible() && ((SettingElement)this.settingElements.get(var2)).handleKeyReleased(var1)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean mouseReleased(double var1, double var3, double var5, double var7) {
      if (!this.expanded) {
         return false;
      }

      for (int var9 = this.settingElements.size() - 1; var9 >= 0; var9--) {
         if (((SettingElement)this.settingElements.get(var9)).isVisible()
            && ((SettingElement)this.settingElements.get(var9)).mouseReleased(var1, var3, var5, var7)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean handleKeyPressed(KeyEvent var1) {
      if (!this.waitingForKeybind) {
         if (!this.expanded) {
            return false;
         }

         for (int var2 = this.settingElements.size() - 1; var2 >= 0; var2--) {
            if (((SettingElement)this.settingElements.get(var2)).isVisible() && ((SettingElement)this.settingElements.get(var2)).handleKeyPressed(var1)) {
               return true;
            }
         }

         return super.handleKeyPressed(var1);
      } else {
         int var2 = var1.key();
         this.ownedModule.setBind(var2 != 256 && var2 != 261 && var2 != 259 ? var2 : -100);
         this.waitingForKeybind = false;
         return true;
      }
   }

   @Override
   public boolean mouseReleased(KeyEvent var1) {
      for (int var2 = this.settingElements.size() - 1; var2 >= 0; var2--) {
         if (((SettingElement)this.settingElements.get(var2)).isVisible() && ((SettingElement)this.settingElements.get(var2)).mouseReleased(var1)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public Module getModule() {
      return this.ownedModule;
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent var1) {
      ObjectListIterator var2 = this.settingElements.iterator();

      while (var2.hasNext()) {
         SettingElement var3 = (SettingElement)var2.next();
         if (var3.isVisible()) {
            var3.mouseReleased(var1);
         }
      }

      return super.mouseReleased(var1);
   }

   public Animation getExpandAnimation() {
      return this.expandAnimation;
   }

   public void getWidth(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      this.expandAnimation.update(this.expanded ? 1.0F : 0.0F);
      this.settingsFadeAnimation.update(this.expanded ? 1.0F : 0.0F);
      float var5 = this.expandAnimation.getCurrentValue();
      if (var5 > 0.01) {
         ScissorStack.push(
            this.getX(),
            this.getY() + this.getCategoryPanel().getModuleHeaderHeight(),
            this.getWidth(),
            this.getHeight() - this.getCategoryPanel().getModuleHeaderHeight()
         );
         float var6 = -7.0F * (1.0F - var5);
         float var7 = this.getY() + this.getCategoryPanel().getModuleHeaderHeight() + 3.5F + var6;
         float var8 = 0.0F;
         float var9 = this.getCategoryPanel().getY() + this.getCategoryPanel().getContentInset();
         float var10 = var9 + this.getCategoryPanel().getHeight() - this.getCategoryPanel().getContentInset() - 2.0F;
         ObjectListIterator var11 = this.settingElements.iterator();

         while (var11.hasNext()) {
            SettingElement var12 = (SettingElement)var11.next();
            float var13 = var12.getHoverProgress();
            if (var13 > 0.0F) {
               float var14 = -6.0F * (1.0F - var13);
               float var15 = var7 + var8 + var14;
               float var16 = var7 + (var15 - var7) * var5;
               var12.setModule(this.getCategoryPanel());
               var12.setX(this.getX());
               var12.setY(var16);
               var12.handleKeyPressed(this.getWidth());
               if (var16 + var12.getHeight() > var9 && var16 < var10) {
                  float var17 = this.settingsFadeAnimation.getCurrentValue() * var13 * var4;
                  var12.render(var1, var2, var3, var17);
               }

               var8 += (var12.getHeight() + 0.5F) * var13;
            }
         }

         ScissorStack.pop();
         this.contentHeight = (var8 + 6.5F) * var5;
      } else {
         this.contentHeight = 0.0F;
      }
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent var1, double var2, double var4) {
      for (int var6 = this.settingElements.size() - 1; var6 >= 0; var6--) {
         if (((SettingElement)this.settingElements.get(var6)).isVisible() && ((SettingElement)this.settingElements.get(var6)).mouseReleased(var1, var2, var4)) {
            return true;
         }
      }

      return super.mouseReleased(var1, var2, var4);
   }
}
