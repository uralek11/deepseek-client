package sg.ec;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.textures.GpuTexture;
import org.joml.Matrix4f;

public abstract class Shader implements MinecraftAccess {
   protected final Matrix4f orthoMatrix = new Matrix4f();
   protected boolean failed;
   protected final Matrix4f modelViewMatrix = new Matrix4f();
   private int lastHeight;
   private GpuTexture gpuTexture;
   protected int framebufferId = 0;
   private boolean initialized = false;
   private int lastWidth;

   protected final void setupMultiplyBlend() {
      if (!TextureManager.isVulkan()) {
         GlStateManager._disableDepthTest();
         GlStateManager._depthMask(false);
         GlStateManager._enableBlend(0);
         GlStateManager._blendFuncSeparate(0, 769, 0, 769);
         GlStateManager._disableCull();
      }
   }

   protected final void ensureInitialized() {
      if (!this.initialized && !this.failed) {
         try {
            this.init();
            this.initialized = true;
         } catch (Throwable var1) {
            this.failed = true;
            var1.printStackTrace();
         }
      }
   }

   protected final void bindMainFramebuffer() {
      if (!PanelRecorder.bindNestedFramebuffer()) {
         RenderTarget var1 = mc.gameRenderer.mainRenderTarget();
         if (TextureManager.isVulkan()) {
            TextureManager.setRenderTarget(var1);
         } else {
            GpuTexture var2 = var1.getColorTexture();
            if (var2 instanceof GlTexture var3) {
               GlStateManager._glBindFramebuffer(36160, this.framebufferId);
               int var4 = var3.glId();
               if (this.gpuTexture != var2) {
                  GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, var4, 0);
                  this.gpuTexture = var2;
               }

               GlStateManager._viewport(0, 0, var1.width, var1.height);
            }
         }
      }
   }

   protected final void setupAlphaBlend(boolean var1) {
      if (!TextureManager.isVulkan()) {
         GlStateManager._disableDepthTest();
         GlStateManager._depthMask(false);
         GlStateManager._enableBlend(0);
         this.setupBlendFunc(var1);
         GlStateManager._disableCull();
      }
   }

   protected final void setupPremultipliedBlend() {
      if (!TextureManager.isVulkan()) {
         GlStateManager._disableDepthTest();
         GlStateManager._depthMask(false);
         GlStateManager._enableBlend(0);
         GlStateManager._blendFuncSeparate(1, 771, 1, 771);
         GlStateManager._disableCull();
      }
   }

   protected final void setupBlendFunc(boolean var1) {
      if (!TextureManager.isVulkan()) {
         if (var1) {
            GlStateManager._blendFuncSeparate(770, 1, 0, 1);
         } else {
            GlStateManager._blendFuncSeparate(770, 771, 1, 771);
         }
      }
   }

   protected final void restoreGlState() {
      if (TextureManager.isOpenGl()) {
         GlStateHelper.resetCachedGlState();
      }
   }

   public Shader() {
      this.failed = false;
      this.lastWidth = -1;
      this.lastHeight = -1;
   }

   protected final Matrix4f getOrthoMatrix() {
      Matrix4f var1 = PanelRecorder.composeFramebuffers();
      if (var1 != null) {
         return var1;
      }

      int var2 = GuiScaleHelper.getScaledWidth();
      int var3 = GuiScaleHelper.getScaledHeight();
      if (var2 != this.lastWidth || var3 != this.lastHeight) {
         this.orthoMatrix.setOrtho(0.0F, var2, var3, 0.0F, -1000.0F, 1000.0F);
         this.lastWidth = var2;
         this.lastHeight = var3;
      }

      return this.orthoMatrix;
   }

   protected abstract void init();
}
