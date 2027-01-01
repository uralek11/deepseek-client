package sg.ec;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.SharedSuggestionProvider;

public class RctCommand extends Command {
   private static final String GRIEF_NOT_FOUND = "Гриф не найден!";
   private static final String REALLYWORLD = "reallyworld";
   private static final String ANARCHY_NOT_FOUND = "Анархия не найдена.";
   private static final String RCT_ONLY_FUNTIME_REALYWORLD = "Этот .rct работает только на ReallyWorld/Funtime.";
   private static final String RCT_UNAVAILABLE_IN_PVP = "Rct недоступен в PvP режиме.";
   private static final String FUNTIME = "funtime";

   public RctCommand() {
      super("rct");
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var0 -> {
         if (PvpTimerTracker.isPvpActive()) {
            ChatUtil.sendPrefixedMessage(RCT_UNAVAILABLE_IN_PVP);
            return 1;
         }

         String var1x = EntityTargetHelper.getServerIp().toLowerCase();
         if (var1x.contains(REALLYWORLD)) {
            if (AnarchySwitcher.findGriefNumber() == -1) {
               ChatUtil.sendPrefixedMessage(GRIEF_NOT_FOUND);
            } else {
               AnarchySwitcher.clearTarget();
               AnarchySwitcher.startSwitch();
            }
         } else if (var1x.contains(FUNTIME)) {
            if (AnarchyModeHelper.getCurrentAnarchy() <= 0) {
               ChatUtil.sendPrefixedMessage(ANARCHY_NOT_FOUND);
            } else {
               AnarchyModeHelper.sendHubTransfer();
            }
         } else {
            ChatUtil.sendPrefixedMessage(RCT_ONLY_FUNTIME_REALYWORLD);
         }

         return 1;
      });
   }
}
