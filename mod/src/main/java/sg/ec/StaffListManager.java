package sg.ec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public class StaffListManager implements MinecraftAccess {
   private static final String CHICKEN_PATTERN = "кур";
   private static final String STAFFLIST = "stafflist <--";
   private static final String S_KURATOR = "s.kurator";
   private static final String UNKNOWN = "unknown";
   private static final String SERVER_ADMIN = "Администрация сервера";
   private static final Locale rootLocale = Locale.ROOT;
   private static final String GLYPH_I = "ꔡ";
   private static final String SUPPORT = "поддержка";
   private boolean hideResponse;
   private static final String CURATOR = "curator";
   private static final String GLYPH_E = "ꔅ";
   private static final String BUILDER = "builder";
   private static final Pattern playerNamePattern = Pattern.compile(StaffListManager.PLAYER_NAME_REGEX);
   private static final String STAFFLIST_COMMAND = "stafflist";
   private static final String GLYPH_D = "ꔁ";
   private static final String GLYPH_L = "ꔳ";
   private static final String STAFF_PATTERN = "сотруд";
   private static final String ARESMINE = "aresmine";
   private boolean autoRequestPending;
   private int responseTimeoutTicks;
   private static final String PLAYER_NAME_REGEX = "^\\w{3,16}$";
   private static final String GLYPH_J = "ꔥ";
   private static final String TECH_ADMIN = "тех.админ";
   private static final Pattern nameLinePattern = Pattern.compile(StaffListManager.NAME_LINE_REGEX, 2);
   private final Set<String> staffNames;
   private static final String ADMIN = "admin";
   private static final Comparator<StaffEntry> staffEntryComparator = Comparator.comparing(StaffEntry::getName, String.CASE_INSENSITIVE_ORDER);
   private static final String GLYPH_G = "ꔓ";
   private static final String GLYPH_F = "ꔉ";
   private boolean awaitingResponse;
   private static final String MODER = "moder";
   private static StaffListManager instance;
   private static final String GLYPH_M = "ꔷ";
   private int requestDelayTicks;
   private static final String[] staffKeywords = new String[]{
      StaffListManager.HELPER,
      MODER,
      ADMIN,
      CURATOR,
      BUILDER,
      "yt",
      CHICKEN_PATTERN,
      TECH_ADMIN,
      S_KURATOR,
      SUPPORT,
      STAFF_PATTERN,
      GLYPH_G,
      GLYPH_F,
      GLYPH_E,
      GLYPH_D,
      GLYPH_M,
      GLYPH_L,
      StaffListManager.GLYPH_K,
      GLYPH_J,
      GLYPH_I,
      StaffListManager.GLYPH_H
   };
   private static final String GLYPH_H = "ꔗ";
   private final List<StaffEntry> staffEntries = new ArrayList<>();
   private static final String UNKNOWN_LABEL = "неизвестная";
   private static final String HELPER = "helper";
   private static final String NAME_LINE_REGEX = ".*\\ba\\s+(\\w{3,16})\\b.*";
   private static final String GLYPH_K = "ꔩ";

   private static Set<String> getOnlinePlayerNames(Minecraft var0) {
      if (var0 != null && var0.getConnection() != null) {
         Set<String> var1 = new HashSet<>();

         for (PlayerInfo var3 : var0.getConnection().getOnlinePlayers()) {
            if (var3 != null) {
               String var4 = var3.getProfile().name();
               if (var4 != null) {
                  var1.add(var4);
               }
            }
         }

         return var1;
      } else {
         return Collections.emptySet();
      }
   }

   private Set<String> getLowercaseStaffNames() {
      synchronized (this.staffNames) {
         Set<String> var2 = new HashSet<>();

         for (String var4 : this.staffNames) {
            var2.add(var4.toLowerCase(rootLocale));
         }

         return var2;
      }
   }

   public Set<String> getStaffNames() {
      return this.staffNames;
   }

   private static Component getOnlinePlayerNames(Scoreboard var0, String var1) {
      for (PlayerTeam var3 : var0.getPlayerTeams()) {
         if (var3.getPlayers().contains(var1)) {
            return var3.getPlayerPrefix();
         }
      }

      return Component.empty();
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (this.isAresmineServer()) {
            if (this.autoRequestPending) {
               if (this.requestDelayTicks > 0) {
                  this.requestDelayTicks--;
               } else {
                  this.requestStaffList();
               }
            }

            if (this.awaitingResponse) {
               if (this.responseTimeoutTicks > 0) {
                  this.responseTimeoutTicks--;
               } else {
                  this.awaitingResponse = false;
                  this.hideResponse = false;
               }
            }

            if ((mc.player.tickCount & 9) == 0) {
               this.updateStaffEntries();
            }
         } else if ((mc.player.tickCount & 9) == 0) {
            this.refreshStaffEntries();
         }
      }
   }

   private static List<StaffEntry> getOnlinePlayerNames(Minecraft var0, Set<String> var1) {
      return getOnlinePlayerNames(var0, var1, null);
   }

   public static List<StaffEntry> getStaffEntries() {
      Minecraft var0 = Minecraft.getInstance();
      return getOnlinePlayerNames(var0, getOnlinePlayerNames(var0));
   }

   public boolean isAutoRequestPending() {
      return this.autoRequestPending;
   }

   private boolean isAresmineServer() {
      return EntityTargetHelper.isOnServer(ARESMINE);
   }

   public int getRequestDelayTicks() {
      return this.requestDelayTicks;
   }

   private Set<String> getKnownStaffNames() {
      Set<String> var1 = this.getLowercaseStaffNames();
      var1.addAll(getStaffManagerNames());
      return var1;
   }

   private static Set<String> getStaffManagerNames() {
      StaffManager var0 = DeepSeekClient.getInstance().getStaffManager();
      if (var0 == null) {
         return Collections.emptySet();
      }

      Set<String> var1 = new HashSet<>();

      for (StaffManager.StaffMember var3 : var0.getAll()) {
         if (var3.getNickname() != null) {
            var1.add(var3.getNickname().toLowerCase(rootLocale));
         }
      }

      return var1;
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      if (this.isAresmineServer()) {
         this.autoRequestPending = true;
         this.requestDelayTicks = 10;
      }
   }

   private void getKnownStaffNames(List<StaffEntry> var1) {
      synchronized (this.staffNames) {
         for (StaffEntry var4 : var1) {
            this.staffNames.add(var4.getName());
         }
      }
   }

   public static StaffListManager getOnlinePlayerNames() {
      return instance;
   }

   public StaffListManager() {
      this.staffNames = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, ChatReceiveEvent.class, this::getOnlinePlayerNames);
      instance = this;
   }

   public void refreshStaffEntries() {
      if (!this.isAresmineServer()) {
         List<StaffEntry> var1 = this.getStaffManagerEntries();
         List<StaffEntry> var2 = getOnlinePlayerNames(mc, getOnlinePlayerNames(mc));
         var1.sort(staffEntryComparator);
         var2.sort(staffEntryComparator);
         synchronized (this.staffEntries) {
            this.staffEntries.clear();
            this.staffEntries.addAll(var1);
            this.staffEntries.addAll(var2);
         }
      }
   }

   private static List<StaffEntry> getOnlinePlayerNames(Minecraft var0, Set<String> var1, Set<String> var2) {
      if (var0 != null && var0.level != null) {
         List<PlayerTeam> var3 = new ArrayList<>(var0.level.getScoreboard().getPlayerTeams());
         var3.sort(Comparator.comparing(PlayerTeam::getName));
         List<StaffEntry> var4 = new ArrayList<>();

         for (PlayerTeam var6 : var3) {
            String var7 = (String)var6.getPlayers().stream().findFirst().orElse(null);
            if (var7 != null
               && !var1.contains(var7)
               && playerNamePattern.matcher(var7).matches()
               && (var2 == null || var2.contains(var7.toLowerCase(rootLocale)))) {
               var4.add(new StaffEntry(var7, var6.getPlayerPrefix(), true));
            }
         }

         return var4;
      } else {
         return Collections.emptyList();
      }
   }

   private List<StaffEntry> getOnlinePlayerNames(Set<String> var1, boolean var2) {
      if (mc.level != null && mc.getConnection() != null) {
         Scoreboard var3 = mc.level.getScoreboard();
         List<StaffEntry> var4 = new ArrayList<>();

         for (PlayerInfo var6 : mc.getConnection().getOnlinePlayers()) {
            if (var6 != null) {
               String var7 = var6.getProfile().name();
               if (var7 != null) {
                  Component var8 = getOnlinePlayerNames(var3, var7);
                  if (var1.contains(var7.toLowerCase(rootLocale)) || var2 && isStaffPrefix(var8.getString())) {
                     var4.add(new StaffEntry(var7, var8, false));
                  }
               }
            }
         }

         return var4;
      } else {
         return new ArrayList<>();
      }
   }

   public List<StaffEntry> getEntries() {
      return this.staffEntries;
   }

   public boolean isAwaitingResponse() {
      return this.awaitingResponse;
   }

   private boolean isStaffListMessage(String var1) {
      String var2 = StringUtil.stripColor(var1);
      if (var2 == null) {
         return false;
      }

      String var3 = var2.toLowerCase(rootLocale);
      return var3.contains(STAFFLIST)
         || var3.contains(STAFFLIST)
         || var3.contains(STAFFLIST_COMMAND) && var3.contains(UNKNOWN_LABEL)
         || var3.contains(STAFFLIST_COMMAND) && var3.contains(UNKNOWN);
   }

   private String parseStaffName(String var1) {
      if (var1 == null) {
         return null;
      }

      String var2 = StringUtil.stripColor(var1);
      if (var2 == null) {
         return null;
      }

      String var3 = var2.replace('§', ' ').trim();
      if (!var3.isEmpty() && !var3.contains(SERVER_ADMIN)) {
         Matcher var4 = nameLinePattern.matcher(var3);
         if (!var4.matches()) {
            return null;
         }

         String var5 = var4.group(1);
         return playerNamePattern.matcher(var5).matches() ? var5 : null;
      } else {
         return null;
      }
   }

   private void updateStaffEntries() {
      Set<String> var1 = this.getKnownStaffNames();
      List<StaffEntry> var2 = this.getOnlinePlayerNames(var1, false);
      List<StaffEntry> var3 = getOnlinePlayerNames(mc, getOnlinePlayerNames(mc), var1);
      var2.sort(staffEntryComparator);
      var3.sort(staffEntryComparator);
      synchronized (this.staffEntries) {
         this.staffEntries.clear();
         this.staffEntries.addAll(var2);
         this.staffEntries.addAll(var3);
      }
   }

   public int getResponseTimeoutTicks() {
      return this.responseTimeoutTicks;
   }

   private List<StaffEntry> getKnownStaffNames(String var1) {
      List<StaffEntry> var2 = new ArrayList<>();
      String[] var3 = var1.split("\\R");

      for (String var7 : var3) {
         String var8 = this.parseStaffName(var7);
         if (var8 != null) {
            var2.add(new StaffEntry(var8, Component.empty(), false));
         }
      }

      var2.sort(staffEntryComparator);
      return var2;
   }

   private List<StaffEntry> getStaffManagerEntries() {
      return this.getOnlinePlayerNames(getStaffManagerNames(), true);
   }

   public void getOnlinePlayerNames(ChatReceiveEvent var1) {
      if (this.isAresmineServer()) {
         String var2 = var1.getMessage().getString();
         if (var2 != null && !var2.isEmpty()) {
            if (this.hideResponse && this.isStaffListMessage(var2)) {
               this.awaitingResponse = false;
               this.hideResponse = false;
               var1.setCancelled(true);
            } else {
               boolean var3 = var2.contains(SERVER_ADMIN);
               if (this.awaitingResponse) {
                  List<StaffEntry> var4 = this.getKnownStaffNames(var2);
                  if (var3) {
                     synchronized (this.staffNames) {
                        this.staffNames.clear();
                     }
                  }

                  if (var4.isEmpty()) {
                     if (var3 && this.hideResponse) {
                        var1.setCancelled(true);
                     }
                  } else {
                     this.getKnownStaffNames(var4);
                     this.updateStaffEntries();
                     boolean var5 = this.hideResponse;
                     this.awaitingResponse = false;
                     this.hideResponse = false;
                     if (var5) {
                        var1.setCancelled(true);
                     }
                  }
               }
            }
         }
      }
   }

   private void requestStaffList() {
      if (mc.player != null && mc.player.connection != null) {
         this.autoRequestPending = false;
         this.awaitingResponse = true;
         this.hideResponse = true;
         this.responseTimeoutTicks = 100;
         mc.player.connection.sendCommand(STAFFLIST_COMMAND);
      }
   }

   public boolean isHidingResponse() {
      return this.hideResponse;
   }

   private static boolean isStaffPrefix(String var0) {
      String var1 = StringUtil.stripColor(var0);
      if (var1 != null && !var1.isEmpty()) {
         var1 = var1.toLowerCase(rootLocale);

         for (String var5 : staffKeywords) {
            if (var1.contains(var5)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }
}
