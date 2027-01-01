package sg.ec;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;

public class AutoAccept extends Module {
   private static final String DUEL = "Дуэль";
   private static final String AUTO_ACCEPT_TELEPORT = "Автоматически принимает запросы на телепортацию";
   private static final String ONLY_FRIENDS = "Только друзья";
   private static final String INVITES_TO_CLAN = "приглашает Вас в клан";
   private static final String MODES = "Режимы";
   private static final String U00A0_U1680_U2000_U200A_U2028_U2029_U202F_U205F = "[\\u00A0\\u1680\\u2000-\\u200A\\u2028\\u2029\\u202F\\u205F\\u3000\\uFEFF]";
   private static final String TELEPORT = "ТП";
   private final BooleanSetting onlyFriends;
   private final BooleanSetting clan;
   private static final String AUTO_ACCEPT = "Auto Accept";
   private static final Pattern teleportRequestPattern = Pattern.compile(AutoAccept.TP_REQUEST_REGEX);
   private final BooleanSetting teleport;
   private static final String CLAN_INVITE_REGEX = "(\\w+)\\s+приглашает\\s+Вас\\s+в\\s+клан\\s+(\\w+)!";
   private static final String TP_REQUEST_REGEX = "([A-Za-z0-9_]{1,16})\\s+(?:хочет|просит)\\s+телепортироваться\\s+к\\s+[Вв]ам";
   private final BooleanSetting duel;
   private static final Pattern invisibleCharsPattern = Pattern.compile(U00A0_U1680_U2000_U200A_U2028_U2029_U202F_U205F);
   private static final Pattern clanInvitePattern = Pattern.compile(CLAN_INVITE_REGEX);
   private final BooleanGroupSetting modes;
   private static final String CLAN = "Клан";
   private static final String TPACCEPT = "tpaccept";

   private static String stripInvisibleChars(String var0) {
      return invisibleCharsPattern.matcher(var0).replaceAll("");
   }

   private void onPacket(PacketDirectionEvent var1) {
      if (mc.player != null && mc.level != null && var1.isReceive()) {
         if (var1.getPacket() instanceof ClientboundSystemChatPacket var2) {
            String var4 = stripInvisibleChars(var2.content().getString());
            if (!this.teleport.get() || !this.handleTeleportRequest(var4)) {
               if (this.clan.get() && var4.contains(INVITES_TO_CLAN)) {
                  this.handleClanInvite(var4);
               }
            }
         }
      }
   }

   private boolean handleTeleportRequest(String var1) {
      Matcher var2 = teleportRequestPattern.matcher(var1);
      if (!var2.find()) {
         return false;
      }

      String var3 = var2.group(1);
      if (this.onlyFriends.get() && !DeepSeekClient.getInstance().getFriendManager().isFriend(var3)) {
         return true;
      }

      mc.player.connection.sendCommand(TPACCEPT);
      return true;
   }

   private void handleClanInvite(String var1) {
      Matcher var2 = clanInvitePattern.matcher(var1);
      if (var2.find()) {
         String var3 = var2.group(1);
         String var4 = var2.group(2);
         if (!this.onlyFriends.get() || DeepSeekClient.getInstance().getFriendManager().isFriend(var3)) {
            mc.player.connection.sendChat("/clan accept " + var3);
         }
      }
   }

   public AutoAccept() {
      super(AUTO_ACCEPT, AUTO_ACCEPT_TELEPORT, Category.Miscellaneous);
      this.teleport = new BooleanSetting(TELEPORT, true);
      this.clan = new BooleanSetting(CLAN, true);
      this.duel = new BooleanSetting(DUEL, false);
      this.modes = new BooleanGroupSetting(MODES, this.teleport, this.clan, this.duel);
      this.onlyFriends = new BooleanSetting(ONLY_FRIENDS, true);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacket);
      this.addSettings(this.modes, this.onlyFriends);
   }
}
