package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.joml.Vector4f;

public class LogoutSpots extends Module {
   private final Set<UUID> removedPlayerIds;
   private static final String METERS_FORMAT = "%.0fм";
   private final NumberSetting renderDistance;
   private static final String LEFT = " вышел";
   private final BooleanSetting nicknames;
   private final NumberSetting lifetimeMin;
   private static final String LOGOUT_SPOTS = "Logout Spots";
   private final NumberSetting texture;
   private static final long maxTimeConstant = Long.MAX_VALUE;
   private static final int MAX_MISSING_TICKS = 200;
   private static final String GHOST_COLOR = "Цвет госта";
   private static final String LIFETIME_MIN = "Время жизни (мин)";
   private final BooleanSetting ignoreFriends;
   private static final int MAX_SPOT_ENTRIES = 64;
   private static final String GHOST_ON_DISCONNECT = "Гост-модель и ник в точке дисконнекта игрока";
   private static final String TEXTURE = "Текстура";
   private final BooleanSetting distance;
   private static final String IGNORE_FRIENDS = "Игнорировать друзей";
   private final IntSetting ghostColor;
   private final BooleanSetting time2;
   private static final String RENDER_DISTANCE = "Дистанция отрисовки";
   private final BooleanSetting ghostModel;
   private static final String DISTANCE = "Дистанция";
   private static final String SEPARATOR_DOT = " · ";
   private static final String NOTIFICATIONS = "Уведомления";
   private final Map<UUID, LogoutSpots.PlayerTrackState> playerStates;
   private final IntSetting friendColor;
   private final Map<UUID, LogoutSpots.LogoutSpotEntry> spotEntries;
   private static final String FRIEND_COLOR = "Цвет друзей";
   private static final String GHOST_MODEL = "Гост-модель";
   private static final String TIME = "Время";
   private static final String NICKNAMES = "Ники";
   private final BooleanSetting notifications;

   private static EntityRenderState createRenderSnapshot(Player var0) {
      Minecraft var1 = Minecraft.getInstance();
      EntityRenderer var2 = var1.getEntityRenderDispatcher().getRenderer(var0);
      if (var2 == null) {
         return null;
      }

      EntityRenderState var3 = var2.createRenderState();
      var2.extractRenderState(var0, var3, var1.getDeltaTracker().getGameTimeDeltaPartialTick(false));
      return var3;
   }

   public void onHudRender(HudRenderEvent var1) {
      if (this.nicknames.get() && !this.spotEntries.isEmpty() && mc.player != null) {
         GuiGraphicsExtractor var2 = var1.getGraphics();
         AnimatedFont var3 = FontManager.semiboldFont[14];
         double var4 = addLogoutSpot(this.renderDistance.get());
         long var6 = System.currentTimeMillis();

         for (LogoutSpots.LogoutSpotEntry var9 : this.spotEntries.values()) {
            if ((!this.ignoreFriends.get() || !var9.friend) && !(mc.player.distanceToSqr(var9.x, var9.y, var9.z) > var4)) {
               AABB var10 = new AABB(
                  var9.x - var9.width / 2.0, var9.y, var9.z - var9.width / 2.0, var9.x + var9.width / 2.0, var9.y + var9.height, var9.z + var9.width / 2.0
               );
               Vector4f var11 = ProjectionHelper.getAabbScreenBounds(var10);
               if (!(var11.z <= var11.x) && !(var11.w <= var11.y)) {
                  MutableComponent var12 = Component.literal(var9.name)
                     .withStyle(var9.friend ? ChatFormatting.GREEN : ChatFormatting.WHITE)
                     .append(Component.literal(LEFT).withStyle(ChatFormatting.GRAY));
                  if (this.time2.get()) {
                     var12.append(Component.literal(SEPARATOR_DOT).withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.literal(createRenderSnapshot(var6 - var9.time)).withStyle(ChatFormatting.YELLOW));
                  }

                  if (this.distance.get()) {
                     double var13 = Math.sqrt(mc.player.distanceToSqr(var9.x, var9.y, var9.z));
                     var12.append(Component.literal(SEPARATOR_DOT).withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.literal(String.format(METERS_FORMAT, var13)).withStyle(ChatFormatting.AQUA));
                  }

                  int var13_2 = var9.friend ? ColorUtil.rgb(0, 90, 30, 120) : ColorUtil.rgb(0, 0, 0, 120);
                  float var14 = (var11.x + var11.z) / 2.0F;
                  float var15 = var11.y - var3.getLineHeight() - 3.0F;
                  this.createRenderSnapshot(var2, var3, var12, var14, var15, var13_2);
               }
            }
         }
      }
   }

