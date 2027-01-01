package sg.ec;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector4f;

public final class GlowShader extends Shader {
   private static final String SAMPLER0 = "Sampler0";
   private static final String RADIUS = "radius";
   private HandsFramebuffer verticalBlurBuffer;
   public static final GlowShader INSTANCE = new GlowShader();
   private HandsFramebuffer horizontalBlurBuffer;
   private static final String COLORA = "colorA";
   private ShaderPipelineManager.BlendMode blendMode;
   private static final String TEXELSIZE = "texelSize";
   private static final String PARAMS = "params";
   private static final String RESOLUTION = "resolution";
   private boolean outlineEnabled;
   private int height;
   private HandsFramebuffer smokeFramebuffer;
   private Predicate<EntityRenderState> entityFilter;
   private EntityRenderDispatcher entityRenderDispatcher;
   private HandsFramebuffer glowFramebuffer;
   private static final String DIRECTION = "direction";
   private static final String PROJMAT = "ProjMat";
   private boolean smokeReady;
   private static final String SMOKECOLOR = "smokeColor";
   private boolean glowFilterEnabled;
   private static final String MODELVIEWMAT = "ModelViewMat";
   private GlowShader.GlowRequestBatch pendingSmokeBatch;
   private ShaderUniforms shaderUniforms;
   private CameraRenderState cameraState;
   private int width = -1;
   private static final String ENTITYGLOW = "EntityGlow";
   private GlowShader.GlowEntityBatch pendingGlowBatch;
   private RenderBuffers renderBuffers;
   private static final String COLOR = "color";
   private static final double TWO_PI = Math.PI * 2;
   private static final String TIME = "time";
   private static final String COLORB = "colorB";
   private GpuBuffer vertexBuffer;

   private ShaderUniforms prepareUniforms(ShaderUniforms var1) {
      this.shaderUniforms = var1;
      var1.setVec4();
      this.modelViewMatrix.identity().scale(GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight(), 1.0F);
      var1.setVec4(PROJMAT, this.getOrthoMatrix());
      var1.setVec4(MODELVIEWMAT, this.modelViewMatrix);
      return var1;
   }

   public void prepareUniforms(Matrix4f var1) {
      GlowShader.GlowRequestBatch var2 = this.pendingSmokeBatch;
      this.pendingSmokeBatch = null;
      if (var2 != null && !var2.items.isEmpty()) {
         RenderTarget var3 = mc.gameRenderer.mainRenderTarget();
         if (var3 != null && var3.width > 0 && var3.height > 0) {
            this.ensureInitialized();
            if (!this.failed && this.vertexBuffer != null) {
               this.prepareUniforms(var3.width, var3.height, true, false);
               if (this.smokeFramebuffer != null) {
                  this.prepareUniforms(var2, var1, this.smokeFramebuffer);
                  this.smokeReady = true;
               }
            }
         }
      }
   }

   private void prepareUniforms(GlowShader.GlowRequestBatch var1, Matrix4f var2, HandsFramebuffer var3) {
      SubmitNodeStorage var4 = new SubmitNodeStorage();
      PoseStack var5 = new PoseStack();
      Vec3 var6 = var1.camera.pos;

      for (GlowShader.GlowTargetEntry var8 : var1.items) {
         stripRenderState(var8.state);
         var1.dispatcher.submit(var8.state, var1.camera, var8.x - var6.x(), var8.y - var6.y(), var8.z - var6.z(), var5, var4);
      }

      this.prepareUniforms(var2, var3, false, var4);
   }

   private void prepareUniforms(int var1, int var2, float var3, float var4, float var5) {
      float var6 = (var1 >> 16 & 0xFF) / 255.0F;
      float var7 = (var1 >> 8 & 0xFF) / 255.0F;
      float var8 = (var1 & 0xFF) / 255.0F;
      float var9 = (var1 >>> 24 & 0xFF) / 255.0F;
      if (var9 == 0.0F) {
         var9 = 1.0F;
      }

      float var10 = (var2 >> 16 & 0xFF) / 255.0F;
      float var11 = (var2 >> 8 & 0xFF) / 255.0F;
      float var12 = (var2 & 0xFF) / 255.0F;
      float var13 = (var2 >>> 24 & 0xFF) / 255.0F;
      if (var13 == 0.0F) {
         var13 = 1.0F;
      }

      this.blendMode = ShaderPipelineManager.BlendMode.ALPHA;
      if (TextureManager.isOpenGl()) {
         GlStateManager._enableBlend(0);
         GlStateManager._blendFuncSeparate(770, 771, 1, 1);
         GlStateManager._disableDepthTest();
         GlStateManager._depthMask(false);
         GlStateManager._disableCull();
         GlStateManager._colorMask(15);
      }

      this.bindMainFramebuffer();
      ShaderUniforms var14 = this.prepareUniforms(ShaderRegistry.chamsEsp);
      var14.setVec4(COLORA, var6, var7, var8, var9);
      var14.setVec4(COLORB, var10, var11, var12, var13);
      var14.setVec4(PARAMS, var3, var4, var5, 0.0F);
      var14.setVec4(SAMPLER0, 0, this.glowFramebuffer.colorId());
      this.drawQuad();
   }

