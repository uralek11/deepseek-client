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
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.WeatherEffectRenderer.ColumnInstance;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.lwjgl.opengl.GL11;

public final class FogShader extends Shader {
   private static final float twoPi = (float) (Math.PI * 2);
   private static final String VISIBILITY = "visibility";
   private static final float FULL_TURN_RADIANS = (float) (Math.PI * 2);
   private static final int QUAD_VERTICES = 6;
   private static final String FOGCOLOR = "fogColor";
   private static FogShader instance;
   private static final String PROJMAT = "ProjMat";
   private static final String MODELVIEWMAT = "ModelViewMat";
   private final SnowEffectRenderer snowRenderer = new SnowEffectRenderer();
   private static final String GOODSNOW_WORLD_FLAKES = "GoodSnow world flakes";

   private static float fract(float var0) {
      return var0 - (float)Math.floor(var0);
   }

   @Override
   protected void init() {
      if (TextureManager.isOpenGl()) {
         this.framebufferId = GlStateManager.glGenFramebuffers();
      }
   }

   private static void writeVertex(ByteBuffer var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      var0.putFloat(var1).putFloat(var2).putFloat(var3);
      var0.putFloat(var4).putFloat(var5);
      var0.put((byte)Mth.clamp(Math.round(var6 * 255.0F), 0, 255));
      var0.put((byte)Mth.clamp(Math.round(var7 * 255.0F), 0, 255));
      var0.put((byte)-1);
      var0.put((byte)Mth.clamp(Math.round(var8 * 255.0F), 0, 255));
   }

