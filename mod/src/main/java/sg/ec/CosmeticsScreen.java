package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;

public final class CosmeticsScreen extends Screen implements MinecraftAccess {
   private final Animation fadeAnimation;
   private CosmeticCategory cosmeticCategory;
   private float windowY;
   private float alpha;
   private static final String TITLE = "Косметические предметы";
   private float windowX;
   private CosmeticEntry selectedEntry;
   private final ItemSearchWidget searchWidget = new ItemSearchWidget();
   private static final String COSMETIC_ITEMS = "Косметические предметы";
   private final CosmeticPreviewWidget previewWidget;
   private final CosmeticBrowserWidget browserWidget;
   private static final int TITLE_FONT_INDEX = 16;
   private final CosmeticsPanel categoryPanel = new CosmeticsPanel();
   private float windowWidth;
   private final Screen parent;
   private final CosmeticManager cosmeticManager;
   private static final int ICON_FONT_INDEX = 40;
   private boolean closing;
   private float windowHeight;
   private boolean showPreview;

   public boolean mouseDragged(@NotNull MouseButtonEvent var1, double var2, double var4) {
      Vec2 var6 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      return this.showPreview && var1.button() == 0 && this.previewWidget.renderEntityPreview(var6.x) || super.mouseDragged(var1, var2, var4);
   }

   public boolean keyPressed(@NotNull KeyEvent var1) {
      if (this.searchWidget.handleInput(var1)) {
         this.browserWidget.resetScroll();
         return true;
      } else {
         return super.keyPressed(var1);
      }
   }

