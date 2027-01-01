package sg.ec;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.util.Mth;

public final class CosmeticPipCache {
   private static boolean pipFrameActive;
   private static final Map<EntityRenderState, CosmeticPipCache.CosmeticPipEntry> pipCache = new WeakHashMap<>();

   public static void beginPipFrame() {
      pipFrameActive = true;
   }

   public static boolean isPipFrameActive() {
      return pipFrameActive;
   }

   public static void endPipFrame() {
      if (pipFrameActive) {
         RenderTaskQueue.runTaskLists(CosmeticPipCache::resetPipFrame, RenderTaskQueue.RenderStage.SCREEN);
      }
   }

   public static void captureSnapshot(EntityRenderState var0, float var1, int var2, CosmeticPreviewCache var3) {
      CosmeticPipCache.CosmeticPipEntry var4 = new CosmeticPipCache.CosmeticPipEntry(Mth.clamp(var1, 0.0F, 1.0F), RenderTaskQueue.isPassActive(), var3, var2);
      pipCache.put(var0, var4);
      if (var4.isPassActive()) {
         RenderTaskQueue.runTaskLists(var4::renderSnapshot);
      }
   }

   public static void resetPipFrame() {
      pipFrameActive = false;
   }

   public static CosmeticPipCache.CosmeticPipEntry captureSnapshot(EntityRenderState var0) {
      return pipCache.remove(var0);
   }

   public static void captureSnapshot(EntityRenderState var0, float var1) {
      CosmeticPipCache.CosmeticPipEntry var2 = new CosmeticPipCache.CosmeticPipEntry(Mth.clamp(var1, 0.0F, 1.0F), RenderTaskQueue.isPassActive(), null, 0);
      pipCache.put(var0, var2);
      if (var2.isPassActive()) {
         RenderTaskQueue.runTaskLists(var2::renderSnapshot);
      }
   }

   private CosmeticPipCache() {
   }

   public static final class CosmeticPipEntry {
      private GpuTexture snapshotTexture;
      private boolean disabled;
      private final int cosmeticId;
      private final CosmeticPreviewCache previewCache;
      private float height;
      private float y;
      private float width;
      private GpuTextureView textureView;
      private final float alpha;
      private final boolean passActive;
      private float x;
      private int textureId;

      private void renderSnapshot() {
         try {
            if (this.disabled || this.alpha <= 0.001F) {
               return;
            }

            if (this.previewCache == null || !this.previewCache.render(this.cosmeticId, this.x, this.y, this.width, this.height, this.alpha)) {
               if (this.textureId != 0) {
                  RoundedRectShader.drawGlowRectCorners(this.textureId, this.x, this.y, this.width, this.height, this.alpha);
               }

               return;
            }
         } finally {
            this.release();
         }
      }

      public float getAlpha() {
         return this.alpha;
      }

      public boolean capture(GpuTexture var1, GuiEntityRenderState var2) {
         if (var1 != null && !var1.isClosed()) {
            float var3 = GuiScaleHelper.getScaleRatio();
            this.x = var2.x0() / var3;
            this.y = var2.y0() / var3;
            this.width = (var2.x1() - var2.x0()) / var3;
            this.height = (var2.y1() - var2.y0()) / var3;
            int var4 = var1.getWidth(0);
            int var5 = var1.getHeight(0);
            if (this.previewCache != null) {
               return this.previewCache.render(this.cosmeticId, var1, var4, var5, this.width, this.height);
            }

            try {
               this.snapshotTexture = RenderSystem.getDevice().createTexture("Cosmetics PIP snapshot", 5, var1.getFormat(), var4, var5, 1, 1);
               if (CosmeticPreviewCapture.logCaptureFailure(var1, this.snapshotTexture, 0, 0, var4, var5)) {
                  if (TextureManager.isVulkan()) {
                     this.textureView = RenderSystem.getDevice().createTextureView(this.snapshotTexture);
                     this.textureId = TextureManager.registerTextureView(this.textureView);
                  } else {
                     this.textureId = this.snapshotTexture instanceof GlTexture var6 ? var6.glId() : 0;
                  }

                  if (this.textureId != 0) {
                     return true;
                  }
               }
            } catch (RuntimeException var6_2) {
               CosmeticPreviewCapture.logCaptureFailure(var6_2);
            }

            this.release();
            return false;
         } else {
            return false;
         }
      }

      public boolean isPassActive() {
         return this.passActive;
      }

      public void disable() {
         this.disabled = true;
      }

      private void release() {
         if (this.textureView != null) {
            TextureManager.unregisterTextureView(this.textureView);
            this.textureView.close();
         }

         this.textureView = null;
         if (this.snapshotTexture != null && !this.snapshotTexture.isClosed()) {
            this.snapshotTexture.close();
         }

         this.snapshotTexture = null;
         this.textureId = 0;
      }

      private CosmeticPipEntry(float var1, boolean var2, CosmeticPreviewCache var3, int var4) {
         this.alpha = var1;
         this.passActive = var2;
         this.previewCache = var3;
         this.cosmeticId = var4;
      }
   }
}
