package sg.ec;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec2;

public final class BindScreen extends Screen implements MinecraftAccess {
   private boolean awaitingBind;
   private final AnimatedFloatCache hoverAnimation = new AnimatedFloatCache();
   private MacroPanel.MacroPanelLayout macroPanelLayout;
   private int pendingKeyCode;
   private float floatValue;
   private final Animation openAnimation = new Animation(0.0F, 4.5F, Easing.easeInOutSine);
   private static final String PREFIX_STAR_BRACKET = "[★] ";
   private final Animation scrollAnimation = new Animation(0.0F, 10.0F, Easing.easeOutCubic);
   private float dragOffsetX;
   private final List<ServerHelper.ItemBindEntry> items;
   private static final String SELECT_BIND = "Select bind...";
   private boolean dragging;
   private float scrollTarget;
   private final ServerHelper serverHelper;
   private static final PanelScroller panelScroller = new PanelScroller();
   private boolean closing;
   private final Animation pageAnimation = new Animation(1.0F, 8.0F, Easing.easeInOutSine);
   private float floatValue2;
   private boolean secondaryPage;
   private int intValue;
   private int requestedPage;
   private static final String SERVER_HELPER = "Server Helper";
   private MacroPanel.MacroPanelLayout panel;
   private int pageDirection = 1;
   private final Screen parentScreen;
   private boolean pageTransition;
   private boolean currentSecondaryPage;
   private int displayedPage;

   private void requestPage(int var1, boolean var2) {
      if (this.requestedPage != var1 || this.secondaryPage != var2) {
         if (!this.pageTransition) {
            this.pageDirection = this.pageAnimation.getValue() < 0.999F
               ? -this.pageDirection
               : (var1 != this.displayedPage ? Integer.signum(var1 - this.displayedPage) : (var2 ? 1 : -1));
         }

         this.requestedPage = var1;
         this.secondaryPage = var2;
         this.intValue = -1;
         this.cancelBinding();
         this.pageTransition = true;
      }
   }

   public void onClose() {
      this.cancelBinding();
      this.dragging = false;
      this.closing = true;
   }

   private void drawItemAboveHud(GuiGraphicsExtractor var1, MacroPanel.MacroDrawCommand var2, float var3) {
      float var4 = this.panel.scale();
      RoundedRectShader.drawGlowRectCorners(0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F);

      try {
         ItemIconRenderer.renderIcon(
            var1, this.items.get(var2.itemId()).item().getStack(), var2.x() * var4, var2.y() * var4, var2.width() * var4, var3 * var2.opacity()
         );
      } finally {
         RoundedRectShader.popTransform();
      }
   }

   private boolean overHeader(Vec2 var1) {
      if (this.panel == null) {
         return false;
      }

      float var2 = var1.x / this.panel.scale();
      float var3 = var1.y / this.panel.scale();
      return var2 >= this.panel.x() && var2 < this.panel.x() + 312.0F && var3 >= this.panel.y() && var3 < this.panel.y() + 27.0F;
   }

