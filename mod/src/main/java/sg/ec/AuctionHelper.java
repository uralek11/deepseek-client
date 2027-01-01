package sg.ec;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.StringUtil;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AuctionHelper {
   private static final String AUCTION = "аукцион";
   private static final String LABEL_KANJI = "漢:";
   private static final String EMPTY = "empty;";
   private static final String UNAVAILABLE = "unavailable;";
   private static final String SEARCH = "search:";
   private static final String SEARCH_QUERY = "поиск:";
   private static final String AUCTION_EN = "auction";

   private static boolean isBuySlot(Slot var0) {
      if (!var0.hasItem()) {
         return false;
      }

      String var1 = StringUtil.stripColor(var0.getItem().getHoverName().getString()).replace('y', 'у').replace('Y', 'У').toLowerCase(Locale.ROOT);
      return var1.contains("купить");
   }

   public static boolean isAuctionMenu(AbstractContainerMenu var0) {
      if (var0.slots.size() <= 49) {
         return false;
      }

      Slot var1 = (Slot)var0.slots.get(49);
      return var1.hasItem() && var1.getItem().is(Items.NETHER_STAR);
   }

   public static Slot findBuySlot(List<Slot> var0) {
      for (Slot var2 : var0) {
         if (isBuySlot(var2)) {
            return var2;
         }
      }

      return null;
   }

   private AuctionHelper() {
   }

   public static boolean findBuySlot(AbstractContainerScreen<?> var0) {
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

   public static String isAuctionMenu(List<Slot> var0) {
      if (var0.isEmpty()) {
         return "";
      }

      int var1 = var0.size() - 36;
      StringBuilder var2 = new StringBuilder(var1 * 24);

      for (Slot var4 : var0) {
         if (var4.index < var1) {
            var2.append(var4.index).append('=');
            if (!var4.hasItem()) {
               var2.append(EMPTY);
            } else {
               ItemStack var5 = var4.getItem();
               if (AuctionItemParser.isUnavailable(var5)) {
                  var2.append(UNAVAILABLE);
               } else {
                  var2.append(BuiltInRegistries.ITEM.getKey(var5.getItem()))
                     .append(':')
                     .append(var5.getCount())
                     .append(':')
                     .append(AuctionItemParser.getPrice(var5))
                     .append(';');
               }
            }
         }
      }

      return var2.toString();
   }

   private static String normalizeTitle(String var0) {
      return var0 == null ? "" : StringUtil.stripColor(var0).replace(' ', ' ').replace('：', ':').replaceAll("\\s*:\\s*", ":").trim().toLowerCase(Locale.ROOT);
   }
}
