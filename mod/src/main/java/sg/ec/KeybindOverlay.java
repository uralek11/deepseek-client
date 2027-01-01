package sg.ec;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public class KeybindOverlay {
   private static final String ALT_BINDS = "ALT - бинды";
   private static final String SEARCH = "Поиск...";
   private long filterVersion;
   private final Animation inputFlashAnimation;
   private boolean textSelected;
   private final List<CategoryPanel> categoryPanels;
   private String searchQuery = "";
   private final Animation openAnimation = new Animation(0.0F, 8.0F);
   private boolean visible;

   public void open() {
      this.visible = true;
      this.textSelected = false;
      this.inputFlashAnimation.snapTo(1.0F);
   }

   public KeybindOverlay(List<CategoryPanel> var1) {
      this.inputFlashAnimation = new Animation(0.0F, 4.0F);
      this.categoryPanels = var1;
   }

   public boolean handleKeyPress(KeyEvent var1) {
      if (!this.visible) {
         return false;
      }

      boolean var2 = (var1.modifiers() & 2) != 0;
      switch (var1.key()) {
         case 65:
            if (!var2) {
               return false;
            }

            this.textSelected = !this.searchQuery.isEmpty();
            this.inputFlashAnimation.snapTo(1.0F);
            break;
         case 256:
            this.visible = false;
            this.textSelected = false;
            break;
         case 259:
            if (!this.searchQuery.isEmpty()) {
               this.searchQuery = !var2 && !this.textSelected
                  ? this.searchQuery.substring(0, this.searchQuery.offsetByCodePoints(this.searchQuery.length(), -1))
                  : "";
               this.textSelected = false;
               this.inputFlashAnimation.snapTo(1.0F);
               this.applyFilter();
            }
            break;
         case 261:
            if (this.textSelected) {
               this.searchQuery = "";
               this.textSelected = false;
               this.inputFlashAnimation.snapTo(1.0F);
               this.applyFilter();
            }
            break;
         case 262:
         case 263:
         case 269:
            if (!this.textSelected) {
               return false;
            }

            this.textSelected = false;
            break;
         default:
            return false;
      }

      return true;
   }

   private static String normalizeQuery(String var0) {
      return var0.toLowerCase().replace(" ", "");
   }

   public boolean isVisible() {
      return this.visible;
   }

   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      float var5 = this.getSearchBarX();
      float var6 = this.getSearchBarY();
      if (HoverUtil.isHovered(var2, var3, var5, var6, 90.0F, 18.0F)) {
         CursorManager.requestHand(true);
      }

      this.openAnimation.update(this.visible ? 1.0F : 0.0F);
      this.inputFlashAnimation.update(0.0F);
      int var7 = ThemeColor.HUD_BACKGROUND.applyAlpha(var4);
      int var8 = HudBackgroundRenderer.getAccentColor();
      RoundedRectShader.drawBlurRectUniformDefault(
         var5, var6, 90.0F, 18.0F, 6.0F, ColorUtil.applyAlphaFactor(var7, var4 - 0.06F), ColorUtil.applyAlphaFactor(var7, var4 - 0.4F), 4.0F, var4
      );
      RoundedRectShader.drawBlurRectUniformDefault(var5, var6, 90.0F, 18.0F, 6.0F, ColorUtil.applyAlphaFactor(var8, var4 - 0.98F));
      float var9 = this.inputFlashAnimation.getValue();
      if (var9 > 0.01F) {
         RoundedRectShader.drawGlowRectCorners(var5 - 1.0F, var6 - 1.0F, 92.0F, 20.0F, 7.0F, 0.5F, ThemeColor.ACCENT.getColor(), var4 * var9 * 0.6F);
      }

      AnimatedFont var10 = FontManager.animatedFont[14];
      float var11 = 8.0F;
      float var12 = 90.0F - var11 * 2.0F;
      float var13 = var6 + (18.0F - var10.getLineHeight()) / 2.0F;
      boolean var14 = this.visible && this.textSelected && !this.searchQuery.isEmpty();
      boolean var15 = this.visible && !var14 && System.currentTimeMillis() / 500L % 2L == 0L;
      boolean var16 = this.searchQuery.isEmpty() && !this.visible;
      String var17 = var16 ? SEARCH : this.searchQuery + (var15 ? "_" : "");
      float var18 = var10.getStringWidth(var16 ? var17 : this.searchQuery + (var14 ? "" : "_"));
      float var19 = Math.max(0.0F, var18 - var12);
      float var20 = var5 + var11 - var19;
      int var21 = var16 ? ThemeColor.SEARCH_TEXT_DIM.applyAlpha(var4) : ThemeColor.SEARCH_TEXT.applyAlpha(var4);
      ScissorStack.push(var5 + var11, var6, var12, 18.0);
      if (var14) {
         float var22 = var10.getStringWidth(this.searchQuery) + 2.0F;
         RoundedRectShader.drawBlurRectUniformDefault(
            var20 - 1.0F, var13 - 1.0F, var22, var10.getLineHeight() + 2.0F, 2.0F, ThemeColor.ACCENT.applyAlpha(var4 * 0.3F)
         );
         RoundedRectShader.drawGlowRectCorners(
            var20 - 1.0F, var13 - 1.0F, var22, var10.getLineHeight() + 2.0F, 2.0F, 0.5F, ThemeColor.ACCENT.getColor(), var4 * 0.65F
         );
      }

      var10.drawComponent(var1, var17, var20, var13, var21);
      ScissorStack.pop();
      AnimatedFont var22_2 = FontManager.semiboldFont[13];
      float var23 = var5 + 45.0F - var22_2.getStringWidth(ALT_BINDS) / 2.0F;
      float var24 = var6 + 18.0F + 4.0F;
      var22_2.drawComponent(var1, ALT_BINDS, var23, var24, ThemeColor.SETTING_TEXT_DIM.applyAlpha(var4 * 0.85F));
   }

   public boolean handleMouseClick(MouseButtonEvent var1, float var2, float var3) {
      if (var1.button() != 0) {
         return false;
      }

      this.visible = HoverUtil.isHovered(var2, var3, this.getSearchBarX(), this.getSearchBarY(), 90.0F, 18.0F);
      this.textSelected = false;
      return this.visible;
   }

   private void applyFilter() {
      String var1 = normalizeQuery(this.searchQuery.trim());

      for (CategoryPanel var3 : this.categoryPanels) {
         for (ModuleWidget var5 : var3.getModules()) {
            boolean var6 = var1.isEmpty() || normalizeQuery(var5.getModule().getName()).contains(var1);
            var5.setVisible(var6);
         }
      }

      this.filterVersion++;
   }

   public boolean handleCharTyped(CharacterEvent var1) {
      if (this.visible && var1.isAllowedChatCharacter()) {
         String var2 = var1.codepointAsString();
         String var3 = this.textSelected ? "" : this.searchQuery;
         if (var3.length() + var2.length() > 30) {
            return true;
         }

         this.searchQuery = var3 + var2;
         this.textSelected = false;
         this.inputFlashAnimation.snapTo(1.0F);
         this.applyFilter();
         return true;
      } else {
         return false;
      }
   }

   public long normalizeQuery() {
      return this.filterVersion;
   }

   private float getSearchBarY() {
      CategoryPanel var1 = this.findVisualsPanel();
      return var1 == null ? GuiScaleHelper.getScaledHeight() - 18.0F - 60.0F : var1.getY() + var1.getHeight() + 8.0F;
   }

   private CategoryPanel findVisualsPanel() {
      for (CategoryPanel var2 : this.categoryPanels) {
         if (var2.setCategory() == Category.Visuals) {
            return var2;
         }
      }

      return null;
   }

   public void close() {
      this.visible = false;
      this.textSelected = false;
   }

   public void resetSearch() {
      this.searchQuery = "";
      this.visible = false;
      this.textSelected = false;
      this.applyFilter();
   }

   private float getSearchBarX() {
      CategoryPanel var1 = this.findVisualsPanel();
      return var1 == null ? GuiScaleHelper.getScaledWidth() / 2.0F - 45.0F : var1.getX() + var1.getWidth() / 2.0F - 45.0F;
   }
}
