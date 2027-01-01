package baritone.utils;

import baritone.api.BaritoneAPI;
import baritone.api.Settings;
import baritone.utils.accessor.IEntityRenderManager;
import baritone.utils.accessor.IRenderPipelines;
import baritone.utils.accessor.IRenderType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.StagedVertexBuffer.Draw;
import net.minecraft.client.renderer.StagedVertexBuffer.ExecuteInfo;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public interface IRenderer {
   StagedVertexBuffer stagedVertexBuffer = new StagedVertexBuffer(() -> "Baritone Render", 256);
   IEntityRenderManager renderManager = (IEntityRenderManager)Minecraft.getInstance().getEntityRenderDispatcher();
   Settings settings = BaritoneAPI.getSettings();
   Snippet BARITONE_LINES_SNIPPET = RenderPipeline.builder(new Snippet[]{((IRenderPipelines)(new RenderPipelines())).getLinesSnippet()})
      .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA, BlendFactor.ONE, BlendFactor.ZERO)))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withCull(false)
      .buildSnippet();
   RenderType linesWithDepthRenderType = ((IRenderType)RenderTypes.lines())
      .createRenderType(
         "renderType/baritone_lines_with_depth",
         RenderSetup.builder(
               RenderPipeline.builder(new Snippet[]{BARITONE_LINES_SNIPPET})
                  .withLocation("pipelines/baritone_lines_with_depth")
                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                  .build()
            )
            .createRenderSetup()
      );
   RenderType linesNoDepthRenderType = ((IRenderType)RenderTypes.lines())
      .createRenderType(
         "renderType/baritone_lines_no_depth",
         RenderSetup.builder(
               RenderPipeline.builder(new Snippet[]{BARITONE_LINES_SNIPPET})
                  .withLocation("pipelines/baritone_lines_no_depth")
                  .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                  .build()
            )
            .createRenderSetup()
      );
   Draw[] draw = new Draw[]{null};
   float[] color = new float[]{1.0F, 1.0F, 1.0F, 255.0F};

   static void endLines(BufferBuilder var0, boolean var1) {
      endBuffer(var0, var1 ? linesNoDepthRenderType : linesWithDepthRenderType);
   }

   static void emitLine(
      BufferBuilder var0,
      PoseStack var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11
   ) {
      Pose var12 = var1.last();
      var0.addVertex(var12, var2, var3, var4).setColor(color[0], color[1], color[2], color[3]).setNormal(var12, var8, var9, var10).setLineWidth(var11);
      var0.addVertex(var12, var5, var6, var7).setColor(color[0], color[1], color[2], color[3]).setNormal(var12, var8, var9, var10).setLineWidth(var11);
   }

   static BufferBuilder startLines(Color var0, float var1) {
      glColor(var0, var1);
      draw[0] = stagedVertexBuffer.appendDraw(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, PrimitiveTopology.LINES);
      return (BufferBuilder)stagedVertexBuffer.getVertexBuilder(draw[0]);
   }

   static void emitLine(BufferBuilder var0, PoseStack var1, Vec3 var2, Vec3 var3, float var4) {
      double var5 = renderManager.renderPosX();
      double var7 = renderManager.renderPosY();
      double var9 = renderManager.renderPosZ();
      emitLine(var0, var1, var2.x - var5, var2.y - var7, var2.z - var9, var3.x - var5, var3.y - var7, var3.z - var9, var4);
   }

   static void emitLine(BufferBuilder var0, PoseStack var1, double var2, double var4, double var6, double var8, double var10, double var12, float var14) {
      double var15 = var8 - var2;
      double var17 = var10 - var4;
      double var19 = var12 - var6;
      double var21 = 1.0 / Math.sqrt(var15 * var15 + var17 * var17 + var19 * var19);
      float var23 = (float)(var15 * var21);
      float var24 = (float)(var17 * var21);
      float var25 = (float)(var19 * var21);
      emitLine(var0, var1, var2, var4, var6, var8, var10, var12, var23, var24, var25, var14);
   }

   static void emitLine(
      BufferBuilder var0,
      PoseStack var1,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      double var16,
      double var18,
      float var20
   ) {
      emitLine(var0, var1, (float)var2, (float)var4, (float)var6, (float)var8, (float)var10, (float)var12, (float)var14, (float)var16, (float)var18, var20);
   }

   static BufferBuilder startLines(Color var0) {
      return startLines(var0, 0.4F);
   }

   static void endBuffer(BufferBuilder var0, RenderType var1) {
      stagedVertexBuffer.upload();
      ExecuteInfo var2 = stagedVertexBuffer.getExecuteInfo(draw[0]);
      if (var2 != null) {
         var1.prepare().drawFromBuffer(var2);
      }

      stagedVertexBuffer.endFrame();
   }

   static void emitAABB(BufferBuilder var0, PoseStack var1, AABB var2, double var3, float var5) {
      emitAABB(var0, var1, var2.inflate(var3, var3, var3), var5);
   }

   static void glColor(Color var0, float var1) {
      float[] var2 = var0.getColorComponents(null);
      color[0] = var2[0];
      color[1] = var2[1];
      color[2] = var2[2];
      color[3] = var1;
   }

   static void emitAABB(BufferBuilder var0, PoseStack var1, AABB var2, float var3) {
      AABB var4 = var2.move(-renderManager.renderPosX(), -renderManager.renderPosY(), -renderManager.renderPosZ());
      emitLine(var0, var1, var4.minX, var4.minY, var4.minZ, var4.maxX, var4.minY, var4.minZ, 1.0, 0.0, 0.0, var3);
      emitLine(var0, var1, var4.maxX, var4.minY, var4.minZ, var4.maxX, var4.minY, var4.maxZ, 0.0, 0.0, 1.0, var3);
      emitLine(var0, var1, var4.maxX, var4.minY, var4.maxZ, var4.minX, var4.minY, var4.maxZ, -1.0, 0.0, 0.0, var3);
      emitLine(var0, var1, var4.minX, var4.minY, var4.maxZ, var4.minX, var4.minY, var4.minZ, 0.0, 0.0, -1.0, var3);
      emitLine(var0, var1, var4.minX, var4.maxY, var4.minZ, var4.maxX, var4.maxY, var4.minZ, 1.0, 0.0, 0.0, var3);
      emitLine(var0, var1, var4.maxX, var4.maxY, var4.minZ, var4.maxX, var4.maxY, var4.maxZ, 0.0, 0.0, 1.0, var3);
      emitLine(var0, var1, var4.maxX, var4.maxY, var4.maxZ, var4.minX, var4.maxY, var4.maxZ, -1.0, 0.0, 0.0, var3);
      emitLine(var0, var1, var4.minX, var4.maxY, var4.maxZ, var4.minX, var4.maxY, var4.minZ, 0.0, 0.0, -1.0, var3);
      emitLine(var0, var1, var4.minX, var4.minY, var4.minZ, var4.minX, var4.maxY, var4.minZ, 0.0, 1.0, 0.0, var3);
      emitLine(var0, var1, var4.maxX, var4.minY, var4.minZ, var4.maxX, var4.maxY, var4.minZ, 0.0, 1.0, 0.0, var3);
      emitLine(var0, var1, var4.maxX, var4.minY, var4.maxZ, var4.maxX, var4.maxY, var4.maxZ, 0.0, 1.0, 0.0, var3);
      emitLine(var0, var1, var4.minX, var4.minY, var4.maxZ, var4.minX, var4.maxY, var4.maxZ, 0.0, 1.0, 0.0, var3);
   }
}
