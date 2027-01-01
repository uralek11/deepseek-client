package sg.ec;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.ShowText;

public class ConfigCommand extends Command {
   private static final String ARG_REMOVE_PARAM = "name";
   private static final String MSG_CONFIG_LIST_HEADER = "Список конфигов:";
   private static final String MSG_CONFIG_LOADED = "Конфиг с именем '%s' загружен!";
   private static final String DEFAULT_PREFIX = ".";
   private static final String SUB_CLEAR = "clear";
   private static final String MSG_CONFIGS_CLEARED = "Список конфигов очищен!";
   private static final int COLOR_DELETE_BUTTON = 16733525;
   private static final String MSG_USAGE_SAVE = "Укажите имя конфига: .cfg save <name>";
   private static final String SUB_LOAD = "load";
   private static final String SUB_REMOVE = "remove";
   private static final String ARG_LOAD_PARAM = "name";
   private static final String MSG_CONFIG_SAVED = "Конфиг с именем '%s' сохранен!";
   private static final String SUB_DIR = "dir";
   private static final String SUB_RESET = "reset";
   private static final String ARG_REMOVE_NAME = "name";
   private static final String MSG_CONFIG_DELETED = "Конфиг с именем '%s' удален!";
   private static final String HOVER_LOAD_TEXT = "Конфиг с именем '%s' загружен!";
   private static final String SUB_SAVE = "save";
   private static final String MSG_CONFIGS_EMPTY = "Список конфигов пуст!";
   private static final int COLOR_LOAD_BUTTON = 5635925;
   private static final String MSG_HELP_HINT = "Для помощи - .help";
   private static final String ARG_SAVE_NAME = "name";
   private static final String MSG_CONFIG_RESET = "Конфиг сброшен!";
   private static final String ARG_SAVE_PARAM = "name";
   private static final String SUB_LIST = "list";
   private static final String BUTTON_LOAD = "[Загрузить]";
   private static final String BUTTON_DELETE = "[Удалить]";
   private static final String MSG_INVALID_ARGS = "Неверно указаны аргументы - \"%s\"";
   private static final String SPACE = " ";
   private static final String CMD_CONFIG = "config";
   private static final String CMD_CFG = "cfg";
   private static final String ARG_LOAD_NAME = "name";
   private static final String HOVER_DELETE_TEXT = "Конфиг с именем '%s' удален!";

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(this::showUsageError);
      var1.then(literal(SUB_SAVE).then(argument(ARG_SAVE_NAME, StringArgumentType.greedyString()).executes(var0 -> {
         String var1x = normalizeName((String)var0.getArgument(ARG_SAVE_PARAM, String.class));
         if (var1x == null) {
            ChatUtil.sendPrefixedMessage(MSG_USAGE_SAVE);
            return 1;
         } else {
            buildConfigEntry().saveConfig(var1x);
            ChatUtil.sendPrefixedMessage(MSG_CONFIG_SAVED, var1x);
            return 1;
         }
      })));
      var1.then(literal(SUB_LOAD).then(argument(ARG_LOAD_NAME, StringArgumentType.greedyString()).suggests(this::suggestConfigNames).executes(var1x -> {
         String var2 = resolveExistingConfig((String)var1x.getArgument(ARG_LOAD_PARAM, String.class));
         if (var2 == null) {
            return this.showUsageError(var1x);
         }

         buildConfigEntry().loadConfig(var2);
         ChatUtil.sendPrefixedMessage(MSG_CONFIG_LOADED, var2);
         return 1;
      })));
      var1.then(literal(SUB_REMOVE).then(argument(ARG_REMOVE_NAME, StringArgumentType.greedyString()).suggests(this::suggestConfigNames).executes(var1x -> {
         String var2 = resolveExistingConfig((String)var1x.getArgument(ARG_REMOVE_PARAM, String.class));
         if (var2 == null) {
            return this.showUsageError(var1x);
         }

         buildConfigEntry().deleteConfig(var2);
         ChatUtil.sendPrefixedMessage(MSG_CONFIG_DELETED, var2);
         return 1;
      })));
      var1.then(literal(SUB_LIST).executes(var0 -> {
         List<String> var1x = buildConfigEntry().listConfigs();
         if (var1x != null && !var1x.isEmpty()) {
            ChatUtil.sendPrefixedMessage(MSG_CONFIG_LIST_HEADER);

            for (String var3 : var1x) {
               ChatUtil.sendPrefixedMessage(buildConfigEntry(var3));
            }

            return 1;
         } else {
            ChatUtil.sendPrefixedMessage(MSG_CONFIGS_EMPTY);
            return 1;
         }
      }));
      var1.then(literal(SUB_DIR).executes(var0 -> {
         try {
            File var1x = new File(ClientPaths.SYSTEM_DRIVE + "custom\\");
            Runtime.getRuntime().exec("explorer " + var1x.getAbsolutePath());
         } catch (IOException var2) {
         }

         return 1;
      }));
      var1.then(literal(SUB_CLEAR).executes(var0 -> {
         buildConfigEntry().listConfigs().forEach(buildConfigEntry()::deleteConfig);
         ChatUtil.sendPrefixedMessage(MSG_CONFIGS_CLEARED);
         return 1;
      }));
      var1.then(literal(SUB_RESET).executes(var0 -> {
         buildConfigEntry().resetAll();
         ChatUtil.sendPrefixedMessage(MSG_CONFIG_RESET);
         return 1;
      }));
   }

   private static MutableComponent buildConfigEntry(String var0) {
      String var1 = DEFAULT_PREFIX;
      DeepSeekClient var2 = DeepSeekClient.getInstance();
      if (var2 != null && var2.getCommandManager() != null) {
         var1 = var2.getCommandManager().getPrefix();
      }

      String var3 = var1 + "cfg load " + var0;
      String var4 = var1 + "cfg remove " + var0;
      MutableComponent var5 = Component.literal(var0 + " ");
      var5.append(buildConfigEntry(BUTTON_LOAD, var3, COLOR_LOAD_BUTTON, Component.literal(String.format(HOVER_LOAD_TEXT, var0))));
      var5.append(Component.literal(SPACE));
      var5.append(buildConfigEntry(BUTTON_DELETE, var4, COLOR_DELETE_BUTTON, Component.literal(String.format(HOVER_DELETE_TEXT, var0))));
      return var5;
   }

   private static String resolveExistingConfig(String var0) {
      String var1 = normalizeName(var0);
      if (var1 == null) {
         return null;
      } else {
         return buildConfigEntry().listConfigs().contains(var1) ? var1 : null;
      }
   }

   private static ConfigManager buildConfigEntry() {
      return DeepSeekClient.getInstance().getConfigManager();
   }

   @Override
   protected int showUsageError(CommandContext<SharedSuggestionProvider> var1) {
      ChatUtil.sendPrefixedMessage(MSG_INVALID_ARGS, var1.getInput());
      ChatUtil.sendPrefixedMessage(MSG_HELP_HINT);
      return 1;
   }

   public <S> CompletableFuture<Suggestions> suggestConfigNames(CommandContext<S> var1, SuggestionsBuilder var2) {
      return SharedSuggestionProvider.suggest(buildConfigEntry().listConfigs(), var2);
   }

   public ConfigCommand() {
      super(CMD_CONFIG, CMD_CFG);
   }

   private static MutableComponent buildConfigEntry(String var0, String var1, int var2, Component var3) {
      return Component.literal(var0)
         .setStyle(Style.EMPTY.withColor(var2).withUnderlined(true).withHoverEvent(new ShowText(var3)).withClickEvent(new CommandClickEvent(var1)));
   }

   private static String normalizeName(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim();
      return var1.isEmpty() ? null : var1;
   }
}
