package sg.mx;

import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import sg.ec.EventBus;
import sg.ec.NoRenderEvent;

@Mixin(Hud.class)
public class HudMixin2 {
   private boolean shouldCancelBadEffects() {
      NoRenderEvent var1 = new NoRenderEvent(NoRenderEvent.NoRenderType.BAD_EFFECTS);
      EventBus.post(var1);
      return var1.isCancelled();
   }

   @Redirect(
      method = "extractCameraOverlays",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getEffectBlendFactor(Lnet/minecraft/core/Holder;F)F")
   )
   private float cancelNauseaOverlay(LocalPlayer var1, Holder<MobEffect> var2, float var3) {
      return this.shouldCancelBadEffects() ? 0.0F : var1.getEffectBlendFactor(var2, var3);
   }

   @Redirect(
      method = "extractCameraOverlays",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;oPortalEffectIntensity:F", opcode = 180)
   )
   private float cancelOldPortalOverlay(LocalPlayer var1) {
      return this.shouldCancelBadEffects() ? 0.0F : var1.oPortalEffectIntensity;
   }

   @Redirect(
      method = "extractCameraOverlays",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;portalEffectIntensity:F", opcode = 180)
   )
   private float cancelPortalOverlay(LocalPlayer var1) {
      return this.shouldCancelBadEffects() ? 0.0F : var1.portalEffectIntensity;
   }
}
