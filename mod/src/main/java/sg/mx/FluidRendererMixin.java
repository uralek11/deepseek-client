package sg.mx;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.FluidRenderer.Output;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.FluidRenderEvent;

@Mixin(FluidRenderer.class)
public class FluidRendererMixin {
   @Inject(method = "tesselate", at = @At("HEAD"), cancellable = true)
   private void tesselate(BlockAndTintGetter var1, BlockPos var2, Output var3, BlockState var4, FluidState var5, CallbackInfo var6) {
      FluidRenderEvent var7 = new FluidRenderEvent(var4, var5, var2);
      EventBus.post(var7);
      if (var7.isCancelled()) {
         var6.cancel();
      }
   }
}
