package sg.ec;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Arrays;
import java.util.List;
import net.minecraft.commands.SharedSuggestionProvider;

public abstract class Command {
   public final List<String> names;

   protected int showUsageError(CommandContext<SharedSuggestionProvider> var1) {
      ChatUtil.sendPrefixedMessage("Неверно указаны аргументы - \"%s\"", var1.getInput());
      ChatUtil.sendPrefixedMessage("Для помощи - .help");
      return 1;
   }

   public static LiteralArgumentBuilder<SharedSuggestionProvider> literal(String var0) {
      return LiteralArgumentBuilder.literal(var0);
   }

   public Command(String... var1) {
      this.names = Arrays.asList(var1);
   }

   public static <T> RequiredArgumentBuilder<SharedSuggestionProvider, T> argument(String var0, ArgumentType<T> var1) {
      return RequiredArgumentBuilder.argument(var0, var1);
   }

   public String getName() {
      return this.names.getFirst();
   }

   public void register(CommandDispatcher<SharedSuggestionProvider> var1) {
      for (String var3 : this.names) {
         LiteralArgumentBuilder<SharedSuggestionProvider> var4 = LiteralArgumentBuilder.literal(var3);
         this.run(var4);
         var1.register(var4);
      }
   }

   public abstract void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1);
}