   private void addLogoutSpot(LogoutSpots.PlayerTrackState var1) {
      if (!this.spotEntries.containsKey(var1.uuid)) {
         if (!this.ignoreFriends.get() || !var1.isFriend) {
            if (this.spotEntries.size() >= 64) {
               UUID var2 = null;
               long var3 = maxTimeConstant;

               for (LogoutSpots.LogoutSpotEntry var6 : this.spotEntries.values()) {
                  if (var6.time < var3) {
                     var3 = var6.time;
                     var2 = var6.uuid;
                  }
               }

               if (var2 != null) {
                  this.spotEntries.remove(var2);
               }
            }

            this.spotEntries
               .put(
                  var1.uuid,
                  new LogoutSpots.LogoutSpotEntry(
                     var1.uuid, var1.name, var1.x, var1.y, var1.z, var1.width, var1.height, var1.snapshot, System.currentTimeMillis(), var1.isFriend
                  )
               );
            if (this.notifications.get()) {
               NotificationManager.showRoundedColored(NotificationType.WARNING, var1.name + " вышел");
            }
         }
      }
   }

   private static String createRenderSnapshot(long var0) {
      if (var0 < 1000L) {
         return "сейчас";
      }

      long var2 = var0 / 1000L;
      if (var2 < 60L) {
         return var2 + "с";
      }

      long var4 = var2 / 60L;
      var2 %= 60L;
      if (var4 < 60L) {
         return var2 == 0L ? var4 + "м" : var4 + "м " + var2 + "с";
      }

      long var6 = var4 / 60L;
      var4 %= 60L;
      return var4 == 0L ? var6 + "ч" : var6 + "ч " + var4 + "м";
   }

   private void collectRemovedProfiles(Packet<?> var1) {
      switch (var1) {
         case ClientboundPlayerInfoRemovePacket var4:
            this.removedPlayerIds.addAll(var4.profileIds());
            break;
         case ClientboundBundlePacket var5:
            for (Packet<? super ClientGamePacketListener> var7 : var5.subPackets()) {
               this.collectRemovedProfiles(var7);
            }
            break;
         default:
      }
   }

