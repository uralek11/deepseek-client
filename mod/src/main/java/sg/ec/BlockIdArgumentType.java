package sg.ec;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

public class BlockIdArgumentType implements ArgumentType<String> {
   public static BlockIdArgumentType blockId() {
      return new BlockIdArgumentType();
   }

   public static String getBlockId(CommandContext<?> var0, String var1) {
      return (String)var0.getArgument(var1, String.class);
   }

   public String parse(StringReader var1) throws CommandSyntaxException {
      int var2 = var1.getCursor();

      while (var1.canRead() && var1.peek() != ' ') {
         var1.skip();
      }

      return var1.getString().substring(var2, var1.getCursor());
   }
}
