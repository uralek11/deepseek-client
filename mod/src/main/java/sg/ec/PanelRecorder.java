package sg.ec;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.opengl.GlStateManager;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.joml.Matrix4f;

public final class PanelRecorder implements MinecraftAccess, AutoCloseable {
   private CustomFramebuffer overlayFramebuffer;
   private static final String NO_PANEL_RECORDING = "No panel recording";
   private static PanelRecorder activeRecorder;
   private final IntArrayBuilder intArrayBuilder = new IntArrayBuilder();
   private int[] capturedCommands;
   private static final String ALPHA_SLIDER = "alpha_slider";
   private final List<Runnable> deferredTasks = new ArrayList<>();
   private static final String ROUNDED_RECTANGLE = "rounded_rectangle";
   private static int pendingCaptureRequests;
   private static final String NESTED_PANEL_CAPTURE = "Nested panel capture";
   private PanelRecorder.PanelCaptureBounds currentPanelBounds;
   private static final String PANEL_DRAW_FAILED = "Panel draw failed";
   private boolean captureFailed;
   private static final String GLOW_RECT = "glow_rect";
   private static final String GRADIENT_RECT = "gradient_rect";
   private static final String SHAPE = "shape";
   private static final String ROUNDED_RECTANGLE_TOP_TINT = "rounded_rectangle_top_tint";
   private long drawCount;
   private static final String OUTLINE = "outline";
   private long captureCount;
   private static PanelRecorder.PanelCaptureTarget nestedCapture;
   private static final String BLUR_RECT = "blur_rect";
   private boolean commandsValid;
   private CustomFramebuffer panelFramebuffer;
   private static final String FLAT_RECT = "flat_rect";
   private static final String HUE_SLIDER = "hue_slider";
   private boolean closed;

   public static void invalidateRecording() {
      if (activeRecorder != null) {
         activeRecorder.commandsValid = false;
      }
   }

   public long getCaptureCount() {
      return this.captureCount;
   }

   public static void requestCapture() {
      RenderTaskQueue.runTaskLists(() -> pendingCaptureRequests = 1, RenderTaskQueue.RenderStage.SCREEN);
   }

   private static void captureToFramebuffer(CustomFramebuffer var0, PanelRecorder.PanelCaptureBounds var1, float var2, List<Runnable> var3) {
      if (nestedCapture != null) {
         throw new IllegalStateException(NESTED_PANEL_CAPTURE);
      }

      nestedCapture = new PanelRecorder.PanelCaptureTarget(var0, var1, var2);

      try {
         disableScissor();
         var0.bind();
         var0.clear();
         var3.forEach(Runnable::run);
      } finally {
         nestedCapture = null;
         disableScissor();
         TextureManager.useMainRenderTarget();
      }
   }

   private void captureToFramebuffer(PanelRecorder.PanelCaptureBounds var1, int[] var2, List<Runnable> var3) {
      if (!this.closed) {
         if (var2 != null && !this.captureFailed && pendingCaptureRequests != 0 && var1.width > 0 && var1.height > 0) {
            pendingCaptureRequests--;

            try {
               this.captureToFramebuffer(var1);
               captureToFramebuffer(this.panelFramebuffer, var1, 0.0F, var3);
               captureToFramebuffer(this.overlayFramebuffer, var1, 1.0F, var3);
               this.capturedCommands = var2;
               this.captureCount++;
               this.composeFramebuffers(var1);
            } catch (RuntimeException var4) {
               this.captureFailed = true;
               this.capturedCommands = null;
               System.err.println("[DeepSeek/ClickGUI] Panel cache disabled: " + var4.getMessage());
               this.deleteFramebuffers();
               var3.forEach(Runnable::run);
            }
         } else {
            this.capturedCommands = null;
            var3.forEach(Runnable::run);
         }
      }
   }

   private void composeFramebuffers(PanelRecorder.PanelCaptureBounds var1) {
      if (this.panelFramebuffer != null && this.overlayFramebuffer != null) {
         float var2 = (float)GuiScaleHelper.getScaledWidth() / var1.screenWidth;
         float var3 = (float)GuiScaleHelper.getScaledHeight() / var1.screenHeight;
         RoundedRectShader.drawGlowRectCorners(
            this.panelFramebuffer.getTexture(),
            this.overlayFramebuffer.getTexture(),
            var1.left * var2,
            (var1.screenHeight - var1.bottom - var1.height) * var3,
            var1.width * var2,
            var1.height * var3
         );
      }
   }

   public static boolean bindNestedFramebuffer() {
      if (nestedCapture == null) {
         return false;
      }

      nestedCapture.customFramebuffer.bind();
      return true;
   }