   private void prepareUniforms(int var1, int var2, boolean var3, boolean var4) {
      if (var1 != this.width || var2 != this.height) {
         this.releaseFramebuffers();
         this.width = var1;
         this.height = var2;
      }

      if (this.glowFramebuffer == null && !var3) {
         this.glowFramebuffer = new HandsFramebuffer(var1, var2, true, false);
      }

      if (this.smokeFramebuffer == null && var3) {
         this.smokeFramebuffer = new HandsFramebuffer(var1, var2, true, false);
      }

      if (var4) {
         if (this.horizontalBlurBuffer == null) {
            this.horizontalBlurBuffer = new HandsFramebuffer(var1, var2, false, false);
         }

         if (this.verticalBlurBuffer == null) {
            this.verticalBlurBuffer = new HandsFramebuffer(var1, var2, false, false);
         }
      }
   }

   private static float[] prepareUniforms(int var0, float var1) {
      float[] var2 = new float[Math.min(var0 + 1, 32)];

      for (int var3 = 0; var3 < var2.length; var3++) {
         var2[var3] = (float)(Math.exp(-(var3 * var3) / (2.0 * var1 * var1)) / (Math.sqrt(TWO_PI) * var1));
      }

      return var2;
   }

   public void clearGlowFilter() {
      this.glowFilterEnabled = false;
      this.entityFilter = null;
      this.outlineEnabled = false;
   }

   public void prepareUniforms(Matrix4f var1, float var2, int var3, boolean var4) {
      this.prepareUniforms(var1, true, var2, var3, var4, false, 0, 0, 0.0F, 0.0F, 0.0F);
   }

   public void dispose() {
      this.pendingGlowBatch = null;
      this.pendingSmokeBatch = null;
      this.smokeReady = false;
      this.releaseFramebuffers();
   }

   private void prepareUniforms(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      ShaderUniforms var9 = this.prepareUniforms(ShaderRegistry.outlineGlowEsp);
      var9.setVec4(TEXELSIZE, var1, var2);
      var9.setVec4(DIRECTION, var3, var4);
      var9.setVec4(RADIUS, var5);
      var9.setVec4(COLOR, var6, var7, var8);
      var9.setVec4(SAMPLER0, 0, this.glowFramebuffer.colorId());
      this.drawQuad();
   }

   private void restoreRenderState() {
      if (TextureManager.isVulkan()) {
         this.bindMainFramebuffer();
      } else {
         GlStateManager._colorMask(15);
         GlStateManager._depthMask(true);
         GlStateManager._enableDepthTest();
         GlStateManager._enableCull();
         GlStateManager._disableBlend(0);
         GlStateManager._blendFuncSeparate(770, 771, 1, 771);

         for (int var1 = 0; var1 < 2; var1++) {
            GlStateManager._activeTexture(33984 + var1);
            GlStateManager._bindTexture(0);
         }

         GlStateManager._activeTexture(33984);
         this.bindMainFramebuffer();
         this.restoreGlState();
      }
   }

