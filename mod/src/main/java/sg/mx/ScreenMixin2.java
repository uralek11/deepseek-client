package sg.mx;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sg.ec.EventBus;
import sg.ec.NoRenderEvent;

@Mixin(Screen.class)
public class ScreenMixin2 {
   @WrapOperation(
      method = "extractRenderStateWithTooltipAndSubtitles",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V")
   )
   private void cancelContainerBackground(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5, Operation<Void> var6) {
      if (!(var1 instanceof AbstractContainerScreen)) {
         var6.call(new Object[]{var1, var2, var3, var4, var5});
      } else {
         NoRenderEvent var7 = new NoRenderEvent(NoRenderEvent.NoRenderType.CONTAINER_BACKGROUND);
         EventBus.post(var7);
         if (!var7.isCancelled()) {
            var6.call(new Object[]{var1, var2, var3, var4, var5});
         }
      }
   }
}
