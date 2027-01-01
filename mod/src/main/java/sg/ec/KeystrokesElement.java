package sg.ec;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import sg.mx.ItemCooldownsCooldownInstanceMixin;
import sg.mx.ItemCooldownsMixin;

public class KeystrokesElement implements HudElement {
   private final String[] keyLabels;
   private static final String CAPS = "CAPS";
   private static final float KEY_HEIGHT = 14.0F;
   private static final String LALT = "LALT";
   private static final String DOWN = "DOWN";
   private static final int FONT_SIZE = 11;
   private static final float EMPTY_LABEL_WIDTH = 8.0F;
   private static final String RIGHT = "RIGHT";
   private static final float ELEMENT_GAP = 2.0F;
   private static final float TEXT_PADDING = 5.0F;
   private static final String ENTR = "ENTR";
   private static final String[] keyNames = new String[]{"R", "F", "X", "C", "V", "M5", "M4", CAPS, LALT, ENTR, DOWN, RIGHT};
   private final Animation[] bindAlphaAnimations;
   private final HudPanel panel;
   private final Animation visibilityAnimation = new Animation(0.0F, 5.0F);
   private static final int SLOT_COUNT = 5;
   private final int[] labelIndices;
   private final Animation[] bindWidthAnimations;
   private final long[] longValue;
   private final boolean[] cyclingFlags;

   private List<KeystrokesElement.ItemSlotLayout> layoutItemRows(List<ServerHelper.ItemKeyEntry> var1, float var2, float var3) {
      List<KeystrokesElement.ItemSlotLayout> var4 = new ArrayList<>();
      if (var1.isEmpty()) {
         return var4;
      }

      List<List<KeystrokesElement.ItemSlotEntry>> var5 = new ArrayList<>();
      List<KeystrokesElement.ItemSlotEntry> var6 = new ArrayList<>();

      for (ServerHelper.ItemKeyEntry var8_2 : var1) {
         if (!var6.isEmpty() && var6.size() >= 5) {
            var5.add(var6);
            var6 = new ArrayList<>();
         }

         var6.add(this.layoutItemRows(var8_2));
      }

      if (!var6.isEmpty()) {
         var5.add(var6);
      }

      if (var5.isEmpty()) {
         return var4;
      }

      float var7 = this.layoutItemRows(var5.getFirst());
      float var8 = var3;

      for (List<KeystrokesElement.ItemSlotEntry> var10 : var5) {
         float var11 = this.layoutItemRows(var10);
         float var12 = var2 + (var7 - var11) * 0.5F;
         float var13 = var12;

         for (KeystrokesElement.ItemSlotEntry var15 : var10) {
            var4.add(var15.toLayout(var13, var8));
            var13 += var15.width + 2.0F;
         }

         var8 += 16.0F;
      }

      return var4;
   }

   private void layoutItemRows(KeystrokesElement.ItemSlotLayout var1, float var2) {
      RoundedRectShader.drawBlurRectUniformDefault(
         var1.x,
         var1.y,
         var1.width,
         14.0F,
         3.0F,
         ThemeColor.HUD_BACKGROUND.applyAlpha(var2 - 0.12F),
         ThemeColor.HUD_BACKGROUND.applyAlpha(var2 - 0.4F),
         2.0F,
         var2
      );
      if (!(var1.cooldownPercent <= 0.0F)) {
         float var3 = var1.y + Mth.floor(14.0F * (1.0F - var1.cooldownPercent));
         float var4 = var1.y + 14.0F - var3;
         int var5 = ColorUtil.applyAlphaFactor(-16777216, var2 * 0.55F);
         RoundedRectShader.drawBlurRectUniformDefault(var1.x, var3, var1.width, var4, 3.0F, var5);
      }
   }

   @Override
   public void render(HudRenderEvent var1) {
      ServerHelper var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(ServerHelper.class);
      List<ServerHelper.ItemKeyEntry> var3 = var2 != null ? var2.onUpdate() : List.of();
      boolean var4 = var3.isEmpty();
      boolean var5 = mc.gui.screen() instanceof ChatScreen;
      float var6 = this.panel.getCurrentX();
      float var7 = this.panel.getCurrentY();
      this.visibilityAnimation.update(var4 && !var5 ? 0.0F : 1.0F);
      float var8 = this.visibilityAnimation.getValue();
      if (var8 <= 0.0F) {
         this.panel.setWidth(0.0F);
         this.panel.setHeight(0.0F);
      } else {
         GuiGraphicsExtractor var9 = var1.getGraphics();
         List<KeystrokesElement.ItemSlotLayout> var10 = var4 && var5 ? this.layoutItemRows(var2, var6, var7) : this.layoutItemRows(var3, var6, var7);
         if (var10.isEmpty() && !var5) {
            this.panel.setWidth(0.0F);
            this.panel.setHeight(0.0F);
         } else {
            float var11 = this.layoutItemRows(var10, var6);
            float var12 = 14.0F;

            for (KeystrokesElement.ItemSlotLayout var14 : var10) {
               var12 = Math.max(var12, var14.y + 14.0F - var7);
            }

            this.panel.setWidth(Math.max(var11, var10.isEmpty() ? 80.0F : var11));
            this.panel.setHeight(var12);
            if (!var10.isEmpty()) {
               this.layoutItemRows(var9, var10, var8);
            }
         }
      }
   }