   public static boolean captureToFramebuffer(
      ShaderUniforms var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      int var6,
      boolean var7,
      boolean var8,
      Consumer<ShaderUniforms> var9,
      RoundedRectShader.RectTransform var10,
      Runnable var11
   ) {
      if (activeRecorder == null) {
         return false;
      }

      boolean var12;
      label64: {
         label63: {
            var12 = captureToFramebuffer(var0);
            if (!var12) {
               switch (var0.getShaderName()) {
                  case FLAT_RECT:
                  case ROUNDED_RECTANGLE:
                  case OUTLINE:
                  case GRADIENT_RECT:
                  case ROUNDED_RECTANGLE_TOP_TINT:
                  case HUE_SLIDER:
                  case ALPHA_SLIDER:
                     break;
                  default:
                     break label63;
               }
            }

            if (!var7 && var10 == null) {
               break label64;
            }
         }

         activeRecorder.commandsValid = false;
      }

      IntArrayBuilder var13 = activeRecorder.intArrayBuilder;
      var13.addString(SHAPE);
      var13.addString(var0.getShaderName());
      var13.addFloat(var1);
      var13.addFloat(var2);
      var13.addFloat(var3);
      var13.addFloat(var4);
      var13.addFloat(var5);
      var13.addInt(var12 ? 0 : var6);
      var13.addInt(var7 ? 1 : 0);
      var13.addInt(var8 ? 1 : 0);
      var0.setVec4(var13, var9);
      composeFramebuffers(var11);
      return true;
   }

   public static Matrix4f composeFramebuffers() {
      return nestedCapture == null ? null : nestedCapture.projectionMatrix;
   }

   public static boolean captureToFramebuffer(ShaderUniforms var0) {
      return var0.getShaderName().equals(GLOW_RECT) || var0.getShaderName().equals(BLUR_RECT);
   }

   public static void checkDrawSucceeded(boolean var0) {
      if (!var0 && nestedCapture != null) {
         throw new IllegalStateException(PANEL_DRAW_FAILED);
      }
   }

   public static IntArrayBuilder captureToFramebuffer() {
      return activeRecorder == null ? null : activeRecorder.intArrayBuilder;
   }

   public static void composeFramebuffers(Runnable var0) {
      if (activeRecorder == null) {
         throw new IllegalStateException(NO_PANEL_RECORDING);
      }

      activeRecorder.deferredTasks.add(var0);
   }

   @Override
   public void close() {
      this.closed = true;
      this.capturedCommands = null;
      this.deferredTasks.clear();
      this.deleteFramebuffers();
   }

   public long getDrawCount() {
      return this.drawCount;
   }

   private static void disableScissor() {
      if (TextureManager.isVulkan()) {
         TextureManager.clearScissorRect();
      } else {
         GlStateManager._disableScissorTest();
      }
   }

   public static boolean captureToFramebuffer(Runnable var0) {
      if (activeRecorder == null) {
         return false;
      }

      activeRecorder.commandsValid = false;
      activeRecorder.deferredTasks.add(var0);
      return true;
   }

   private void deleteFramebuffers() {
      if (this.panelFramebuffer != null) {
         this.panelFramebuffer.delete();
         this.panelFramebuffer = null;
      }

      if (this.overlayFramebuffer != null) {
         this.overlayFramebuffer.delete();
         this.overlayFramebuffer = null;
      }
   }

   public static int getCaptureLeft() {
      return nestedCapture == null ? 0 : nestedCapture.bounds.left;
   }

   private void captureToFramebuffer(PanelRecorder.PanelCaptureBounds var1) {
      if (this.panelFramebuffer == null || this.panelFramebuffer.width != var1.width || this.panelFramebuffer.height != var1.height) {
         this.deleteFramebuffers();
         this.panelFramebuffer = new CustomFramebuffer(var1.width, var1.height, GpuFormat.RGBA16_FLOAT);
         this.overlayFramebuffer = new CustomFramebuffer(var1.width, var1.height, GpuFormat.RGBA16_FLOAT);
      }
   }

