package sg.ec;

import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class BoardSpoofer extends Module {
   private static final String SQUID = "Сквид";
   private static final String FT_ST = "FT/ST";
   private static final String SCOREBOARD_VALUES_SPOOF = "Подменяет значения в scoreboard ReallyWorld и FunTime";
   private static final String REALLYWORLD = "ReallyWorld";
   private final ModeSetting rank;
   private static final String BARON = "Барон";
   private final ModeSetting selectPrivilege;
   private static final String ML_ADMIN = "ML.ADMIN";
   private static final String MODER = "MODER+";
   private static final String BUNNY = "BUNNY";
   private static final String GUARDIAN = "Страж";
   private static final String MEDIA = "MEDIA";
   private static final String GLYPH_B = " ꐃ";
   private static final String DUKE = "Герцог";
   private static final String RILLIKS_LABEL = " ꐁ Рилликов: ";
   private static final String DO_NOT_CHANGE = "Не менять";
   private static final String PLAYER = "Игрок";
   private static final String COIN_COUNT = "Число монет";
   private static final String GRIEFING = "Гриф";
   private static final String LEADER = "Глава";
   private static final String RANK = "Ранг";
   private static final String ELITE = "Элита";
   private static final String RANK_LABEL = " ꐁ Ранг: ";
   private static final String TOKENS_COUNT = "Токенов: ";
   private static final String COINS_LABEL = "Монет: ";
   private static final String PRINCE_TITLE = "Князь";
   private static final String IMPERATOR = "IMPERATOR";
   private static final String CLAN_LABEL = " ꐁ Клан: ";
   private final TextSetting coinCount;
   private static final String HERO = "Герой";
   private static final String OVERLORD = "OVERLORD";
   private static final String DRACULA = "DRACULA";
   private static final String RILLIKS = "Риллики";
   private static final String HERO_EN = "HERO";
   private final TextSetting daisies;
   private static final String NICKNAME_LABEL = "Ник:";
   private static final String GRIEF = "ГРИФ #";
   private static final String BOARD_SPOOFER = "Board Spoofer";
   private static final String TOKEN_COUNT = "Число токенов";
   private static final String TITAN = "Титан";
   private static final String RABBIT = "RABBIT";
   private static final String DAISIES_LABEL = "Ромашки:";
   private static final String BALANCE = "Баланс";
   private final TextSetting tokenCount;
   private static final String MAGISTER = "MAGISTER";
   private static final String ML_MODER = "ML.MODER";
   private final ModeSetting mode;
   private static final String ADMIN = "ADMIN";
   private final TextSetting rilliks;
   private static final String BULL = "BULL";
   private static final String VIPER = "Аспид";
   private static final String GL_MODER = "GL.MODER";
   private static final String PLAYER_EN = "PLAYER";
   private static final String RILLIKS_DETECT = "Рилликов:";
   private static final String GLYPH_C = " ꐄ";
   private final TextSetting nickname;
   private static final String COBRA = "COBRA";
   private static final String D_HELPER = "D.HELPER";
   private static final String NICKNAME_DETECT = " ꐁ Ник: ";
   private static final String CLAN = "Клан";
   private static final String TITAN_EN = "TITAN";
   private static final String BALANCE_LABEL = " ꐁ Баланс: ";
   private final TextSetting textSetting;
   private static final String CLAN_PREFIX = "Клан:";
   private static final String HELPER = "HELPER";
   private static final String AVENGER = "AVENGER";
   private final TextSetting griefing;
   private static final String SELECT_PRIVILEGE = "Выберите привилегию";
   private static final String MODER_BASE = "MODER";
   private static final String DAISIES = "Ромашки";
   private static final String ST_MODER = "ST.MODER";
   private static final String HYDRA = "HYDRA";
   private static final String PRINCE = "Принц";
   private final TextSetting balance;
   private static final String RANK_PREFIX = "Ранг: ";
   private static final String BALANCE_TEXT = "Баланс:";
   private static final String CHAMOMILES_LABEL = " ꐀ Ромашки: ";
   private static final String GLYPH_A = " ꐂ";
   private static final String DRAGON = "DRAGON";
   private static final String MODE = "Режим";
   private static final String NICKNAME = "Ник";
   private static final String TIGER = "TIGER";

   private void setLine(ScoreboardRenderEvent var1, ScoreboardRenderEvent.ScoreboardLine var2, String var3, Component var4) {
      if (var1 != null) {
         var1.replaceTitleText(var3, var4);
      } else {
         var2.replaceText(var3, var4);
      }
   }

   private void spoofReallyWorld(ScoreboardRenderEvent var1) {
      String var2 = var1.getTitleText();
      if (var2.contains(GRIEF)) {
         if (!this.griefing.get().isEmpty()) {
            var1.replaceTitleText("#", this.griefing.get());
         }

         for (ScoreboardRenderEvent.ScoreboardLine var4 : var1.getLines()) {
            String var5 = var4.getNameText();
            if (var5.contains(NICKNAME_LABEL) && !this.nickname.get().isEmpty()) {
               var4.replaceText(NICKNAME_DETECT, this.nickname.get());
            } else if (var5.contains(CLAN_PREFIX) && !this.textSetting.get().isEmpty()) {
               var4.replaceText(CLAN_LABEL, this.textSetting.get());
            } else if (var5.contains(RANK_PREFIX) && !this.rank.isMode(DO_NOT_CHANGE)) {
               String var6 = RankGlyphLookup.getRankSymbol(this.rank.get());
               if (var6 != null) {
                  var4.replaceText(RANK_LABEL, var6 + " ");
               }
            } else if (var5.contains(BALANCE_TEXT) && !this.balance.get().isEmpty()) {
               var4.replaceText(BALANCE_LABEL, this.balance.get(), GLYPH_A);
            } else if (var5.contains(RILLIKS_DETECT) && !this.rilliks.get().isEmpty()) {
               var4.replaceText(RILLIKS_LABEL, this.rilliks.get(), GLYPH_B);
            } else if (var5.contains(DAISIES_LABEL) && !this.daisies.get().isEmpty()) {
               var4.replaceText(CHAMOMILES_LABEL, this.daisies.get(), GLYPH_C);
            }

            var4.setText(Component.empty());
         }
      }
   }

   public BoardSpoofer() {
      super(BOARD_SPOOFER, SCOREBOARD_VALUES_SPOOF, Category.Visuals);
      this.mode = new ModeSetting(MODE, REALLYWORLD, REALLYWORLD, FT_ST);
      this.nickname = new TextSetting(NICKNAME);
      this.textSetting = new TextSetting(CLAN);
      this.rank = new ModeSetting(
         RANK,
         DO_NOT_CHANGE,
         DO_NOT_CHANGE,
         PLAYER_EN,
         HERO_EN,
         TITAN_EN,
         AVENGER,
         OVERLORD,
         MAGISTER,
         IMPERATOR,
         DRAGON,
         D_HELPER,
         BULL,
         TIGER,
         DRACULA,
         BUNNY,
         COBRA,
         HYDRA,
         RABBIT,
         HELPER,
         ML_MODER,
         MODER_BASE,
         MODER,
         ST_MODER,
         GL_MODER,
         ML_ADMIN,
         ADMIN,
         MEDIA,
         "YT",
         "GOD"
      );
      this.griefing = new TextSetting(GRIEFING);
      this.balance = new TextSetting(BALANCE);
      this.rilliks = new TextSetting(RILLIKS);
      this.daisies = new TextSetting(DAISIES);
      this.selectPrivilege = new ModeSetting(
         SELECT_PRIVILEGE,
         PLAYER,
         () -> this.mode.isMode(FT_ST),
         PLAYER,
         BARON,
         GUARDIAN,
         HERO,
         VIPER,
         SQUID,
         LEADER,
         ELITE,
         TITAN,
         PRINCE,
         PRINCE_TITLE,
         DUKE
      );
      this.coinCount = new TextSetting(COIN_COUNT);
      this.tokenCount = new TextSetting(TOKEN_COUNT);
      EventBus.subscribe(this, ScoreboardRenderEvent.class, this::setLine);
      this.nickname.visibleWhen(() -> this.mode.isMode(REALLYWORLD));
      this.textSetting.visibleWhen(() -> this.mode.isMode(REALLYWORLD));
      this.rank.visibleWhen(() -> this.mode.isMode(REALLYWORLD));
      this.griefing.visibleWhen(() -> this.mode.isMode(REALLYWORLD));
      this.balance.visibleWhen(() -> this.mode.isMode(REALLYWORLD));
      this.rilliks.visibleWhen(() -> this.mode.isMode(REALLYWORLD));
      this.daisies.visibleWhen(() -> this.mode.isMode(REALLYWORLD));
      this.coinCount.visibleWhen(() -> this.mode.isMode(FT_ST));
      this.tokenCount.visibleWhen(() -> this.mode.isMode(FT_ST));
      this.addSettings(
         this.mode,
         this.nickname,
         this.textSetting,
         this.rank,
         this.griefing,
         this.balance,
         this.rilliks,
         this.daisies,
         this.selectPrivilege,
         this.coinCount,
         this.tokenCount
      );
   }

   private void spoofFtSt(ScoreboardRenderEvent var1) {
      this.setLine(var1, null);

      for (ScoreboardRenderEvent.ScoreboardLine var3 : var1.getLines()) {
         this.setLine(null, var3);
      }
   }

   private void setLine(ScoreboardRenderEvent var1, ScoreboardRenderEvent.ScoreboardLine var2) {
      Component var3 = Component.literal(this.selectPrivilege.get()).withStyle(this.setLine(this.selectPrivilege.get()));
      this.setLine(var1, var2, RANK_PREFIX, var3);
      this.setLine(var1, var2, COINS_LABEL, Component.literal(this.formatCoinAmount(this.coinCount.get())));
      String var4 = this.tokenCount.get().isEmpty() ? "0" : this.tokenCount.get();
      this.setLine(var1, var2, TOKENS_COUNT, Component.literal(var4));
   }

   private String formatCoinAmount(String var1) {
      String var2 = var1 == null ? "" : var1.trim().replace(" ", "").replace(",", "");
      if (var2.isEmpty()) {
         return "0";
      }

      try {
         return String.format(Locale.US, "%,d", Long.parseLong(var2));
      } catch (NumberFormatException var3) {
         return "0";
      }
   }

   public void setLine(ScoreboardRenderEvent var1) {
      if (this.mode.isMode(FT_ST)) {
         this.spoofFtSt(var1);
      } else {
         this.spoofReallyWorld(var1);
      }
   }

   private ChatFormatting setLine(String var1) {
      return switch (var1) {
         case GUARDIAN -> ChatFormatting.YELLOW;
         case BARON, SQUID -> ChatFormatting.AQUA;
         case HERO -> ChatFormatting.GREEN;
         case VIPER -> ChatFormatting.DARK_AQUA;
         case LEADER, TITAN -> ChatFormatting.GOLD;
         case ELITE -> ChatFormatting.DARK_PURPLE;
         case PRINCE, PRINCE_TITLE -> ChatFormatting.RED;
         case DUKE -> ChatFormatting.DARK_RED;
         default -> ChatFormatting.WHITE;
      };
   }
}
