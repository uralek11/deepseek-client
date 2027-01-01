package sg.mx;

import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.CosmeticPipCache;

@Mixin(PictureInPictureRenderer.class)
public abstract class PictureInPictureRendererMixin {
   @Shadow
   private GpuTextureView textureView;
   @Unique
   private float entityAlpha = 1.0F;

   @ModifyArg(
      method = "prepareTexturesAndProjection",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/GpuDevice;createTexture(Ljava/util/function/Supplier;ILcom/mojang/blaze3d/GpuFormat;IIII)Lcom/mojang/blaze3d/textures/GpuTexture;",
         ordinal = 0
      ),
      index = 1
   )
   private int addCopyDestinationUsage(int var1) {
      return var1 | 2;
   }

   @Inject(method = "blitTexture", at = @At("HEAD"), cancellable = true)
   private void captureEntityAlpha(PictureInPictureRenderState var1, GuiRenderState var2, CallbackInfo var3) {
      if (var1 instanceof GuiEntityRenderState var4) {
         CosmeticPipCache.CosmeticPipEntry var5 = CosmeticPipCache.captureSnapshot(var4.renderState());
         if (var5 == null) {
            this.entityAlpha = 1.0F;
         } else if (var5.isPassActive() && this.textureView != null && var5.capture(this.textureView.texture(), var4)) {
            var3.cancel();
         } else {
            if (var5.isPassActive()) {
               var5.disable();
            }

            this.entityAlpha = var5.getAlpha();
         }
      } else {
         this.entityAlpha = 1.0F;
      }
   }

   @ModifyArg(
      method = "blitTexture",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/state/gui/BlitRenderState;<init>(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/gui/render/TextureSetup;Lorg/joml/Matrix3x2fc;IIIIFFFFILnet/minecraft/client/gui/navigation/ScreenRectangle;Lnet/minecraft/client/gui/navigation/ScreenRectangle;)V"
      ),
      index = 11
   )
   private int applyEntityAlpha(int var1) {
      int var2 = Mth.clamp(Math.round(this.entityAlpha * 255.0F), 0, 255);
      return ARGB.multiply(var1, ARGB.color(var2, var2, var2, var2));
   }

   @Inject(method = "blitTexture", at = @At("RETURN"))
   private void resetEntityAlpha(PictureInPictureRenderState var1, GuiRenderState var2, CallbackInfo var3) {
      this.entityAlpha = 1.0F;
   }
}
