package sg.ec;

import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;

public class InventoryPlus extends Module {
   private static final String BLOCK_CONTAINER_CLOSE = "Блокирует пакеты закрытия контейнера на сервере";
   private static final String INVENTORY_PLUS = "Inventory Plus";

   public InventoryPlus() {
      super(INVENTORY_PLUS, BLOCK_CONTAINER_CLOSE, Category.Miscellaneous);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::cancelContainerClose);
   }

   public void cancelContainerClose(PacketDirectionEvent var1) {
      if (mc.player != null) {
         if (var1.getPacket() instanceof ServerboundContainerClosePacket) {
            var1.setCancelled(true);
         }
      }
   }
}
