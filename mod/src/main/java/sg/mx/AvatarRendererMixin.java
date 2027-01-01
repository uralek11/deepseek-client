package sg.mx;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.NameTagEvent;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
      at = @At("TAIL")
   )
   private void onScoreTextSet(Avatar var1, AvatarRenderState var2, float var3, CallbackInfo var4) {
      if (var2.scoreText != null) {
         NameTagEvent var5 = new NameTagEvent(var1, NameTagEvent.NameTagType.SCORE);
         EventBus.post(var5);
         if (var5.isCancelled()) {
            var2.scoreText = null;
         }
      }
   }
}