   public void captureToFramebuffer(float var1, float var2, float var3, float var4, Runnable var5) {
      if (!this.captureFailed && !this.closed && activeRecorder == null && RenderTaskQueue.isPassActive()) {
         this.currentPanelBounds = PanelRecorder.PanelCaptureBounds.fromGuiRect(var1, var2, var3, var4);
         this.intArrayBuilder.clear();
         this.intArrayBuilder.addInt(this.currentPanelBounds.left);
         this.intArrayBuilder.addInt(this.currentPanelBounds.bottom);
         this.intArrayBuilder.addInt(this.currentPanelBounds.width);
         this.intArrayBuilder.addInt(this.currentPanelBounds.height);
         this.intArrayBuilder.addInt(this.currentPanelBounds.screenWidth);
         this.intArrayBuilder.addInt(this.currentPanelBounds.screenHeight);
         this.intArrayBuilder.addInt(GuiScaleHelper.getScaledWidth());
         this.intArrayBuilder.addInt(GuiScaleHelper.getScaledHeight());
         this.deferredTasks.clear();
         this.commandsValid = true;
         activeRecorder = this;

         try {
            var5.run();
         } finally {
            activeRecorder = null;
         }

         boolean var6 = this.commandsValid && this.intArrayBuilder.contentEquals(this.capturedCommands);
         PanelRecorder.PanelCaptureBounds var7 = this.currentPanelBounds;
         if (var6) {
            RenderTaskQueue.runTaskLists(() -> {
               if (!this.closed) {
                  this.drawCount++;
                  this.composeFramebuffers(var7);
               }
            }, RenderTaskQueue.RenderStage.SCREEN);
         } else {
            List<Runnable> var8 = List.copyOf(this.deferredTasks);
            int[] var9 = this.commandsValid ? this.intArrayBuilder.toArray() : null;
            RenderTaskQueue.runTaskLists(() -> this.captureToFramebuffer(var7, var9, var8), RenderTaskQueue.RenderStage.SCREEN);
         }

         this.deferredTasks.clear();
      } else {
         var5.run();
      }
   }

   public static void captureToFramebuffer(int var0, int var1, int var2, int var3) {
      if (nestedCapture != null) {
         PanelRecorder.PanelCaptureBounds var4 = nestedCapture.bounds;
         int var5 = Math.max(0, var0 - var4.left);
         int var6 = Math.max(0, var1 - var4.bottom);
         int var7 = Math.min(var4.width, var0 - var4.left + var2);
         int var8 = Math.min(var4.height, var1 - var4.bottom + var3);
         var0 = var5;
         var1 = var6;
         var2 = Math.max(0, var7 - var5);
         var3 = Math.max(0, var8 - var6);
      }

      if (TextureManager.isVulkan()) {
         TextureManager.getTextureId(var0, var1, var2, var3);
      } else {
         GlStateManager._enableScissorTest();
         GlStateManager._scissorBox(var0, var1, var2, var3);
      }
   }

   public static float getCacheSource() {
      return nestedCapture == null ? -1.0F : nestedCapture.cacheSource;
   }

   private record PanelCaptureBounds(int left, int bottom, int width, int height, int screenWidth, int screenHeight) {
      static PanelRecorder.PanelCaptureBounds fromGuiRect(float var0, float var1, float var2, float var3) {
         int var4 = MinecraftAccess.mc.getWindow().getWidth();
         int var5 = MinecraftAccess.mc.getWindow().getHeight();
         float var6 = (float)var4 / GuiScaleHelper.getScaledWidth();
         float var7 = (float)var5 / GuiScaleHelper.getScaledHeight();
         int var8 = Math.max(0, (int)Math.floor((var0 - 4.0F) * var6));
         int var9 = Math.max(0, (int)Math.floor((var1 - 4.0F) * var7));
         int var10 = Math.min(var4, (int)Math.ceil((var0 + var2 + 4.0F) * var6));
         int var11 = Math.min(var5, (int)Math.ceil((var1 + var3 + 4.0F) * var7));
         return new PanelRecorder.PanelCaptureBounds(var8, var5 - var11, Math.max(0, var10 - var8), Math.max(0, var11 - var9), var4, var5);
      }
   }

   private static final class PanelCaptureTarget {
      final CustomFramebuffer customFramebuffer;
      final Matrix4f projectionMatrix;
      final float cacheSource;
      final PanelRecorder.PanelCaptureBounds bounds;

      PanelCaptureTarget(CustomFramebuffer var1, PanelRecorder.PanelCaptureBounds var2, float var3) {
         this.customFramebuffer = var1;
         this.bounds = var2;
         this.cacheSource = var3;
         float var4 = (float)GuiScaleHelper.getScaledWidth() / var2.screenWidth;
         float var5 = (float)GuiScaleHelper.getScaledHeight() / var2.screenHeight;
         float var6 = var2.left * var4;
         float var7 = (var2.screenHeight - var2.bottom - var2.height) * var5;
         this.projectionMatrix = new Matrix4f().setOrtho(var6, var6 + var2.width * var4, var7 + var2.height * var5, var7, -1000.0F, 1000.0F);
      }
   }
}
