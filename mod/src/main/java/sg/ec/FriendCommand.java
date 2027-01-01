package sg.ec;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.ShowText;

public class FriendCommand extends Command implements ArgumentType<String> {
   private static final String FRIENDS_LIST_EMPTY = "Список Друзей пуст!";
   private static final String FRIENDS_LIST_CLEARED = "Список Друзей очищен!";
   private static final String DD_MM_YYYY_HH_MM = "dd.MM.yyyy HH:mm";
   private static final String PLAYER = "player";
   private static final String FRIEND_ALREADY_EXISTS = "Друг с именем '%s' уже существует!";
   private static final String CLEAR = "clear";
   private static final String ADDED = "%s Добавлен: %s";
   private static final String FRIEND_ADDED = "Друг с именем '%s' добавлен!";
   private static final String REMOVE = "remove";
   private static final String LIST = "list";
   private static final String FRIEND = "friend";
   private static final String FRIENDS_LIST = "Список Друзей:";
   private static final String DELETE = "[Удалить]";
   private static final String FRIEND_REMOVED = "Друг с именем '%s' удален!";

   public FriendCommand() {
      super("fr", FRIEND);
   }

   private static FriendManager getManager() {
      return DeepSeekClient.getInstance().getFriendManager();
   }

   public String parse(StringReader var1) throws CommandSyntaxException {
      String var2 = var1.readString();
      if (REMOVE.equals(var1.getString().split(" ")[1]) && !getManager().isFriend(var2)) {
         throw new DynamicCommandExceptionType(var0 -> Component.literal("Друга с именем " + var0 + " не существует")).create(var2);
      } else {
         return var2;
      }
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> this.showUsageError(var1x));
      var1.then(literal("add").then(argument(PLAYER, new FriendCommand()).executes(var0 -> {
         String var1x = (String)var0.getArgument(PLAYER, String.class);
         if (getManager().isFriend(var1x)) {
            ChatUtil.sendPrefixedMessage(FRIEND_ALREADY_EXISTS, var1x);
            return 1;
         } else {
            getManager().addFriend(var1x);
            ChatUtil.sendPrefixedMessage(FRIEND_ADDED, var1x);
            return 1;
         }
      })));
      var1.then(literal(REMOVE).then(argument(FRIEND, new FriendCommand()).executes(var1x -> {
         String var2 = (String)var1x.getArgument(FRIEND, String.class);
         if (!getManager().isFriend(var2)) {
            return this.showUsageError(var1x);
         }

         getManager().removeFriend(var2);
         ChatUtil.sendPrefixedMessage(FRIEND_REMOVED, var2);
         return 1;
      })));
      var1.then(
         literal(LIST)
            .executes(
               var1x -> {
                  List<FriendManager.FriendEntry> var2 = new ArrayList<>(getManager().getFriends());
                  if (var2.isEmpty()) {
                     ChatUtil.sendPrefixedMessage(FRIENDS_LIST_EMPTY);
                     return 1;
                  }

                  ChatUtil.sendPrefixedMessage(FRIENDS_LIST);
                  DateTimeFormatter var3 = DateTimeFormatter.ofPattern(DD_MM_YYYY_HH_MM);
                  String var4 = DeepSeekClient.getInstance().getCommandManager().getPrefix();

                  for (FriendManager.FriendEntry var6 : var2) {
                     String var7 = var6.getName();
                     MutableComponent var8 = Component.literal(String.format(ADDED, var7, var6.getAddedAt().format(var3)));
                     MutableComponent var9 = Component.literal(DELETE)
                        .setStyle(
                           Style.EMPTY
                              .withColor(16733525)
                              .withClickEvent(new CommandClickEvent(var4 + this.getName() + " remove " + var7))
                              .withHoverEvent(new ShowText(Component.literal("Клик для удаления " + var7)))
                        );
                     ChatUtil.sendPrefixedMessage(Component.literal("").append(var8).append(Component.literal(" ")).append(var9));
                  }

                  ChatUtil.sendPrefixedMessage(Component.literal("Всего: " + var2.size()));
                  return 1;
               }
            )
      );
      var1.then(literal(CLEAR).executes(var0 -> {
         getManager().clearFriends();
         ChatUtil.sendPrefixedMessage(FRIENDS_LIST_CLEARED);
         return 1;
      }));
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) {
      String[] var3 = var1.getInput().split(" ");
      boolean var4 = var3.length > 1 && REMOVE.equalsIgnoreCase(var3[1]);
      List<String> var5;
      if (var4) {
         var5 = getManager().getFriends().stream().map(FriendManager.FriendEntry::getName).collect(Collectors.toList());
      } else if (Minecraft.getInstance().getConnection() != null) {
         var5 = Minecraft.getInstance().getConnection().getOnlinePlayers().stream().map(var0 -> var0.getProfile().name()).collect(Collectors.toList());
      } else {
         var5 = List.of();
      }

      return SharedSuggestionProvider.suggest(var5, var2);
   }
}
