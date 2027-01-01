package sg.ec;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class CosmeticPreviewCapture {
   private static final Logger LOGGER = LoggerFactory.getLogger(CosmeticPreviewCapture.DEEPSEEK_COSMETICS);
   private static boolean flag;
   private static final String CANNOT_CAPTURE_COSMETIC_PREVIEW_KEEPING_VANILLA = "Cannot capture cosmetic preview; keeping vanilla rendering and retrying without caching the failure";
   private static final String DEEPSEEK_COSMETICS = "DeepSeek/Cosmetics";

   static void logCaptureFailure(RuntimeException var0) {
      if (!flag) {
         flag = true;
         LOGGER.warn(CANNOT_CAPTURE_COSMETIC_PREVIEW_KEEPING_VANILLA, var0);
      }
   }

   private CosmeticPreviewCapture() {
   }

   static boolean logCaptureFailure(GpuTexture var0, GpuTexture var1, int var2, int var3, int var4, int var5) {
      return logCaptureFailure(var0, var1, var2, var3, var4, var5, (var0x, var1x, var2x, var3x, var4x, var5x) -> {
         if (var0x instanceof GlTexture var6 && var1x instanceof GlTexture var7) {
            FramebufferCopy.copyTextureRegion(var6.glId(), var7.glId(), var2x, var3x, var4x, var5x, var0x.getFormat().hasDepthAspect());
         } else {
            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(var0x, var1x, 0, 0, 0, var2x, var3x, var4x, var5x);
         }
      });
   }

   static boolean logCaptureFailure(GpuTexture var0, GpuTexture var1, int var2, int var3, int var4, int var5, CosmeticPreviewCapture.TextureCopyOp var6) {
      if (var0 != null
         && var1 != null
         && !var0.isClosed()
         && !var1.isClosed()
         && var4 > 0
         && var5 > 0
         && var2 >= 0
         && var3 >= 0
         && var4 <= var1.getWidth(0)
         && var5 <= var1.getHeight(0)
         && var2 <= var0.getWidth(0) - var4
         && var3 <= var0.getHeight(0) - var5
         && var0.getFormat() == var1.getFormat()
         && (var0.usage() & 2) != 0
         && (var1.usage() & 1) != 0) {
         try {
            var6.copyTexture(var0, var1, var2, var3, var4, var5);
            return true;
         } catch (RuntimeException var7) {
            logCaptureFailure(var7);
            return false;
         }
      } else {
         return false;
      }
   }

   @FunctionalInterface
   interface TextureCopyOp {
      void copyTexture(GpuTexture var1, GpuTexture var2, int var3, int var4, int var5, int var6);
   }
}
