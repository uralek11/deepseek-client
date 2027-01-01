package sg.ec;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;

public class Velocity extends Module {
   private static final String NO_KNOCKBACK = "Убирает откидывание от ударов";
   private static final String VELOCITY = "Velocity";

   public Velocity() {
      super(VELOCITY, NO_KNOCKBACK, Category.Combat);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::cancelKnockback);
   }

   public void cancelKnockback(PacketDirectionEvent var1) {
      if (mc.player != null && var1.isReceive()) {
         if (var1.getPacket() instanceof ClientboundSetEntityMotionPacket var2 && var2.id() == mc.player.getId()) {
            var1.setCancelled(true);
         }
      }
   }
}
