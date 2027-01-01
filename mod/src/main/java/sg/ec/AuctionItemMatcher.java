package sg.ec;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

public final class AuctionItemMatcher {
   public static final int INVENTORY_SIZE = 36;
   private static final String P_L_P_N = "[\\p{L}\\p{N} _.-]+";

   private static boolean hasEffect(List<MobEffectInstance> var0, MobEffectInstance var1) {
      for (MobEffectInstance var3 : var0) {
         if (var3.getEffect().is(var1.getEffect()) && var3.getAmplifier() == var1.getAmplifier()) {
            return true;
         }
      }

      return false;
   }

   private AuctionItemMatcher() {
   }

   private static boolean hasNoFilters(WantedItem var0) {
      return var0.setNote().isEmpty()
         && var0.getCustomDataKeys().isEmpty()
         && var0.getCustomModelData().isEmpty()
         && !var0.isUnbreakableRequired()
         && !var0.hasPotionEffects()
         && (var0.getItemName() == null || var0.getItemName().isBlank());
   }

   private static boolean matchesCustomData(ItemStack var0, WantedItem var1) {
      List<String> var2 = var1.getCustomDataKeys();
      if (var2.isEmpty()) {
         return true;
      }

      CustomData var3 = (CustomData)var0.get(DataComponents.CUSTOM_DATA);
      if (var3 == null) {
         return false;
      }

      CompoundTag var4 = var3.copyTag();

      for (String var6 : var2) {
         if (!var4.contains(var6)) {
            return false;
         }
      }

      return true;
   }

   public static boolean hasEffect(ItemStack var0, WantedItem var1) {
      if (var1 == null || var0 == null || var0.isEmpty()) {
         return false;
      } else {
         return matches(var0, var1) ? true : hasNoFilters(var1) && var0.is(var1.getStack().getItem());
      }
   }

   public static String sanitizeName(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim();
      return !var1.isEmpty() && var1.length() <= 32 && var1.matches(P_L_P_N) ? var1 : null;
   }

   private static boolean hasFilters(WantedItem var0) {
      return !var0.setNote().isEmpty() || !var0.getCustomDataKeys().isEmpty() || !var0.getCustomModelData().isEmpty() || var0.hasPotionEffects();
   }

   private static boolean matchesLore(ItemStack var0, WantedItem var1) {
      List<String> var2 = var1.setNote();
      if (var2.isEmpty()) {
         return true;
      }

      ItemLore var3 = (ItemLore)var0.get(DataComponents.LORE);
      if (var3 == null) {
         return false;
      }

      StringBuilder var4 = new StringBuilder();

      for (Component var6 : var3.lines()) {
         var4.append(normalizeString(var6.getString())).append('\n');
      }

      String var5 = var4.toString();

      for (String var7 : var2) {
         if (!var5.contains(normalizeString(var7))) {
            return false;
         }
      }

      return true;
   }

   private static boolean matchesExactName(ItemStack var0, WantedItem var1) {
      String var2 = normalizeString(var0.getHoverName().getString());
      String var3 = var1.getDisplayName();
      if (var3 != null && !var3.isBlank() && var2.equals(normalizeString(var3))) {
         return true;
      }

      String var4 = var1.getItemName();
      return var4 != null && !var4.isBlank() && var2.equals(normalizeString(var4));
   }

   public static boolean matches(ItemStack var0, WantedItem var1) {
      if (var0 == null || var0.isEmpty() || var1 == null) {
         return false;
      } else if (!var0.is(var1.getStack().getItem())) {
         return false;
      } else if (!matchesNameContains(var0, var1)) {
         return false;
      } else if (var1.isUnbreakableRequired() && !var0.has(DataComponents.UNBREAKABLE)) {
         return false;
      } else if (!matchesCustomData(var0, var1)) {
         return false;
      } else {
         return !matchesPotion(var0, var1) ? false : matchesLore(var0, var1);
      }
   }

   public static boolean isUsableItem(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Item var1 = var0.getItem();
         return var0.has(DataComponents.FOOD)
            || var0.has(DataComponents.POTION_CONTENTS)
            || var0.has(DataComponents.FIREWORKS)
            || var1 instanceof BowItem
            || var1 instanceof CrossbowItem
            || var1 instanceof TridentItem
            || var1 == Items.ENDER_PEARL
            || var1 == Items.ENDER_EYE
            || var1 == Items.SNOWBALL
            || var1 == Items.EGG
            || var1 == Items.EXPERIENCE_BOTTLE
            || var1 == Items.SHIELD
            || var1 == Items.CHORUS_FRUIT
            || var1 == Items.FISHING_ROD
            || var1 == Items.SPLASH_POTION
            || var1 == Items.LINGERING_POTION
            || var1 == Items.GOAT_HORN
            || var1 == Items.WIND_CHARGE
            || var1 == Items.FIRE_CHARGE
            || var1 == Items.FLINT_AND_STEEL
            || var1 == Items.BRUSH
            || var1 == Items.MILK_BUCKET
            || var1 == Items.WATER_BUCKET
            || var1 == Items.LAVA_BUCKET;
      } else {
         return false;
      }
   }

   private static boolean matchesNameContains(ItemStack var0, WantedItem var1) {
      if (!var1.isNameCheckSkipped() && !hasFilters(var1)) {
         String var2 = normalizeString(var0.getHoverName().getString());
         String var3 = var1.getItemName();
         if (var3 != null && !var3.isBlank() && var2.contains(normalizeString(var3))) {
            return true;
         }

         String var4 = var1.getDisplayName();
         return var4 != null && !var4.isBlank() ? var2.contains(normalizeString(var4)) : true;
      } else {
         return true;
      }
   }

   private static String normalizeString(String var0) {
      return StringUtil.stripColor(var0).toLowerCase(Locale.ROOT).trim();
   }

   private static boolean matchesPotion(ItemStack var0, WantedItem var1) {
      if (!var1.hasPotionEffects()) {
         return true;
      }

      if (matchesExactName(var0, var1)) {
         return true;
      }

      PotionContents var2 = (PotionContents)var0.get(DataComponents.POTION_CONTENTS);
      if (var2 == null) {
         return false;
      }

      Integer var3 = var1.getPotionColor();
      if (var3 == null || !var2.customColor().isEmpty() && (Integer)var2.customColor().get() == var3) {
         List<MobEffectInstance> var4 = var2.customEffects();

         for (MobEffectInstance var6 : var1.getPotionEffects()) {
            if (!hasEffect(var4, var6)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }
}