   private ItemStack layoutItemRows(WantedItem var1) {
      if (mc.player != null) {
         for (int var2 = 0; var2 < 36; var2++) {
            ItemStack var3 = mc.player.getInventory().getItem(var2);
            if (!var3.isEmpty() && AuctionItemMatcher.matches(var3, var1)) {
               return var3.copy();
            }
         }
      }

      return var1.getStack().copy();
   }

   private String formatCooldown(ItemStack var1) {
      if (mc.player == null) {
         return "";
      }

      ItemCooldowns var2 = mc.player.getCooldowns();
      Identifier var3 = var2.getCooldownGroup(var1);
      ItemCooldownsMixin var4 = (ItemCooldownsMixin)var2;
      Map<Identifier, ?> var5 = var4.getCooldowns();
      if (var5.get(var3) instanceof ItemCooldownsCooldownInstanceMixin var7) {
         int var8 = var7.callEndTime() - var4.getTickCount();
         if (var8 <= 0) {
            return "";
         } else {
            float var9 = var8 / 20.0F;
            if (var9 >= 60.0F) {
               return String.format("%d:%02d", (int)(var9 / 60.0F), (int)(var9 % 60.0F));
            } else {
               return var9 >= 10.0F ? String.format("%.0f", var9) : String.format("%.1f", var9);
            }
         }
      } else {
         return "";
      }
   }

   private List<KeystrokesElement.ItemSlotLayout> layoutItemRows(ServerHelper var1, float var2, float var3) {
      List<KeystrokesElement.ItemSlotLayout> var4 = new ArrayList<>();
      if (var1 == null) {
         return var4;
      }

      this.tickLabelCycle();
      List<WantedItem> var5 = var1.collectItems(5);
      float var6 = var2;

      for (int var7 = 0; var7 < var5.size(); var7++) {
         WantedItem var8 = var5.get(var7);
         String var9 = this.keyLabels[var7];
         float var10 = 13.0F + FontManager.semiboldFont[11].getStringWidth(var9) + 2.0F + 5.0F;
         this.bindWidthAnimations[var7].update(var10);
         float var11 = this.bindWidthAnimations[var7].getValue();
         if (var11 < 1.0F) {
            this.bindWidthAnimations[var7].snapTo(var10);
            var11 = var10;
         }

         var4.add(
            new KeystrokesElement.ItemSlotLayout(var6, var3, var11, var8.getStack().copy(), 1, var9, "", 0.0F, false, this.bindAlphaAnimations[var7].getValue())
         );
         var6 += var11 + 2.0F;
      }

      return var4;
   }

   private void tickLabelCycle() {
      long var1 = System.currentTimeMillis();

      for (int var3 = 0; var3 < 5; var3++) {
         Animation var4 = this.bindAlphaAnimations[var3];
         if (!this.cyclingFlags[var3] && var1 >= this.longValue[var3]) {
            this.cyclingFlags[var3] = true;
            var4.update(0.0F);
         }

         if (this.cyclingFlags[var3]) {
            var4.update(0.0F);
            if (var4.isFinished() && var4.getValue() <= 0.01F) {
               this.labelIndices[var3] = (this.labelIndices[var3] + 3 + var3) % keyNames.length;
               this.keyLabels[var3] = keyNames[this.labelIndices[var3]];
               var4.snapTo(0.0F);
               var4.update(1.0F);
               this.cyclingFlags[var3] = false;
               this.longValue[var3] = var1 + 1100L;
            }
         } else {
            var4.update(1.0F);
         }
      }
   }

   private float layoutItemRows(List<KeystrokesElement.ItemSlotLayout> var1, float var2) {
      if (var1.isEmpty()) {
         return 0.0F;
      }

      float var3 = var1.getFirst().y;
      float var4 = var2;

      for (KeystrokesElement.ItemSlotLayout var6 : var1) {
         if (var6.y == var3) {
            var4 = Math.max(var4, var6.x + var6.width);
         }
      }

      return var4 - var2;
   }

   private KeystrokesElement.ItemSlotEntry layoutItemRows(ServerHelper.ItemKeyEntry var1) {
      WantedItem var2 = var1.getItem();
      ItemStack var3 = this.layoutItemRows(var2);
      int var4 = InteractionHelper.getItemCount(var2);
      float var5 = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
      float var6 = mc.player != null ? mc.player.getCooldowns().getCooldownPercent(var3, var5) : 0.0F;
      boolean var7 = var6 > 0.0F;
      boolean var8 = var1.getKeyCode() != -1 && var1.getKeyCode() != -100;
      String var9 = var8 ? KeyName.getKeyLabel(var1.getKeyCode()) : "";
      String var10 = var7 ? this.formatCooldown(var3) : "";
      String var11 = var7 ? var10 : var9;
      float var12 = 3.3333333F;
      float var13 = var11.isEmpty() ? var12 + 8.0F + var12 : 13.0F + FontManager.semiboldFont[11].getStringWidth(var11) + 2.0F + 5.0F;
      return new KeystrokesElement.ItemSlotEntry(var13, var3, var4, var9, var10, var6, var7, 1.0F);
   }

