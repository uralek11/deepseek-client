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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL30;

public final class HitBubblesShader extends Shader {
   private final List<HitBubblesShader.HitBubble> bubbles = new ArrayList<>();
   private static final String PROJMAT = "ProjMat";
   private static final String COLOR0 = "color0";
   private static final String SAMPLER0 = "Sampler0";
   private static final int MAX_BUBBLES = 8;
   private int framebufferHeight;
   private GpuBuffer vertexBuffer;
   private static final String COLOR1 = "color1";
   private static final String COLOR2 = "color2";
   private HandsFramebuffer sceneFramebuffer;
   private static HitBubblesShader instance;
   private static final String COUNT = "count";
   private int blitFboId;
   private static final String ASPECT = "aspect";
   private static final String COLOR3 = "color3";
   private static final String HITBUBBLES = "HitBubbles";
   private static final String MODELVIEWMAT = "ModelViewMat";
   private int framebufferWidth = -1;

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
         GlStateManager._activeTexture(33984);
         GlStateManager._bindTexture(0);
         this.bindMainFramebuffer();
      }
   }

   private void drawQuad(ShaderUniforms var1) {
      if (TextureManager.isVulkan()) {
         ShaderPipelineManager.buildPipeline(
            var1,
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

   public HitBubblesShader() {
      this.framebufferHeight = -1;
   }

   private void destroyFramebuffer() {
      if (this.sceneFramebuffer != null) {
         this.sceneFramebuffer.delete();
         this.sceneFramebuffer = null;
      }

      this.framebufferWidth = -1;
      this.framebufferHeight = -1;
   }

   private ShaderUniforms applyBaseUniforms(ShaderUniforms var1) {
      var1.setVec4();
      this.modelViewMatrix.identity().scale(GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight(), 1.0F);
      return var1.setVec4(PROJMAT, this.getOrthoMatrix()).setVec4(MODELVIEWMAT, this.modelViewMatrix);
   }

   public void dispose() {
      this.destroyFramebuffer();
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
      this.vertexBuffer = RenderSystem.getDevice().createBuffer(() -> HITBUBBLES, 32, var1);
   }

   public static HitBubblesShader drawQuad() {
      if (instance == null) {
         instance = new HitBubblesShader();
      }

      return instance;
   }

   private boolean ensureFramebuffer() {
      RenderTarget var1 = mc.gameRenderer.mainRenderTarget();
      if (var1 == null || var1.width <= 0 || var1.height <= 0) {
         return false;
      }

      if (var1.width == this.framebufferWidth && var1.height == this.framebufferHeight && this.sceneFramebuffer != null) {
         return true;
      }

      this.destroyFramebuffer();
      this.framebufferWidth = var1.width;
      this.framebufferHeight = var1.height;
      this.sceneFramebuffer = new HandsFramebuffer(this.framebufferWidth, this.framebufferHeight, false, false);
      return true;
   }

   private void captureScene() {
      RenderTarget var1 = mc.gameRenderer.mainRenderTarget();
      if (TextureManager.isVulkan()) {
         RenderSystem.getDevice()
            .createCommandEncoder()
            .copyTextureToTexture(var1.getColorTexture(), this.sceneFramebuffer.getColorTexture(), 0, 0, 0, 0, 0, this.framebufferWidth, this.framebufferHeight);
         this.bindMainFramebuffer();
      } else {
         int var2 = var1.getColorTexture() instanceof GlTexture var3 ? var3.glId() : 0;
         if (var2 != 0) {
            if (this.blitFboId == 0) {
               this.blitFboId = GlStateManager.glGenFramebuffers();
            }

            GlStateManager._glBindFramebuffer(36008, this.blitFboId);
            GlStateManager._glFramebufferTexture2D(36008, 36064, 3553, var2, 0);
            GlStateManager._glBindFramebuffer(36009, this.sceneFramebuffer.fbo());
            GL30.glBlitFramebuffer(0, 0, this.framebufferWidth, this.framebufferHeight, 0, 0, this.framebufferWidth, this.framebufferHeight, 16384, 9728);
            this.bindMainFramebuffer();
         }
      }
   }

   public void drawQuad(Vec3 var1, float var2, float var3, float var4, float var5) {
      this.bubbles.add(new HitBubblesShader.HitBubble(var1, System.currentTimeMillis(), Math.max(1.0F, var2), var3, var4, var5));

      while (this.bubbles.size() > 8) {
         this.bubbles.removeFirst();
      }
   }

   public void render() {
      long var1 = System.currentTimeMillis();
      this.bubbles.removeIf(var2 -> (float)(var1 - var2.startedAt) > var2.durationMs);
      if (!this.bubbles.isEmpty() && mc.level != null && mc.player != null) {
         this.ensureInitialized();
         if (!this.failed && this.vertexBuffer != null && this.ensureFramebuffer()) {
            int var3 = GuiScaleHelper.getScaledWidth();
            int var4 = GuiScaleHelper.getScaledHeight();
            if (var3 > 0 && var4 > 0) {
               List<HitBubblesShader.ScreenBubble> var5 = this.drawQuad(var1, var3, var4);
               if (!var5.isEmpty()) {
                  this.captureScene();
                  if (TextureManager.isOpenGl()) {
                     GlStateManager._disableScissorTest();
                  }

                  this.bindMainFramebuffer();
                  if (TextureManager.isOpenGl()) {
                     GlStateManager._disableDepthTest();
                     GlStateManager._depthMask(false);
                     GlStateManager._disableBlend(0);
                     GlStateManager._disableCull();
                     GlStateManager._colorMask(15);
                  }

                  ShaderUniforms var6 = this.applyBaseUniforms(ShaderRegistry.hitBubbles)
                     .setVec4(SAMPLER0, 0, this.sceneFramebuffer.colorId())
                     .setVec4(ASPECT, (float)var3 / var4)
                     .setVec4(COUNT, var5.size());

                  for (int var7 = 0; var7 < var5.size(); var7++) {
                     HitBubblesShader.ScreenBubble var8_2 = var5.get(var7);
                     var6.setVec4("ripples[" + var7 + "]", var8_2.x, var8_2.y, var8_2.progress, var8_2.radius);
                     var6.setVec4("params[" + var7 + "]", var8_2.strength, var8_2.tint, 0.0F, 0.0F);
                  }

                  int var7 = ThemeColor.HUD_ACCENT.getColor();
                  int var8 = ColorUtil.parseHex(var7, 0.5F);
                  var6.setColorArgb(COLOR0, ColorUtil.currentTimeBlend(5, 0, var7, var8));
                  var6.setColorArgb(COLOR1, ColorUtil.currentTimeBlend(5, 90, var7, var8));
                  var6.setColorArgb(COLOR2, ColorUtil.currentTimeBlend(5, 180, var7, var8));
                  var6.setColorArgb(COLOR3, ColorUtil.currentTimeBlend(5, 270, var7, var8));
                  this.drawQuad(var6);
                  this.restoreRenderState();
                  this.restoreGlState();
               }
            }
         }
      }
   }

   public void clearBubbles() {
      this.bubbles.clear();
   }

   private List<HitBubblesShader.ScreenBubble> drawQuad(long var1, int var3, int var4) {
      List<HitBubblesShader.ScreenBubble> var5 = new ArrayList<>(this.bubbles.size());
      Camera var6 = mc.gameRenderer.mainCamera();
      Matrix4f var7 = ProjectionHelper.getViewRotationMatrix();
      if (var6.isInitialized() && var7 != null) {
         float var8 = var6.getFov();
         float var9 = (float)Math.tan(Math.toRadians(var8 * 0.5F));

         for (HitBubblesShader.HitBubble var11 : this.bubbles) {
            Vector2f var12 = ProjectionHelper.createEntityBox(var11.position);
            if (var12 != null) {
               Vec3 var13 = var11.position.subtract(var6.position());
               Vector4f var14 = new Vector4f((float)var13.x, (float)var13.y, (float)var13.z, 1.0F);
               var7.transform(var14);
               float var15 = -var14.z;
               if (!(var15 <= 0.001F) && !(var9 <= 0.001F)) {
                  float var16 = var11.size * var4 / (2.0F * var15 * var9);
                  float var17 = Math.min(var16 / var4, 1.5F);
                  if (!(var17 <= 0.0F)) {
                     float var18 = Mth.clamp((float)(var1 - var11.startedAt) / var11.durationMs, 0.0F, 1.0F);
                     var5.add(new HitBubblesShader.ScreenBubble(var12.x / var3, 1.0F - var12.y / var4, var18, var17, var11.strength, var11.tint));
                  }
               }
            }
         }

         return var5;
      } else {
         return var5;
      }
   }

   private record HitBubble(Vec3 position, long startedAt, float durationMs, float size, float strength, float tint) {
   }

   private record ScreenBubble(float x, float y, float progress, float radius, float strength, float tint) {
   }
}
