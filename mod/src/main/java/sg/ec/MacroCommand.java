package sg.ec;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.ShowText;

public class MacroCommand extends Command implements ArgumentType<String> {
   private static final String COMMAND = "команда";
   private static final String MACROS_LIST_CLEARED = "Список макросов очищен!";
   private static final String P_L_P_N = "[^\\p{L}\\p{N}_\\-]";
   private static final String MACRO_LIST_EMPTY = "Список макросов пуст!";
   private static final String NAME = "имя";
   private static final String CLEAR = "clear";
   private static final String CLICK_TO_DELETE_MACRO = "Клик для удаления макроса";
   private static final String MACRO_DELETED = "Макрос с именем '%s' удален!";
   private static final String MACROS_LIST = "Список макросов:";
   private static final String MACRO = "macro";
   private static final String LIST = "list";
   private static final String MACROS = "macros";
   private static final String REMOVE = "remove";
   private static final String MACRO_ADDED = "Макрос с именем '%s' и кнопкой активации %s добавлен!";
   private static final String DELETE = "[Удалить]";
   private static final String MACRO_INFO = "Имя: %s Клавиша: %s Текст: %s";

   private static String optionalArgument(CommandContext<SharedSuggestionProvider> var0, String var1) {
      try {
         return (String)var0.getArgument(var1, String.class);
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }

   public MacroCommand() {
      super("mac", MACROS);
   }

   private boolean nameExists(String var1) {
      return getManager().getMacros().stream().anyMatch(var1x -> var1x.getName().equalsIgnoreCase(var1));
   }

   private CompletableFuture<Suggestions> suggestMacroNames(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      List<String> var3 = getManager().getMacros().stream().map(MacroManager.MacroTrigger::getName).toList();
      return SharedSuggestionProvider.suggest(var3, var2);
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> this.showUsageError(var1x));
      var1.then(
         literal("add")
            .then(
               argument(NAME, StringArgumentType.word())
                  .then(
                     ((RequiredArgumentBuilder)argument("клавиша", StringArgumentType.word()).suggests(this::suggestKeys).executes(this::executeAdd))
                        .then(argument(COMMAND, StringArgumentType.greedyString()).executes(this::executeAdd))
                  )
            )
      );
      var1.then(literal(REMOVE).then(argument(NAME, StringArgumentType.word()).suggests(this::suggestMacroNames).executes(var0 -> {
         String var1x = (String)var0.getArgument(NAME, String.class);
         getManager().removeMacro(var1x);
         ChatUtil.sendPrefixedMessage(MACRO_DELETED, var1x);
         return 1;
      })));
      var1.then(
         literal(LIST)
            .executes(
               var1x -> {
                  List<MacroManager.MacroTrigger> var2 = getManager().getMacros();
                  if (var2.isEmpty()) {
                     ChatUtil.sendPrefixedMessage(MACRO_LIST_EMPTY);
                     return 1;
                  }

                  ChatUtil.sendPrefixedMessage(MACROS_LIST);
                  String var3 = DeepSeekClient.getInstance().getCommandManager().getPrefix();

                  for (MacroManager.MacroTrigger var5 : var2) {
                     Component var6 = Component.literal(String.format(MACRO_INFO, var5.getName(), KeyName.getKeyLabel(var5.getKey()), var5.getCommand()));
                     String var7 = var3 + this.getName() + " remove " + var5.getName();
                     Component var8 = Component.literal(DELETE)
                        .setStyle(
                           Style.EMPTY
                              .withColor(16733525)
                              .withClickEvent(new CommandClickEvent(var7))
                              .withHoverEvent(new ShowText(Component.literal(CLICK_TO_DELETE_MACRO)))
                        );
                     ChatUtil.sendPrefixedMessage(Component.literal("").append(var6).append(Component.literal(" ")).append(var8));
                  }

                  ChatUtil.sendPrefixedMessage(Component.literal("Всего: " + var2.size()));
                  return 1;
               }
            )
      );
      var1.then(literal(CLEAR).executes(var0 -> {
         if (getManager().getMacros().isEmpty()) {
            ChatUtil.sendPrefixedMessage(MACRO_LIST_EMPTY);
            return 1;
         } else {
            getManager().clearMacros();
            ChatUtil.sendPrefixedMessage(MACROS_LIST_CLEARED);
            return 1;
         }
      }));
   }

   private CompletableFuture<Suggestions> suggestKeys(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      String var3 = var2.getRemaining().toUpperCase(Locale.ROOT);

      for (KeyName var7 : KeyName.values()) {
         if (var7.name().startsWith(var3)) {
            var2.suggest(var7.name());
         }
      }

      return var2.buildFuture();
   }

   private String autoName(String var1) {
      String var2 = var1;
      if (var2.startsWith("/")) {
         var2 = var2.substring(1);
      }

      String var3 = DeepSeekClient.getInstance().getCommandManager().getPrefix();
      if (var3 != null && !var3.isEmpty() && var2.startsWith(var3)) {
         var2 = var2.substring(var3.length());
      }

      int var4 = var2.indexOf(32);
      if (var4 >= 0) {
         var2 = var2.substring(0, var4);
      }

      var2 = var2.replaceAll(P_L_P_N, "");
      if (var2.isEmpty()) {
         var2 = MACRO;
      }

      String var5 = var2;

      for (int var6 = 2; this.nameExists(var5); var6++) {
         var5 = var2 + var6;
      }

      return var5;
   }

   private static MacroManager getManager() {
      return DeepSeekClient.getInstance().getMacroManager();
   }

   private int executeAdd(CommandContext<SharedSuggestionProvider> var1) {
      String var2 = (String)var1.getArgument(NAME, String.class);
      String var3 = (String)var1.getArgument("клавиша", String.class);
      String var4 = optionalArgument(var1, COMMAND);
      List<String> var5 = new ArrayList<>();
      var5.add(var2);
      var5.add(var3);
      if (var4 != null && !var4.isBlank()) {
         var5.addAll(Arrays.asList(var4.trim().split("\\s+")));
      }

      String[] var6 = var5.toArray(String[]::new);
      if (var6.length < 2) {
         return this.showUsageError(var1);
      }

      String var7 = null;
      KeyName var8 = null;
      String var9 = null;
      if (var6.length >= 3) {
         KeyName var10 = KeyName.fromName(var6[1]);
         if (var10 != null) {
            var7 = var6[0];
            var8 = var10;
            var9 = String.join(" ", Arrays.asList(var6).subList(2, var6.length));
         }
      }

      if (var8 == null) {
         KeyName var10 = KeyName.fromName(var6[0]);
         if (var10 != null) {
            var8 = var10;
            var9 = String.join(" ", Arrays.asList(var6).subList(1, var6.length));
         }
      }

      if (var8 == null) {
         KeyName var10 = KeyName.fromName(var6[var6.length - 1]);
         if (var10 != null) {
            var8 = var10;
            var9 = String.join(" ", Arrays.asList(var6).subList(0, var6.length - 1));
         }
      }

      if (var8 != null && var9 != null && !var9.isEmpty()) {
         if (var7 == null) {
            var7 = this.autoName(var9);
         }

         getManager().addMacro(var7, var8.getCode(), var9);
         ChatUtil.sendPrefixedMessage(MACRO_ADDED, var7, KeyName.getKeyLabel(var8.getCode()));
         return 1;
      } else {
         return this.showUsageError(var1);
      }
   }

   public String parse(StringReader var1) throws CommandSyntaxException {
      return var1.readString();
   }
}
