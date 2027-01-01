package sg.ec;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.HashMap;
import java.util.Map;

public final class CosmeticPreviewCache implements AutoCloseable {
   private static final String COSMETIC_CARD_PREVIEW = "Cosmetic card preview";
   private final Map<Integer, CosmeticPreviewCache.CosmeticPreviewEntry> previewCache = new HashMap<>();

   @Override
   public void close() {
      for (CosmeticPreviewCache.CosmeticPreviewEntry var2 : this.previewCache.values()) {
         var2.close();
      }

      this.previewCache.clear();
   }

   public boolean render(int var1, float var2, float var3, float var4, float var5, float var6) {
      return this.render(var1, var2, var3, var4, var5, var4, var5, var6);
   }

   public boolean render(int var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      CosmeticPreviewCache.CosmeticPreviewEntry var9 = this.previewCache.get(var1);
      if (var9 == null || !var9.matches(var6, var7)) {
         return false;
      } else if (var9.texture.isClosed()) {
         this.previewCache.remove(var1);
         var9.close();
         return false;
      } else {
         RoundedRectShader.drawGlowRectCorners(var9.texture, var9.textureId, var2, var3, var4, var5, var8);
         return true;
      }
   }

   public boolean render(int var1, GpuTexture var2, int var3, int var4, float var5, float var6) {
      return this.render(var1, var2, 0, 0, var3, var4, var5, var6);
   }

   public boolean render(int var1, GpuTexture var2, int var3, int var4, int var5, int var6, float var7, float var8) {
      if (var2 != null && !var2.isClosed() && var5 > 0 && var6 > 0) {
         CosmeticPreviewCache.CosmeticPreviewEntry var9 = this.previewCache.get(var1);
         if (var9 == null
            || !var9.matches(var7, var8)
            || !var9.matchesPixels(var5, var6)
            || var9.texture.isClosed()
            || var9.texture.getFormat() != var2.getFormat()) {
            GpuTexture var10 = null;
            GpuTextureView var11 = null;
            boolean var12 = false;

            try {
               var10 = RenderSystem.getDevice().createTexture(COSMETIC_CARD_PREVIEW, 5, var2.getFormat(), var5, var6, 1, 1);
               if (!CosmeticPreviewCapture.logCaptureFailure(var2, var10, var3, var4, var5, var6)) {
                  return false;
               }

               int var13_2;
               if (TextureManager.isVulkan()) {
                  var11 = RenderSystem.getDevice().createTextureView(var10);
                  var13_2 = TextureManager.registerTextureView(var11);
               } else {
                  var13_2 = var10 instanceof GlTexture var14 ? var14.glId() : 0;
               }

               if (var13_2 == 0) {
                  return false;
               }

               CosmeticPreviewCache.CosmeticPreviewEntry var14_2 = this.previewCache
                  .put(var1, new CosmeticPreviewCache.CosmeticPreviewEntry(var10, var11, var13_2, var7, var8, var5, var6));
               var12 = true;
               if (var14_2 != null) {
                  var14_2.close();
               }

               return true;
            } catch (RuntimeException var13) {
               CosmeticPreviewCapture.logCaptureFailure(var13);
               return false;
            } finally {
               if (!var12) {
                  if (var11 != null) {
                     TextureManager.unregisterTextureView(var11);
                     var11.close();
                  }

                  if (var10 != null && !var10.isClosed()) {
                     var10.close();
                  }
               }
            }
         } else {
            if (CosmeticPreviewCapture.logCaptureFailure(var2, var9.texture, var3, var4, var5, var6)) {
               return true;
            }

            this.previewCache.remove(var1);
            var9.close();
            return false;
         }
      } else {
         return false;
      }
   }

   private record CosmeticPreviewEntry(GpuTexture texture, GpuTextureView view, int textureId, float width, float height, int pixelWidth, int pixelHeight) {
      private static final float SIZE_EPSILON = 0.5F;

      private void close() {
         if (this.view != null) {
            TextureManager.unregisterTextureView(this.view);
            this.view.close();
         }

         if (!this.texture.isClosed()) {
            this.texture.close();
         }
      }

      private boolean matchesPixels(int var1, int var2) {
         return this.pixelWidth == var1 && this.pixelHeight == var2;
      }

      private boolean matches(float var1, float var2) {
         return Math.abs(this.width - var1) <= 0.5F && Math.abs(this.height - var2) <= 0.5F;
      }
   }
}
