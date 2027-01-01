package sg.mx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EntityTintEvent;
import sg.ec.EventBus;
import sg.ec.HitColorEvent;
import sg.ec.HumanoidRenderEvent;
import sg.ec.LivingEntityRenderEvent;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
   @Shadow
   protected EntityModel model;
   @Unique
   private LivingEntityRenderState submitLivingState;
   @Unique
   private int hurtPackedOverlay;
   @Unique
   private HitColorEvent pendingHitColor;

   @Inject(method = "submit", at = @At("HEAD"))
   private void captureLivingSubmitState(LivingEntityRenderState var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4, CallbackInfo var5) {
      this.submitLivingState = var1;
      this.pendingHitColor = null;
   }

   @Redirect(
      method = "submit",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getOverlayCoords(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)I"
      )
   )
   private int rememberHurtPackedOverlay(LivingEntityRenderState var1, float var2) {
      int var3 = LivingEntityRenderer.getOverlayCoords(var1, var2);
      this.hurtPackedOverlay = var3;
      return var3;
   }

   @Inject(method = "submit", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V", shift = Shift.BEFORE))
   private void afterLayers(LivingEntityRenderState var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4, CallbackInfo var5) {
      if (this.model instanceof EntityModel<?> var6) {
         deepseek$setupAnimUnchecked22(var6, var1);
         EventBus.post(new LivingEntityRenderEvent(var2, var3, var1, var4, var6));
      }

      if (this.model instanceof HumanoidModel var6_2) {
         EventBus.post(new HumanoidRenderEvent(var2, var3, var1, var4, var6_2));
      }
   }

   @Unique
   private static void deepseek$setupAnimUnchecked22(EntityModel var0, LivingEntityRenderState var1) {
      var0.setupAnim(var1);
   }

   @Redirect(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;multiply(II)I"))
   private int modelTintInvisibleAndHit(int var1, int var2) {
      int var3 = var1;
      if (var3 != -1) {
         EntityTintEvent var4 = new EntityTintEvent(var3);
         EventBus.post(var4);
         var3 = var4.getColor();
      }

      int var4_2 = ARGB.multiply(var3, var2);
      LivingEntityRenderState var5 = this.submitLivingState;
      if (var5 != null && var5.hasRedOverlay) {
         HitColorEvent var6 = new HitColorEvent(var5, var4_2, this.hurtPackedOverlay);
         this.pendingHitColor = var6;
         EventBus.post(var6);
         return var6.getColor();
      } else {
         this.pendingHitColor = null;
         return var4_2;
      }
   }

   @ModifyArg(
      method = "submit",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"
      ),
      index = 5
   )
   private int hurtPackedOverlaySwap(int var1) {
      HitColorEvent var2 = this.pendingHitColor;
      return var2 != null ? var2.getOverlay() : var1;
   }

   @Inject(
      method = "submit",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
         shift = Shift.AFTER
      )
   )
   private void discardPendingHit(LivingEntityRenderState var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4, CallbackInfo var5) {
      this.pendingHitColor = null;
   }
}
