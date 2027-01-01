package sg.ec;

import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket.Action;

public class SRPSpoof extends Module {
   private static final String SRPSPOOF = "SRPSpoof";
   private static final String AUTO_ACCEPT_RESOURCE_PACK = "Автоматически принимает ресурс-пак сервера без загрузки";

   public void onPacketDirection(PacketDirectionEvent var1) {
      if (var1.isReceive() && var1.getPacket() instanceof ClientboundResourcePackPushPacket var2) {
         if (mc.getConnection() != null) {
            mc.getConnection().send(new ServerboundResourcePackPacket(var2.id(), Action.ACCEPTED));
            mc.getConnection().send(new ServerboundResourcePackPacket(var2.id(), Action.SUCCESSFULLY_LOADED));
            var1.setCancelled(true);
         }
      }
   }

   public SRPSpoof() {
      super(SRPSPOOF, AUTO_ACCEPT_RESOURCE_PACK, Category.Miscellaneous);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacketDirection);
   }
}
