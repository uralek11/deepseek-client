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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class WorldEspShader implements MinecraftAccess {
   private static final WorldEspShader.EspShaderProgram espShader = new WorldEspShader.EspShaderProgram();
   private static final List<WorldEspShader.EspBoxEntry> boxes = new ArrayList<>();
   private static final WorldEspShader.PositionColorBuffer triangleBuffer = new WorldEspShader.PositionColorBuffer();
   private static final WorldEspShader.PositionColorBuffer BOX_BUFFER = new WorldEspShader.PositionColorBuffer();
   private static final double TWO_PI = Math.PI * 2;
   private static final Map<Identifier, List<WorldEspShader.EspTexturedQuad>> texturedQuads = new LinkedHashMap<>();
   private static final List<WorldEspShader.EspLine> lines = new ArrayList<>();
   private static final double TWO_PI_STEP = Math.PI * 2;
   private static final List<WorldEspShader.EspQuad> quads = new ArrayList<>();
   private static final int CORNER_SEGMENTS = 10;

   public static void render(Matrix4f var0, Matrix4f var1) {
      flushShapes(var0, var1, false, false);
   }

   public static void flushShapes(double var0, double var2, double var4, int var6, double var7, double var9, double var11, int var13, float var14) {
      if (var14 <= 0.0F) {
         flushShapes(var0, var2, var4, var6, var7, var9, var11, var13);
      } else {
         double var15 = var7 - var0;
         double var17 = var9 - var2;
         double var19 = var11 - var4;
         double var21 = var15 * var15 + var17 * var17 + var19 * var19;
         if (!(var21 < 1.0E-12)) {
            Vec3 var23 = mc.gameRenderer.mainCamera().position();
            double var24 = (var0 + var7) * 0.5;
            double var26 = (var2 + var9) * 0.5;
            double var28 = (var4 + var11) * 0.5;
            double var30 = var24 - var23.x;
            double var32 = var26 - var23.y;
            double var34 = var28 - var23.z;
            double var36 = Math.sqrt(var30 * var30 + var32 * var32 + var34 * var34);
            float var38 = var14 * (float)var36;
            double var39 = 1.0 / Math.sqrt(var21);
            double var41 = var15 * var39;
            double var43 = var17 * var39;
            double var45 = var19 * var39;
            double var47 = 0.0;
            double var49 = 1.0;
            double var51 = 0.0;
            if (Math.abs(var43) > 0.99) {
               var47 = 1.0;
               var49 = 0.0;
               var51 = 0.0;
            }

            double var53 = var43 * var51 - var45 * var49;
            double var55 = var45 * var47 - var41 * var51;
            double var57 = var41 * var49 - var43 * var47;
            double var59 = Math.sqrt(var53 * var53 + var55 * var55 + var57 * var57);
            if (!(var59 < 1.0E-12)) {
               var53 /= var59;
               var55 /= var59;
               var57 /= var59;
               double var61 = var43 * var57 - var45 * var55;
               double var63 = var45 * var53 - var41 * var57;
               double var65 = var41 * var55 - var43 * var53;
               double var67 = var38 * 0.5;

               for (int var69 = 0; var69 < 10; var69++) {
                  double var70 = TWO_PI * var69 / 10.0;
                  double var72 = TWO_PI_STEP * (var69 + 1) / 10.0;
                  double var74 = Math.cos(var70);
                  double var76 = Math.sin(var70);
                  double var78 = Math.cos(var72);
                  double var80 = Math.sin(var72);
                  double var82 = var67 * (var74 * var53 + var76 * var61);
                  double var84 = var67 * (var74 * var55 + var76 * var63);
                  double var86 = var67 * (var74 * var57 + var76 * var65);
                  double var88 = var67 * (var78 * var53 + var80 * var61);
                  double var90 = var67 * (var78 * var55 + var80 * var63);
                  double var92 = var67 * (var78 * var57 + var80 * var65);
                  flushShapes(
                     var0 + var82,
                     var2 + var84,
                     var4 + var86,
                     var6,
                     var0 + var88,
                     var2 + var90,
                     var4 + var92,
                     var6,
                     var7 + var88,
                     var9 + var90,
                     var11 + var92,
                     var13,
                     var7 + var82,
                     var9 + var84,
                     var11 + var86,
                     var13
                  );
               }
            }
         }
      }
   }

   private static void flushShapes(WorldEspShader.PositionColorBuffer var0, int var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      var0.putVertex(var2, var3, var4, var1);
      var0.putVertex(var5, var6, var7, var1);
   }

   private static void render(WorldEspShader.PositionColorBuffer var0, AABB var1, double var2, double var4, double var6, int var8) {
      float var9 = (float)(var1.minX - var2);
      float var10 = (float)(var1.minY - var4);
      float var11 = (float)(var1.minZ - var6);
      float var12 = (float)(var1.maxX - var2);
      float var13 = (float)(var1.maxY - var4);
      float var14 = (float)(var1.maxZ - var6);
      flushShapes(var0, var8, var9, var10, var11, var12, var10, var11);
      flushShapes(var0, var8, var12, var10, var11, var12, var10, var14);
      flushShapes(var0, var8, var12, var10, var14, var9, var10, var14);
      flushShapes(var0, var8, var9, var10, var14, var9, var10, var11);
      flushShapes(var0, var8, var9, var13, var11, var12, var13, var11);
      flushShapes(var0, var8, var12, var13, var11, var12, var13, var14);
      flushShapes(var0, var8, var12, var13, var14, var9, var13, var14);
      flushShapes(var0, var8, var9, var13, var14, var9, var13, var11);
      flushShapes(var0, var8, var9, var10, var11, var9, var13, var11);
      flushShapes(var0, var8, var12, var10, var11, var12, var13, var11);
      flushShapes(var0, var8, var12, var10, var14, var12, var13, var14);
      flushShapes(var0, var8, var9, var10, var14, var9, var13, var14);
   }

   public static void renderTextured(Matrix4f var0, Matrix4f var1) {
      render(var0, var1, false);
   }

   private static void flushShapes(
      WorldEspShader.PositionColorBuffer var0,
      int var1,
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
      var0.putVertex(var2, var3, var4, var1);
      var0.putVertex(var5, var6, var7, var1);
      var0.putVertex(var8, var9, var10, var1);
      var0.putVertex(var2, var3, var4, var1);
      var0.putVertex(var8, var9, var10, var1);
      var0.putVertex(var11, var12, var13, var1);
   }

   public static void render(Matrix4f var0, Matrix4f var1, boolean var2) {
      if (!texturedQuads.isEmpty()) {
         Vec3 var3 = mc.gameRenderer.mainCamera().position();
         double var4 = var3.x;
         double var6 = var3.y;
         double var8 = var3.z;
         Matrix4f var10 = ProjectionHelper.getBobbingProjectionMatrix();
         Matrix4f var11 = ProjectionHelper.getViewRotationMatrix();
         if (var10 == null || var11 == null) {
            var10 = var1;
            var11 = var0;
         }

         espShader.draw(var11, var10, texturedQuads, var4, var6, var8, var2);
         texturedQuads.clear();
      }
   }

   public static void flushShapes(double var0, double var2, double var4, int var6, double var7, double var9, double var11, int var13) {
      lines.add(new WorldEspShader.EspLine(var0, var2, var4, var6, var7, var9, var11, var13));
   }

   private static void flushShapes(WorldEspShader.PositionColorBuffer var0, AABB var1, double var2, double var4, double var6, int var8) {
      float var9 = (float)(var1.minX - var2);
      float var10 = (float)(var1.minY - var4);
      float var11 = (float)(var1.minZ - var6);
      float var12 = (float)(var1.maxX - var2);
      float var13 = (float)(var1.maxY - var4);
      float var14 = (float)(var1.maxZ - var6);
      flushShapes(var0, var8, var9, var10, var11, var12, var10, var11, var12, var10, var14, var9, var10, var14);
      flushShapes(var0, var8, var9, var13, var11, var12, var13, var11, var12, var13, var14, var9, var13, var14);
      flushShapes(var0, var8, var9, var10, var11, var12, var10, var11, var12, var13, var11, var9, var13, var11);
      flushShapes(var0, var8, var9, var10, var14, var12, var10, var14, var12, var13, var14, var9, var13, var14);
      flushShapes(var0, var8, var9, var10, var11, var9, var10, var14, var9, var13, var14, var9, var13, var11);
      flushShapes(var0, var8, var12, var10, var11, var12, var10, var14, var12, var13, var14, var12, var13, var11);
   }

   public static void flushShapes(AABB var0, int var1, boolean var2, boolean var3) {
      if (var2 || var3) {
         boxes.add(new WorldEspShader.EspBoxEntry(var0, var1, var2, var3));
      }
   }

   public static void flushShapes(
      double var0,
      double var2,
      double var4,
      int var6,
      double var7,
      double var9,
      double var11,
      int var13,
      double var14,
      double var16,
      double var18,
      int var20,
      double var21,
      double var23,
      double var25,
      int var27
   ) {
      quads.add(new WorldEspShader.EspQuad(var0, var2, var4, var6, var7, var9, var11, var13, var14, var16, var18, var20, var21, var23, var25, var27));
   }

   public static void flushShapes(
      Identifier var0,
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      double var21,
      double var23,
      int var25,
      int var26,
      int var27,
      int var28,
      float var29,
      float var30,
      float var31,
      float var32,
      float var33,
      float var34,
      float var35,
      float var36
   ) {
      texturedQuads.computeIfAbsent(var0, var0x -> new ArrayList<>())
         .add(
            new WorldEspShader.EspTexturedQuad(
               var1,
               var3,
               var5,
               var7,
               var9,
               var11,
               var13,
               var15,
               var17,
               var19,
               var21,
               var23,
               var25,
               var26,
               var27,
               var28,
               var29,
               var30,
               var31,
               var32,
               var33,
               var34,
               var35,
               var36
            )
         );
   }

   public static void flushShapes(Matrix4f var0, Matrix4f var1, boolean var2, boolean var3) {
      if (!boxes.isEmpty() || !lines.isEmpty() || !quads.isEmpty()) {
         Vec3 var4 = mc.gameRenderer.mainCamera().position();
         double var5 = var4.x;
         double var7 = var4.y;
         double var9 = var4.z;
         triangleBuffer.clear();
         BOX_BUFFER.clear();

         for (WorldEspShader.EspBoxEntry var12 : boxes) {
            if (var12.fill) {
               int var13 = (int)((var12.color >>> 24 & 0xFF) * 0.1F);
               int var14 = var13 << 24 | var12.color & 16777215;
               flushShapes(triangleBuffer, var12.box, var5, var7, var9, var14);
            }

            if (var12.outline) {
               render(BOX_BUFFER, var12.box, var5, var7, var9, var12.color);
            }
         }

         for (WorldEspShader.EspLine var12_2 : lines) {
            BOX_BUFFER.putVertex((float)(var12_2.x1 - var5), (float)(var12_2.y1 - var7), (float)(var12_2.z1 - var9), var12_2.c1);
            BOX_BUFFER.putVertex((float)(var12_2.x2 - var5), (float)(var12_2.y2 - var7), (float)(var12_2.z2 - var9), var12_2.c2);
         }

         for (WorldEspShader.EspQuad var12_3 : quads) {
            triangleBuffer.putVertex((float)(var12_3.x1 - var5), (float)(var12_3.y1 - var7), (float)(var12_3.z1 - var9), var12_3.c1);
            triangleBuffer.putVertex((float)(var12_3.x2 - var5), (float)(var12_3.y2 - var7), (float)(var12_3.z2 - var9), var12_3.c2);
            triangleBuffer.putVertex((float)(var12_3.x3 - var5), (float)(var12_3.y3 - var7), (float)(var12_3.z3 - var9), var12_3.c3);
            triangleBuffer.putVertex((float)(var12_3.x1 - var5), (float)(var12_3.y1 - var7), (float)(var12_3.z1 - var9), var12_3.c1);
            triangleBuffer.putVertex((float)(var12_3.x3 - var5), (float)(var12_3.y3 - var7), (float)(var12_3.z3 - var9), var12_3.c3);
            triangleBuffer.putVertex((float)(var12_3.x4 - var5), (float)(var12_3.y4 - var7), (float)(var12_3.z4 - var9), var12_3.c4);
         }

         boxes.clear();
         lines.clear();
         quads.clear();
         if (triangleBuffer.vertexCount != 0 || BOX_BUFFER.vertexCount != 0) {
            Matrix4f var11 = ProjectionHelper.getBobbingProjectionMatrix();
            Matrix4f var12_4 = ProjectionHelper.getViewRotationMatrix();
            if (var11 == null || var12_4 == null) {
               var11 = var1;
               var12_4 = var0;
            }

            espShader.draw(var12_4, var11, triangleBuffer, BOX_BUFFER, var2, var3);
         }
      }
   }

   private WorldEspShader() {
   }

   public static void flushShapes(Matrix4f var0, Matrix4f var1, boolean var2) {
      flushShapes(var0, var1, var2, false);
   }

   private record EspBoxEntry(AABB box, int color, boolean fill, boolean outline) {
   }

   private record EspLine(double x1, double y1, double z1, int c1, double x2, double y2, double z2, int c2) {
   }

   private record EspQuad(
      double x1,
      double y1,
      double z1,
      int c1,
      double x2,
      double y2,
      double z2,
      int c2,
      double x3,
      double y3,
      double z3,
      int c3,
      double x4,
      double y4,
      double z4,
      int c4
   ) {
   }

   private static final class EspShaderProgram extends Shader {
      private void draw(
         WorldEspShader.TexturedVertexBuffer var1,
         double var2,
         double var4,
         double var6,
         float var8,
         float var9,
         int var10,
         double var11,
         double var13,
         double var15
      ) {
         var1.putVertex((float)(var2 - var11), (float)(var4 - var13), (float)(var6 - var15), var8, var9, var10);
      }

      void draw(Matrix4f var1, Matrix4f var2, WorldEspShader.PositionColorBuffer var3, WorldEspShader.PositionColorBuffer var4, boolean var5, boolean var6) {
         if (ShaderRegistry.worldEsp.getProgramId() != 0) {
            this.ensureInitialized();
            int var7 = TextureManager.isOpenGl() ? GL11.glGetInteger(36006) : 0;
            if (var6) {
               this.bindMainRenderTarget();
            } else {
               this.bindMainFramebuffer();
            }

            if (TextureManager.isOpenGl()) {
               GlStateManager._enableBlend(0);
               this.setupBlendFunc(var5);
               GlStateManager._disableCull();
               if (var6) {
                  GlStateManager._enableDepthTest();
                  GlStateManager._depthFunc(518);
                  GlStateManager._depthMask(true);
               } else {
                  GlStateManager._disableDepthTest();
                  GlStateManager._depthMask(false);
               }
            }

            ShaderRegistry.worldEsp.setVec4();
            ShaderRegistry.worldEsp.setVec4("ProjMat", var2);
            ShaderRegistry.worldEsp.setVec4("ModelViewMat", var1);
            if (var3.vertexCount > 0) {
               this.draw(var3, 4, var5, var6);
            }

            if (var4.vertexCount > 0) {
               this.draw(var4, 1, var5, var6);
            }

            if (!TextureManager.isVulkan()) {
               GlStateManager._depthMask(true);
               GlStateManager._enableDepthTest();
               GlStateManager._depthFunc(518);
               GlStateManager._enableCull();
               GlStateManager._disableBlend(0);
               GlStateManager._glUseProgram(0);
               GlStateManager._glBindFramebuffer(36160, var7);
               this.restoreGlState();
            }
         }
      }

      private void draw(WorldEspShader.PositionColorBuffer var1, int var2, boolean var3, boolean var4) {
         ByteBuffer var5 = var1.putVertex();
         GpuBuffer var6 = RenderSystem.getDevice().createBuffer(() -> "world_esp", 32, var5);
         if (TextureManager.isVulkan()) {
            try {
               ShaderPipelineManager.buildPipeline(
                  ShaderRegistry.worldEsp,
                  var6,
                  var1.vertexCount,
                  DefaultVertexFormat.POSITION_COLOR,
                  var2 == 1 ? PrimitiveTopology.DEBUG_LINES : PrimitiveTopology.TRIANGLES,
                  var3 ? ShaderPipelineManager.BlendMode.ADDITIVE : ShaderPipelineManager.BlendMode.ALPHA,
                  var4,
                  var4,
                  false,
                  false
               );
            } finally {
               var6.close();
            }
         } else {
            GlStateHelper.bindVertexArray(DefaultVertexFormat.POSITION_COLOR, var6);
            GlStateManager._drawArrays(var2, 0, var1.vertexCount);
            var6.close();
         }
      }

      private void bindMainRenderTarget() {
         RenderTarget var1 = mc.gameRenderer.mainRenderTarget();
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

               GlStateManager._viewport(0, 0, var1.width, var1.height);
            }
         }
      }

      void draw(Matrix4f var1, Matrix4f var2, Map<Identifier, List<WorldEspShader.EspTexturedQuad>> var3, double var4, double var6, double var8, boolean var10) {
         if (ShaderRegistry.worldTex.getProgramId() != 0) {
            this.ensureInitialized();
            int var11 = TextureManager.isOpenGl() ? GL11.glGetInteger(36006) : 0;
            this.bindMainRenderTarget();
            if (TextureManager.isOpenGl()) {
               GlStateManager._enableBlend(0);
               this.setupBlendFunc(true);
               GlStateManager._disableCull();
               if (var10) {
                  GlStateManager._disableDepthTest();
               } else {
                  GlStateManager._enableDepthTest();
                  GlStateManager._depthFunc(518);
               }

               GlStateManager._depthMask(false);
            }

            ShaderRegistry.worldTex.setVec4();
            ShaderRegistry.worldTex.setVec4("ProjMat", var2);
            ShaderRegistry.worldTex.setVec4("ModelViewMat", var1);

            for (Entry<Identifier, List<WorldEspShader.EspTexturedQuad>> var13 : var3.entrySet()) {
               List<WorldEspShader.EspTexturedQuad> var14 = var13.getValue();
               if (!var14.isEmpty()) {
                  int var15 = RoundedRectShader.drawLine(var13.getKey());
                  ShaderRegistry.worldTex.setTexture("Sampler0", var15);
                  if (TextureManager.isOpenGl()) {
                     GL11.glTexParameteri(3553, 10241, 9729);
                     GL11.glTexParameteri(3553, 10240, 9729);
                  }

                  WorldEspShader.TexturedVertexBuffer var16 = new WorldEspShader.TexturedVertexBuffer(var14.size() * 6);

                  for (WorldEspShader.EspTexturedQuad var18 : var14) {
                     this.draw(var16, var18.x1, var18.y1, var18.z1, var18.u1, var18.v1, var18.c1, var4, var6, var8);
                     this.draw(var16, var18.x2, var18.y2, var18.z2, var18.u2, var18.v2, var18.c2, var4, var6, var8);
                     this.draw(var16, var18.x3, var18.y3, var18.z3, var18.u3, var18.v3, var18.c3, var4, var6, var8);
                     this.draw(var16, var18.x1, var18.y1, var18.z1, var18.u1, var18.v1, var18.c1, var4, var6, var8);
                     this.draw(var16, var18.x3, var18.y3, var18.z3, var18.u3, var18.v3, var18.c3, var4, var6, var8);
                     this.draw(var16, var18.x4, var18.y4, var18.z4, var18.u4, var18.v4, var18.c4, var4, var6, var8);
                  }

                  GpuBuffer var17 = RenderSystem.getDevice().createBuffer(() -> "world_tex", 32, var16.putVertex());
                  if (TextureManager.isVulkan()) {
                     try {
                        ShaderPipelineManager.buildPipeline(
                           ShaderRegistry.worldTex,
                           var17,
                           var16.vertexCount,
                           DefaultVertexFormat.POSITION_TEX_COLOR,
                           PrimitiveTopology.TRIANGLES,
                           ShaderPipelineManager.BlendMode.ADDITIVE,
                           !var10,
                           false,
                           false,
                           false
                        );
                     } finally {
                        var17.close();
                     }
                  } else {
                     GlStateHelper.bindVertexArray(DefaultVertexFormat.POSITION_TEX_COLOR, var17);
                     GlStateManager._drawArrays(4, 0, var16.vertexCount);
                     var17.close();
                  }
               }
            }

            if (!TextureManager.isVulkan()) {
               GlStateManager._depthMask(true);
               GlStateManager._enableDepthTest();
               GlStateManager._depthFunc(518);
               GlStateManager._enableCull();
               GlStateManager._disableBlend(0);
               GlStateManager._glUseProgram(0);
               this.setupBlendFunc(false);
               GlStateManager._glBindFramebuffer(36160, var11);
               this.restoreGlState();
            }
         }
      }

      @Override
      protected void init() {
         if (TextureManager.isOpenGl()) {
            this.framebufferId = GlStateManager.glGenFramebuffers();
         }
      }
   }

   private record EspTexturedQuad(
      double x1,
      double y1,
      double z1,
      double x2,
      double y2,
      double z2,
      double x3,
      double y3,
      double z3,
      double x4,
      double y4,
      double z4,
      int c1,
      int c2,
      int c3,
      int c4,
      float u1,
      float v1,
      float u2,
      float v2,
      float u3,
      float v3,
      float u4,
      float v4
   ) {
   }

   private static final class PositionColorBuffer {
      private ByteBuffer buffer = ByteBuffer.allocateDirect(8192).order(ByteOrder.nativeOrder());
      private int vertexCount;

      private void growBuffer() {
         ByteBuffer var1 = ByteBuffer.allocateDirect(this.buffer.capacity() * 2).order(ByteOrder.nativeOrder());
         this.buffer.flip();
         var1.put(this.buffer);
         this.buffer = var1;
      }

      ByteBuffer putVertex() {
         this.buffer.flip();
         return this.buffer;
      }

      void putVertex(float var1, float var2, float var3, int var4) {
         if (this.buffer.remaining() < 16) {
            this.growBuffer();
         }

         this.buffer.putFloat(var1).putFloat(var2).putFloat(var3);
         this.buffer.put((byte)(var4 >> 16 & 0xFF));
         this.buffer.put((byte)(var4 >> 8 & 0xFF));
         this.buffer.put((byte)(var4 & 0xFF));
         this.buffer.put((byte)(var4 >>> 24 & 0xFF));
         this.vertexCount++;
      }

      void clear() {
         this.buffer.clear();
         this.vertexCount = 0;
      }
   }

   private static final class TexturedVertexBuffer {
      private int vertexCount;
      private final ByteBuffer buffer;

      ByteBuffer putVertex() {
         this.buffer.flip();
         return this.buffer;
      }

      void putVertex(float var1, float var2, float var3, float var4, float var5, int var6) {
         this.buffer.putFloat(var1).putFloat(var2).putFloat(var3);
         this.buffer.putFloat(var4).putFloat(var5);
         this.buffer.put((byte)(var6 >> 16 & 0xFF));
         this.buffer.put((byte)(var6 >> 8 & 0xFF));
         this.buffer.put((byte)(var6 & 0xFF));
         this.buffer.put((byte)(var6 >>> 24 & 0xFF));
         this.vertexCount++;
      }

      TexturedVertexBuffer(int var1) {
         this.buffer = ByteBuffer.allocateDirect(Math.max(64, var1) * 24).order(ByteOrder.nativeOrder());
      }
   }
}
