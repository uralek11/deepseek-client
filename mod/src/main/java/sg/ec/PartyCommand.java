package sg.ec;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.world.phys.Vec3;

public class PartyCommand extends Command implements MinecraftAccess {
   private static final String ACCEPT = "accept";
   private static final String ONLINE = "online";
   private static final String PLAYER = "player";
   private static final String INVITE = "invite";
   private static final String PARTY_SEX_USAGE = "[Party] .party sex <ник> | sex accept <ник> | sex decline <ник> | sex stop";
   private static final String INVITES = "invites";
   private static final String PARTY_MODULE_DISABLED = "[Party] Команда недоступна: включите модуль Party в категории Игрок";
   private static final String LABEL = "label";
   private static final String DECLINE = "decline";
   private static final String MARKER = "Метка";
   private static final String NO_ACTIVE_INVITES = "[Party] Активных приглашений нет";
   private static final String PARTY_MARK_USAGE = "[Party] .party mark [название] | unmark <id>";
   private static final String INITIATOR_MUST_BE_NEARBY = "[Party] Инициатор должен находиться в загруженном мире рядом с вами";
   private static final String MARK_NAME_TOO_LONG = "[Party] Название метки длиннее 32 символов";
   private static final String MARKS_HEADER = "[Party] Метки:";
   private static final String LEAVE = "leave";
   private static final String CREATE = "create";
   private static final String REQUEST_NOT_SENT = "[Party] Запрос не отправлен: соединение было потеряно";
   private static final String NO_CONNECTED_PLAYERS = "[Party] Нет подключённых игроков";
   private static final String PENDING_INVITES = "[Party] Ожидающие приглашения:";
   private static final String PLAYER_MUST_BE_NEARBY = "[Party] Игрок должен находиться в загруженном мире рядом с вами";
   private static final String DISBAND = "disband";
   private static final String UNMARK = "unmark";
   private static final String PARTY_PARTY_LIST_MARKERS_INVITES_ONLINE_LEAVE_DI = "[Party] .party list | markers | invites | online | leave | disband";
   private static final String KICK = "kick";
   private static final String NO_MARKS = "[Party] Меток нет";
   private static final String MARK_NOT_SENT_CONNECTION_LOST = "[Party] Метка не отправлена: соединение было потеряно";
   private static final String BULLET_PREFIX = "• ";
   private static final String ANARCHY = "anarchy";
   private static final String LIST = "list";
   private static final String PARTY_KICK_USAGE = "[Party] .party kick <ник>";
   private static final String PARTY_SEX_USAGE_HINT = "[Party] Использование: .party sex <ник>";
   private static final String SYMBOL_STAR = "★ ";
   private static final String MARKERS = "markers";
   private static final String MARK = "mark";
   private static final String PARTY_INVITE_USAGE = "[Party] .party invite <ник> | accept [ник] | decline [ник]";
   private static final String STOP = "stop";
   private static final String ACCEPT_NOT_SENT_CONNECTION_LOST = "[Party] Согласие не отправлено: соединение было потеряно";
   private static final String COORDS_HIDDEN = "координаты скрыты";
   private static final String GRIEF = "grief";
   private static final String REPLY_NOT_SENT_CONNECTION_LOST = "[Party] Ответ не отправлен: соединение было потеряно";
   private static final String NOT_IN_PARTY = "[Party] Вы пока не состоите в пати";
   private static final String PARTY_PARTY_CREATE = "[Party] .party create";
   private static final String PARTY = "party";
   private static final String MARK_NOT_SET_PLAYER_NOT_IN_WORLD = "[Party] Метка не поставлена: игрок не находится в мире";

   private CompletableFuture<Suggestions> suggestMarkIds(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      return SharedSuggestionProvider.suggest(this.getPartyManager().getMarkers().stream().map(PartyManager.PartyMarker::id).toList(), var2);
   }

