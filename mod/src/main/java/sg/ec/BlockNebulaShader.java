package sg.ec;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class BlockNebulaShader extends Shader {
   private static final String BLOCK_NEBULA = "block_nebula";
   private static final String TIME = "time";
   private static BlockNebulaShader instance;
   private static final String MODELVIEWMAT = "ModelViewMat";
   private static final String OPACITY = "opacity";
   private static final String COLOR3 = "color3";
   private static final String SPEED = "speed";
   private static final String COLOR2 = "color2";
   private static final String PROJMAT = "ProjMat";
   private static final String COLOR1 = "color1";

   public static BlockNebulaShader getInstance() {
      if (instance == null) {
         instance = new BlockNebulaShader();
      }

      return instance;
   }

   private ByteBuffer getInstance(AABB var1, double var2, double var4, double var6, Direction var8) {
      float var9 = (float)(var1.minX - var2);
      float var10 = (float)(var1.minY - var4);
      float var11 = (float)(var1.minZ - var6);
      float var12 = (float)(var1.maxX - var2);
      float var13 = (float)(var1.maxY - var4);
      float var14 = (float)(var1.maxZ - var6);
      ByteBuffer var15 = ByteBuffer.allocateDirect(720).order(ByteOrder.nativeOrder());
      if (var8 == null || var8 == Direction.DOWN) {
         this.getInstance(var15, var9, var10, var11, var12, var10, var11, var12, var10, var14, var9, var10, var14);
      }

      if (var8 == null || var8 == Direction.UP) {
         this.getInstance(var15, var9, var13, var11, var9, var13, var14, var12, var13, var14, var12, var13, var11);
      }

      if (var8 == null || var8 == Direction.NORTH) {
         this.getInstance(var15, var9, var10, var11, var9, var13, var11, var12, var13, var11, var12, var10, var11);
      }

      if (var8 == null || var8 == Direction.SOUTH) {
         this.getInstance(var15, var9, var10, var14, var12, var10, var14, var12, var13, var14, var9, var13, var14);
      }

      if (var8 == null || var8 == Direction.WEST) {
         this.getInstance(var15, var9, var10, var11, var9, var10, var14, var9, var13, var14, var9, var13, var11);
      }

      if (var8 == null || var8 == Direction.EAST) {
         this.getInstance(var15, var12, var10, var11, var12, var13, var11, var12, var13, var14, var12, var10, var14);
      }

      var15.flip();
      return var15;
   }

   private void getInstance(
      ByteBuffer var1,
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
      float var12,
      float var13
   ) {
      this.getInstance(var1, var2, var3, var4, 0.0F, 0.0F);
      this.getInstance(var1, var5, var6, var7, 1.0F, 0.0F);
      this.getInstance(var1, var8, var9, var10, 1.0F, 1.0F);
      this.getInstance(var1, var2, var3, var4, 0.0F, 0.0F);
      this.getInstance(var1, var8, var9, var10, 1.0F, 1.0F);
      this.getInstance(var1, var11, var12, var13, 0.0F, 1.0F);
   }

   private void bindFramebuffer(RenderTarget var1) {
      if (TextureManager.isVulkan()) {
         TextureManager.setRenderTarget(var1);
      } else {
         GpuTexture var2 = var1.getColorTexture();
         GpuTexture var3 = var1.getDepthTexture();
         if (var2 instanceof GlTexture var4) {
            GlStateManager._glBindFramebuffer(36160, this.framebufferId);
            GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, var4.glId(), 0);
            if (var3 instanceof GlTexture var5) {
               GlStateManager._glFramebufferTexture2D(36160, 36096, 3553, var5.glId(), 0);
            }
         }
      }
   }

   @Override
   protected void init() {
      if (TextureManager.isOpenGl()) {
         this.framebufferId = GlStateManager.glGenFramebuffers();
      }
   }

   public void getInstance(AABB var1, Matrix4f var2, Matrix4f var3, int var4, int var5, int var6, float var7, float var8, Direction var9) {
      this.ensureInitialized();
      if (!this.failed && ShaderRegistry.blockNebula.getProgramId() != 0) {
         RenderTarget var10 = mc.gameRenderer.mainRenderTarget();
         if (var10 != null && var10.width > 0 && var10.height > 0) {
            Vec3 var11 = mc.gameRenderer.mainCamera().position();
            ByteBuffer var12 = this.getInstance(var1, var11.x, var11.y, var11.z, var9);
            int var13 = var12.remaining() / 20;
            if (var13 != 0) {
               GpuBuffer var14 = RenderSystem.getDevice().createBuffer(() -> BLOCK_NEBULA, 32, var12);
               int var15 = TextureManager.isOpenGl() ? GL11.glGetInteger(36006) : 0;
               this.bindFramebuffer(var10);
               if (TextureManager.isOpenGl()) {
                  GlStateManager._viewport(0, 0, var10.width, var10.height);
                  GlStateManager._enableDepthTest();
                  GlStateManager._depthFunc(518);
                  GlStateManager._depthMask(false);
                  GlStateManager._disableCull();
                  GlStateManager._enableBlend(0);
                  GlStateManager._blendFuncSeparate(770, 771, 1, 771);
               }

               float var16 = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
               Matrix4f var17 = ProjectionHelper.getBobbingProjectionMatrix();
               Matrix4f var18 = ProjectionHelper.getViewRotationMatrix();
               if (var17 == null || var18 == null) {
                  var17 = var3;
                  var18 = var2;
               }

               ShaderRegistry.blockNebula
                  .setVec4()
                  .setVec4(PROJMAT, var17)
                  .setVec4(MODELVIEWMAT, var18)
                  .setVec4(TIME, var16)
                  .setVec4(SPEED, var7)
                  .setColorVec3(COLOR1, var4)
                  .setColorVec3(COLOR2, var5)
                  .setColorVec3(COLOR3, var6)
                  .setVec4(OPACITY, var8);
               if (TextureManager.isVulkan()) {
                  ShaderPipelineManager.buildPipeline(
                     ShaderRegistry.blockNebula,
                     var14,
                     var13,
                     DefaultVertexFormat.POSITION_TEX,
                     PrimitiveTopology.TRIANGLES,
                     ShaderPipelineManager.BlendMode.ALPHA,
                     true,
                     false,
                     false,
                     false
                  );
               } else {
                  GlStateHelper.bindVertexArray(DefaultVertexFormat.POSITION_TEX, var14);
                  GlStateManager._drawArrays(4, 0, var13);
               }

               var14.close();
               if (!TextureManager.isVulkan()) {
                  GlStateManager._depthMask(true);
                  GlStateManager._enableDepthTest();
                  GlStateManager._depthFunc(518);
                  GlStateManager._enableCull();
                  GlStateManager._disableBlend(0);
                  GlStateManager._glUseProgram(0);
                  GlStateManager._glBindFramebuffer(36160, var15);
                  this.restoreGlState();
               }
            }
         }
      }
   }

   private void getInstance(ByteBuffer var1, float var2, float var3, float var4, float var5, float var6) {
      var1.putFloat(var2).putFloat(var3).putFloat(var4);
      var1.putFloat(var5).putFloat(var6);
   }
}
