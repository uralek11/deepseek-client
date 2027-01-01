package sg.mx;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EventBus;
import sg.ec.DeepSeekClient;
import sg.ec.NoRenderEvent;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin2 {
   @Inject(method = "shouldShowName", at = @At("RETURN"), cancellable = true)
   private void cancelHolograms(Entity var1, double var2, CallbackInfoReturnable<Boolean> var4) {
      NoRenderEvent var5 = new NoRenderEvent(NoRenderEvent.NoRenderType.HOLOGRAMS);
      EventBus.post(var5);
      if (var5.isCancelled()) {
         var4.setReturnValue(false);
      }
   }

   @Inject(
      method = "shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z",
      at = @At("HEAD"),
      cancellable = true
   )
   private void cancelPlayerRendering(Entity var1, Frustum var2, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
      if (var1 instanceof Player var10) {
         if (DeepSeekClient.getInstance() != null && DeepSeekClient.getInstance().getPartyManager() != null && DeepSeekClient.getInstance().getPartyManager().isPartyMember(var10)) {
            var9.setReturnValue(true);
         } else {
            NoRenderEvent var11 = new NoRenderEvent(NoRenderEvent.NoRenderType.PLAYERS);
            EventBus.post(var11);
            if (var11.isCancelled()) {
               var9.setReturnValue(false);
            }
         }
      }
   }

   @Inject(
      method = "shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z",
      at = @At("HEAD"),
      cancellable = true
   )
   private void cancelArmorStandRendering(Entity var1, Frustum var2, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
      if (var1 instanceof ArmorStand) {
         NoRenderEvent var10 = new NoRenderEvent(NoRenderEvent.NoRenderType.ARMOR_STANDS);
         EventBus.post(var10);
         if (var10.isCancelled()) {
            var9.setReturnValue(false);
         }
      }
   }
}
