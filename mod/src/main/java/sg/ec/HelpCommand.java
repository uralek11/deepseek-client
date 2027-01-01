package sg.ec;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class HelpCommand extends Command {
   private static final Style GRAY_STYLE = Style.EMPTY.withColor(ColorUtil.rgb(135, 135, 135));

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(
         var1x -> {
            int var2 = ColorUtil.rgb(255, 255, 255);
            int var3 = ColorUtil.parseHex(var2, 0.5F);
            HelpCommand.HelpEntry[] var4 = new HelpCommand.HelpEntry[]{
               new HelpCommand.HelpEntry("deepseek", new String[]{"<текст>"}, HelpCommand.BracketStyle.ANGLE, "дипсик"),
               new HelpCommand.HelpEntry("autocontract", new String[]{"<ник>"}, HelpCommand.BracketStyle.SQUARE, "act"),
               new HelpCommand.HelpEntry("autopilot", new String[]{"<x> <y> <z>", "off", "status"}, HelpCommand.BracketStyle.SQUARE),
               new HelpCommand.HelpEntry("bind", new String[]{"add <модуль> <клавиша>", "remove <модуль>", "list", "clear"}, HelpCommand.BracketStyle.SQUARE),
               new HelpCommand.HelpEntry(
                  "blockesp",
                  new String[]{"add <блок> <цвет>", "add shulkers <цвет>", "remove <блок>", "list", "clear"},
                  HelpCommand.BracketStyle.SQUARE,
                  "besp"
               ),
               new HelpCommand.HelpEntry("ccc", new String[0], HelpCommand.BracketStyle.NONE),
               new HelpCommand.HelpEntry(
                  "config", new String[]{"save <имя>", "load <имя>", "remove <имя>", "list", "dir", "clear", "reset"}, HelpCommand.BracketStyle.SQUARE, "cfg"
               ),
               new HelpCommand.HelpEntry("exchange", new String[]{"<1-300>", "off"}, HelpCommand.BracketStyle.SQUARE),
               new HelpCommand.HelpEntry("fakeplayer", new String[]{"add", "delete"}, HelpCommand.BracketStyle.SQUARE),
               new HelpCommand.HelpEntry("fr", new String[]{"add <игрок>", "remove <игрок>", "list", "clear"}, HelpCommand.BracketStyle.SQUARE, "friend"),
               new HelpCommand.HelpEntry("gps", new String[]{"<x> <z>", "off", "info"}, HelpCommand.BracketStyle.SQUARE),
               new HelpCommand.HelpEntry("help", new String[0], HelpCommand.BracketStyle.NONE),
               new HelpCommand.HelpEntry("collector", new String[]{"menu", "buy", "stop"}, HelpCommand.BracketStyle.SQUARE, "сборщик"),
               new HelpCommand.HelpEntry(
                  "mac",
                  new String[]{"add [имя] <клавиша> <команда>", "add <команда> <клавиша>", "remove <имя>", "list", "clear"},
                  HelpCommand.BracketStyle.SQUARE,
                  "macros"
               ),
               new HelpCommand.HelpEntry(
                  "neuro",
                  new String[]{"record <имя>", "stop", "train <датасет> <модель> [эпохи]", "select <модель>", "list", "status", "cancel"},
                  HelpCommand.BracketStyle.SQUARE
               ),
               new HelpCommand.HelpEntry("rct", new String[0], HelpCommand.BracketStyle.NONE),
               new HelpCommand.HelpEntry("staff", new String[]{"add <игрок>", "remove <игрок>", "list", "clear"}, HelpCommand.BracketStyle.SQUARE),
               new HelpCommand.HelpEntry("tp", new String[]{"ник"}, HelpCommand.BracketStyle.ANGLE)
            };

            for (HelpCommand.HelpEntry var8 : var4) {
               this.printCommandUsage(var8.name, var8.subcommands, var8.bracketType, var2, var3);
               if (var8.alias != null) {
                  this.printAlias(var8.alias, var8.name, var2, var3);
               }
            }

            return 1;
         }
      );
   }

   private void printCommandUsage(String var1, String[] var2, HelpCommand.BracketStyle var3, int var4, int var5) {
      MutableComponent var6 = GradientTextUtil.applyGradient("." + var1, var4, var5);
      MutableComponent var7 = Component.literal(var3.openBracket).setStyle(GRAY_STYLE);

      for (int var8 = 0; var8 < var2.length; var8++) {
         var7.append(Component.literal(var2[var8]).setStyle(GRAY_STYLE));
         if (var8 < var2.length - 1) {
            var7.append(Component.literal(" | ").setStyle(GRAY_STYLE));
         }
      }

      var7.append(Component.literal(var3.closeBracket).setStyle(GRAY_STYLE));
      ChatUtil.sendPrefixedMessage(Component.literal("").append(var6).append(Component.literal(" ")).append(var7));
   }

   private void printAlias(String var1, String var2, int var3, int var4) {
      MutableComponent var5 = GradientTextUtil.applyGradient("." + var1, var3, var4);
      MutableComponent var6 = Component.literal(" -> " + var2).setStyle(GRAY_STYLE);
      ChatUtil.sendPrefixedMessage(Component.literal("").append(var5).append(var6));
   }

   public HelpCommand() {
      super("help");
   }

   private enum BracketStyle {
      PARENTHESES("(", ")"),
      SQUARE("[", "]"),
      ANGLE("<", ">"),
      NONE("", "");

      private final String closeBracket;
      private final String openBracket;

      BracketStyle(String var3, String var4) {
         this.openBracket = var3;
         this.closeBracket = var4;
      }
   }

   private record HelpEntry(String name, String[] subcommands, HelpCommand.BracketStyle bracketType, String alias) {
      HelpEntry(String var1, String[] var2, HelpCommand.BracketStyle var3) {
         this(var1, var2, var3, null);
      }
   }
}
