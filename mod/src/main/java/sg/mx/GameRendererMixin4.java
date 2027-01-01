package sg.mx;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.AntiScreenshotHelper;
import sg.ec.AspectRatioEvent;
import sg.ec.CosmeticPipCache;
import sg.ec.EventBus;
import sg.ec.HandRenderPhaseEvent;
import sg.ec.KawaseBlurShader;
import sg.ec.RenderTaskQueue;
import sg.ec.ShaderHandsShader;
import sg.ec.ThirdPersonHandsEvent;
import sg.ec.WorldRenderEndEvent;

@Mixin(GameRenderer.class)
public class GameRendererMixin4 {
   @Inject(method = "renderLevel", at = @At("RETURN"))
   private void deepseek$postProcessWorldBeforeGui22(DeltaTracker var1, CallbackInfo var2) {
      EventBus.post(new WorldRenderEndEvent());
   }

   @Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V", at = @At("HEAD"))
   private void deepseek$beginCleanScreenshotFrame22(DeltaTracker var1, boolean var2, CallbackInfo var3) {
      AntiScreenshotHelper.prepareCleanFrame();
   }

   @Redirect(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
   private boolean thirdPersonRenderHands(CameraType var1) {
      boolean var2 = var1.isFirstPerson();
      ThirdPersonHandsEvent var3 = new ThirdPersonHandsEvent(var2);
      EventBus.post(var3);
      return var3.isVanillaFirstPerson();
   }

   @Inject(
      method = "renderItemInHand",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/player/LocalPlayer;I)V"
      )
   )
   private void preHandsRender(CameraRenderState var1, float var2, Matrix4fc var3, CallbackInfo var4) {
      EventBus.post(new HandRenderPhaseEvent.PreHandRenderEvent(var2));
   }

   @Inject(
      method = "renderItemInHand",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/player/LocalPlayer;I)V"
      )
   )
   private void deepseek$captureBeforeShaderHands22(CameraRenderState var1, float var2, Matrix4fc var3, CallbackInfo var4) {
      ShaderHandsShader.getInstance().captureBeforeHands();
   }

   @Inject(
      method = "renderItemInHand",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;renderAllFeatures(Lnet/minecraft/client/renderer/SubmitNodeStorage;)V",
         shift = Shift.AFTER
      )
   )
   private void deepseek$finishShaderHands22(CameraRenderState var1, float var2, Matrix4fc var3, CallbackInfo var4) {
      ShaderHandsShader.getInstance().renderAfterHands();
   }

   @Inject(
      method = "renderItemInHand",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/player/LocalPlayer;I)V",
         shift = Shift.AFTER
      )
   )
   private void postHandsRender(CameraRenderState var1, float var2, Matrix4fc var3, CallbackInfo var4) {
      EventBus.post(new HandRenderPhaseEvent.PostHandRenderEvent(var2));
   }

   @Inject(
      method = "render(Lnet/minecraft/client/DeltaTracker;Z)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V")
   )
   private void preGuiFlush(DeltaTracker var1, boolean var2, CallbackInfo var3) {
      RenderTaskQueue.runScheduledTasks();
   }

   @Inject(
      method = "render(Lnet/minecraft/client/DeltaTracker;Z)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V", shift = Shift.AFTER)
   )
   private void postGuiFlush(DeltaTracker var1, boolean var2, CallbackInfo var3) {
      RenderTaskQueue.runActiveTasks();
      KawaseBlurShader.INSTANCE.invalidate();
   }

   @Inject(
      method = "extract(Lnet/minecraft/client/DeltaTracker;Z)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;extractRenderState(Lnet/minecraft/client/DeltaTracker;ZZ)V", shift = Shift.AFTER)
   )
   private void deepseek$finishCosmeticsTopLayer22(DeltaTracker var1, boolean var2, CallbackInfo var3) {
      if (CosmeticPipCache.isPipFrameActive()) {
         CosmeticPipCache.resetPipFrame();
      }
   }

   @Redirect(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Projection;setupPerspective(FFFFF)V"))
   private void aspectRatioHandsProjection(Projection var1, float var2, float var3, float var4, float var5, float var6) {
      var1.setupPerspective(var2, var3, var4, var6 * resolveAspectRatio(var5 / var6), var6);
   }

   private static float resolveAspectRatio(float var0) {
      AspectRatioEvent var1 = new AspectRatioEvent(var0);
      EventBus.post(var1);
      return var1.isCancelled() ? var0 : var1.getAspectRatio();
   }
}
