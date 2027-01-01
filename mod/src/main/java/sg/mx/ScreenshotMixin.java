package sg.mx;

import com.mojang.blaze3d.pipeline.RenderTarget;
import java.io.File;
import java.util.function.Consumer;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.AntiScreenshotHelper;

@Mixin(Screenshot.class)
public class ScreenshotMixin {
   @Inject(method = "grab(Ljava/io/File;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
   private static void interceptGrab(File var0, RenderTarget var1, Consumer<Component> var2, CallbackInfo var3) {
      if (AntiScreenshotHelper.shouldCancelScreenshot()) {
         var3.cancel();
      }
   }
}
