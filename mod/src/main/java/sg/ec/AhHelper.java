package sg.ec;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class AhHelper extends Module {
   private static final long NO_PRICE_1ST = Long.MAX_VALUE;
   private static final String TIER_BLACK = "TIER BLACK";
   private static final String AH_HELPER = "Ah Helper";
   private static final String SHOW_CHEAPEST = "Показ самых дешевых";
   private final Stopwatch stopwatch = new Stopwatch();
   private static final String BLACK = "блэк";
   private static final String REGEX_COLOR_CODE = "(?i)§.";
   private static final String RECOIL = "отдача";
   private static final String SEARCH_QUERY = "поиск:";
   private static final String SEARCH = "search:";
   private static final String AUCTION = "аукцион";
   private static final String MONSTER_SPAWNER = "Рассадник монстров";
   private static final String SYMBOL_SET = "[★✦✧✪✫✬✭✮✯✰❄☃⚒☠❤❣♕♛♜♞♟]";
   private static final long NO_PRICE_2ND = Long.MAX_VALUE;
   public static final KeybindSetting searchHeldItemKey = new KeybindSetting(AhHelper.SEARCH_HELD_ITEM);
   private static final String PRICE = "цена";
   private static final String SPAWNER = "Спавнер";
   private static final String KNOCKBACK_EN = "knockback";
   private static final String THORNS_RU = "шипы";
   private static final String CHUNK_LOADER = "Прогрузчик чанков";
   private static final String TIER_WHITE = "TIER WHITE";
   private static final String SEARCH_HELD_ITEM = "Поиск предмета в руке";
   private static final String PUNCH_EN = "punch";
   private static final String LABEL_KANJI = "漢:";
   private static final String CHUNK_LOADER_1X1 = "Прогрузчик чанков [1x1]";
   private static final String AUCTION_ASSISTANT = "Помощник на аукционе";
   private static final long NO_PRICE_4TH = Long.MAX_VALUE;
   private static final String WHITE = "вайт";
   private static final String AUCTION_EN = "auction";
   public static final BooleanSetting showCheapest = new BooleanSetting(SHOW_CHEAPEST, true);
   private static final long NO_PRICE_3RD = Long.MAX_VALUE;
   public static final BooleanSetting onlyNoKnockbackThorns = new BooleanSetting(AhHelper.ONLY_NO_KNOCKBACK_THORNS, true);
   private static final String KNOCKBACK_RU = "откидывание";
   private static final String AH_HELPER_HOLD_ITEM = "Ah Helper: возьмите предмет в основную руку для поиска.";
   private static final String THORNS_EN = "thorns";
   public static final List<Integer> cheapestSlots = new ArrayList<>();
   private static final String ONLY_NO_KNOCKBACK_THORNS = "Только без отдачи/шипов";

   private String cleanItemName(String var1) {
      return var1 == null
         ? ""
         : var1.replaceAll(REGEX_COLOR_CODE, "")
            .replaceAll("(?i)&.", "")
            .replaceAll("\\[[^\\]]*]", " ")
            .replaceAll(SYMBOL_SET, " ")
            .replace("xxx", " ")
            .replaceAll("\\s+", " ")
            .trim();
   }

   @Override
   public void onDisable() {
      cheapestSlots.clear();
      super.onDisable();
   }

   public void onKeyInput(KeyInputEvent var1) {
      if (var1.setKeyCode() && !var1.setReleased()) {
         if (mc.gui.screen() == null || isAuctionScreen(mc.gui.screen())) {
            this.handleKeyPress(var1.getKeyCode());
         }
      }
   }

   private boolean handleKeyPress(int var1) {
      if (searchHeldItemKey.get() >= 0 && var1 == searchHeldItemKey.get()) {
         if (this.stopwatch.hasElapsedMs(300L, true)) {
            this.searchHeldItem();
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isPlayerInventorySlot(Slot var0) {
      return MinecraftAccess.mc.player != null && var0.container == MinecraftAccess.mc.player.getInventory();
   }

   public static long getPrice(ItemStack var0) {
      ItemLore var1 = (ItemLore)var0.get(DataComponents.LORE);
      if (var1 == null) {
         return 0L;
      }

      for (Component var3 : var1.lines()) {
         String var4 = StringUtil.stripColor(var3.getString());
         if (var4.contains("$") || var4.toLowerCase(Locale.ROOT).contains(PRICE)) {
            String var5 = var4.replaceAll("[^0-9]", "");
            if (!var5.isEmpty()) {
               try {
                  return Long.parseLong(var5);
               } catch (NumberFormatException var7) {
               }
            }
         }
      }

      return 0L;
   }

   public static boolean hasBlockingEnchant(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else if (isAuctionScreen((ItemEnchantments)var0.get(DataComponents.ENCHANTMENTS))) {
         return true;
      } else {
         return isAuctionScreen((ItemEnchantments)var0.get(DataComponents.STORED_ENCHANTMENTS)) ? true : loreHasBlockingEnchant(var0);
      }
   }

   private String mapToSearchQuery(String var1) {
      if (var1 == null) {
         return "";
      } else if (var1.contains(MONSTER_SPAWNER)) {
         return SPAWNER;
      } else if (var1.contains(TIER_WHITE)) {
         return WHITE;
      } else if (var1.contains(TIER_BLACK)) {
         return BLACK;
      } else {
         return var1.contains(CHUNK_LOADER_1X1) ? CHUNK_LOADER : var1;
      }
   }

   private void searchHeldItem() {
      if (mc.player != null && mc.player.connection != null) {
         ItemStack var1 = mc.player.getMainHandItem();
         if (var1.isEmpty()) {
            ChatUtil.sendPrefixedMessage(AH_HELPER_HOLD_ITEM);
         } else {
            String var2 = this.cleanItemName(var1.getHoverName().getString());
            String var3 = this.mapToSearchQuery(var2);
            if (!var3.equals(var2)) {
               mc.player.connection.sendCommand("ah search " + var3);
            } else {
               if (var2.isEmpty()) {
                  var2 = var1.getItem().getName(var1).getString();
               }

               if (!var2.isEmpty()) {
                  mc.player.connection.sendCommand("ah search " + var2);
               }
            }
         }
      }
   }

   public AhHelper() {
      super(AH_HELPER, AUCTION_ASSISTANT, Category.Miscellaneous);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      EventBus.subscribe(this, ContainerKeyEvent.class, this::isAuctionScreen);
      this.addSettings(searchHeldItemKey, showCheapest, onlyNoKnockbackThorns);
   }

   private static boolean isAuctionScreen(Screen var0) {
      return var0 instanceof InventoryScreen || var0 instanceof AbstractContainerScreen<?> var1 && isAuctionScreen(var1);
   }

   public static boolean isAuctionScreen(AbstractContainerScreen<?> var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = normalizeTitle(var0.getTitle().getString());
      return var1.contains(AUCTION)
         || var1.contains(AUCTION_EN)
         || var1.contains(SEARCH_QUERY)
         || var1.contains(SEARCH)
         || var1.contains("п:")
         || var1.contains(LABEL_KANJI)
         || var1.contains("\ud83d\udd0e")
         || var1.contains("\ud83d\udd0d");
   }

   private static String normalizeTitle(String var0) {
      return var0 == null
         ? ""
         : var0.replaceAll(REGEX_COLOR_CODE, "").replace(' ', ' ').replace('：', ':').replaceAll("\\s*:\\s*", ":").trim().toLowerCase(Locale.ROOT);
   }

   private void isPlayerInventorySlot(AbstractContainerScreen<?> var1) {
      cheapestSlots.clear();
      long[] var2 = new long[]{NO_PRICE_1ST, NO_PRICE_2ND, NO_PRICE_3RD, NO_PRICE_4TH};
      int[] var3 = new int[]{-1, -1, -1, -1};

      for (Slot var5 : var1.getMenu().slots) {
         if (!isPlayerInventorySlot(var5) && var5.hasItem() && (!onlyNoKnockbackThorns.get() || !hasBlockingEnchant(var5.getItem()))) {
            long var6 = isAuctionScreen(var5);
            if (var6 > 0L) {
               for (int var8 = 0; var8 < 3; var8++) {
                  if (var6 < var2[var8]) {
                     for (int var9 = 2; var9 > var8; var9--) {
                        var2[var9] = var2[var9 - 1];
                        var3[var9] = var3[var9 - 1];
                     }

                     var2[var8] = var6;
                     var3[var8] = var5.index;
                     break;
                  }
               }
            }
         }
      }

      for (int var7 : var3) {
         if (var7 != -1) {
            cheapestSlots.add(var7);
         }
      }
   }

   public void isAuctionScreen(ContainerKeyEvent var1) {
      if (isAuctionScreen(var1.getScreen()) && this.handleKeyPress(var1.getKeyCode())) {
         var1.setCancelled(true);
      }
   }

   private static boolean isAuctionScreen(ItemEnchantments var0) {
      if (var0 != null && !var0.isEmpty()) {
         for (Holder<Enchantment> var2 : var0.keySet()) {
            if (var0.getLevel(var2) > 0 && (var2.is(Enchantments.THORNS) || var2.is(Enchantments.KNOCKBACK) || var2.is(Enchantments.PUNCH))) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && showCheapest.get()) {
         if (mc.gui.screen() instanceof AbstractContainerScreen<?> var2 && isAuctionScreen(var2)) {
            this.isPlayerInventorySlot(var2);
         } else {
            cheapestSlots.clear();
         }
      } else {
         cheapestSlots.clear();
      }
   }

   private static boolean loreHasBlockingEnchant(ItemStack var0) {
      ItemLore var1 = (ItemLore)var0.get(DataComponents.LORE);
      if (var1 == null) {
         return false;
      }

      for (Component var3 : var1.lines()) {
         String var4 = StringUtil.stripColor(var3.getString()).toLowerCase(Locale.ROOT);
         if (var4.contains(THORNS_RU)
            || var4.contains(RECOIL)
            || var4.contains(KNOCKBACK_RU)
            || var4.contains(THORNS_EN)
            || var4.contains(KNOCKBACK_EN)
            || var4.contains(PUNCH_EN)) {
            return true;
         }
      }

      return false;
   }

   public static long isAuctionScreen(Slot var0) {
      return var0 != null && var0.hasItem() ? getPrice(var0.getItem()) : 0L;
   }
}
