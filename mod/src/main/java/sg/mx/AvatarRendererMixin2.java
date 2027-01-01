package sg.mx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.DeepSeekClient;
import sg.ec.PartyManager;
import sg.ec.PartyPoseAnimator;
import sg.ec.RenderHandEvent;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin2 {
   @Unique
   private PartyManager.PartyPoseAnimation partyAnimation;

   @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("HEAD"))
   private void alignPartyAnimationParticipants(AvatarRenderState var1, PoseStack var2, float var3, float var4, CallbackInfo var5) {
      this.partyAnimation = null;
      DeepSeekClient var6 = DeepSeekClient.getInstance();
      if (var6 != null && var6.getPartyManager() != null && !(var1.deathTime > 0.0F) && !var1.isFallFlying && !var1.isAutoSpinAttack) {
         PartyManager.PartyPoseAnimation var7 = var6.getPartyManager().computePoseOffset(var1.id);
         if (var7 != null) {
            this.partyAnimation = var7;
            PartyPoseAnimator.offsetBone(var2, var7, System.currentTimeMillis());
         }
      }
   }

   @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("TAIL"))
   private void applyPartyAnimationTransform(AvatarRenderState var1, PoseStack var2, float var3, float var4, CallbackInfo var5) {
      PartyManager.PartyPoseAnimation var6 = this.partyAnimation;
      this.partyAnimation = null;
      if (var6 != null) {
         long var7 = System.currentTimeMillis();
         PartyPoseAnimator.offsetBone(var2, var6, var3, var7);
         PartyPoseAnimator.applyPose(var2, var6, var7);
      }
   }

   @Redirect(
      method = "renderHand",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IILnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"
      )
   )
   private void renderHandAlpha(SubmitNodeCollector var1, ModelPart var2, PoseStack var3, RenderType var4, int var5, int var6, TextureAtlasSprite var7) {
      int var8 = -1;
      Minecraft var9 = Minecraft.getInstance();
      if (var9.player != null && var9.player.isInvisible()) {
         RenderHandEvent var10 = new RenderHandEvent(var9.player, var8);
         EventBus.post(var10);
         var8 = var10.getColor();
      }

      var1.submitModelPart(var2, var3, var4, var5, var6, var7, var8, null, 0);
   }
}
