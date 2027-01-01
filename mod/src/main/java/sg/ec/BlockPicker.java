package sg.ec;

import java.util.List;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class BlockPicker {
   private static final Set<Item> junkItems = Set.of(
      Items.GLASS_BOTTLE,
      Items.DIRT,
      Items.COARSE_DIRT,
      Items.ROOTED_DIRT,
      Items.COBBLESTONE,
      Items.COBBLED_DEEPSLATE,
      Items.STONE,
      Items.DEEPSLATE,
      Items.GRANITE,
      Items.DIORITE,
      Items.ANDESITE,
      Items.TUFF,
      Items.NETHERRACK,
      Items.BASALT,
      Items.BLACKSTONE,
      Items.SAND,
      Items.RED_SAND,
      Items.GRAVEL
   );

   private BlockPicker() {
   }

   public static int findJunkSlot(List<ItemStack> var0, int var1) {
      int var2 = -1;

      for (int var3 = 0; var3 < Math.min(var0.size(), 36); var3++) {
         if (var3 != var1) {
            ItemStack var4 = var0.get(var3);
            if (isJunkItem(var4)
               && (
                  var2 == -1
                     || var4.getCount() < var0.get(var2).getCount()
                     || var4.getCount() == var0.get(var2).getCount() && var4.is(Items.GLASS_BOTTLE) && !var0.get(var2).is(Items.GLASS_BOTTLE)
               )) {
               var2 = var3;
            }
         }
      }

      return var2;
   }

   private static boolean isJunkItem(ItemStack var0) {
      return !var0.isEmpty() && junkItems.contains(var0.getItem()) && ItemStack.isSameItemSameComponents(var0, var0.getItem().getDefaultInstance());
   }
}
