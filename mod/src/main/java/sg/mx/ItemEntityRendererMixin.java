package sg.mx;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.ItemEntityRenderEvent;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
   @Unique
   private ItemEntityRenderEvent itemPhysicsEvt;

   @Inject(method = "extractRenderState", at = @At("RETURN"))
   private void captureItemOnGround(ItemEntity var1, ItemEntityRenderState var2, float var3, CallbackInfo var4) {
      ((ItemEntityRenderStateMixin2)var2).deepseek$setOnGround(var1.onGround());
   }

   @Inject(method = "submit", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = Shift.AFTER))
   private void beginItemPhysics(ItemEntityRenderState var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4, CallbackInfo var5) {
      ItemEntityRenderEvent var6 = new ItemEntityRenderEvent(var1);
      EventBus.post(var6);
      this.itemPhysicsEvt = var6;
   }

   @Inject(method = "submit", at = @At("RETURN"))
   private void endItemPhysics(ItemEntityRenderState var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4, CallbackInfo var5) {
      this.itemPhysicsEvt = null;
   }

   @WrapOperation(
      method = "submit",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/ItemEntityRenderer;submitMultipleFromCount(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ItemClusterRenderState;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/phys/AABB;)V"
      )
   )
   private void submitMultipleWithOptionalShrink(
      PoseStack var1,
      SubmitNodeCollector var2,
      int var3,
      ItemClusterRenderState var4,
      RandomSource var5,
      AABB var6,
      Operation<Void> var7,
      ItemEntityRenderState var8,
      PoseStack var9,
      SubmitNodeCollector var10,
      CameraRenderState var11
   ) {
      ItemEntityRenderEvent var12 = this.itemPhysicsEvt;
      if (var12 != null && var12.isShrinkEnabled()) {
         var1.pushPose();
         var1.scale(0.5F, 0.5F, 0.5F);
         var7.call(new Object[]{var1, var2, var3, var4, var5, var6});
         var1.popPose();
      } else {
         var7.call(new Object[]{var1, var2, var3, var4, var5, var6});
      }
   }

   @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
   private void itemBobTranslate(
      PoseStack var1,
      float var2,
      float var3,
      float var4,
      Operation<Void> var5,
      ItemEntityRenderState var6,
      PoseStack var7,
      SubmitNodeCollector var8,
      CameraRenderState var9
   ) {
      ItemEntityRenderEvent var10 = this.itemPhysicsEvt;
      if (var10 != null && var10.isPhysicsEnabled()) {
         AABB var11 = var6.item.getModelBoundingBox();
         float var12 = -((float)var11.minY) + 0.0625F;
         var5.call(new Object[]{var1, 0.0F, var12, 0.0F});
      } else {
         var5.call(new Object[]{var1, var2, var3, var4});
      }
   }

   @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V"))
   private void itemSpinReplace(
      PoseStack var1, Quaternionfc var2, Operation<Void> var3, ItemEntityRenderState var4, PoseStack var5, SubmitNodeCollector var6, CameraRenderState var7
   ) {
      ItemEntityRenderEvent var8 = this.itemPhysicsEvt;
      if (var8 != null && var8.isPhysicsEnabled()) {
         if (((ItemEntityRenderStateMixin2)var4).deepseek$isOnGround()) {
            var1.mulPose(Axis.XP.rotationDegrees(90.0F));
         } else {
            float var9 = ItemEntity.getSpin(var4.ageInTicks, var4.bobOffset);
            var1.mulPose(Axis.XP.rotationDegrees(var9 * 300.0F));
         }
      } else {
         var3.call(new Object[]{var1, var2});
      }
   }
}
