package sg.ec;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.SharedSuggestionProvider;

public class AutoContractCommand extends Command {
   private static final String NOT_DEFINED = "не задано";
   public static String targetNickname = null;
   private static final String NICKNAME = "nickname";
   private static final String TARGET_SET = "Цель установлена: %s";
   private static final String CURRENT_TARGET = "Текущая цель: %s";
   private static final String AUTOCONTRACT = "autocontract";

   public AutoContractCommand() {
      super(AUTOCONTRACT, "act");
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var0 -> {
         ChatUtil.sendPrefixedMessage(CURRENT_TARGET, targetNickname == null ? NOT_DEFINED : targetNickname);
         return 1;
      });
      var1.then(argument(NICKNAME, StringArgumentType.greedyString()).executes(var0 -> {
         targetNickname = (String)var0.getArgument(NICKNAME, String.class);
         ChatUtil.sendPrefixedMessage(TARGET_SET, targetNickname);
         return 1;
      }));
   }
}
