package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class PlaySoundEvent extends CancellableEvent {
   private final float volume;
   private final SoundEvent soundEvent;
   private final boolean distanceDelay;
   private final BlockPos pos;
   private final SoundSource source;
   private final float pitch;

   public SoundSource getSource() {
      return this.source;
   }

   public SoundEvent getSound() {
      return this.soundEvent;
   }

   public PlaySoundEvent(BlockPos var1, SoundEvent var2, SoundSource var3, float var4, float var5, boolean var6) {
      this.pos = var1;
      this.soundEvent = var2;
      this.source = var3;
      this.volume = var4;
      this.pitch = var5;
      this.distanceDelay = var6;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public boolean isDistanceDelay() {
      return this.distanceDelay;
   }

   public float getVolume() {
      return this.volume;
   }

   public float getPitch() {
      return this.pitch;
   }
}
