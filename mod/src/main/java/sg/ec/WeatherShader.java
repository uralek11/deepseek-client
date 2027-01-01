package sg.ec;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.WeatherEffectRenderer.ColumnInstance;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import sg.mx.WeatherEffectRendererMixin;

public final class WeatherShader extends Shader {
   private static final String TEXTURES_ENVIRONMENT_RAIN_PNG = "textures/environment/rain.png";
   private static final Identifier rainTexture = Identifier.withDefaultNamespace(TEXTURES_ENVIRONMENT_RAIN_PNG);
   private static final float twoPi = (float) (Math.PI * 2);
   private static final String SAMPLER0 = "Sampler0";
   private final Matrix4f inverseViewMatrix;
   private static final String FARPLANE = "farPlane";
   private int sceneCopyWidth;
   private final Matrix4f inverseProjectionMatrix = new Matrix4f();
   private GpuBuffer wetnessQuadBuffer;
   private static final String SAMPLER1 = "Sampler1";
   private static final float circleRadians = (float) (Math.PI * 2);
   private static final String WETNESS = "wetness";
   private int blitReadFramebufferId;
   private final ArrayList<WeatherShader.RainSplashParticle> splashParticles;
   private static final String PROJMAT = "ProjMat";
   private float splashSpawnAccumulator;
   private static final String FOGCOLOR = "fogColor";
   private static final String INVPROJ = "InvProj";
   private static final String VISIBILITY = "visibility";
   private static final String MODELVIEWMAT = "ModelViewMat";
   private static final String CAMERAPOSITION = "cameraPosition";
   private static final String INVVIEW = "InvView";
   private static final String WORLDVIEW = "WorldView";
   private static final String GOODRAINWET = "GoodRainWet";
   private HandsFramebuffer sceneCopyFramebuffer;
   private long lastUpdateNanos;
   private static final String TIME = "time";
   private final Random random;
   private static final String WORLDPROJ = "WorldProj";
   private static final String NEARPLANE = "nearPlane";
   private static final double angleRange = (float) (Math.PI * 2);
   private static final String GOODRAIN = "GoodRain";
   private static WeatherShader instance;
   private static final String RESOLUTION = "resolution";
   private static final String RAINSHADOW = "rainShadow";
   private int sceneCopyHeight;

   private void attachDepthTexture() {
      this.bindMainFramebuffer();
      if (!TextureManager.isVulkan()) {
         RenderTarget var1 = mc.gameRenderer.mainRenderTarget();
         if (var1.getDepthTexture() instanceof GlTexture var3) {
            GlStateManager._glFramebufferTexture2D(36160, 36096, 3553, var3.glId(), 0);
         }
      }
   }

   private static void applyWindSway(float[] var0, float var1, Vec3 var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = (var0[0] + (float)var2.x) * 3.0F + (var1 + (float)var2.y) * 0.5F + (var0[1] + (float)var2.z) * 3.0F + var3 * 0.2F;
      var0[0] += (var4 + (float)Math.sin(var8) * var6) * var1 * var7;
      var0[1] += (var5 + (float)Math.cos(var8) * var6) * var1 * var7;
   }

   private int getRainTextureId() {
      AbstractTexture var1 = mc.getTextureManager().getTexture(rainTexture);
      if (TextureManager.isVulkan()) {
         return TextureManager.registerTextureView(var1.getTextureView());
      } else {
         return var1.getTextureView().texture() instanceof GlTexture var3 ? var3.glId() : 0;
      }
   }

   private static void applyWindSway(ByteBuffer var0, float var1, float var2, float var3, float var4, float var5, int var6, float var7) {
      var0.putFloat(var1).putFloat(var2).putFloat(var3);
      var0.putFloat(var4).putFloat(var5);
      var0.put((byte)Mth.clamp((int)(var7 * 255.0F), 0, 255)).put((byte)0).put((byte)0).put((byte)var6);
   }

   public static WeatherShader applyWindSway() {
      if (instance == null) {
         instance = new WeatherShader();
      }

      return instance;
   }

