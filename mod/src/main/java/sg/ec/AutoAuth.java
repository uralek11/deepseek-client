package sg.ec;

import java.util.Locale;

public class AutoAuth extends Module {
   private final BooleanSetting autoRegistration;
   private final BooleanSetting savePassword;
   private static final String[] STRING_TABLE = new String[]{
      AutoAuth.CMD_LOGIN, AutoAuth.PROMPT_ENTER_GAME, AutoAuth.PROMPT_AUTHORIZE, AutoAuth.PROMPT_AUTHORIZE_ALT
   };
   private final TextSetting password;
   private static final String PROMPT_REGISTER = "зарегистриру";
   private static final String[] REGISTER_COMMANDS = new String[]{AutoAuth.CMD_REGISTER, AutoAuth.CMD_REG, PROMPT_REGISTER, AutoAuth.PROMPT_CREATE_PASSWORD};
   private static final String SINGLEPLAYER_SERVER = "singleplayer";
   private static final String CMD_REGISTER = "/register";
   private static final String SETTING_PASSWORD = "Пароль";
   private final Stopwatch messageCooldown;
   private static final String PROMPT_CREATE_PASSWORD = "создайте пароль";
   private static final String PROMPT_AUTHORIZE_ALT = "авторизируйтесь";
   private String lastMessage;
   private static final String CMD_REG = "/reg";
   private static final String CMD_LOGIN = "/login";
   private static final String MODULE_DESCRIPTION = "Автоматически вводит /login и /register по сообщениям сервера";
   private static final long AUTH_DELAY_MS = 4000L;
   private static final String SETTING_AUTO_REGISTRATION = "Авто регистрация";
   private static final String SETTING_SAVE_PASSWORD = "Сохранять пароль";
   private static final String MODULE_NAME = "Auto Auth";
   private static final String PROMPT_ENTER_GAME = "войдите в игру";
   private static final String PROMPT_AUTHORIZE = "авторизуйтесь";

   public AutoAuth() {
      super(MODULE_NAME, MODULE_DESCRIPTION, Category.Miscellaneous);
      this.password = new TextSetting(SETTING_PASSWORD);
      this.autoRegistration = new BooleanSetting(SETTING_AUTO_REGISTRATION, true);
      this.savePassword = new BooleanSetting(SETTING_SAVE_PASSWORD, true);
      this.messageCooldown = new Stopwatch();
      this.lastMessage = "";
      EventBus.subscribe(this, ChatReceiveEvent.class, this::onChatReceive);
      this.addSettings(this.password, this.autoRegistration, this.savePassword);
   }

   private void onChatReceive(ChatReceiveEvent var1) {
      if (mc.player != null && mc.player.connection != null) {
         String var2 = var1.getMessage().getString();
         if (var2 != null && !var2.isBlank()) {
            String var3 = var2.toLowerCase(Locale.ROOT);
            boolean var4 = var3.equals(this.lastMessage) && !this.messageCooldown.hasElapsed(AUTH_DELAY_MS);
            if (!var4) {
               String var5 = mc.getCurrentServer() != null && mc.getCurrentServer().ip != null ? mc.getCurrentServer().ip : SINGLEPLAYER_SERVER;
               String var6 = mc.player.getGameProfile().name();
               AutoAuthManager var7 = DeepSeekClient.getInstance().getAutoAuthManager();
               String var8 = this.password.getText();
               String var9 = var7.getStoredPassword(var6);
               if ((var8 == null || var8.isBlank()) && var9 != null) {
                  var8 = var9;
                  this.password.setText(var9);
               }

               if (var8 != null && !var8.isBlank()) {
                  boolean var10 = false;

                  for (String var14 : REGISTER_COMMANDS) {
                     if (var3.contains(var14)) {
                        var10 = true;
                        break;
                     }
                  }

                  boolean var11 = false;

                  for (String var15 : STRING_TABLE) {
                     if (var3.contains(var15)) {
                        var11 = true;
                        break;
                     }
                  }

                  if (var10 || var11) {
                     if (var10) {
                        if (!this.autoRegistration.get()) {
                           return;
                        }

                        mc.player.connection.sendChat("/reg " + var8);
                     } else {
                        mc.player.connection.sendChat("/login " + var8);
                     }

                     if (this.savePassword.get()) {
                        var7.saveCredentials(var5, var6, var8);
                     }

                     this.lastMessage = var3;
                     this.messageCooldown.reset();
                  }
               }
            }
         }
      }
   }
}
