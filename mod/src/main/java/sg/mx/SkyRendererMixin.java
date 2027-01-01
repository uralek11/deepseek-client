package sg.mx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.MoonPhase;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.Ambience;
import sg.ec.EventBus;
import sg.ec.SkyColorEvent;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
   private static final String WRITE_TRANSFORM = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Vector4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;";

   @Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
   private void shaderSky(int var1, CallbackInfo var2) {
      SkyColorEvent var3 = new SkyColorEvent(var1);
      EventBus.post(var3);
      if (var3.isCancelled()) {
         var2.cancel();
      }
   }

   @Inject(method = "renderDarkDisc", at = @At("HEAD"), cancellable = true)
   private void hideDarkDisc(CallbackInfo var1) {
      if (Ambience.isSkyEffectsActive()) {
         var1.cancel();
      }
   }

   @Inject(method = "renderSun", at = @At("HEAD"), cancellable = true)
   private void hideSun(float var1, PoseStack var2, CallbackInfo var3) {
      if (Ambience.isModuleEnabled() && !Ambience.sun.get()) {
         var3.cancel();
      }
   }

   @ModifyArg(
      method = "renderSun",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Vector4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
      ),
      index = 1
   )
   private Vector4f tintSun(Vector4f var1) {
      if (Ambience.isModuleEnabled() && Ambience.sun.get()) {
         int var2 = -8024;
         return new Vector4f((var2 >> 16 & 0xFF) / 255.0F, (var2 >> 8 & 0xFF) / 255.0F, (var2 & 0xFF) / 255.0F, var1.w());
      } else {
         return var1;
      }
   }

   @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
   private void hideMoon(MoonPhase var1, float var2, PoseStack var3, CallbackInfo var4) {
      if (Ambience.isModuleEnabled() && !Ambience.moon.get()) {
         var4.cancel();
      }
   }

   @ModifyArg(
      method = "renderMoon",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Vector4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
      ),
      index = 1
   )
   private Vector4f tintMoon(Vector4f var1) {
      if (Ambience.isModuleEnabled() && Ambience.moon.get()) {
         int var2 = -1;
         return new Vector4f((var2 >> 16 & 0xFF) / 255.0F, (var2 >> 8 & 0xFF) / 255.0F, (var2 & 0xFF) / 255.0F, var1.w());
      } else {
         return var1;
      }
   }

   @Inject(method = "renderStars", at = @At("HEAD"), cancellable = true)
   private void hideStars(float var1, PoseStack var2, CallbackInfo var3) {
      if (Ambience.isModuleEnabled() && !Ambience.stars.get()) {
         var3.cancel();
      }
   }

   @ModifyArg(
      method = "renderStars",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Vector4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
      ),
      index = 1
   )
   private Vector4f tintStars(Vector4f var1) {
      if (Ambience.isModuleEnabled() && Ambience.stars.get()) {
         int var2 = -1;
         float var3 = var1.w();
         return new Vector4f((var2 >> 16 & 0xFF) / 255.0F * var3, (var2 >> 8 & 0xFF) / 255.0F * var3, (var2 & 0xFF) / 255.0F * var3, var3);
      } else {
         return var1;
      }
   }

   @ModifyVariable(method = "renderSkyDisc", at = @At("HEAD"), argsOnly = true)
   private int tintVanillaSky(int var1) {
      return Ambience.tintSkyColor(var1);
   }
}