   private static int getRainColor() {
      int var0 = Mth.clamp((int)((Ambience.lastFogRed * 0.62F + 0.28F) * 255.0F), 0, 255);
      int var1 = Mth.clamp((int)((Ambience.lastFogBlue * 0.64F + 0.28F) * 255.0F), 0, 255);
      int var2 = Mth.clamp((int)((Ambience.lastFogGreen * 0.68F + 0.28F) * 255.0F), 0, 255);
      return ColorUtil.rgb(var0, var1, var2, 255);
   }

   public void applyWindSway(Matrix4f var1, Matrix4f var2) {
      if (mc.level != null && Ambience.blockReflections.get()) {
         Camera var3 = mc.gameRenderer.mainCamera();
         if (var3.getFluidInCamera() == FogType.NONE) {
            this.ensureInitialized();
            if (!this.failed && this.wetnessQuadBuffer != null && ShaderRegistry.goodRainWet.getProgramId() != 0 && this.ensureFramebuffer()) {
               RenderTarget var4 = mc.gameRenderer.mainRenderTarget();
               int var5 = TextureManager.isVulkan()
                  ? TextureManager.registerTextureView(var4.getDepthTextureView())
                  : (var4.getDepthTexture() instanceof GlTexture var6_2 ? var6_2.glId() : 0);
               if (var5 != 0) {
                  this.copyMainTargetTo(this.sceneCopyFramebuffer);
                  new Matrix4f(var1).invert(this.inverseProjectionMatrix);
                  new Matrix4f(var2).invert(this.inverseViewMatrix);
                  if (TextureManager.isOpenGl()) {
                     GlStateManager._disableScissorTest();
                  }

                  this.bindMainFramebuffer();
                  this.detachDepthTexture();
                  if (TextureManager.isOpenGl()) {
                     GlStateManager._disableDepthTest();
                     GlStateManager._depthMask(false);
                     GlStateManager._disableBlend(0);
                     GlStateManager._disableCull();
                     GlStateManager._colorMask(15);
                  }

                  float var6 = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
                  this.modelViewMatrix.identity().scale(GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight(), 1.0F);
                  ShaderUniforms var7 = ShaderRegistry.goodRainWet
                     .setVec4()
                     .setVec4(PROJMAT, this.getOrthoMatrix())
                     .setVec4(MODELVIEWMAT, this.modelViewMatrix)
                     .setVec4(INVPROJ, this.inverseProjectionMatrix)
                     .setVec4(INVVIEW, this.inverseViewMatrix)
                     .setVec4(WORLDVIEW, var2)
                     .setVec4(WORLDPROJ, var1)
                     .setVec4(CAMERAPOSITION, (float)var3.position().x, (float)var3.position().y, (float)var3.position().z)
                     .setVec4(FOGCOLOR, Ambience.lastFogRed, Ambience.lastFogBlue, Ambience.lastFogGreen)
                     .setVec4(RESOLUTION, (float)var4.width, (float)var4.height)
                     .setVec4(TIME, var6)
                     .setVec4(NEARPLANE, 0.05F)
                     .setVec4(FARPLANE, mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.depthFar)
                     .setVec4(WETNESS, 1.0F)
                     .setVec4(VISIBILITY, 2.0F)
                     .setVec4(SAMPLER0, 0, this.sceneCopyFramebuffer.colorId());
                  applyWindSway(var7, 1, var5);
                  if (TextureManager.isVulkan()) {
                     ShaderPipelineManager.buildPipeline(
                        var7,
                        this.wetnessQuadBuffer,
                        4,
                        DefaultVertexFormat.POSITION_TEX,
                        PrimitiveTopology.TRIANGLE_FAN,
                        ShaderPipelineManager.BlendMode.NONE,
                        false,
                        false,
                        false,
                        false
                     );
                     this.bindMainFramebuffer();
                  } else {
                     GlStateHelper.bindVertexArray(DefaultVertexFormat.POSITION_TEX, this.wetnessQuadBuffer);
                     GlStateManager._drawArrays(6, 0, 4);
                     GlStateManager._colorMask(15);
                     GlStateManager._depthMask(true);
                     GlStateManager._enableDepthTest();
                     GlStateManager._depthFunc(518);
                     GlStateManager._enableCull();
                     GlStateManager._enableBlend(0);
                     GlStateManager._blendFuncSeparate(770, 771, 1, 771);
                     GlStateManager._activeTexture(33985);
                     GlStateManager._bindTexture(0);
                     GlStateManager._activeTexture(33984);
                     GlStateManager._bindTexture(0);
                     GlStateManager._glUseProgram(0);
                     this.bindMainFramebuffer();
                     this.restoreGlState();
                  }
               }
            }
         }
      }
   }

