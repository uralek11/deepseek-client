package sg.ec;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.SharedSuggestionProvider;

public class AutoPilotCommand extends Command {
   private static final String AUTOPILOT_ENABLED = "Автопилот включен. цель=%.1f %.1f %.1f высота=%.1f";
   private static final String AUTOPILOT_DISABLED = "Автопилот выключен.";
   private static final String AUTOPILOT_USAGE = "Использование: .autopilot <x> <y> <z>";
   private static final String AUTOPILOT = "autopilot";
   private static final String STATUS = "status";

   public AutoPilotCommand() {
      super(AUTOPILOT);
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> {
         ElytraAutoPilot var2 = this.getElytraAutoPilot();
         if (var2 == null) {
            return 1;
         }

         this.sendStatus(var2);
         ChatUtil.sendPrefixedMessage(AUTOPILOT_USAGE);
         return 1;
      });
      var1.then(
         argument("x", DoubleArgumentType.doubleArg())
            .then(argument("y", DoubleArgumentType.doubleArg()).then(argument("z", DoubleArgumentType.doubleArg()).executes(var1x -> {
               ElytraAutoPilot var2 = this.getElytraAutoPilot();
               if (var2 != null) {
                  double var3 = DoubleArgumentType.getDouble(var1x, "x");
                  double var5 = DoubleArgumentType.getDouble(var1x, "y");
                  double var7 = DoubleArgumentType.getDouble(var1x, "z");
                  var2.setTarget(var3, var5, var7);
                  this.sendStatus(var2);
               }

               return 1;
            })))
      );
      var1.then(literal("off").executes(var1x -> {
         ElytraAutoPilot var2 = this.getElytraAutoPilot();
         if (var2 != null) {
            var2.deactivate();
            ChatUtil.sendPrefixedMessage(AUTOPILOT_DISABLED);
         }

         return 1;
      }));
      var1.then(literal(STATUS).executes(var1x -> {
         ElytraAutoPilot var2 = this.getElytraAutoPilot();
         if (var2 != null) {
            this.sendStatus(var2);
         }

         return 1;
      }));
   }

   private ElytraAutoPilot getElytraAutoPilot() {
      return DeepSeekClient.getInstance().getHandlerManager().getElytraAutoPilot();
   }

   private void sendStatus(ElytraAutoPilot var1) {
      if (var1.isActive()) {
         ChatUtil.sendPrefixedMessage(AUTOPILOT_ENABLED, var1.getTargetX(), var1.getTargetY(), var1.getTargetZ(), var1.getFlightAltitude());
      } else {
         ChatUtil.sendPrefixedMessage(AUTOPILOT_DISABLED);
      }
   }
}
