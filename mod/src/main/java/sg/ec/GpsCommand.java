package sg.ec;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class GpsCommand extends Command implements MinecraftAccess {
   private static final String GPS_SET_TO_COORDS = "GPS установлен на координаты: ";
   private static final String GPS_ALREADY_DISABLED = "GPS уже отключен!";
   public static boolean enabled = false;
   public static double targetX = 0.0;
   private static final String GPS_INFO = "Информация о текущем GPS: ";
   private static final String INFO = "info";
   private static final String GPS_DISABLED = "Сейчас GPS отключен!";
   public static double targetZ = 0.0;
   private static final String GPS_DISABLED_MESSAGE = "GPS отключен!";

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> this.showUsageError(var1x));
      var1.then(literal("off").executes(var0 -> {
         if (!enabled) {
            ChatUtil.sendPrefixedMessage(Component.literal(GPS_ALREADY_DISABLED).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
         } else {
            enabled = false;
            targetX = 0.0;
            targetZ = 0.0;
            ChatUtil.sendPrefixedMessage(Component.literal(GPS_DISABLED_MESSAGE).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
         }

         return 1;
      }));
      var1.then(literal(INFO).executes(var0 -> {
         if (!enabled) {
            ChatUtil.sendPrefixedMessage(Component.literal(GPS_DISABLED).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
         } else {
            MutableComponent var1x = Component.literal(GPS_INFO).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
            MutableComponent var2 = Component.literal("x: ").setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
            MutableComponent var3 = Component.literal(String.format("%.1f", targetX).replace(",", ".")).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE));
            MutableComponent var4 = Component.literal(" z: ").setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
            MutableComponent var5 = Component.literal(String.format("%.1f", targetZ).replace(",", ".")).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE));
            ChatUtil.sendPrefixedMessage(Component.literal("").append(var1x).append(var2).append(var3).append(var4).append(var5));
         }

         return 1;
      }));
      var1.then(
         ((RequiredArgumentBuilder)argument("x", new GpsCommand.GpsCoordinateArgument()).executes(var1x -> this.showUsageError(var1x)))
            .then(
               argument("z", new GpsCommand.GpsCoordinateArgument())
                  .executes(
                     var0 -> {
                        double var1x = (Double)var0.getArgument("x", Double.class);
                        double var3 = (Double)var0.getArgument("z", Double.class);
                        enabled = true;
                        targetX = var1x;
                        targetZ = var3;
                        MutableComponent var5 = Component.literal(GPS_SET_TO_COORDS).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
                        MutableComponent var6 = Component.literal("x: " + String.format("%.1f", targetX).replace(",", "."))
                           .setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE));
                        MutableComponent var7 = Component.literal(" z: " + String.format("%.1f", targetZ).replace(",", "."))
                           .setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE));
                        ChatUtil.sendPrefixedMessage(Component.literal("").append(var5).append(var6).append(var7));
                        return 1;
                     }
                  )
            )
      );
   }

   public GpsCommand() {
      super("gps");
   }

   private static class GpsCoordinateArgument implements ArgumentType<Double> {
      public Double parse(StringReader var1) throws CommandSyntaxException {
         try {
            return var1.readDouble();
         } catch (CommandSyntaxException var2) {
            throw new SimpleCommandExceptionType(Component.literal("Неверная координата: " + var1.getString())).create();
         }
      }
   }
}