   public void extractRenderState(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      this.layout();
      this.fadeAnimation.update(this.closing ? 0.0F : 1.0F);
      this.alpha = this.fadeAnimation.getValue();
      if (this.closing && this.alpha <= 0.01F) {
         CursorManager.resetCursor();
         CosmeticPipCache.resetPipFrame();
         mc.gui.setScreen(this.parent);
      } else {
         Vec2 var5 = GuiScaleHelper.scaleMouse(var2, var3);
         CursorManager.resetState();
         RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.SCREEN);
         RoundedRectShader.drawBlurRectUniformDefault(
            0.0F,
            0.0F,
            GuiScaleHelper.getScaledWidth(),
            GuiScaleHelper.getScaledHeight(),
            ColorUtil.applyAlphaFactor(GuiTheme.PANEL_BACKGROUND, this.alpha - 0.67F)
         );
         this.renderWindow(var1, var5.x, var5.y);
         RenderTaskQueue.popPass();
         CursorManager.updateCursor();
      }
   }

   public void extractBackground(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   public boolean charTyped(@NotNull CharacterEvent var1) {
      if (this.searchWidget.handleInput(var1)) {
         this.browserWidget.resetScroll();
         return true;
      } else {
         return super.charTyped(var1);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private CosmeticEntry firstSelected() {
      for (CosmeticCategory var4 : CosmeticCategory.values()) {
         CosmeticEntry var5 = this.cosmeticManager.resolveDefaultType(var4);
         if (var5 != null) {
            return var5;
         }
      }

      return null;
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      Vec2 var9 = GuiScaleHelper.scaleMouse((float)var1, (float)var3);
      if (this.browserWidget.isHovered(var9.x, var9.y)) {
         this.browserWidget.scroll(var7);
         return true;
      } else {
         return super.mouseScrolled(var1, var3, var5, var7);
      }
   }

   private CosmeticEntry firstInCategory(CosmeticCategory var1) {
      CosmeticEntry var2 = this.cosmeticManager.resolveDefaultType(var1);
      return var2 != null ? var2 : this.cosmeticManager.getEntries().stream().filter(var1x -> var1x.getCategory() == var1).findFirst().orElse(null);
   }

   public void onClose() {
      this.closing = true;
      this.searchWidget.clearFocus();
      this.previewWidget.stopRotation();
   }

   public boolean mouseReleased(@NotNull MouseButtonEvent var1) {
      return var1.button() == 0 && this.previewWidget.stopRotation() || super.mouseReleased(var1);
   }

   public boolean mouseClicked(@NotNull MouseButtonEvent var1, boolean var2) {
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      if (var1.button() != 0) {
         return super.mouseClicked(var1, var2);
      }

      if (this.searchWidget.setBounds(var3.x, var3.y)) {
         return true;
      }

      CosmeticCategory var4 = this.categoryPanel.isRowHovered(var3.x, var3.y);
      if (var4 != null) {
         this.searchWidget.clearFocus();
         if (var4 != this.cosmeticCategory) {
            this.cosmeticCategory = var4;
            this.selectedEntry = this.firstInCategory(this.cosmeticCategory);
            this.browserWidget.resetAnimations();
            if (!this.showPreview || this.cosmeticCategory == CosmeticCategory.SWORD) {
               this.previewWidget.stopRotation();
            }
         }

         return true;
      } else {
         this.searchWidget.clearFocus();
         CosmeticEntry var5 = this.browserWidget.renderCard(var3.x, var3.y);
         if (var5 != null) {
            this.selectedEntry = var5;
            this.cosmeticManager.toggleEquip(var5);
            return true;
         } else {
            return this.showPreview && this.previewWidget.startRotation(var3.x, var3.y) || super.mouseClicked(var1, var2);
         }
      }
   }

   public void removed() {
      this.browserWidget.close();
      this.previewWidget.close();
      CosmeticPipCache.resetPipFrame();
      super.removed();
   }

   private void renderWindow(GuiGraphicsExtractor var1, float var2, float var3) {
      CosmeticPipCache.beginPipFrame();
      RoundedRectShader.drawBlurRectUniformDefault(
         this.windowX, this.windowY, this.windowWidth, this.windowHeight, 7.0F, ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), this.alpha)
      );
      RoundedRectShader.drawGlowRectCorners(
         this.windowX, this.windowY, this.windowWidth, this.windowHeight, 7.0F, 0.5F, GuiTheme.getBorder(), this.alpha * 0.7F
      );
      RoundedRectShader.drawBlurRectUniformDefault(
         this.windowX, this.windowY + 29.0F, this.windowWidth, 0.6F, ColorUtil.applyAlphaFactor(GuiTheme.getOutline(), this.alpha)
      );
      RoundedRectShader.drawBlurRectUniformDefault(
         this.windowX + 88.0F, this.windowY + 29.0F, 0.6F, this.windowHeight - 29.0F, ColorUtil.applyAlphaFactor(GuiTheme.getOutline(), this.alpha)
      );
      FontManager.watermarkIcons[40]
         .drawComponent(var1, "a", this.windowX + 8.0F, this.windowY + 5.0F, ColorUtil.applyAlphaFactor(GuiTheme.drawBackground(), this.alpha));
      FontManager.semiboldFont[16]
         .drawComponent(var1, COSMETIC_ITEMS, this.windowX + 35.0F, this.windowY + 10.0F, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), this.alpha));
      this.searchWidget.render(var1, var2, var3, this.alpha);
      this.categoryPanel.isRowHovered(var1, var2, var3, this.cosmeticCategory, this.alpha);
      this.browserWidget.renderCard(var1, var2, var3, this.cosmeticCategory, this.searchWidget.getQuery(), this.alpha);
      if (this.showPreview) {
         this.previewWidget.renderEntityPreview(var1, var2, var3, this.selectedEntry, this.alpha);
      }

      CosmeticPipCache.endPipFrame();
   }

   public CosmeticsScreen(Screen var1) {
      super(Component.literal(COSMETIC_ITEMS));
      this.previewWidget = new CosmeticPreviewWidget();
      this.fadeAnimation = new Animation(0.0F, 5.0F, Easing.easeOutSine);
      this.cosmeticCategory = CosmeticCategory.WINGS;
      this.parent = var1;
      this.cosmeticManager = DeepSeekClient.getInstance().getCosmeticManager();
      this.browserWidget = new CosmeticBrowserWidget(this.cosmeticManager);
      this.selectedEntry = this.firstSelected();
      if (this.selectedEntry == null && !this.cosmeticManager.getEntries().isEmpty()) {
         this.selectedEntry = this.cosmeticManager.getEntries().getFirst();
      }
   }

   private void layout() {
      float var1 = GuiScaleHelper.getScaledWidth();
      float var2 = GuiScaleHelper.getScaledHeight();
      this.showPreview = this.cosmeticCategory != CosmeticCategory.SWORD && var1 >= 542.0F;
      float var3 = Math.min(this.showPreview ? 522.0F : 408.0F, var1 - 16.0F);
      this.windowWidth = this.showPreview ? var3 - 8.0F - 106.0F : var3;
      this.windowHeight = Math.min(286.0F, var2 - 16.0F);
      this.windowX = (var1 - var3) / 2.0F;
      this.windowY = (var2 - this.windowHeight) / 2.0F;
      float var4 = (this.windowWidth - 225.0F) / 2.0F;
      this.searchWidget.setBounds(this.windowX + this.windowWidth - 8.0F - var4, this.windowY + 7.0F - 1.5F, var4, 19.0F);
      this.categoryPanel.setBounds(this.windowX, this.windowY + 29.0F, 88.0F);
      this.browserWidget
         .setBounds(this.windowX + 88.0F + 8.0F, this.windowY + 29.0F + 8.0F, this.windowWidth - 88.0F - 16.0F, this.windowHeight - 29.0F - 16.0F);
      if (this.showPreview) {
         this.previewWidget.setBounds(this.windowX + this.windowWidth + 8.0F, this.windowY, 106.0F, this.windowHeight);
      }
   }
}
