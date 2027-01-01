package sg.mx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TotemParticle.Provider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EventBus;
import sg.ec.TotemParticleEvent;

@Mixin(Provider.class)
public class ProviderMixin {
   @Inject(
      method = "createParticle(Lnet/minecraft/core/particles/SimpleParticleType;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/util/RandomSource;)Lnet/minecraft/client/particle/Particle;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void totemParticle(
      SimpleParticleType var1,
      ClientLevel var2,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      RandomSource var15,
      CallbackInfoReturnable<Particle> var16
   ) {
      TotemParticleEvent var17 = new TotemParticleEvent(var3, var5, var7, var9, var11, var13);
      EventBus.post(var17);
      if (var17.isCancelled()) {
         var16.setReturnValue(null);
      }
   }
}
