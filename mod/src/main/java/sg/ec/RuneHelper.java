package sg.ec;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

public final class RuneHelper {
   private static final String PUBLICBUKKITVALUES = "PublicBukkitValues";
   private static final String MINECRAFT_WMITEMS = "minecraft:wmitems";
   private static final String RUNE5 = "rune5";
   private static final String EFFECT_LEVEL_REGEX = "дает эффект\\s+(сила|скорость|огнестойкость|прилив здоровья|везение|регенерация)\\s+(i{1,3})(?![ivx])";
   private static final Pattern effectPattern = Pattern.compile(EFFECT_LEVEL_REGEX);
   private static final String RUNE4 = "rune4";

   private RuneHelper() {
   }

   private static String normalizeText(String var0) {
      String var1 = ChatFormatting.stripFormatting(var0);
      return var1 == null ? "" : var1.toLowerCase(Locale.ROOT).replace(' ', ' ').trim();
   }

   private static RuneHelper.RuneType resolveRune(ItemStack var0) {
      CustomData var1 = (CustomData)var0.get(DataComponents.CUSTOM_DATA);
      if (var1 != null) {
         String var2 = var1.copyTag().getCompoundOrEmpty(PUBLICBUKKITVALUES).getStringOr(MINECRAFT_WMITEMS, "");
         if (var2.equals(RUNE4)) {
            return RuneHelper.RuneType.MIDAS;
         }

         if (var2.equals(RUNE5)) {
            return RuneHelper.RuneType.OBSTACLE;
         }
      }

      ItemLore var2_2 = (ItemLore)var0.get(DataComponents.LORE);
      if (var2_2 != null) {
         Set<String> var3 = new HashSet<>();

         for (Component var5 : var2_2.lines()) {
            Matcher var6 = effectPattern.matcher(normalizeText(var5.getString()));

            while (var6.find()) {
               var3.add(var6.group(1) + " " + var6.group(2));
            }
         }

         for (RuneHelper.RuneType var7 : RuneHelper.RuneType.values()) {
            if (var3.equals(var7.effectTags)) {
               return var7;
            }
         }
      }

      String var3_2 = normalizeText(var0.getHoverName().getString());

      for (RuneHelper.RuneType var7 : RuneHelper.RuneType.values()) {
         if (var3_2.equals(normalizeText(var7.displayName))) {
            return var7;
         }
      }

      return null;
   }

   public static Component getDisplayName(ItemStack var0) {
      if (var0.is(Items.PLAYER_HEAD)) {
         RuneHelper.RuneType var1_2 = resolveRune(var0);
         if (var1_2 != null) {
            return Component.literal(var1_2.displayName).withColor(var1_2.color);
         }
      }

      ItemStack var1 = var0.getItem().getDefaultInstance();
      ItemStack var2 = var0.copy();
      var2.remove(DataComponents.CUSTOM_NAME);
      var2.set(DataComponents.ITEM_NAME, var1.getItemName());
      Component var3 = var2.getItemName();
      return var3.getString().isBlank() ? var1.getItemName() : var3;
   }

   private enum RuneType {
      MIDAS("Шар Мидаса", 16756736, "сила ii", "скорость ii", "огнестойкость i"),
      OBSTACLE("Шар Препятствия", 16716354, "сила iii", "скорость ii", "огнестойкость i"),
      SORCERER("Шар Чародея", 11163135, "сила ii", "скорость i", "огнестойкость i", "прилив здоровья i"),
      FORTUNE("Шар Фортуны", 3473292, "скорость ii", "огнестойкость i", "везение ii"),
      ARCHANGEL("Шар Архангела", 3774463, "сила i", "скорость ii", "огнестойкость i", "регенерация i"),
      PEACE("Шар Покоя", 16777215, "сила ii", "скорость ii", "огнестойкость i", "прилив здоровья ii");

      private final Set<String> effectTags;
      private final String displayName;
      private final int color;

      RuneType(String var3, int var4, String... var5) {
         this.displayName = var3;
         this.color = var4;
         this.effectTags = Set.of(var5);
      }
   }
}
