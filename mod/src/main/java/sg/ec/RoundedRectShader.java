package sg.ec;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

public final class RoundedRectShader implements MinecraftAccess {
   private static final String COLOR3 = "color3";
   private static final String RADIUS = "radius";
   private static final String ROUND = "round";
   private static final String COLOR = "color";
   private static final String PARAMS = "params";
   private static final String BASECOLOR = "baseColor";
   private static final String RESOLUTION = "resolution";
   private static final String UVRECT = "uvRect";
   private static final String COLOR1 = "color1";
   private static final String ALPHA_UNIFORM = "alpha";
   private static final String DATA2 = "data2";
   private static final float initialMinX = Float.MAX_VALUE;
   private static final String FILLCOLOR = "fillColor";
   private static final String BGCOLOR = "bgColor";
   private static final String SIZEDATA = "sizeData";
   private static final float initialMaxY = -Float.MAX_VALUE;
   private static final String MAXCOLOR = "maxColor";
   private static final RoundedRectShader.RoundedRectRenderer renderer = new RoundedRectShader.RoundedRectRenderer();
   private static final String WHITELAYER = "WhiteLayer";
   private static final String TOPCOLOR = "topColor";
   private static final String DATA1 = "data1";
   private static final String COLOR2 = "color2";
   private static final String SECTORCOUNT = "sectorCount";
   private static final String BLURLAYER = "BlurLayer";
   private static final String COLOR0 = "color0";
   private static final String GLOWCOLOR = "glowColor";
   private static final String BORDERCOLOR = "borderColor";
   private static final float initialMaxX = -Float.MAX_VALUE;
   private static final float initialMinY = Float.MAX_VALUE;
   private static final String COLOR4 = "color4";
   private static final Deque<RoundedRectShader.RectTransform> transformStack = new ArrayDeque<>();

   public static void drawGlowRectCorners(
      float var0, float var1, float var2, float var3, Vector4f var4, int var5, int var6, float var7, float var8, boolean var9
   ) {
      drawGlowRectCorners(var0, var1, var2, var3, var4.x, var4.y, var4.z, var4.w, var5, var6, var7, var8, var9);
   }

