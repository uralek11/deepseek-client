package sg.ec;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public final class ItemInteractionEvent extends CancellableEvent {
   public final ItemInteractionEvent.ItemUsePhase itemUsePhase;
   public final Player player;
   public final InteractionHand hand;

   public ItemInteractionEvent(Player var1, InteractionHand var2, ItemInteractionEvent.ItemUsePhase var3) {
      this.player = var1;
      this.hand = var2;
      this.itemUsePhase = var3;
   }

   public enum ItemUsePhase {
      USE,
      RELEASE;
   }
}
