package sg.mx;

import net.minecraft.client.ClientClockManager;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.Ambience;

@Mixin(ClientClockManager.class)
public class ClientClockManagerMixin {
   @Inject(method = "getTotalTicks", at = @At("RETURN"), cancellable = true)
   private void overrideOverworldClock(Holder<WorldClock> var1, CallbackInfoReturnable<Long> var2) {
      if (var1.is(WorldClocks.OVERWORLD)) {
         var2.setReturnValue(Ambience.tintColor((Long)var2.getReturnValue()));
      }
   }
}
