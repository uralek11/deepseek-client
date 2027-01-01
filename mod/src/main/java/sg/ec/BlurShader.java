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
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class BlurShader extends Shader {
   private static final String PROJMAT = "ProjMat";
   private static final String INVPROJ = "InvProj";
   private static final String COLOR3 = "color3";
   private static final String ZENITHCOLOR = "zenithColor";
   private static final String SILVERCOLOR = "silverColor";
   private static final String SUNANGLE = "sunAngle";
   private static final String COLOR1 = "color1";
   private static final String DARKCOLOR = "darkColor";
   private final Matrix4f invViewMatrix;
   private static final String VOIDCOLOR = "voidColor";
   private int downscaleFactor;
   private static final String TIME = "time";
   private static final String FOGCOLOR = "fogColor";
   private static final String NEBULACOLOR1 = "nebulaColor1";
   private static final String NEBULACOLOR2 = "nebulaColor2";
   private static final String CLOUDCOLOR = "cloudColor";
   private static final String SKYCOLOR = "skyColor";
   private static final String AURORACOLOR1 = "auroraColor1";
   private GpuBuffer vertexBuffer;
   private CustomFramebuffer customFramebuffer;
   private static BlurShader instance;
   private static final String EMBERCOLOR = "emberColor";
   private static final String TEXTURES_SKY_HACKER_FACE_MASK_PNG = "textures/sky/hacker_face_mask.png";
   private static final String CODECOLOR = "codeColor";
   private static final String HACKERTEXTURE = "HackerTexture";
   private int framebufferWidth;
   private static final String SPEED = "speed";
   private static final String HORIZONCOLOR = "horizonColor";
   private static final String SUNCOLOR = "sunColor";
   private static final String DISKCOLOR = "diskColor";
   private static final String SAMPLER0 = "Sampler0";
   private static final String GLOWCOLOR = "glowColor";
   private static final String TOPCOLOR = "topColor";
   private static final String RESOLUTION = "resolution";
   private static final String DEEPSEEK = "deepseek";
   private static final String COLOR2 = "color2";
   private static final Identifier hackerFaceTexture = Identifier.fromNamespaceAndPath(BlurShader.DEEPSEEK, BlurShader.TEXTURES_SKY_HACKER_FACE_PNG);
   private static final String AURORACOLOR2 = "auroraColor2";
   private int framebufferHeight;
   private static final String GRIDCOLOR = "gridColor";
   private static final String STARCOLOR = "starColor";
   private static final String SUNENABLED = "sunEnabled";
   private int screenHeight;
   private static final String HACKERMASK = "HackerMask";
   private static final String FLASHCOLOR = "flashColor";
   private static final String BACKGROUNDCOLOR = "backgroundColor";
   private static final String CORONACOLOR = "coronaColor";
   private int screenWidth;
   private static final String MOONCOLOR = "moonColor";
   private static final String MODELVIEWMAT = "ModelViewMat";
   private static final String MASKCOLOR = "maskColor";
   private static final Identifier hackerMaskTexture = Identifier.fromNamespaceAndPath(DEEPSEEK, TEXTURES_SKY_HACKER_FACE_MASK_PNG);
   private static final String INVVIEW = "InvView";
   private static final String SHADERSKY = "ShaderSky";
   private final Matrix4f invProjMatrix = new Matrix4f();
   private ShaderUniforms currentUniforms;
   private static final String BOTTOMCOLOR = "bottomColor";
   private static final String TEXTURES_SKY_HACKER_FACE_PNG = "textures/sky/hacker_face.png";

   private void flushFramebuffer() {
      if (this.downscaleFactor > 1 && this.customFramebuffer != null) {
         this.bindMainFramebuffer();
         if (TextureManager.isVulkan()) {
            this.modelViewMatrix.identity().scale(GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight(), 1.0F);
            this.currentUniforms = ShaderRegistry.skyUpscale;
            this.currentUniforms
               .setVec4()
               .setVec4(PROJMAT, this.getOrthoMatrix())
               .setVec4(MODELVIEWMAT, this.modelViewMatrix)
               .setTexture(SAMPLER0, this.customFramebuffer.getTexture());
            ShaderPipelineManager.buildPipeline(
               this.currentUniforms,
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
            GlStateManager._glBindFramebuffer(36008, this.customFramebuffer.fboId());
            GL30.glBlitFramebuffer(0, 0, this.framebufferWidth, this.framebufferHeight, 0, 0, this.screenWidth, this.screenHeight, 16384, 9729);
         }

         this.downscaleFactor = 1;
      }

      this.bindMainFramebuffer();
      if (!TextureManager.isVulkan()) {
         GlStateManager._depthMask(true);
         GlStateManager._enableDepthTest();
         GlStateManager._depthFunc(518);
         GlStateManager._enableCull();
         GlStateManager._enableBlend(0);
         GlStateManager._blendFuncSeparate(770, 771, 1, 771);
         GlStateManager._glUseProgram(0);
         this.restoreGlState();
      }
   }

   public void renderAuroraSky(int var1, int var2, int var3, float var4, float var5, float var6, float var7) {
      ShaderUniforms var8 = this.beginSkyPass(ShaderRegistry.skyAurora, var4, var5, var6, 2);
      if (var8 != null) {
         var8.setColorVec3(SKYCOLOR, var1).setColorVec3(AURORACOLOR1, var2).setColorVec3(AURORACOLOR2, var3).setVec4(SPEED, var7);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   public void renderCyberSky(int var1, int var2, int var3, float var4, float var5, float var6, float var7) {
      ShaderUniforms var8 = this.beginSkyPass(ShaderRegistry.skyCyber, var4, var5, var6, 1);
      if (var8 != null) {
         var8.setColorVec3(VOIDCOLOR, var1).setColorVec3(GRIDCOLOR, var2).setColorVec3(GLOWCOLOR, var3).setVec4(SPEED, var7);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   public void renderGalaxySky(int var1, int var2, int var3, int var4, float var5, float var6, float var7, float var8) {
      ShaderUniforms var9 = this.beginSkyPass(ShaderRegistry.skyGalaxy, var5, var6, var7, 2);
      if (var9 != null) {
         var9.setColorVec3(VOIDCOLOR, var1)
            .setColorVec3(NEBULACOLOR1, var2)
            .setColorVec3(NEBULACOLOR2, var3)
            .setColorVec3(STARCOLOR, var4)
            .setVec4(SPEED, var8);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   public void renderStormSky(int var1, int var2, int var3, float var4, float var5, float var6, float var7) {
      ShaderUniforms var8 = this.beginSkyPass(ShaderRegistry.skyStorm, var4, var5, var6, 2);
      if (var8 != null) {
         var8.setColorVec3(DARKCOLOR, var1).setColorVec3(CLOUDCOLOR, var2).setColorVec3(FLASHCOLOR, var3).setVec4(SPEED, var7);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   public void renderHackerSky(int var1, int var2, int var3, float var4, float var5, float var6, float var7) {
      ShaderUniforms var8 = this.beginSkyPass(ShaderRegistry.skyHacker, var4, var5, var6, 1);
      if (var8 != null) {
         var8.setColorVec3(BACKGROUNDCOLOR, var1)
            .setColorVec3(CODECOLOR, var2)
            .setColorVec3(MASKCOLOR, var3)
            .setVec4(SPEED, var7)
            .setTexture(HACKERTEXTURE, this.textureGlId(hackerFaceTexture))
            .setVec4(HACKERMASK, 1, this.textureGlId(hackerMaskTexture));
         if (TextureManager.isOpenGl()) {
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
            GL11.glTexParameteri(3553, 10242, 33071);
            GL11.glTexParameteri(3553, 10243, 33071);
         }

         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   public void renderCrimsonSky(float var1, int var2, int var3, int var4, float var5, float var6, float var7, float var8) {
      ShaderUniforms var9 = this.beginSkyPass(ShaderRegistry.skyCrimson, var5, var6, var7, 2);
      if (var9 != null) {
         var9.setVec4(SUNANGLE, var1)
            .setColorVec3(ZENITHCOLOR, var2)
            .setColorVec3(HORIZONCOLOR, var3)
            .setColorVec3(EMBERCOLOR, var4)
            .setVec4(SPEED, var8);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   public static BlurShader getInstance() {
      if (instance == null) {
         instance = new BlurShader();
      }

      return instance;
   }

   public void renderNebulaSky(int var1, int var2, int var3, float var4, float var5, float var6, float var7) {
      ShaderUniforms var8 = this.beginSkyPass(ShaderRegistry.skyNebula, var4, var5, var6, 2);
      if (var8 != null) {
         var8.setColorVec3(COLOR1, var1).setColorVec3(COLOR2, var2).setColorVec3(COLOR3, var3).setVec4(SPEED, var7);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   public void renderBlackHoleSky(int var1, int var2, int var3, float var4, float var5, float var6, float var7) {
      ShaderUniforms var8 = this.beginSkyPass(ShaderRegistry.skyBlackHole, var4, var5, var6, 1);
      if (var8 != null) {
         var8.setColorVec3(VOIDCOLOR, var1).setColorVec3(DISKCOLOR, var2).setColorVec3(GLOWCOLOR, var3).setVec4(SPEED, var7);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   public void renderTexturedSky(float var1, int var2, int var3, int var4, boolean var5, float var6, float var7, float var8) {
      ShaderUniforms var9 = this.beginSkyPass(ShaderRegistry.textSky, var6, var7, var8, 1);
      if (var9 != null) {
         var9.setVec4(SUNANGLE, var1)
            .setColorVec3(TOPCOLOR, var2)
            .setColorVec3(BOTTOMCOLOR, var3)
            .setColorVec3(SUNCOLOR, var4)
            .setVec4(SUNENABLED, var5 ? 1.0F : 0.0F);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   public void renderSunsetSky(float var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, float var9) {
      ShaderUniforms var10 = this.beginSkyPass(ShaderRegistry.skySunset, var6, var7, var8, 1);
      if (var10 != null) {
         var10.setVec4(SUNANGLE, var1)
            .setColorVec3(ZENITHCOLOR, var2)
            .setColorVec3(HORIZONCOLOR, var3)
            .setColorVec3(SUNCOLOR, var4)
            .setColorVec3(GLOWCOLOR, var5)
            .setVec4(SPEED, var9);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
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
      this.vertexBuffer = RenderSystem.getDevice().createBuffer(() -> SHADERSKY, 32, var1);
   }

   public void renderPlasmaSky(int var1, int var2, int var3, float var4, float var5, float var6, float var7) {
      ShaderUniforms var8 = this.beginSkyPass(ShaderRegistry.skyPlasma, var4, var5, var6, 2);
      if (var8 != null) {
         var8.setColorVec3(COLOR1, var1).setColorVec3(COLOR2, var2).setColorVec3(COLOR3, var3).setVec4(SPEED, var7);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   public BlurShader() {
      this.invViewMatrix = new Matrix4f();
      this.downscaleFactor = 1;
   }

   public void renderMoonlightSky(int var1, int var2, int var3, float var4, float var5, float var6, float var7) {
      ShaderUniforms var8 = this.beginSkyPass(ShaderRegistry.skyMoonlight, var4, var5, var6, 1);
      if (var8 != null) {
         var8.setColorVec3(SKYCOLOR, var1).setColorVec3(MOONCOLOR, var2).setColorVec3(SILVERCOLOR, var3).setVec4(SPEED, var7);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }

   private int textureGlId(Identifier var1) {
      AbstractTexture var2 = mc.getTextureManager().getTexture(var1);
      if (TextureManager.isVulkan()) {
         return TextureManager.registerTextureView(var2.getTextureView());
      } else {
         return var2.getTextureView().texture() instanceof GlTexture var4 ? var4.glId() : 0;
      }
   }

   private void resizeFramebuffer(int var1, int var2) {
      if (this.customFramebuffer == null) {
         this.customFramebuffer = new CustomFramebuffer(var1, var2);
      } else {
         this.customFramebuffer.resize(var1, var2);
      }
   }

   private ShaderUniforms beginSkyPass(ShaderUniforms var1, float var2, float var3, float var4, int var5) {
      this.ensureInitialized();
      if (this.failed || this.vertexBuffer == null) {
         return null;
      }

      if (var1.getProgramId() == 0) {
         return null;
      }

      RenderTarget var6 = mc.gameRenderer.mainRenderTarget();
      if (var6 == null) {
         return null;
      }

      this.screenWidth = var6.width;
      this.screenHeight = var6.height;
      if (this.screenWidth > 0 && this.screenHeight > 0) {
         this.downscaleFactor = var5;
         int var7 = this.screenWidth;
         int var8 = this.screenHeight;
         Matrix4f var9 = ProjectionHelper.getProjectionMatrix();
         Matrix4f var10 = ProjectionHelper.getViewRotationMatrix();
         if (var9 != null && var10 != null) {
            var9.invert(this.invProjMatrix);
            var10.invert(this.invViewMatrix);
            if (var5 > 1) {
               this.framebufferWidth = Math.max(1, this.screenWidth / var5);
               this.framebufferHeight = Math.max(1, this.screenHeight / var5);
               this.resizeFramebuffer(this.framebufferWidth, this.framebufferHeight);
               this.customFramebuffer.bind();
               var7 = this.framebufferWidth;
               var8 = this.framebufferHeight;
            } else {
               this.bindMainFramebuffer();
               if (TextureManager.isOpenGl()) {
                  GlStateManager._viewport(0, 0, this.screenWidth, this.screenHeight);
               }
            }

            if (TextureManager.isOpenGl()) {
               GlStateManager._disableDepthTest();
               GlStateManager._depthMask(false);
               GlStateManager._disableBlend(0);
               GlStateManager._disableCull();
               GlStateManager._colorMask(15);
            }

            float var11 = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
            this.modelViewMatrix.identity().scale(GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight(), 1.0F);
            this.currentUniforms = var1;
            var1.setVec4()
               .setVec4(PROJMAT, this.getOrthoMatrix())
               .setVec4(MODELVIEWMAT, this.modelViewMatrix)
               .setVec4(INVPROJ, this.invProjMatrix)
               .setVec4(INVVIEW, this.invViewMatrix)
               .setVec4(RESOLUTION, (float)var7, (float)var8)
               .setVec4(TIME, var11)
               .setVec4(FOGCOLOR, var2, var3, var4);
            return var1;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private void drawFullscreenQuad() {
      if (TextureManager.isVulkan()) {
         ShaderPipelineManager.buildPipeline(
            this.currentUniforms,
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

   public void renderEclipseSky(float var1, int var2, int var3, int var4, float var5, float var6, float var7, float var8) {
      ShaderUniforms var9 = this.beginSkyPass(ShaderRegistry.skyEclipse, var5, var6, var7, 1);
      if (var9 != null) {
         var9.setVec4(SUNANGLE, var1).setColorVec3(SKYCOLOR, var2).setColorVec3(HORIZONCOLOR, var3).setColorVec3(CORONACOLOR, var4).setVec4(SPEED, var8);
         this.drawFullscreenQuad();
         this.flushFramebuffer();
      }
   }
}
