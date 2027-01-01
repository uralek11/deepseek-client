package sg.ec;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

public final class AuctionItemParser {
   private static final String SELLER_REGEX = "Продавец:\\s*(\\S+)";
   private static final Pattern amountPattern = Pattern.compile("((?:\\d{1,3}(?:[\\s._,]\\d{3})+)|(?:\\d+(?:[\\.,]\\d+)?))");
   private static final Pattern sellerPattern = Pattern.compile(SELLER_REGEX, 66);
   private static final String PRICE = "цена";
   private static final String ITEM_UNAVAILABLE = "товар не актуален";

   public static boolean isUnavailable(ItemStack var0) {
      String var1 = StringUtil.stripColor(var0.getHoverName().getString()).toLowerCase(Locale.ROOT);
      return var1.contains(ITEM_UNAVAILABLE);
   }

   private static Double parseAmount(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.replace(" ", "");
         if (var1.isEmpty()) {
            return null;
         }

         try {
            return var1.matches("\\d{1,3}(?:[._,]\\d{3})+") ? Double.parseDouble(var1.replaceAll("[._,]", "")) : Double.parseDouble(var1.replace(',', '.'));
         } catch (NumberFormatException var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static long findMaxAmount(String var0) {
      Matcher var1 = amountPattern.matcher(var0);
      long var2 = -1L;

      while (var1.find()) {
         Double var4 = parseAmount(var1.group(1));
         if (var4 != null) {
            var2 = Math.max(var2, var4.longValue());
         }
      }

      return var2;
   }

   private AuctionItemParser() {
   }

   public static long getPrice(ItemStack var0) {
      ItemLore var1 = (ItemLore)var0.get(DataComponents.LORE);
      if (var1 == null) {
         return -1L;
      }

      for (Component var3 : var1.lines()) {
         String var4 = StringUtil.stripColor(var3.getString()).toLowerCase(Locale.ROOT);
         if (var4.contains("$") || var4.contains(PRICE)) {
            return findMaxAmount(var4);
         }
      }

      return -1L;
   }

   public static String findMaxAmount(ItemStack var0) {
      ItemLore var1 = (ItemLore)var0.get(DataComponents.LORE);
      if (var1 == null) {
         return null;
      }

      for (Component var3 : var1.lines()) {
         String var4 = NicknameNormalizer.normalize(StringUtil.stripColor(var3.getString()));
         Matcher var5 = sellerPattern.matcher(var4);
         if (var5.find()) {
            return var5.group(1);
         }
      }

      return null;
   }

   public static long parseAmountLong(String var0) {
      Double var1 = parseAmount(var0);
      return var1 == null ? -1L : var1.longValue();
   }
}
