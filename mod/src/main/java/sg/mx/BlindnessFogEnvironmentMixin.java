package sg.mx;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.BlindnessFogEnvironment;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EventBus;
import sg.ec.NoRenderEvent;

@Mixin(BlindnessFogEnvironment.class)
public class BlindnessFogEnvironmentMixin {
   private static final float environmentalStart = Float.MAX_VALUE;
   private static final float skyEnd = Float.MAX_VALUE;
   private static final float cloudEnd = Float.MAX_VALUE;

   private boolean shouldCancelBlindness() {
      NoRenderEvent var1 = new NoRenderEvent(NoRenderEvent.NoRenderType.BAD_EFFECTS);
      EventBus.post(var1);
      return var1.isCancelled();
   }

   @Inject(method = "setupFog", at = @At("HEAD"), cancellable = true)
   private void cancelBlindnessFog(FogData var1, Camera var2, ClientLevel var3, float var4, DeltaTracker var5, CallbackInfo var6) {
      if (this.shouldCancelBlindness()) {
         var1.environmentalStart = environmentalStart;
         var1.environmentalEnd = Float.MAX_VALUE;
         var1.skyEnd = skyEnd;
         var1.cloudEnd = cloudEnd;
         var6.cancel();
      }
   }

   @Inject(method = "getModifiedDarkness", at = @At("HEAD"), cancellable = true)
   private void cancelBlindnessDarkness(LivingEntity var1, float var2, float var3, CallbackInfoReturnable<Float> var4) {
      if (this.shouldCancelBlindness()) {
         var4.setReturnValue(var2);
      }
   }
}
