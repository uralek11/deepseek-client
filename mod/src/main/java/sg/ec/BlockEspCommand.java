package sg.ec;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;

public class BlockEspCommand extends Command {
   private static final String BLOCK_NOT_FOUND_PREFIX = "Блок '";
   private static final String EXAMPLE_SHORT_ID = "chest";
   private static final String COLOR_BLACK = "black";
   private static final String SHULKER_ORANGE = "minecraft:orange_shulker_box";
   private static final String LITERAL_SHULKERS = "shulkers";
   private static final String BLOCK_REMOVED_PREFIX = "Блок '";
   private static final String ARG_BLOCK_QUERY = "block";
   private static final String MINECART_ADDED_SUFFIX = "' добавлена с цветом ";
   private static final String SHULKER_COLOR_FORMAT = "#%06X";
   private static final String USAGE_PREFIX = "Использование: ";
   private static final String SHULKER_BROWN = "minecraft:brown_shulker_box";
   private static final String COLOR_LABEL = " Цвет: ";
   private static final int COLOR_MASK = 16777215;
   private static final String COLOR_CYAN = "cyan";
   private static final String USAGE_EXAMPLE_PREFIX = "Пример: ";
   private static final Map<String, Integer> blockIds = Map.of(
      BlockEspCommand.COLOR_WHITE,
      ColorUtil.rgb(255, 255, 255),
      BlockEspCommand.COLOR_RED,
      ColorUtil.rgb(255, 0, 0),
      BlockEspCommand.COLOR_BLUE,
      ColorUtil.rgb(0, 0, 255),
      BlockEspCommand.COLOR_GREEN,
      ColorUtil.rgb(0, 255, 0),
      BlockEspCommand.COLOR_YELLOW,
      ColorUtil.rgb(255, 255, 0),
      COLOR_CYAN,
      ColorUtil.rgb(0, 255, 255),
      BlockEspCommand.COLOR_MAGENTA,
      ColorUtil.rgb(255, 0, 255),
      COLOR_BLACK,
      ColorUtil.rgb(0, 0, 0),
      BlockEspCommand.COLOR_GRAY,
      ColorUtil.rgb(128, 128, 128)
   );
   private static final String BLOCK_NOT_FOUND_HINT = "' не найден (например chest или chest_minecart)";
   private static final String COLOR_GRAY = "gray";
   private static final String INVALID_BLOCK_PREFIX = "Блок, предмет-блок или вагонетка '";
   private static final String COLOR_GREEN = "green";
   private static final String ALL_SHULKERS_ADDED = "Все шалкеры добавлены в BlockESP с цветом ";
   private static final String BLOCK_LIST_HEADER = "Список блоков для BlockESP:";
   private static final String SHULKER_LIME = "minecraft:lime_shulker_box";
   private static final String SHULKER_PINK = "minecraft:pink_shulker_box";
   private static final String LITERAL_LIST = "list";
   private static final String USAGE_AS_WELL_AS = " так и ";
   private static final String LITERAL_REMOVE = "remove";
   private static final String COLOR_YELLOW = "yellow";
   private static final String SHULKER_YELLOW = "minecraft:yellow_shulker_box";
   private static final String SHULKER_RED = "minecraft:red_shulker_box";
   private static final String COLOR_WHITE = "white";
   private static final String SHULKER_BLACK = "minecraft:black_shulker_box";
   private static final String BLOCK_REMOVED_SUFFIX = "' удалён из BlockESP!";
   private static final String SHULKER_GREEN = "minecraft:green_shulker_box";
   private static final String LIST_CLEARED = "Список BlockESP очищен!";
   private static final String COLOR_RED = "red";
   private static final String MINECART_PREFIX = "Вагонетка '";
   private static final String COLOR_USAGE = "Цвет: имя (red, blue...) или hex (ff0000)";
   private static final String BLOCK_COLOR_FORMAT = "#%06X";
   private static final int SHULKER_COLOR_MASK = 16777215;
   private static final String EXAMPLE_FULL_ID = "minecraft:chest";
   private static final String SHULKER_WHITE = "minecraft:white_shulker_box";
   private static final String ARG_REMOVE_BLOCK = "block";
   private static final String COLOR_BLUE = "blue";
   private static final String ARG_SHULKER_COLOR = "color";
   private static final long SUGGESTION_LIMIT = 50L;
   private static final String MINECRAFT_NAMESPACE = "minecraft";
   private static final String SHULKER_MAGENTA = "minecraft:magenta_shulker_box";
   private static final String COMMAND_NAME = "blockesp";
   private static final String SHULKER_LIGHT_BLUE = "minecraft:light_blue_shulker_box";
   private static final String LIST_COLOR_FORMAT = "#%06X";
   private static final String LITERAL_ADD = "add";
   private static final String MINECRAFT_NAMESPACE_ID = "minecraft";
   private static final int LIST_COLOR_MASK = 16777215;
   private static final String LITERAL_CLEAR = "clear";
   private static final String ARG_BLOCK = "block";
   private static final String COLOR_MAGENTA = "magenta";
   private static final String SHULKER_GRAY = "minecraft:gray_shulker_box";
   private static final String ARG_ADD_BLOCK = "block";
   private static final String BLOCK_ADDED_SUFFIX = "' добавлен с цветом ";
   private static final String BLOCK_NOT_FOUND_SUFFIX = "' не найден в BlockESP!";
   private static final String SHULKER_LIGHT_GRAY = "minecraft:light_gray_shulker_box";
   private static final String BLOCK_ADDED_PREFIX = "Блок '";
   private static final String[] shulkerBlockIds = new String[]{
      SHULKER_WHITE,
      SHULKER_ORANGE,
      SHULKER_MAGENTA,
      SHULKER_LIGHT_BLUE,
      SHULKER_YELLOW,
      SHULKER_LIME,
      SHULKER_PINK,
      SHULKER_GRAY,
      SHULKER_LIGHT_GRAY,
      BlockEspCommand.SHULKER_CYAN,
      BlockEspCommand.SHULKER_PURPLE,
      BlockEspCommand.SHULKER_BLUE,
      SHULKER_BROWN,
      SHULKER_GREEN,
      SHULKER_RED,
      SHULKER_BLACK
   };
   private static final String USAGE_BLOCK_FORM_PREFIX = "Блок можно указывать как ";
   private static final String SHULKER_PURPLE = "minecraft:purple_shulker_box";
   private static final String COMMAND_ALIAS = "besp";
   private static final String SHULKER_CYAN = "minecraft:cyan_shulker_box";
   private static final int DEFAULT_COLOR = ColorUtil.rgb(255, 255, 255);
   private static final String ARG_BLOCK_COLOR = "color";
   private static final String ARG_SHULKER_COLOR_NAME = "color";
   private static final String SHULKER_BLUE = "minecraft:blue_shulker_box";
   private static final String LIST_EMPTY = "Список BlockESP пуст!";
   private static final String ARG_COLOR_VALUE = "color";

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> this.showUsageError(var1x));
      var1.then(
         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)literal(LITERAL_ADD).executes(this::showUsage))
               .then(
                  ((LiteralArgumentBuilder)literal(LITERAL_SHULKERS).executes(this::showUsage))
                     .then(argument(ARG_SHULKER_COLOR, StringArgumentType.word()).suggests(this::suggestColorNames).executes(this::addAllShulkers))
               ))
            .then(
               ((RequiredArgumentBuilder)argument(ARG_BLOCK, BlockIdArgumentType.blockId()).suggests(this::suggestBlocks).executes(this::showUsage))
                  .then(argument(ARG_BLOCK_COLOR, StringArgumentType.word()).suggests(this::suggestColorNames).executes(this::addBlockWithColor))
            )
      );
      var1.then(
         literal(LITERAL_REMOVE)
            .then(argument(ARG_REMOVE_BLOCK, BlockIdArgumentType.blockId()).suggests(this::suggestRegisteredBlocks).executes(this::removeBlock))
      );
      var1.then(literal(LITERAL_CLEAR).executes(var1x -> {
         this.getBlockEspManager().clearBlocks();
         ChatUtil.sendPrefixedMessage(Component.literal(LIST_CLEARED).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
         return 1;
      }));
      var1.then(literal(LITERAL_LIST).executes(var1x -> {
         List<BlockESPManager.EspBlockEntry> var2 = this.getBlockEspManager().getBlocks();
         if (var2.isEmpty()) {
            ChatUtil.sendPrefixedMessage(Component.literal(LIST_EMPTY).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
            return 1;
         }

         ChatUtil.sendPrefixedMessage(Component.literal(BLOCK_LIST_HEADER).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));

         for (BlockESPManager.EspBlockEntry var4 : var2) {
            String var5 = var4.getBlock();
            Identifier var6 = MinecartNames.resolveMinecartId(var5);
            if (var6 != null) {
               var5 = MinecartNames.getDisplayName(var6);
            }

            int var7 = var4.getColor();
            String var8 = String.format(LIST_COLOR_FORMAT, var7 & LIST_COLOR_MASK);
            MutableComponent var9 = Component.literal(var5).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE));
            MutableComponent var10 = Component.literal(COLOR_LABEL).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
            MutableComponent var11 = Component.literal(var8).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE));
            ChatUtil.sendPrefixedMessage(Component.literal("").append(var9).append(var10).append(var11));
         }

         ChatUtil.sendPrefixedMessage(Component.literal("Всего: " + var2.size()).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
         return 1;
      }));
   }

   private BlockESPManager getBlockEspManager() {
      return DeepSeekClient.getInstance().getBlockESPManager();
   }

   private int addAllShulkers(CommandContext<SharedSuggestionProvider> var1) {
      String var2 = (String)var1.getArgument(ARG_SHULKER_COLOR_NAME, String.class);
      int var3 = this.parseColor(var2);

      for (String var7 : shulkerBlockIds) {
         this.getBlockEspManager().addBlock(var7, var3);
      }

      String var4 = String.format(SHULKER_COLOR_FORMAT, var3 & SHULKER_COLOR_MASK);
      MutableComponent var5 = Component.literal(ALL_SHULKERS_ADDED)
         .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY))
         .append(Component.literal(var4).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE)));
      ChatUtil.sendPrefixedMessage(var5);
      return 1;
   }

   private CompletableFuture<Suggestions> getBlockEspManager(Stream<String> var1, SuggestionsBuilder var2) {
      String var3 = var2.getRemaining().toLowerCase(Locale.ROOT);
      var1.filter(var1x -> var3.isEmpty() || var1x.toLowerCase(Locale.ROOT).contains(var3))
         .sorted(
            Comparator.<String>comparingInt(var1x -> var1x.toLowerCase(Locale.ROOT).startsWith(var3) ? 0 : 1)
               .thenComparing(var0 -> (String)var0, String.CASE_INSENSITIVE_ORDER)
         )
         .limit(SUGGESTION_LIMIT)
         .forEach(var2::suggest);
      return var2.buildFuture();
   }

   private CompletableFuture<Suggestions> suggestBlocks(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      Stream<String> var3 = Stream.concat(
            BuiltInRegistries.BLOCK.keySet().stream(),
            BuiltInRegistries.ITEM.keySet().stream().filter(var0 -> BuiltInRegistries.ITEM.get(var0).map(Reference::value).orElse(null) instanceof BlockItem)
         )
         .distinct()
         .flatMap(var0 -> var0.getNamespace().equals(MINECRAFT_NAMESPACE) ? Stream.of(var0.getPath(), var0.toString()) : Stream.of(var0.toString()));
      Stream<String> var4 = MinecartNames.getKnownIds().stream().flatMap(var0 -> Stream.of(var0.getPath(), var0.toString()));
      Stream<String> var5 = Stream.concat(var3, var4).distinct();
      return this.getBlockEspManager(var5, var2);
   }

   private int removeBlock(CommandContext<SharedSuggestionProvider> var1) {
      String var2 = (String)var1.getArgument(ARG_BLOCK_QUERY, String.class);
      boolean var3 = this.getBlockEspManager().removeBlock(var2);
      if (var3) {
         MutableComponent var4 = Component.literal(BLOCK_REMOVED_PREFIX)
            .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY))
            .append(Component.literal(var2).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE)))
            .append(Component.literal(BLOCK_REMOVED_SUFFIX).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
         ChatUtil.sendPrefixedMessage(var4);
      } else {
         MutableComponent var4 = Component.literal(BLOCK_NOT_FOUND_PREFIX)
            .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY))
            .append(Component.literal(var2).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE)))
            .append(Component.literal(BLOCK_NOT_FOUND_SUFFIX).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
         ChatUtil.sendPrefixedMessage(var4);
      }

      return 1;
   }

   private int showUsage(CommandContext<SharedSuggestionProvider> var1) {
      String var2 = DeepSeekClient.getInstance().getCommandManager().getPrefix();
      ChatUtil.sendPrefixedMessage(
         Component.literal(USAGE_PREFIX)
            .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY))
            .append(Component.literal(var2 + "blockesp add <блок> <цвет>").setStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW)))
      );
      ChatUtil.sendPrefixedMessage(
         Component.literal(USAGE_BLOCK_FORM_PREFIX)
            .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY))
            .append(Component.literal(EXAMPLE_SHORT_ID).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE)))
            .append(Component.literal(USAGE_AS_WELL_AS).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)))
            .append(Component.literal(EXAMPLE_FULL_ID).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE)))
      );
      ChatUtil.sendPrefixedMessage(Component.literal(COLOR_USAGE).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
      ChatUtil.sendPrefixedMessage(
         Component.literal(USAGE_EXAMPLE_PREFIX)
            .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY))
            .append(Component.literal(var2 + "blockesp add diamond_ore cyan").setStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW)))
      );
      return 1;
   }

   private int addBlockWithColor(CommandContext<SharedSuggestionProvider> var1) {
      String var2 = (String)var1.getArgument(ARG_ADD_BLOCK, String.class);
      String var3 = (String)var1.getArgument(ARG_COLOR_VALUE, String.class);
      Identifier var4 = IdentifierHelper.resolveBlockId(var2);
      Identifier var5 = var4 == null ? MinecartNames.resolveMinecartId(var2) : null;
      if (var4 == null && var5 == null) {
         MutableComponent var6 = Component.literal(INVALID_BLOCK_PREFIX)
            .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY))
            .append(Component.literal(var2).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE)))
            .append(Component.literal(BLOCK_NOT_FOUND_HINT).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
         ChatUtil.sendPrefixedMessage(var6);
         return 1;
      } else {
         Identifier var6_2 = var4 != null ? var4 : var5;
         int var7 = this.parseColor(var3);
         this.getBlockEspManager().addBlock(var6_2.toString(), var7);
         String var8 = String.format(BLOCK_COLOR_FORMAT, var7 & COLOR_MASK);
         String var9 = var5 != null ? MINECART_PREFIX : BLOCK_ADDED_PREFIX;
         String var10 = var5 != null ? MINECART_ADDED_SUFFIX : BLOCK_ADDED_SUFFIX;
         String var11 = var5 != null ? MinecartNames.getDisplayName(var5) : var6_2.toString();
         MutableComponent var12 = Component.literal(var9)
            .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY))
            .append(Component.literal(var11).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE)))
            .append(Component.literal(var10).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)))
            .append(Component.literal(var8).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE)));
         ChatUtil.sendPrefixedMessage(var12);
         return 1;
      }
   }

   private CompletableFuture<Suggestions> suggestRegisteredBlocks(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      Stream<String> var3 = this.getBlockEspManager().getBlocks().stream().map(BlockESPManager.EspBlockEntry::getBlock).flatMap(var0 -> {
         Identifier var1x = Identifier.tryParse(var0);
         return var1x != null && var1x.getNamespace().equals(MINECRAFT_NAMESPACE_ID) ? Stream.of(var1x.getPath(), var1x.toString()) : Stream.of((String)var0);
      }).distinct();
      return this.getBlockEspManager(var3, var2);
   }

   public BlockEspCommand() {
      super(COMMAND_NAME, COMMAND_ALIAS);
   }

   private int parseColor(String var1) {
      if (var1 == null) {
         return DEFAULT_COLOR;
      }

      String var2 = var1.trim();
      if (var2.isEmpty()) {
         return DEFAULT_COLOR;
      }

      try {
         return ColorUtil.parseHex(var2);
      } catch (Exception var4) {
         Integer var3 = blockIds.get(var2.toLowerCase());
         return var3 != null ? var3 : DEFAULT_COLOR;
      }
   }

   private CompletableFuture<Suggestions> suggestColorNames(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      return SharedSuggestionProvider.suggest(blockIds.keySet(), var2);
   }
}
