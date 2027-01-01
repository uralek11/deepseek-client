package sg.mx;

import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EventBus;
import sg.ec.NoRenderEvent;

@Mixin(ArrowLayer.class)
public class ArrowLayerMixin {
   @Inject(method = "numStuck", at = @At("RETURN"), cancellable = true)
   private void cancelArrows(AvatarRenderState var1, CallbackInfoReturnable<Integer> var2) {
      NoRenderEvent var3 = new NoRenderEvent(NoRenderEvent.NoRenderType.ARROWS);
      EventBus.post(var3);
      if (var3.isCancelled()) {
         var2.setReturnValue(0);
      }
   }
}
