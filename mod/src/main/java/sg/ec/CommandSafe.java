package sg.ec;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class CommandSafe extends Module {
   private static final String CMD_LEAVE = "leave";
   private static final String GROUP_CLAN_LEAVE = "Клан leave";
   private static final String CMD_SUICIDE = "suicide";
   private static final String GROUP_COMMANDS = "Команды";
   private static final String CMD_RANDOMTP = "randomtp";
   private static final String CMD_DISBAND = "disband";
   private static final String GROUP_HOME_SETTING = "Дом";
   private static final String GROUP_DELHOME = "Удаление дома";
   private static final String CMD_HOME = "home";
   private static final String CMD_CLEAR = "clear";
   private static final String GROUP_RTP_SETTING = "RTP";
   private static final String CMD_REMOVEHOME = "removehome";
   private static final String GROUP_PAY_SETTING = "Оплата";
   private static final String CMD_TRASH = "trash";
   private static final String SLASH_PREFIX = "/";
   private static final String CMD_MARKET = "market";
   private static final String GROUP_CLAN_LEAVE_SETTING = "Клан leave";
   private static final String CMD_HUB = "hub";
   private static final String CMD_LOBBY = "lobby";
   private static final String CUSTOM_COMMANDS_SETTING = "Свои команды";
   private static final String GROUP_SELL = "Продажа";
   private static final String GROUP_CLAN_DISBAND = "Клан disband";
   private static final String CMD_CLAN = "clan";
   private static final String CMD_SELL = "sell";
   private static final String CMD_PAY = "pay";
   private static final String GROUP_SELL_SETTING = "Продажа";
   private static final String CMD_QUIT = "quit";
   private static final String GROUP_TRASH_SETTING = "Trash";
   private static final String GROUP_CLAN_DISBAND_SETTING = "Клан disband";
   private static final String CMD_CLAN_LEAVE = "leave";
   private static String pendingCommand;
   private static final String CMD_DELHOME = "delhome";
   private static final String GROUP_TRASH = "Trash";
   private static final String GROUP_HUB_SETTING = "Хаб";
   private static final String CMD_TRANSFER_RU = "передать";
   private static final String GROUP_DELHOME_SETTING = "Удаление дома";
   private static final String GROUP_QUIT = "Выход";
   private static final String CMD_CLEAR_RU = "очистить";
   private static final String SUB_CMD_SELL = "sell";
   private static final String CMD_CLAN_QUIT = "quit";
   private static final String GROUP_HOME = "Дом";
   private static final String CMD_RTP = "rtp";
   private static final String MODULE_DESCRIPTION = "Подтверждение опасных серверных команд перед отправкой";
   private static final String GROUP_PAY = "Оплата";
   private static final String CMD_TRANSFER = "transfer";
   private static final String CMD_CI = "ci";
   private static final String GROUP_HUB = "Хаб";
   private static final String CMD_DELETEHOME = "deletehome";
   private static final String GROUP_RTP = "RTP";
   private static final String CMD_KILL = "kill";
   private static final String COMMA_SEPARATOR = ",";
   private static final String MODULE_NAME = "Command Safe";
   private static final String CMD_CLAN_DELETE = "delete";
   private static final String CMD_SPAWN = "spawn";
   private static final String GROUP_SUICIDE = "Суицид";
   private static final String GROUP_SPAWN_SETTING = "Спавн";
   private static final String GROUP_SUICIDE_SETTING = "Суицид";
   private static final String GROUP_CLEAR_SETTING = "Очистка";
   private static final String GROUP_SPAWN = "Спавн";
   private static final String SLASH_COMMAND_PREFIX = "/";
   private final TextSetting customCommands;
   private static final String GROUP_CLEAR = "Очистка";
   private final BooleanGroupSetting commandGroups;
   private static final String WHITESPACE_REGEX = "\\s+";
   private static final String CMD_BIN = "bin";
   private static final String GROUP_QUIT_SETTING = "Выход";
   private static final String TITLE_DANGEROUS_COMMAND = "Опасная команда";
   private static final String BUTTON_EXECUTE = "Выполнить";
   private static final String CMD_CLAN_REMOVE = "remove";

   private String matchDangerousCommand(String var1) {
      String var2 = var1.trim();
      if (!var2.startsWith(SLASH_COMMAND_PREFIX)) {
         return null;
      }

      String var3 = var2.substring(1).toLowerCase(Locale.ROOT);
      String[] var4 = var3.split(WHITESPACE_REGEX);
      if (var4.length == 0) {
         return null;
      }

      String var5 = var4[0];
      if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_SUICIDE)) && matchesAny(var5, CMD_SUICIDE, CMD_KILL)) {
         return var2;
      }

      if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_CLEAR)) && matchesAny(var5, CMD_CLEAR, CMD_CLEAR_RU, CMD_CI)) {
         return var2;
      }

      if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_HUB)) && matchesAny(var5, CMD_HUB, CMD_LOBBY)) {
         return var2;
      }

      if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_SPAWN)) && matchesAny(var5, new String[]{CMD_SPAWN})) {
         return var2;
      }

      if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_HOME)) && matchesAny(var5, new String[]{CMD_HOME})) {
         return var2;
      }

      if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_PAY)) && matchesAny(var5, CMD_PAY, CMD_TRANSFER, CMD_TRANSFER_RU)) {
         return var2;
      }

      if (!Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_SELL))
         || !matchesAny(var5, new String[]{CMD_SELL}) && (!var5.equals(CMD_MARKET) || var4.length <= 1 || !var4[1].equals(SUB_CMD_SELL))) {
         if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_QUIT)) && matchesAny(var5, CMD_LEAVE, CMD_QUIT)) {
            return var2;
         }

         if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_DELHOME)) && matchesAny(var5, CMD_DELHOME, CMD_REMOVEHOME, CMD_DELETEHOME)) {
            return var2;
         }

         if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_RTP)) && matchesAny(var5, CMD_RTP, CMD_RANDOMTP)) {
            return var2;
         }

         if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_TRASH)) && matchesAny(var5, CMD_TRASH, CMD_BIN)) {
            return var2;
         }

         if (var5.equals(CMD_CLAN) && var4.length >= 2) {
            String var6 = var4[1];
            if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_CLAN_LEAVE)) && matchesAny(var6, CMD_CLAN_LEAVE, CMD_CLAN_QUIT)) {
               return var2;
            }

            if (Boolean.TRUE.equals(this.commandGroups.enabledFor(GROUP_CLAN_DISBAND)) && matchesAny(var6, CMD_DISBAND, CMD_CLAN_DELETE, CMD_CLAN_REMOVE)) {
               return var2;
            }
         }

         String var6 = this.customCommands.get();
         if (var6 != null && !var6.isBlank()) {
            for (String var10 : var6.split(COMMA_SEPARATOR)) {
               String var11 = var10.trim().toLowerCase(Locale.ROOT);
               if (!var11.isEmpty()) {
                  if (var11.startsWith(SLASH_PREFIX)) {
                     var11 = var11.substring(1);
                  }

                  if (var3.startsWith(var11) || var3.equals(var11)) {
                     return var2;
                  }
               }
            }
         }

         return null;
      } else {
         return var2;
      }
   }

   private static boolean matchesAny(String var0, String... var1) {
      for (String var5 : var1) {
         if (var0.equals(var5)) {
            return true;
         }
      }

      return false;
   }

   public static boolean matchesAny(Minecraft var0, String var1) {
      if (pendingCommand != null && var1.equals(pendingCommand)) {
         pendingCommand = null;
         return false;
      }

      CommandSafe var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(CommandSafe.class);
      if (var2 == null || !var2.isEnabled() || var0.player == null) {
         return false;
      }

      if (var2.matchDangerousCommand(var1) == null) {
         return false;
      }

      Screen var3 = var0.gui.screen();
      String var4 = var1.trim();
      var0.gui
         .setScreen(
            new ConfirmScreen(
               var3x -> {
                  if (var3x) {
                     pendingCommand = var1;
                     var0.player.connection.sendChat(var1);
                  } else {
                     var0.gui.setScreen(var3);
                  }
               },
               Component.literal(TITLE_DANGEROUS_COMMAND),
               Component.literal("Вы уверены, что хотите выполнить: " + var4),
               Component.literal(BUTTON_EXECUTE),
               CommonComponents.GUI_CANCEL
            )
         );
      return true;
   }

   public CommandSafe() {
      super(MODULE_NAME, MODULE_DESCRIPTION, Category.Miscellaneous);
      this.commandGroups = new BooleanGroupSetting(
         GROUP_COMMANDS,
         new BooleanSetting(GROUP_SUICIDE_SETTING, true),
         new BooleanSetting(GROUP_CLEAR_SETTING, true),
         new BooleanSetting(GROUP_HUB_SETTING, false),
         new BooleanSetting(GROUP_SPAWN_SETTING, false),
         new BooleanSetting(GROUP_HOME_SETTING, false),
         new BooleanSetting(GROUP_PAY_SETTING, true),
         new BooleanSetting(GROUP_SELL_SETTING, false),
         new BooleanSetting(GROUP_QUIT_SETTING, false),
         new BooleanSetting(GROUP_DELHOME_SETTING, true),
         new BooleanSetting(GROUP_RTP_SETTING, false),
         new BooleanSetting(GROUP_CLAN_LEAVE_SETTING, true),
         new BooleanSetting(GROUP_CLAN_DISBAND_SETTING, true),
         new BooleanSetting(GROUP_TRASH_SETTING, false)
      );
      this.customCommands = new TextSetting(CUSTOM_COMMANDS_SETTING);
      this.addSettings(this.commandGroups, this.customCommands);
   }
}
