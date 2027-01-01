package sg.ec;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.SharedSuggestionProvider;

public class IrcCommand extends Command {
   private static final String MESSAGE = "message";
   private static final String ENABLE_IRC_MODULE_FIRST = "Сначала включите модуль IRC.";
   private static final String IRC_MODULE_REQUIRED = "Включите модуль IRC и напишите .irc <сообщение>";

   public IrcCommand() {
      super("irc");
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var0 -> {
         ChatUtil.createGradientPrefix(IRC_MODULE_REQUIRED);
         return 1;
      });
      var1.then(argument(MESSAGE, StringArgumentType.greedyString()).executes(var0 -> {
         IRC var1x = DeepSeekClient.getInstance().getModuleManager().getModuleByName(IRC.class);
         if (var1x != null && var1x.isEnabled()) {
            IrcClient.getInstance().sendMessage(StringArgumentType.getString(var0, MESSAGE));
         } else {
            ChatUtil.createGradientPrefix(ENABLE_IRC_MODULE_FIRST);
         }

         return 1;
      }));
   }
}
