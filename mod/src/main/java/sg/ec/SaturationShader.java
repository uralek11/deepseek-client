package sg.ec;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.lwjgl.opengl.GL30;

public final class SaturationShader extends Shader {
   private static final String VEGETATIONSTRENGTH = "vegetationStrength";
   private HandsFramebuffer sceneFramebuffer;
   private static final String TINTSTRENGTH = "tintStrength";
   private static final String SATURATION = "Saturation";
   private GpuBuffer vertexBuffer;
   private static final String PROJMAT = "ProjMat";
   private static final String BRIGHTNESS = "brightness";
   private static final String MODELVIEWMAT = "ModelViewMat";
   private int copyFramebufferId;
   private static final String SATURATION_UNIFORM = "saturation";
   private static final String TINTCOLOR = "tintColor";
   private static SaturationShader instance;
   private static final String VEGETATIONCOLOR = "vegetationColor";
   private static final String CONTRAST = "contrast";
   private int framebufferHeight;
   private int framebufferWidth = -1;
   private static final String SAMPLER0 = "Sampler0";

   private void render(float var1, float var2, float var3, int var4, float var5, int var6, float var7) {
      this.ensureInitialized();
      if (!this.failed && this.vertexBuffer != null) {
         if (this.ensureFramebuffer()) {
            this.prepareUniforms(this.sceneFramebuffer);
            if (TextureManager.isOpenGl()) {
               GlStateManager._disableScissorTest();
            }

            this.bindMainFramebuffer();
            if (TextureManager.isOpenGl()) {
               GlStateManager._disableDepthTest();
               GlStateManager._depthMask(false);
               GlStateManager._disableBlend(0);
               GlStateManager._disableCull();
               GlStateManager._colorMask(15);
            }

            this.prepareUniforms(ShaderRegistry.saturation)
               .setVec4(SAMPLER0, 0, this.sceneFramebuffer.colorId())
               .setVec4(SATURATION_UNIFORM, var1)
               .setVec4(CONTRAST, var2)
               .setVec4(BRIGHTNESS, var3)
               .setVec4(TINTCOLOR, (var4 >> 16 & 0xFF) / 255.0F, (var4 >> 8 & 0xFF) / 255.0F, (var4 & 0xFF) / 255.0F)
               .setVec4(TINTSTRENGTH, var5)
               .setVec4(VEGETATIONCOLOR, (var6 >> 16 & 0xFF) / 255.0F, (var6 >> 8 & 0xFF) / 255.0F, (var6 & 0xFF) / 255.0F)
               .setVec4(VEGETATIONSTRENGTH, var7);
            this.drawQuad();
            this.restoreGlStateInternal();
            this.restoreGlState();
         }
      }
   }

   public SaturationShader() {
      this.framebufferHeight = -1;
      this.copyFramebufferId = 0;
   }

   private boolean ensureFramebuffer() {
      RenderTarget var1 = mc.gameRenderer.mainRenderTarget();
      if (var1 == null) {
         return false;
      }

      int var2 = var1.width;
      int var3 = var1.height;
      if (var2 <= 0 || var3 <= 0) {
         return false;
      }

      if (var2 == this.framebufferWidth && var3 == this.framebufferHeight && this.sceneFramebuffer != null) {
         return true;
      }

      this.deleteFramebuffer();
      this.sceneFramebuffer = new HandsFramebuffer(var2, var3, false, false);
      this.framebufferWidth = var2;
      this.framebufferHeight = var3;
      return true;
   }

   private void deleteFramebuffer() {
      if (this.sceneFramebuffer != null) {
         this.sceneFramebuffer.delete();
         this.sceneFramebuffer = null;
      }

      this.framebufferWidth = -1;
      this.framebufferHeight = -1;
   }