   private void showPartyList() {
      if (!this.getPartyManager().isInParty()) {
         ChatUtil.sendPrefixedMessage(NOT_IN_PARTY);
      } else {
         ChatUtil.sendPrefixedMessage("[Party] Участники (владелец: " + this.getPartyManager().getMembersHeader() + "):");

         for (PartyManager.PartyMember var2 : this.getPartyManager().getMembers()) {
            String var3 = var2.server().isBlank() ? "" : var2.server() + " · ";
            String var4 = suggestInviteCandidates(var2.mode(), var2.modeNumber());
            String var5 = var2.sharing()
               ? var3 + var4 + var2.world() + " " + Math.round(var2.x()) + " " + Math.round(var2.y()) + " " + Math.round(var2.z())
               : COORDS_HIDDEN;
            ChatUtil.sendPrefixedMessage("[Party] " + (var2.owner() ? SYMBOL_STAR : BULLET_PREFIX) + var2.name() + " — " + var5);
         }
      }
   }

   private PartyManager getPartyManager() {
      return DeepSeekClient.getInstance().getPartyManager();
   }

   private void showPendingInvites() {
      List<PartyManager.PartyInvite> var1 = this.getPartyManager().getPendingInvites();
      if (var1.isEmpty()) {
         ChatUtil.sendPrefixedMessage(NO_ACTIVE_INVITES);
      } else {
         long var2 = System.currentTimeMillis();
         ChatUtil.sendPrefixedMessage(PENDING_INVITES);

         for (PartyManager.PartyInvite var5 : var1) {
            long var6 = Math.max(0L, (var5.expiresAt() - var2 + 999L) / 1000L);
            ChatUtil.sendPrefixedMessage("[Party] " + var5.player() + " — осталось " + var6 + "с");
         }
      }
   }

   private Party getPartyModule() {
      return DeepSeekClient.getInstance().getModuleManager().getModuleByName(Party.class);
   }

   private int executeMark(String var1) {
      if (!this.ensurePartyReady()) {
         return 1;
      }

      if (mc.player != null && mc.level != null) {
         String var2 = String.join(" ", var1.trim().split("\\s+"));
         if (var2.isEmpty()) {
            var2 = MARKER;
         }

         if (var2.length() > 32) {
            ChatUtil.sendPrefixedMessage(MARK_NAME_TOO_LONG);
            return 1;
         }

         Vec3 var3 = mc.player.position();
         if (!this.getPartyManager().computePoseOffset(var2, this.getPartyManager().getCurrentWorld(), var3.x, var3.y, var3.z)) {
            ChatUtil.sendPrefixedMessage(MARK_NOT_SENT_CONNECTION_LOST);
         }

         return 1;
      } else {
         ChatUtil.sendPrefixedMessage(MARK_NOT_SET_PLAYER_NOT_IN_WORLD);
         return 1;
      }
   }

   private CompletableFuture<Suggestions> suggestInviteCandidates(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      List<String> var3 = this.getPartyManager().getOnlinePlayers().stream().filter(var1x -> !this.getPartyManager().isSelf(var1x)).toList();
      return SharedSuggestionProvider.suggest(var3, var2);
   }

   private int suggestInviteCandidates(boolean var1) {
      if (!this.ensurePartyReady()) {
         return 1;
      }

      List<PartyManager.PartyInvite> var2 = this.getPartyManager().getPendingInvites();
      if (var2.isEmpty()) {
         ChatUtil.sendPrefixedMessage(NO_ACTIVE_INVITES);
         return 1;
      }

      if (var2.size() > 1) {
         ChatUtil.sendPrefixedMessage("[Party] Укажите ник: .party " + (var1 ? ACCEPT : DECLINE) + " <ник>");
         this.showPendingInvites();
         return 1;
      }

      PartyManager.PartyInvite var3 = var2.getFirst();
      boolean var4 = var1 ? this.getPartyManager().acceptInvite(var3.player()) : this.getPartyManager().declineInvite(var3.player());
      if (!var4) {
         ChatUtil.sendPrefixedMessage(REPLY_NOT_SENT_CONNECTION_LOST);
      }

      return 1;
   }

   private static String suggestInviteCandidates(String var0, int var1) {
      if (var1 <= 0) {
         return "";
      }

      return switch (var0) {
         case ANARCHY -> "Анархия-" + var1 + " · ";
         case GRIEF -> "Гриф-" + var1 + " · ";
         default -> "";
      };
   }

   private boolean ensurePartyReady() {
      Party var1 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(Party.class);
      if (var1 != null && var1.isEnabled()) {
         PartyManager var2 = this.getPartyManager();
         if (!var2.isAvailable()) {
            ChatUtil.sendPrefixedMessage("[Party] Команда недоступна: " + var2.getUnavailableReason());
            return false;
         } else {
            return true;
         }
      } else {
         ChatUtil.sendPrefixedMessage(PARTY_MODULE_DISABLED);
         return false;
      }
   }

