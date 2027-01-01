package sg.ec;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

public final class MsdfFontShader {
   private static final MsdfFontShader.TextQuadShader QUAD_SHADER = new MsdfFontShader.TextQuadShader();
   private static final FloatArrayList pendingVertices = new FloatArrayList();
   private static boolean recording;
   private static final String TEXT = "text";
   private static final String DEEPSEEK_MSDF_FONT_ATLAS = "DeepSeek MSDF font atlas";

   private static void runBatch(Matrix3x2fc var0, int var1, boolean var2, float var3, float var4, Runnable var5) {
      QUAD_SHADER.draw(var0, var1, var2, var3, var4);

      try {
         var5.run();
      } finally {
         QUAD_SHADER.flush();
      }
   }

   public static int drawText(BufferedImage var0) {
      if (TextureManager.isVulkan()) {
         return TextureManager.setRenderTarget(DEEPSEEK_MSDF_FONT_ATLAS, var0);
      }

      int var1 = var0.getWidth();
      int var2 = var0.getHeight();
      int[] var3 = var0.getRGB(0, 0, var1, var2, null, 0, var1);
      ByteBuffer var4 = MemoryUtil.memAlloc(var1 * var2 * 4);

      for (int var8 : var3) {
         var4.put((byte)(var8 >> 16 & 0xFF));
         var4.put((byte)(var8 >> 8 & 0xFF));
         var4.put((byte)(var8 & 0xFF));
         var4.put((byte)(var8 >> 24 & 0xFF));
      }

      var4.flip();
      int var5 = GlStateManager._genTexture();
      GlStateManager._bindTexture(var5);
      GlStateManager._texParameter(3553, 10241, 9729);
      GlStateManager._texParameter(3553, 10240, 9729);
      GlStateManager._texParameter(3553, 10242, 33071);
      GlStateManager._texParameter(3553, 10243, 33071);
      GlStateManager._pixelStore(3317, 4);
      GlStateManager._pixelStore(3314, 0);
      GlStateManager._pixelStore(3315, 0);
      GlStateManager._pixelStore(3316, 0);
      GlStateManager._texImage2D(3553, 0, 6408, var1, var2, 0, 6408, 5121, var4);
      MemoryUtil.memFree(var4);
      return var5;
   }

