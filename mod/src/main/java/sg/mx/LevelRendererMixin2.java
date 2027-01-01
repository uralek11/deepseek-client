package sg.mx;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.BlockOutlineEvent;
import sg.ec.EntitySubmitEvent;
import sg.ec.EventBus;
import sg.ec.WorldRenderEvent;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin2 {
   @Inject(method = "submitEntities", at = @At("HEAD"))
   private void beginEntitySubmit(PoseStack var1, LevelRenderState var2, SubmitNodeCollector var3, CallbackInfo var4) {
      EventBus.post(new EntitySubmitEvent(var2.cameraRenderState, true));
   }

   @Inject(method = "submitEntities", at = @At("RETURN"))
   private void endEntitySubmit(PoseStack var1, LevelRenderState var2, SubmitNodeCollector var3, CallbackInfo var4) {
      EventBus.post(new EntitySubmitEvent(var2.cameraRenderState, false));
   }

   @Inject(method = "submitBlockOutline", at = @At("HEAD"), cancellable = true)
   private void cancelVanillaBlockOutline(PoseStack var1, SubmitNodeCollector var2, LevelRenderState var3, CallbackInfo var4) {
      BlockOutlineRenderState var5 = var3.blockOutlineRenderState;
      BlockOutlineEvent var6 = new BlockOutlineEvent(
         var1, var2, var5 != null && var5.isTranslucent(), var5 != null ? var5.pos() : null, var5 != null ? var5.shape() : null, var3.cameraRenderState.pos
      );
      EventBus.post(var6);
      if (var6.isCancelled()) {
         var4.cancel();
      }
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void onRenderLevel3D(
      GraphicsResourceAllocator var1,
      DeltaTracker var2,
      boolean var3,
      CameraRenderState var4,
      Matrix4fc var5,
      GpuBufferSlice var6,
      Vector4f var7,
      boolean var8,
      CallbackInfo var9
   ) {
      Matrix4fStack var10 = RenderSystem.getModelViewStack();
      var10.pushMatrix();
      var10.identity().mul(var5);
      EventBus.post(new WorldRenderEvent(var2, new Matrix4f(var5), new Matrix4f(var4.projectionMatrix)));
      var10.popMatrix();
   }
}
