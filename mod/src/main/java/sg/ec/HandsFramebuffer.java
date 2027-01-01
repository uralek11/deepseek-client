package sg.ec;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

public final class HandsFramebuffer extends RenderTarget implements MinecraftAccess {
   private int framebufferId;
   private static final String HANDS_FRAMEBUFFER_LABEL = "HandsFramebuffer";
   private final boolean flag;

   public int colorId() {
      if (TextureManager.isVulkan()) {
         return TextureManager.registerTextureView(this.getColorTextureView());
      } else {
         return this.colorTexture instanceof GlTexture var1 ? var1.glId() : 0;
      }
   }

   public void bind() {
      if (TextureManager.isVulkan()) {
         TextureManager.setRenderTarget(this);
      } else {
         GlStateManager._glBindFramebuffer(36160, this.framebufferId);
         GlStateManager._viewport(0, 0, this.width, this.height);
      }
   }

   public HandsFramebuffer(int var1, int var2, boolean var3, boolean var4, boolean var5) {
      super(HANDS_FRAMEBUFFER_LABEL, var3, var4 ? GpuFormat.RGBA16_FLOAT : GpuFormat.RGBA8_UNORM);
      this.flag = var5;
      this.resize(var1, var2);
   }

   public void destroyBuffers() {
      if (TextureManager.isOpenGl() && this.framebufferId != 0) {
         GlStateManager._glDeleteFramebuffers(this.framebufferId);
         this.framebufferId = 0;
      }

      super.destroyBuffers();
   }

   public int depthId() {
      if (TextureManager.isVulkan()) {
         return TextureManager.registerTextureView(this.getDepthTextureView());
      } else {
         return this.depthTexture instanceof GlTexture var1 ? var1.glId() : 0;
      }
   }

   public int fbo() {
      return this.framebufferId;
   }

   public void delete() {
      this.destroyBuffers();
   }

   public HandsFramebuffer(int var1, int var2, boolean var3, boolean var4) {
      this(var1, var2, var3, var4, false);
   }

   public void createBuffers(int var1, int var2) {
      if (TextureManager.isVulkan() && this.flag) {
         this.width = var1;
         this.height = var2;
         int var3_2 = 15;
         this.colorTexture = RenderSystem.getDevice().createTexture(() -> this.label + " / Color", var3_2, this.format, var1, var2, 1, 1);
         this.colorTextureView = RenderSystem.getDevice().createTextureView(this.colorTexture);
         this.framebufferId = 0;
      } else {
         super.createBuffers(var1, var2);
         if (TextureManager.isVulkan()) {
            this.framebufferId = 0;
         } else {
            if (this.colorTexture instanceof GlTexture var3) {
               GlStateManager._bindTexture(var3.glId());
               GlStateManager._texParameter(3553, 10241, 9729);
               GlStateManager._texParameter(3553, 10240, 9729);
               GlStateManager._texParameter(3553, 10242, 33071);
               GlStateManager._texParameter(3553, 10243, 33071);
            }

            if (this.useDepth && this.depthTexture instanceof GlTexture var3) {
               GlStateManager._bindTexture(var3.glId());
               GL11.glTexParameteri(3553, 34892, 0);
               GlStateManager._texParameter(3553, 10241, 9728);
               GlStateManager._texParameter(3553, 10240, 9728);
            }

            GlStateManager._bindTexture(0);
            int var3_2 = GL11.glGetInteger(36006);
            this.framebufferId = GlStateManager.glGenFramebuffers();
            GlStateManager._glBindFramebuffer(36160, this.framebufferId);
            if (this.colorTexture instanceof GlTexture var4) {
               GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, var4.glId(), 0);
            }

            if (this.useDepth && this.depthTexture instanceof GlTexture var4) {
               GlStateManager._glFramebufferTexture2D(36160, 36096, 3553, var4.glId(), 0);
            }

            GlStateManager._glBindFramebuffer(36160, var3_2);
         }
      }
   }

   public void resize(int var1, int var2) {
      if (var1 != this.width || var2 != this.height || !TextureManager.isVulkan() && this.framebufferId == 0) {
         super.resize(var1, var2);
      }
   }

   public void clear() {
      if (!TextureManager.isVulkan()) {
         GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         GL11.glClear(16384 | (this.useDepth ? 256 : 0));
      } else {
         if (this.useDepth && this.getDepthTexture() != null) {
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.getColorTexture(), new Vector4f(0.0F), this.getDepthTexture(), 0.0);
         } else {
            TextureManager.getTextureId(this);
         }
      }
   }
}