   private void drawQuad() {
      if (TextureManager.isVulkan()) {
         ShaderPipelineManager.buildPipeline(
            this.shaderUniforms,
            this.vertexBuffer,
            4,
            DefaultVertexFormat.POSITION_TEX,
            PrimitiveTopology.TRIANGLE_FAN,
            this.blendMode,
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

   public boolean isEntityGlowEnabled() {
      return this.glowFilterEnabled;
   }

   public void setOutlineEnabled(boolean var1) {
      this.outlineEnabled = var1;
   }

   public void prepareUniforms(CameraRenderState var1, EntityRenderDispatcher var2, RenderBuffers var3) {
      this.cameraState = var1;
      this.entityRenderDispatcher = var2;
      this.renderBuffers = var3;
   }

   private void releaseFramebuffers() {
      this.prepareUniforms(this.glowFramebuffer);
      this.prepareUniforms(this.smokeFramebuffer);
      this.prepareUniforms(this.horizontalBlurBuffer);
      this.prepareUniforms(this.verticalBlurBuffer);
      this.glowFramebuffer = null;
      this.smokeFramebuffer = null;
      this.horizontalBlurBuffer = null;
      this.verticalBlurBuffer = null;
      this.width = -1;
      this.height = -1;
   }

   private GlowShader() {
      this.height = -1;
      this.blendMode = ShaderPipelineManager.BlendMode.ALPHA;
   }

   public void renderSmoke(int var1, float var2, float var3, float var4, float var5, float var6) {
      if (this.smokeReady && this.smokeFramebuffer != null && !(var3 <= 0.0F)) {
         RenderTarget var7 = mc.gameRenderer.mainRenderTarget();
         if (var7 != null && var7.width > 0 && var7.height > 0) {
            this.ensureInitialized();
            if (!this.failed && this.vertexBuffer != null) {
               this.blendMode = ShaderPipelineManager.BlendMode.ALPHA;
               if (TextureManager.isOpenGl()) {
                  GlStateManager._enableBlend(0);
                  GlStateManager._blendFuncSeparate(770, 771, 1, 771);
                  GlStateManager._disableDepthTest();
                  GlStateManager._depthMask(false);
                  GlStateManager._disableCull();
                  GlStateManager._colorMask(15);
               }

               this.bindMainFramebuffer();
               ShaderUniforms var8 = this.prepareUniforms(ShaderRegistry.deathSmoke);
               var8.setColorArgb(SMOKECOLOR, var1);
               var8.setVec4(RESOLUTION, (float)this.width, (float)this.height);
               var8.setVec4(PARAMS, Math.max(0.0F, Math.min(1.0F, var2)), var3, Math.max(0.0F, Math.min(1.0F, var4)), Math.max(0.0F, var5));
               var8.setVec4(TIME, var6);
               var8.setVec4(SAMPLER0, 0, this.smokeFramebuffer.colorId());
               this.drawQuad();
               this.restoreRenderState();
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
      this.vertexBuffer = RenderSystem.getDevice().createBuffer(() -> ENTITYGLOW, 32, var1);
   }

   public boolean isSmokeReady() {
      return this.smokeReady;
   }

   public void prepareUniforms(List<EntityRenderState> var1, CameraRenderState var2, EntityRenderDispatcher var3, RenderBuffers var4) {
      this.pendingGlowBatch = new GlowShader.GlowEntityBatch(var1, var2, var3, var4);
   }

   private void prepareUniforms(GlowShader.GlowEntityBatch var1, Matrix4f var2, HandsFramebuffer var3, boolean var4) {
      SubmitNodeStorage var5 = new SubmitNodeStorage();
      PoseStack var6 = new PoseStack();
      Vec3 var7 = var1.camera.pos;

      for (EntityRenderState var9 : var1.items) {
         stripRenderState(var9);
         var1.dispatcher.submit(var9, var1.camera, var9.x - var7.x(), var9.y - var7.y(), var9.z - var7.z(), var6, var5);
      }

      this.prepareUniforms(var2, var3, var4, var5);
   }

   public boolean hasPendingSmokeBatch() {
      return this.pendingSmokeBatch != null;
   }

   private void prepareUniforms(
      float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10, int var11
   ) {
      ShaderUniforms var12 = this.prepareUniforms(ShaderRegistry.glowEsp);
      var12.setVec4(TEXELSIZE, var1, var2);
      var12.setVec4(DIRECTION, var3, var4);
      var12.setVec4(COLOR, var6, var7, var8, var9);
      var12.setVec4(RADIUS, var5);
      float[] var13 = prepareUniforms(var10, var5 / 2.0F);

      for (int var14 = 0; var14 < var13.length; var14++) {
         var12.setVec4("weights[" + var14 + "]", var13[var14]);
      }

      var12.setVec4(SAMPLER0, 0, var11);
      this.drawQuad();
   }

   public void prepareUniforms(Predicate<EntityRenderState> var1) {
      this.glowFilterEnabled = true;
      this.entityFilter = var1;
   }

   private void prepareUniforms(float var1, int var2, boolean var3) {
      float var4 = 1.0F / this.width;
      float var5 = 1.0F / this.height;
      float var6 = (var1 + 3.0F) / 1.5F;
      float var7 = var1 + 3.0F;
      int var8 = (int)var7;
      float var9 = (var2 >> 16 & 0xFF) / 255.0F;
      float var10 = (var2 >> 8 & 0xFF) / 255.0F;
      float var11 = (var2 & 0xFF) / 255.0F;
      float var12 = (var2 >>> 24 & 0xFF) / 255.0F;
      if (var12 == 0.0F) {
         var12 = 1.0F;
      }

      this.blendMode = ShaderPipelineManager.BlendMode.ALPHA;
      if (TextureManager.isOpenGl()) {
         GlStateManager._enableBlend(0);
         GlStateManager._blendFuncSeparate(770, 771, 1, 1);
         GlStateManager._disableDepthTest();
         GlStateManager._depthMask(false);
         GlStateManager._disableCull();
         GlStateManager._colorMask(15);
      }

      this.horizontalBlurBuffer.bind();
      this.horizontalBlurBuffer.clear();
      this.prepareUniforms(var4, var5, 0.0F, 1.0F, var6, var9, var10, var11);
      this.prepareUniforms(var4, var5, 1.0F, 0.0F, var6, var9, var10, var11);
      this.verticalBlurBuffer.bind();
      this.verticalBlurBuffer.clear();
      this.prepareUniforms(var4, var5, 1.0F, 0.0F, var7, var9, var10, var11, var12, var8, this.horizontalBlurBuffer.colorId());
      this.bindMainFramebuffer();
      this.prepareUniforms(var4, var5, 0.0F, 1.0F, var7, var9, var10, var11, var12, var8, this.verticalBlurBuffer.colorId());
      if (var3) {
         this.bindMainFramebuffer();
         ShaderUniforms var13 = this.prepareUniforms(ShaderRegistry.outlineEsp);
         var13.setVec4(TEXELSIZE, var4, var5);
         var13.setVec4(COLOR, var9, var10, var11, var12);
         var13.setVec4(SAMPLER0, 0, this.glowFramebuffer.colorId());
         this.drawQuad();
      }
   }

   public void invalidateSmoke() {
      this.smokeReady = false;
   }

   public void renderSmokeGradient(int var1, int var2, float var3, float var4, float var5, float var6) {
      if (this.smokeReady && this.smokeFramebuffer != null && !(var3 <= 0.0F)) {
         RenderTarget var7 = mc.gameRenderer.mainRenderTarget();
         if (var7 != null && var7.width > 0 && var7.height > 0) {
            this.ensureInitialized();
            if (!this.failed && this.vertexBuffer != null) {
               float var8 = (var1 >> 16 & 0xFF) / 255.0F;
               float var9 = (var1 >> 8 & 0xFF) / 255.0F;
               float var10 = (var1 & 0xFF) / 255.0F;
               float var11 = (var1 >>> 24 & 0xFF) / 255.0F * var3;
               float var12 = (var2 >> 16 & 0xFF) / 255.0F;
               float var13 = (var2 >> 8 & 0xFF) / 255.0F;
               float var14 = (var2 & 0xFF) / 255.0F;
               float var15 = (var2 >>> 24 & 0xFF) / 255.0F * var3;
               this.blendMode = ShaderPipelineManager.BlendMode.ALPHA;
               if (TextureManager.isOpenGl()) {
                  GlStateManager._enableBlend(0);
                  GlStateManager._blendFuncSeparate(770, 771, 1, 1);
                  GlStateManager._disableDepthTest();
                  GlStateManager._depthMask(false);
                  GlStateManager._disableCull();
                  GlStateManager._colorMask(15);
               }

               this.bindMainFramebuffer();
               ShaderUniforms var16 = this.prepareUniforms(ShaderRegistry.chamsEsp);
               var16.setVec4(COLORA, var8, var9, var10, var11);
               var16.setVec4(COLORB, var12, var13, var14, var15);
               var16.setVec4(PARAMS, var4, var5, var6, 0.0F);
               var16.setVec4(SAMPLER0, 0, this.smokeFramebuffer.colorId());
               this.drawQuad();
               this.restoreRenderState();
            }
         }
      }
   }

   private void prepareUniforms(HandsFramebuffer var1) {
      if (var1 != null) {
         var1.delete();
      }
   }

   public void renderGlowTargets(List<GlowShader.GlowTarget> var1, CameraRenderState var2, EntityRenderDispatcher var3, RenderBuffers var4) {
      List<GlowShader.GlowTargetEntry> var5 = new ArrayList<>(var1.size());

      for (GlowShader.GlowTarget var7 : var1) {
         var5.add(new GlowShader.GlowTargetEntry(var7.state, var7.x, var7.y, var7.z));
      }

      this.pendingSmokeBatch = new GlowShader.GlowRequestBatch(var5, var2, var3, var4);
   }

   public boolean testEntityFilter(EntityRenderState var1) {
      return this.entityFilter != null && this.entityFilter.test(var1);
   }

   private void prepareUniforms(Matrix4f var1, HandsFramebuffer var2, boolean var3, SubmitNodeStorage var4) {
      RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(var2.getColorTexture(), new Vector4f(0.0F), var2.getDepthTexture(), 0.0);
      Matrix4fStack var5 = RenderSystem.getModelViewStack();
      var5.pushMatrix();
      var5.identity();
      var5.mul(var1);
      GpuTextureView var6 = RenderSystem.outputColorTextureOverride;
      GpuTextureView var7 = RenderSystem.outputDepthTextureOverride;
      RenderSystem.outputColorTextureOverride = var2.getColorTextureView();
      GpuTextureView var8 = var3 ? mc.gameRenderer.mainRenderTarget().getDepthTextureView() : null;
      RenderSystem.outputDepthTextureOverride = var8 != null ? var8 : var2.getDepthTextureView();
      if (TextureManager.isOpenGl()) {
         GlStateManager._viewport(0, 0, this.width, this.height);
      }

      mc.gameRenderer.featureRenderDispatcher().renderAllFeatures(var4);
      RenderSystem.outputColorTextureOverride = var6;
      RenderSystem.outputDepthTextureOverride = var7;
      var5.popMatrix();
   }

   public void prepareUniforms(
      Matrix4f var1, boolean var2, float var3, int var4, boolean var5, boolean var6, int var7, int var8, float var9, float var10, float var11
   ) {
      GlowShader.GlowEntityBatch var12 = this.pendingGlowBatch;
      this.pendingGlowBatch = null;
      if (var12 != null && !var12.items.isEmpty()) {
         RenderTarget var13 = mc.gameRenderer.mainRenderTarget();
         if (var13 != null && var13.width > 0 && var13.height > 0) {
            this.ensureInitialized();
            if (!this.failed && this.vertexBuffer != null) {
               this.prepareUniforms(var13.width, var13.height, false, var2);
               if (this.glowFramebuffer != null && (!var2 || this.horizontalBlurBuffer != null && this.verticalBlurBuffer != null)) {
                  this.prepareUniforms(var12, var1, this.glowFramebuffer, this.outlineEnabled);
                  if (var2) {
                     this.prepareUniforms(var3, var4, var5);
                  }

                  if (var6) {
                     this.prepareUniforms(var7, var8, var9, var10, var11);
                  }

                  this.restoreRenderState();
               }
            }
         }
      }
   }

   private static void stripRenderState(EntityRenderState var0) {
      var0.shadowRadius = 0.0F;
      var0.shadowPieces.clear();
      var0.nameTag = null;
      var0.nameTagAttachment = null;
      if (var0 instanceof AvatarRenderState var1) {
         var1.scoreText = null;
      }
   }

   public void getOrthoMatrix(List<GlowShader.GlowTarget> var1) {
      if (this.cameraState != null && !var1.isEmpty()) {
         this.renderGlowTargets(var1, this.cameraState, this.entityRenderDispatcher, this.renderBuffers);
      }
   }

   private record GlowEntityBatch(List<EntityRenderState> items, CameraRenderState camera, EntityRenderDispatcher dispatcher, RenderBuffers renderBuffers) {
   }

   private record GlowRequestBatch(
      List<GlowShader.GlowTargetEntry> items, CameraRenderState camera, EntityRenderDispatcher dispatcher, RenderBuffers renderBuffers
   ) {
   }

   public record GlowTarget(EntityRenderState state, double x, double y, double z, float alpha) {
   }

   private record GlowTargetEntry(EntityRenderState state, double x, double y, double z) {
   }
}
