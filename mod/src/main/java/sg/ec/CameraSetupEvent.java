package sg.ec;

import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class CameraSetupEvent extends CancellableEvent {
   private Vec3 position;
   private Vec2 rotation;

   public void setPosition(Vec3 var1) {
      this.position = var1;
   }

   public Vec2 getRotation() {
      return this.rotation;
   }

   public void setRotation(Vec2 var1) {
      this.rotation = var1;
   }

   public Vec3 getPosition() {
      return this.position;
   }
}
