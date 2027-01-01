package sg.ec;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.world.phys.Vec3;

public class LeaveTracker extends Module {
   private final BooleanSetting reportReturn;
   private final Map<UUID, String> playerNames;
   private static final String LEFT_WITH_COORDS = "%s вышел: %d %d %d";
   private static final String REPORT_PLAYER_LEAVE_COORDS = "Сообщает о выходе игроков и их последних координатах";
   private static final String RETURNED = "%s вернулся";
   private final ConcurrentLinkedQueue<UUID> pendingLeftPlayers;
   private static final String REPORT_RETURN = "Сообщать о возвращении";
   private final Map<UUID, LeaveTracker.TrackedPlayer> trackedPlayers;
   private static final String LEAVE_TRACKER = "Leave Tracker";

   private void resetState() {
      this.trackedPlayers.clear();
      this.playerNames.clear();
      this.pendingLeftPlayers.clear();
   }

   public void onPacketDirection(PacketDirectionEvent var1) {
      if (var1.isReceive()) {
         this.trackPacket(var1.getPacket());
      }
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.resetState();
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.getConnection() != null) {
         UUID var2;
         while ((var2 = this.pendingLeftPlayers.poll()) != null) {
            LeaveTracker.TrackedPlayer var3 = this.trackedPlayers.remove(var2);
            if (var3 != null && !var2.equals(mc.player.getUUID())) {
               BlockPos var4 = BlockPos.containing(var3.pos());
               ChatUtil.sendPrefixedMessage(LEFT_WITH_COORDS, var3.name(), var4.getX(), var4.getY(), var4.getZ());
               this.playerNames.put(var2, var3.name());
            }
         }

         for (AbstractClientPlayer var4_2 : mc.level.players()) {
            if (var4_2 != mc.player && mc.getConnection().getPlayerInfo(var4_2.getUUID()) != null) {
               String var5 = this.playerNames.remove(var4_2.getUUID());
               if (var5 != null && this.reportReturn.get()) {
                  ChatUtil.sendPrefixedMessage(RETURNED, var5);
               }

               this.trackedPlayers.put(var4_2.getUUID(), new LeaveTracker.TrackedPlayer(var4_2.getName().getString(), var4_2.position(), mc.player.tickCount));
            }
         }

         this.trackedPlayers.values().removeIf(var0 -> mc.player.tickCount - var0.tick() > 12000);
         if (this.playerNames.size() > 256) {
            this.playerNames.clear();
         }
      } else {
         this.resetState();
      }
   }

   private void trackPacket(Packet<?> var1) {
      if (var1 instanceof ClientboundPlayerInfoRemovePacket var2) {
         this.pendingLeftPlayers.addAll(var2.profileIds());
      } else if (var1 instanceof ClientboundBundlePacket var3) {
         for (Packet<? super ClientGamePacketListener> var5 : var3.subPackets()) {
            this.trackPacket(var5);
         }
      }
   }

   public LeaveTracker() {
      super(LEAVE_TRACKER, REPORT_PLAYER_LEAVE_COORDS, Category.Miscellaneous);
      this.reportReturn = new BooleanSetting(REPORT_RETURN, true);
      this.trackedPlayers = new HashMap<>();
      this.playerNames = new HashMap<>();
      this.pendingLeftPlayers = new ConcurrentLinkedQueue<>();
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacketDirection);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.reportReturn);
   }

   @Override
   public void onDisable() {
      this.resetState();
      super.onDisable();
   }

   private record TrackedPlayer(String name, Vec3 pos, int tick) {
   }
}
