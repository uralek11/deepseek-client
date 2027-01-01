package sg.ec;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.ShowText;

public class BindCommand extends Command {
   private static final String COMMAND_NAME = "bind";
   private static final String WHITESPACE_REGEX = "\\s+";
   private static final String WHITESPACE_SPLIT_REGEX = "\\s+";
   private static final String SPACE = " ";
   private static final String SUBCOMMAND_CLEAR = "clear";
   private static final String WHITESPACE_DELIMITER = "\\s+";
   private static final String MSG_BIND_REMOVED = "Модуль '%s' теперь не имеет бинда!";
   private static final String MSG_BIND_SET = "Установлен бинд %s на модуль '%s'!";
   private static final String TOOLTIP_CLICK_TO_DELETE = "Клик для удаления бинда";
   private static final String ADD_SYNTAX_PREFIX = ".bind add ";
   private static final String SUBCOMMAND_LIST = "list";
   private static final String ARG_ARGS = "args";
   private static final String FORMAT_BIND_ENTRY = "%s клавиша: %s";
   private static final String ARG_ADD_ARGS = "args";
   private static final String MSG_BINDS_EMPTY = "Список биндов пуст!";
   private static final String SPACE_JOINER = " ";
   private static final String ARG_MODULE_REMOVE = "module";
   private static final int COLOR_DELETE_BUTTON = 16733525;
   private static final String ENTRY_SEPARATOR = " ";
   private static final String SUBCOMMAND_ADD = "add";
   private static final String MSG_LIST_EMPTY = "Список биндов пуст!";
   private static final String ARG_MODULE = "module";
   private static final String SUBCOMMAND_REMOVE = "remove";
   private static final String MSG_BINDS_CLEARED = "Список биндов очищен!";
   private static final String PREFIX_BIND_ADD = ".bind add ";

