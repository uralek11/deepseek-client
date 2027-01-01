package sg.ec;

import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import net.minecraft.client.CameraType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class PartyManager implements MinecraftAccess {
   private volatile List<PartyManager.PartyPoseSession> pairSessions;
   private static final String MSG_CONNECTING_TO_SERVER = "подключение к серверу";
   private static final String KEY_FEATURES = "features";
   private final Set<String> knownMembers = null;
   private static final String MSG_INVALID_AUTH_CHALLENGE = "некорректный challenge авторизации";
   private static final String POSE_SPHINX = "sphinx";
   private static final String KEY_LABEL = "label";
   private static final String KEY_PARTY_INVITES = "party_invites";
   private static final String KEY_MEMBERS = "members";
   private static final String KEY_X = "x";
   private static final String KEY_MARKERS = "markers";
   private static final String KEY_WORLD = "world";
   private static final String KEY_PROTOCOL = "protocol";
   private static final String KEY_ANCHOR = "anchor";
   private volatile PartyIdentity identity;
   private static final String KEY_COSMETICS = "cosmetics";
   private static final String DASH_SEPARATOR = "-";
   private static final String KEY_INVITES = "invites";
   private static final String MODE_GRIEF = "grief";
   private static final String KEY_OWNER = "owner";
   private static final String KEY_SERVER_TIME = "serverTime";
   private static final String POSE_MANTIS = "mantis";
   private static final String POSE_X_MARK = "x_mark";
   private static final String KEY_PLAYERS = "players";
   private static final double POSE_OFFSET_0045 = 0.045;
   private static final String STATUS_CONNECTING = "выполняется подключение";
   private volatile List<PartyManager.PartyMember> members;
   private static final String POSE_NAME_CORKSCREW = "Штопор";
   private static final String POSE_CLASSIC = "classic";
   private static final String ACTION_SEX_REQUEST = "sex_request";
   private static final String KEY_EVENT = "event";
   private static final double POSE_OFFSET_0350 = 0.35;
   private static final String KEY_PUBLIC_KEY = "publicKey";
   private volatile boolean enabled;
   private static final String MODE_ANARCHY = "anarchy";
   private long lastSyncAt;
   private static final String KEY_CHALLENGE = "challenge";
   private static final String KEY_PLAYER = "player";
   private static final String ACTION_SEX_DECLINE = "sex_decline";
   private static final String CONFIG_KEY_SEX_POSES = "party_sex_poses_v1";
   private static final String KEY_TYPE = "type";
   private static final String REGEX_SHA256_HEX = "[0-9a-f]{64}";
   private static final String KEY_ONLINE_PLAYERS = "online_players";
   private volatile PartyManager.PartyConnectionState connectionState;
   private static final String HEADER_PARTY_NETWORK = "DeepSeek-Party-Network";
   private static final String ACTION_PARTY_STATE = "party_state";
   private static final String POSE_REVERSE_RIDER = "reverse_rider";
   private static final String KEY_UUID = "uuid";
   private static final long HEARTBEAT_INTERVAL_MS = 30000L;
   private static final String KEY_PARTY = "party";
   private long lastHeartbeatAt;
   private volatile List<PartyManager.PartyInvite> invites;
   private static final String POSE_NAME_SPHINX = "Сфинкс";
   private static final String KEY_ID = "id";
   private static final String KEY_SIGNATURE = "signature";
   private static final String POSE_PRETZEL = "pretzel";
   private static final double POSE_OFFSET_0060 = 0.06;
   private static final String POSE_STANDING = "standing";
   private static final String POSE_CHAIR = "chair";
   private static final String MSG_AUTH_FAILED = "Party authentication failed";
   private static final double HALF_TURN_RADIANS = Math.PI;
   private static final String REGEX_PLAYER_NAME = "[A-Za-z0-9_]{3,16}";
   private static final String POSE_VERTICAL_LOTUS = "vertical_lotus";
   private static final double POSE_OFFSET_0025 = 0.025;
   private static final String MSG_IDENTITY_FAILED = "Party identity failed";
   private static final double POSE_OFFSET_0018 = 0.018;
   private JsonObject jsonObject;
   private volatile String string;
   private static final String KEY_MODE_NUMBER = "modeNumber";
   private static final String KEY_POSE = "pose";
   private static final double POSE_RANGE_12 = 12.0;
   private static final String POSE_NAME_WHEELBARROW = "Тачка";
   private static final String MSG_PROFILE_MISMATCH = "сервер вернул другой Party-профиль";
   private static final String KEY_ENDS_AT = "endsAt";
   private boolean authenticating;
   private long lastAuthAt;
   private static final String KEY_TOP = "top";
   private static final String POSE_SEESAW = "seesaw";
   private static final String POSE_NAME_CLASSIC = "Классическая";
   private static final double POSE_MAX_OFFSET_VALUE = 65535.0;
   private static final String POSE_WHEELBARROW = "wheelbarrow";
   private static final String POSE_NAME_VERTICAL_LOTUS = "Вертикальный лотос";
   private static final String KEY_USERNAME = "username";
   private static final String ACTION_KICK = "kick";
   private static final String KEY_BOTTOM = "bottom";
   private static final String POSE_NAME_RIDER = "Наездница";
   private boolean disposed;
   private static final String HEADER_PARTY_SEND = "DeepSeek-Party-Send";
   private static final String REGEX_SHORT_HEX_ID = "[0-9a-f]{12}";
   private static final String KEY_LOCATION = "location";
   private static final String KEY_NAME = "name";
   private int retryCount;
   private static final long SESSION_TTL_MS = 60000L;
   private static final String KEY_Y = "y";
   private static final String KEY_SIDE = "side";
   private static final String POSE_LOTUS = "lotus";
   private static final String ACTION_DISBAND = "disband";
   private volatile long serverTimeOffset;
   private volatile List<String> onlinePlayers;
   private static final String POSE_NAME_WATERFALL = "Водопад";
   private static final String MSG_PARTY_DISABLED = "Party disabled";
   private static final long RETRY_DELAY_MS = 250L;
   private static final String POSE_CORKSCREW = "corkscrew";
   private static final String KEY_CAPABILITIES = "capabilities";
   private static final String MSG_CONNECT_REJECTED = "сервер отклонил подключение";
   private static final double POSE_OFFSET_0070 = 0.07;
   private static final String DEFAULT_MODE_NUMBER = "0";
   private static final int REQUEST_TIMEOUT_MS = 1000;
   private static final long AUTH_TIMEOUT_MS = 2500L;
   private static final long SYNC_INTERVAL_MS = 60000L;
   private static final String ACTION_AUTH_CHALLENGE = "auth_challenge";
   private static final String POSE_WATERFALL = "waterfall";
   private static final String KEY_ANIMATIONS = "animations";
   private static final String ACTION_INVITE = "invite";
   private static final String KEY_SHARING = "sharing";
   private CameraType savedCameraType;
   private static final String KEY_PROFILE_LOGIN = "profileLogin";
   private static final String KEY_MESSAGE = "message";
   private static final double POSE_SCALE_FACTOR_2 = 2.0;
   private static final double POSE_OFFSET_0080 = 0.08;
   private static final String REGEX_PROFILE_UID = "(?:0|[1-9][0-9]{0,9}|[0-9a-fA-F]{32})";
   private static final String KEY_METHOD = "method";
   private static final String MSG_NO_CONNECTION = "нет соединения";
   private String sessionToken;
   private static final String KEY_Z = "z";
   private static final String MSG_EXPECTED_JSON_OBJECT = "ожидался JSON-объект";
   private static final String POSE_SCISSORS = "scissors";
   private static final String POSE_BRIDGE = "bridge";
   private static final String POSE_NAME_CHAIR = "Стул";
   private static final String ACTION_HELLO = "hello";
   private static final String CONFIG_KEY_COSMETICS = "party_cosmetics_v1";
   private static final String KEY_SERVER = "server";
   private static final int POSE_MAX_OFFSET_VALUE_INT = 65535;
   private static final String POSE_RIDER = "rider";
   private static final String KEY_OFFLINE_ED25519 = "offline_ed25519";
   private static final String POSE_NAME_PRETZEL = "Крендель";
   private volatile String currentWorld;
   private static final String KEY_MODE = "mode";
   private static final String MSG_MODULE_DISABLED = "модуль Party выключен";
   public static final String DISABLED_RESPONSE = null;
   private PartyManager.PartyPoseSession localSession;
   private static final String POSE_NAME_REVERSE_RIDER = "Обратная наездница";
   private static final String ACTION_UNMARK = "unmark";
   private static final String MSG_PROFILE_UPDATED = "Party profile updated";
   private static final int POSE_PARTICIPANT_COUNT = 2;
   private static final String KEY_CREATED_AT = "createdAt";
   private long lastPingAt;
   private volatile String lastErrorMessage;
   private static final String KEY_IDENTITY = "identity";
   private static final String POSE_NAME_LOTUS = "Лотос";
   private static final String ACTION_ACCEPT = "accept";
   private static final String POSE_NAME_X_MARK = "X-позиция";
   private boolean syncPending;
   private static final String POSE_SPOONS = "spoons";
   private static final String KEY_ERROR = "error";
   private static final String CONFIG_KEY_SEX = "party_sex_v1";
   private static final String KEY_ACTION = "action";
   private static final String MSG_CHECKING_OFFLINE_PROFILE = "проверяется offline-профиль Party";
   private static final String ACTION_CREATE = "create";
   private static final String KEY_PARTY_ACTION = "party_action";
   private static final String POSE_NAME_BRIDGE = "Мост";
   private static final long PING_INTERVAL_MS = 5000L;
   private static final String STATUS_CONNECTED = "connected";
   private static final String ACTION_AUTH_RESPONSE = "auth_response";
   private static final String POSE_NAME_SIDE = "На боку";
   private static final String MSG_INVALID_SERVER_RESPONSE = "сервер прислал некорректный ответ";
   private static final String POSE_BUTTERFLY = "butterfly";
   private static final float PARTNER_YAW_DEGREES = 90.0F;
   private static final long AUTH_RETRY_DELAY_MS = 500L;
   private final ExecutorService networkExecutor = null;
   private static final String ACTION_DECLINE = "decline";
   private static final String ACTION_SEX_STOP = "sex_stop";
   private final ExecutorService ioExecutor = null;
   private static final String POSE_NAME_SPOONS = "Ложки";
   private static final String POSE_NAME_STANDING = "Стоя";
   private static final String ACTION_MARK = "mark";
   private static final String KEY_PROFILE_UID = "profileUid";
   private static final long FAST_TICK_INTERVAL_MS = 1000L;
   private volatile List<PartyManager.PartyMarker> markers;
   private static final String KEY_EXPIRES_AT = "expiresAt";
   private static final String POSE_NAME_SEESAW = "Качели";
   private static final long POLL_INTERVAL_MS = 500L;
   private static final double POSE_RANGE_40 = 40.0;
   private static final String ACTION_LEAVE = "leave";
   private static final String KEY_RESULT = "result";
   private static final String POSE_NAME_SCISSORS = "Ножницы";
   private static final String MSG_RESPONSE_RECEIVED = "Ответ Party получен";
   private static final String MSG_CONNECTED_TO_PARTY = "Подключено к Party";
   private static final String KEY_STARTED_AT = "startedAt";
   private static final String MODE_REALLYWORLD = "reallyworld";
   private static final String KEY_UPDATED_AT = "updatedAt";
   private volatile String unavailableReason;
   private volatile String string2;
   private static final String POSE_NAME_MANTIS = "Богомол";
   private static final String KEY_MARKER_ID = "markerId";
   private static final double POSE_OFFSET_0150 = 0.15;
   private static final String POSE_NAME_BUTTERFLY = "Бабочка";
   private static final String ACTION_SEX_ACCEPT = "sex_accept";
   private static final double POSE_OFFSET_0180 = 0.18;
   private static final String POSE_NAME_MARKER = "Метка";
   private static final String MSG_OFFLINE_KEY_NOT_LOADED = "offline-ключ не загружен";

   private String disabledReason() {
      return "Отключено: security cleanup";
   }

   private PartyManager.PoseRenderOffset computePoseOffset(Player var1, String var2, String var3, String var4, String var5) {
      return null;
   }

   public boolean isSelf(String var1) {
      return false;
   }

   public boolean isPlayerNearby(String var1) {
      return false;
   }

   public List<PartyManager.PartyMember> getMembers() {
      return List.of();
   }

   public boolean isPartyMember(Player var1) {
      return false;
   }

   public boolean declineInvite(String var1) {
      return false;
   }

   public boolean computePoseOffset(PartyManager.PartyMember var1) {
      return false;
   }

   public String getMembersHeader() {
      return "Отключено: security cleanup";
   }

   public String getUnavailableReason() {
      return "Отключено: security cleanup";
   }

   private void connect() {
   }

   public String getCurrentWorld() {
      return "Отключено: security cleanup";
   }

   private void computePoseOffset(PartyManager.PartyPoseSession var1) {
   }

   private boolean computePoseOffset(String var1, String var2, String var3) {
      return false;
   }

   public synchronized void onEnable() {
   }

   private static String normalizeName(String var0) {
      return "";
   }

   public boolean isInParty() {
      return false;
   }

   private static boolean namesMatch(String var0, String var1) {
      return false;
   }

   public boolean kickMember(String var1) {
      return false;
   }

   private long now() {
      return 0L;
   }

   public synchronized void onDisable() {
   }

   public String getActivePoseName(String var1) {
      return "";
   }

   private void handleMembers(JsonObject var1) {
   }

   private synchronized void ensureConnected() {
   }

   public boolean sendPartyInvite(String var1) {
      return false;
   }

   public boolean leaveParty() {
      return false;
   }

   private void namesMatch(long var1) {
   }

   public void getMembers(boolean var1) {
   }

   private static String staticDisabledMessage() {
      return "Отключено: security cleanup";
   }

   public List<String> getOnlinePlayers() {
      return List.of();
   }

   private void heartbeat() {
   }

   private void computePoseOffset(long var1, String var3, boolean var4) {
   }

   private static String computePoseOffset(Throwable var0) {
      return "";
   }

   public boolean stopSex() {
      return false;
   }

   public boolean disbandParty() {
      return false;
   }

   public PartyManager.PartyPoseAnimation computePoseOffset(int var1) {
      return null;
   }

   private synchronized void computePoseOffset(long var1) {
   }

   private Player findPlayer(String var1, String var2) {
      return null;
   }

   private void namesMatch(JsonObject var1) {
   }

   private static PartyManager.PartyEndpoint resolveServerInfo() {
      return null;
   }

   public String getPartyId() {
      return "Отключено: security cleanup";
   }

   public boolean createParty() {
      return false;
   }

   private static boolean computePoseOffset(String var0, String var1, String var2, String var3) {
      return false;
   }

   public boolean acceptSexRequest(String var1) {
      return false;
   }

   private void closeConnection() {
   }

   private static String computePoseOffset(JsonObject var0, String var1, String var2) {
      return "";
   }

   private static int computePoseOffset(JsonObject var0, String var1, int var2) {
      return 0;
   }

   public void onWorldLoad() {
   }

   public boolean acceptInvite(String var1) {
      return false;
   }

   private void sendHello() {
   }

   private void getOnlinePlayers(JsonObject var1) {
   }

   public boolean computePoseOffset(String var1, String var2, double var3, double var5, double var7) {
      return false;
   }

   public static String normalizeWorld(String var0) {
      return "";
   }

   private void handleRawMessage(String var1) {
   }

   private static JsonObject parseJson(String var0) {
      return null;
   }

   private static String sanitizeLabel(String var0) {
      return "";
   }

   private static double getDouble(JsonObject var0, String var1) {
      return 0.0;
   }

   public boolean sendSexRequest(String var1, String var2) {
      return false;
   }

   public List<PartyManager.PartyMarker> getMarkers() {
      return List.of();
   }

   public boolean isAvailable() {
      return false;
   }

   private static long getLong(JsonObject var0, String var1) {
      return 0L;
   }

   public Map<CosmeticCategory, Integer> getPlayerCosmetics(Player var1) {
      return Map.of();
   }

   public boolean declineSexRequest(String var1) {
      return false;
   }

   private void authenticate() {
   }

   private static boolean computePoseOffset(JsonObject var0, String var1, boolean var2) {
      return false;
   }

   public boolean getPartyId(String var1) {
      return false;
   }

   private static String normalizeUuid(String var0) {
      return "";
   }

   public List<PartyManager.PartyInvite> getPendingInvites() {
      return List.of();
   }

   private boolean handlePoseState(JsonObject var1) {
      return false;
   }

   private enum PartyConnectionState {
      DISCONNECTED,
      CONNECTING,
      AUTHENTICATING,
      CONNECTED;
   }

   private record PartyEndpoint(String address, String mode, int number) {
   }

   public record PartyInvite(String player, long expiresAt) {
   }

   public record PartyMarker(String id, String owner, String label, String world, double x, double y, double z, long createdAt) {
   }

   public record PartyMember(
      String uuid,
      String name,
      boolean owner,
      boolean sharing,
      String world,
      String server,
      String mode,
      int modeNumber,
      double x,
      double y,
      double z,
      long updatedAt,
      Map<CosmeticCategory, Integer> cosmetics
   ) {
   }

   public record PartyPoseAnimation(
      PartyManager.PartyPoseRole role,
      String pose,
      long startedAt,
      long endsAt,
      double renderOffsetX,
      double renderOffsetY,
      double renderOffsetZ,
      float partnerYaw
   ) {
   }

   public enum PartyPoseRole {
      TOP,
      BOTTOM;
   }

   public record PartyPoseSession(
      String id,
      String topUuid,
      String topName,
      String bottomUuid,
      String bottomName,
      String anchorUuid,
      String anchorName,
      String pose,
      long startedAt,
      long endsAt
   ) {
   }

   private record PoseRenderOffset(Vec3 renderOffset, float partnerYaw) {
      private static final PartyManager.PoseRenderOffset NONE = new PartyManager.PoseRenderOffset(Vec3.ZERO, Float.NaN);
   }
}
