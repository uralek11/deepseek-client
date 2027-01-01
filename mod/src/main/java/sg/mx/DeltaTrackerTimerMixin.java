package sg.mx;

import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import sg.ec.EventBus;
import sg.ec.TickDeltaEvent;

@Mixin(targets = "net.minecraft.client.DeltaTracker$Timer")
public class DeltaTrackerTimerMixin {
   @Redirect(method = "advanceGameTime", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/floats/FloatUnaryOperator;apply(F)F"))
   private float applyGameSpeed(FloatUnaryOperator var1, float var2) {
      TickDeltaEvent var3 = new TickDeltaEvent(1.0F);
      EventBus.post(var3);
      return var1.apply(var2) / var3.getTickDelta();
   }
}