   private int addBind(CommandContext<SharedSuggestionProvider> var1) {
      String var2 = ((String)var1.getArgument(ARG_ADD_ARGS, String.class)).trim();
      if (var2.isEmpty()) {
         return this.showUsageError(var1);
      }

      String[] var3 = var2.split(WHITESPACE_DELIMITER);
      if (var3.length < 2) {
         return this.showUsageError(var1);
      }

      String var4 = var3[var3.length - 1];
      String var5 = String.join(SPACE_JOINER, Arrays.asList(var3).subList(0, var3.length - 1));
      KeyName var6 = KeyName.fromName(var4);
      if (var6 == null) {
         return this.showUsageError(var1);
      }

      ModuleManager var7 = DeepSeekClient.getInstance().getModuleManager();
      Module var8 = this.findModule(var7, var5);
      if (var8 == null) {
         return this.showUsageError(var1);
      }

      var8.setBind(var6.getCode());
      ChatUtil.sendPrefixedMessage(MSG_BIND_SET, KeyName.getKeyLabel(var8.getBind()), var8.getName());
      return 1;
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> this.showUsageError(var1x));
      var1.then(literal(SUBCOMMAND_ADD).then(argument(ARG_ARGS, StringArgumentType.greedyString()).suggests(this::suggestAdd).executes(this::addBind)));
      var1.then(
         literal(SUBCOMMAND_REMOVE)
            .then(argument(ARG_MODULE_REMOVE, StringArgumentType.greedyString()).suggests(this::suggestRemove).executes(this::removeBind))
      );
      var1.then(literal(SUBCOMMAND_LIST).executes(this::listBinds));
      var1.then(literal(SUBCOMMAND_CLEAR).executes(this::clearBinds));
   }

   private CompletableFuture<Suggestions> suggestAdd(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      String var3 = var2.getInput();
      String var4 = var3.toLowerCase(Locale.ROOT);
      int var5 = var4.indexOf(PREFIX_BIND_ADD);
      String var6 = var5 == -1 ? "" : var3.substring(var5 + ADD_SYNTAX_PREFIX.length());
      boolean var7 = var6.endsWith(SPACE);
      String var8 = var6.trim();
      String[] var9 = var8.isEmpty() ? new String[0] : var8.split(WHITESPACE_SPLIT_REGEX);
      int var10;
      if (var9.length == 0) {
         var10 = var3.length();
      } else if (var7) {
         var10 = var3.length();
      } else {
         var10 = var3.length() - var9[var9.length - 1].length();
      }

      SuggestionsBuilder var11 = new SuggestionsBuilder(var3, var10);
      if (var9.length == 0 || var9.length == 1 && !var7) {
         String var12 = var9.length == 0 ? "" : this.normalizeName(var9[0]);

         for (String var15 : DeepSeekClient.getInstance()
            .getModuleManager()
            .getModules()
            .stream()
            .map(Module::getName)
            .map(this::normalizeName)
            .filter(var1x -> var1x.toLowerCase(Locale.ROOT).startsWith(var12.toLowerCase(Locale.ROOT)))
            .collect(Collectors.toList())) {
            var11.suggest(var15);
         }

         return var11.buildFuture();
      } else if (var9.length == 1 || var9.length == 2 && !var7) {
         String var12 = var9.length == 2 ? var9[1].toUpperCase(Locale.ROOT) : "";

         for (KeyName var16 : KeyName.values()) {
            if (var16.name().startsWith(var12)) {
               var11.suggest(var16.name());
            }
         }

         return var11.buildFuture();
      } else {
         return var11.buildFuture();
      }
   }

   private CompletableFuture<Suggestions> suggestRemove(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      List<String> var3 = DeepSeekClient.getInstance()
         .getModuleManager()
         .getModules()
         .stream()
         .map(Module::getName)
         .map(this::normalizeName)
         .collect(Collectors.toList());
      return SharedSuggestionProvider.suggest(var3, var2);
   }

   private int listBinds(CommandContext<SharedSuggestionProvider> var1) {
      List<Module> var2 = DeepSeekClient.getInstance().getModuleManager().getModules().stream().filter(var0 -> var0.getBind() != -100).toList();
      if (var2.isEmpty()) {
         ChatUtil.sendPrefixedMessage(MSG_LIST_EMPTY);
         return 1;
      }

      String var3 = DeepSeekClient.getInstance().getCommandManager().getPrefix();

      for (Module var5 : var2) {
         Component var6 = Component.literal(String.format(FORMAT_BIND_ENTRY, var5.getName(), KeyName.getKeyLabel(var5.getBind())));
         Component var7 = Component.literal("[Удалить]")
            .setStyle(
               Style.EMPTY
                  .withColor(COLOR_DELETE_BUTTON)
                  .withClickEvent(new CommandClickEvent(var3 + this.getName() + " remove " + this.normalizeName(var5.getName())))
                  .withHoverEvent(new ShowText(Component.literal(TOOLTIP_CLICK_TO_DELETE)))
            );
         ChatUtil.sendPrefixedMessage(Component.literal("").append(var6).append(Component.literal(ENTRY_SEPARATOR)).append(var7));
      }

      ChatUtil.sendPrefixedMessage(Component.literal("Всего: " + var2.size()));
      return 1;
   }

   private int removeBind(CommandContext<SharedSuggestionProvider> var1) {
      String var2 = (String)var1.getArgument(ARG_MODULE, String.class);
      ModuleManager var3 = DeepSeekClient.getInstance().getModuleManager();
      Module var4 = this.findModule(var3, var2);
      if (var4 == null) {
         return this.showUsageError(var1);
      }

      var4.setBind(-100);
      ChatUtil.sendPrefixedMessage(MSG_BIND_REMOVED, var4.getName());
      return 1;
   }

   private Module findModule(ModuleManager var1, String var2) {
      Module var3 = var1.getModuleByName(var2);
      if (var3 != null) {
         return var3;
      }

      String var4 = this.normalizeName(var2);

      for (Module var6 : var1.getModules()) {
         if (this.normalizeName(var6.getName()).equalsIgnoreCase(var4)) {
            return var6;
         }
      }

      return null;
   }

   private String normalizeName(String var1) {
      return var1.replaceAll(WHITESPACE_REGEX, "");
   }

   public BindCommand() {
      super(COMMAND_NAME);
   }

   private int clearBinds(CommandContext<SharedSuggestionProvider> var1) {
      boolean var2 = DeepSeekClient.getInstance().getModuleManager().getModules().stream().anyMatch(var0 -> var0.getBind() != -100);
      if (!var2) {
         ChatUtil.sendPrefixedMessage(MSG_BINDS_EMPTY);
         return 1;
      } else {
         DeepSeekClient.getInstance().getModuleManager().getModules().forEach(var0 -> var0.setBind(-100));
         ChatUtil.sendPrefixedMessage(MSG_BINDS_CLEARED);
         return 1;
      }
   }
}
