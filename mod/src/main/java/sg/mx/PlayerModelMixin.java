package sg.mx;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.DeepSeekClient;
import sg.ec.PartyManager;
import sg.ec.PartyPoseAnimator;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
   @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
   private void applyPartyAnimationPose(AvatarRenderState var1, CallbackInfo var2) {
      DeepSeekClient var3 = DeepSeekClient.getInstance();
      if (var3 != null && var3.getPartyManager() != null && !(var1.deathTime > 0.0F) && !var1.isFallFlying && !var1.isAutoSpinAttack) {
         PartyManager.PartyPoseAnimation var4 = var3.getPartyManager().computePoseOffset(var1.id);
         if (var4 != null) {
            PlayerModel var5 = (PlayerModel)(Object) this;
            PartyPoseAnimator.offsetBone(var5, var4, System.currentTimeMillis());
         }
      }
   }
}
