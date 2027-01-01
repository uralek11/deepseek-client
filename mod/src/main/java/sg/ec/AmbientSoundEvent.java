package sg.ec;

import net.minecraft.world.attribute.AmbientSounds;

public class AmbientSoundEvent extends Event {
   private AmbientSounds ambientSounds;

   public AmbientSounds getAmbientSounds() {
      return this.ambientSounds;
   }

   public void getAmbientSounds(AmbientSounds var1) {
      this.ambientSounds = var1;
   }

   public AmbientSoundEvent(AmbientSounds var1) {
      this.ambientSounds = var1;
   }
}
