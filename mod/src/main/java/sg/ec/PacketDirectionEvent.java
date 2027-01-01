package sg.ec;

import net.minecraft.network.protocol.Packet;

public class PacketDirectionEvent extends CancellableEvent {
   private final Packet<?> packet;
   private final PacketDirectionEvent.PacketFlow direction;

   public boolean isSend() {
      return this.direction == PacketDirectionEvent.PacketFlow.SEND;
   }

   @Override
   public String toString() {
      return "EventPacket(packet=" + this.getPacket() + ", packetType=" + this.getDirection() + ")";
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = super.hashCode();
      Object var3 = this.getPacket();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getDirection();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof PacketDirectionEvent;
   }

   public PacketDirectionEvent(Packet<?> var1, PacketDirectionEvent.PacketFlow var2) {
      this.packet = var1;
      this.direction = var2;
   }

   public Packet<?> getPacket() {
      return this.packet;
   }

   public PacketDirectionEvent.PacketFlow getDirection() {
      return this.direction;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof PacketDirectionEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else if (!super.equals(var1)) {
         return false;
      } else {
         Object var3 = this.getPacket();
         Object var4 = var2.getPacket();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getDirection();
            Object var6 = var2.getDirection();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }

   public boolean isReceive() {
      return this.direction == PacketDirectionEvent.PacketFlow.RECEIVE;
   }

   public enum PacketFlow {
      RECEIVE,
      SEND;
   }
}
