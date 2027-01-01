package sg.ec;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.SharedSuggestionProvider;

public class ExchangeCommand extends Command {
   private static final String EXCHANGE_USAGE = "Использование: .exchange <кол-во коинов>";
   private static final String EXCHANGE = "exchange";
   private static final String AUTOEXCHANGE_STARTED = "Автообмен запущен на %d коинов";
   private static final String COINS = "coins";
   private static final String AUTOEXCHANGE_STOPPED = "Автообмен остановлен";
   private static final String AUTOEXCHANGE_INACTIVE = "Автообмен не активен";
   private static final String AUTOEXCHANGE_ACTIVE = "Автообмен активен: %d коинов";

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> {
         FunPayExchange var2 = this.getAutoExchange();
         if (var2 != null && var2.isActive()) {
            ChatUtil.sendPrefixedMessage(AUTOEXCHANGE_ACTIVE, var2.getTargetAmount());
         }

         ChatUtil.sendPrefixedMessage(EXCHANGE_USAGE);
         return 1;
      });
      var1.then(literal("off").executes(var1x -> {
         FunPayExchange var2 = this.getAutoExchange();
         if (var2 != null && var2.isActive()) {
            var2.deactivate();
            ChatUtil.sendPrefixedMessage(AUTOEXCHANGE_STOPPED);
         } else {
            ChatUtil.sendPrefixedMessage(AUTOEXCHANGE_INACTIVE);
         }

         return 1;
      }));
      var1.then(argument(COINS, IntegerArgumentType.integer(1, 300)).executes(var1x -> {
         FunPayExchange var2 = this.getAutoExchange();
         if (var2 == null) {
            return 1;
         }

         int var3 = IntegerArgumentType.getInteger(var1x, COINS);
         var2.start(var3);
         ChatUtil.sendPrefixedMessage(AUTOEXCHANGE_STARTED, var3);
         return 1;
      }));
   }

   public ExchangeCommand() {
      super(EXCHANGE);
   }

   private FunPayExchange getAutoExchange() {
      return DeepSeekClient.getInstance().getHandlerManager().getFunPayExchange();
   }
}
