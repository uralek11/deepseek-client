package sg.ec;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;

public class CollectorScreen extends Screen implements MinecraftAccess {
   private boolean flag;
   private static final String SEARCH = "Поиск...";
   private final Animation fadeAnimation = new Animation(0.0F, 5.0F, Easing.easeOutSine);
   private boolean presetNameFocused;
   private String priceInput;
   private WantedItem heldItem;
   private static final String COLLECTOR = "Collector";
   private final Screen parentScreen;
   private static final String UNIT_PRICE = "Цена за шт.";
   private static final String BUILD = "Собрать";
   private static final String SAVE = "Сохранить";
   private float tooltipX;
   private int catalogScroll;
   private static final String PRESET = "Пресет...";
   private WantedItem hoveredItem;
   private int priceEditSlot;
   private boolean searchFocused;
   private String searchQuery = "";
   private static final String PLACE_ITEMS_IN_SLOTS = "Поставьте предметы в слоты";
   private static final String RMB_PRICE = "ПКМ — цена";
   private static final String CLEAR = "Очистить";
   private float tooltipY;
   private static final String STOP = "Стоп";
   private boolean flag2;
   private String presetName = "";

   private void renderTooltip(GuiGraphicsExtractor var1, float var2) {
      if (this.hoveredItem != null) {
         AnimatedFont var3 = FontManager.animatedFont[13];
         String var4 = this.hoveredItem.getDisplayName();
         CollectorManager var5 = this.manager();
         int var6 = var5 == null ? 0 : var5.serializeConfig(this.hoveredItem);
         String var7 = var6 > 0 ? "Цена: " + var6 : RMB_PRICE;
         float var8 = Math.max(var3.getStringWidth(var4), var3.getStringWidth(var7)) + 12.0F;
         float var9 = var3.getLineHeight() * 2.0F + 10.0F;
         float var10 = this.tooltipX + 10.0F;
         float var11 = this.tooltipY + 10.0F;
         RenderTaskQueue.runTaskLists(
            () -> {
               GuiTheme.drawBackground(var10, var11, var8, var9, 4.0F, 0.0F, var2);
               var3.drawComponent(var1, var4, var10 + 6.0F, var11 + 4.0F, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var2));
               var3.drawComponent(
                  var1, var7, var10 + 6.0F, var11 + 4.0F + var3.getLineHeight() + 2.0F, ColorUtil.applyAlphaFactor(GuiTheme.getInactiveText(), var2)
               );
            },
            RenderTaskQueue.RenderStage.OVERLAY
         );
      }
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      Vec2 var9 = GuiScaleHelper.scaleMouse((float)var1, (float)var3);
      float var10 = (GuiScaleHelper.getScaledWidth() - 510.0F) / 2.0F;
      float var11 = (GuiScaleHelper.getScaledHeight() - 318.0F) / 2.0F;
      CollectorManager var12 = this.manager();
      if (var12 == null) {
         return super.mouseScrolled(var1, var3, var5, var7);
      } else if (hovered(var9, var10 + 8.0F, var11 + 26.0F + 8.0F + 24.0F, 132.0F, 252.0F)) {
         this.catalogScroll = this.catalogScroll - (int)Math.signum(var7);
         this.catalogScroll = Math.max(0, this.catalogScroll);
         return true;
      } else {
         int var13 = this.hoveredKitSlot(var12, var9, var10, var11);
         if (var13 >= 0 && !var12.getSlot(var13).isEmpty()) {
            int var14 = var12.getSlot(var13).getCount() + (var7 > 0.0 ? 1 : -1);
            var12.setSlotCount(var13, var14);
            return true;
         } else {
            return super.mouseScrolled(var1, var3, var5, var7);
         }
      }
   }

   private static boolean hovered(Vec2 var0, float var1, float var2, float var3, float var4) {
      return var0.x >= var1 && var0.x <= var1 + var3 && var0.y >= var2 && var0.y <= var2 + var4;
   }

   private List<WantedItem> visibleCatalog(CollectorManager var1) {
      String var2 = this.searchQuery.trim().toLowerCase(Locale.ROOT);
      return var1.getAvailableItems().stream().filter(var1x -> var2.isEmpty() || var1x.getDisplayName().toLowerCase(Locale.ROOT).contains(var2)).toList();
   }

   private int hoveredKitSlot(CollectorManager var1, Vec2 var2, float var3, float var4) {
      float var5 = var3 + 8.0F + 140.0F;
      float var6 = var4 + 26.0F + 8.0F + 18.0F;

      for (int var7 = 0; var7 < 4; var7++) {
         if (hovered(var2, var5, var6 + var7 * 22.5F, 20.0F, 20.0F)) {
            return 36 + var7;
         }
      }

      if (hovered(var2, var5, var6 + 90.0F + 4.0F, 20.0F, 20.0F)) {
         return 40;
      }

      float var7_2 = var5 + 20.0F + 8.0F;

      for (int var8 = 9; var8 < 36; var8++) {
         int var9 = (var8 - 9) % 9;
         int var10 = (var8 - 9) / 9;
         if (hovered(var2, var7_2 + var9 * 22.5F, var6 + var10 * 22.5F, 20.0F, 20.0F)) {
            return var8;
         }
      }

      float var8_2 = var6 + 67.5F + 6.0F;

      for (int var9 = 0; var9 < 9; var9++) {
         if (hovered(var2, var7_2 + var9 * 22.5F, var8_2, 20.0F, 20.0F)) {
            return var9;
         }
      }

      return -1;
   }

   public void onClose() {
      this.flag2 = true;
      this.searchFocused = false;
      this.presetNameFocused = false;
      this.flag = false;
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void drawKitSlot(GuiGraphicsExtractor var1, CollectorManager var2, int var3, float var4, float var5, float var6, float var7, float var8) {
      CollectorManager.CollectorSlot var9 = var2.getSlot(var3);
      boolean var10 = var6 >= var4 && var6 <= var4 + 20.0F && var7 >= var5 && var7 <= var5 + 20.0F;
      if (var10) {
         CursorManager.requestHand(true);
         if (!var9.isEmpty()) {
            this.hoveredItem = var9.getItem();
            this.tooltipX = var6;
            this.tooltipY = var7;
         }
      }

      boolean var11 = var10 && this.heldItem != null && var2.canPlaceItem(var3, this.heldItem);
      ItemStack var12 = var9.isEmpty() ? ItemStack.EMPTY : var9.getItem().getStack();
      this.drawSlot(var1, var4, var5, 20.0F, var12, var9.getCount(), var11 || var10, var8);
      if (!var9.getBundle().isEmpty()) {
         FontManager.animatedFont[11]
            .drawComponent(var1, "+" + var9.getBundle().size(), var4 + 20.0F - 10.0F, var5 + 1.0F, ColorUtil.applyAlphaFactor(GuiTheme.drawBackground(), var8));
      }
   }

   private void drawSlot(GuiGraphicsExtractor var1, float var2, float var3, float var4, ItemStack var5, int var6, boolean var7, float var8) {
      GuiTheme.drawBackground(var2, var3, var4, var4, 3.0F, 0.0F, var8);
      RoundedRectShader.drawBlurRectUniformDefault(
         var2, var3, var4, var4, 3.0F, ColorUtil.applyAlphaFactor(GuiTheme.getModuleBackground(), var8 * (var7 ? 0.16F : 0.05F))
      );
      RoundedRectShader.drawGlowRectCorners(var2, var3, var4, var4, 3.0F, 0.55F, GuiTheme.drawBackground(), var8 * (var7 ? 0.55F : 0.18F));
      if (var5 != null && !var5.isEmpty()) {
         float var9 = 14.0F;
         RoundedRectShader.drawGlowRectCorners(var1, var5, var2 + (var4 - var9) / 2.0F, var3 + (var4 - var9) / 2.0F, var9, var8);
         if (var6 > 1) {
            FontManager.animatedFont[11]
               .drawComponent(var1, String.valueOf(var6), var2 + 2.0F, var3 + var4 - 9.0F, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var8));
         }
      }
   }

   private void renderHeld(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      if (this.heldItem != null) {
         RoundedRectShader.drawGlowRectCorners(var1, this.heldItem.getStack(), var2 - 7.0F, var3 - 7.0F, 14.0F, var4);
      }
   }

   private void renderTitle(GuiGraphicsExtractor var1, CollectorManager var2, float var3, float var4, float var5, float var6, float var7) {
      FontManager.animatedFont[16].drawComponent(var1, COLLECTOR, var3 + 12.0F, var4 + 8.0F, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var7));
      if (var2 != null) {
         String var8 = var2.getServer();
         AnimatedFont var9 = FontManager.animatedFont[14];
         float var10 = var9.getStringWidth(var8) + 16.0F;
         float var11 = var3 + 510.0F - var10 - 12.0F;
         float var12 = var4 + 5.0F;
         boolean var13 = var5 >= var11 && var5 <= var11 + var10 && var6 >= var12 && var6 <= var12 + 16.0F;
         if (var13) {
            CursorManager.requestHand(true);
         }

         GuiTheme.drawBackground(var11, var12, var10, 16.0F, 4.0F, 0.0F, var7);
         RoundedRectShader.drawGlowRectCorners(var11, var12, var10, 16.0F, 4.0F, 0.55F, GuiTheme.drawBackground(), var7 * (var13 ? 0.7F : 0.4F));
         var9.drawComponent(var1, var8, var11 + 8.0F, var12 + 3.0F, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var7));
      }
   }

   public void extractBackground(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   public void extractRenderState(@NotNull GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      this.fadeAnimation.update(this.flag2 ? 0.0F : 1.0F);
      float var5 = this.fadeAnimation.getValue();
      if (this.flag2 && var5 <= 0.01F) {
         CursorManager.resetCursor();
         mc.gui.setScreen(this.parentScreen);
      } else {
         CursorManager.resetState();
         this.hoveredItem = null;
         float var6 = (GuiScaleHelper.getScaledWidth() - 510.0F) / 2.0F;
         float var7 = (GuiScaleHelper.getScaledHeight() - 318.0F) / 2.0F;
         float var8 = GuiScaleHelper.getScale();
         float var9 = (float)(mc.mouseHandler.xpos() / var8);
         float var10 = (float)(mc.mouseHandler.ypos() / var8);
         RoundedRectShader.drawBlurRectUniformDefault(
            0.0F, 0.0F, mc.getWindow().getWidth(), mc.getWindow().getHeight(), ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), var5 - 0.67F)
         );
         RoundedRectShader.drawBlurRectUniformDefault(
            var6,
            var7,
            510.0F,
            318.0F,
            9.0F,
            ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), var5 - 0.05F),
            ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), var5 - 0.3F),
            3.0F,
            var5
         );
         RoundedRectShader.drawBlurRectUniformDefault(var6, var7 + 26.0F, 510.0F, 0.6F, ColorUtil.applyAlphaFactor(GuiTheme.getOutline(), var5));
         CollectorManager var11 = this.manager();
         this.renderTitle(var1, var11, var6, var7, var9, var10, var5);
         this.renderCatalog(var1, var11, var6, var7, var9, var10, var5);
         this.renderKit(var1, var11, var6, var7, var9, var10, var5);
         this.renderPresets(var1, var11, var6, var7, var9, var10, var5);
         this.renderTooltip(var1, var5);
         this.renderHeld(var1, var9, var10, var5);
         super.extractRenderState(var1, var2, var3, var4);
         CursorManager.updateCursor();
      }
   }

   private boolean clickSlot(CollectorManager var1, int var2, float var3, float var4, Vec2 var5, int var6) {
      if (!hovered(var5, var3, var4, 20.0F, 20.0F)) {
         return false;
      }

      CollectorManager.CollectorSlot var7 = var1.getSlot(var2);
      if (var6 != 0) {
         if (var6 == 2 && !var7.isEmpty()) {
            this.heldItem = var7.getItem();
            return true;
         } else if (var6 == 1 && !var7.isEmpty()) {
            this.openPrice(var1, var2, var7.getItem());
            return true;
         } else {
            return true;
         }
      } else {
         if (this.heldItem != null) {
            if (var7.isTotem() && !CollectorManager.isTotem(this.heldItem)) {
               var1.addBundleItem(var2, this.heldItem, CollectorManager.setSlotCount(this.heldItem));
            } else {
               var1.setSlotItem(var2, this.heldItem);
            }
         } else if (!var7.isEmpty()) {
            this.heldItem = var7.getItem();
            var1.clearSlot(var2);
         }

         return true;
      }
   }

   private CollectorManager manager() {
      DeepSeekClient var1 = DeepSeekClient.getInstance();
      return var1 == null ? null : var1.getCollectorManager();
   }

   public boolean mouseClicked(@NotNull MouseButtonEvent var1, boolean var2) {
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      float var4 = (GuiScaleHelper.getScaledWidth() - 510.0F) / 2.0F;
      float var5 = (GuiScaleHelper.getScaledHeight() - 318.0F) / 2.0F;
      CollectorManager var6 = this.manager();
      this.searchFocused = false;
      this.presetNameFocused = false;
      this.flag = false;
      if (var6 == null) {
         return super.mouseClicked(var1, var2);
      }

      String var7 = var6.getServer();
      AnimatedFont var8 = FontManager.animatedFont[14];
      float var9 = var8.getStringWidth(var7) + 16.0F;
      float var10 = var4 + 510.0F - var9 - 12.0F;
      if (var1.button() == 0 && hovered(var3, var10, var5 + 5.0F, var9, 16.0F)) {
         var6.toggleServer();
         return true;
      }

      float var11 = var4 + 8.0F;
      float var12 = var5 + 26.0F + 8.0F;
      if (hovered(var3, var11, var12, 132.0F, 18.0F)) {
         this.searchFocused = true;
         return true;
      }

      List<WantedItem> var13 = this.visibleCatalog(var6);
      float var14 = var12 + 24.0F;
      float var15 = 252.0F;
      int var16 = 5;
      float var17 = 22.0F;

      for (int var18_2 = 0; var18_2 < var13.size(); var18_2++) {
         int var19 = var18_2 % var16;
         int var20 = var18_2 / var16 - this.catalogScroll;
         if (var20 >= 0) {
            float var21 = var11 + var19 * (var17 + 2.0F);
            float var22_2 = var14 + var20 * (var17 + 2.0F);
            if (!(var22_2 > var14 + var15) && hovered(var3, var21, var22_2, var17, var17)) {
               if (var1.button() == 0) {
                  this.heldItem = var13.get(var18_2);
                  this.priceEditSlot = -1;
                  int var23 = var6.serializeConfig(this.heldItem);
                  this.priceInput = var23 > 0 ? String.valueOf(var23) : "";
               } else if (var1.button() == 1) {
                  this.openPrice(var6, -1, var13.get(var18_2));
               }

               return true;
            }
         }
      }

      if (this.clickKit(var6, var3, var1.button(), var4, var5)) {
         return true;
      }

      float var18 = var4 + 510.0F - 118.0F - 8.0F;
      float var19_2 = var5 + 26.0F + 8.0F;
      if (hovered(var3, var18, var19_2, 118.0F, 18.0F)) {
         this.presetNameFocused = true;
         return true;
      }

      if (var1.button() == 0 && hovered(var3, var18, var19_2 + 24.0F, 56.0F, 16.0F)) {
         var6.savePresetForNickname(this.presetName);
         return true;
      }

      if (var1.button() == 0 && hovered(var3, var18 + 62.0F, var19_2 + 24.0F, 56.0F, 16.0F)) {
         var6.clearAllSlots();
         this.heldItem = null;
         return true;
      }

      List<CollectorManager.CollectorPreset> var20_2 = var6.getPresets();
      float var21 = var19_2 + 46.0F;

      for (int var22_3 = 0; var22_3 < var20_2.size(); var22_3++) {
         float var23_2 = var21 + var22_3 * 20;
         if (hovered(var3, var18, var23_2, 118.0F, 18.0F)) {
            if (var1.button() == 0) {
               var6.applyPreset(var20_2.get(var22_3));
            } else if (var1.button() == 1) {
               var6.removePreset(var20_2.get(var22_3));
            }

            return true;
         }
      }

      if ((this.heldItem != null || this.priceEditSlot >= 0) && hovered(var3, var18, var5 + 318.0F - 64.0F, 118.0F, 18.0F)) {
         this.flag = true;
         return true;
      }

      CollectorLayoutBot var22 = DeepSeekClient.getInstance().getHandlerManager().getCollectorLayoutBot();
      if (var1.button() == 0 && hovered(var3, var18, var5 + 318.0F - 8.0F - 20.0F, 118.0F, 20.0F)) {
         var22.toggle();
         if (!var22.isRunning()) {
            this.flag2 = false;
         } else {
            this.flag2 = true;
         }

         return true;
      } else {
         if (var1.button() == 0) {
            this.heldItem = null;
         }

         return super.mouseClicked(var1, var2);
      }
   }

   public boolean keyPressed(@NotNull KeyEvent var1) {
      if (var1.key() == 256) {
         this.flag2 = true;
         return true;
      } else if (this.flag && var1.key() == 259 && !this.priceInput.isEmpty()) {
         this.priceInput = this.priceInput.substring(0, this.priceInput.length() - 1);
         this.applyPrice();
         return true;
      } else if (this.presetNameFocused && var1.key() == 259 && !this.presetName.isEmpty()) {
         this.presetName = this.presetName.substring(0, this.presetName.length() - 1);
         return true;
      } else if (this.searchFocused && var1.key() == 259 && !this.searchQuery.isEmpty()) {
         this.searchQuery = this.searchQuery.substring(0, this.searchQuery.length() - 1);
         this.catalogScroll = 0;
         return true;
      } else if (var1.key() == 261 && this.heldItem != null) {
         this.heldItem = null;
         return true;
      } else {
         return super.keyPressed(var1);
      }
   }

   private void renderKit(GuiGraphicsExtractor var1, CollectorManager var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = var3 + 8.0F + 140.0F;
      float var9 = var4 + 26.0F + 8.0F + 18.0F;
      if (var2 != null) {
         for (int var10_2 = 0; var10_2 < 4; var10_2++) {
            this.drawKitSlot(var1, var2, 36 + var10_2, var8, var9 + var10_2 * 22.5F, var5, var6, var7);
         }

         this.drawKitSlot(var1, var2, 40, var8, var9 + 90.0F + 4.0F, var5, var6, var7);
         float var10 = var8 + 20.0F + 8.0F;

         for (int var11_2 = 9; var11_2 < 36; var11_2++) {
            int var12 = (var11_2 - 9) % 9;
            int var13_2 = (var11_2 - 9) / 9;
            this.drawKitSlot(var1, var2, var11_2, var10 + var12 * 22.5F, var9 + var13_2 * 22.5F, var5, var6, var7);
         }

         float var11 = var9 + 67.5F + 6.0F;

         for (int var12 = 0; var12 < 9; var12++) {
            this.drawKitSlot(var1, var2, var12, var10 + var12 * 22.5F, var11, var5, var6, var7);
         }

         AnimatedFont var12_2 = FontManager.animatedFont[13];
         long var13 = var2.getTotalPrice();
         var12_2.drawComponent(
            var1,
            var13 > 0L ? "Итого: " + var13 : PLACE_ITEMS_IN_SLOTS,
            var8,
            var4 + 26.0F + 8.0F,
            ColorUtil.applyAlphaFactor(GuiTheme.getInactiveText(), var7)
         );
      }
   }

   public CollectorScreen() {
      this(Minecraft.getInstance().gui.screen());
   }

   public boolean charTyped(@NotNull CharacterEvent var1) {
      if (this.flag && Character.isDigit(var1.codepoint())) {
         if (this.priceInput.length() < 12) {
            this.priceInput = this.priceInput + var1.codepointAsString();
            this.applyPrice();
         }

         return true;
      } else if (this.presetNameFocused && var1.isAllowedChatCharacter() && this.presetName.length() < 24) {
         this.presetName = this.presetName + var1.codepointAsString();
         return true;
      } else if (this.searchFocused && var1.isAllowedChatCharacter() && this.searchQuery.length() < 30) {
         this.searchQuery = this.searchQuery + var1.codepointAsString();
         this.catalogScroll = 0;
         return true;
      } else {
         return super.charTyped(var1);
      }
   }

   private void applyPrice() {
      CollectorManager var1 = this.manager();
      if (var1 != null) {
         WantedItem var2 = this.priceEditSlot >= 0 ? var1.getSlot(this.priceEditSlot).getItem() : this.heldItem;
         if (var2 != null) {
            int var3 = 0;
            if (!this.priceInput.isBlank()) {
               try {
                  var3 = Integer.parseInt(this.priceInput);
               } catch (NumberFormatException var4) {
                  return;
               }
            }

            var1.setItemPrice(var2, var3);
         }
      }
   }

   private boolean clickKit(CollectorManager var1, Vec2 var2, int var3, float var4, float var5) {
      float var6 = var4 + 8.0F + 140.0F;
      float var7 = var5 + 26.0F + 8.0F + 18.0F;

      for (int var8_2 = 0; var8_2 < 4; var8_2++) {
         if (this.clickSlot(var1, 36 + var8_2, var6, var7 + var8_2 * 22.5F, var2, var3)) {
            return true;
         }
      }

      if (this.clickSlot(var1, 40, var6, var7 + 90.0F + 4.0F, var2, var3)) {
         return true;
      }

      float var8 = var6 + 20.0F + 8.0F;

      for (int var9_2 = 9; var9_2 < 36; var9_2++) {
         int var10 = (var9_2 - 9) % 9;
         int var11 = (var9_2 - 9) / 9;
         if (this.clickSlot(var1, var9_2, var8 + var10 * 22.5F, var7 + var11 * 22.5F, var2, var3)) {
            return true;
         }
      }

      float var9 = var7 + 67.5F + 6.0F;

      for (int var10 = 0; var10 < 9; var10++) {
         if (this.clickSlot(var1, var10, var8 + var10 * 22.5F, var9, var2, var3)) {
            return true;
         }
      }

      return false;
   }

   public CollectorScreen(Screen var1) {
      super(Component.literal(COLLECTOR));
      this.priceInput = "";
      this.priceEditSlot = -1;
      this.parentScreen = var1;
   }

   private void openPrice(CollectorManager var1, int var2, WantedItem var3) {
      this.priceEditSlot = var2;
      this.priceInput = String.valueOf(var1.serializeConfig(var3));
      if (this.priceInput.equals("0")) {
         this.priceInput = "";
      }

      this.flag = true;
      if (var3 != null && var2 < 0) {
         this.heldItem = var3;
      }
   }

   private void renderCatalog(GuiGraphicsExtractor var1, CollectorManager var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = var3 + 8.0F;
      float var9 = var4 + 26.0F + 8.0F;
      float var10 = 132.0F;
      float var11 = 18.0F;
      this.renderField(var1, var8, var9, var10, var11, this.searchQuery, this.searchFocused, SEARCH, var5, var6, var7);
      if (var2 != null) {
         List<WantedItem> var12 = this.visibleCatalog(var2);
         float var13 = var9 + var11 + 6.0F;
         float var14 = 276.0F - var11 - 6.0F;
         int var15 = 5;
         float var16 = 22.0F;
         int var17 = (int)(var14 / (var16 + 2.0F));
         this.catalogScroll = Math.max(0, Math.min(this.catalogScroll, Math.max(0, (var12.size() + var15 - 1) / var15 - var17)));
         ScissorStack.push(var8, var13, var10, var14);

         for (int var18 = 0; var18 < var12.size(); var18++) {
            int var19 = var18 % var15;
            int var20 = var18 / var15 - this.catalogScroll;
            if (var20 >= 0) {
               float var21 = var8 + var19 * (var16 + 2.0F);
               float var22 = var13 + var20 * (var16 + 2.0F);
               if (var22 > var13 + var14) {
                  break;
               }

               WantedItem var23 = var12.get(var18);
               boolean var24 = var5 >= var21 && var5 <= var21 + var16 && var6 >= var22 && var6 <= var22 + var16;
               if (var24) {
                  CursorManager.requestHand(true);
                  this.hoveredItem = var23;
                  this.tooltipX = var5;
                  this.tooltipY = var6;
               }

               this.drawSlot(var1, var21, var22, var16, var23.getStack(), 0, var24 || this.heldItem == var23, var7);
            }
         }

         ScissorStack.pop();
      }
   }

   private void drawButton(
      GuiGraphicsExtractor var1, String var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, boolean var10
   ) {
      boolean var11 = var10 && var7 >= var3 && var7 <= var3 + var5 && var8 >= var4 && var8 <= var4 + var6;
      if (var11) {
         CursorManager.requestHand(true);
      }

      GuiTheme.drawBackground(var3, var4, var5, var6, 4.0F, 0.0F, var9);
      RoundedRectShader.drawGlowRectCorners(var3, var4, var5, var6, 4.0F, 0.55F, GuiTheme.drawBackground(), var9 * (var10 ? (var11 ? 0.75F : 0.4F) : 0.15F));
      AnimatedFont var12 = FontManager.animatedFont[13];
      var12.drawComponent(
         var1,
         var2,
         var3 + (var5 - var12.getStringWidth(var2)) / 2.0F,
         var4 + (var6 - var12.getLineHeight()) / 2.0F,
         ColorUtil.applyAlphaFactor(var10 ? GuiTheme.getHeaderText() : GuiTheme.getInactiveText(), var9)
      );
   }

   private void renderField(
      GuiGraphicsExtractor var1, float var2, float var3, float var4, float var5, String var6, boolean var7, String var8, float var9, float var10, float var11
   ) {
      boolean var12 = var9 >= var2 && var9 <= var2 + var4 && var10 >= var3 && var10 <= var3 + var5;
      if (var12) {
         CursorManager.requestHand(true);
      }

      GuiTheme.drawBackground(var2, var3, var4, var5, 4.0F, 0.0F, var11);
      RoundedRectShader.drawGlowRectCorners(var2, var3, var4, var5, 4.0F, 0.55F, GuiTheme.drawBackground(), var11 * (var7 ? 0.8F : 0.25F));
      boolean var13 = var6.isEmpty() && !var7;
      String var14 = var13 ? var8 : var6 + (var7 && System.currentTimeMillis() / 500L % 2L == 0L ? "_" : "");
      FontManager.animatedFont[13]
         .drawComponent(var1, var14, var2 + 6.0F, var3 + 4.0F, ColorUtil.applyAlphaFactor(var13 ? GuiTheme.getInactiveText() : GuiTheme.getHeaderText(), var11));
   }

   private void renderPresets(GuiGraphicsExtractor var1, CollectorManager var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = var3 + 510.0F - 118.0F - 8.0F;
      float var9 = var4 + 26.0F + 8.0F;
      this.renderField(var1, var8, var9, 118.0F, 18.0F, this.presetName, this.presetNameFocused, PRESET, var5, var6, var7);
      float var10 = var9 + 24.0F;
      this.drawButton(var1, SAVE, var8, var10, 56.0F, 16.0F, var5, var6, var7, true);
      this.drawButton(var1, CLEAR, var8 + 62.0F, var10, 56.0F, 16.0F, var5, var6, var7, var2 != null && var2.hasAnyItem());
      float var11 = var10 + 22.0F;
      if (var2 != null) {
         List<CollectorManager.CollectorPreset> var12 = var2.getPresets();

         for (int var13 = 0; var13 < var12.size(); var13++) {
            CollectorManager.CollectorPreset var14 = var12.get(var13);
            float var15 = var11 + var13 * 20;
            boolean var16 = var14.name().equals(var2.getActivePresetName());
            boolean var17 = var5 >= var8 && var5 <= var8 + 118.0F && var6 >= var15 && var6 <= var15 + 18.0F;
            if (var17) {
               CursorManager.requestHand(true);
            }

            GuiTheme.drawBackground(var8, var15, 118.0F, 18.0F, 3.0F, 0.0F, var7);
            RoundedRectShader.drawGlowRectCorners(var8, var15, 118.0F, 18.0F, 3.0F, 0.55F, GuiTheme.drawBackground(), var7 * (!var16 && !var17 ? 0.2F : 0.65F));
            FontManager.animatedFont[13]
               .drawComponent(var1, var14.name(), var8 + 6.0F, var15 + 4.0F, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var7));
         }
      }

      if (this.heldItem != null || this.priceEditSlot >= 0) {
         float var12_3 = var4 + 318.0F - 78.0F;
         FontManager.animatedFont[13].drawComponent(var1, UNIT_PRICE, var8, var12_3, ColorUtil.applyAlphaFactor(GuiTheme.getInactiveText(), var7));
         this.renderField(var1, var8, var12_3 + 14.0F, 118.0F, 18.0F, this.priceInput, this.flag, "0", var5, var6, var7);
      }

      boolean var12_2 = DeepSeekClient.getInstance().getHandlerManager().getCollectorLayoutBot().isRunning();
      this.drawButton(
         var1, var12_2 ? STOP : BUILD, var8, var4 + 318.0F - 8.0F - 20.0F, 118.0F, 20.0F, var5, var6, var7, var2 != null && (var2.hasAnyItem() || var12_2)
      );
   }
}
