package sg.ec;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ArmorHudElement implements MinecraftAccess {
   private static final int SLOT_SPACING = 2;
   private static final int BORDER_PADDING = 4;

   private List<ItemStack> getEquippedArmor() {
      List<ItemStack> var1 = new ArrayList<>(4);

      for (EquipmentSlot var5 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack var6 = mc.player.getItemBySlot(var5);
         if (var6 != null && !var6.isEmpty() && var6.getItem() != Items.AIR) {
            var1.add(var6);
         }
      }

      return var1;
   }

   public void render(HotbarPanelEvent var1) {
      if (mc.player != null) {
         List<ItemStack> var2 = this.getEquippedArmor();
         if (!var2.isEmpty()) {
            int var3 = getPanelWidth(var2.size());
            int var4 = var1.getX();
            if (var1.isOffhandRight()) {
               var4 += 82 - var3;
            }

            int var5 = var1.getY();
            GuiGraphicsExtractor var6 = var1.getGraphics();

            for (int var7 = 0; var7 < var2.size(); var7++) {
               int var8 = var4 + 2 + var7 * 20;
               int var9 = var5 + 2;
               int var10 = var8 + 1;
               int var11 = var9 + 1;
               ItemStack var12 = var2.get(var7);
               var6.item(var12, var10, var11);
               var6.itemDecorations(mc.font, var12, var10, var11);
            }
         }
      }
   }

   private static int getPanelWidth(int var0) {
      return var0 <= 0 ? 0 : 4 + var0 * 18 + Math.max(0, var0 - 1) * 2;
   }
}
