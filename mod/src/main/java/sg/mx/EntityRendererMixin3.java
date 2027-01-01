package sg.mx;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.NameTagEvent;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin3 {
   @Inject(method = "extractNameTags(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FDD)V", at = @At("TAIL"))
   private void onNameTagSet(Entity var1, EntityRenderState var2, float var3, double var4, double var6, CallbackInfo var8) {
      if (var2.nameTag != null) {
         NameTagEvent var9 = new NameTagEvent(var1, NameTagEvent.NameTagType.NAME);
         EventBus.post(var9);
         if (var9.isCancelled()) {
            var2.nameTag = null;
         }
      }
   }
}