   private void restoreGlStateInternal() {
      if (TextureManager.isVulkan()) {
         this.bindMainFramebuffer();
      } else {
         GlStateManager._colorMask(15);
         GlStateManager._depthMask(true);
         GlStateManager._enableDepthTest();
         GlStateManager._enableCull();
         GlStateManager._disableBlend(0);
         GlStateManager._blendFuncSeparate(770, 771, 1, 771);
         GlStateManager._activeTexture(33984);
         GlStateManager._bindTexture(0);
         this.bindMainFramebuffer();
      }
   }

   public void render(int var1, float var2, int var3, float var4) {
      this.render(1.0F, 1.0F, 1.0F, var1, var2, var3, var4);
   }

   @Override
   protected void init() {
      if (TextureManager.isOpenGl()) {
         this.framebufferId = GlStateManager.glGenFramebuffers();
      }

      ByteBuffer var1 = ByteBuffer.allocateDirect(80).order(ByteOrder.nativeOrder());
      var1.putFloat(0.0F).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
      var1.putFloat(1.0F).putFloat(0.0F).putFloat(0.0F).putFloat(1.0F).putFloat(0.0F);
      var1.putFloat(1.0F).putFloat(1.0F).putFloat(0.0F).putFloat(1.0F).putFloat(1.0F);
      var1.putFloat(0.0F).putFloat(1.0F).putFloat(0.0F).putFloat(0.0F).putFloat(1.0F);
      var1.flip();
      this.vertexBuffer = RenderSystem.getDevice().createBuffer(() -> SATURATION, 32, var1);
   }

   public void render(Saturation var1) {
      this.render(var1.getSaturation(), var1.getContrast(), var1.getBrightness(), -1, 0.0F, -1, 0.0F);
   }

   public void delete() {
      this.deleteFramebuffer();
   }

   private void drawQuad() {
      if (TextureManager.isVulkan()) {
         ShaderPipelineManager.buildPipeline(
            ShaderRegistry.saturation,
            this.vertexBuffer,
            4,
            DefaultVertexFormat.POSITION_TEX,
            PrimitiveTopology.TRIANGLE_FAN,
            ShaderPipelineManager.BlendMode.NONE,
            false,
            false,
            false,
            false
         );
      } else {
         GlStateHelper.bindVertexArray(DefaultVertexFormat.POSITION_TEX, this.vertexBuffer);
         GlStateManager._drawArrays(GlConst.toGl(PrimitiveTopology.TRIANGLE_FAN), 0, 4);
      }
   }

   public static SaturationShader render() {
      if (instance == null) {
         instance = new SaturationShader();
      }

      return instance;
   }

   private ShaderUniforms prepareUniforms(ShaderUniforms var1) {
      var1.setVec4();
      this.modelViewMatrix.identity().scale(GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight(), 1.0F);
      var1.setVec4(PROJMAT, this.getOrthoMatrix());
      var1.setVec4(MODELVIEWMAT, this.modelViewMatrix);
      return var1;
   }

   private void prepareUniforms(HandsFramebuffer var1) {
      RenderTarget var2 = mc.gameRenderer.mainRenderTarget();
      if (TextureManager.isVulkan()) {
         RenderSystem.getDevice()
            .createCommandEncoder()
            .copyTextureToTexture(var2.getColorTexture(), var1.getColorTexture(), 0, 0, 0, 0, 0, this.framebufferWidth, this.framebufferHeight);
         this.bindMainFramebuffer();
      } else {
         int var3 = var2.getColorTexture() instanceof GlTexture var4 ? var4.glId() : 0;
         if (var3 != 0) {
            if (this.copyFramebufferId == 0) {
               this.copyFramebufferId = GlStateManager.glGenFramebuffers();
            }

            GlStateManager._glBindFramebuffer(36008, this.copyFramebufferId);
            GlStateManager._glFramebufferTexture2D(36008, 36064, 3553, var3, 0);
            GlStateManager._glBindFramebuffer(36009, var1.fbo());
            GL30.glBlitFramebuffer(0, 0, this.framebufferWidth, this.framebufferHeight, 0, 0, this.framebufferWidth, this.framebufferHeight, 16384, 9728);
            this.bindMainFramebuffer();
         }
      }
   }
}
