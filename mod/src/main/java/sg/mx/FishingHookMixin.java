package sg.mx;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.NoPushEvent;

@Mixin(FishingHook.class)
public class FishingHookMixin {
   @Inject(method = "handleEntityEvent", at = @At("HEAD"), cancellable = true)
   private void noPushFishingRod(byte var1, CallbackInfo var2) {
      if (var1 == 31) {
         FishingHook var3 = (FishingHook)(Object) this;
         if (var3.getHookedIn() instanceof LocalPlayer) {
            NoPushEvent var4 = new NoPushEvent(NoPushEvent.NoPushCause.FishingRod);
            EventBus.post(var4);
            if (var4.isCancelled()) {
               var2.cancel();
            }
         }
      }
   }
}