   private boolean isIgnoredPlayer(Player var1) {
      if (var1 != mc.player && !var1.isSpectator()) {
         AntiBot var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AntiBot.class);
         return var2 != null && var2.isEnabled() && var2.isBot(var1);
      } else {
         return true;
      }
   }

   private void createRenderSnapshot(GuiGraphicsExtractor var1, AnimatedFont var2, Component var3, float var4, float var5, int var6) {
      float var7 = var2.drawString(var3);
      float var8 = var2.getLineHeight();
      float var9 = var4 - var7 / 2.0F;
      RoundedRectShader.drawBlurRectUniformDefault(var9 - 2.0F, var5 - 2.0F, var7 + 4.0F, var8 + 4.0F, 0.0F, var6);
      var2.drawComponent(var1, var3, var9, var5, -1);
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.playerStates.clear();
      this.spotEntries.clear();
      this.removedPlayerIds.clear();
   }

   public LogoutSpots() {
      super(LOGOUT_SPOTS, GHOST_ON_DISCONNECT, Category.Visuals);
      this.ghostModel = new BooleanSetting(GHOST_MODEL, true);
      this.ghostColor = new IntSetting(GHOST_COLOR, true, ColorUtil.rgb(160, 180, 255, 170), this.ghostModel::get);
      this.friendColor = new IntSetting(FRIEND_COLOR, true, ColorUtil.rgb(80, 255, 130, 170), this.ghostModel::get);
      this.texture = new NumberSetting(TEXTURE, 35.0F, 0.0F, 100.0F, 1.0F, this.ghostModel::get);
      this.nicknames = new BooleanSetting(NICKNAMES, true);
      this.time2 = new BooleanSetting(TIME, true, this.nicknames::get);
      this.distance = new BooleanSetting(DISTANCE, true, this.nicknames::get);
      this.lifetimeMin = new NumberSetting(LIFETIME_MIN, 15.0F, 0.0F, 60.0F, 1.0F);
      this.renderDistance = new NumberSetting(RENDER_DISTANCE, 128.0F, 16.0F, 512.0F, 8.0F);
      this.ignoreFriends = new BooleanSetting(IGNORE_FRIENDS, false);
      this.notifications = new BooleanSetting(NOTIFICATIONS, true);
      this.playerStates = new HashMap<>();
      this.spotEntries = new HashMap<>();
      this.removedPlayerIds = ConcurrentHashMap.newKeySet();
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacketDirection);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender);
      this.addSettings(
         this.ghostModel,
         this.ghostColor,
         this.friendColor,
         this.texture,
         this.nicknames,
         this.time2,
         this.distance,
         this.lifetimeMin,
         this.renderDistance,
         this.ignoreFriends,
         this.notifications
      );
   }

   @Override
   public void onDisable() {
      this.playerStates.clear();
      this.spotEntries.clear();
      this.removedPlayerIds.clear();
      super.onDisable();
   }

   public void onWorldRender(WorldRenderEvent var1) {
      if (this.ghostModel.get() && !this.spotEntries.isEmpty() && mc.player != null) {
         List<GlowShader.GlowTarget> var2 = new ArrayList<>();
         List<GlowShader.GlowTarget> var3 = new ArrayList<>();
         double var4 = addLogoutSpot(this.renderDistance.get());

         for (LogoutSpots.LogoutSpotEntry var7 : this.spotEntries.values()) {
            if ((!this.ignoreFriends.get() || !var7.friend) && var7.snapshot != null && !(mc.player.distanceToSqr(var7.x, var7.y, var7.z) > var4)) {
               GlowShader.GlowTarget var8 = new GlowShader.GlowTarget(var7.snapshot, var7.x, var7.y, var7.z, 1.0F);
               if (var7.friend) {
                  var3.add(var8);
               } else {
                  var2.add(var8);
               }
            }
         }

         float var6 = 0.88F + 0.12F * (float)Math.sin(System.currentTimeMillis() / 420.0);
         float var7_2 = this.texture.get() / 100.0F;
         this.addLogoutSpot(var1, var2, this.ghostColor.get(), var6, var7_2);
         this.addLogoutSpot(var1, var3, this.friendColor.get(), var6, var7_2);
      }
   }

   private void addLogoutSpot(WorldRenderEvent var1, List<GlowShader.GlowTarget> var2, int var3, float var4, float var5) {
      if (!var2.isEmpty()) {
         GlowShader var6 = GlowShader.INSTANCE;
         var6.getOrthoMatrix(var2);
         var6.prepareUniforms(var1.getModelViewMatrix());
         var6.renderSmokeGradient(var3, ColorUtil.parseHex(var3, 0.35F), var4, var5, 0.0F, 1.5F);
         var6.invalidateSmoke();
      }
   }

   private static double addLogoutSpot(float var0) {
      return (double)var0 * var0;
   }

   private LogoutSpots.PlayerTrackState addLogoutSpot(Player var1) {
      ClientPacketListener var2 = mc.getConnection();
      LogoutSpots.PlayerTrackState var3 = this.playerStates.get(var1.getUUID());
      boolean var4 = var3 != null && var3.inPlayerList || var2 != null && var2.getPlayerInfo(var1.getUUID()) != null;
      return new LogoutSpots.PlayerTrackState(
         var1.getUUID(),
         var1.getGameProfile().name(),
         var1.getX(),
         var1.getY(),
         var1.getZ(),
         var1.getBbWidth(),
         var1.getBbHeight(),
         createRenderSnapshot(var1),
         var4,
         isFriend(var1.getName().getString()),
         0
      );
   }

   private void removeExpiredSpots() {
      float var1 = this.lifetimeMin.get();
      if (!(var1 <= 0.0F) && !this.spotEntries.isEmpty()) {
         long var2 = (long)(var1 * 60000.0F);
         long var4 = System.currentTimeMillis();
         this.spotEntries.values().removeIf(var4x -> var4 - var4x.time >= var2);
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         Map<UUID, Player> var2 = new HashMap<>();

         for (Player var4_2 : mc.level.players()) {
            if (!this.isIgnoredPlayer(var4_2)) {
               var2.put(var4_2.getUUID(), var4_2);
               this.playerStates.put(var4_2.getUUID(), this.addLogoutSpot(var4_2));
               this.spotEntries.remove(var4_2.getUUID());
            }
         }

         if (!this.removedPlayerIds.isEmpty()) {
            for (UUID var4_3 : this.removedPlayerIds) {
               if (!mc.player.getUUID().equals(var4_3) && !var2.containsKey(var4_3)) {
                  LogoutSpots.PlayerTrackState var5_2 = this.playerStates.remove(var4_3);
                  if (var5_2 != null && var5_2.inPlayerList) {
                     this.addLogoutSpot(var5_2);
                  }
               }
            }

            this.removedPlayerIds.clear();
         }

         ClientPacketListener var3 = mc.getConnection();
         Iterator<Entry<UUID, LogoutSpots.PlayerTrackState>> var4 = this.playerStates.entrySet().iterator();

         while (var4.hasNext()) {
            Entry<UUID, LogoutSpots.PlayerTrackState> var5 = var4.next();
            if (!var2.containsKey(var5.getKey())) {
               LogoutSpots.PlayerTrackState var6 = var5.getValue();
               var6.missingTicks++;
               boolean var7 = var3 != null && var3.getPlayerInfo(var6.uuid) != null;
               if (var7) {
                  if (var6.missingTicks >= 200) {
                     var4.remove();
                  }
               } else {
                  if (var6.inPlayerList) {
                     this.addLogoutSpot(var6);
                  }

                  var4.remove();
               }
            }
         }

         this.removeExpiredSpots();
      }
   }

   private static boolean isFriend(String var0) {
      return DeepSeekClient.getInstance().getFriendManager().isFriend(var0);
   }

   public void onPacketDirection(PacketDirectionEvent var1) {
      if (var1.isReceive()) {
         this.collectRemovedProfiles(var1.getPacket());
      }
   }

   private record LogoutSpotEntry(
      UUID uuid, String name, double x, double y, double z, float width, float height, EntityRenderState snapshot, long time, boolean friend
   ) {
   }

   private static final class PlayerTrackState {
      private final double x;
      private final String name;
      private final boolean isFriend;
      private final EntityRenderState snapshot;
      private final double z;
      private int missingTicks;
      private final double y;
      private final float width;
      private final float height;
      private final boolean inPlayerList;
      private final UUID uuid;

      private PlayerTrackState(
         UUID var1,
         String var2,
         double var3,
         double var5,
         double var7,
         float var9,
         float var10,
         EntityRenderState var11,
         boolean var12,
         boolean var13,
         int var14
      ) {
         this.uuid = var1;
         this.name = var2;
         this.x = var3;
         this.y = var5;
         this.z = var7;
         this.width = var9;
         this.height = var10;
         this.snapshot = var11;
         this.inPlayerList = var12;
         this.isFriend = var13;
         this.missingTicks = var14;
      }
   }
}
