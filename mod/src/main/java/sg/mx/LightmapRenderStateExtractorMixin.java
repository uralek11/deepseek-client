package sg.mx;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sg.ec.EventBus;
import sg.ec.GammaEvent;

@Mixin(LightmapRenderStateExtractor.class)
public class LightmapRenderStateExtractorMixin {
   @WrapOperation(method = "extract", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"))
   private Object interceptGammaSlider(OptionInstance<?> var1, Operation<Object> var2) {
      Object var3 = var2.call(new Object[]{var1});
      Minecraft var4 = Minecraft.getInstance();
      if (var4 != null && var4.options != null && var1 == var4.options.gamma()) {
         double var5 = ((Number)var3).doubleValue();
         GammaEvent var7 = new GammaEvent(var5);
         EventBus.post(var7);
         return var7.getGamma();
      } else {
         return var3;
      }
   }
}