   public PartyCommand() {
      super(PARTY);
   }

   private int suggestInviteCandidates(PartyCommand.PartyAction var1) {
      if (!this.ensurePartyReady()) {
         return 1;
      }

      if (!var1.trySendRequest()) {
         ChatUtil.sendPrefixedMessage(REQUEST_NOT_SENT);
      }

      return 1;
   }

   private int suggestInviteCandidates(String var1) {
      if (!this.ensurePartyReady()) {
         return 1;
      }

      if (!this.getPartyManager().isPlayerNearby(var1)) {
         ChatUtil.sendPrefixedMessage(PLAYER_MUST_BE_NEARBY);
         return 1;
      }

      if (!this.getPartyManager().sendSexRequest(var1, this.getPartyModule().getPoseKey())) {
         ChatUtil.sendPrefixedMessage(REQUEST_NOT_SENT);
      }

      return 1;
   }

   private int acceptSexInvite(String var1) {
      if (!this.ensurePartyReady()) {
         return 1;
      }

      if (!this.getPartyManager().isPlayerNearby(var1)) {
         ChatUtil.sendPrefixedMessage(INITIATOR_MUST_BE_NEARBY);
         return 1;
      }

      if (!this.getPartyManager().acceptSexRequest(var1)) {
         ChatUtil.sendPrefixedMessage(ACCEPT_NOT_SENT_CONNECTION_LOST);
      }

      return 1;
   }

   private CompletableFuture<Suggestions> executeMark(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      return SharedSuggestionProvider.suggest(this.getPartyManager().getPendingInvites().stream().map(PartyManager.PartyInvite::player).toList(), var2);
   }

