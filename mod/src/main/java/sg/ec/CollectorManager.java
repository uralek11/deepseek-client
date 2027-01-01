package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;

public class CollectorManager extends JsonConfigStore<CollectorManager.CollectorConfig> implements MinecraftAccess {
   private JsonArray pendingSlots;
   private static final String FUNTIME_SERVER = "FunTime";
   public static final int POTION_PRIORITY = 40;
   private static final String PRICES = "prices";
   private static final String NAME = "name";
   private static final String SERVER = "server";
   private static final String SLOTS = "slots";
   public static final int MAX_BUNDLE_SIZE = 4;
   private static final String COUNT = "count";
   private static final String SLOT = "slot";
   private static final String HOLYWORLD_SERVER = "HolyWorld";
   private static final String PRESETS = "presets";
   public static final int TOTAL_SLOT_COUNT = 41;
   private static final String BUNDLE = "bundle";
   private static final String ACTIVEPRESET = "activePreset";
   public static final int MAX_TOTEM_SLOTS = 3;
   public static final int EQUIPMENT_SLOT_OFFSET = 36;
   public static final String[] STRING_TABLE = new String[]{FUNTIME_SERVER, CollectorManager.HOLYWORLD_SERVER};
   public static final int MAIN_INVENTORY_SIZE = 36;
   public static final EquipmentSlot[] EQUIPMENTSLOT_TABLE = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };
   private static final Set<Item> collectibleItems = Set.of(
      Items.ENDER_PEARL,
      Items.GOLDEN_APPLE,
      Items.ENCHANTED_GOLDEN_APPLE,
      Items.CHORUS_FRUIT,
      Items.TOTEM_OF_UNDYING,
      Items.EXPERIENCE_BOTTLE,
      Items.END_CRYSTAL,
      Items.FIREWORK_ROCKET,
      Items.SHIELD,
      Items.TRIDENT,
      Items.MACE,
      Items.NETHERITE_SWORD,
      Items.NETHERITE_AXE,
      Items.GOLDEN_CARROT,
      Items.WIND_CHARGE,
      Items.ARROW,
      Items.SPECTRAL_ARROW
   );
   private static final String TEMP_COLLECTOR_FILE = "temp\\collector.file";

   public void setSlotItem(int var1, WantedItem var2) {
      this.setSlotItemAndCount(var1, var2, setSlotCount(var2));
   }

   public int addBundleItem(int var1, WantedItem var2, int var3) {
      CollectorManager.CollectorSlot var4 = this.getSlot(var1);
      if (var4.isTotem() && var2 != null && !isTotem(var2)) {
         int var5 = var3;
         int var6 = 0;
         int var7 = setSlotCount(var2);

         for (CollectorManager.BundleItemEntry var9 : var4.bundle) {
            if (var9.item == var2 && var6 < var5) {
               int var10 = Math.min(var5 - var6, var7 - var9.count);
               if (var10 > 0) {
                  var9.count += var10;
                  var6 += var10;
               }
            }
         }

         while (var6 < var5 && var4.bundle.size() < 4) {
            int var8 = Math.min(var5 - var6, var7);
            var4.bundle.add(new CollectorManager.BundleItemEntry(var2, var8));
            var6 += var8;
         }

         if (var6 > 0) {
            this.save();
         }

         return var6;
      } else {
         return 0;
      }
   }

   public int countOtherServerItems() {
      int var1 = 0;

      for (CollectorManager.CollectorSlot var5 : this.data.slots) {
         if (!var5.isEmpty()) {
            if (this.isOtherServerOnly(var5.getItem())) {
               var1++;
            }

            for (CollectorManager.BundleItemEntry var7 : var5.getBundle()) {
               if (this.isOtherServerOnly(var7.getItem())) {
                  var1++;
               }
            }
         }
      }

      return var1;
   }

   public String getServer() {
      return this.data.server;
   }

   private static CollectorManager.CollectorPreset parsePreset(JsonObject var0) {
      List<CollectorManager.PresetSlotEntry> var1 = new ArrayList<>();

      for (JsonElement var3 : var0.getAsJsonArray(SLOTS)) {
         JsonObject var4 = var3.getAsJsonObject();
         List<CollectorManager.PresetBundleItem> var5 = new ArrayList<>();
         if (var4.has(BUNDLE)) {
            for (JsonElement var7 : var4.getAsJsonArray(BUNDLE)) {
               JsonObject var8 = var7.getAsJsonObject();
               var5.add(new CollectorManager.PresetBundleItem(var8.get("id").getAsString(), var8.get(COUNT).getAsInt()));
            }
         }

         var1.add(
            new CollectorManager.PresetSlotEntry(var4.get(SLOT).getAsInt(), var4.get("id").getAsString(), var4.get(COUNT).getAsInt(), List.copyOf(var5))
         );
      }

      return new CollectorManager.CollectorPreset(var0.get(NAME).getAsString(), List.copyOf(var1));
   }

   private static JsonObject parsePreset(int var0, String var1, int var2) {
      JsonObject var3 = parsePreset(var1, var2);
      var3.addProperty(SLOT, var0);
      return var3;
   }

   private JsonArray parsePreset(CollectorManager.CollectorSlot[] var1) {
      JsonArray var2 = new JsonArray();

      for (int var3 = 0; var3 < var1.length; var3++) {
         CollectorManager.CollectorSlot var4 = var1[var3];
         if (!var4.isEmpty()) {
            JsonObject var5 = parsePreset(var3, var4.item.getDisplayName(), var4.count);
            if (!var4.bundle.isEmpty()) {
               JsonArray var6 = new JsonArray();

               for (CollectorManager.BundleItemEntry var8 : var4.bundle) {
                  var6.add(parsePreset(var8.item.getDisplayName(), var8.count));
               }

               var5.add(BUNDLE, var6);
            }

            var2.add(var5);
         }
      }

      return var2;
   }

   public void clearAllSlots() {
      for (CollectorManager.CollectorSlot var4 : this.data.slots) {
         var4.item = null;
         var4.count = 0;
         var4.bundle.clear();
      }

      this.data.activePreset = null;
      this.save();
   }

   private static int getItemPriority(WantedItem var0) {
      Item var1 = var0.getStack().getItem();
      Equippable var2 = (Equippable)var0.getStack().get(DataComponents.EQUIPPABLE);
      if (var2 != null && var2.slot().isArmor()) {
         return 0;
      } else if (var1 == Items.MACE) {
         return 12;
      } else if (var1 == Items.TOTEM_OF_UNDYING) {
         return 20;
      } else if (var1 == Items.PLAYER_HEAD) {
         return 21;
      } else if (var1 != Items.POTION && var1 != Items.SPLASH_POTION && var1 != Items.LINGERING_POTION) {
         return var0.getCategory() == WantedItem.WantedItemCategory.ARMOR ? 50 : 60;
      } else {
         return 40;
      }
   }

   public void removePreset(CollectorManager.CollectorPreset var1) {
      this.data.presets.remove(var1);
      if (var1.name.equals(this.data.activePreset)) {
         this.data.activePreset = null;
      }

      this.save();
   }

   @Override
   protected void resetDefaults() {
      this.data = new CollectorManager.CollectorConfig();
   }

   @Override
   protected JsonObject serializeConfig() {
      JsonObject var1 = new JsonObject();
      var1.addProperty(SERVER, this.data.server);
      if (this.data.activePreset != null) {
         var1.addProperty(ACTIVEPRESET, this.data.activePreset);
      }

      var1.add(SLOTS, this.parsePreset(this.data.slots));
      JsonObject var2 = new JsonObject();

      for (Entry<String, Integer> var4 : this.data.prices.entrySet()) {
         var2.addProperty(var4.getKey(), var4.getValue());
      }

      var1.add(PRICES, var2);
      JsonArray var3 = new JsonArray();

      for (CollectorManager.CollectorPreset var5 : this.data.presets) {
         var3.add(serializePreset(var5));
      }

      var1.add(PRESETS, var3);
      return var1;
   }

   public boolean canPlaceItem(int var1, WantedItem var2) {
      if (var2 == null) {
         return false;
      }

      if (isTotem(var2) && this.countOtherTotemSlots(var1) >= 3) {
         return false;
      }

      EquipmentSlot var3 = getEquipmentSlotAt(var1);
      if (var3 == null) {
         return true;
      }

      Equippable var4 = (Equippable)var2.getStack().get(DataComponents.EQUIPPABLE);
      return var4 != null && var4.slot() == var3;
   }

   private static JsonObject serializePreset(CollectorManager.CollectorPreset var0) {
      JsonObject var1 = new JsonObject();
      var1.addProperty(NAME, var0.name);
      JsonArray var2 = new JsonArray();

      for (CollectorManager.PresetSlotEntry var4 : var0.slots) {
         JsonObject var5 = parsePreset(var4.slot, var4.id, var4.count);
         if (!var4.bundle.isEmpty()) {
            JsonArray var6 = new JsonArray();

            for (CollectorManager.PresetBundleItem var8 : var4.bundle) {
               var6.add(parsePreset(var8.id, var8.count));
            }

            var5.add(BUNDLE, var6);
         }

         var2.add(var5);
      }

      var1.add(SLOTS, var2);
      return var1;
   }

   public boolean hasAnyItem() {
      for (CollectorManager.CollectorSlot var4 : this.data.slots) {
         if (!var4.isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public int serializeConfig(WantedItem var1) {
      if (var1 == null) {
         return 0;
      }

      Integer var2 = this.data.prices.get(var1.getDisplayName());
      if (var2 != null) {
         return var2;
      }

      long var3 = AuctionItemParser.parseAmountLong(var1.getPrice());
      return var3 > 0L ? (int)var3 : 0;
   }

   private List<CollectorManager.PresetSlotEntry> snapshotFilledSlots() {
      List<CollectorManager.PresetSlotEntry> var1 = new ArrayList<>();

      for (int var2 = 0; var2 < 41; var2++) {
         CollectorManager.CollectorSlot var3 = this.data.slots[var2];
         if (!var3.isEmpty()) {
            List<CollectorManager.PresetBundleItem> var4 = new ArrayList<>();

            for (CollectorManager.BundleItemEntry var6 : var3.bundle) {
               var4.add(new CollectorManager.PresetBundleItem(var6.item.getDisplayName(), var6.count));
            }

            var1.add(new CollectorManager.PresetSlotEntry(var2, var3.item.getDisplayName(), var3.count, List.copyOf(var4)));
         }
      }

      return List.copyOf(var1);
   }

   public CollectorManager() {
      super(TEMP_COLLECTOR_FILE);
   }

   public static EquipmentSlot getEquipmentSlotAt(int var0) {
      int var1 = var0 - 36;
      return var1 >= 0 && var1 < EQUIPMENTSLOT_TABLE.length ? EQUIPMENTSLOT_TABLE[var1] : null;
   }

   private int countOtherTotemSlots(int var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < 41; var3++) {
         if (var3 != var1 && this.data.slots[var3].isTotem()) {
            var2++;
         }
      }

      return var2;
   }

   private int countInInventory(WantedItem var1) {
      if (mc.player == null) {
         return 0;
      }

      int var2 = 0;

      for (int var3_2 = 0; var3_2 < 36; var3_2++) {
         ItemStack var4 = mc.player.getInventory().getItem(var3_2);
         if (AuctionItemMatcher.hasEffect(var4, var1)) {
            var2 += Math.max(1, var4.getCount());
         }
      }

      for (EquipmentSlot var6 : EQUIPMENTSLOT_TABLE) {
         ItemStack var7 = mc.player.getItemBySlot(var6);
         if (AuctionItemMatcher.hasEffect(var7, var1)) {
            var2 += Math.max(1, var7.getCount());
         }
      }

      ItemStack var3 = mc.player.getOffhandItem();
      if (AuctionItemMatcher.hasEffect(var3, var1)) {
         var2 += Math.max(1, var3.getCount());
      }

      return var2;
   }

   public void setItemPrice(WantedItem var1, int var2) {
      if (var1 != null) {
         this.data.prices.put(var1.getDisplayName(), Math.max(0, var2));
         this.save();
      }
   }

   public List<CollectorManager.PurchaseDeficit> getMissingItems() {
      Map<WantedItem, Integer> var1 = new LinkedHashMap<>();

      for (CollectorManager.CollectorSlot var5 : this.data.slots) {
         if (!var5.isEmpty()) {
            var1.merge(var5.item, var5.count, Integer::sum);

            for (CollectorManager.BundleItemEntry var7 : var5.bundle) {
               var1.merge(var7.item, var7.count, Integer::sum);
            }
         }
      }

      List<CollectorManager.PurchaseDeficit> var2 = new ArrayList<>();

      for (Entry<WantedItem, Integer> var4 : var1.entrySet()) {
         int var5_2 = this.countInInventory(var4.getKey());
         int var6 = var4.getValue() - var5_2;
         if (var6 > 0) {
            var2.add(new CollectorManager.PurchaseDeficit(var4.getKey(), var6, this.serializeConfig(var4.getKey())));
         }
      }

      return var2;
   }

   private static JsonObject parsePreset(String var0, int var1) {
      JsonObject var2 = new JsonObject();
      var2.addProperty("id", var0);
      var2.addProperty(COUNT, var1);
      return var2;
   }

   @Override
   protected void serializeConfig(JsonObject var1) {
      this.data = new CollectorManager.CollectorConfig();
      if (var1.has(SERVER)) {
         String var2 = var1.get(SERVER).getAsString();
         if (var2.equals(HOLYWORLD_SERVER) || var2.equals(FUNTIME_SERVER)) {
            this.data.server = var2;
         }
      }

      if (var1.has(ACTIVEPRESET)) {
         this.data.activePreset = var1.get(ACTIVEPRESET).getAsString();
      }

      if (var1.has(SLOTS) && var1.get(SLOTS).isJsonArray()) {
         this.parseSlots(var1.getAsJsonArray(SLOTS), this.data.slots);
      }

      if (var1.has(PRICES) && var1.get(PRICES).isJsonObject()) {
         for (Entry<String, JsonElement> var3 : var1.getAsJsonObject(PRICES).entrySet()) {
            this.data.prices.put(var3.getKey(), var3.getValue().getAsInt());
         }
      }

      if (var1.has(PRESETS) && var1.get(PRESETS).isJsonArray()) {
         for (JsonElement var3_2 : var1.getAsJsonArray(PRESETS)) {
            this.data.presets.add(parsePreset(var3_2.getAsJsonObject()));
         }
      }
   }

   public void clearSlot(int var1) {
      CollectorManager.CollectorSlot var2 = this.getSlot(var1);
      var2.item = null;
      var2.count = 0;
      var2.bundle.clear();
      this.save();
   }

   public void savePresetForNickname(String var1) {
      String var2 = AuctionItemMatcher.sanitizeName(var1);
      if (var2 != null) {
         this.data.presets.removeIf(var1x -> var1x.name.equalsIgnoreCase(var2));
         this.data.presets.add(new CollectorManager.CollectorPreset(var2, this.snapshotFilledSlots()));
         this.data.activePreset = var2;
         this.save();
      }
   }

   public List<WantedItem> getAvailableItems() {
      List<WantedItem> var1 = new ArrayList<>();

      for (WantedItem var3 : ServerItemsCatalog.getByCategory(this.data.server)) {
         if (isCollectible(var3)) {
            var1.add(var3);
         }
      }

      var1.sort(Comparator.comparingInt(CollectorManager::getItemPriority).thenComparing(WantedItem::getDisplayName));
      return var1;
   }

   public void resolvePendingSlots() {
      if (this.pendingSlots != null && ServerItemsCatalog.isReady()) {
         JsonArray var1 = this.pendingSlots;
         this.pendingSlots = null;
         this.parseSlots(var1, this.data.slots);
      }
   }

   @Override
   public void save() {
      this.resolvePendingSlots();
      if (this.pendingSlots == null) {
         super.save();
      }
   }

   private void parseSlots(JsonArray var1, CollectorManager.CollectorSlot[] var2) {
      if (!ServerItemsCatalog.isReady()) {
         this.pendingSlots = var1;
         return;
      }

      for (JsonElement var4 : var1) {
         JsonObject var5 = var4.getAsJsonObject();
         int var6 = var5.get(SLOT).getAsInt();
         if (var6 >= 0 && var6 < var2.length) {
            WantedItem var7 = this.countInInventory(var5.get("id").getAsString());
            if (var7 != null) {
               CollectorManager.CollectorSlot var8 = var2[var6];
               var8.item = var7;
               var8.count = clampCount(var7, var5.get(COUNT).getAsInt());
               if (var5.has(BUNDLE)) {
                  for (JsonElement var10 : var5.getAsJsonArray(BUNDLE)) {
                     JsonObject var11 = var10.getAsJsonObject();
                     WantedItem var12 = this.countInInventory(var11.get("id").getAsString());
                     if (var12 != null) {
                        var8.bundle.add(new CollectorManager.BundleItemEntry(var12, clampCount(var12, var11.get(COUNT).getAsInt())));
                     }
                  }
               }
            }
         }
      }
   }

   public static int clampCount(WantedItem var0, int var1) {
      return Math.max(1, Math.min(setSlotCount(var0), var1));
   }

   public void setSlotCount(int var1, int var2) {
      CollectorManager.CollectorSlot var3 = this.getSlot(var1);
      if (!var3.isEmpty()) {
         var3.count = clampCount(var3.item, var2);
         this.save();
      }
   }

   public String getActivePresetName() {
      return this.data.activePreset;
   }

   public List<CollectorManager.CollectorPreset> getPresets() {
      return Collections.unmodifiableList(this.data.presets);
   }

   public void toggleServer() {
      this.data.server = this.data.server.equals(FUNTIME_SERVER) ? HOLYWORLD_SERVER : FUNTIME_SERVER;
      this.save();
   }

   public long getTotalPrice() {
      long var1 = 0L;

      for (CollectorManager.CollectorSlot var6 : this.data.slots) {
         if (!var6.isEmpty()) {
            var1 += (long)this.serializeConfig(var6.item) * var6.count;

            for (CollectorManager.BundleItemEntry var8 : var6.bundle) {
               var1 += (long)this.serializeConfig(var8.item) * var8.count;
            }
         }
      }

      return var1;
   }

   public void applyPreset(CollectorManager.CollectorPreset var1) {
      this.clearAllSlots();
      this.data.activePreset = var1.name;

      for (CollectorManager.PresetSlotEntry var3 : var1.slots) {
         if (var3.slot >= 0 && var3.slot < 41) {
            WantedItem var4 = this.countInInventory(var3.id);
            if (var4 != null && this.canPlaceItem(var3.slot, var4)) {
               CollectorManager.CollectorSlot var5 = this.data.slots[var3.slot];
               var5.item = var4;
               var5.count = clampCount(var4, var3.count);

               for (CollectorManager.PresetBundleItem var7 : var3.bundle) {
                  if (var5.bundle.size() >= 4) {
                     break;
                  }

                  WantedItem var8 = this.countInInventory(var7.id);
                  if (var8 != null && !isTotem(var8)) {
                     var5.bundle.add(new CollectorManager.BundleItemEntry(var8, clampCount(var8, var7.count)));
                  }
               }
            }
         }
      }

      this.save();
   }

   public static int setSlotCount(WantedItem var0) {
      return var0 == null ? 1 : Math.max(1, var0.getStack().getMaxStackSize());
   }

   public void setSlotItemAndCount(int var1, WantedItem var2, int var3) {
      if (this.canPlaceItem(var1, var2)) {
         CollectorManager.CollectorSlot var4 = this.getSlot(var1);
         var4.item = var2;
         var4.count = clampCount(var2, var3);
         var4.bundle.clear();
         this.save();
      }
   }

   public static boolean isCollectible(WantedItem var0) {
      Item var1 = var0.getStack().getItem();
      return var0.getCategory() != WantedItem.WantedItemCategory.ARMOR && var0.getCategory() != WantedItem.WantedItemCategory.WEAPON
         ? var1 == Items.TOTEM_OF_UNDYING
            || var1 == Items.PLAYER_HEAD
            || var1 == Items.POTION
            || var1 == Items.SPLASH_POTION
            || var1 == Items.LINGERING_POTION
            || collectibleItems.contains(var1)
         : true;
   }

   public void parsePreset(int var1, CollectorManager.BundleItemEntry var2) {
      this.getSlot(var1).bundle.remove(var2);
      this.save();
   }

   public boolean isOtherServerOnly(WantedItem var1) {
      if (var1 == null) {
         return false;
      } else {
         WantedItem.WantedServerScope var2 = var1.getOrigin();
         if (var2 == WantedItem.WantedServerScope.BOTH) {
            return false;
         } else {
            String var3 = this.data.server;
            if (FUNTIME_SERVER.equals(var3)) {
               return var2 == WantedItem.WantedServerScope.HOLYWORLD;
            } else {
               return HOLYWORLD_SERVER.equals(var3) ? var2 == WantedItem.WantedServerScope.FUNTIME : false;
            }
         }
      }
   }

   public CollectorManager.CollectorSlot getSlot(int var1) {
      this.resolvePendingSlots();
      return var1 >= 0 && var1 < 41 ? this.data.slots[var1] : this.data.slots[0];
   }

   public static boolean isTotem(WantedItem var0) {
      return var0 != null && var0.getStack().is(Items.TOTEM_OF_UNDYING);
   }

   private WantedItem countInInventory(String var1) {
      for (WantedItem var3 : ServerItemsCatalog.getByCategory(this.data.server)) {
         if (var3.getDisplayName().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return ServerItemsCatalog.findByName(var1);
   }

   public static class BundleItemEntry {
      private int count;
      private final WantedItem item;

      public WantedItem getItem() {
         return this.item;
      }

      public void setCount(int var1) {
         this.count = var1;
      }

      public BundleItemEntry(WantedItem var1, int var2) {
         this.item = var1;
         this.count = var2;
      }

      public int getCount() {
         return this.count;
      }
   }

   public static class CollectorConfig {
      private String activePreset;
      private final CollectorManager.CollectorSlot[] slots;
      private final List<CollectorManager.CollectorPreset> presets;
      private String server = "FunTime";
      private final Map<String, Integer> prices;

      public String getServer() {
         return this.server;
      }

      public CollectorManager.CollectorSlot[] getSlots() {
         return this.slots;
      }

      public CollectorConfig() {
         this.slots = new CollectorManager.CollectorSlot[41];
         this.prices = new HashMap<>();
         this.presets = new ArrayList<>();

         for (int var1 = 0; var1 < 41; var1++) {
            this.slots[var1] = new CollectorManager.CollectorSlot();
         }
      }

      public String getActivePreset() {
         return this.activePreset;
      }

      public List<CollectorManager.CollectorPreset> getPresets() {
         return this.presets;
      }

      public Map<String, Integer> getPrices() {
         return this.prices;
      }
   }

   public record CollectorPreset(String name, List<CollectorManager.PresetSlotEntry> slots) {
   }

   public static class CollectorSlot {
      private WantedItem item;
      private int count;
      private final List<CollectorManager.BundleItemEntry> bundle = new ArrayList<>();

      public boolean isEmpty() {
         return this.item == null;
      }

      public boolean isTotem() {
         return CollectorManager.isTotem(this.item);
      }

      public WantedItem getItem() {
         return this.item;
      }

      public List<CollectorManager.BundleItemEntry> getBundle() {
         return Collections.unmodifiableList(this.bundle);
      }

      public int getCount() {
         return this.count;
      }
   }

   public record PresetBundleItem(String id, int count) {
   }

   public record PresetSlotEntry(int slot, String id, int count, List<CollectorManager.PresetBundleItem> bundle) {
   }

   public record PurchaseDeficit(WantedItem setting, int count, int maxPrice) {
   }
}
