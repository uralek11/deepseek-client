package sg.ec;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice.MappedView;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class ShaderHandsShader extends Shader {
   private static final String SAMPLER1 = "Sampler1";
   private HandsFramebuffer handsMaskFramebuffer;
   private static final String SHADERHANDS_PICK_READBACK = "ShaderHands pick readback";
   private static final String CLIPRECT = "clipRect";
   private static final String FILL = "fill";
   private static final String COLOR = "color";
   private volatile double lastPickY;
   private static final String SAMPLER3 = "Sampler3";
   private static final String CLIPENABLED = "clipEnabled";
   private static final String UOFFSET = "uOffset";
   private volatile boolean pickPending;
   private ShaderPipelineManager.BlendMode blendMode;
   private GpuBuffer pickBuffer;
   private long lastUpdateNanos;
   private HandsFramebuffer beforeHandsFramebuffer;
   private static final String TEXELSIZE = "texelSize";
   private static final String ALPHA_UNIFORM = "alpha";
   private static final String SAMPLER0 = "Sampler0";
   private static final String EXPOSURE = "exposure";
   private static final String AUTOCOLOR = "autoColor";
   private static ShaderHandsShader instance;
   private ScreenRect hoveredHandRect;
   private static final String UHALFPIXEL = "uHalfPixel";
   private static final float EPSILON = 0.001F;
   private volatile boolean lastPickValid;
   private ByteBuffer pickPixelBuffer;
   private int frameWidth;
   private static final String MODELVIEWMAT = "ModelViewMat";
   private final List<HandsFramebuffer> blurFramebuffers = new ArrayList<>();
   private boolean captureValid;
   private static final String SHADERHANDS = "ShaderHands";
   private ScreenRect handsBoundingRect;
   private static final String PROJMAT = "ProjMat";
   private static final String SATURATION = "saturation";
   private static final float IDLE_HAND_INTENSITY = 0.7F;
   private HandsFramebuffer afterHandsFramebuffer;
   private boolean capturePrepared;
   private static final String TIME = "time";
   private static final String SAMPLER2 = "Sampler2";
   private float animatedGlow;
   private static final String INTENSITY = "intensity";
   private ShaderUniforms activeUniforms;
   private static final String OUTLINEONLY = "outlineOnly";
   private static final String OUTLINE = "outline";
   private static final String COLOR2 = "color2";
   private int frameHeight;
   private volatile double lastPickX;
   private static final String USIZE = "uSize";
   private static final String SCALE = "scale";
   private int mainTargetFramebufferId;
   private GpuBuffer quadVertexBuffer;
   private static final String SPEED = "speed";
   private static final String GLOW = "glow";
   private volatile boolean lastPickHit;

   private boolean isNearLastPick(double var1, double var3) {
      if (!this.lastPickValid) {
         return false;
      }

      double var5 = var1 - this.lastPickX;
      double var7 = var3 - this.lastPickY;
      return var5 * var5 + var7 * var7 <= 144.0;
   }

   public boolean isCaptureReady() {
      return this.captureValid && this.handsMaskFramebuffer != null && this.frameWidth > 0 && this.frameHeight > 0;
   }

   private void renderSoftOutline(ScreenRect var1, float var2, float var3, float var4) {
      ShaderUniforms var5 = this.copyMainTargetTo(ShaderRegistry.handsItemOutline)
         .setVec4(SAMPLER0, 0, this.handsMaskFramebuffer.colorId())
         .setVec4(TEXELSIZE, var2, var3)
         .setVec4(INTENSITY, 1.0F)
         .setVec4(SATURATION, 1.25F)
         .setVec4(COLOR, 1.0F, 1.0F, 1.0F, var4);
      if (var1 != null) {
         var5.setVec4(CLIPENABLED, 1.0F).setVec4(CLIPRECT, var1.minX(), var1.minY(), var1.maxX(), var1.maxY());
      } else {
         var5.setVec4(CLIPENABLED, 0.0F).setVec4(CLIPRECT, 0.0F, 0.0F, 1.0F, 1.0F);
      }

      this.drawFullscreenQuad();
   }

   private void drawFullscreenQuad() {
      if (TextureManager.isVulkan()) {
         ShaderPipelineManager.buildPipeline(
            this.activeUniforms,
            this.quadVertexBuffer,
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
         GlStateHelper.bindVertexArray(DefaultVertexFormat.POSITION_TEX, this.quadVertexBuffer);
         GlStateManager._drawArrays(GlConst.toGl(PrimitiveTopology.TRIANGLE_FAN), 0, 4);
      }
   }

   public static ShaderHandsShader getInstance() {
      if (instance == null) {
         instance = new ShaderHandsShader();
      }

      return instance;
   }

   private void renderSoftOutline(ShaderHands var1, int var2, int var3, float var4, float var5, float var6) {
      this.bindMainFramebuffer();
      if (TextureManager.isOpenGl()) {
         GlStateManager._enableBlend(0);
         GlStateManager._disableDepthTest();
      }

      this.setupAlphaBlending();
      ShaderUniforms var7 = this.copyMainTargetTo(ShaderRegistry.handsPretty);
      var7.setVec4(SAMPLER0, 0, this.handsMaskFramebuffer.colorId());
      var7.setVec4(SAMPLER1, 1, this.handsMaskFramebuffer.colorId());
      var7.setVec4(TEXELSIZE, 1.0F / Math.max(1, this.frameWidth), 1.0F / Math.max(1, this.frameHeight));
      float[] var8 = ColorUtil.rgb(var2);
      float[] var9 = ColorUtil.rgb(var3);
      var7.setVec4(COLOR, var8[0], var8[1], var8[2]);
      var7.setVec4(COLOR2, var9[0], var9[1], var9[2]);
      var7.setVec4(TIME, (float)(System.currentTimeMillis() % 100000L) / 1000.0F);
      var7.setVec4(SPEED, var1.getShimmerSpeed());
      var7.setVec4(SCALE, var1.getShimmerScale());
      var7.setVec4(OUTLINE, 1.2F);
      var7.setVec4(GLOW, var4);
      var7.setVec4(FILL, var5);
      var7.setVec4(ALPHA_UNIFORM, var6);
      var7.setVec4(OUTLINEONLY, 0.0F);
      var7.setVec4(AUTOCOLOR, 0.0F);
      var7.setVec4(SATURATION, 1.0F);
      this.drawFullscreenQuad();
   }

   private void releasePickBuffer() {
      if (this.pickBuffer != null && !this.pickBuffer.isClosed()) {
         this.pickBuffer.close();
      }

      this.pickBuffer = null;
      this.pickPending = false;
      this.lastPickValid = false;
   }

   private int isNearLastPick(int var1, int var2, float var3) {
      this.ensureBlurChain(var1);
      if (this.blurFramebuffers.isEmpty()) {
         return var2;
      }

      int var4 = var2;

      for (int var5 = 0; var5 < var1; var5++) {
         HandsFramebuffer var6 = this.blurFramebuffers.get(var5);
         var6.bind();
         var6.clear();
         this.blendMode = ShaderPipelineManager.BlendMode.NONE;
         if (TextureManager.isOpenGl()) {
            GlStateManager._disableDepthTest();
            GlStateManager._disableBlend(0);
         }

         ShaderUniforms var7 = this.copyMainTargetTo(ShaderRegistry.handsKawaseDown);
         this.isHandHovered(var7, var6.width, var6.height, (1.0F + var5) * var3);
         var7.setVec4(SAMPLER0, 0, var4);
         this.drawFullscreenQuad();
         var4 = var6.colorId();
      }

      for (int var5 = var1 - 1; var5 >= 1; var5--) {
         HandsFramebuffer var6 = this.blurFramebuffers.get(var5 - 1);
         var6.bind();
         var6.clear();
         this.blendMode = ShaderPipelineManager.BlendMode.NONE;
         if (TextureManager.isOpenGl()) {
            GlStateManager._disableDepthTest();
            GlStateManager._disableBlend(0);
         }

         ShaderUniforms var7 = this.copyMainTargetTo(ShaderRegistry.handsKawaseUp);
         this.isHandHovered(var7, var6.width, var6.height, (1.0F + var5) * var3);
         var7.setVec4(COLOR, 1.0F, 1.0F, 1.0F);
         var7.setVec4(SAMPLER0, 0, var4);
         this.drawFullscreenQuad();
         var4 = var6.colorId();
      }

      this.bindMainFramebuffer();
      return var4;
   }

   private boolean hasVisibleOutput(ShaderHands var1) {
      if (var1 == null || !var1.isEnabled()) {
         return false;
      } else if (var1.isItemGlowMode()) {
         boolean var2 = var1.getGlowStrength() > 0.001F;
         boolean var3 = var1.getOutlineStrength() > 0.001F && var1.getOpacity() > 0.001F;
         return var2 || var3;
      } else {
         boolean var2 = var1.getGlowStrength() > 0.001F;
         boolean var3 = var1.getFill() > 0.001F && var1.getOpacity() > 0.001F;
         return var2 || var3;
      }
   }

   private void copyMainTargetTo(HandsFramebuffer var1) {
      RenderTarget var2 = mc.gameRenderer.mainRenderTarget();
      if (TextureManager.isVulkan()) {
         CommandEncoder var3_2 = RenderSystem.getDevice().createCommandEncoder();
         var3_2.copyTextureToTexture(var2.getColorTexture(), var1.getColorTexture(), 0, 0, 0, 0, 0, this.frameWidth, this.frameHeight);
         if (var1.useDepth && var2.getDepthTexture() != null && var1.getDepthTexture() != null) {
            var3_2.copyTextureToTexture(var2.getDepthTexture(), var1.getDepthTexture(), 0, 0, 0, 0, 0, this.frameWidth, this.frameHeight);
         }

         this.bindMainFramebuffer();
      } else {
         int var3 = var2.getColorTexture() instanceof GlTexture var4 ? var4.glId() : 0;
         int var4_2 = var2.getDepthTexture() instanceof GlTexture var5_2 ? var5_2.glId() : 0;
         if (var3 != 0) {
            if (this.mainTargetFramebufferId == 0) {
               this.mainTargetFramebufferId = GlStateManager.glGenFramebuffers();
            }

            GlStateManager._glBindFramebuffer(36008, this.mainTargetFramebufferId);
            GlStateManager._glFramebufferTexture2D(36008, 36064, 3553, var3, 0);
            int var5 = 16384;
            if (var1.useDepth && var4_2 != 0) {
               GlStateManager._glFramebufferTexture2D(36008, 36096, 3553, var4_2, 0);
               var5 |= 256;
            } else {
               GlStateManager._glFramebufferTexture2D(36008, 36096, 3553, 0, 0);
            }

            GlStateManager._glBindFramebuffer(36009, var1.fbo());
            GL30.glBlitFramebuffer(0, 0, this.frameWidth, this.frameHeight, 0, 0, this.frameWidth, this.frameHeight, var5, 9728);
            this.bindMainFramebuffer();
         }
      }
   }

   private void renderSoftOutline(ScreenRect var1, float var2, boolean var3) {
      this.bindMainFramebuffer();
      if (TextureManager.isOpenGl()) {
         GlStateManager._enableBlend(0);
         GlStateManager._colorMask(15);
         GlStateManager._disableDepthTest();
      }

      this.setupAlphaBlending();
      float var4 = 1.0F / Math.max(1, this.frameWidth);
      float var5 = 1.0F / Math.max(1, this.frameHeight);
      this.renderSoftOutline(var1, var4, var5, var2);
      if (var3) {
         this.renderSoftOutline(var1, var4 * 2.4F, var5 * 2.4F, var2);
         this.renderSoftOutline(var1, var4 * 4.0F, var5 * 4.0F, var2 * 0.55F);
      }
   }

   private void ensureFramebuffers() {
      RenderTarget var1 = mc.gameRenderer.mainRenderTarget();
      if (var1 != null) {
         int var2 = var1.width;
         int var3 = var1.height;
         if (var2 > 0 && var3 > 0) {
            if (var2 != this.frameWidth
               || var3 != this.frameHeight
               || this.beforeHandsFramebuffer == null
               || this.afterHandsFramebuffer == null
               || this.handsMaskFramebuffer == null) {
               this.deleteFramebuffers();
               this.beforeHandsFramebuffer = new HandsFramebuffer(var2, var3, true, false);
               this.afterHandsFramebuffer = new HandsFramebuffer(var2, var3, true, false);
               this.handsMaskFramebuffer = new HandsFramebuffer(var2, var3, false, false, true);
               this.frameWidth = var2;
               this.frameHeight = var3;
            }
         }
      }
   }

   private void deleteFramebuffers() {
      this.disposeFramebuffer(this.beforeHandsFramebuffer);
      this.disposeFramebuffer(this.afterHandsFramebuffer);
      this.disposeFramebuffer(this.handsMaskFramebuffer);
      this.beforeHandsFramebuffer = null;
      this.afterHandsFramebuffer = null;
      this.handsMaskFramebuffer = null;

      for (HandsFramebuffer var2 : this.blurFramebuffers) {
         this.disposeFramebuffer(var2);
      }

      this.blurFramebuffers.clear();
      this.frameWidth = -1;
      this.frameHeight = -1;
      this.captureValid = false;
      this.lastPickValid = false;
   }

   public ShaderHandsShader() {
      this.frameWidth = -1;
      this.frameHeight = -1;
      this.mainTargetFramebufferId = 0;
      this.blendMode = ShaderPipelineManager.BlendMode.NONE;
   }

   private void disposeFramebuffer(HandsFramebuffer var1) {
      if (var1 != null) {
         var1.delete();
      }
   }

   public void markCaptureInvalid() {
      this.capturePrepared = false;
   }

   private boolean isEffectActive() {
      if (this.hasVisibleOutput(this.getShaderHandsModule())) {
         return true;
      }

      ViewModel var1 = this.getViewModelModule();
      return var1 != null && var1.isHandInteractionActive();
   }

   public boolean isHandHovered(double var1, double var3) {
      if (!this.isCaptureReady()) {
         return false;
      } else {
         return TextureManager.isVulkan() ? this.isNearLastPick(var1, var3) : TextureManager.isOpenGl();
      }
   }

   private void renderAdditiveGlow(float var1) {
      this.bindMainFramebuffer();
      this.blendMode = ShaderPipelineManager.BlendMode.ADDITIVE;
      if (TextureManager.isOpenGl()) {
         GlStateManager._enableBlend(0);
         GlStateManager._colorMask(15);
         GlStateManager._disableDepthTest();
         GlStateManager._blendFuncSeparate(770, 1, 1, 1);
      }

      float var2 = 1.0F / Math.max(1, this.frameWidth);
      float var3 = 1.0F / Math.max(1, this.frameHeight);
      this.copyMainTargetTo(ShaderRegistry.handsItemOutline)
         .setVec4(SAMPLER0, 0, this.handsMaskFramebuffer.colorId())
         .setVec4(TEXELSIZE, var2 * 1.6F, var3 * 1.6F)
         .setVec4(INTENSITY, var1)
         .setVec4(SATURATION, 1.35F)
         .setVec4(COLOR, 1.0F, 1.0F, 1.0F, 1.0F)
         .setVec4(CLIPENABLED, 0.0F)
         .setVec4(CLIPRECT, 0.0F, 0.0F, 1.0F, 1.0F);
      this.drawFullscreenQuad();
   }

   private void renderSoftOutline(int var1, int var2, float var3, boolean var4) {
      this.bindMainFramebuffer();
      this.blendMode = ShaderPipelineManager.BlendMode.ADDITIVE;
      if (TextureManager.isOpenGl()) {
         GlStateManager._enableBlend(0);
         GlStateManager._colorMask(15);
         GlStateManager._disableDepthTest();
         GlStateManager._blendFuncSeparate(770, 1, 0, 1);
      }

      float[] var5 = ColorUtil.rgb(var2);
      this.copyMainTargetTo(ShaderRegistry.handsGlow)
         .setVec4(SAMPLER0, 0, var1)
         .setVec4(SAMPLER1, 1, this.handsMaskFramebuffer.colorId())
         .setVec4(COLOR, var5[0], var5[1], var5[2])
         .setVec4(COLOR2, var5[0], var5[1], var5[2])
         .setVec4(EXPOSURE, (var4 ? 2.15F : 2.35F) * var3)
         .setVec4(AUTOCOLOR, var4 ? 1.0F : 0.0F)
         .setVec4(SATURATION, var4 ? 0.95F : 1.0F);
      this.drawFullscreenQuad();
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
      this.quadVertexBuffer = RenderSystem.getDevice().createBuffer(() -> SHADERHANDS, 32, var1);
   }

   private void submitPickReadback() {
      if (TextureManager.isVulkan()
         && !this.pickPending
         && this.handsMaskFramebuffer != null
         && this.handsMaskFramebuffer.getColorTexture() != null
         && mc.getWindow() != null) {
         double var1 = Math.max(1, mc.getWindow().getScreenWidth());
         double var3 = Math.max(1, mc.getWindow().getScreenHeight());
         double var5 = mc.mouseHandler.xpos() * mc.getWindow().getWidth() / var1;
         double var7 = mc.mouseHandler.ypos() * mc.getWindow().getHeight() / var3;
         int var9 = Mth.clamp((int)Math.floor(var5 / Math.max(1, mc.getWindow().getWidth()) * this.frameWidth), 0, this.frameWidth - 1);
         int var10 = Mth.clamp((int)Math.floor((1.0 - var7 / Math.max(1, mc.getWindow().getHeight())) * this.frameHeight), 0, this.frameHeight - 1);
         int var11 = 3;
         int var12 = Math.max(0, var9 - var11);
         int var13 = Math.max(0, var10 - var11);
         int var14 = Math.min(this.frameWidth - var12, var11 * 2 + 1);
         int var15 = Math.min(this.frameHeight - var13, var11 * 2 + 1);
         long var16 = (long)this.frameWidth * this.frameHeight * 4L;
         if (this.pickBuffer == null || this.pickBuffer.isClosed() || this.pickBuffer.size() < var16) {
            this.releasePickBuffer();
            this.pickBuffer = RenderSystem.getDevice().createBuffer(() -> SHADERHANDS_PICK_READBACK, 9, var16);
         }

         GpuBuffer var18 = this.pickBuffer;
         this.pickPending = true;

         try {
            RenderSystem.getDevice()
               .createCommandEncoder()
               .copyTextureToBuffer(
                  this.handsMaskFramebuffer.getColorTexture(),
                  var18,
                  0L,
                  () -> this.renderSoftOutline(var18, var5, var7, var14, var15),
                  0,
                  var12,
                  var13,
                  var14,
                  var15
               );
         } catch (Throwable var19) {
            this.pickPending = false;
            this.lastPickValid = false;
         }
      }
   }

   public void reset() {
      this.markCaptureInvalid();
      this.deleteFramebuffers();
      this.captureValid = false;
      this.pickPixelBuffer = null;
      this.releasePickBuffer();
      this.hoveredHandRect = null;
      this.handsBoundingRect = null;
      this.animatedGlow = 0.0F;
      this.lastUpdateNanos = 0L;
   }

   private ShaderUniforms copyMainTargetTo(ShaderUniforms var1) {
      this.activeUniforms = var1;
      var1.setVec4();
      this.modelViewMatrix.identity().scale(GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight(), 1.0F);
      var1.setVec4(PROJMAT, this.getOrthoMatrix());
      var1.setVec4(MODELVIEWMAT, this.modelViewMatrix);
      return var1;
   }

   private void isHandHovered(ShaderHands var1) {
      this.renderSoftOutline(null);
      if (var1.isItemGlowMode()) {
         this.isNearLastPick(var1);
         this.restoreGlStateInternal();
      } else {
         float var2 = var1.getGlowStrength();
         float var3 = var1.getFill();
         float var4 = var1.getOpacity();
         int var5 = HudBackgroundRenderer.getAccentColor();
         int var6 = ColorUtil.parseHex(var5, 0.35F);
         boolean var7 = var2 > 0.001F;
         boolean var8 = var3 > 0.001F && var4 > 0.001F;
         if (var7) {
            int var9 = this.isNearLastPick(var1.getGlowRadius(), this.handsMaskFramebuffer.colorId(), 1.65F);
            this.renderSoftOutline(var9, var5, var2, false);
         }

         if (var8) {
            if (TextureManager.isOpenGl()) {
               GlStateManager._blendFuncSeparate(770, 771, 0, 1);
            }

            this.blendMode = ShaderPipelineManager.BlendMode.ALPHA;
            this.renderSoftOutline(var1, var5, var6, var2, var3, var4);
         }

         this.restoreGlStateInternal();
      }
   }

   private ViewModel getViewModelModule() {
      return DeepSeekClient.getInstance() != null && DeepSeekClient.getInstance().getModuleManager() != null
         ? DeepSeekClient.getInstance().getModuleManager().getModuleByName(ViewModel.class)
         : null;
   }

   private void setupAlphaBlending() {
      this.blendMode = ShaderPipelineManager.BlendMode.ALPHA;
      if (TextureManager.isOpenGl()) {
         GlStateManager._blendFuncSeparate(770, 771, 1, 771);
      }
   }

   private void isNearLastPick(ShaderHands var1) {
      float var2 = var1.getGlowStrength();
      float var3 = var1.getOutlineStrength();
      if (var2 > 0.001F) {
         int var4 = this.isNearLastPick(var1.getGlowRadius(), this.handsMaskFramebuffer.colorId(), 1.18F);
         this.renderSoftOutline(var4, HudBackgroundRenderer.getAccentColor(), var2 * var1.getOpacity() * 0.95F, true);
      }

      if (var3 > 0.001F && var1.getOpacity() > 0.001F) {
         this.renderAdditiveGlow(var3 * var1.getOpacity());
      }
   }

   private void renderHandsOverlay(ShaderHands var1) {
      if (TextureManager.isOpenGl()) {
         GlStateManager._disableScissorTest();
      }

      boolean var2 = this.hasVisibleOutput(var1);
      if (var2) {
         this.isHandHovered(var1);
      }

      ViewModel var3 = this.getViewModelModule();
      if (var3 != null && var3.isHandInteractionActive()) {
         this.renderSoftOutline(null);
         ScreenRect var4 = var3.getActiveHandBounds();
         boolean var5 = var4 != null;
         if (var5) {
            this.hoveredHandRect = var4;
            this.handsBoundingRect = var3.getInteractionBounds();
         }

         float var6 = var5 ? (var3.isDraggingHand() ? 1.0F : 0.7F) : 0.0F;
         this.updateAnimatedIntensity(var6);
         if (this.hoveredHandRect != null && this.animatedGlow > 0.005F) {
            this.renderSoftOutline(this.handsBoundingRect, this.animatedGlow, var3.isDraggingHand());
            this.renderSoftOutline(null);
         }
      } else {
         this.animatedGlow = 0.0F;
         this.lastUpdateNanos = 0L;
         this.hoveredHandRect = null;
         this.handsBoundingRect = null;
      }

      if (TextureManager.isOpenGl()) {
         GlStateManager._disableScissorTest();
      }

      this.restoreGlStateInternal();
      this.markCaptureInvalid();
   }

   private ShaderHands getShaderHandsModule() {
      return DeepSeekClient.getInstance() != null && DeepSeekClient.getInstance().getModuleManager() != null
         ? DeepSeekClient.getInstance().getModuleManager().getModuleByName(ShaderHands.class)
         : null;
   }

   private void isHandHovered(ShaderUniforms var1, int var2, int var3, float var4) {
      var1.setVec4(USIZE, (float)Math.max(1, var2), (float)Math.max(1, var3));
      var1.setVec4(UOFFSET, var4, var4);
      var1.setVec4(UHALFPIXEL, 0.5F / Math.max(1, var2), 0.5F / Math.max(1, var3));
   }

   private void updateAnimatedIntensity(float var1) {
      long var2 = System.nanoTime();
      float var4 = this.lastUpdateNanos == 0L ? 0.016666668F : Mth.clamp((float)(var2 - this.lastUpdateNanos) / 1.0E9F, 0.0F, 0.05F);
      float var5 = var1 > this.animatedGlow ? 13.0F : 9.0F;
      float var6 = 1.0F - (float)Math.exp(-var5 * var4);
      this.animatedGlow = Mth.lerp(var6, this.animatedGlow, var1);
      if (var1 == 0.0F && this.animatedGlow < 0.005F) {
         this.animatedGlow = 0.0F;
         this.hoveredHandRect = null;
         this.handsBoundingRect = null;
      }

      this.lastUpdateNanos = var2;
   }

   private void restoreGlStateInternal() {
      if (TextureManager.isVulkan()) {
         this.bindMainFramebuffer();
         this.blendMode = ShaderPipelineManager.BlendMode.NONE;
      } else {
         GlStateManager._colorMask(15);
         GlStateManager._depthMask(true);
         GlStateManager._enableDepthTest();
         GlStateManager._depthFunc(518);
         GlStateManager._enableCull();
         GlStateManager._disableBlend(0);
         this.setupAlphaBlending();

         for (int var1 = 0; var1 < 4; var1++) {
            GlStateManager._activeTexture(33984 + var1);
            GlStateManager._bindTexture(0);
         }

         GlStateManager._activeTexture(33984);
         this.bindMainFramebuffer();
      }
   }

   private void renderSoftOutline(ScreenRect var1) {
      this.handsMaskFramebuffer.bind();
      this.handsMaskFramebuffer.clear();
      this.blendMode = ShaderPipelineManager.BlendMode.NONE;
      if (TextureManager.isOpenGl()) {
         GlStateManager._disableDepthTest();
         GlStateManager._depthMask(false);
         GlStateManager._disableBlend(0);
         GlStateManager._disableCull();
      }

      ShaderUniforms var2 = this.copyMainTargetTo(ShaderRegistry.handsMaskDiff)
         .setVec4(SAMPLER0, 0, this.beforeHandsFramebuffer.colorId())
         .setVec4(SAMPLER1, 1, this.afterHandsFramebuffer.colorId())
         .setVec4(SAMPLER2, 2, this.beforeHandsFramebuffer.depthId())
         .setVec4(SAMPLER3, 3, this.afterHandsFramebuffer.depthId());
      if (var1 != null) {
         var2.setVec4(CLIPENABLED, 1.0F).setVec4(CLIPRECT, var1.minX(), var1.minY(), var1.maxX(), var1.maxY());
      } else {
         var2.setVec4(CLIPENABLED, 0.0F).setVec4(CLIPRECT, 0.0F, 0.0F, 1.0F, 1.0F);
      }

      this.drawFullscreenQuad();
      this.captureValid = true;
      this.submitPickReadback();
   }

   private void renderSoftOutline(GpuBuffer var1, double var2, double var4, int var6, int var7) {
      boolean var8 = false;

      try {
         if (!var1.isClosed()) {
            MappedView var9_2 = var1.map(true, false);

            try {
               ByteBuffer var10 = var9_2.data();
               int var11 = var6 * var7;

               for (int var12 = 0; var12 < var11; var12++) {
                  if ((var10.get(var12 * 4 + 3) & 255) > 32) {
                     var8 = true;
                     break;
                  }
               }
            } catch (Throwable var19) {
               if (var9_2 != null) {
                  try {
                     var9_2.close();
                  } catch (Throwable var18) {
                     var19.addSuppressed(var18);
                  }
               }

               throw var19;
            }

            if (var9_2 != null) {
               var9_2.close();
            }
         }

         this.lastPickX = var2;
         this.lastPickY = var4;
         this.lastPickHit = var8;
         this.lastPickValid = true;
      } catch (Throwable var9) {
         this.lastPickValid = false;
      } finally {
         this.pickPending = false;
      }
   }

   private void ensureBlurChain(int var1) {
      while (this.blurFramebuffers.size() > var1) {
         this.disposeFramebuffer(this.blurFramebuffers.remove(this.blurFramebuffers.size() - 1));
      }

      for (int var2 = 0; var2 < var1; var2++) {
         int var3 = Math.max(2, this.frameWidth >> var2 + 1);
         int var4 = Math.max(2, this.frameHeight >> var2 + 1);
         if (var2 >= this.blurFramebuffers.size()) {
            this.blurFramebuffers.add(new HandsFramebuffer(var3, var4, false, true));
         } else {
            HandsFramebuffer var5 = this.blurFramebuffers.get(var2);
            if (var5.width != var3 || var5.height != var4) {
               this.disposeFramebuffer(var5);
               this.blurFramebuffers.set(var2, new HandsFramebuffer(var3, var4, false, true));
            }
         }
      }
   }

   public void renderAfterHands() {
      if (!this.isEffectActive()) {
         this.captureValid = false;
         this.markCaptureInvalid();
      } else {
         try {
            this.ensureInitialized();
            if (this.failed || this.quadVertexBuffer == null) {
               return;
            }

            this.ensureFramebuffers();
            if (this.beforeHandsFramebuffer == null || this.afterHandsFramebuffer == null || this.handsMaskFramebuffer == null || !this.capturePrepared) {
               return;
            }

            this.copyMainTargetTo(this.afterHandsFramebuffer);
            this.renderHandsOverlay(this.getShaderHandsModule());
         } catch (Throwable var1) {
            this.failed = true;
            this.markCaptureInvalid();
            var1.printStackTrace();
         }
      }
   }

   public boolean renderSoftOutline(double var1, double var3) {
      if (!this.isCaptureReady()) {
         return false;
      }

      if (TextureManager.isVulkan()) {
         return this.isNearLastPick(var1, var3) && this.lastPickHit;
      }

      double var5 = Math.max(1, mc.getWindow().getWidth());
      double var7 = Math.max(1, mc.getWindow().getHeight());
      int var9 = Mth.clamp((int)Math.floor(var1 / var5 * this.frameWidth), 0, this.frameWidth - 1);
      int var10 = Mth.clamp((int)Math.floor((1.0 - var3 / var7) * this.frameHeight), 0, this.frameHeight - 1);
      int var11 = 3;
      int var12 = Math.max(0, var9 - var11);
      int var13 = Math.max(0, var10 - var11);
      int var14 = Math.min(this.frameWidth - var12, var11 * 2 + 1);
      int var15 = Math.min(this.frameHeight - var13, var11 * 2 + 1);
      int var16 = var14 * var15 * 4;
      if (this.pickPixelBuffer == null || this.pickPixelBuffer.capacity() < var16) {
         this.pickPixelBuffer = BufferUtils.createByteBuffer(var16);
      }

      this.pickPixelBuffer.clear();
      GlStateManager._glBindFramebuffer(36008, this.handsMaskFramebuffer.fbo());
      GL11.glReadPixels(var12, var13, var14, var15, 6408, 5121, this.pickPixelBuffer);
      this.bindMainFramebuffer();
      int var17 = var14 * var15;

      for (int var18 = 0; var18 < var17; var18++) {
         if ((this.pickPixelBuffer.get(var18 * 4 + 3) & 255) > 32) {
            return true;
         }
      }

      return false;
   }

   public void captureBeforeHands() {
      if (!this.isEffectActive()) {
         this.captureValid = false;
         this.markCaptureInvalid();
      } else {
         try {
            this.ensureInitialized();
            if (this.failed || this.quadVertexBuffer == null) {
               return;
            }

            this.ensureFramebuffers();
            if (this.beforeHandsFramebuffer == null) {
               return;
            }

            this.copyMainTargetTo(this.beforeHandsFramebuffer);
            this.capturePrepared = true;
         } catch (Throwable var1) {
            this.failed = true;
            this.markCaptureInvalid();
            var1.printStackTrace();
         }
      }
   }
}
