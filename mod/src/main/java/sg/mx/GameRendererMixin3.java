package sg.mx;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.AntiScreenshotHelper;
import sg.ec.EventBus;
import sg.ec.KawaseBlurShader;
import sg.ec.PostProcessingEvent;

@Mixin(GameRenderer.class)
public class GameRendererMixin3 {
   @Inject(method = "render", at = @At("TAIL"))
   private void fireSaturation(DeltaTracker var1, boolean var2, CallbackInfo var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4 != null) {
         EventBus.post(new PostProcessingEvent());
         KawaseBlurShader.INSTANCE.invalidate();
         AntiScreenshotHelper.captureCleanScreenshot(var4.gameRenderer.mainRenderTarget());
      }
   }
}
