package sg.ec;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class KawaseBlurShader extends Shader {
   private static final String MODELVIEWMAT = "ModelViewMat";
   private int resultTexture;
   private boolean valid;
   private static final String OFFSET = "offset";
   private static final int FRAMEBUFFER_COUNT = 2;
   private static final String SAMPLER0 = "Sampler0";
   private final CustomFramebuffer[] framebuffers = new CustomFramebuffer[2];
   private static final String KAWASEBLUR = "KawaseBlur";
   private static final String RESOLUTION = "resolution";
   public static final KawaseBlurShader INSTANCE = new KawaseBlurShader();
   private GpuBuffer vertexBuffer;
   private static final String PROJMAT = "ProjMat";

   private void resizeFramebuffers(int var1, int var2) {
      for (int var3 = 0; var3 < this.framebuffers.length; var3++) {
         if (this.framebuffers[var3] == null) {
            this.framebuffers[var3] = new CustomFramebuffer(var1, var2);
         } else {
            this.framebuffers[var3].resize(var1, var2);
         }
      }
   }

   private void restoreGlStateInternal() {
      this.bindMainFramebuffer();
      if (!TextureManager.isVulkan()) {
         GlStateManager._depthMask(true);
         GlStateManager._enableDepthTest();
         GlStateManager._depthFunc(518);
         GlStateManager._enableCull();
         GlStateManager._enableBlend(0);
         GlStateManager._glUseProgram(0);
         this.restoreGlState();
      }
   }

   public void invalidate() {
      this.valid = false;
   }

   private void drawQuad(ShaderUniforms var1, int var2) {
      var1.setTexture(SAMPLER0, var2);
      if (TextureManager.isVulkan()) {
         ShaderPipelineManager.buildPipeline(
            var1,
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

   public void drawQuad(float var1, int var2) {
      if (!this.valid) {
         this.computeBlur(var1, var2);
      }
   }

   public void computeBlur(float var1, int var2) {
      Window var3 = mc.getWindow();
      if (var3 != null) {
         int var4 = var3.getWidth();
         int var5 = var3.getHeight();
         if (var4 > 0 && var5 > 0) {
            this.ensureInitialized();
            if (this.vertexBuffer != null) {
               int var6 = Math.max(1, var4 / 2);
               int var7 = Math.max(1, var5 / 2);
               this.resizeFramebuffers(var6, var7);
               ShaderUniforms var8 = ShaderRegistry.blurDown;
               ShaderUniforms var9 = ShaderRegistry.blurUp;
               if (var8.getProgramId() != 0 && var9.getProgramId() != 0) {
                  int var10 = setupBlendFunc();
                  if (var10 != 0) {
                     float var11 = var1 / 2.0F;
                     this.beginBlurPass();
                     this.drawQuad(var8, var6, var7, var11);
                     this.framebuffers[0].bind();
                     this.drawQuad(var8, var10);

                     for (int var12 = 1; var12 < var2; var12++) {
                        int var13 = var12 & 1;
                        this.framebuffers[var13].bind();
                        this.drawQuad(var8, this.framebuffers[var13 ^ 1].getTexture());
                     }

                     this.drawQuad(var9, var6, var7, var11);
                     int var12 = var2 & 1;

                     for (int var13 = 0; var13 < var2; var13++) {
                        int var14 = var12 ^ 1;
                        this.framebuffers[var14].bind();
                        this.drawQuad(var9, this.framebuffers[var12].getTexture());
                        var12 = var14;
                     }

                     this.resultTexture = this.framebuffers[var12].getTexture();
                     this.valid = true;
                     this.restoreGlStateInternal();
                  }
               }
            }
         }
      }
   }

   private static int setupBlendFunc() {
      RenderTarget var0 = mc.gameRenderer.mainRenderTarget();
      if (TextureManager.isVulkan()) {
         return TextureManager.registerTextureView(var0.getColorTextureView());
      } else {
         return var0.getColorTexture() instanceof GlTexture var2 ? var2.glId() : 0;
      }
   }

   private void beginBlurPass() {
      if (!TextureManager.isVulkan()) {
         GlStateManager._disableDepthTest();
         GlStateManager._depthMask(false);
         GlStateManager._disableBlend(0);
         GlStateManager._disableCull();
      }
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
      this.vertexBuffer = RenderSystem.getDevice().createBuffer(() -> KAWASEBLUR, 32, var1);
   }

   public int setupAlphaBlend() {
      return this.resultTexture;
   }

   private KawaseBlurShader() {
   }

   private void drawQuad(ShaderUniforms var1, int var2, int var3, float var4) {
      this.modelViewMatrix.identity().scale(GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight(), 1.0F);
      var1.setVec4()
         .setVec4(PROJMAT, this.getOrthoMatrix())
         .setVec4(MODELVIEWMAT, this.modelViewMatrix)
         .setVec4(OFFSET, var4)
         .setVec4(RESOLUTION, 1.0F / var2, 1.0F / var3);
   }
}