   private void applyWindSway(WeatherRenderState var1) {
      if (mc.level != null && !var1.rainColumns.isEmpty()) {
         int var2;
         int var3;
         int var4;
         if (this.random.nextFloat() < 0.42F) {
            ColumnInstance var5_2 = (ColumnInstance)var1.rainColumns.get(this.random.nextInt(var1.rainColumns.size()));
            var2 = var5_2.x();
            var3 = var5_2.z();
            var4 = var5_2.bottomY();
         } else {
            Vec3 var5 = mc.gameRenderer.mainCamera().position();
            double var6_2 = this.random.nextDouble() * angleRange;
            double var8_2 = Math.max(28.0, var1.radius * 2.4);
            double var10 = 4.0 + Math.sqrt(this.random.nextDouble()) * (var8_2 - 4.0);
            var2 = Mth.floor(var5.x + Math.cos(var6_2) * var10);
            var3 = Mth.floor(var5.z + Math.sin(var6_2) * var10);
            BlockPos var12 = new BlockPos(var2, Mth.floor(var5.y), var3);
            if (!mc.level.hasChunkAt(var12)) {
               return;
            }

            var4 = mc.level.getHeight(Types.MOTION_BLOCKING, var2, var3);
            BlockPos var13 = new BlockPos(var2, var4, var3);
            if (((Biome)mc.level.getBiome(var13).value()).getPrecipitationAt(var13, mc.level.getSeaLevel()) != Precipitation.RAIN) {
               return;
            }
         }

         BlockPos var5_3 = new BlockPos(var2, var4 - 1, var3);
         BlockState var6 = mc.level.getBlockState(var5_3);
         FluidState var7 = mc.level.getFluidState(var5_3);
         boolean var8 = var7.is(FluidTags.WATER);
         if (!var6.isAir() || var8) {
            double var9 = 0.12 + this.random.nextDouble() * 0.76;
            double var11 = 0.12 + this.random.nextDouble() * 0.76;
            double var13_2 = var6.getCollisionShape(mc.level, var5_3).max(Axis.Y, var9, var11);
            double var15 = Math.max(var13_2, var7.getHeight(mc.level, var5_3));
            if (Double.isFinite(var15)) {
               WeatherShader.RainSplashParticle var17 = new WeatherShader.RainSplashParticle();
               var17.posX = var5_3.getX() + var9;
               var17.posY = var5_3.getY() + var15 + (var8 ? 0.025 : 0.012);
               var17.posZ = var5_3.getZ() + var11;
               var17.isWater = var8;
               var17.age = 0.0F;
               var17.lifetime = var8 ? 1.05F + this.random.nextFloat() * 0.48F : 0.82F + this.random.nextFloat() * 0.38F;
               var17.maxRadius = var8 ? 0.18F + this.random.nextFloat() * 0.09F : 0.13F + this.random.nextFloat() * 0.07F;
               this.splashParticles.add(var17);
            }
         }
      }
   }

