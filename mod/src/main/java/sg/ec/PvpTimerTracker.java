package sg.ec;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket.Handler;
import net.minecraft.util.StringUtil;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;

public final class PvpTimerTracker {
   private static final Handler BOSS_EVENT_HANDLER = new Handler() {
      public void add(UUID var1, Component var2, float var3, BossBarColor var4, BossBarOverlay var5, boolean var6, boolean var7, boolean var8) {
         String var9 = StringUtil.stripColor(var2.getString()).toLowerCase();
         if (var9.contains("pvp") || var9.contains("у вас осталось")) {
            PvpTimerTracker.pvpBarId = var1;
            PvpTimerTracker.pvpActive = true;
         }
      }

      public void updateName(UUID var1, Component var2) {
         String var3 = StringUtil.stripColor(var2.getString()).toLowerCase();
         boolean var4 = var3.contains("pvp") || var3.contains("у вас осталось");
         if (var1.equals(PvpTimerTracker.pvpBarId)) {
            if (var4) {
               PvpTimerTracker.pvpActive = true;
            } else {
               PvpTimerTracker.reset();
            }
         } else {
            if (var4) {
               PvpTimerTracker.pvpBarId = var1;
               PvpTimerTracker.pvpActive = true;
            }
         }
      }

      public void remove(UUID var1) {
         if (var1.equals(PvpTimerTracker.pvpBarId)) {
            PvpTimerTracker.reset();
         }
      }
   };
   private static boolean pvpActive;
   private static UUID pvpBarId;

   public static void reset() {
      pvpActive = false;
      pvpBarId = null;
   }

   public static boolean isPvpActive() {
      return pvpActive;
   }

   public static void handleBossEvent(ClientboundBossEventPacket var0) {
      var0.dispatch(BOSS_EVENT_HANDLER);
   }

   private PvpTimerTracker() {
   }
}
