package sg.ec;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;

public class AutoBuyScreen extends Screen implements MinecraftAccess {
   private static final String UNIT_PRICE_LABEL = "Цена за шт.:";
   private final Animation gridScrollAnimation;
   private final Animation searchHoverAnimation;
   private final Map<WantedItem, Animation> itemAnimations;
   private boolean priceFieldFocused;
   private WantedItem pendingItem;
   private final Animation tooltipAnimation;
   private static final String NOT_SET = "не задана";
   private final Screen screen2;
   private final AutoBuy autoBuy;
   private final Animation searchFocusAnimation;
   private WantedItem editingItem;
   private final Animation screenFadeAnimation;
   private float tooltipMouseY;
   private WantedItem hoveredItem;
   private String priceInput;
   private WantedItem selectedItem;
   private boolean tooltipVisible;
   private String searchInput = "";
   private float tooltipMouseX;
   private final Animation[] categoryHoverAnimations;
   private final Animation editPanelAnimation;
   private final Animation searchCursorAnimation;
   private final Animation[] categorySelectAnimations;
   private final Animation toggleAnimation;
   private boolean searchFieldFocused = false;
   private static final String AUTOBUY = "Автопокупка";
   private static final int MAX_SEARCH_LENGTH = 30;
   private static final WantedItem.WantedItemCategory[] categories = WantedItem.WantedItemCategory.values();
   private static final String DISABLED = "выключена";
   private static final String PRICE = "Цена...";
   private boolean closing;
   private static final String SEARCH = "Поиск...";
   private static final String ENABLED = "включена";
   private static int selectedCategoryIndex = 0;
   private static final int MAX_PRICE_LENGTH = 12;

   public AutoBuyScreen(Component var1) {
      this(var1, null, Minecraft.getInstance().gui.screen());
   }