   public KeystrokesElement(HudPanel var1) {
      this.bindAlphaAnimations = new Animation[5];
      this.bindWidthAnimations = new Animation[5];
      this.keyLabels = new String[5];
      this.labelIndices = new int[5];
      this.cyclingFlags = new boolean[5];
      this.longValue = new long[5];
      this.panel = var1;
      long var2 = System.currentTimeMillis();

      for (int var4 = 0; var4 < 5; var4++) {
         this.bindAlphaAnimations[var4] = new Animation(1.0F, 4.5F, Easing.easeInOutSine);
         this.bindWidthAnimations[var4] = new Animation(0.0F, 6.0F, Easing.easeInOutSine);
         this.labelIndices[var4] = var4 % keyNames.length;
         this.keyLabels[var4] = keyNames[this.labelIndices[var4]];
         this.cyclingFlags[var4] = false;
         this.longValue[var4] = var2 + 1100L + var4 * 50L;
      }
   }

   private void layoutItemRows(GuiGraphicsExtractor var1, List<KeystrokesElement.ItemSlotLayout> var2, float var3) {
      if (!RenderTaskQueue.isPassActive()) {
         for (KeystrokesElement.ItemSlotLayout var5 : var2) {
            this.layoutItemRows(var5, var3);
            this.layoutItemRows(var1, var5);
            this.layoutItemRows(var1, var5, var3);
         }
      } else {
         for (KeystrokesElement.ItemSlotLayout var5 : var2) {
            this.layoutItemRows(var5, var3);
         }

         RenderTaskQueue.commitTasks();

         for (KeystrokesElement.ItemSlotLayout var5 : var2) {
            this.layoutItemRows(var1, var5);
         }

         RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.HUD);

         for (KeystrokesElement.ItemSlotLayout var5 : var2) {
            this.layoutItemRows(var1, var5, var3);
         }
      }
   }

   private void layoutItemRows(GuiGraphicsExtractor var1, KeystrokesElement.ItemSlotLayout var2) {
      float var3 = var2.x + 3.3333333F;
      float var4 = var2.y + 2.5F;
      String var5 = var2.count > 1 ? String.valueOf(var2.count) : null;
      RoundedRectShader.drawGlowRectCorners(var1, var2.stack, var3, var4, 8.0F, 1.0F, var5);
   }

   private float layoutItemRows(List<KeystrokesElement.ItemSlotEntry> var1) {
      float var2 = 0.0F;

      for (int var3 = 0; var3 < var1.size(); var3++) {
         if (var3 > 0) {
            var2 += 2.0F;
         }

         var2 += var1.get(var3).width;
      }

      return var2;
   }

   private void layoutItemRows(GuiGraphicsExtractor var1, KeystrokesElement.ItemSlotLayout var2, float var3) {
      float var4 = var3 * var2.bindAlpha;
      if (var2.onCooldown && !var2.cooldownText.isEmpty()) {
         FontManager.semiboldFont[11]
            .drawComponent(
               var1,
               var2.cooldownText,
               var2.x + var2.width - 5.0F - FontManager.semiboldFont[11].getStringWidth(var2.cooldownText),
               var2.y + 3.5F,
               HudBackgroundRenderer.getAccentColorWithAlpha(var4)
            );
      } else {
         if (!var2.bindText.isEmpty()) {
            FontManager.semiboldFont[11]
               .drawComponent(
                  var1,
                  var2.bindText,
                  var2.x + var2.width - 5.0F - FontManager.semiboldFont[11].getStringWidth(var2.bindText),
                  var2.y + 3.5F,
                  HudBackgroundRenderer.getAccentColorWithAlpha(var4)
               );
         }
      }
   }

   private record ItemSlotEntry(
      float width, ItemStack stack, int count, String bindText, String cooldownText, float cooldownPercent, boolean onCooldown, float bindAlpha
   ) {
      KeystrokesElement.ItemSlotLayout toLayout(float var1, float var2) {
         return new KeystrokesElement.ItemSlotLayout(
            var1, var2, this.width, this.stack, this.count, this.bindText, this.cooldownText, this.cooldownPercent, this.onCooldown, this.bindAlpha
         );
      }
   }

   private record ItemSlotLayout(
      float x,
      float y,
      float width,
      ItemStack stack,
      int count,
      String bindText,
      String cooldownText,
      float cooldownPercent,
      boolean onCooldown,
      float bindAlpha
   ) {
   }
}