   private ByteBuffer applyWindSway(WeatherRenderState var1, Vec3 var2, float[] var3, float[] var4, float var5, float var6, float var7, float var8, float var9) {
      int var10 = var1.rainColumns.size();
      ByteBuffer var11 = ByteBuffer.allocateDirect(var10 * 6 * 24).order(ByteOrder.nativeOrder());
      float var12 = (float)var1.radius * var1.radius;
      int var13 = Mth.floor(var2.x);
      int var14 = Mth.floor(var2.z);
      int var15 = 0;

      for (ColumnInstance var17 : var1.rainColumns) {
         float var18 = (float)(var17.x() + 0.5 - var2.x);
         float var19 = (float)(var17.z() + 0.5 - var2.z);
         float var20 = var18 * var18 + var19 * var19;
         float var21 = Mth.lerp(Math.min(var20 / Math.max(var12, 1.0F), 1.0F), 1.0F, 0.5F) * var1.intensity;
         if (!(var21 <= 0.001F)) {
            int var22 = (var17.z() - var14 + 16) * 32 + var17.x() - var13 + 16;
            if (var22 >= 0 && var22 < 1024) {
               float var23 = applyWindSway(var17.x(), var17.z());
               float var24 = 0.56F + var23 * 0.22F;
               float var25 = var3[var22] * 0.5F * var24;
               float var26 = var4[var22] * 0.5F * var24;
               float var27 = (float)(var17.topY() - var2.y);
               float var28 = (float)(var17.bottomY() - var2.y) + 0.55F;
               if (!(var27 - var28 < 0.6F)) {
                  float var29 = var17.uOffset();
                  float var30 = var17.uOffset() + 1.0F;
                  float var31 = var17.bottomY() * 0.25F + var17.vOffset();
                  float var32 = var17.topY() * 0.25F + var17.vOffset();
                  int var33 = Mth.clamp((int)(var21 * (0.72F + var23 * 0.28F) * 255.0F), 0, 255);
                  float[] var34 = new float[]{var18, var19};
                  float[] var35 = new float[]{var18, var19};
                  applyWindSway(var34, Math.max(var27, 0.25F), var2, var5, var6, var7, var8, var9);
                  applyWindSway(var35, Math.max(var28, 0.25F), var2, var5, var6, var7, var8, var9);
                  float[] var36 = new float[]{var34[0] - var25, var34[1] - var26};
                  float[] var37 = new float[]{var34[0] + var25, var34[1] + var26};
                  float[] var38 = new float[]{var35[0] - var25, var35[1] - var26};
                  float[] var39 = new float[]{var35[0] + var25, var35[1] + var26};
                  applyWindSway(var11, var36[0], var27, var36[1], var29, var31, var33, 1.0F);
                  applyWindSway(var11, var37[0], var27, var37[1], var30, var31, var33, 1.0F);
                  applyWindSway(var11, var39[0], var28, var39[1], var30, var32, var33, 0.0F);
                  applyWindSway(var11, var36[0], var27, var36[1], var29, var31, var33, 1.0F);
                  applyWindSway(var11, var39[0], var28, var39[1], var30, var32, var33, 0.0F);
                  applyWindSway(var11, var38[0], var28, var38[1], var29, var32, var33, 0.0F);
                  var15 += 6;
               }
            }
         }
      }

      if (var15 == 0) {
         return null;
      }

      var11.flip();
      return var11;
   }

   private boolean ensureFramebuffer() {
      RenderTarget var1 = mc.gameRenderer.mainRenderTarget();
      if (var1 == null || var1.width <= 0 || var1.height <= 0) {
         return false;
      }

      if (var1.width == this.sceneCopyWidth && var1.height == this.sceneCopyHeight && this.sceneCopyFramebuffer != null) {
         return true;
      }

      if (this.sceneCopyFramebuffer != null) {
         this.sceneCopyFramebuffer.delete();
         this.sceneCopyFramebuffer = null;
      }

      this.sceneCopyFramebuffer = new HandsFramebuffer(var1.width, var1.height, false, false);
      this.sceneCopyWidth = var1.width;
      this.sceneCopyHeight = var1.height;
      return true;
   }

   private void detachDepthTexture() {
      if (!TextureManager.isVulkan()) {
         GlStateManager._glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
      }
   }

