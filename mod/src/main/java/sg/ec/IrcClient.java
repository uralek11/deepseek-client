package sg.ec;

import com.google.gson.JsonObject;
import java.util.concurrent.atomic.AtomicReference;

public final class IrcClient implements MinecraftAccess {
   private static final String KEY_CURSOR = "cursor";
   private long lastPollTime;
   private static final String COLOR_AQUA_BOLD = "§b§l";
   private static final String MSG_WAIT_3_SECONDS = "Между сообщениями нужно подождать 3 секунды.";
   private final AtomicReference<IrcClient.IrcPendingMessage> pendingMessage = null;
   private static final String KEY_ROLE = "role";
   private static final String MSG_NOT_SENT_RETRY = "Сообщение не отправлено. Повторите после подключения.";
   private long lastSendTime;
   private static final String ROLE_BETA = "beta";
   private static final String KEY_TOKEN = "token";
   private static final String MSG_LOGIN_REQUIRED = "Войдите в мир и авторизуйтесь в клиенте.";
   private static final String ROLE_ADMIN = "admin";
   private static final String KEY_MESSAGES = "messages";
   private static final String COLOR_GRAY = "§7";
   private IrcClient.IrcSessionContext ircSessionContext;
   private static final String COLOR_RED_BOLD = "§c§l";
   private static final String KEY_TEXT = "text";
   private static final String ERR_IRC_POLL_FAILED = "IRC poll failed";
   private static final String COLOR_LIGHT_PURPLE_BOLD = "§d§l";
   private static final String PREFIX_YOUTUBE = "§5§l[YouTube] ";
   private static final long COOLDOWN_SECONDS = 3L;
   private static final String ROLE_SUB = "sub";
   private static final String PREFIX_BETA = "§3§l[BETA] ";
   private static final String ROLE_OWNER = "owner";
   private String authToken;
   private static final IrcClient singletonInstance = null;
   private volatile IrcClient.IrcSessionContext sessionContext;
   private static final String KEY_NAME = "name";
   private static final String ROLE_USER = "user";
   private long lastAuthTime;
   private static final String KEY_UID = "uid";
   private static final String ROLE_YT = "yt";
   private static final String MSG_TEXT_LENGTH_LIMIT = "Сообщение: от 1 до 256 символов.";
   private static final String ROLE_YOUTUBE = "youtube";
   private static final String MSG_NO_CONNECTION = "Нет связи. Сообщение не отправлено.";
   private static final String PREFIX_ADMIN = "§4§l[ADMIN] ";
   private long lastMessageTime;
   private static final String MSG_SEND_CONFIRM_FAILED = "Не удалось подтвердить отправку сообщения.";
   private static final String ERR_IRC_JOIN_FAILED = "IRC join failed";

   private static String getDisabledMessage() {
      return "Отключено: security cleanup";
   }

   private IrcClient() {
   }

   public static IrcClient getInstance() {
      return new IrcClient();
   }

   private JsonObject createAuthPayload() {
      return null;
   }

   private void connect() {
   }

   public void sendMessage(String var1) {
   }

   public void disconnect() {
   }

   public void tick() {
   }

   private void handleIncomingMessage(IrcClient.IrcSessionContext var1, String var2) {
   }

   private static String postRequest(String var0, String var1, String var2) {
      return "";
   }

   private record IrcPendingMessage(IrcClient.IrcSessionContext context, String text) {
   }

   private record IrcSessionContext(Object world, String name, String uid) {
   }
}