   public boolean keyPressed(KeyEvent var1) {
      if (this.closing) {
         return true;
      }

      if (!this.awaitingBind) {
         return super.keyPressed(var1);
      }

      if (var1.key() == 256) {
         this.cancelBinding();
      } else if (var1.key() != 261 && var1.key() != 259) {
         this.captureKey(var1.key());
      } else {
         this.finishBinding(-1);
      }

      return true;
   }

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (!this.closing && !(this.floatValue < 0.98F)) {
         Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
         if (var1.button() == 0 && this.overHeader(var3)) {
            this.cancelBinding();
            this.dragging = true;
            this.dragOffsetX = var3.x - this.macroPanelLayout.x() * this.macroPanelLayout.scale();
            this.floatValue2 = var3.y - this.macroPanelLayout.y() * this.macroPanelLayout.scale();
            return true;
         }

         if (!this.awaitingBind) {
            if (var1.button() == 0 && this.panel != null) {
               for (MacroPanel.ClickRegion var5 : this.panel.hits()) {
                  if (var5.contains(var3.x / this.panel.scale(), var3.y / this.panel.scale())) {
                     this.action(var5.action());
                     return true;
                  }
               }

               return super.mouseClicked(var1, var2);
            } else {
               return super.mouseClicked(var1, var2);
            }
         } else {
            if (var1.button() == 0 && this.panel != null) {
               for (MacroPanel.ClickRegion var5 : this.panel.hits()) {
                  if ((var5.action() == -1 || var5.action() <= -10) && var5.contains(var3.x / this.panel.scale(), var3.y / this.panel.scale())) {
                     this.cancelBinding();
                     this.action(var5.action());
                     return true;
                  }
               }
            }

            this.captureKey(1000 + var1.button());
            return true;
         }
      } else {
         return true;
      }
   }

   public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
      if (this.dragging && !this.closing && this.macroPanelLayout != null && var1.button() == 0) {
         Vec2 var6 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
         panelScroller.applyScroll(
            var6.x - this.dragOffsetX, var6.y - this.floatValue2, this.macroPanelLayout, GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight()
         );
         this.macroPanelLayout = panelScroller.applyScroll(this.macroPanelLayout, GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight());
         this.panel = this.macroPanelLayout.opening(this.floatValue);
         return true;
      } else {
         return super.mouseDragged(var1, var2, var4);
      }
   }

   private boolean pageBusy() {
      return this.pageTransition || this.pageAnimation.getValue() < 0.999F;
   }

   private void finishBinding(int var1) {
      if (this.intValue >= 0) {
         this.items.get(this.intValue).bind().setValue(var1);
      }

      this.cancelBinding();
   }

   public boolean mouseReleased(MouseButtonEvent var1) {
      if (this.dragging && var1.button() == 0) {
         this.dragging = false;
         return true;
      } else if (this.awaitingBind && this.pendingKeyCode == 1000 + var1.button()) {
         this.finishBinding(this.pendingKeyCode);
         return true;
      } else {
         return super.mouseReleased(var1);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      Vec2 var9 = GuiScaleHelper.scaleMouse((float)var1, (float)var3);
      if (!this.closing && !this.awaitingBind && !this.dragging && !this.pageBusy() && this.panel != null) {
         float var10 = var9.x / this.panel.scale();
         float var11 = var9.y / this.panel.scale();
         if (var10 >= this.panel.x() && var10 < this.panel.x() + 312.0F && var11 >= this.panel.bodyY() && var11 < this.panel.bodyY() + this.panel.bodyHeight()) {
            this.scrollTarget = Math.clamp(this.scrollTarget - (float)var7 * 26.0F, 0.0F, this.panel.maxScroll());
            return true;
         }
      }

      return super.mouseScrolled(var1, var3, var5, var7);
   }

   private void cancelBinding() {
      this.awaitingBind = false;
      this.pendingKeyCode = -1;
      this.intValue = -1;
      this.panel = null;
   }

   private void captureKey(int var1) {
      if (var1 >= 0) {
         if (this.pendingKeyCode < 0) {
            this.pendingKeyCode = var1;
         } else if (this.pendingKeyCode != var1) {
            this.finishBinding(KeybindSetting.withChord(this.pendingKeyCode, var1));
         }
      }
   }

   private void resetScroll() {
      this.scrollTarget = 0.0F;
      this.scrollAnimation.snapTo(0.0F);
   }

   private static int ink(MacroPanel.InkColor var0) {
      return switch (var0) {
         case PANEL -> ThemeColor.BACKGROUND.getColor();
         case BORDER -> ThemeColor.OUTLINE.getColor();
         case ROW -> ThemeColor.MODULE_BACKGROUND.getColor();
         case HOVER -> ThemeColor.SETTING_BACKGROUND_HOVER.getColor();
         case TEXT -> ThemeColor.SETTING_TEXT.getColor();
         case MUTED -> ColorUtil.rgb(ThemeColor.SETTING_TEXT_DIM.getColor(), ThemeColor.SETTING_TEXT.getColor(), 0.32F);
         case ACCENT -> ThemeColor.ACCENT.getColor();
         case TRACK -> ThemeColor.TOGGLE_OFF.getColor();
         case KNOB -> ThemeColor.TOGGLE_ICON.getColor();
      };
   }

   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      this.openAnimation.update(this.closing ? 0.0F : 1.0F);
      float var5 = this.openAnimation.getValue();
      this.floatValue = var5;
      if (this.closing && var5 < 0.001F) {
         mc.gui.setScreen(this.parentScreen);
      } else {
         this.pageAnimation.update(this.pageTransition ? 0.0F : 1.0F);
         if (this.pageTransition && this.pageAnimation.getValue() <= 0.001F) {
            this.pageDirection = this.requestedPage != this.displayedPage
               ? Integer.signum(this.requestedPage - this.displayedPage)
               : (this.secondaryPage != this.currentSecondaryPage ? (this.secondaryPage ? 1 : -1) : -this.pageDirection);
            this.displayedPage = this.requestedPage;
            this.currentSecondaryPage = this.secondaryPage;
            this.pageTransition = false;
            this.resetScroll();
         }

         List<MacroPanel.MacroEntry> var6 = new ArrayList<>();

         for (int var7_2 = 0; var7_2 < this.items.size(); var7_2++) {
            ServerHelper.ItemBindEntry var8_2 = this.items.get(var7_2);
            ItemStack var9 = var8_2.item().getStack();
            boolean var10_2 = var9.is(Items.WIND_CHARGE);
            int var11 = !var9.is(Items.POTION) && !var9.is(Items.SPLASH_POTION) && !var9.is(Items.LINGERING_POTION)
               ? (!var10_2 && !var9.is(Items.EXPERIENCE_BOTTLE) ? 1 : 3)
               : 2;
            var6.add(
               new MacroPanel.MacroEntry(
                  var7_2,
                  var8_2.item().getDisplayName().replace(PREFIX_STAR_BRACKET, ""),
                  var8_2.assigned() ? KeyName.getKeyLabel(var8_2.bind().get()) : "+",
                  var11,
                  var8_2.assigned(),
                  var10_2,
                  this.serverHelper.onWorldLoad(var8_2.item())
               )
            );
         }

         Vec2 var7 = GuiScaleHelper.scaleMouse(var2, var3);
         this.scrollAnimation.update(this.scrollTarget);
         String var8 = this.awaitingBind ? (this.pendingKeyCode < 0 ? SELECT_BIND : KeyName.getKeyLabel(this.pendingKeyCode)) : null;
         float var9_2 = GuiScaleHelper.getScaledWidth();
         float var10 = GuiScaleHelper.getScaledHeight();
         MacroPanel.MacroPanelLayout var11_2 = MacroPanel.createBaseLayout(var9_2, var10);
         MacroPanel.MacroPanelLayout var12 = panelScroller.applyScroll(var11_2, var9_2, var10);
         float var13 = var7.x - (var12.x() - var11_2.x()) * var12.scale();
         float var14 = var7.y - (var12.y() - var11_2.y()) * var12.scale();
         this.macroPanelLayout = MacroPanel.createBaseLayout(
               var9_2,
               var10,
               var6,
               this.displayedPage,
               this.currentSecondaryPage,
               this.intValue,
               var8,
               this.serverHelper.getMaxHeight().get(),
               this.scrollAnimation.getValue(),
               !this.closing && !this.dragging && !(var5 < 0.98F) ? var13 : -10000.0F,
               var14,
               (var0, var1x) -> FontManager.animatedFont[var1x].getStringWidth(var0),
               this.hoverAnimation,
               this.requestedPage,
               this.pageAnimation.getValue(),
               (this.pageTransition ? -1 : 1) * this.pageDirection * 28 * (1.0F - this.pageAnimation.getValue())
            )
            .withPosition(var12.x(), var12.y());
         this.panel = this.macroPanelLayout.opening(var5);
         this.scrollTarget = Math.clamp(this.scrollTarget, 0.0F, this.panel.maxScroll());
         CursorManager.resetState();
         if (!this.closing) {
            for (MacroPanel.ClickRegion var16 : this.panel.hits()) {
               if (!this.pageBusy() || var16.action() < 0) {
                  CursorManager.requestHand(var16.contains(var7.x / this.panel.scale(), var7.y / this.panel.scale()));
               }
            }
         }

         CursorManager.requestHand(!this.closing && (this.dragging || this.overHeader(var7)));
         RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.SCREEN);
         RoundedRectShader.drawBlurRectUniformDefault(0.0F, 0.0F, var9_2, var10, ColorUtil.applyAlphaFactor(GuiTheme.PANEL_BACKGROUND, var5 - 0.67F));
         RoundedRectShader.drawGlowRectCorners(0.0F, 0.0F, 0.0F, 0.0F, this.panel.scale(), 0.0F);
         boolean var15 = false;

         try {
            for (MacroPanel.MacroDrawCommand var17 : this.panel.draws()) {
               int var18 = ColorUtil.applyAlphaFactor(ink(var17.ink()), var5 * var17.opacity());
               switch (var17.kind()) {
                  case RECT:
                     RoundedRectShader.drawBlurRectUniformDefault(var17.x(), var17.y(), var17.width(), var17.height(), var17.radius(), var18);
                     break;
                  case OUTLINE:
                     RoundedRectShader.drawGlowRectCorners(
                        var17.x(), var17.y(), var17.width(), var17.height(), var17.radius(), 0.7F, ink(var17.ink()), var5 * var17.opacity()
                     );
                     break;
                  case TEXT:
                     FontManager.animatedFont[Math.max(1, (int)(var17.fontSize() * this.panel.scale()))]
                        .drawComponent(var1, var17.text(), var17.x(), var17.y(), var18);
                     break;
                  case ITEM:
                     this.drawItemAboveHud(var1, var17, var5);
                     break;
                  case CLIP:
                     float var19 = this.panel.scale();
                     RenderTaskQueue.runTaskLists(() -> ScissorStack.push(var17.x() * var19, var17.y() * var19, var17.width() * var19, var17.height() * var19));
                     float var20 = GuiScaleHelper.getScaleRatio() * this.panel.scale();
                     var1.enableScissor(
                        Math.round(var17.x() * var20),
                        Math.round(var17.y() * var20),
                        Math.round((var17.x() + var17.width()) * var20),
                        Math.round((var17.y() + var17.height()) * var20)
                     );
                     var15 = true;
                     break;
                  case UNCLIP:
                     var1.disableScissor();
                     RenderTaskQueue.runTaskLists(ScissorStack::pop);
                     var15 = false;
               }
            }
         } finally {
            if (var15) {
               var1.disableScissor();
               RenderTaskQueue.runTaskLists(ScissorStack::pop);
            }

            RoundedRectShader.popTransform();
            RenderTaskQueue.popPass();
            CursorManager.updateCursor();
         }
      }
   }

   public void extractBackground(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   public boolean keyReleased(KeyEvent var1) {
      if (this.awaitingBind && this.pendingKeyCode == var1.key()) {
         this.finishBinding(this.pendingKeyCode);
         return true;
      } else {
         return super.keyReleased(var1);
      }
   }

   public BindScreen(Screen var1, ServerHelper var2) {
      super(Component.literal(SERVER_HELPER));
      this.intValue = -1;
      this.pendingKeyCode = -1;
      this.parentScreen = var1;
      this.serverHelper = var2;
      this.items = var2.getItemBinds();
   }

   private void action(int var1) {
      if (var1 >= 0) {
         if (this.pageBusy()) {
            return;
         }

         this.intValue = var1;
         this.awaitingBind = true;
         this.pendingKeyCode = -1;
      } else if (var1 <= -10) {
         this.requestPage(-10 - var1, this.secondaryPage);
      } else {
         switch (var1) {
            case -1:
               this.requestPage(this.requestedPage, !this.secondaryPage);
         }
      }

      this.panel = null;
   }

   public void removed() {
      this.cancelBinding();
      this.dragging = false;
      CursorManager.resetCursor();
      super.removed();
   }
}