   static void runBatch(
      float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
   ) {
      if (recording) {
         pendingVertices.add(var0);
         pendingVertices.add(var1);
         pendingVertices.add(var2);
         pendingVertices.add(var3);
         pendingVertices.add(var4);
         pendingVertices.add(var5);
         pendingVertices.add(var6);
         pendingVertices.add(var7);
         pendingVertices.add(var8);
         pendingVertices.add(var9);
         pendingVertices.add(var10);
         pendingVertices.add(var11);
      } else {
         QUAD_SHADER.draw(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
      }
   }

   public static void drawText(Matrix3x2fc var0, int var1, Runnable var2) {
      drawText(var0, var1, false, 0.0F, 1.0F, var2);
   }

   private MsdfFontShader() {
   }

   public static void drawText(Matrix3x2fc var0, int var1, boolean var2, float var3, float var4, Runnable var5) {
      IntArrayBuilder var6 = PanelRecorder.captureToFramebuffer();
      if (var6 == null) {
         if (RenderTaskQueue.isPassActive()) {
            Matrix3x2fc var7 = new Matrix3x2f(var0);
            RenderTaskQueue.runTaskLists(() -> runBatch(var7, var1, var2, var3, var4, var5));
         } else {
            runBatch(var0, var1, var2, var3, var4, var5);
         }
      } else {
         Matrix3x2fc var7 = new Matrix3x2f(var0);
         var6.addString(TEXT);
         var6.addInt(var1);
         var6.addInt(var2 ? 1 : 0);
         var6.addFloat(var3);
         var6.addFloat(var4);
         var6.addFloat(var0.m00());
         var6.addFloat(var0.m01());
         var6.addFloat(var0.m10());
         var6.addFloat(var0.m11());
         var6.addFloat(var0.m20());
         var6.addFloat(var0.m21());
         pendingVertices.clear();
         recording = true;

         try {
            var5.run();
         } finally {
            recording = false;
         }

         float[] var8 = pendingVertices.toFloatArray();
         var6.addInt(var8.length);

         for (float var12 : var8) {
            var6.addFloat(var12);
         }

         PanelRecorder.composeFramebuffers(
            () -> runBatch(
               var7,
               var1,
               var2,
               var3,
               var4,
               () -> {
                  for (int var1xx = 0; var1xx < var8.length; var1xx += 12) {
                     QUAD_SHADER.draw(
                        var8[var1xx],
                        var8[var1xx + 1],
                        var8[var1xx + 2],
                        var8[var1xx + 3],
                        var8[var1xx + 4],
                        var8[var1xx + 5],
                        var8[var1xx + 6],
                        var8[var1xx + 7],
                        var8[var1xx + 8],
                        var8[var1xx + 9],
                        var8[var1xx + 10],
                        var8[var1xx + 11]
                     );
                  }
               }
            )
         );
      }
   }

   private static final class TextQuadShader extends Shader {
      private int vaoId;
      private FloatBuffer vertexBuffer;
      private float fadeWidth;
      private float fadeMaxX;
      private boolean useFade;
      private int vboId;
      private boolean batchActive;
      private int textureId;
      private Matrix3x2fc transform;
      private int quadCount;

      @Override
      protected void init() {
         this.vertexBuffer = MemoryUtil.memAllocFloat(24576);
         if (!TextureManager.isVulkan()) {
            this.framebufferId = GlStateManager.glGenFramebuffers();
            this.vaoId = GL30.glGenVertexArrays();
            this.vboId = GL15.glGenBuffers();
            GL30.glBindVertexArray(this.vaoId);
            GL15.glBindBuffer(34962, this.vboId);
            GL20.glEnableVertexAttribArray(0);
            GL20.glVertexAttribPointer(0, 2, 5126, false, 32, 0L);
            GL20.glEnableVertexAttribArray(1);
            GL20.glVertexAttribPointer(1, 2, 5126, false, 32, 8L);
            GL20.glEnableVertexAttribArray(2);
            GL20.glVertexAttribPointer(2, 4, 5126, false, 32, 16L);
            GL30.glBindVertexArray(0);
            GL15.glBindBuffer(34962, 0);
         }
      }

      void draw(Matrix3x2fc var1, int var2, boolean var3, float var4, float var5) {
         this.ensureInitialized();
         this.transform = var1;
         this.textureId = var2;
         this.useFade = var3;
         this.fadeMaxX = var4;
         this.fadeWidth = var5;
         this.quadCount = 0;
         this.batchActive = !this.failed && this.vertexBuffer != null;
         if (this.batchActive) {
            this.vertexBuffer.clear();
         }
      }

      void draw(
         float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11, float var12
      ) {
         if (this.batchActive) {
            if (this.vertexBuffer.remaining() < 48) {
               this.growBuffer();
            }

            Matrix3x2fc var13 = this.transform;
            float var14 = var13.m00();
            float var15 = var13.m01();
            float var16 = var13.m10();
            float var17 = var13.m11();
            float var18 = var13.m20();
            float var19 = var13.m21();
            float var20 = var18 + var14 * var1 + var16 * var2;
            float var21 = var19 + var15 * var1 + var17 * var2;
            float var22 = var18 + var14 * var3 + var16 * var2;
            float var23 = var19 + var15 * var3 + var17 * var2;
            float var24 = var18 + var14 * var3 + var16 * var4;
            float var25 = var19 + var15 * var3 + var17 * var4;
            float var26 = var18 + var14 * var1 + var16 * var4;
            float var27 = var19 + var15 * var1 + var17 * var4;
            FloatBuffer var28 = this.vertexBuffer;
            draw(var28, var20, var21, var9, var10, var5, var6, var7, var8);
            draw(var28, var22, var23, var11, var10, var5, var6, var7, var8);
            draw(var28, var24, var25, var11, var12, var5, var6, var7, var8);
            draw(var28, var20, var21, var9, var10, var5, var6, var7, var8);
            draw(var28, var24, var25, var11, var12, var5, var6, var7, var8);
            draw(var28, var26, var27, var9, var12, var5, var6, var7, var8);
            this.quadCount++;
         }
      }

      private static void draw(FloatBuffer var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
         var0.put(var1).put(var2).put(var3).put(var4).put(var5).put(var6).put(var7).put(var8);
      }

      void flush() {
         if (this.batchActive && this.quadCount != 0) {
            this.batchActive = false;
            this.vertexBuffer.flip();
            this.bindMainFramebuffer();
            this.setupAlphaBlend(false);
            ShaderRegistry.font.setVec4();
            ShaderRegistry.font
               .setVec4("ProjMat", this.getOrthoMatrix())
               .setVec4("UseFade", this.useFade ? 1 : 0)
               .setVec4("FadeMaxX", this.fadeMaxX - PanelRecorder.getCaptureLeft())
               .setVec4("FadeWidth", this.fadeWidth)
               .setTexture("Sampler0", this.textureId);
            if (!TextureManager.isVulkan()) {
               GL30.glBindVertexArray(this.vaoId);
               GL15.glBindBuffer(34962, this.vboId);
               GL15.glBufferData(34962, this.vertexBuffer, 35040);
               GlStateManager._drawArrays(GlConst.toGl(PrimitiveTopology.TRIANGLES), 0, this.quadCount * 6);
               GL15.glBindBuffer(34962, 0);
               GL30.glBindVertexArray(0);
               this.vertexBuffer.clear();
               this.quadCount = 0;
            } else {
               int var1 = this.quadCount * 6;
               ByteBuffer var2 = ByteBuffer.allocateDirect(var1 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize()).order(ByteOrder.nativeOrder());
               FloatBuffer var3 = this.vertexBuffer.duplicate();

               while (var3.remaining() >= 8) {
                  float var4_2 = var3.get();
                  float var5 = var3.get();
                  float var6 = var3.get();
                  float var7 = var3.get();
                  float var8 = var3.get();
                  float var9 = var3.get();
                  float var10 = var3.get();
                  float var11 = var3.get();
                  var2.putFloat(var4_2).putFloat(var5).putFloat(0.0F);
                  var2.putFloat(var6).putFloat(var7);
                  var2.put((byte)Math.clamp(Math.round(var8 * 255.0F), 0, 255));
                  var2.put((byte)Math.clamp(Math.round(var9 * 255.0F), 0, 255));
                  var2.put((byte)Math.clamp(Math.round(var10 * 255.0F), 0, 255));
                  var2.put((byte)Math.clamp(Math.round(var11 * 255.0F), 0, 255));
               }

               var2.flip();
               GpuBuffer var4 = RenderSystem.getDevice().createBuffer(() -> "DeepSeek font vertices", 32, var2);

               try {
                  PanelRecorder.checkDrawSucceeded(
                     ShaderPipelineManager.buildPipeline(
                        ShaderRegistry.font,
                        var4,
                        var1,
                        DefaultVertexFormat.POSITION_TEX_COLOR,
                        PrimitiveTopology.TRIANGLES,
                        ShaderPipelineManager.BlendMode.ALPHA,
                        false,
                        false,
                        false,
                        false
                     )
                  );
               } finally {
                  var4.close();
               }

               this.vertexBuffer.clear();
               this.quadCount = 0;
            }
         } else {
            this.batchActive = false;
         }
      }

      private void growBuffer() {
         int var1 = this.vertexBuffer.capacity() * 2;
         FloatBuffer var2 = MemoryUtil.memAllocFloat(var1);
         this.vertexBuffer.flip();
         var2.put(this.vertexBuffer);
         MemoryUtil.memFree(this.vertexBuffer);
         this.vertexBuffer = var2;
      }
   }
}
