package sg.ec;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;

public class VClipCommand extends Command implements MinecraftAccess {
   private static final String EXTRA = "extra";
   private static final String VCLIP = "vclip";
   private static final String VCLIP_COMMAND_USAGE = ".vclip <смещение Y> [пакеты: true/false]";
   private static final String YCLIP = "yclip";

   public VClipCommand() {
      super(VCLIP, YCLIP);
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var0 -> {
         ChatUtil.sendPrefixedMessage(VCLIP_COMMAND_USAGE);
         return 1;
      });
      var1.then(
         ((RequiredArgumentBuilder)argument("y", DoubleArgumentType.doubleArg(-2048.0, 2048.0))
               .executes(var1x -> this.performClip(DoubleArgumentType.getDouble(var1x, "y"), false)))
            .then(
               argument(EXTRA, BoolArgumentType.bool())
                  .executes(var1x -> this.performClip(DoubleArgumentType.getDouble(var1x, "y"), BoolArgumentType.getBool(var1x, EXTRA)))
            )
      );
   }

   private int performClip(double var1, boolean var3) {
      if (mc.player != null && mc.getConnection() != null && Double.isFinite(var1)) {
         double var4 = mc.player.getX();
         double var6 = mc.player.getY();
         double var8 = mc.player.getZ();
         if (var3) {
            for (int var10 = 0; var10 < 10; var10++) {
               mc.getConnection().send(new Pos(var4, var6, var8, false, false));
            }

            for (int var10 = 0; var10 < 10; var10++) {
               mc.getConnection().send(new Pos(var4, var6 + var1, var8, false, false));
            }
         }

         mc.player.setPos(var4, var6 + var1, var8);
         return 1;
      } else {
         return 0;
      }
   }
}
