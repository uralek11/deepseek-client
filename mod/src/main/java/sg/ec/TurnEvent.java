package sg.ec;

import net.minecraft.world.phys.Vec2;

public class TurnEvent extends CancellableEvent {
   public Vec2 rotation;

   public TurnEvent(Vec2 var1) {
      this.rotation = var1;
   }
}