   private void restoreRenderState(int var1) {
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
         GlStateManager._glBindFramebuffer(36160, var1);
         this.restoreGlState();
      }
   }

   public void writeVertex(Vec3 var1, WeatherRenderState var2) {
      if (mc.level != null && !var2.snowColumns.isEmpty()) {
         Camera var3 = mc.gameRenderer.mainCamera();
         if (var3.getFluidInCamera() == FogType.NONE) {
            this.ensureInitialized();
            if (!this.failed && ShaderRegistry.goodSnow.getProgramId() != 0) {
               Matrix4f var4 = ProjectionHelper.getBobbingProjectionMatrix();
               Matrix4f var5 = ProjectionHelper.getViewRotationMatrix();
               if (var4 != null && var5 != null) {
                  float var6 = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
                  float var7 = Mth.clamp(Ambience.snowIntensity.get(), 0.5F, 2.0F);
                  ByteBuffer var8 = this.writeVertex(var3, var1, var2, var6, var7);
                  if (var8 == null) {
                     this.snowRenderer.updateAndRender(var1, var2, var5, var4, var7);
                  } else {
                     int var9 = var8.remaining() / 24;
                     if (var9 > 0) {
                        int var10 = TextureManager.isOpenGl() ? GL11.glGetInteger(36006) : 0;
                        this.attachDepthTexture();
                        if (TextureManager.isOpenGl()) {
                           GlStateManager._disableScissorTest();
                           GlStateManager._enableBlend(0);
                           GlStateManager._blendFuncSeparate(770, 771, 1, 771);
                           GlStateManager._disableCull();
                           GlStateManager._enableDepthTest();
                           GlStateManager._depthFunc(518);
                           GlStateManager._depthMask(false);
                           GlStateManager._colorMask(15);
                        }

                        ShaderUniforms var11 = ShaderRegistry.goodSnow
                           .setVec4()
                           .setVec4(PROJMAT, var4)
                           .setVec4(MODELVIEWMAT, var5)
                           .setVec4(FOGCOLOR, Ambience.lastFogRed, Ambience.lastFogBlue, Ambience.lastFogGreen)
                           .setVec4(VISIBILITY, Mth.clamp(var2.intensity * Mth.lerp((var7 - 0.5F) / 1.5F, 0.82F, 1.18F), 0.0F, 1.25F));
                        GpuBuffer var12 = RenderSystem.getDevice().createBuffer(() -> GOODSNOW_WORLD_FLAKES, 32, var8);
                        if (TextureManager.isVulkan()) {
                           ShaderPipelineManager.buildPipeline(
                              var11,
                              var12,
                              var9,
                              DefaultVertexFormat.POSITION_TEX_COLOR,
                              PrimitiveTopology.TRIANGLES,
                              ShaderPipelineManager.BlendMode.ALPHA,
                              true,
                              false,
                              false,
                              false
                           );
                        } else {
                           GlStateHelper.bindVertexArray(DefaultVertexFormat.POSITION_TEX_COLOR, var12);
                           GlStateManager._drawArrays(4, 0, var9);
                        }

                        var12.close();
                        this.restoreRenderState(var10);
                        this.snowRenderer.updateAndRender(var1, var2, var5, var4, var7);
                     }
                  }
               }
            }
         }
      }
   }

   public static FogShader writeVertex() {
      if (instance == null) {
         instance = new FogShader();
      }

      return instance;
   }

   public void reset() {
      this.snowRenderer.reset();
   }

   private ByteBuffer writeVertex(Camera var1, Vec3 var2, WeatherRenderState var3, float var4, float var5) {
      int var6 = var3.snowColumns.size() * 6 * 6 * 24;
      ByteBuffer var7 = ByteBuffer.allocateDirect(var6).order(ByteOrder.nativeOrder());
      Vector3fc var8 = var1.leftVector();
      Vector3fc var9 = var1.upVector();
      float var10 = -var8.x();
      float var11 = -var8.y();
      float var12 = -var8.z();
      float var13 = var9.x();
      float var14 = var9.y();
      float var15 = var9.z();
      float var16 = Math.max(1.0F, var3.radius * var3.radius);
      int var17 = 0;

      for (ColumnInstance var19 : var3.snowColumns) {
         float var20 = (float)(var19.x() + 0.5 - var2.x);
         float var21 = (float)(var19.z() + 0.5 - var2.z);
         float var22 = var20 * var20 + var21 * var21;
         if (!(var22 > var16 * 1.15F)) {
            float var23 = 0.76F + hashToUnitFloat(var19.x(), var19.z(), 91) * 0.52F;
            float var24 = var19.bottomY();
            float var25 = var19.topY();
            float var26 = var25 - var24;
            if (!(var26 < 0.5F)) {
               float var27 = Mth.sqrt(var22 / var16);
               float var28 = 1.0F - (float)Mth.smoothstep(Mth.clamp((var27 - 0.72F) / 0.28F, 0.0F, 1.0F));
               var28 = Mth.lerp(var28, 0.18F, 1.0F);
               float var29 = Mth.lerp(Mth.clamp(var27, 0.0F, 1.0F), 1.0F, 0.46F);
               int var30 = Mth.clamp(Math.round((2.0F + var5 * 2.5F) * var23 * var29), 2, 6);

               for (int var31 = 0; var31 < var30; var31++) {
                  float var32 = hashToUnitFloat(var19.x(), var19.z(), var31 * 17 + 3);
                  float var33 = hashToUnitFloat(var19.x(), var19.z(), var31 * 17 + 5);
                  float var34 = hashToUnitFloat(var19.x(), var19.z(), var31 * 17 + 7);
                  float var35 = hashToUnitFloat(var19.x(), var19.z(), var31 * 17 + 11);
                  float var36 = hashToUnitFloat(var19.x(), var19.z(), var31 * 17 + 13) * twoPi;
                  float var37 = var32 < 0.78F ? 1.0F : 0.48F;
                  float var38 = var32 < 0.5F ? Mth.lerp(var34, 0.38F, 0.72F) : (var32 < 0.78F ? Mth.lerp(var34, 0.58F, 0.98F) : Mth.lerp(var34, 0.95F, 1.45F));
                  float var39 = (float)Math.sin(var4 * 0.31F + var19.x() * 0.37F + var19.z() * 0.29F);
                  float var40 = (float)Math.sin(var4 * (0.52F + var35 * 0.34F) + var36);
                  float var41 = (float)Math.cos(var4 * (0.43F + var33 * 0.29F) + var36 * 1.37F);
                  float var42 = 0.22F + var37 * 0.34F;
                  float var43 = fract(var33 + Ambience.windX.get() * var4 * var42 + var40 * (0.045F + 0.085F * var37) + var39 * 0.025F * var37);
                  float var44 = fract(var35 + Ambience.windZ.get() * var4 * var42 + var41 * (0.04F + 0.075F * var37) - var39 * 0.018F * var37);
                  float var45 = (float)Math.sin(var4 * (0.36F + var33 * 0.18F) + var36) * 0.018F * var37;
                  float var46 = fract(var34 + var4 * var38 / var26 + var45);
                  float var47 = var25 - var46 * var26;
                  float var48 = (float)(var19.x() + var43 - var2.x);
                  float var49 = (float)(var47 - var2.y);
                  float var50 = (float)(var19.z() + var44 - var2.z);
                  float var51 = Mth.sqrt(var48 * var48 + var49 * var49 + var50 * var50);
                  if (!(var51 < 0.9F)) {
                     float var52 = var32 < 0.5F
                        ? Mth.lerp(var35, 0.032F, 0.064F)
                        : (var32 < 0.78F ? Mth.lerp(var35, 0.024F, 0.049F) : Mth.lerp(var35, 0.014F, 0.03F));
                     float var53 = (float)Math.sin(var4 * (1.25F + var34 * 1.7F) + var36);
                     float var54 = 0.32F + 0.68F * Math.abs(var53);
                     float var55 = var52;
                     float var56 = var52 * var54 + var38 * 0.004F;
                     float var57 = var36 + var4 * (var32 < 0.78F ? 0.35F + var33 * 0.9F : 0.12F);
                     float var58 = (float)Math.cos(var57);
                     float var59 = (float)Math.sin(var57);
                     float var60 = var10 * var58 + var13 * var59;
                     float var61 = var11 * var58 + var14 * var59;
                     float var62 = var12 * var58 + var15 * var59;
                     float var63 = -var10 * var59 + var13 * var58;
                     float var64 = -var11 * var59 + var14 * var58;
                     float var65 = -var12 * var59 + var15 * var58;
                     float var66 = 0.68F + var33 * 0.3F;
                     float var67 = var28 * (0.32F + var54 * 0.34F);
                     hashToUnitFloat(
                        var7,
                        var48,
                        var49,
                        var50,
                        var60 * var55,
                        var61 * var55,
                        var62 * var55,
                        var63 * var56,
                        var64 * var56,
                        var65 * var56,
                        var32,
                        var66,
                        Mth.clamp(var67, 0.0F, 1.0F)
                     );
                     var17 += 6;
                  }
               }
            }
         }
      }

      if (var17 == 0) {
         return null;
      }

      var7.flip();
      return var7;
   }

   private static void hashToUnitFloat(
      ByteBuffer var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12
   ) {
      writeVertex(var0, var1 - var4 - var7, var2 - var5 - var8, var3 - var6 - var9, 0.0F, 0.0F, var10, var11, var12);
      writeVertex(var0, var1 + var4 - var7, var2 + var5 - var8, var3 + var6 - var9, 1.0F, 0.0F, var10, var11, var12);
      writeVertex(var0, var1 + var4 + var7, var2 + var5 + var8, var3 + var6 + var9, 1.0F, 1.0F, var10, var11, var12);
      writeVertex(var0, var1 - var4 - var7, var2 - var5 - var8, var3 - var6 - var9, 0.0F, 0.0F, var10, var11, var12);
      writeVertex(var0, var1 + var4 + var7, var2 + var5 + var8, var3 + var6 + var9, 1.0F, 1.0F, var10, var11, var12);
      writeVertex(var0, var1 - var4 + var7, var2 - var5 + var8, var3 - var6 + var9, 0.0F, 1.0F, var10, var11, var12);
   }

   private void attachDepthTexture() {
      this.bindMainFramebuffer();
      if (!TextureManager.isVulkan()) {
         RenderTarget var1 = mc.gameRenderer.mainRenderTarget();
         if (var1.getDepthTexture() instanceof GlTexture var3) {
            GlStateManager._glFramebufferTexture2D(36160, 36096, 3553, var3.glId(), 0);
         }
      }
   }

   private static float hashToUnitFloat(int var0, int var1, int var2) {
      int var3 = var0 * 73428767 ^ var1 * 912931 ^ var2 * 1376312589;
      var3 = (var3 ^ var3 >>> 13) * 1274126177;
      var3 ^= var3 >>> 16;
      return (var3 & 16777215) / 1.6777215E7F;
   }
}
