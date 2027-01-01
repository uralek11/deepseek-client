package sg.ec;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.ShowText;

public class StaffCommand extends Command implements ArgumentType<String> {
   private static final String STAFF = "staff";
   private static final String STAFF_LIST = "Список Персонала:";
   private static final String STAFF_ADDED = "Персонал с именем '%s' добавлен!";
   private static final String PLAYER = "player";
   private static final String DELETE = "[Удалить]";
   private static final String CLEAR = "clear";
   private static final String REMOVE = "remove";
   private static final String STAFF_REMOVED = "Персонал с именем '%s' удален!";
   private static final String LIST = "list";
   private static final String CLICK_TO_DELETE_STAFF = "Клик для удаления персонала";
   private static final String STAFF_LIST_CLEARED = "Список Персонала очищен!";
   private static final String STAFF_LIST_EMPTY = "Список Персонала пуст!";
   private static final String STAFF_ALREADY_ADDED = "Персонал с именем '%s' уже добавлен!";

   public String parse(StringReader var1) throws CommandSyntaxException {
      return var1.readString();
   }

   public StaffCommand() {
      super(STAFF);
   }

   private static StaffManager getManager() {
      return DeepSeekClient.getInstance().getStaffManager();
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) {
      String[] var3 = var1.getInput().split(" ");
      boolean var4 = var3.length > 1 && REMOVE.equalsIgnoreCase(var3[1]);
      List<String> var5;
      if (var4) {
         var5 = getManager().getAll().stream().map(StaffManager.StaffMember::getNickname).collect(Collectors.toList());
      } else if (Minecraft.getInstance().getConnection() != null) {
         var5 = Minecraft.getInstance().getConnection().getOnlinePlayers().stream().map(var0 -> var0.getProfile().name()).collect(Collectors.toList());
      } else {
         var5 = List.of();
      }

      return SharedSuggestionProvider.suggest(var5, var2);
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> this.showUsageError(var1x));
      var1.then(literal("add").then(argument(PLAYER, new StaffCommand()).executes(var0 -> {
         String var1x = (String)var0.getArgument(PLAYER, String.class);
         if (getManager().contains(var1x)) {
            ChatUtil.sendPrefixedMessage(STAFF_ALREADY_ADDED, var1x);
            return 1;
         } else {
            getManager().add(var1x);
            ChatUtil.sendPrefixedMessage(STAFF_ADDED, var1x);
            return 1;
         }
      })));
      var1.then(literal(REMOVE).then(argument(PLAYER, new StaffCommand()).executes(var1x -> {
         String var2 = (String)var1x.getArgument(PLAYER, String.class);
         if (!getManager().contains(var2)) {
            return this.showUsageError(var1x);
         }

         getManager().getAll(var2);
         ChatUtil.sendPrefixedMessage(STAFF_REMOVED, var2);
         return 1;
      })));
      var1.then(
         literal(LIST)
            .executes(
               var1x -> {
                  List<String> var2 = getManager().getAll().stream().map(StaffManager.StaffMember::getNickname).toList();
                  if (var2 != null && !var2.isEmpty()) {
                     ChatUtil.sendPrefixedMessage(STAFF_LIST);
                     String var3 = DeepSeekClient.getInstance().getCommandManager().getPrefix();

                     for (String var5 : var2) {
                        Component var6 = Component.literal(var5);
                        Component var7 = Component.literal(DELETE)
                           .setStyle(
                              Style.EMPTY
                                 .withColor(16733525)
                                 .withClickEvent(new CommandClickEvent(var3 + this.getName() + " remove " + var5))
                                 .withHoverEvent(new ShowText(Component.literal(CLICK_TO_DELETE_STAFF)))
                           );
                        ChatUtil.sendPrefixedMessage(Component.literal("").append(var6).append(Component.literal(" ")).append(var7));
                     }

                     ChatUtil.sendPrefixedMessage(Component.literal("Всего: " + var2.size()));
                     return 1;
                  } else {
                     ChatUtil.sendPrefixedMessage(STAFF_LIST_EMPTY);
                     return 1;
                  }
               }
            )
      );
      var1.then(literal(CLEAR).executes(var0 -> {
         if (getManager().getAll().isEmpty()) {
            ChatUtil.sendPrefixedMessage(STAFF_LIST_EMPTY);
            return 1;
         } else {
            getManager().clearAll();
            ChatUtil.sendPrefixedMessage(STAFF_LIST_CLEARED);
            return 1;
         }
      }));
   }
}
