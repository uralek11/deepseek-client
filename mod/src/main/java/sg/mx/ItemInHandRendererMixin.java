package sg.mx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EatTransformEvent;
import sg.ec.EventBus;
import sg.ec.HandRenderEvent;
import sg.ec.HandSwingEvent;
import sg.ec.HandVisibilityEvent;
import sg.ec.ItemArmTransformEvent;
import sg.ec.DeepSeekClient;
import sg.ec.RotationHandler;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
   @Shadow
   private void swingArm(float var1, PoseStack var2, int var3, HumanoidArm var4) {
   }

   @Redirect(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isInvisible()Z"))
   private boolean renderInvisibleHands(AbstractClientPlayer var1) {
      HandVisibilityEvent var2 = new HandVisibilityEvent(var1, var1.isInvisible());
      EventBus.post(var2);
      return var2.isInvisible();
   }

   @Inject(
      method = "submitArmWithItem",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = Shift.AFTER)
   )
   private void onRenderArmWithItem(
      AbstractClientPlayer var1,
      float var2,
      float var3,
      InteractionHand var4,
      float var5,
      ItemStack var6,
      float var7,
      PoseStack var8,
      SubmitNodeCollector var9,
      int var10,
      CallbackInfo var11
   ) {
      EventBus.post(new HandRenderEvent(var8, var4, var9, var10));
   }

   @Inject(method = "applyEatTransform", at = @At("HEAD"), cancellable = true)
   private void onApplyEatTransform(PoseStack var1, float var2, HumanoidArm var3, ItemStack var4, Player var5, CallbackInfo var6) {
      EatTransformEvent var7 = new EatTransformEvent(var1, var2, var3, var4, var5, 0.1F);
      EventBus.post(var7);
      if (var7.isCancelled()) {
         var6.cancel();
      } else {
         float var8 = var7.getShakeAmount();
         float var9 = var5.getUseItemRemainingTicks() - var2 + 1.0F;
         float var10 = var9 / var4.getUseDuration(var5);
         if (var10 < 0.8F) {
            float var11 = Mth.abs(Mth.cos(var9 / 4.0F * (float) Math.PI) * var8);
            var1.translate(0.0F, var11, 0.0F);
         }

         float var11 = 1.0F - (float)Math.pow(var10, 27.0);
         int var12 = var3 == HumanoidArm.RIGHT ? 1 : -1;
         var1.translate(var11 * 0.6F * var12, var11 * -0.5F, var11 * 0.0F);
         var1.mulPose(Axis.YP.rotationDegrees(var12 * var11 * 90.0F));
         var1.mulPose(Axis.XP.rotationDegrees(var11 * 10.0F));
         var1.mulPose(Axis.ZP.rotationDegrees(var12 * var11 * 30.0F));
         var6.cancel();
      }
   }

   @Inject(method = "applyItemArmTransform", at = @At("HEAD"), cancellable = true)
   private void transformSideFirstPerson(PoseStack var1, HumanoidArm var2, float var3, CallbackInfo var4) {
      int var5 = var2 == HumanoidArm.RIGHT ? 1 : -1;
      ItemArmTransformEvent var6 = new ItemArmTransformEvent(var2, var3);
      EventBus.post(var6);
      if (var6.isCancelled()) {
         var4.cancel();
      } else {
         var1.translate(var5 * 0.56F, -0.52F + var3 * -var6.getOffsetScale(), -0.72F);
         var4.cancel();
      }
   }

   @Redirect(
      method = "submitArmWithItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;swingArm(FLcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/world/entity/HumanoidArm;)V"
      )
   )
   private void swingArm(
      ItemInHandRenderer var1,
      float var2,
      PoseStack var3,
      int var4,
      HumanoidArm var5,
      AbstractClientPlayer var6,
      float var7,
      float var8,
      InteractionHand var9,
      float var10,
      ItemStack var11,
      float var12,
      PoseStack var13,
      SubmitNodeCollector var14,
      int var15
   ) {
      HandSwingEvent var16 = new HandSwingEvent(var6, var10, var9, var13);
      EventBus.post(var16);
      if (!var16.isCancelled() || var5 != var16.getPlayer().getMainArm()) {
         this.swingArm(var10, var13, var4, var5);
      }
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getXRot(F)F"))
   private float freeLookHandRawPitch(LocalPlayer var1, float var2) {
      RotationHandler var3 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      return var3.isActive() ? var3.resetRotation().y : var1.getXRot(var2);
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getViewXRot(F)F"))
   private float freeLookHandPitch(LocalPlayer var1, float var2) {
      RotationHandler var3 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      return var3.isActive() ? var3.resetRotation().y : var1.getViewXRot(var2);
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getViewYRot(F)F"))
   private float freeLookHandYaw(LocalPlayer var1, float var2) {
      RotationHandler var3 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      return var3.isActive() ? var3.resetRotation().x : var1.getViewYRot(var2);
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F", ordinal = 0))
   private float freeLookHandPitchBob(float var1, float var2, float var3) {
      RotationHandler var4 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      if (!var4.isActive()) {
         return Mth.lerp(var1, var2, var3);
      }

      float var5 = var4.resetRotation().y;
      float var6 = Mth.lerp(var1, var4.updatePlayerRotation().y, var4.setRotation().y);
      return var5 - Mth.wrapDegrees(var5 - var6);
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F", ordinal = 1))
   private float freeLookHandYawBob(float var1, float var2, float var3) {
      RotationHandler var4 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      if (!var4.isActive()) {
         return Mth.lerp(var1, var2, var3);
      }

      float var5 = var4.resetRotation().x;
      float var6 = Mth.lerp(var1, var4.updatePlayerRotation().x, var4.setRotation().x);
      return var5 - Mth.wrapDegrees(var5 - var6);
   }
}
