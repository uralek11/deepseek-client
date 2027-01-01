package sg.ec;

import net.minecraft.network.protocol.Packet;

public class ClientPacketEvent extends CancellableEvent {
   private final Packet<?> packet;
   private final int entityId;

   public ClientPacketEvent(Packet<?> var1, int var2) {
      this.packet = var1;
      this.entityId = var2;
   }

   public Packet<?> getPacket() {
      return this.packet;
   }

   public int getEntityId() {
      return this.entityId;
   }
}
