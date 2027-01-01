package sg.ec;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;

public class CollectorCommand extends Command {
   private static final String STOP = "stop";
   private static final String COLLECTOR = "collector";
   private static final String MENU = "menu";
   private static final String COLLECTOR_NOT_RUNNING = "Сборщик не запущен";
   private static final String COLLECTOR_DESCRIPTION = "сборщик";

   private void openCollectorScreen() {
      Minecraft var1 = Minecraft.getInstance();
      var1.schedule(() -> var1.gui.setScreen(new CollectorScreen()));
   }

   public CollectorCommand() {
      super(COLLECTOR, COLLECTOR_DESCRIPTION);
   }

   private CollectorLayoutBot getCollectorBot() {
      DeepSeekClient var1 = DeepSeekClient.getInstance();
      return var1 == null ? null : var1.getHandlerManager().getCollectorLayoutBot();
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> {
         this.openCollectorScreen();
         return 1;
      });
      var1.then(literal(MENU).executes(var1x -> {
         this.openCollectorScreen();
         return 1;
      }));
      var1.then(literal("buy").executes(var1x -> {
         CollectorLayoutBot var2 = this.getCollectorBot();
         if (var2 != null) {
            var2.startLayoutBuild();
         }

         return 1;
      }));
      var1.then(literal(STOP).executes(var1x -> {
         CollectorLayoutBot var2 = this.getCollectorBot();
         if (var2 != null && var2.isRunning()) {
            var2.abortBuilding();
         } else {
            ChatUtil.sendPrefixedMessage(COLLECTOR_NOT_RUNNING);
         }

         return 1;
      }));
   }
}