   private void renderCategoryLabel(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = FontManager.animatedFont[16];
      String var6 = categories[selectedCategoryIndex].getDisplayName();
      var5.drawComponent(var1, var6, var2 + 12.0F, var3, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var4));
   }

   private void renderSearchField(GuiGraphicsExtractor var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = var2 + 8.0F;
      float var8 = 389.0F;
      boolean var9 = var4 >= var7 && var4 <= var7 + var8 && var5 >= var3 && var5 <= var3 + 20.0F;
      if (var9) {
         CursorManager.requestHand(true);
      }

      this.searchHoverAnimation.update(var9 ? 1.0F : 0.0F);
      this.searchFocusAnimation.update(this.searchFieldFocused ? 1.0F : 0.0F);
      this.searchCursorAnimation.update(0.0F);
      float var10 = this.searchHoverAnimation.getValue();
      float var11 = this.searchFocusAnimation.getValue();
      float var12 = this.searchCursorAnimation.getValue();
      GuiTheme.drawBackground(var7, var3, var8, 20.0F, 5.0F, 0.0F, var6);
      RoundedRectShader.drawBlurRectUniformDefault(
         var7, var3, var8, 20.0F, 5.0F, ColorUtil.applyAlphaFactor(GuiTheme.getModuleBackground(), var6 * var10 * 0.9F)
      );
      RoundedRectShader.drawBlurRectUniformDefault(
         var7, var3, var8, 20.0F, 5.0F, ColorUtil.applyAlphaFactor(GuiTheme.drawBackground(), var6 * (var11 * 0.14F + var10 * 0.045F))
      );
      RoundedRectShader.drawGlowRectCorners(var7, var3, var8, 20.0F, 5.0F, 0.55F, GuiTheme.drawBackground(), var6 * var11);
      RoundedRectShader.drawGlowRectCorners(var7, var3, var8, 20.0F, 5.0F, 0.55F, GuiTheme.drawBackground(), var6 * var12 * 0.45F);
      AnimatedFont var13 = FontManager.animatedFont[14];
      float var14 = 8.0F;
      float var15 = var8 - var14 * 2.0F;
      float var16 = var3 + (20.0F - var13.getLineHeight()) / 2.0F;
      boolean var17 = this.searchFieldFocused && System.currentTimeMillis() / 500L % 2L == 0L;
      boolean var18 = this.searchInput.isEmpty() && !this.searchFieldFocused;
      String var19 = var18 ? SEARCH : this.searchInput + (var17 ? "_" : "");
      int var20 = var18 ? GuiTheme.getInactiveText() : GuiTheme.getHeaderText();
      ScissorStack.push(var7 + var14, var3, var15, 20.0);
      var13.drawComponent(var1, var19, var7 + var14, var16, ColorUtil.applyAlphaFactor(var20, var6));
      ScissorStack.pop();
   }

   public void onClose() {
      this.closing = true;
      this.searchFieldFocused = false;
      this.priceFieldFocused = false;
   }

   public AutoBuyScreen(AutoBuy var1) {
      this(Component.literal(AUTOBUY), var1, Minecraft.getInstance().gui.screen());
   }

   public AutoBuyScreen(Component var1, AutoBuy var2, Screen var3) {
      super(var1);
      this.categoryHoverAnimations = new Animation[categories.length];
      this.categorySelectAnimations = new Animation[categories.length];
      this.itemAnimations = new IdentityHashMap<>();
      this.searchHoverAnimation = new Animation(0.0F, 5.0F, Easing.easeOutSine);
      this.searchFocusAnimation = new Animation(0.0F, 4.5F, Easing.easeOutSine);
      this.searchCursorAnimation = new Animation(0.0F, 5.0F, Easing.easeOutCubic);
      this.gridScrollAnimation = new Animation(0.0F, 9.0F, Easing.easeOutExpo);
      this.tooltipAnimation = new Animation(0.0F, 12.0F, Easing.easeOutSine);
      this.priceInput = "";
      this.priceFieldFocused = false;
      this.editPanelAnimation = new Animation(0.0F, 8.0F, Easing.easeOutSine);
      this.toggleAnimation = new Animation(0.0F, 10.0F, Easing.easeOutSine);
      this.screenFadeAnimation = new Animation(0.0F, 5.0F, Easing.easeOutSine);
      this.autoBuy = var2;
      this.screen2 = var3;
      selectedCategoryIndex = Math.max(0, Math.min(selectedCategoryIndex, categories.length - 1));

      for (int var4 = 0; var4 < categories.length; var4++) {
         this.categoryHoverAnimations[var4] = new Animation(0.0F, 5.0F, Easing.easeOutSine);
         this.categorySelectAnimations[var4] = new Animation(0.0F, 4.25F, Easing.easeOutSine);
      }
   }

   private void renderEditPanel(GuiGraphicsExtractor var1, float var2, float var3, float var4, float var5, float var6) {
      WantedItem var7 = this.editingItem;
      float var8 = var2 + 405.0F + 8.0F;
      float var9 = var3;
      int var10 = ColorUtil.applyAlphaFactor(GuiTheme.getOutline(), var6);
      int var11 = ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), var6);
      int var12 = ColorUtil.applyAlphaFactor(GuiTheme.getInactiveText(), var6);
      RoundedRectShader.drawBlurRectUniformDefault(
         var8, var9, 128.0F, 81.0F, 9.0F, var11, ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), Math.max(0.0F, var6 - 0.3F)), 3.0F, var6
      );
      RoundedRectShader.drawGlowRectCorners(var8, var9, 128.0F, 81.0F, 9.0F, 0.5F, var10, var6 * 0.75F);
      AnimatedFont var13 = FontManager.animatedFont[14];
      int var14 = ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var6);
      float var15 = 98.0F;
      ScissorStack.push(var8 + 8.0F, var9, var15, 8.0F + var13.getLineHeight());
      var13.drawComponent(var1, var7.getDisplayName(), var8 + 8.0F, var9 + 8.0F, var14);
      ScissorStack.pop();
      float var16 = var8 + 128.0F - 8.0F - 10.0F;
      float var17 = var9 + 8.0F - 1.0F;
      boolean var18 = var4 >= var16 && var4 <= var16 + 10.0F && var5 >= var17 && var5 <= var17 + 10.0F;
      if (var18) {
         CursorManager.requestHand(true);
      }

      int var19 = ColorUtil.withAlpha(var18 ? GuiTheme.getHeaderText() : GuiTheme.getInactiveText(), (int)(var6 * 255.0F));
      var13.drawComponent(var1, "x", var16 + (10.0F - var13.getStringWidth("x")) / 2.0F, var17, var19);
      AnimatedFont var20 = FontManager.animatedFont[14];
      float var21 = var9 + 26.0F;
      var20.drawComponent(var1, AUTOBUY, var8 + 8.0F, var21 + (15.0F - var20.getLineHeight()) / 2.0F, var12);
      float var22 = var8 + 128.0F - 8.0F - 8.0F;
      float var23 = var21 + 3.5F;
      boolean var24 = var4 >= var22 && var4 <= var22 + 8.0F && var5 >= var23 && var5 <= var23 + 8.0F;
      if (var24) {
         CursorManager.requestHand(true);
      }

      this.toggleAnimation.update(var7.isEnabled() ? 1.0F : 0.0F);
      float var25 = this.toggleAnimation.getValue();
      int var26 = ColorUtil.rgb(ThemeColor.TOGGLE_OFF.applyAlpha(1.0F), ThemeColor.TOGGLE_ON.applyAlpha(1.0F), var25);
      RoundedRectShader.drawBlurRectUniformDefault(var22, var23, 8.0F, 8.0F, 1.5F, ColorUtil.withAlpha(var26, (int)(var6 * 255.0F)));
      AnimatedFont var27 = FontManager.guiIcons[9];
      float var28 = var27.getLineHeight();
      String var29 = "h";
      float var30 = var27.getStringWidth(var29);
      var27.drawComponent(
         var1,
         var29,
         var22 + (8.0F - var30) / 2.0F,
         var23 + (8.0F - var28) / 2.0F,
         ColorUtil.withAlpha(ThemeColor.TOGGLE_ICON.applyAlpha(1.0F), (int)(var6 * (1.0F - var25) * 255.0F))
      );
      String var31 = "i";
      float var32 = var27.getStringWidth(var31);
      var27.drawComponent(
         var1,
         var31,
         var22 + (8.0F - var32) / 2.0F,
         var23 + (8.0F - var28) / 2.0F,
         ColorUtil.withAlpha(ThemeColor.TOGGLE_ICON.applyAlpha(1.0F), (int)(var6 * var25 * 255.0F))
      );
      float var33 = var9 + 46.0F;
      var20.drawComponent(var1, UNIT_PRICE_LABEL, var8 + 8.0F, var33, var12);
      float var34 = var9 + 58.0F;
      float var35 = 112.0F;
      boolean var36 = var4 >= var8 + 8.0F && var4 <= var8 + 8.0F + var35 && var5 >= var34 && var5 <= var34 + 15.0F;
      if (var36) {
         CursorManager.requestHand(true);
      }

      int var37 = ColorUtil.withAlpha(this.priceFieldFocused ? GuiTheme.drawBackground() : GuiTheme.getBorder(), (int)(var6 * 255.0F));
      RoundedRectShader.drawBlurRectUniformDefault(var8 + 8.0F - 0.5F, var34 - 0.5F, var35 + 1.0F, 16.0F, 5.0F, var37);
      RoundedRectShader.drawBlurRectUniformDefault(
         var8 + 8.0F, var34, var35, 15.0F, 5.0F, ColorUtil.withAlpha(GuiTheme.getOverlayBackground(), (int)(var6 * 255.0F))
      );
      AnimatedFont var38 = FontManager.animatedFont[14];
      boolean var39 = this.priceFieldFocused && System.currentTimeMillis() / 500L % 2L == 0L;
      boolean var40 = this.priceInput.isEmpty() && !this.priceFieldFocused;
      String var41 = var40 ? PRICE : this.priceInput + (var39 ? "_" : "");
      int var42 = ColorUtil.withAlpha(var40 ? GuiTheme.getInactiveText() : GuiTheme.getHeaderText(), (int)(var6 * 255.0F));
      float var43 = var34 + (15.0F - var38.getLineHeight()) / 2.0F;
      ScissorStack.push(var8 + 8.0F + 6.0F, var34, var35 - 12.0F, 15.0);
      var38.drawComponent(var1, var41, var8 + 8.0F + 6.0F, var43, var42);
      ScissorStack.pop();
   }

   public boolean isPauseScreen() {
      return false;
   }

   public boolean charTyped(@NotNull CharacterEvent var1) {
      if (this.priceFieldFocused && Character.isDigit(var1.codepoint())) {
         if (this.priceInput.length() < 12) {
            this.priceInput = this.priceInput + var1.codepointAsString();
            if (this.editingItem != null) {
               this.editingItem.setPrice(this.priceInput);
            }
         }

         return true;
      } else if (this.searchFieldFocused && var1.isAllowedChatCharacter()) {
         if (this.searchInput.length() < 30) {
            this.searchInput = this.searchInput + var1.codepointAsString();
            this.searchCursorAnimation.snapTo(1.0F);
         }

         return true;
      } else {
         return super.charTyped(var1);
      }
   }

   public boolean keyPressed(@NotNull KeyEvent var1) {
      boolean var2 = (var1.modifiers() & 2) != 0;
      if (this.priceFieldFocused) {
         switch (var1.key()) {
            case 256:
            case 257:
               this.priceFieldFocused = false;
               break;
            case 258:
            default:
               return super.keyPressed(var1);
            case 259:
               if (!this.priceInput.isEmpty()) {
                  this.priceInput = var2 ? "" : this.priceInput.substring(0, this.priceInput.length() - 1);
                  if (this.editingItem != null) {
                     this.editingItem.setPrice(this.priceInput);
                  }
               }
         }

         return true;
      } else {
         if (!this.searchFieldFocused) {
            return super.keyPressed(var1);
         }

         switch (var1.key()) {
            case 256:
               this.searchFieldFocused = false;
               break;
            case 259:
               if (!this.searchInput.isEmpty()) {
                  this.searchInput = var2 ? "" : this.searchInput.substring(0, this.searchInput.length() - 1);
                  this.searchCursorAnimation.snapTo(1.0F);
               }
               break;
            default:
               return super.keyPressed(var1);
         }

         return true;
      }
   }

   private float computeGridTop(float var1) {
      float var2 = this.getSearchY(var1);
      float var3 = var2 + 20.0F + 10.0F;
      return var3 + FontManager.animatedFont[16].getLineHeight() + 8.0F;
   }

   private List<WantedItem> getVisibleItems() {
      String var1 = this.searchInput.trim().toLowerCase(Locale.ROOT);
      List<WantedItem> var2 = new ArrayList<>();

      for (WantedItem var4 : ServerItemsCatalog.getByCategory(AutoBuy.mode.get())) {
         if (!var1.isEmpty()) {
            if (var4.getDisplayName().toLowerCase(Locale.ROOT).contains(var1)) {
               var2.add(var4);
            }
         } else if (var4.getCategory() == categories[selectedCategoryIndex]) {
            var2.add(var4);
         }
      }

      return var2;
   }

   private void renderTooltip(GuiGraphicsExtractor var1, WantedItem var2, float var3, float var4, float var5, float var6, float var7) {
      RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.OVERLAY);
      Runnable var8 = () -> {
         if (TextureManager.isVulkan()) {
            TextureManager.clearScissorRect();
         } else {
            GlStateManager._disableScissorTest();
         }
      };
      if (RenderTaskQueue.isPassActive()) {
         RenderTaskQueue.runTaskLists(var8);
      } else {
         var8.run();
      }

      List<String> var9 = new ArrayList<>();
      var9.add(var2.getDisplayName());
      if (var2.isEnabled() || !var2.getPrice().isBlank()) {
         String var10_2 = var2.getPrice().isBlank() ? NOT_SET : var2.getPrice();
         var9.add("Цена: " + var10_2);
         var9.add("Автопокупка: " + (var2.isEnabled() ? ENABLED : DISABLED));
      }

      AnimatedFont var10 = FontManager.animatedFont[14];
      float var11 = 6.0F;
      float var12 = 2.0F;
      float var13 = 0.0F;

      for (String var15_2 : var9) {
         var13 = Math.max(var13, var10.getStringWidth(var15_2));
      }

      float var14 = var13 + var11 * 2.0F;
      float var15 = var9.size() * var10.getLineHeight() + (var9.size() - 1) * var12 + var11;
      float var16 = 12.0F;
      float var17 = var3 + var16;
      if (var17 + var14 > var6 + 405.0F) {
         var17 = var3 - var16 - var14;
      }

      if (var17 < var6) {
         var17 = var3 + var16;
      }

      float var18 = var4 + var16;
      int var19 = ColorUtil.applyAlphaFactor(GuiTheme.getBorder(), var5);
      int var20 = ColorUtil.applyAlphaFactor(GuiTheme.getOverlayBackground(), var5);
      int var21 = ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var5);
      int var22 = ColorUtil.applyAlphaFactor(GuiTheme.getInactiveText(), var5);
      RoundedRectShader.drawBlurRectUniformDefault(var17 - 0.5F, var18 - 0.5F, var14 + 1.0F, var15 + 1.0F, 4.0F, var19);
      RoundedRectShader.drawBlurRectUniformDefault(var17, var18, var14, var15, 4.0F, var20);
      float var23 = var18 + var11 / 2.0F;

      for (int var24 = 0; var24 < var9.size(); var24++) {
         int var25 = var24 == 0 ? var21 : var22;
         var10.drawComponent(var1, var9.get(var24), var17 + var11, var23, var25);
         var23 += var10.getLineHeight() + var12;
      }

      RenderTaskQueue.popPass();
   }

   private void renderCategoryBar(GuiGraphicsExtractor var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = var3 + 300.0F - 34.0F;
      float var8 = 405.0F / categories.length;
      AnimatedFont var9 = FontManager.animatedFont[16];

      for (int var10 = 0; var10 < categories.length; var10++) {
         float var11 = var2 + var10 * var8;
         boolean var12 = var10 == selectedCategoryIndex;
         boolean var13 = var4 >= var11 && var4 <= var11 + var8 && var5 >= var7 && var5 <= var7 + 34.0F;
         if (var13) {
            CursorManager.requestHand(true);
         }

         this.categoryHoverAnimations[var10].update(var13 && !var12 ? 1.0F : 0.0F);
         this.categorySelectAnimations[var10].update(var12 ? 1.0F : 0.0F);
         float var14 = this.categoryHoverAnimations[var10].getValue();
         float var15 = this.categorySelectAnimations[var10].getValue();
         float var16 = var11 + 4.0F;
         float var17 = var7 + 4.0F;
         float var18 = var8 - 8.0F;
         float var19 = 26.0F;
         float var20 = Math.max(var15, var14);
         GuiTheme.drawBackground(var16, var17, var18, var19, 6.0F, 0.0F, var6);
         RoundedRectShader.drawBlurRectUniformDefault(
            var16, var17, var18, var19, 6.0F, ColorUtil.applyAlphaFactor(GuiTheme.getModuleBackground(), var6 * (var14 * 0.9F + var15 * 0.62F))
         );
         RoundedRectShader.drawBlurRectUniformDefault(
            var16, var17, var18, var19, 6.0F, ColorUtil.applyAlphaFactor(GuiTheme.drawBackground(), var6 * (var15 * 0.16F + var14 * 0.07F))
         );
         RoundedRectShader.drawGlowRectCorners(
            var16, var17, var18, var19, 6.0F, 0.55F, GuiTheme.drawBackground(), var6 * Math.max(var15 * 0.85F, var14 * 0.32F)
         );
         String var21 = categories[var10].getDisplayName();
         float var22 = var11 + (var8 - var9.getStringWidth(var21)) / 2.0F;
         float var23 = var7 + (34.0F - var9.getLineHeight()) / 2.0F;
         int var24 = ColorUtil.rgb(GuiTheme.getInactiveText(), GuiTheme.getHeaderText(), var20);
         var9.drawComponent(var1, var21, var22, var23, ColorUtil.applyAlphaFactor(var24, var6));
      }
   }

   private float getSearchY(float var1) {
      return var1 + 26.0F + 8.0F;
   }

   private void renderItemGrid(GuiGraphicsExtractor var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      List<WantedItem> var8 = this.getVisibleItems();
      this.itemAnimations.keySet().retainAll(var8);
      float var9 = var3 + 300.0F - 34.0F - 8.0F;
      float var10 = var2 + 8.0F;
      float var11 = var2 + 405.0F - 8.0F;
      int var12 = Math.max(1, (int)((var11 - var10 + 4.0F) / 26.0F));
      float var13 = var4 - 6.0F;
      boolean var14 = var5 >= var10 && var5 <= var11 && var6 >= var4 && var6 <= var9;
      this.gridScrollAnimation.update(0.0F);
      float var15 = this.gridScrollAnimation.getValue();
      float var16 = 1.0F - Math.min(1.0F, Math.abs(var15) / 50.0F);
      float var17 = GuiScaleHelper.getScaleRatio();
      int var18 = Math.round(var10 * var17);
      int var19 = Math.round(var13 * var17);
      int var20 = Math.round(var11 * var17);
      int var21 = Math.round(var9 * var17);
      ScissorStack.push(var10, var13, var11 - var10, var9 - var13);
      var1.enableScissor(var18, var19, var20, var21);

      for (int var22 = 0; var22 < var8.size(); var22++) {
         int var23 = var22 % var12;
         int var24 = var22 / var12;
         float var25 = var10 + var23 * 26.0F + var15;
         float var26 = var4 + var24 * 26.0F;
         if (var26 > var9) {
            break;
         }

         WantedItem var27 = var8.get(var22);
         boolean var28 = var14 && var5 >= var25 && var5 <= var25 + 22.0F && var6 >= var26 && var6 <= var26 + 22.0F;
         Animation var29 = this.itemAnimations.computeIfAbsent(var27, var0 -> new Animation(0.0F, 5.0F, Easing.easeOutSine));
         var29.update(var28 ? 1.0F : 0.0F);
         if (var28) {
            CursorManager.requestHand(true);
            this.tooltipVisible = true;
            if (var27 != this.hoveredItem) {
               this.tooltipAnimation.snapTo(0.0F);
               this.hoveredItem = var27;
            }

            this.tooltipMouseX = var5;
            this.tooltipMouseY = var6;
         }

         float var30 = var29.getValue();
         float var31 = var27.isEnabled() ? 1.0F : 0.0F;
         float var32 = var7 * var16;
         GuiTheme.drawBackground(var25, var26, 22.0F, 22.0F, 2.0F, 0.0F, var32);
         RoundedRectShader.drawBlurRectUniformDefault(
            var25, var26, 22.0F, 22.0F, 2.0F, ColorUtil.applyAlphaFactor(GuiTheme.getModuleBackground(), var32 * var30 * 0.9F)
         );
         RoundedRectShader.drawBlurRectUniformDefault(
            var25, var26, 22.0F, 22.0F, 2.0F, ColorUtil.applyAlphaFactor(GuiTheme.drawBackground(), var32 * (var31 * 0.11F + var30 * 0.045F))
         );
         RoundedRectShader.drawGlowRectCorners(
            var25, var26, 22.0F, 22.0F, 2.0F, 0.55F, GuiTheme.drawBackground(), var32 * Math.max(var31 * 0.85F, var30 * 0.32F)
         );
         float var33 = 1.0F + var30 * 0.1F;
         float var34 = 16.0F * var33;
         float var35 = (22.0F - var34) / 2.0F;
         RoundedRectShader.drawGlowRectCorners(var1, var27.getStack(), var25 + var35, var26 + var35, var34, var32);
      }

      var1.disableScissor();
      ScissorStack.pop();
   }

   public boolean mouseClicked(@NotNull MouseButtonEvent var1, boolean var2) {
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      float var4 = (GuiScaleHelper.getScaledWidth() - 405.0F) / 2.0F;
      float var5 = (GuiScaleHelper.getScaledHeight() - 300.0F) / 2.0F;
      WantedItem var6 = var1.button() == 1 ? this.getItemAt(var4, var5, this.computeGridTop(var5), var3.x, var3.y) : null;
      if (this.editingItem != null && this.editPanelAnimation.getValue() > 0.5F) {
         float var7 = var4 + 405.0F + 8.0F;
         float var8 = var5;
         boolean var9 = var3.x >= var7 && var3.x <= var7 + 128.0F && var3.y >= var8 && var3.y <= var8 + 81.0F;
         if (var9) {
            float var10_2 = var7 + 128.0F - 8.0F - 10.0F;
            float var11 = var8 + 8.0F - 1.0F;
            if (var3.x >= var10_2 && var3.x <= var10_2 + 10.0F && var3.y >= var11 && var3.y <= var11 + 10.0F) {
               this.selectedItem = null;
               this.pendingItem = null;
               this.priceFieldFocused = false;
               return true;
            }

            float var12 = var8 + 26.0F;
            float var13_2 = var7 + 128.0F - 8.0F - 8.0F;
            float var14 = var12 + 3.5F;
            if (var3.x >= var13_2 && var3.x <= var13_2 + 8.0F && var3.y >= var14 && var3.y <= var14 + 8.0F) {
               this.editingItem.setEnabled(!this.editingItem.isEnabled());
               this.priceFieldFocused = false;
               return true;
            }

            float var15 = var8 + 58.0F;
            float var16 = 112.0F;
            if (var3.x >= var7 + 8.0F && var3.x <= var7 + 8.0F + var16 && var3.y >= var15 && var3.y <= var15 + 15.0F) {
               this.priceFieldFocused = true;
               this.searchFieldFocused = false;
               return true;
            }

            this.priceFieldFocused = false;
            return true;
         }

         if (var6 == null) {
            this.selectedItem = null;
            this.pendingItem = null;
            this.priceFieldFocused = false;
         }
      }

      float var7 = var4 + 8.0F;
      float var8 = this.getSearchY(var5);
      float var9_2 = 389.0F;
      boolean var10 = var3.x >= var7 && var3.x <= var7 + var9_2 && var3.y >= var8 && var3.y <= var8 + 20.0F;
      this.searchFieldFocused = var10;
      if (var10) {
         return true;
      }

      float var11 = var5 + 300.0F - 34.0F;
      if (var3.x >= var4 && var3.x <= var4 + 405.0F && var3.y >= var11 && var3.y <= var11 + 34.0F) {
         float var12 = 405.0F / categories.length;
         int var13 = (int)((var3.x - var4) / var12);
         if (var13 >= 0 && var13 < categories.length && var13 != selectedCategoryIndex) {
            this.gridScrollAnimation.snapTo(var13 > selectedCategoryIndex ? 50.0F : -50.0F);
            selectedCategoryIndex = var13;
            return true;
         }
      }

      if (var1.button() == 1) {
         WantedItem var12_2 = var6;
         if (var12_2 != null) {
            if (this.selectedItem == var12_2) {
               this.selectedItem = null;
               this.pendingItem = null;
            } else if (this.selectedItem == null) {
               this.editPanelAnimation.snapTo(0.0F);
               this.selectedItem = var12_2;
               this.editingItem = var12_2;
               this.priceInput = var12_2.getPrice();
               this.toggleAnimation.snapTo(var12_2.isEnabled() ? 1.0F : 0.0F);
               this.priceFieldFocused = false;
            } else {
               this.selectedItem = var12_2;
               this.pendingItem = var12_2;
            }

            return true;
         }
      }

      return super.mouseClicked(var1, var2);
   }

   public AutoBuyScreen(Component var1, AutoBuy var2) {
      this(var1, var2, Minecraft.getInstance().gui.screen());
   }

   public AutoBuy getAutoBuy() {
      return this.autoBuy;
   }

   private WantedItem getItemAt(float var1, float var2, float var3, float var4, float var5) {
      List<WantedItem> var6 = this.getVisibleItems();
      float var7 = var2 + 300.0F - 34.0F - 8.0F;
      float var8 = var1 + 8.0F;
      float var9 = var1 + 405.0F - 8.0F;
      int var10 = Math.max(1, (int)((var9 - var8 + 4.0F) / 26.0F));
      float var11 = this.gridScrollAnimation.getValue();

      for (int var12 = 0; var12 < var6.size(); var12++) {
         int var13 = var12 % var10;
         int var14 = var12 / var10;
         float var15 = var8 + var13 * 26.0F + var11;
         float var16 = var3 + var14 * 26.0F;
         if (var16 > var7) {
            break;
         }

         if (var4 >= var15 && var4 <= var15 + 22.0F && var5 >= var16 && var5 <= var16 + 22.0F) {
            return var6.get(var12);
         }
      }

      return null;
   }

   public void extractBackground(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   public void extractRenderState(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      this.screenFadeAnimation.update(this.closing ? 0.0F : 1.0F);
      float var5 = this.screenFadeAnimation.getValue();
      if (this.closing && var5 <= 0.01F) {
         CursorManager.resetCursor();
         mc.gui.setScreen(this.screen2);
      } else {
         CursorManager.resetState();
         this.tooltipVisible = false;
         RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.SCREEN);
         float var6 = (GuiScaleHelper.getScaledWidth() - 405.0F) / 2.0F;
         float var7 = (GuiScaleHelper.getScaledHeight() - 300.0F) / 2.0F;
         float var8 = GuiScaleHelper.getScale();
         float var9 = (float)(mc.mouseHandler.xpos() / var8);
         float var10 = (float)(mc.mouseHandler.ypos() / var8);
         RoundedRectShader.drawBlurRectUniformDefault(
            0.0F, 0.0F, mc.getWindow().getWidth(), mc.getWindow().getHeight(), ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), var5 - 0.67F)
         );
         RoundedRectShader.drawBlurRectUniformDefault(
            var6,
            var7,
            405.0F,
            300.0F,
            9.0F,
            ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), var5 - 0.05F),
            ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), var5 - 0.3F),
            3.0F,
            var5
         );
         RoundedRectShader.drawBlurRectUniformDefault(var6, var7 + 26.0F, 405.0F, 0.6F, ColorUtil.applyAlphaFactor(GuiTheme.getOutline(), var5));
         AnimatedFont var11 = FontManager.animatedFont[18];
         String var12 = AUTOBUY;
         float var13 = var6 + (405.0F - var11.getStringWidth(var12)) / 2.0F;
         float var14 = var7 + (26.0F - var11.getLineHeight()) / 2.0F;
         var11.drawComponent(var1, var12, var13, var14, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var5));
         float var15 = this.getSearchY(var7);
         this.renderSearchField(var1, var6, var15, var9, var10, var5);
         float var16 = var15 + 20.0F + 10.0F;
         this.renderCategoryLabel(var1, var6, var16, var5);
         float var17 = this.computeGridTop(var7);
         this.renderItemGrid(var1, var6, var7, var17, var9, var10, var5);
         this.renderCategoryBar(var1, var6, var7, var9, var10, var5);
         this.editPanelAnimation.update(this.pendingItem != null ? 0.0F : (this.selectedItem != null ? 1.0F : 0.0F));
         if (this.pendingItem != null && this.editPanelAnimation.getValue() < 0.02F) {
            this.editingItem = this.pendingItem;
            this.priceInput = this.pendingItem.getPrice();
            this.toggleAnimation.snapTo(this.pendingItem.isEnabled() ? 1.0F : 0.0F);
            this.priceFieldFocused = false;
            this.pendingItem = null;
         }

         float var18 = this.editPanelAnimation.getValue();
         if (var18 > 0.01F && this.editingItem != null) {
            this.renderEditPanel(var1, var6, var7, var9, var10, var18 * var5);
         }

         RenderTaskQueue.popPass();
         RenderTaskQueue.commitTasks();
         this.tooltipAnimation.update(this.tooltipVisible ? 1.0F : 0.0F);
         float var19 = this.tooltipAnimation.getValue();
         if (var19 > 0.01F && this.hoveredItem != null) {
            this.renderTooltip(var1, this.hoveredItem, this.tooltipMouseX, this.tooltipMouseY, var19 * var5, var6, var7);
         }

         super.extractRenderState(var1, var2, var3, var4);
         CursorManager.updateCursor();
      }
   }
}
