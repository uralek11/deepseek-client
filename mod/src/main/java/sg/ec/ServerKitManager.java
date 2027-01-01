package sg.ec;

import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ServerKitManager implements MinecraftAccess {
   private static final String ITEM_CANNOT_BE_ADDED = "Этот предмет нельзя добавить";
   private ServerHelper serverHelper;
   private static final int MAX_SLOTS = 8;
   private int selectedSlot = -1;
   private boolean assigningSlot;
   private static final int MIN_SLOTS = 3;
   private final WantedItem[] slots = new WantedItem[8];

   public void openWheel(ServerHelper var1) {
      if (var1 != null) {
         this.serverHelper = var1;
         this.refreshSlots();
         if (!(mc.gui.screen() instanceof ItemWheelScreen) && this.selectedSlot < 0) {
            mc.gui.setScreen(new ItemWheelScreen());
         }
      }
   }

   private int findSlotByItem(WantedItem var1) {
      if (var1 == null) {
         return -1;
      }

      for (int var2 = 0; var2 < this.slots.length; var2++) {
         WantedItem var3 = this.slots[var2];
         if (var3 != null && var3.getDisplayName().equalsIgnoreCase(var1.getDisplayName())) {
            return var2;
         }
      }

      return -1;
   }

   public WantedItem findSlotByItem(int var1) {
      if (this.isValidSlot(var1) && this.canEditSlots()) {
         WantedItem var2 = this.slots[var1];
         if (var2 == null) {
            return null;
         }

         if (this.serverHelper != null && this.serverHelper.isSelfSplashPotion(var2)) {
            return this.isItemAvailable(var2) ? var2 : null;
         }

         this.slots[var1] = null;
         return null;
      } else {
         return null;
      }
   }

   private int getUsedSlotCount() {
      int var1 = 0;

      for (WantedItem var5 : this.slots) {
         if (var5 != null) {
            var1++;
         }
      }

      return var1;
   }

   private WantedItem openWheel(ItemStack var1) {
      if (this.serverHelper != null && var1 != null && !var1.isEmpty()) {
         for (WantedItem var3 : ServerItemsCatalog.getAllItems()) {
            if (this.serverHelper.isSelfSplashPotion(var3) && AuctionItemMatcher.matches(var1, var3)) {
               return var3;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public void beginSlotAssignment(int var1) {
      if (this.serverHelper != null && mc.player != null && var1 >= 0 && var1 < 8) {
         this.selectedSlot = var1;
         this.assigningSlot = true;
         mc.gui.setScreen(new InventoryScreen(mc.player));
      }
   }

   private boolean isItemAvailable(WantedItem var1) {
      return this.canEditSlots() && var1 != null && InteractionHelper.moveItem(var1) != -1;
   }

   private void refreshSlots() {
      if (this.serverHelper != null) {
         for (int var1 = 0; var1 < this.slots.length; var1++) {
            if (this.slots[var1] != null && !this.serverHelper.isSelfSplashPotion(this.slots[var1])) {
               this.slots[var1] = null;
            }
         }
      }
   }

   private int getLastUsedSlotIndex() {
      for (int var1 = this.slots.length - 1; var1 >= 0; var1--) {
         if (this.slots[var1] != null) {
            return var1;
         }
      }

      return 2;
   }

   public void openWheel(SlotInteractEvent var1) {
      if (this.serverHelper != null && this.selectedSlot >= 0) {
         Slot var2 = var1.getSlot();
         if (var2 != null) {
            if (var1.getContainerInput() == ContainerInput.PICKUP && (var1.getButton() == 0 || var1.getButton() == 1)
               || var1.getContainerInput() == ContainerInput.QUICK_MOVE) {
               var1.setCancelled(true);
               ItemStack var3 = var2.getItem();
               if (this.isWantedItem(var3)) {
                  this.openWheel(this.selectedSlot, var3);
               } else {
                  ChatUtil.sendPrefixedMessage(ITEM_CANNOT_BE_ADDED);
               }

               this.finishSlotAssignment();
            }
         }
      }
   }

   private boolean isWantedItem(ItemStack var1) {
      return this.openWheel(var1) != null;
   }

   private boolean isWantedItem(int var1) {
      for (int var2 = 0; var2 < var1; var2++) {
         if (this.slots[var2] == null) {
            return true;
         }
      }

      return false;
   }

   private void openWheel(int var1, ItemStack var2) {
      if (this.serverHelper != null && var1 >= 0 && var1 < 8) {
         WantedItem var3 = this.openWheel(var2);
         if (var3 != null) {
            int var4 = this.findSlotByItem(var3);
            if (var4 >= 0) {
               this.slots[var4] = null;
            }

            this.slots[var1] = var3;
         }
      }
   }

   public void findSlotByItem(CloseContainerEvent var1) {
      if (this.assigningSlot) {
         var1.setCancelled(true);
         this.assigningSlot = false;
         this.selectedSlot = -1;
      }
   }

   private boolean isValidSlot(int var1) {
      return var1 >= 0 && var1 < this.slots.length;
   }

   public int getVisibleSlotCount() {
      if (this.serverHelper == null) {
         return 0;
      }

      int var1 = Math.max(3, this.getLastUsedSlotIndex() + 1);
      if (var1 < 8 && !this.isWantedItem(var1)) {
         var1++;
      }

      return var1;
   }

   public void clearSlot(int var1) {
      if (this.isValidSlot(var1)) {
         this.slots[var1] = null;
      }
   }

   private void finishSlotAssignment() {
      this.selectedSlot = -1;
      this.assigningSlot = false;
      mc.gui.setScreen(null);
   }

   private boolean canEditSlots() {
      return mc.player != null && mc.level != null;
   }

   public void reset() {
      this.serverHelper = null;
      this.selectedSlot = -1;
      this.assigningSlot = false;
   }

   public ServerKitManager() {
      EventBus.subscribe(this, SlotInteractEvent.class, this::openWheel);
      EventBus.subscribe(this, CloseContainerEvent.class, this::findSlotByItem);
   }
}
