package sg.mx;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EventBus;
import sg.ec.NoPushEvent;

@Mixin(Player.class)
public class PlayerMixin2 {
   @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true)
   private void noPushWater(CallbackInfoReturnable<Boolean> var1) {
      if (((Object) this) instanceof LocalPlayer) {
         NoPushEvent var2 = new NoPushEvent(NoPushEvent.NoPushCause.Water);
         EventBus.post(var2);
         if (var2.isCancelled()) {
            var1.setReturnValue(false);
         }
      }
   }
}
