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
import org.joml.Matrix4f;

public final class BlurFogShader extends Shader {
   private static final String BLURFOG = "blurFog";
   private static final String FOGEND = "fogEnd";
   private static BlurFogShader instance;
   private static final String FARPLANE = "farPlane";
   private GpuBuffer vertexBuffer;
   private static final String BLURSKY = "blurSky";
   private static final String NEARPLANE = "nearPlane";
   private static final String MODELVIEWMAT = "ModelViewMat";
   private static final String FOGSTART = "fogStart";
   private static final String AMBIENCEBLUR = "AmbienceBlur";
   private static final String SAMPLER1 = "Sampler1";
   private static final String PROJMAT = "ProjMat";
   private static final String INVPROJ = "InvProj";
   private static final String SAMPLER0 = "Sampler0";

   public static BlurFogShader getInstance() {
      if (instance == null) {
         instance = new BlurFogShader();
      }

      return instance;
   }

   private void restoreGlStateInternal() {
      this.bindMainFramebuffer();
      if (!TextureManager.isVulkan()) {
         GlStateManager._depthMask(true);
         GlStateManager._enableDepthTest();
         GlStateManager._depthFunc(518);
         GlStateManager._enableCull();
         GlStateManager._enableBlend(0);
         GlStateManager._blendFuncSeparate(770, 771, 1, 771);
         GlStateManager._activeTexture(33984);
         GlStateManager._bindTexture(0);
         GlStateManager._glUseProgram(0);
         this.restoreGlState();
      }
   }

   public void getInstance(boolean var1, boolean var2, float var3, float var4, float var5) {
      float var6 = mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.depthFar;
      boolean var7 = var2 && var4 < var6;
      if (var1 || var7) {
         this.ensureInitialized();
         if (!this.failed && this.vertexBuffer != null) {
            ShaderUniforms var8 = ShaderRegistry.ambienceBlur;
            if (var8.getProgramId() != 0) {
               RenderTarget var9 = mc.gameRenderer.mainRenderTarget();
               if (var9 != null && var9.width > 0 && var9.height > 0) {
                  int var10 = TextureManager.isVulkan()
                     ? TextureManager.registerTextureView(var9.getDepthTextureView())
                     : (var9.getDepthTexture() instanceof GlTexture var11_2 ? var11_2.glId() : 0);
                  if (var10 != 0) {
                     Matrix4f var11 = ProjectionHelper.getBobbingProjectionMatrix();
                     if (var11 != null) {
                        Matrix4f var12 = var11.invert(new Matrix4f());
                        if (TextureManager.isOpenGl()) {
                           GlStateManager._disableScissorTest();
                        }

                        KawaseBlurShader.INSTANCE.drawQuad(var3, 4);
                        int var13 = KawaseBlurShader.INSTANCE.setupAlphaBlend();
                        if (var13 == 0) {
                           this.restoreGlStateInternal();
                        } else {
                           this.bindMainFramebuffer();
                           if (TextureManager.isOpenGl()) {
                              GlStateManager._disableDepthTest();
                              GlStateManager._depthMask(false);
                              GlStateManager._enableBlend(0);
                              this.setupBlendFunc(false);
                              GlStateManager._disableCull();
                              GlStateManager._colorMask(15);
                           }

                           this.modelViewMatrix.identity().scale(GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight(), 1.0F);
                           var8.setVec4()
                              .setVec4(PROJMAT, this.getOrthoMatrix())
                              .setVec4(MODELVIEWMAT, this.modelViewMatrix)
                              .setVec4(BLURSKY, var1 ? 1.0F : 0.0F)
                              .setVec4(BLURFOG, var7 ? 1.0F : 0.0F)
                              .setVec4(FOGSTART, var4)
                              .setVec4(FOGEND, var5)
                              .setVec4(NEARPLANE, 0.05F)
                              .setVec4(FARPLANE, var6)
                              .setVec4(INVPROJ, var12)
                              .setVec4(SAMPLER0, 0, var13)
                              .setVec4(SAMPLER1, 1, var10);
                           if (TextureManager.isVulkan()) {
                              ShaderPipelineManager.buildPipeline(
                                 var8,
                                 this.vertexBuffer,
                                 4,
                                 DefaultVertexFormat.POSITION_TEX,
                                 PrimitiveTopology.TRIANGLE_FAN,
                                 ShaderPipelineManager.BlendMode.ALPHA,
                                 false,
                                 false,
                                 false,
                                 false
                              );
                           } else {
                              GlStateHelper.bindVertexArray(DefaultVertexFormat.POSITION_TEX, this.vertexBuffer);
                              GlStateManager._drawArrays(GlConst.toGl(PrimitiveTopology.TRIANGLE_FAN), 0, 4);
                           }

                           this.restoreGlStateInternal();
                        }
                     }
                  }
               }
            }
         }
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
      this.vertexBuffer = RenderSystem.getDevice().createBuffer(() -> AMBIENCEBLUR, 32, var1);
   }
}
