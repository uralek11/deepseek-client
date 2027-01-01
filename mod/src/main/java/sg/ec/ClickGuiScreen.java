package sg.ec;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;

public class ClickGuiScreen extends Screen implements MinecraftAccess {
   private static final String CONST_NULL = "NULL";
   private long lastHoverUpdate;
   private static final List<CategoryPanel> panels = new ArrayList<>();
   private String currentDescription;
   private static boolean themeEditorOpen;
   private final Map<CategoryPanel, PanelRecorder> panelRecorders;
   private final Animation fadeAnimation = new Animation(0.0F, 12.0F);
   private boolean closing;
   private final Animation descriptionAnimation = new Animation(0.0F, 9.0F, Easing.easeOutExpo);
   private boolean eventBusRegistered;
   private static final float PANEL_GAP = 6.0F;
   private static ThemeEditorPanel themeEditorPanel;
   private static KeybindOverlay keybindOverlay;

   private String findHoveredDescription(float var1, float var2) {
      for (CategoryPanel var4 : panels) {
         ModuleWidget var5 = var4.findModuleAt(var1, var2);
         if (var5 != null) {
            String var6 = var5.getModule().setEnabled();
            if (var6 != null && !var6.isBlank() && !var6.equalsIgnoreCase(CONST_NULL)) {
               return var6;
            }

            return null;
         }
      }

      return null;
   }

   private boolean themeEditorVisible() {
      return themeEditorOpen && themeEditorPanel != null && themeEditorPanel.getOpenAnimation().getValue() > 0.001F;
   }

   private void releaseMovementKeys() {
      for (KeyMapping var4 : new KeyMapping[]{mc.options.keyUp, mc.options.keyDown, mc.options.keyLeft, mc.options.keyRight, mc.options.keyJump}) {
         var4.setDown(false);
      }
   }

   private void renderModuleDescription(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      long var5 = keybindOverlay.normalizeQuery();
      if (this.lastHoverUpdate != var5) {
         this.lastHoverUpdate = var5;
         this.currentDescription = "";
         this.descriptionAnimation.snapTo(0.0F);
      }

      String var7 = this.findHoveredDescription(var2, var3);
      boolean var8 = var7 != null && !var7.isBlank();
      if (var8) {
         if (!var7.equals(this.currentDescription)) {
            this.descriptionAnimation.snapTo(0.0F);
         }

         this.currentDescription = var7;
      }

      this.descriptionAnimation.update(var8 ? 1.0F : 0.0F);
      float var9 = this.descriptionAnimation.getValue();
      if (!(var9 <= 0.01F) && !this.currentDescription.isBlank()) {
         AnimatedFont var10 = FontManager.animatedFont[16];
         float var11 = var10.getStringWidth(this.currentDescription);
         float var12 = var10.getLineHeight();
         float var13 = panels.isEmpty() ? GuiScaleHelper.getScaledHeight() / 2.0F : panels.get(0).getY();
         float var14 = GuiScaleHelper.getScaledWidth() / 2.0F - var11 / 2.0F;
         float var15 = var13 - 12.0F - var12 + 6.0F * (1.0F - var9);
         float var16 = var9 * var4;
         int var17 = ThemeColor.DESCRIPTION_TEXT.applyAlpha(var16);
         var10.drawComponent(var1, this.currentDescription, var14, var15, var17);
      }
   }

   private void renderThemeEditor(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      if (themeEditorPanel != null) {
         boolean var5 = themeEditorOpen;
         themeEditorPanel.getOpenAnimation().update(var5 ? 1.0F : 0.0F);
         float var6 = themeEditorPanel.getOpenAnimation().getValue();
         if (!(var6 <= 0.001F)) {
            float var7 = 134.5F * (1.0F - var6);
            float var8 = GuiScaleHelper.getScaledWidth() - 116.5F - 12.0F + var7;
            float var9 = Math.max(4.0F, (GuiScaleHelper.getScaledHeight() - 197.0F) / 2.0F);
            themeEditorPanel.setX(var8);
            themeEditorPanel.getModules(var9);
            themeEditorPanel.render(var1, var2, var3, var4 * var6);
         }
      }
   }

