package sg.ec;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class TpCommand extends Command implements MinecraftAccess {
   private static final String NICK = "nick";
   private static final String TP_COMMAND_USAGE = ".tp <ник>";
   private static final String PLAYER_OR_WORLD_NOT_LOADED = "Игрок или мир не загружены!";

   public TpCommand() {
      super("tp");
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var0 -> {
         MutableComponent var1x = Component.literal(TP_COMMAND_USAGE).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
         ChatUtil.sendPrefixedMessage(var1x);
         return 1;
      });
      var1.then(argument(NICK, StringArgumentType.word()).suggests(this::suggestPlayers).executes(var0 -> {
         if (mc.player != null && mc.level != null) {
            String var1x = StringArgumentType.getString(var0, NICK);
            TeleportCommand.teleportToPlayer(var1x);
            return 1;
         } else {
            ChatUtil.sendPrefixedMessage(Component.literal(PLAYER_OR_WORLD_NOT_LOADED).setStyle(Style.EMPTY.withColor(ChatFormatting.RED)));
            return 1;
         }
      }));
   }

   private CompletableFuture<Suggestions> suggestPlayers(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      if (mc.getConnection() == null) {
         return var2.buildFuture();
      }

      List<String> var3 = mc.getConnection().getOnlinePlayers().stream().map(var0 -> var0.getProfile().name()).collect(Collectors.toList());
      return SharedSuggestionProvider.suggest(var3, var2);
   }
}
