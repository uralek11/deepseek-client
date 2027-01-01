package sg.ec;

import java.util.Locale;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class IdentifierHelper {
   private static final String MINECRAFT = "minecraft:";
   private static final String MINECRAFT_MINECRAFT = "minecraft:minecraft:";

   private static Identifier tryParseId(String var0) {
      return Identifier.tryParse("minecraft:" + var0);
   }

   public static Identifier resolveBlockId(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim();
      if (var1.isEmpty()) {
         return null;
      }

      var1 = var1.toLowerCase(Locale.ROOT);

      while (var1.startsWith(MINECRAFT_MINECRAFT)) {
         var1 = var1.substring(MINECRAFT.length());
      }

      Identifier var2 = Identifier.tryParse(var1);
      if (var2 != null) {
         Identifier var3 = toBlockId(var2);
         if (var3 != null) {
            return var3;
         }
      }

      if (!var1.contains(":")) {
         Identifier var3 = tryParseId(var1);
         if (var3 != null) {
            Identifier var4 = toBlockId(var3);
            if (var4 != null) {
               return var4;
            }
         }
      }

      return null;
   }

   private static Identifier toBlockId(Identifier var0) {
      if (BuiltInRegistries.BLOCK.containsKey(var0)) {
         Block var1 = BuiltInRegistries.BLOCK.get(var0).<Block>map(Reference::value).orElse(null);
         if (var1 != null && var1 != Blocks.AIR) {
            return var0;
         }
      }

      if (BuiltInRegistries.ITEM.containsKey(var0)) {
         Item var1_2 = BuiltInRegistries.ITEM.get(var0).<Item>map(Reference::value).orElse(null);
         if (var1_2 instanceof BlockItem var2) {
            Block var3 = var2.getBlock();
            if (var3 != null && var3 != Blocks.AIR) {
               return BuiltInRegistries.BLOCK.getKey(var3);
            }
         }
      }

      return null;
   }

   private IdentifierHelper() {
   }
}