   public boolean mouseClicked(@NotNull MouseButtonEvent var1, boolean var2) {
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      if (this.themeEditorVisible() && themeEditorPanel.mouseClicked(var1, var2)) {
         keybindOverlay.close();
         if (themeEditorPanel.isNameInputFocused()) {
            this.releaseMovementKeys();
         }

         return true;
      } else {
         boolean var4 = keybindOverlay.handleMouseClick(var1, var3.x, var3.y);
         if (var4) {
            this.releaseMovementKeys();
         }

         if (this.anyPanelReverse(var2x -> var2x.handleMouseScrolled(var1, var2))) {
            return true;
         } else if (this.anyPanelReverse(var2x -> var2x.mouseClicked(var1, var2))) {
            return true;
         } else {
            return var4 ? true : super.mouseClicked(var1, var2);
         }
      }
   }

   public boolean mouseReleased(@NotNull MouseButtonEvent var1) {
      if (this.themeEditorVisible() && themeEditorPanel.mouseReleased(var1)) {
         return true;
      } else {
         Vec2 var2 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
         if (this.anyPanelReverse(var1x -> var1x.handleMouseScrolled(var1))) {
            return true;
         } else {
            return this.anyPanelReverse(var1x -> var1x.mouseReleased(var1)) ? true : super.mouseReleased(var1);
         }
      }
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      Vec2 var9 = GuiScaleHelper.scaleMouse((float)var1, (float)var3);
      if (this.themeEditorVisible() && themeEditorPanel.mouseReleased(var9.x, var9.y, var5, var7)) {
         return true;
      } else if (this.anyPanelReverse(var5x -> var5x.handleMouseScrolled(var9.x, var9.y, var5, var7))) {
         return true;
      } else {
         return this.anyPanelReverse(var5x -> var5x.mouseReleased(var9.x, var9.y, var5, var7)) ? true : super.mouseScrolled(var1, var3, var5, var7);
      }
   }

   public void removed() {
      super.removed();

      for (PanelRecorder var2 : this.panelRecorders.values()) {
         RenderTaskQueue.runTaskLists(var2::close, RenderTaskQueue.RenderStage.SCREEN);
      }

      this.panelRecorders.clear();
      if (themeEditorPanel != null) {
         themeEditorPanel.close();
      }

      EventBus.unregister(this);
      this.eventBusRegistered = false;
   }

   public boolean isPauseScreen() {
      return false;
   }

   public boolean mouseDragged(@NotNull MouseButtonEvent var1, double var2, double var4) {
      if (this.themeEditorVisible() && themeEditorPanel.mouseReleased(var1, var2, var4)) {
         return true;
      } else {
         Vec2 var6 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
         if (this.anyPanelReverse(var5 -> var5.handleMouseScrolled(var1, var2, var4))) {
            return true;
         } else {
            return this.anyPanelReverse(var5 -> var5.mouseReleased(var1, var2, var4)) ? true : super.mouseDragged(var1, var2, var4);
         }
      }
   }

   public boolean charTyped(@NotNull CharacterEvent var1) {
      if (this.themeEditorVisible() && themeEditorPanel.handleCharTyped(var1)) {
         return true;
      }

      if (!keybindOverlay.isVisible()) {
         if (this.anyPanelReverse(var1x -> var1x.mouseReleased(var1))) {
            return true;
         } else {
            return this.anyPanelReverse(var1x -> var1x.handleCharTyped(var1)) ? true : super.charTyped(var1);
         }
      } else {
         return keybindOverlay.handleCharTyped(var1) || super.charTyped(var1);
      }
   }

   private void actualClose() {
      CursorManager.resetCursor();
      keybindOverlay.resetSearch();
      super.onClose();
   }

   public void onClose() {
      this.closing = true;
      if (themeEditorPanel != null) {
         themeEditorPanel.close();
      }

      for (CategoryPanel var2 : panels) {
         var2.close();
      }
   }

   public static boolean isThemeEditorOpen() {
      return themeEditorOpen;
   }

   public static void toggleThemeEditor() {
      themeEditorOpen = !themeEditorOpen;
      if (!themeEditorOpen && themeEditorPanel != null) {
         themeEditorPanel.close();
      }
   }

   public void tick() {
      super.tick();
      if ((keybindOverlay == null || !keybindOverlay.isVisible()) && (!themeEditorOpen || themeEditorPanel == null || !themeEditorPanel.isNameInputFocused())) {
         KeyMapping.setAll();
      } else {
         this.releaseMovementKeys();
      }
   }

   private void layoutPanels(CategoryPanel var1, int var2, int var3) {
      float var4 = panels.getFirst().getWidth();
      float var5 = var4 + 6.0F;
      float var6 = (panels.size() - 1) * var5 + var4;
      float var7 = var2 / 2.0F - var6 / 2.0F;
      var1.setX(var7 + var1.setCategory().ordinal() * var5);
      var1.getModules(var3 / 2.0F - var1.floatValue3 / 2.0F);
   }

