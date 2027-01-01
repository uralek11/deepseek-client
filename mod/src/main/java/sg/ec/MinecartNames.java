package sg.ec;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.Identifier;

public final class MinecartNames {
   private static final String TNT_MINECART_ID = "tnt_minecart";
   private static final String NAME_HOPPER_MINECART = "Вагонетка с воронкой";
   private static final String MINECRAFT_NAMESPACE = "minecraft";
   private static final String SPAWNER_MINECART_ID = "spawner_minecart";
   private static final String NAME_MINECART = "Вагонетка";
   private static final String MINECRAFT_PREFIX = "minecraft:";
   private static final String NAME_SPAWNER_MINECART = "Вагонетка со спавнером";
   private static final String COMMAND_BLOCK_MINECART_ID = "command_block_minecart";
   private static final String FURNACE_MINECART_ID = "furnace_minecart";
   private static final String HOPPER_MINECART_ID = "hopper_minecart";
   private static final String NAME_TNT_MINECART = "Вагонетка с ТНТ";
   private static final String CHEST_MINECART_ID = "chest_minecart";
   private static final Map<Identifier, String> names = new LinkedHashMap<>();
   private static final String NAME_COMMAND_BLOCK_MINECART = "Вагонетка с командным блоком";
   private static final String MINECART_ID = "minecart";
   private static final String DUPLICATE_MINECRAFT_PREFIX = "minecraft:minecraft:";
   private static final String NAME_CHEST_MINECART = "Вагонетка с сундуком";
   private static final String NAME_FURNACE_MINECART = "Вагонетка с печью";
   private static final String NAMESPACE_SEPARATOR = ":";

   public static Set<Identifier> getKnownIds() {
      return Collections.unmodifiableSet(names.keySet());
   }

   private static void register(String var0, String var1) {
      names.put(Identifier.fromNamespaceAndPath(MINECRAFT_NAMESPACE, var0), var1);
   }

   public static String getDisplayName(Identifier var0) {
      return names.get(var0);
   }

   public static boolean isKnown(Identifier var0) {
      return var0 != null && names.containsKey(var0);
   }

   private MinecartNames() {
   }

   public static Identifier resolveMinecartId(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim().toLowerCase(Locale.ROOT);
      if (var1.isEmpty()) {
         return null;
      }

      while (var1.startsWith(DUPLICATE_MINECRAFT_PREFIX)) {
         var1 = var1.substring(MINECRAFT_PREFIX.length());
      }

      Identifier var2 = Identifier.tryParse(var1);
      if (var2 != null && names.containsKey(var2)) {
         return var2;
      }

      if (!var1.contains(NAMESPACE_SEPARATOR)) {
         Identifier var3 = Identifier.fromNamespaceAndPath(MINECRAFT_NAMESPACE, var1);
         if (names.containsKey(var3)) {
            return var3;
         }
      }

      return null;
   }

   static {
      register(MINECART_ID, NAME_MINECART);
      register(CHEST_MINECART_ID, NAME_CHEST_MINECART);
      register(FURNACE_MINECART_ID, NAME_FURNACE_MINECART);
      register(TNT_MINECART_ID, NAME_TNT_MINECART);
      register(HOPPER_MINECART_ID, NAME_HOPPER_MINECART);
      register(SPAWNER_MINECART_ID, NAME_SPAWNER_MINECART);
      register(COMMAND_BLOCK_MINECART_ID, NAME_COMMAND_BLOCK_MINECART);
   }
}
