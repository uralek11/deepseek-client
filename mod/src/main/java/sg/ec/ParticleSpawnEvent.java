package sg.ec;

import net.minecraft.core.particles.ParticleOptions;

public class ParticleSpawnEvent extends CancellableEvent {
   private final double velocityY;
   private final double velocityX;
   private final double posX;
   private final double posZ;
   private final double velocityZ;
   private final double posY;
   private final ParticleOptions particleOptions;

   public double getVelocityY() {
      return this.velocityY;
   }

   public double getPosY() {
      return this.posY;
   }

   public double getVelocityZ() {
      return this.velocityZ;
   }

   public ParticleOptions getParticleOptions() {
      return this.particleOptions;
   }

   public ParticleSpawnEvent(ParticleOptions var1, double var2, double var4, double var6, double var8, double var10, double var12) {
      this.particleOptions = var1;
      this.posX = var2;
      this.posY = var4;
      this.posZ = var6;
      this.velocityX = var8;
      this.velocityY = var10;
      this.velocityZ = var12;
   }

   public double getVelocityX() {
      return this.velocityX;
   }

   public double getPosZ() {
      return this.posZ;
   }

   public double getPosX() {
      return this.posX;
   }
}
