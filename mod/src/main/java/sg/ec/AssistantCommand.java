package sg.ec;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.SharedSuggestionProvider;

/**
 * Text assistant: ".deepseek <free text>" / ".дипсик <free text>" / ".ds <free text>".
 * Examples: ".deepseek настрой визуалы", ".дипсик включи киллауру", ".deepseek set killaura range 4".
 */
public class AssistantCommand extends Command {
   public AssistantCommand() {
      super("deepseek", "дипсик", "ds", "ai");
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var0 -> {
         Assistant.handle("help");
         return 1;
      });
      var1.then(argument("text", StringArgumentType.greedyString()).executes(var0 -> {
         Assistant.handle(StringArgumentType.getString(var0, "text"));
         return 1;
      }));
   }
}