   private static void applyWindSway(ShaderUniforms var0, int var1, int var2) {
      if (var2 != 0) {
         var0.setVec4(SAMPLER1, var1, var2);
         if (!TextureManager.isVulkan()) {
            GlStateManager._activeTexture(33984 + var1);
            GL11.glTexParameteri(3553, 34892, 0);
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            GL11.glTexParameteri(3553, 10242, 33071);
            GL11.glTexParameteri(3553, 10243, 33071);
            GlStateManager._activeTexture(33984);
         }
      }
   }

   public WeatherShader() {
      this.inverseViewMatrix = new Matrix4f();
      this.sceneCopyWidth = -1;
      this.sceneCopyHeight = -1;
      this.blitReadFramebufferId = 0;
      this.splashParticles = new ArrayList<>();
      this.random = new Random();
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
      this.wetnessQuadBuffer = RenderSystem.getDevice().createBuffer(() -> GOODRAINWET, 32, var1);
   }

   private void applyWindSway(WeatherRenderState var1, Matrix4f var2, Matrix4f var3) {
      long var4 = System.nanoTime();
      if (this.lastUpdateNanos != 0L && var4 - this.lastUpdateNanos > 500000000L) {
         this.splashParticles.clear();
         this.splashSpawnAccumulator = 0.0F;
      }

      float var6 = this.lastUpdateNanos == 0L ? 0.016666668F : Math.min((float)(var4 - this.lastUpdateNanos) / 1.0E9F, 0.05F);
      this.lastUpdateNanos = var4;

      for (int var7 = this.splashParticles.size() - 1; var7 >= 0; var7--) {
         WeatherShader.RainSplashParticle var8 = this.splashParticles.get(var7);
         var8.age += var6;
         if (var8.age >= var8.lifetime) {
            this.splashParticles.remove(var7);
         }
      }

      float var7_2 = Mth.clamp(var1.intensity * 2.0F, 0.0F, 2.0F);
      this.splashSpawnAccumulator += var6 * 82.0F * var7_2;
      int var8_2 = Math.min(8, (int)this.splashSpawnAccumulator);
      this.splashSpawnAccumulator -= var8_2;

      for (int var9 = 0; var9 < var8_2 && this.splashParticles.size() < 240; var9++) {
         this.applyWindSway(var1);
      }

      int var9 = getRainColor();

      for (WeatherShader.RainSplashParticle var11 : this.splashParticles) {
         float var12 = Mth.clamp(var11.age / var11.lifetime, 0.0F, 1.0F);
         float var13 = 1.0F - (float)Math.pow(1.0F - var12, 2.35F);
         float var14 = (float)Mth.smoothstep(Mth.clamp(var12 / 0.075F, 0.0F, 1.0F));
         float var15 = 1.0F - (float)Mth.smoothstep(Mth.clamp((var12 - 0.46F) / 0.54F, 0.0F, 1.0F));
         float var16 = var14 * var15;
         float var17 = var16 * (var11.isWater ? 0.06F : 0.072F) * Mth.clamp(2.0F, 0.0F, 1.2F);
         float var18 = Mth.lerp(var13, 0.035F, var11.maxRadius);
         float var19 = Mth.lerp(var12, 0.012F, 0.0055F);
         applyWindSway(var11.posX, var11.posY, var11.posZ, var18, var19, ColorUtil.applyAlphaFactor(var9, var17));
      }

      if (!this.splashParticles.isEmpty()) {
         WorldEspShader.flushShapes(var3, var2, false, true);
      }
   }

   private static float applyWindSway(int var0, int var1) {
      int var2 = var0 * 73428767 ^ var1 * 912931;
      var2 = (var2 ^ var2 >>> 13) * 1274126177;
      var2 ^= var2 >>> 16;
      return (var2 & 65535) / 65535.0F;
   }

