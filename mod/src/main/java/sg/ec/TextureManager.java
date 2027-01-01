package sg.ec;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.GpuDeviceBackend;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;
import org.joml.Vector4f;
import sg.mx.GpuDeviceMixin;

public final class TextureManager implements MinecraftAccess {
   private static final String GPU_TEXTURE_UPLOAD_IS_ONLY_USED_BY_THE_VULKAN_BR = "GPU texture upload is only used by the Vulkan branch";
   private static int nextTextureId = -1;
   private static final String DEEPSEEK_FALLBACK_WHITE = "DeepSeek fallback white";
   private static final Map<Integer, GpuTextureView> textureViewCache = new HashMap<>();
   private static TextureManager.GraphicsApi cachedBackend;
   private static final IdentityHashMap<GpuTextureView, Integer> REGISTERED_VIEWS = new IdentityHashMap<>();
   private static RenderTarget activeRenderTarget;
   private static final List<GpuTexture> textures = new ArrayList<>();
   private static int fallbackWhiteId;
   private static final List<GpuTextureView> textureViews = new ArrayList<>();
   private static TextureManager.ViewportRect scissorRect;
   private static final String VULKAN_MARKER = ".vulkan.";

   private TextureManager() {
   }

   public static void setRenderTarget(RenderTarget var0) {
      if (isVulkan()) {
         activeRenderTarget = var0;
      }
   }

   public static boolean isOpenGl() {
      return getBackend() == TextureManager.GraphicsApi.OPENGL;
   }

   public static int getFallbackWhiteId() {
      if (fallbackWhiteId != 0) {
         return fallbackWhiteId;
      }

      BufferedImage var0 = new BufferedImage(1, 1, 2);
      var0.setRGB(0, 0, -1);
      fallbackWhiteId = setRenderTarget(DEEPSEEK_FALLBACK_WHITE, var0);
      return fallbackWhiteId;
   }

   public static TextureManager.ViewportRect getScissorRect() {
      return scissorRect;
   }

   public static void resetState() {
      activeRenderTarget = null;
      scissorRect = null;
   }

   public static int getTextureId(Identifier var0) {
      return registerTextureView(mc.getTextureManager().getTexture(var0).getTextureView());
   }

   public static void getTextureId(RenderTarget var0) {
      if (isVulkan() && var0 != null && var0.getColorTexture() != null) {
         RenderSystem.getDevice().createCommandEncoder().clearColorTexture(var0.getColorTexture(), new Vector4f(0.0F, 0.0F, 0.0F, 0.0F));
      }
   }

   public static void clearScissorRect() {
      if (isVulkan()) {
         scissorRect = null;
      }
   }

   public static void getTextureId(int var0, int var1, int var2, int var3) {
      if (isVulkan()) {
         scissorRect = new TextureManager.ViewportRect(var0, var1, var2, var3);
      }
   }

   public static int registerTextureView(GpuTextureView var0) {
      if (var0 != null && !var0.isClosed() && !var0.texture().isClosed()) {
         Integer var1 = REGISTERED_VIEWS.get(var0);
         if (var1 != null) {
            return var1;
         }

         int var2 = nextTextureId--;
         REGISTERED_VIEWS.put(var0, var2);
         textureViewCache.put(var2, var0);
         return var2;
      } else {
         if (var0 != null) {
            unregisterTextureView(var0);
         }

         return 0;
      }
   }

   public static RenderTarget getRenderTarget() {
      return activeRenderTarget != null ? activeRenderTarget : mc.gameRenderer.mainRenderTarget();
   }

   public static void useMainRenderTarget() {
      if (isVulkan()) {
         activeRenderTarget = mc.gameRenderer.mainRenderTarget();
      }
   }

   public static int setRenderTarget(String var0, BufferedImage var1) {
      if (!isVulkan()) {
         throw new IllegalStateException(GPU_TEXTURE_UPLOAD_IS_ONLY_USED_BY_THE_VULKAN_BR);
      }

      int var2 = var1.getWidth();
      int var3 = var1.getHeight();
      NativeImage var4 = new NativeImage(var2, var3, false);

      try {
         for (int var5 = 0; var5 < var3; var5++) {
            for (int var6_2 = 0; var6_2 < var2; var6_2++) {
               var4.setPixel(var6_2, var5, var1.getRGB(var6_2, var5));
            }
         }

         GpuTexture var5_2 = RenderSystem.getDevice().createTexture(var0, 5, GpuFormat.RGBA8_UNORM, var2, var3, 1, 1);
         GpuTextureView var6 = RenderSystem.getDevice().createTextureView(var5_2);
         RenderSystem.getDevice().createCommandEncoder().writeToTexture(var5_2, var4);
         textures.add(var5_2);
         textureViews.add(var6);
         return registerTextureView(var6);
      } finally {
         var4.close();
      }
   }

   public static boolean isVulkan() {
      return getBackend() == TextureManager.GraphicsApi.VULKAN;
   }

   public static void unregisterTextureView(GpuTextureView var0) {
      Integer var1 = REGISTERED_VIEWS.remove(var0);
      if (var1 != null) {
         textureViewCache.remove(var1);
      }
   }

   public static TextureManager.GraphicsApi getBackend() {
      if (cachedBackend == null) {
         GpuDeviceBackend var0 = ((GpuDeviceMixin)RenderSystem.getDevice()).deepseek$getBackend();
         String var1 = var0.getClass().getName().toLowerCase();
         cachedBackend = var1.contains(VULKAN_MARKER) ? TextureManager.GraphicsApi.VULKAN : TextureManager.GraphicsApi.OPENGL;
         System.out.println("[DeepSeek/Render] Active branch: " + cachedBackend);
      }

      return cachedBackend;
   }

   public static GpuTextureView setRenderTarget(int var0) {
      GpuTextureView var1 = textureViewCache.get(var0);
      if (var1 == null || !var1.isClosed() && !var1.texture().isClosed()) {
         return var1;
      }

      unregisterTextureView(var1);
      return null;
   }

   public enum GraphicsApi {
      OPENGL,
      VULKAN;
   }

   public record ViewportRect(int x, int y, int width, int height) {
   }
}