   public static void drawGlowRectCorners(
      float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, int var9, float var10, float var11
   ) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, false);
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, float var4, int var5, int var6, int var7, int var8, float var9) {
      renderer.drawRect(
         ShaderRegistry.gradientRect,
         var0,
         var1,
         var2,
         var3,
         0.0F,
         0,
         false,
         var8x -> var8x.setVec4(SIZEDATA, var2, var3, 0.0F, 0.0F)
            .setVec4(RADIUS, var4, var4, var4, var4)
            .setColorArgb(COLOR0, var5)
            .setColorArgb(COLOR1, var6)
            .setColorArgb(COLOR2, var7)
            .setColorArgb(COLOR3, var8)
            .setVec4(ALPHA_UNIFORM, var9)
      );
   }

   public static void drawGlowRectCorners(Identifier var0, float var1, float var2, float var3, float var4, Vector4f var5, int var6) {
      int var7 = drawLine(var0);
      renderer.drawRect(
         ShaderRegistry.roundedTexture,
         var1,
         var2,
         var3,
         var4,
         0.0F,
         var7,
         false,
         var4x -> var4x.setVec4(SIZEDATA, var3, var4, 0.0F, 0.0F).setVec4(RADIUS, var5.x, var5.y, var5.z, var5.w).setColorArgb(COLOR, var6)
      );
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, float var4, float var5) {
      transformStack.push(new RoundedRectShader.RectTransform(var0, var1, var2, var3, var4, var5));
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, int var4, int var5, int var6, int var7) {
      if (!(var2 <= 0.0F) && !(var3 <= 0.0F)) {
         drawGlowRectCorners(var0, var1, var2, var3, 0.0F, var4, var5, var6, var7, 1.0F);
      }
   }

   public static void drawGlowRectCorners(GuiGraphicsExtractor var0, ItemStack var1, float var2, float var3, float var4, float var5, String var6) {
      PanelRecorder.invalidateRecording();
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         float var7 = Mth.clamp(var5, 0.0F, 1.0F);
         if (!(var7 <= 0.02F)) {
            float var8 = var4 * var7;
            float var9 = (var4 - var8) / 2.0F;
            float var10 = var2 + var9;
            float var11 = var3 + var9;
            RoundedRectShader.RectTransform var12 = drawGlowRectCorners();
            if (var12 != null) {
               float[] var13 = drawGlowRectCorners(var12, var10, var11);
               float[] var14 = drawGlowRectCorners(var12, var10 + var8, var11);
               float[] var15 = drawGlowRectCorners(var12, var10, var11 + var8);
               var10 = var13[0];
               var11 = var13[1];
               var8 = Math.min((float)Math.hypot(var14[0] - var13[0], var14[1] - var13[1]), (float)Math.hypot(var15[0] - var13[0], var15[1] - var13[1]));
            }

            float var13_2 = var8 / 16.0F;
            float var14_2 = GuiScaleHelper.getScaleRatio();
            ItemStack var15_2 = var1.copy();
            var15_2.setCount(1);
            var0.pose().pushMatrix();
            var0.pose().scale(var14_2, var14_2);
            var0.pose().translate(var10, var11);
            var0.pose().scale(var13_2, var13_2);
            var0.item(var15_2, 0, 0);
            if (var6 != null && !var6.isEmpty()) {
               var0.itemDecorations(mc.font, var15_2, 0, 0, var6);
            }

            var0.pose().popMatrix();
         }
      }
   }

   private static RoundedRectShader.RectTransform drawGlowRectCorners() {
      return transformStack.peek();
   }

   public static void drawGlowRectCorners(Identifier var0, LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var5, var6, var7, 64.0F, 64.0F);
   }

   public static void drawBlurRectUniformDefault(float var0, float var1, float var2, float var3, float var4, int var5, float var6) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var4, var4, var4, var5, var6, true);
   }

   public static void drawGlowRectCorners(
      float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, int var9, int var10, int var11, int var12
   ) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, 3, var10, var11, var12);
   }

   public static void drawGlowRectCorners(GpuTexture var0, int var1, float var2, float var3, float var4, float var5, float var6) {
      RoundedRectShader.RectTransform var7 = drawGlowRectCorners();
      int var8 = Mth.clamp(Math.round(var6 * 255.0F), 0, 255);
      int var9 = ColorUtil.rgb(var8, var8, var8, var8);
      Runnable var10 = () -> {
         if (!var0.isClosed()) {
            renderer.drawRect(ShaderRegistry.drawImage, var2, var3 + var5, var4, -var5, 0.0F, var1, var1xx -> var1xx.setColorArgb(COLOR, var9), var7);
         }
      };
      if (RenderTaskQueue.isPassActive()) {
         RenderTaskQueue.runTaskLists(var10);
      } else {
         var10.run();
      }
   }

   public static void drawGlowRectCorners(GuiGraphicsExtractor var0, ItemStack var1, float var2, float var3, float var4, float var5) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var5, null);
   }

   public static void drawBlurRectUniformDefault(float var0, float var1, float var2, float var3, int var4) {
      renderer.drawRect(ShaderRegistry.flatRect, var0, var1, var2, var3, 0.0F, 0, false, var1x -> var1x.setColorArgb(COLOR, var4));
   }

   public static void drawLine(float var0, float var1, float var2, float var3, float var4, int var5) {
      float var6 = var2 - var0;
      float var7 = var3 - var1;
      float var8 = (float)Math.sqrt(var6 * var6 + var7 * var7);
      if (!(var8 < 1.0E-4F)) {
         float var9 = (float)Math.atan2(var7, var6);
         float var10 = (var0 + var2) * 0.5F - var8 * 0.5F;
         float var11 = (var1 + var3) * 0.5F - var4 * 0.5F;
         renderer.drawRect(ShaderRegistry.flatRect, var10, var11, var8, var4, var9, 0, false, var1x -> var1x.setColorArgb(COLOR, var5));
      }
   }

   public static void drawGlowRectCorners(
      Identifier var0,
      LivingEntity var1,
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
      float var12 = 0.0F;
      if (var1 != null && var1.hurtTime > 0 && var1.hurtDuration > 0) {
         var12 = 0.25F * ((float)var1.hurtTime / var1.hurtDuration);
      }

      int var13 = drawLine(var0);
      float var14 = var12;
      renderer.drawSmoothRect(
         ShaderRegistry.roundedHeadTexture,
         var2,
         var3,
         var4,
         var5,
         0.0F,
         var13,
         false,
         var9x -> var9x.setVec4(SIZEDATA, var4, var5, 0.0F, 0.0F).setVec4(PARAMS, var6, var14, var7, 0.0F).setVec4(UVRECT, var8, var9, var10, var11)
      );
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, Vector4f var4, float var5, int var6, float var7) {
      drawGlowRectCorners(var0, var1, var2, var3, var4.x, var4.y, var4.z, var4.w, var5, var6, var6, var6, var6, var7);
   }

   public static void drawBlurRectUniformDefault(float var0, float var1, float var2, float var3, float var4, float var5) {
      renderer.drawRect(
         ShaderRegistry.hueSlider,
         var0,
         var1,
         var2,
         var3,
         0.0F,
         0,
         false,
         var4x -> var4x.setVec4(SIZEDATA, var2, var3, 0.0F, 0.0F).setVec4(RADIUS, var4, var4, var4, var4).setVec4(ALPHA_UNIFORM, var5)
      );
   }

   public static void drawBlurRectUniformDefault(float var0, float var1, float var2, float var3, float var4, int var5) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var4, var4, var4, var5);
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7, float var8, boolean var9) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var4, var4, var4, var5, var6, var7, var8, var9);
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, float var4, int var5, float var6, boolean var7) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var4, var4, var4, var5, var6, var7);
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, Vector4f var4, int var5, int var6, float var7, float var8) {
      renderer.drawRect(
         ShaderRegistry.roundedRectangleTopTint,
         var0,
         var1,
         var2,
         var3,
         0.0F,
         0,
         false,
         var7x -> var7x.setVec4(SIZEDATA, var2, var3, 0.0F, 0.0F)
            .setVec4(RADIUS, var4.x, var4.y, var4.z, var4.w)
            .setColorArgb(BASECOLOR, var5)
            .setColorArgb(TOPCOLOR, var6)
            .setVec4(PARAMS, var7, var8, 0.0F, 0.0F)
      );
   }

   public static void drawGlowRectCorners(
      float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, int var9, int var10, int... var11
   ) {
      renderer.drawRect(
         ShaderRegistry.wheelSwap,
         var0,
         var1,
         var2,
         var2,
         0.0F,
         0,
         false,
         var10x -> {
            var10x.setVec4(DATA1, var2, var2, var3, var4)
               .setVec4(DATA2, var5, var6, var7, 0.0F)
               .setVec4(SECTORCOUNT, (float)var10)
               .setColorArgb(FILLCOLOR, var8)
               .setColorArgb(BORDERCOLOR, var9);

            for (int var11x = 0; var11x < 8; var11x++) {
               int var12 = var11x < var11.length ? var11[var11x] : 0;
               var10x.setColorArgb("tints[" + var11x + "]", var12);
            }
         }
      );
   }

   public static void drawBlurRectUniformDefault(float var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7, float var8) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var5, var6, var7, var8, false);
   }

   public static void drawGlowRectCorners(Identifier var0, float var1, float var2, float var3, float var4, int var5) {
      int var6 = drawLine(var0);
      renderer.drawRect(ShaderRegistry.drawImage, var1, var2, var3, var4, 0.0F, var6, false, var1x -> var1x.setColorArgb(COLOR, var5));
   }

   public static boolean hasTransform() {
      return !transformStack.isEmpty();
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, int var3) {
      drawBlurRectUniformDefault(var0, var1, var2 * 2.0F, var2 * 2.0F, var2 - 1.0F, var3);
   }

   public static float[] drawGlowRectCorners(float var0, float var1) {
      RoundedRectShader.RectTransform var2 = drawGlowRectCorners();
      return var2 == null ? new float[]{var0, var1} : drawGlowRectCorners(var2, var0, var1);
   }

   private static float[] drawGlowRectCorners(RoundedRectShader.RectTransform var0, float var1, float var2) {
      float var3 = var0.scalePivotX() + (var1 - var0.scalePivotX()) * var0.scale();
      float var4 = var0.scalePivotY() + (var2 - var0.scalePivotY()) * var0.scale();
      float var5 = var3 - var0.rotatePivotX();
      float var6 = var4 - var0.rotatePivotY();
      float var7 = (float)Math.cos(var0.rotationRad());
      float var8 = (float)Math.sin(var0.rotationRad());
      return new float[]{var0.rotatePivotX() + var5 * var7 - var6 * var8, var0.rotatePivotY() + var5 * var8 + var6 * var7};
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, float var4, int var5, float var6) {
      renderer.drawRect(
         ShaderRegistry.alphaSlider,
         var0,
         var1,
         var2,
         var3,
         0.0F,
         0,
         false,
         var5x -> var5x.setVec4(SIZEDATA, var2, var3, 0.0F, 0.0F)
            .setVec4(RADIUS, var4, var4, var4, var4)
            .setColorArgb(MAXCOLOR, var5)
            .setVec4(ALPHA_UNIFORM, var6)
      );
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, Vector4f var4, int var5, float var6) {
      drawGlowRectCorners(var0, var1, var2, var3, var4.x, var4.y, var4.z, var4.w, var5, var6, true);
   }

   private RoundedRectShader() {
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, Vector4f var4, int var5, float var6, boolean var7) {
      drawGlowRectCorners(var0, var1, var2, var3, var4.x, var4.y, var4.z, var4.w, var5, var6, var7);
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, int var9) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, 3, 0, 0, 0);
   }

   public static void drawGlowRectCorners(int var0, float var1, float var2, float var3, float var4, float var5) {
      int var6 = Mth.clamp(Math.round(var5 * 255.0F), 0, 255);
      int var7 = ColorUtil.rgb(var6, var6, var6, var6);
      renderer.drawRect(ShaderRegistry.drawImage, var1, var2 + var4, var3, -var4, 0.0F, var0, var1x -> var1x.setColorArgb(COLOR, var7));
   }

   static int drawLine(Identifier var0) {
      AbstractTexture var1 = mc.getTextureManager().getTexture(var0);
      if (TextureManager.isVulkan()) {
         return TextureManager.registerTextureView(var1.getTextureView());
      } else {
         return var1.getTextureView().texture() instanceof GlTexture var3 ? var3.glId() : 0;
      }
   }

   public static void drawGlowRectCorners(int var0, int var1, float var2, float var3, float var4, float var5) {
      int var6 = KawaseBlurShader.INSTANCE.setupAlphaBlend();
      renderer.drawRect(
         ShaderRegistry.panelCache,
         var2,
         var3,
         var4,
         var5,
         0.0F,
         var0,
         var2x -> var2x.setVec4(WHITELAYER, 1, var1)
            .setVec4(BLURLAYER, 2, var6)
            .setVec4(RESOLUTION, (float)mc.getWindow().getWidth(), (float)mc.getWindow().getHeight())
      );
   }

   public static void drawGlowRectCorners(
      Identifier var0, LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9
   ) {
      drawGlowRectCorners(var0, var1, var2, var3, var4, var5, var6, var7, 8.0F / var8, 8.0F / var9, 16.0F / var8, 16.0F / var9);
   }

   public static void drawGlowRectCorners(
      float var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      int var8,
      int var9,
      float var10,
      float var11,
      boolean var12
   ) {
      int var13 = mc.getWindow().getWidth();
      int var14 = mc.getWindow().getHeight();
      int var15 = KawaseBlurShader.INSTANCE.setupAlphaBlend();
      renderer.drawRect(
         ShaderRegistry.glowRect,
         var0 - var10,
         var1 - var10,
         var2 + var10 * 2.0F,
         var3 + var10 * 2.0F,
         0.0F,
         var15,
         false,
         var14x -> var14x.setVec4(DATA1, var13, var14, var0, var1)
            .setVec4(DATA2, var2, var3, var11, var10)
            .setVec4(ROUND, var4, var5, var6, var7)
            .setColorArgb(COLOR, var8)
            .setColorArgb(GLOWCOLOR, var9)
      );
   }

   public static void drawGlowRectCorners(
      float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9, boolean var10
   ) {
      int var11 = mc.getWindow().getWidth();
      int var12 = mc.getWindow().getHeight();
      int var13 = KawaseBlurShader.INSTANCE.setupAlphaBlend();
      renderer.drawRect(
         ShaderRegistry.blurRect,
         var0,
         var1,
         var2,
         var3,
         0.0F,
         var13,
         false,
         var12x -> var12x.setVec4(DATA1, var11, var12, var0, var1)
            .setVec4(DATA2, var2, var3, 0.0F, var9)
            .setVec4(ROUND, var4, var5, var6, var7)
            .setColorArgb(COLOR, var8)
      );
   }

   public static void drawGlowRectCorners(Identifier var0, int var1) {
      int var2 = drawLine(var0);
      int var3 = GuiScaleHelper.getScaledWidth();
      int var4 = GuiScaleHelper.getScaledHeight();
      if (var2 != 0 && var3 > 0 && var4 > 0) {
         renderer.drawFullscreenImage(ShaderRegistry.drawImage, var3, var4, var2, var1);
      }
   }

   public static float[] drawGlowRectCorners(float var0, float var1, float var2, float var3) {
      RoundedRectShader.RectTransform var4 = drawGlowRectCorners();
      if (var4 == null) {
         return new float[]{var0, var1, var2, var3};
      }

      float var5 = initialMinX;
      float var6 = initialMinY;
      float var7 = initialMaxX;
      float var8 = initialMaxY;
      float[] var9 = new float[]{var0, var0 + var2, var0 + var2, var0};
      float[] var10 = new float[]{var1, var1, var1 + var3, var1 + var3};

      for (int var11 = 0; var11 < 4; var11++) {
         float[] var12 = drawGlowRectCorners(var4, var9[var11], var10[var11]);
         var5 = Math.min(var5, var12[0]);
         var6 = Math.min(var6, var12[1]);
         var7 = Math.max(var7, var12[0]);
         var8 = Math.max(var8, var12[1]);
      }

      return new float[]{var5, var6, var7 - var5, var8 - var6};
   }

   public static void popTransform() {
      if (!transformStack.isEmpty()) {
         transformStack.pop();
      }
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
      renderer.drawRect(
         ShaderRegistry.roundedRectangle,
         var0,
         var1,
         var2,
         var3,
         0.0F,
         0,
         false,
         var7x -> var7x.setVec4(SIZEDATA, var2, var3, 0.0F, 0.0F).setVec4(RADIUS, var4, var5, var6, var7).setColorArgb(COLOR, var8)
      );
   }

   public static void drawGlowRectCorners(
      float var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      int var9,
      int var10,
      int var11,
      int var12,
      float var13
   ) {
      renderer.drawRect(
         ShaderRegistry.outline,
         var0,
         var1,
         var2,
         var3,
         0.0F,
         0,
         false,
         var12x -> var12x.setVec4(SIZEDATA, var2, var3, 0.0F, 0.0F)
            .setVec4(RADIUS, var4, var5, var6, var7)
            .setVec4(PARAMS, var8, var13, 0.0F, 0.0F)
            .setColorVec4(COLOR1, var9)
            .setColorVec4(COLOR2, var10)
            .setColorVec4(COLOR3, var11)
            .setColorVec4(COLOR4, var12)
      );
   }

   public static void drawGlowRectCorners(
      float var0, float var1, float var2, float var3, Vector4f var4, float var5, int var6, int var7, int var8, int var9, float var10
   ) {
      drawGlowRectCorners(var0, var1, var2, var3, var4.x, var4.y, var4.z, var4.w, var5, var6, var7, var8, var9, var10);
   }

   public static void drawGlowRectCorners(Identifier var0, float var1, float var2, float var3, float var4, float var5, int var6) {
      int var7 = drawLine(var0);
      renderer.drawRect(
         ShaderRegistry.roundedTexture,
         var1,
         var2,
         var3,
         var4,
         0.0F,
         var7,
         false,
         var4x -> var4x.setVec4(SIZEDATA, var3, var4, 0.0F, 0.0F).setVec4(RADIUS, var5, var5, var5, var5).setColorArgb(COLOR, var6)
      );
   }

   public static void drawBlurRectUniformDefault(Identifier var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      int var8 = drawLine(var0);
      renderer.drawRect(
         ShaderRegistry.roundedTexture,
         var1,
         var2,
         var3,
         var4,
         var6,
         var8,
         true,
         var4x -> var4x.setVec4(SIZEDATA, var3, var4, 0.0F, 0.0F).setVec4(RADIUS, var5, var5, var5, var5).setColorArgb(COLOR, var7)
      );
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8) {
      renderer.drawRect(
         ShaderRegistry.progressRing,
         var0,
         var1,
         var2,
         var2,
         0.0F,
         0,
         false,
         var7x -> var7x.setVec4(DATA1, var2, var2, var3, var4)
            .setVec4(DATA2, var5, var8, 0.0F, 0.0F)
            .setColorArgb(BGCOLOR, var6)
            .setColorArgb(FILLCOLOR, var7)
      );
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, Vector4f var4, int var5) {
      drawGlowRectCorners(var0, var1, var2, var3, var4.x, var4.y, var4.z, var4.w, var5);
   }

   public static void drawGlowRectCorners(
      GpuTextureView var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9
   ) {
      RoundedRectShader.RectTransform var10 = drawGlowRectCorners();
      int var11 = Mth.clamp(Math.round(var9 * 255.0F), 0, 255);
      int var12 = ColorUtil.rgb(var11, var11, var11, var11);
      Runnable var13 = () -> {
         if (!var0.isClosed() && !var0.texture().isClosed()) {
            int var11x = TextureManager.isVulkan()
               ? TextureManager.registerTextureView(var0)
               : (var0.texture() instanceof GlTexture var12x ? var12x.glId() : 0);
            if (var11x != 0) {
               renderer.drawRect(
                  ShaderRegistry.itemPreview,
                  var1,
                  var2,
                  var3,
                  var4,
                  0.0F,
                  var11x,
                  var5xx -> var5xx.setVec4(UVRECT, var5, var6, var7, var8).setColorArgb(COLOR, var12),
                  var10
               );
            }
         }
      };
      if (RenderTaskQueue.isPassActive()) {
         RenderTaskQueue.runTaskLists(var13);
      } else {
         var13.run();
      }
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7, float var8) {
      renderer.drawRect(
         ShaderRegistry.roundedRectangleTopTint,
         var0,
         var1,
         var2,
         var3,
         0.0F,
         0,
         false,
         var7x -> var7x.setVec4(SIZEDATA, var2, var3, 0.0F, 0.0F)
            .setVec4(RADIUS, var4, var4, var4, var4)
            .setColorArgb(BASECOLOR, var5)
            .setColorArgb(TOPCOLOR, var6)
            .setVec4(PARAMS, var7, var8, 0.0F, 0.0F)
      );
   }

   public static void drawGlowRectCorners(float var0, float var1, float var2, float var3, float var4, float var5, int var6, float var7) {
      float var8 = var4 + 0.5F;
      drawGlowRectCorners(var0, var1, var2, var3, var8, var8, var8, var8, var5, var6, var6, var6, var6, var7);
   }

   public static void drawBlurRectUniformDefault(Identifier var0, float var1, float var2, float var3, float var4, int var5) {
      int var6 = drawLine(var0);
      renderer.drawRect(ShaderRegistry.drawImage, var1, var2, var3, var4, 0.0F, var6, true, var1x -> var1x.setColorArgb(COLOR, var5));
   }

   public static void drawGlowRectCorners(Identifier var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      int var8 = drawLine(var0);
      renderer.drawRect(
         ShaderRegistry.roundedTexture,
         var1,
         var2,
         var3,
         var4,
         var6,
         var8,
         false,
         var4x -> var4x.setVec4(SIZEDATA, var3, var4, 0.0F, 0.0F).setVec4(RADIUS, var5, var5, var5, var5).setColorArgb(COLOR, var7)
      );
   }

   public static void drawBlurRectUniformDefault(float var0, float var1, float var2, float var3, Vector4f var4, int var5, int var6, float var7, float var8) {
      drawGlowRectCorners(var0, var1, var2, var3, var4.x, var5, var6, var7, var8, false);
   }

   public record RectTransform(float scalePivotX, float scalePivotY, float rotatePivotX, float rotatePivotY, float scale, float rotationRad) {
   }

   private static final class RoundedRectRenderer extends Shader {
      private GpuBuffer quadVertexBuffer;

      private void drawRect(
         ShaderUniforms var1,
         float var2,
         float var3,
         float var4,
         float var5,
         float var6,
         int var7,
         boolean var8,
         boolean var9,
         Consumer<ShaderUniforms> var10,
         RoundedRectShader.RectTransform var11,
         boolean var12,
         boolean var13
      ) {
         if (var1.getProgramId() != 0) {
            this.ensureInitialized();
            if (this.quadVertexBuffer != null) {
               this.bindMainFramebuffer();
               if (TextureManager.isOpenGl()) {
                  if (var13) {
                     this.setupMultiplyBlend();
                  } else if (var12) {
                     this.setupPremultipliedBlend();
                  } else {
                     this.setupAlphaBlend(var8);
                  }
               }

               var1.setVec4();
               var1.setVec4("ProjMat", this.getOrthoMatrix());
               this.modelViewMatrix.identity();
               if (var11 != null) {
                  this.modelViewMatrix
                     .translate(var11.scalePivotX(), var11.scalePivotY(), 0.0F)
                     .scale(var11.scale(), var11.scale(), 1.0F)
                     .translate(-var11.scalePivotX(), -var11.scalePivotY(), 0.0F);
                  if (var11.rotationRad() != 0.0F) {
                     this.modelViewMatrix
                        .translate(var11.rotatePivotX(), var11.rotatePivotY(), 0.0F)
                        .rotateZ(var11.rotationRad())
                        .translate(-var11.rotatePivotX(), -var11.rotatePivotY(), 0.0F);
                  }
               }

               if (var6 != 0.0F) {
                  float var14_2 = var2 + var4 * 0.5F;
                  float var15 = var3 + var5 * 0.5F;
                  this.modelViewMatrix.translate(var14_2, var15, 0.0F).rotateZ(var6).translate(-var4 * 0.5F, -var5 * 0.5F, 0.0F).scale(var4, var5, 1.0F);
               } else {
                  this.modelViewMatrix.translate(var2, var3, 0.0F).scale(var4, var5, 1.0F);
               }

               var1.setVec4("ModelViewMat", this.modelViewMatrix);
               if (PanelRecorder.captureToFramebuffer(var1)) {
                  var7 = KawaseBlurShader.INSTANCE.setupAlphaBlend();
               }

               if (var7 != 0) {
                  var1.setTexture("Sampler0", var7);
                  if (var9 && TextureManager.isOpenGl()) {
                     GL11.glTexParameteri(3553, 10241, 9728);
                     GL11.glTexParameteri(3553, 10240, 9728);
                  }
               }

               var10.accept(var1);
               if (PanelRecorder.captureToFramebuffer(var1)) {
                  var1.setVec4("cacheSource", PanelRecorder.getCacheSource());
               }

               if (TextureManager.isVulkan()) {
                  ShaderPipelineManager.BlendMode var14 = var13
                     ? ShaderPipelineManager.BlendMode.VIGNETTE
                     : (
                        var12
                           ? ShaderPipelineManager.BlendMode.PREMULTIPLIED
                           : (var8 ? ShaderPipelineManager.BlendMode.ADDITIVE : ShaderPipelineManager.BlendMode.ALPHA)
                     );
                  PanelRecorder.checkDrawSucceeded(
                     ShaderPipelineManager.buildPipeline(
                        var1, this.quadVertexBuffer, 4, DefaultVertexFormat.POSITION_TEX, PrimitiveTopology.TRIANGLE_FAN, var14, false, false, false, var9
                     )
                  );
               } else {
                  GlStateHelper.bindVertexArray(DefaultVertexFormat.POSITION_TEX, this.quadVertexBuffer);
                  GlStateManager._drawArrays(GlConst.toGl(PrimitiveTopology.TRIANGLE_FAN), 0, 4);
                  if (var13) {
                     this.setupBlendFunc(false);
                     this.restoreGlState();
                  }
               }
            }
         }
      }

      void drawFullscreenImage(ShaderUniforms var1, float var2, float var3, int var4, int var5) {
         this.drawRect(var1, 0.0F, 0.0F, var2, var3, 0.0F, var4, false, false, var1x -> var1x.setColorArgb("color", var5), null, false, true);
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
         this.quadVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "Renderer", 32, var1);
      }

      void drawRect(ShaderUniforms var1, float var2, float var3, float var4, float var5, float var6, int var7, boolean var8, Consumer<ShaderUniforms> var9) {
         RoundedRectShader.RectTransform var10 = RoundedRectShader.drawGlowRectCorners();
         if (!PanelRecorder.captureToFramebuffer(
            var1,
            var2,
            var3,
            var4,
            var5,
            var6,
            var7,
            var8,
            false,
            var9,
            var10,
            () -> this.drawRect(var1, var2, var3, var4, var5, var6, var7, var8, false, var9, var10)
         )) {
            if (RenderTaskQueue.isPassActive()) {
               RenderTaskQueue.runTaskLists(() -> this.drawRect(var1, var2, var3, var4, var5, var6, var7, var8, false, var9, var10));
            } else {
               this.drawRect(var1, var2, var3, var4, var5, var6, var7, var8, false, var9, var10);
            }
         }
      }

      private void drawRect(
         ShaderUniforms var1,
         float var2,
         float var3,
         float var4,
         float var5,
         float var6,
         int var7,
         Consumer<ShaderUniforms> var8,
         RoundedRectShader.RectTransform var9
      ) {
         this.drawRect(var1, var2, var3, var4, var5, var6, var7, false, true, var8, var9, true, false);
      }

      private void drawRect(
         ShaderUniforms var1,
         float var2,
         float var3,
         float var4,
         float var5,
         float var6,
         int var7,
         boolean var8,
         boolean var9,
         Consumer<ShaderUniforms> var10,
         RoundedRectShader.RectTransform var11,
         boolean var12
      ) {
         this.drawRect(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, false);
      }

      void drawRect(ShaderUniforms var1, float var2, float var3, float var4, float var5, float var6, int var7, Consumer<ShaderUniforms> var8) {
         RoundedRectShader.RectTransform var9 = RoundedRectShader.drawGlowRectCorners();
         if (RenderTaskQueue.isPassActive()) {
            RenderTaskQueue.runTaskLists(() -> this.drawRect(var1, var2, var3, var4, var5, var6, var7, var8, var9));
         } else {
            this.drawRect(var1, var2, var3, var4, var5, var6, var7, var8, var9);
         }
      }

      void drawSmoothRect(
         ShaderUniforms var1, float var2, float var3, float var4, float var5, float var6, int var7, boolean var8, Consumer<ShaderUniforms> var9
      ) {
         RoundedRectShader.RectTransform var10 = RoundedRectShader.drawGlowRectCorners();
         if (!PanelRecorder.captureToFramebuffer(
            var1,
            var2,
            var3,
            var4,
            var5,
            var6,
            var7,
            var8,
            true,
            var9,
            var10,
            () -> this.drawRect(var1, var2, var3, var4, var5, var6, var7, var8, true, var9, var10)
         )) {
            if (RenderTaskQueue.isPassActive()) {
               RenderTaskQueue.runTaskLists(() -> this.drawRect(var1, var2, var3, var4, var5, var6, var7, var8, true, var9, var10));
            } else {
               this.drawRect(var1, var2, var3, var4, var5, var6, var7, var8, true, var9, var10);
            }
         }
      }

      private void drawRect(
         ShaderUniforms var1,
         float var2,
         float var3,
         float var4,
         float var5,
         float var6,
         int var7,
         boolean var8,
         boolean var9,
         Consumer<ShaderUniforms> var10,
         RoundedRectShader.RectTransform var11
      ) {
         this.drawRect(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, false, false);
      }
   }
}