   private void showMarkers() {
      List<PartyManager.PartyMarker> var1 = this.getPartyManager().getMarkers();
      if (var1.isEmpty()) {
         ChatUtil.sendPrefixedMessage(NO_MARKS);
      } else {
         ChatUtil.sendPrefixedMessage(MARKS_HEADER);

         for (PartyManager.PartyMarker var3 : var1) {
            ChatUtil.sendPrefixedMessage(
               "[Party] ["
                  + var3.id()
                  + "] "
                  + var3.label()
                  + " · "
                  + var3.owner()
                  + " · "
                  + var3.world()
                  + " "
                  + Math.round(var3.x())
                  + " "
                  + Math.round(var3.y())
                  + " "
                  + Math.round(var3.z())
            );
         }
      }
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> {
         if (this.ensurePartyReady()) {
            this.showUsage();
         }

         return 1;
      });
      var1.then(literal(CREATE).executes(var1x -> this.suggestInviteCandidates(this.getPartyManager()::createParty)));
      var1.then(
         literal(INVITE)
            .then(
               argument(PLAYER, StringArgumentType.word())
                  .suggests(this::suggestInviteCandidates)
                  .executes(var1x -> this.suggestInviteCandidates(() -> this.getPartyManager().sendPartyInvite(StringArgumentType.getString(var1x, PLAYER))))
            )
      );
      var1.then(
         ((LiteralArgumentBuilder)literal(ACCEPT).executes(var1x -> this.suggestInviteCandidates(true)))
            .then(
               argument(PLAYER, StringArgumentType.word())
                  .suggests(this::executeMark)
                  .executes(var1x -> this.suggestInviteCandidates(() -> this.getPartyManager().acceptInvite(StringArgumentType.getString(var1x, PLAYER))))
            )
      );
      var1.then(
         ((LiteralArgumentBuilder)literal(DECLINE).executes(var1x -> this.suggestInviteCandidates(false)))
            .then(
               argument(PLAYER, StringArgumentType.word())
                  .suggests(this::executeMark)
                  .executes(var1x -> this.suggestInviteCandidates(() -> this.getPartyManager().declineInvite(StringArgumentType.getString(var1x, PLAYER))))
            )
      );
      var1.then(
         literal(KICK)
            .then(
               argument(PLAYER, StringArgumentType.word())
                  .suggests(this::acceptSexInvite)
                  .executes(var1x -> this.suggestInviteCandidates(() -> this.getPartyManager().kickMember(StringArgumentType.getString(var1x, PLAYER))))
            )
      );
      var1.then(literal(LEAVE).executes(var1x -> this.suggestInviteCandidates(this.getPartyManager()::leaveParty)));
      var1.then(literal(DISBAND).executes(var1x -> this.suggestInviteCandidates(this.getPartyManager()::disbandParty)));
      var1.then(
         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)literal("sex")
                        .executes(var1x -> this.showSexUsage()))
                     .then(
                        argument(PLAYER, StringArgumentType.word())
                           .suggests(this::acceptSexInvite)
                           .executes(var1x -> this.suggestInviteCandidates(StringArgumentType.getString(var1x, PLAYER)))
                     ))
                  .then(
                     literal(ACCEPT)
                        .then(
                           argument(PLAYER, StringArgumentType.word())
                              .suggests(this::acceptSexInvite)
                              .executes(var1x -> this.acceptSexInvite(StringArgumentType.getString(var1x, PLAYER)))
                        )
                  ))
               .then(
                  literal(DECLINE)
                     .then(
                        argument(PLAYER, StringArgumentType.word())
                           .suggests(this::acceptSexInvite)
                           .executes(
                              var1x -> this.suggestInviteCandidates(
                                 () -> this.getPartyManager().declineSexRequest(StringArgumentType.getString(var1x, PLAYER))
                              )
                           )
                     )
               ))
            .then(literal(STOP).executes(var1x -> this.suggestInviteCandidates(this.getPartyManager()::stopSex)))
      );
      var1.then(
         ((LiteralArgumentBuilder)literal(MARK).executes(var1x -> this.executeMark(MARKER)))
            .then(argument(LABEL, StringArgumentType.greedyString()).executes(var1x -> this.executeMark(StringArgumentType.getString(var1x, LABEL))))
      );
      var1.then(
         literal(UNMARK)
            .then(
               argument("id", StringArgumentType.word())
                  .suggests(this::suggestMarkIds)
                  .executes(var1x -> this.suggestInviteCandidates(() -> this.getPartyManager().getPartyId(StringArgumentType.getString(var1x, "id"))))
            )
      );
      var1.then(literal(LIST).executes(var1x -> {
         if (!this.ensurePartyReady()) {
            return 1;
         }

         this.showPartyList();
         return 1;
      }));
      var1.then(literal(MARKERS).executes(var1x -> {
         if (!this.ensurePartyReady()) {
            return 1;
         }

         this.showMarkers();
         return 1;
      }));
      var1.then(literal(ONLINE).executes(var1x -> {
         if (!this.ensurePartyReady()) {
            return 1;
         }

         List<String> var2 = this.getPartyManager().getOnlinePlayers();
         ChatUtil.sendPrefixedMessage(var2.isEmpty() ? NO_CONNECTED_PLAYERS : "[Party] Сейчас подключены: " + String.join(", ", var2));
         return 1;
      }));
      var1.then(literal(INVITES).executes(var1x -> {
         if (!this.ensurePartyReady()) {
            return 1;
         }

         this.showPendingInvites();
         return 1;
      }));
   }

   private void showUsage() {
      ChatUtil.sendPrefixedMessage(PARTY_PARTY_CREATE);
      ChatUtil.sendPrefixedMessage(PARTY_INVITE_USAGE);
      ChatUtil.sendPrefixedMessage(PARTY_KICK_USAGE);
      ChatUtil.sendPrefixedMessage(PARTY_MARK_USAGE);
      ChatUtil.sendPrefixedMessage(PARTY_SEX_USAGE);
      ChatUtil.sendPrefixedMessage(PARTY_PARTY_LIST_MARKERS_INVITES_ONLINE_LEAVE_DI);
   }

   private CompletableFuture<Suggestions> acceptSexInvite(CommandContext<SharedSuggestionProvider> var1, SuggestionsBuilder var2) {
      List<String> var3 = this.getPartyManager()
         .getMembers()
         .stream()
         .filter(var1x -> !this.getPartyManager().computePoseOffset(var1x))
         .map(PartyManager.PartyMember::name)
         .toList();
      return SharedSuggestionProvider.suggest(var3, var2);
   }

   private int showSexUsage() {
      if (!this.ensurePartyReady()) {
         return 1;
      }

      ChatUtil.sendPrefixedMessage(PARTY_SEX_USAGE_HINT);
      return 1;
   }

   @FunctionalInterface
   private interface PartyAction {
      boolean trySendRequest();
   }
}
