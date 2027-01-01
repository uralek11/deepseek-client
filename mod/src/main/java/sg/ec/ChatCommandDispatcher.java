package sg.ec;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.SharedSuggestionProvider;

public final class ChatCommandDispatcher implements MinecraftAccess {
   private static final String INVALID_COMMAND = "Неверная команда: \"%s\"";

   public static boolean executeCommand(String var0, boolean var1) {
      DeepSeekClient var2 = DeepSeekClient.getInstance();
      if (var2 != null && var2.getCommandManager() != null && mc.player != null && mc.player.connection != null) {
         CommandManager var3 = var2.getCommandManager();
         String var4 = var3.getPrefix();
         String var5 = var0;
         if (var1) {
            if (var4.isEmpty() || !var0.startsWith(var4)) {
               return false;
            }

            var5 = var0.substring(var4.length());
         } else if (!var4.isEmpty() && var0.startsWith(var4)) {
            var5 = var0.substring(var4.length());
         }

         var5 = var5.trim();
         if (var5.isEmpty()) {
            return true;
         }

         SharedSuggestionProvider var6 = mc.player.connection.getSuggestionsProvider();

         try {
            var3.getDispatcher().execute(var5, var6);
         } catch (CommandSyntaxException var7) {
            ChatUtil.sendPrefixedMessage(INVALID_COMMAND, var0);
            if (var7.getMessage() != null && !var7.getMessage().isBlank()) {
               ChatUtil.sendPrefixedMessage(var7.getMessage());
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private ChatCommandDispatcher() {
   }
}
