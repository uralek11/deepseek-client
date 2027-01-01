package sg.ec;

import net.minecraft.resources.Identifier;

public class HotbarBackgroundEvent extends CancellableEvent {
   private final Identifier sprite;

   public HotbarBackgroundEvent(Identifier var1) {
      this.sprite = var1;
   }

   public Identifier getSprite() {
      return this.sprite;
   }
}
