package sg.ec;

import net.minecraft.network.chat.TextColor;

public class StatusEffectHelper implements MinecraftAccess {
   private static final String JUMP_BOOST = "jump_boost";
   private static final String SPEED = "speed";
   private static final String ABSORPTION = "absorption";
   private static final String FIRE_RESISTANCE = "fire_resistance";
   private static final String STRENGTH = "strength";
   private static final String REGENERATION = "regeneration";

   public static String formatDuration(int var0) {
      int var1 = var0 / 20;
      int var2 = var1 / 60;
      var1 %= 60;
      return String.format("%d:%02d", var2, var1);
   }

   public static TextColor getEffectColor(String var0) {
      var0 = var0.toLowerCase();
      if (var0.contains(STRENGTH)) {
         return TextColor.RED;
      } else if (var0.contains(FIRE_RESISTANCE)) {
         return TextColor.GOLD;
      } else if (var0.contains(SPEED)) {
         return TextColor.AQUA;
      } else if (var0.contains(ABSORPTION)) {
         return TextColor.YELLOW;
      } else if (var0.contains(REGENERATION)) {
         return TextColor.LIGHT_PURPLE;
      } else {
         return var0.contains(JUMP_BOOST) ? TextColor.GREEN : TextColor.WHITE;
      }
   }
}
