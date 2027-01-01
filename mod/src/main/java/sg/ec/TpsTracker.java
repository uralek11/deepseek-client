package sg.ec;

import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.util.Mth;

public class TpsTracker {
   private long lastPacketTime = System.nanoTime();
   private static float tps = 20.0F;
   private static float tpsOffset = 0.0F;
   private static final float DEFAULT_TPS = 20.0F;

   public static float getTpsOffset() {
      return tpsOffset;
   }

   public void onPacketDirection(PacketDirectionEvent var1) {
      if (var1.isReceive()) {
         if (var1.getPacket() instanceof ClientboundSetTimePacket) {
            this.updateTps();
         }
      }
   }

   private void updateTps() {
      long var1 = System.nanoTime();
      long var3 = var1 - this.lastPacketTime;
      if (var3 <= 0L) {
         this.lastPacketTime = var1;
      } else {
         float var5 = 20.0F * (1.0E9F / (float)var3);
         float var6 = Mth.clamp(var5, 0.0F, 20.0F);
         tps = Math.round(var6 * 2.0F) / 2.0F;
         tpsOffset = var6 - 20.0F;
         this.lastPacketTime = var1;
      }
   }

   public TpsTracker() {
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacketDirection);
   }

   public static float getTps() {
      return tps;
   }
}
