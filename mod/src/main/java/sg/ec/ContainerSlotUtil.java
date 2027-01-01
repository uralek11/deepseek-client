package sg.ec;

import net.minecraft.world.inventory.AbstractContainerMenu;

final class ContainerSlotUtil {
   static int inventorySlotToMenu(int var0) {
      if (var0 == 40) {
         return 45;
      } else if (var0 >= 36) {
         return 5 + (var0 - 36);
      } else {
         return var0 <= 8 ? 36 + var0 : var0;
      }
   }

   static int findFirstEmptySlot(AbstractContainerMenu var0, int var1, int var2) {
      for (int var3 = var1; var3 <= var2; var3++) {
         if (var0.getSlot(var3).getItem().isEmpty()) {
            return var3;
         }
      }

      return -1;
   }

   static int findFirstEmptySlot(AbstractContainerMenu var0) {
      int var1 = var0.slots.size();
      return var1 <= 36 ? 0 : var1 - 36;
   }

   static int menuSlotToInventory(int var0) {
      if (var0 == 45) {
         return 40;
      } else if (var0 >= 5 && var0 <= 8) {
         return 44 - (var0 - 5);
      } else if (var0 >= 36 && var0 <= 44) {
         return var0 - 36;
      } else {
         return var0 >= 9 && var0 <= 35 ? var0 : -1;
      }
   }

   private ContainerSlotUtil() {
   }
}
