package sg.mx;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.BlockUpdateEvent;
import sg.ec.EventBus;
import sg.ec.ParticleSpawnEvent;
import sg.ec.PlaySoundEvent;
import sg.ec.ProjectileSpawnEvent;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
   @WrapWithCondition(
      method = "tickWeatherEffects",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
   )
   private boolean dispatchWeatherParticle(
      ClientLevel var1, ParticleOptions var2, double var3, double var5, double var7, double var9, double var11, double var13
   ) {
      ParticleSpawnEvent var15 = new ParticleSpawnEvent(var2, var3, var5, var7, var9, var11, var13);
      EventBus.post(var15);
      return !var15.isCancelled();
   }

   @WrapWithCondition(
      method = "tickWeatherEffects",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;playLocalSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"
      )
   )
   private boolean dispatchWeatherSound(ClientLevel var1, BlockPos var2, SoundEvent var3, SoundSource var4, float var5, float var6, boolean var7) {
      PlaySoundEvent var8 = new PlaySoundEvent(var2, var3, var4, var5, var6, var7);
      EventBus.post(var8);
      return !var8.isCancelled();
   }

   @Inject(method = "addEntity", at = @At("TAIL"))
   private void onAddEntity(Entity var1, CallbackInfo var2) {
      if (var1 instanceof AbstractArrow var3 && !(var3 instanceof ThrownTrident)) {
         EventBus.post(new ProjectileSpawnEvent(var3, var3.getOwner()));
      }
   }

   @Inject(method = "setServerVerifiedBlockState", at = @At("HEAD"))
   private void onServerBlockChange(BlockPos var1, BlockState var2, int var3, CallbackInfo var4) {
      ClientLevel var5 = (ClientLevel)(Object) this;
      BlockState var6 = var5.getBlockState(var1);
      if (var6 != var2) {
         EventBus.post(new BlockUpdateEvent(var1.immutable(), var6, var2));
      }
   }
}
