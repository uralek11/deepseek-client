package sg.ec;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;

public final class RankFormatter implements MinecraftAccess {
   private static final String ADMIN = "ADMIN";
   private static final String GUARDIAN = "GUARDIAN";
   private static final String CURATOR = "CURATOR";
   private static final String WINTER = "WINTER";
   private static final String RANK_STRIP_REGEX = "[^A-Z0-9+.]+";
   private static final String HALLOWEEN = "HALLOWEEN";
   private static final String TITAN = "TITAN";
   private static final String PRINCE = "PRINCE";
   private static final String SUMMER = "SUMMER";
   private static final Map<Integer, RankFormatter.RankStyle> rankStyles = Map.ofEntries(
      Map.entry(4126, new RankFormatter.RankStyle(RankFormatter.DEVELOPER, 16733525)),
      Map.entry(4127, new RankFormatter.RankStyle(ADMIN, 16733525)),
      Map.entry(4128, new RankFormatter.RankStyle(RankFormatter.YOUTUBE_PLUS, 16733525)),
      Map.entry(4129, new RankFormatter.RankStyle(RankFormatter.YOUTUBE_BASE, 16733525)),
      Map.entry(4130, new RankFormatter.RankStyle(RankFormatter.PHANTOM, 16724787)),
      Map.entry(4131, new RankFormatter.RankStyle(HALLOWEEN, 16742144)),
      Map.entry(4132, new RankFormatter.RankStyle(PRINCE, 16733695)),
      Map.entry(4133, new RankFormatter.RankStyle(SUMMER, 16763955)),
      Map.entry(4134, new RankFormatter.RankStyle(RankFormatter.PHOENIX, 16777045)),
      Map.entry(4135, new RankFormatter.RankStyle(CURATOR, 16733525)),
      Map.entry(4136, new RankFormatter.RankStyle(RankFormatter.JR_CURATOR, 16733525)),
      Map.entry(4137, new RankFormatter.RankStyle(RankFormatter.MEDIA, 11163135)),
      Map.entry(4138, new RankFormatter.RankStyle(TITAN, 16755200)),
      Map.entry(4139, new RankFormatter.RankStyle(GUARDIAN, 61030)),
      Map.entry(4140, new RankFormatter.RankStyle(RankFormatter.OVERLORD, 56831)),
      Map.entry(4141, new RankFormatter.RankStyle(WINTER, 5627391)),
      Map.entry(4142, new RankFormatter.RankStyle(RankFormatter.INTERN, 5623039)),
      Map.entry(4143, new RankFormatter.RankStyle(RankFormatter.ML_ADMIN, 16733525)),
      Map.entry(4144, new RankFormatter.RankStyle(RankFormatter.HERO, 5636095)),
      Map.entry(4145, new RankFormatter.RankStyle(RankFormatter.HELPER, 5635925)),
      Map.entry(4146, new RankFormatter.RankStyle(RankFormatter.MODER, 5592575)),
      Map.entry(4147, new RankFormatter.RankStyle(RankFormatter.ST_MODER, 11163135)),
      Map.entry(4148, new RankFormatter.RankStyle(RankFormatter.CUSTOM, 5592575)),
      Map.entry(4149, new RankFormatter.RankStyle(RankFormatter.TIKTOK_BASE, 16733695)),
      Map.entry(4150, new RankFormatter.RankStyle(RankFormatter.TIKTOK_PLUS, 16733695)),
      Map.entry(4151, new RankFormatter.RankStyle(RankFormatter.KRATOS, 13369599)),
      Map.entry(4152, new RankFormatter.RankStyle(RankFormatter.SAKURA, 16751052)),
      Map.entry(4153, new RankFormatter.RankStyle(RankFormatter.SPECTATOR, 11184810))
   );
   private static final String JR_CURATOR = "JR.CURATOR";
   private static final String YOUTUBE_PLUS = "YOUTUBE_PLUS+";
   private static final String KRATOS = "KRATOS";
   private static final String PHANTOM = "PHANTOM";
   private static final String YOUTUBE_BASE = "YOUTUBE_PLUS";
   private static final String SPECTATOR = "SPECTATOR";
   private static final String SAKURA = "SAKURA";
   private static final String INTERN = "INTERN";
   private static final String ST_MODER = "ST.MODER";
   private static final String MODER = "MODER";
   private static final String HELPER = "HELPER";
   private static final String TIKTOK_BASE = "TIKTOK_BASE";
   private static final String PHOENIX = "PHOENIX";
   private static final String ML_ADMIN = "ML.ADMIN";
   private static final String MEDIA = "MEDIA";
   private static final String CUSTOM = "CUSTOM";
   private static final String TIKTOK_PLUS = "TIKTOK_BASE+";
   private static final String HERO = "HERO";
   private static final String OVERLORD = "OVERLORD";
   private static final String DEVELOPER = "DEVELOPER";

   private static RankFormatter.RankStyle findRank(String var0) {
      int var1_2 = 0;

      while (var1_2 < var0.length()) {
         int var2 = var0.codePointAt(var1_2);
         RankFormatter.RankStyle var3 = rankStyles.get(var2);
         if (var3 != null) {
            return var3;
         }

         var1_2 += Character.charCount(var2);
      }

      String var1 = ChatFormatting.stripFormatting(var0);
      if (var1 == null) {
         return null;
      }

      for (String var5 : var1.toUpperCase(Locale.ROOT).split(RANK_STRIP_REGEX)) {
         for (RankFormatter.RankStyle var7 : rankStyles.values()) {
            if (var7.name.equals(var5)) {
               return var7;
            }
         }
      }

      return null;
   }

   public static Component findRank(Player var0) {
      if (mc.getConnection() == null) {
         return var0.getDisplayName();
      }

      PlayerInfo var1 = mc.getConnection().getPlayerInfo(var0.getUUID());
      if (var1 == null) {
         return var0.getDisplayName();
      }

      String var2 = var1.getProfile().name();
      Component var3 = var1.getTabListDisplayName();
      if (var3 == null) {
         var3 = var0.getDisplayName();
      }

      int var4 = var3.getString().indexOf(var2);
      RankFormatter.RankStyle var5 = var4 < 0 ? null : findRank(var3.getString().substring(0, var4));
      if (var5 == null && var1.getTeam() != null) {
         var5 = findRank(var1.getTeam().getPlayerPrefix().getString());
      }

      if (var5 == null) {
         return var0.getDisplayName();
      }

      Style[] var6 = new Style[]{Style.EMPTY.withColor(ChatFormatting.GRAY)};
      int[] var7 = new int[]{0};
      var3.visit((var3x, var4x) -> {
         if (var4 >= var7[0] && var4 < var7[0] + var4x.length() && var3x.getColor() != null) {
            var6[0] = Style.EMPTY.withColor(var3x.getColor());
         }

         var7[0] += var4x.length();
         return Optional.empty();
      }, Style.EMPTY);
      return Component.empty().append(Component.literal(var5.name + " ").withColor(var5.color)).append(Component.literal(var2).setStyle(var6[0]));
   }

   private RankFormatter() {
   }

   private record RankStyle(String name, int color) {
   }
}