   public void applyWindSway(WeatherEffectRenderer var1, Vec3 var2, WeatherRenderState var3) {
      if (!var3.rainColumns.isEmpty() && mc.level != null) {
         Camera var4 = mc.gameRenderer.mainCamera();
         if (var4.getFluidInCamera() == FogType.NONE) {
            this.ensureInitialized();
            if (!this.failed && ShaderRegistry.goodRain.getProgramId() != 0) {
               Matrix4f var5 = ProjectionHelper.getBobbingProjectionMatrix();
               Matrix4f var6 = ProjectionHelper.getViewRotationMatrix();
               if (var5 != null && var6 != null) {
                  int var7 = this.getRainTextureId();
                  if (var7 != 0) {
                     WeatherEffectRendererMixin var8 = (WeatherEffectRendererMixin)var1;
                     float[] var9 = var8.getColumnSizeX();
                     float[] var10 = var8.getColumnSizeZ();
                     float var11 = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
                     float var12 = Ambience.windX.get();
                     float var13 = Ambience.windZ.get();
                     float var14 = 0.0F;
                     float var15 = mc.level.getBrightness(LightLayer.SKY, BlockPos.containing(var2)) / 15.0F;
                     ByteBuffer var16 = this.applyWindSway(var3, var2, var9, var10, var11, var12, var13, var14, var15);
                     if (var16 != null) {
                        int var17 = var16.remaining() / 24;
                        if (var17 > 0) {
                           int var18 = TextureManager.isOpenGl() ? GL11.glGetInteger(36006) : 0;
                           this.attachDepthTexture();
                           if (TextureManager.isOpenGl()) {
                              GlStateManager._enableBlend(0);
                              GlStateManager._blendFuncSeparate(770, 771, 1, 771);
                              GlStateManager._disableCull();
                              GlStateManager._enableDepthTest();
                              GlStateManager._depthFunc(518);
                              GlStateManager._depthMask(false);
                              GlStateManager._enablePolygonOffset();
                              GlStateManager._polygonOffset(1.5F, 4.0F);
                              GlStateManager._colorMask(15);
                           }

                           ShaderUniforms var19 = ShaderRegistry.goodRain.setVec4();
                           var19.setVec4(PROJMAT, var5)
                              .setVec4(MODELVIEWMAT, var6)
                              .setVec4(FOGCOLOR, Ambience.lastFogRed, Ambience.lastFogBlue, Ambience.lastFogGreen)
                              .setVec4(VISIBILITY, 2.0F)
                              .setVec4(RAINSHADOW, 1.0F)
                              .setVec4(WETNESS, 1.0F)
                              .setTexture(SAMPLER0, var7);
                           if (TextureManager.isOpenGl()) {
                              GL11.glTexParameteri(3553, 10242, 33071);
                              GL11.glTexParameteri(3553, 10243, 10497);
                              GL11.glTexParameteri(3553, 10241, 9729);
                              GL11.glTexParameteri(3553, 10240, 9729);
                           }

                           GpuBuffer var20 = RenderSystem.getDevice().createBuffer(() -> GOODRAIN, 32, var16);
                           if (TextureManager.isVulkan()) {
                              ShaderPipelineManager.buildPipeline(
                                 var19,
                                 var20,
                                 var17,
                                 DefaultVertexFormat.POSITION_TEX_COLOR,
                                 PrimitiveTopology.TRIANGLES,
                                 ShaderPipelineManager.BlendMode.ALPHA,
                                 true,
                                 false,
                                 false,
                                 false
                              );
                           } else {
                              GlStateHelper.bindVertexArray(DefaultVertexFormat.POSITION_TEX_COLOR, var20);
                              GlStateManager._drawArrays(4, 0, var17);
                           }

                           var20.close();
                           if (TextureManager.isVulkan()) {
                              this.bindMainFramebuffer();
                              this.applyWindSway(var3, var5, var6);
                           } else {
                              GlStateManager._disablePolygonOffset();
                              GlStateManager._polygonOffset(0.0F, 0.0F);
                              GlStateManager._depthMask(true);
                              GlStateManager._enableDepthTest();
                              GlStateManager._depthFunc(518);
                              GlStateManager._enableCull();
                              GlStateManager._disableBlend(0);
                              GlStateManager._activeTexture(33984);
                              GlStateManager._bindTexture(0);
                              GlStateManager._glUseProgram(0);
                              this.detachDepthTexture();
                              GlStateManager._glBindFramebuffer(36160, var18);
                              this.restoreGlState();
                              this.applyWindSway(var3, var5, var6);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void copyMainTargetTo(HandsFramebuffer var1) {
      RenderTarget var2 = mc.gameRenderer.mainRenderTarget();
      if (TextureManager.isVulkan()) {
         RenderSystem.getDevice()
            .createCommandEncoder()
            .copyTextureToTexture(var2.getColorTexture(), var1.getColorTexture(), 0, 0, 0, 0, 0, this.sceneCopyWidth, this.sceneCopyHeight);
         this.bindMainFramebuffer();
      } else {
         int var3 = var2.getColorTexture() instanceof GlTexture var4 ? var4.glId() : 0;
         if (var3 != 0) {
            if (this.blitReadFramebufferId == 0) {
               this.blitReadFramebufferId = GlStateManager.glGenFramebuffers();
            }

            GlStateManager._glBindFramebuffer(36008, this.blitReadFramebufferId);
            GlStateManager._glFramebufferTexture2D(36008, 36064, 3553, var3, 0);
            GlStateManager._glBindFramebuffer(36009, var1.fbo());
            GL30.glBlitFramebuffer(0, 0, this.sceneCopyWidth, this.sceneCopyHeight, 0, 0, this.sceneCopyWidth, this.sceneCopyHeight, 16384, 9728);
            this.bindMainFramebuffer();
         }
      }
   }

   private static void applyWindSway(double var0, double var2, double var4, float var6, float var7, int var8) {
      int var9 = ColorUtil.applyAlphaFactor(var8, 0.0F);
      float var10 = Math.max(0.0F, var6 - var7);
      float var11 = var6 + var7;

      for (int var12 = 0; var12 < 24; var12++) {
         double var13 = var12 * circleRadians / 24.0;
         double var15 = (var12 + 1) * twoPi / 24.0;
         double var17 = Math.cos(var13);
         double var19 = Math.sin(var13);
         double var21 = Math.cos(var15);
         double var23 = Math.sin(var15);
         WorldEspShader.flushShapes(
            var0 + var17 * var10,
            var2,
            var4 + var19 * var10,
            var9,
            var0 + var17 * var6,
            var2,
            var4 + var19 * var6,
            var8,
            var0 + var21 * var6,
            var2,
            var4 + var23 * var6,
            var8,
            var0 + var21 * var10,
            var2,
            var4 + var23 * var10,
            var9
         );
         WorldEspShader.flushShapes(
            var0 + var17 * var6,
            var2,
            var4 + var19 * var6,
            var8,
            var0 + var17 * var11,
            var2,
            var4 + var19 * var11,
            var9,
            var0 + var21 * var11,
            var2,
            var4 + var23 * var11,
            var9,
            var0 + var21 * var6,
            var2,
            var4 + var23 * var6,
            var8
         );
      }
   }

   public void reset() {
      if (this.sceneCopyFramebuffer != null) {
         this.sceneCopyFramebuffer.delete();
         this.sceneCopyFramebuffer = null;
      }

      this.sceneCopyWidth = -1;
      this.sceneCopyHeight = -1;
      this.splashParticles.clear();
      this.splashSpawnAccumulator = 0.0F;
      this.lastUpdateNanos = 0L;
   }

   public void renderScreenOverlay() {
      Matrix4f var1 = ProjectionHelper.getBobbingProjectionMatrix();
      Matrix4f var2 = ProjectionHelper.getViewRotationMatrix();
      if (var1 != null && var2 != null) {
         this.applyWindSway(var1, var2);
      }
   }

   private static final class RainSplashParticle {
      private double posZ;
      private double posY;
      private double posX;
      private float maxRadius;
      private boolean isWater;
      private float age;
      private float lifetime;
   }
}
