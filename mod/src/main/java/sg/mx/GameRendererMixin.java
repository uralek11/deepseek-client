package sg.mx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.NoRenderEvent;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
   @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
   private void cancelHurtCamera(CameraRenderState var1, PoseStack var2, CallbackInfo var3) {
      NoRenderEvent var4 = new NoRenderEvent(NoRenderEvent.NoRenderType.HURTTIME);
      EventBus.post(var4);
      if (var4.isCancelled()) {
         var3.cancel();
      }
   }

   private boolean shouldCancelBadEffects() {
      NoRenderEvent var1 = new NoRenderEvent(NoRenderEvent.NoRenderType.BAD_EFFECTS);
      EventBus.post(var1);
      return var1.isCancelled();
   }

   @Redirect(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getEffectBlendFactor(Lnet/minecraft/core/Holder;F)F")
   )
   private float cancelNauseaSpin(LocalPlayer var1, Holder<MobEffect> var2, float var3) {
      return this.shouldCancelBadEffects() ? 0.0F : var1.getEffectBlendFactor(var2, var3);
   }

   @Redirect(method = "renderLevel", at = @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;oPortalEffectIntensity:F", opcode = 180))
   private float cancelOldPortalSpin(LocalPlayer var1) {
      return this.shouldCancelBadEffects() ? 0.0F : var1.oPortalEffectIntensity;
   }

   @Redirect(method = "renderLevel", at = @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;portalEffectIntensity:F", opcode = 180))
   private float cancelPortalSpin(LocalPlayer var1) {
      return this.shouldCancelBadEffects() ? 0.0F : var1.portalEffectIntensity;
   }
}
