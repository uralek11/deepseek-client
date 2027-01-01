package sg.ec;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class AuctionSlotPicker {
   private AuctionSlotPicker() {
   }

   public static AuctionSlotPicker.SlotPickResult pickSlot(List<Slot> var0, List<WantedItem> var1, Random var2, AuctionSlotPicker.AuctionMatchListener var3) {
      int var4 = var0.size() - 36;
      List<Slot> var5 = new ArrayList<>();

      for (Slot var7 : var0) {
         if (var7.hasItem() && var7.index < var4) {
            ItemStack var8 = var7.getItem();
            if (!AuctionItemParser.isUnavailable(var8)) {
               long var9 = AuctionItemParser.getPrice(var8);
               int var11 = var8.getCount();
               if (var9 > 0L && var11 > 0) {
                  for (WantedItem var13 : var1) {
                     if (var13.isEnabled() && var13.getPrice() != null && !var13.getPrice().isBlank() && AuctionItemMatcher.matches(var8, var13)) {
                        long var14 = AuctionItemParser.parseAmountLong(var13.getPrice());
                        long var16 = var14 * var11;
                        if (var14 > 0L && var9 <= var16) {
                           var3.onMatch(var13, var11, var9, var16, var7.index);
                           var5.add(var7);
                           break;
                        }
                     }
                  }
               }
            }
         }
      }

      Slot var6 = var5.isEmpty() ? null : var5.get(var2.nextInt(var5.size()));
      return new AuctionSlotPicker.SlotPickResult(var6, var5.size());
   }

   @FunctionalInterface
   public interface AuctionMatchListener {
      void onMatch(WantedItem var1, int var2, long var3, long var5, int var7);
   }

   public record SlotPickResult(Slot slot, int candidateCount) {
   }
}
