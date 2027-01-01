package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.item.ItemStack;

public class InventoryPreviewElement implements HudElement {
   private static final String INVENTORY = "Inventory";
   private static final int ITEM_OFFSET = 1;
   private final HudPanel hudPanel;
   private static final int INVENTORY_ROWS = 3;
   private static final int INVENTORY_COLUMNS = 9;
   private static final String UE002 = "\ue002";

   private float getGridHeight() {
      float var1 = 47.0F;
      float var2 = 15.0F;
      return var1 + 2.0F + var2;
   }

   public InventoryPreviewElement(HudPanel var1) {
      this.hudPanel = var1;
   }

   private void renderItems(GuiGraphicsExtractor var1, float var2, float var3) {
      for (int var4 = 0; var4 < 4; var4++) {
         boolean var5 = var4 >= 3;
         float var6 = var3 + this.renderItems(var4);

         for (int var7 = 0; var7 < 9; var7++) {
            float var8 = var2 + var7 * 16.0F;
            ItemStack var9 = this.getItemStack(var4, var7);
            if (!var9.isEmpty()) {
               float var10 = var8 + 1.0F;
               float var11 = var6 + 1.0F;
               String var12 = var9.getCount() > 1 ? String.valueOf(var9.getCount()) : null;
               RoundedRectShader.drawGlowRectCorners(var1, var9, var10, var11, 13.0F, 1.0F, var12);
            }
         }
      }
   }

   private float renderItems(int var1) {
      return var1 < 3 ? var1 * 16.0F : 49.0F;
   }

   @Override
   public void render(HudRenderEvent var1) {
      boolean var2 = mc.gui.screen() instanceof ChatScreen;
      if (mc.player == null && !var2) {
         this.hudPanel.setWidth(0.0F);
         this.hudPanel.setHeight(0.0F);
      } else {
         float var3 = this.hudPanel.getCurrentX();
         float var4 = this.hudPanel.getCurrentY();
         float var5 = 147.0F;
         float var6 = this.getGridHeight();
         float var7 = 15.0F + var6 + 2.0F;
         this.hudPanel.setWidth(var5);
         this.hudPanel.setHeight(var7);
         GuiGraphicsExtractor var8 = var1.getGraphics();
         HudBackgroundRenderer.drawGradientBackground(var3, var4, var5, var7, 1.0F, 5.0F, 5.0F, 5.0F, 5.0F);
         FontManager.semiboldFont[14].drawComponent(var8, INVENTORY, var3 + 5.0F, var4 + 5.0F, HudBackgroundRenderer.getTextColorWithAlpha(1.0F));
         float var9 = FontManager.cosmeticIcons[18].getStringWidth(UE002);
         FontManager.cosmeticIcons[18]
            .drawComponent(var8, UE002, var3 + var5 - var9 - 4.5F, var4 + 4.5F, HudBackgroundRenderer.getAccentColorWithAlpha(1.0F));
         boolean var10 = RenderTaskQueue.isPassActive();
         if (var10) {
            RenderTaskQueue.commitTasks();
         }

         float var11 = var4 + 13.0F + 2.0F;
         this.renderItems(var8, var3 + 2.0F, var11);
         if (var10) {
            RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.HUD);
         }
      }
   }

   private ItemStack getItemStack(int var1, int var2) {
      int var3 = var1 < 3 ? 9 + var1 * 9 + var2 : var2;
      if (mc.player == null) {
         return ItemStack.EMPTY;
      }

      ItemStack var4 = mc.player.getInventory().getItem(var3);
      return var4 == null ? ItemStack.EMPTY : var4;
   }
}
