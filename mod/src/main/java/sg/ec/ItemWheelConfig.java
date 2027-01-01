package sg.ec;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.file.Files;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ItemWheelConfig implements MinecraftAccess {
   private boolean changePending;
   private boolean pickingSlot;
   private static final String ITEMID = "itemId";
   private static final File configFile = new File(ClientPaths.SYSTEM_DRIVE + "temp\\wheel_swap.file");
   private static final String SETTINGNAME = "settingName";
   private int selectedSlot;
   private final ItemWheelConfig.WheelItemEntry[] entries;
   private static final String ITEM_ALREADY_IN_WHEEL = "Этот предмет уже добавлен в другое деление колеса";
   private static final String DISPLAYNAME = "displayName";
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private int pickingSlotIndex = -1;
   public static final int SLOT_COUNT = 3;
   private static final String ITEMS = "items";

   private boolean isItemInOtherSlot(ItemStack var1, int var2) {
      for (int var3 = 0; var3 < this.entries.length; var3++) {
         if (var3 != var2) {
            ItemWheelConfig.WheelItemEntry var4 = this.entries[var3];
            if (this.isItemInOtherSlot(var1, var4)) {
               return true;
            }
         }
      }

      return false;
   }

   public ItemWheelConfig() {
      this.selectedSlot = -1;
      this.pickingSlot = false;
      this.changePending = false;
      this.entries = new ItemWheelConfig.WheelItemEntry[3];
      EventBus.subscribe(this, SlotInteractEvent.class, this::onCloseContainer);
      EventBus.subscribe(this, CloseContainerEvent.class, this::onCloseContainer);
      this.load();
   }

   public void clearSlot(int var1) {
      if (this.isValidSlot(var1)) {
         this.entries[var1] = null;
         this.save();
         if (this.selectedSlot == var1) {
            this.selectedSlot = -1;
         }
      }
   }

   private void save() {
      try {
         File var1_2 = configFile.getParentFile();
         if (var1_2 != null) {
            var1_2.mkdirs();
         }

         JsonArray var2 = new JsonArray();

         for (ItemWheelConfig.WheelItemEntry var6 : this.entries) {
            if (var6 == null) {
               var2.add(JsonNull.INSTANCE);
            } else {
               JsonObject var7 = new JsonObject();
               var7.addProperty(SETTINGNAME, var6.settingName());
               var7.addProperty(ITEMID, var6.itemId());
               var7.addProperty(DISPLAYNAME, var6.displayName());
               var2.add(var7);
            }
         }

         JsonObject var3 = new JsonObject();
         var3.add(ITEMS, var2);
         Files.writeString(configFile.toPath(), GSON.toJson(var3));
      } catch (Exception var1) {
         System.err.println("Не удалось сохранить предметы колеса Auto Swap: " + var1.getMessage());
      }
   }

   public boolean consumeChange() {
      if (!this.changePending) {
         return false;
      }

      this.changePending = false;
      return true;
   }

   private void load() {
      if (configFile.exists()) {
         try {
            JsonObject var1 = JsonParser.parseString(Files.readString(configFile.toPath())).getAsJsonObject();
            JsonArray var2 = var1.getAsJsonArray(ITEMS);
            if (var2 == null) {
               return;
            }

            for (int var3 = 0; var3 < Math.min(var2.size(), this.entries.length); var3++) {
               JsonElement var4 = var2.get(var3);
               if (var4 != null && !var4.isJsonNull() && var4.isJsonObject()) {
                  JsonObject var5 = var4.getAsJsonObject();
                  this.entries[var3] = new ItemWheelConfig.WheelItemEntry(
                     readString(var5, SETTINGNAME), readString(var5, ITEMID), readString(var5, DISPLAYNAME)
                  );
               }
            }
         } catch (Exception var1_2) {
            System.err.println("Не удалось загрузить предметы колеса Auto Swap: " + var1_2.getMessage());
         }
      }
   }

   public void pickItemForSlot(int var1) {
      if (this.hasPlayerAndLevel() && this.isValidSlot(var1)) {
         this.pickingSlotIndex = var1;
         this.pickingSlot = true;
         mc.gui.setScreen(new InventoryScreen(mc.player));
      }
   }

   public void setSelectedSlot(int var1) {
      if (!this.isValidSlot(var1)) {
         this.selectedSlot = -1;
      } else {
         if (this.selectedSlot != var1) {
            this.selectedSlot = var1;
            this.changePending = true;
         }
      }
   }

   private ItemWheelConfig.WheelItemEntry isItemInOtherSlot(ItemStack var1) {
      WantedItem var2 = this.readString(var1);
      String var3 = var2 != null ? var2.getDisplayName() : "";
      String var4 = BuiltInRegistries.ITEM.getKey(var1.getItem()).toString();
      return new ItemWheelConfig.WheelItemEntry(var3, var4, var1.getHoverName().getString());
   }

   private ItemStack isItemInOtherSlot(ItemWheelConfig.WheelItemEntry var1) {
      if (this.hasPlayerAndLevel() && var1 != null) {
         ItemStack var2 = mc.player.getOffhandItem();
         if (this.isItemInOtherSlot(var2, var1)) {
            return var2.copy();
         }

         for (int var3 = 0; var3 < mc.player.getInventory().getContainerSize(); var3++) {
            ItemStack var4 = mc.player.getInventory().getItem(var3);
            if (this.isItemInOtherSlot(var4, var1)) {
               return var4.copy();
            }
         }

         return ItemStack.EMPTY;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public void onCloseContainer(CloseContainerEvent var1) {
      if (this.pickingSlot) {
         var1.setCancelled(true);
         this.pickingSlot = false;
         this.pickingSlotIndex = -1;
      }
   }

   private boolean isValidSlot(int var1) {
      return var1 >= 0 && var1 < this.entries.length;
   }

   public boolean isChangePending() {
      return this.changePending;
   }

   public int getSelectedSlot() {
      return this.selectedSlot;
   }

   private static String readString(JsonObject var0, String var1) {
      JsonElement var2 = var0.get(var1);
      return var2 != null && !var2.isJsonNull() ? var2.getAsString() : "";
   }

   private boolean isItemInOtherSlot(ItemStack var1, ItemWheelConfig.WheelItemEntry var2) {
      if (var1 != null && !var1.isEmpty() && var2 != null) {
         if (!var2.settingName().isBlank()) {
            for (WantedItem var4 : ServerItemsCatalog.getAllItems()) {
               if (var4.getDisplayName().equalsIgnoreCase(var2.settingName()) && AuctionItemMatcher.matches(var1, var4)) {
                  return true;
               }
            }
         }

         String var3 = BuiltInRegistries.ITEM.getKey(var1.getItem()).toString();
         return var3.equals(var2.itemId()) && var1.getHoverName().getString().equals(var2.displayName());
      } else {
         return false;
      }
   }

   public ItemStack onCloseContainer(int var1) {
      if (this.isValidSlot(var1) && this.hasPlayerAndLevel()) {
         ItemWheelConfig.WheelItemEntry var2 = this.entries[var1];
         return var2 == null ? ItemStack.EMPTY : this.isItemInOtherSlot(var2);
      } else {
         return ItemStack.EMPTY;
      }
   }

   public void onCloseContainer(SlotInteractEvent var1) {
      if (this.pickingSlotIndex >= 0) {
         Slot var2 = var1.getSlot();
         if (var2 != null) {
            if (var1.getContainerInput() == ContainerInput.PICKUP && (var1.getButton() == 0 || var1.getButton() == 1)
               || var1.getContainerInput() == ContainerInput.QUICK_MOVE) {
               var1.setCancelled(true);
               if (this.isValidSlot(this.pickingSlotIndex)) {
                  ItemStack var3 = var2.getItem();
                  if (var3.isEmpty()) {
                     return;
                  }

                  if (this.isItemInOtherSlot(var3, this.pickingSlotIndex)) {
                     ChatUtil.sendPrefixedMessage(ITEM_ALREADY_IN_WHEEL);
                  } else {
                     ItemWheelConfig.WheelItemEntry var4 = this.isItemInOtherSlot(var3);
                     this.entries[this.pickingSlotIndex] = var4;
                     this.save();
                     if (this.hasPlayerAndLevel() && this.isItemInOtherSlot(mc.player.getOffhandItem(), var4)) {
                        this.selectedSlot = this.pickingSlotIndex;
                        this.changePending = false;
                     }
                  }
               }

               this.pickingSlotIndex = -1;
               if (mc.gui.screen() instanceof InventoryScreen) {
                  mc.gui.setScreen(null);
               }
            }
         }
      }
   }

   private WantedItem readString(ItemStack var1) {
      for (WantedItem var3 : ServerItemsCatalog.getAllItems()) {
         if (AuctionItemMatcher.matches(var1, var3)) {
            return var3;
         }
      }

      return null;
   }

   private boolean hasPlayerAndLevel() {
      return mc.player != null && mc.level != null;
   }

   private record WheelItemEntry(String settingName, String itemId, String displayName) {
   }
}
