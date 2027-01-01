package sg.ec;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import org.lwjgl.opengl.GL11;

public class CustomFramebuffer extends RenderTarget implements MinecraftAccess {
   private static final String CUSTOMFRAMEBUFFER = "CustomFramebuffer";
   private int framebufferId;

   public int getTexture() {
      if (TextureManager.isVulkan()) {
         return TextureManager.registerTextureView(this.getColorTextureView());
      } else {
         return this.colorTexture instanceof GlTexture var1 ? var1.glId() : 0;
      }
   }

   public void resize(int var1, int var2) {
      if (var1 != this.width || var2 != this.height) {
         super.resize(var1, var2);
      }
   }

   public void bindTexture() {
      if (!TextureManager.isVulkan()) {
         if (this.colorTexture instanceof GlTexture var1) {
            GlStateManager._bindTexture(var1.glId());
         }
      }
   }

   public void destroyBuffers() {
      if (TextureManager.isVulkan()) {
         TextureManager.unregisterTextureView(this.getColorTextureView());
      }

      if (TextureManager.isOpenGl() && this.framebufferId != 0) {
         GlStateManager._glDeleteFramebuffers(this.framebufferId);
         this.framebufferId = 0;
      }

      super.destroyBuffers();
   }

   public void createBuffers(int var1, int var2) {
      super.createBuffers(var1, var2);
      if (TextureManager.isVulkan()) {
         this.framebufferId = 0;
      } else {
         if (this.colorTexture instanceof GlTexture var3) {
            GlStateManager._bindTexture(var3.glId());
            GlStateManager._texParameter(3553, 10241, 9729);
            GlStateManager._texParameter(3553, 10242, 33071);
            GlStateManager._texParameter(3553, 10243, 33071);
            int var4 = GL11.glGetInteger(36006);
            this.framebufferId = GlStateManager.glGenFramebuffers();
            GlStateManager._glBindFramebuffer(36160, this.framebufferId);
            GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, var3.glId(), 0);
            GlStateManager._glBindFramebuffer(36160, var4);
         }
      }
   }

   public CustomFramebuffer(int var1, int var2, GpuFormat var3) {
      super(CUSTOMFRAMEBUFFER, false, var3);
      this.resize(var1, var2);
   }

   public int fboId() {
      return this.framebufferId;
   }

   public CustomFramebuffer(int var1, int var2) {
      this(var1, var2, GpuFormat.RGBA8_UNORM);
   }

   public void bind() {
      if (TextureManager.isVulkan()) {
         TextureManager.setRenderTarget(this);
      } else {
         GlStateManager._glBindFramebuffer(36160, this.framebufferId);
         GlStateManager._viewport(0, 0, this.width, this.height);
      }
   }

   public void setup() {
      this.setup(false);
   }

   public void delete() {
      this.destroyBuffers();
   }

   public CustomFramebuffer() {
      super(CUSTOMFRAMEBUFFER, false, GpuFormat.RGBA8_UNORM);
      Window var1 = mc.getWindow();
      this.resize(var1.getWidth(), var1.getHeight());
   }

   public void clear() {
      if (TextureManager.isVulkan()) {
         TextureManager.getTextureId(this);
      } else {
         GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         GL11.glClear(16384);
      }
   }

   public void setup(boolean var1) {
      Window var2 = mc.getWindow();
      this.resize(var2.getWidth(), var2.getHeight());
      this.bind();
      if (var1) {
         this.clear();
      }
   }
}
