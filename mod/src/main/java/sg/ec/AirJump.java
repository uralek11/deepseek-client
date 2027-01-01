package sg.ec;

import net.minecraft.world.phys.Vec3;

public class AirJump extends Module {
   private static final String AIR_JUMP = "Air Jump";
   private static final String AIR_JUMP_DESCRIPTION = "Дополнительный прыжок в воздухе по нажатию пробела";
   private boolean jumpKeyWasDown;

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         boolean var2 = mc.options.keyJump.isDown();
         if (var2 && !this.jumpKeyWasDown) {
            if (mc.player.onGround()) {
               mc.player.jumpFromGround();
            } else {
               Vec3 var3 = mc.player.getDeltaMovement();
               mc.player.setDeltaMovement(var3.x, 0.42, var3.z);
            }
         }

         this.jumpKeyWasDown = var2;
      }
   }

   public AirJump() {
      super(AIR_JUMP, AIR_JUMP_DESCRIPTION, Category.Movement);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
   }
}