   public boolean keyReleased(@NotNull KeyEvent var1) {
      if (this.themeEditorVisible() && themeEditorPanel.isNameInputFocused()) {
         return true;
      } else if (this.anyPanelReverse(var1x -> var1x.handleKeyReleased(var1))) {
         return true;
      } else {
         return this.anyPanelReverse(var1x -> var1x.keyReleased(var1)) ? true : super.keyReleased(var1);
      }
   }

   public void extractRenderState(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      this.fadeAnimation.update(this.closing ? 0.0F : 1.0F);
      float var5 = this.fadeAnimation.getValue();
      if (this.closing && var5 <= 0.01F) {
         this.actualClose();
      } else {
         CursorManager.resetState();
         float var6 = GuiScaleHelper.getScale();
         float var7 = (float)(mc.mouseHandler.xpos() / var6);
         float var8 = (float)(mc.mouseHandler.ypos() / var6);
         RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.SCREEN);
         RoundedRectShader.drawBlurRectUniformDefault(
            0.0F,
            0.0F,
            Minecraft.getInstance().getWindow().getWidth(),
            Minecraft.getInstance().getWindow().getHeight(),
            ColorUtil.applyAlphaFactor(GuiTheme.PANEL_BACKGROUND, var5 - 0.67F)
         );
         PanelRecorder.requestCapture();

         for (CategoryPanel var10 : panels) {
            this.layoutPanels(var10, GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight());
            if (!this.closing && var5 == 1.0F) {
               this.panelRecorders
                  .computeIfAbsent(var10, var0 -> new PanelRecorder())
                  .captureToFramebuffer(var10.getX(), var10.getY(), var10.getWidth(), var10.getHeight(), () -> var10.render(var1, var7, var8, var5));
            } else {
               var10.render(var1, var7, var8, var5);
            }
         }

         for (CategoryPanel var10 : panels) {
            var10.renderOverlay(var1, var7, var8, var5);
         }

         keybindOverlay.render(var1, var7, var8, var5);
         this.renderModuleDescription(var1, var7, var8, var5);
         this.renderThemeEditor(var1, var7, var8, var5);
         RenderTaskQueue.popPass();
         CursorManager.updateCursor();
      }
   }

   public boolean keyPressed(@NotNull KeyEvent var1) {
      if (this.themeEditorVisible() && themeEditorPanel.handleKeyPressed(var1)) {
         return true;
      }

      boolean var2 = (var1.modifiers() & 2) != 0;
      if (var2 && var1.key() == 70) {
         if (themeEditorPanel != null) {
            themeEditorPanel.close();
         }

         keybindOverlay.open();
         this.releaseMovementKeys();
         return true;
      } else if (!keybindOverlay.isVisible()) {
         if (this.anyPanelReverse(var1x -> var1x.mouseReleased(var1))) {
            return true;
         } else {
            return this.anyPanelReverse(var1x -> var1x.handleKeyPressed(var1)) ? true : super.keyPressed(var1);
         }
      } else {
         return keybindOverlay.handleKeyPress(var1) || super.keyPressed(var1);
      }
   }

   public ClickGuiScreen(Component var1) {
      super(var1);
      this.currentDescription = "";
      this.lastHoverUpdate = -1L;
      this.panelRecorders = new IdentityHashMap<>();
   }

   private boolean anyPanelReverse(Predicate<CategoryPanel> var1) {
      for (int var2 = panels.size() - 1; var2 >= 0; var2--) {
         if (var1.test(panels.get(var2))) {
            return true;
         }
      }

      return false;
   }

   public void extractBackground(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   protected void init() {
      super.init();
      if (!this.eventBusRegistered) {
         EventBus.register(this);
         this.eventBusRegistered = true;
      }

      if (themeEditorPanel == null) {
         themeEditorPanel = new ThemeEditorPanel();
      }

      if (keybindOverlay == null) {
         keybindOverlay = new KeybindOverlay(panels);
      }

      if (panels.isEmpty()) {
         for (Category var4 : Category.values()) {
            CategoryPanel var5 = new CategoryPanel(var4);

            for (Module var7 : DeepSeekClient.getInstance().getModuleManager().getModules()) {
               if (var7.getCategory() == var4) {
                  var5.getModules().add(new ModuleWidget(var7));
               }
            }

            panels.add(var5);
         }
      }
   }
}
