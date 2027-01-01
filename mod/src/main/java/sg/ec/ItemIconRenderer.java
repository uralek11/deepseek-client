package sg.ec;

import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public final class ItemIconRenderer {
   private static final Map<ItemStackRenderState, ItemIconRenderer.IconRenderParams> renderParamsCache = new WeakHashMap<>();
   private static ItemIconRenderer.IconRenderParams iconRenderParams;

   private ItemIconRenderer() {
   }

   public static ItemIconRenderer.IconRenderParams takePendingBounds(ItemStackRenderState var0) {
      return renderParamsCache.remove(var0);
   }

   public static void renderIcon(GuiGraphicsExtractor var0, ItemStack var1, float var2, float var3, float var4, float var5) {
      float var6 = Mth.clamp(var5, 0.0F, 1.0F);
      if (var0 != null && var1 != null && !var1.isEmpty() && !(var6 <= 0.02F)) {
         if (!RenderTaskQueue.isPassActive()) {
            RoundedRectShader.drawGlowRectCorners(var0, var1, var2, var3, var4, var5);
         } else {
            float var7 = var4 * var6;
            float var8 = (var4 - var7) / 2.0F;
            ItemIconRenderer.IconRenderParams var9 = new ItemIconRenderer.IconRenderParams(var2 + var8, var3 + var8, var7, var6);
            ItemIconRenderer.IconRenderParams var10 = iconRenderParams;
            iconRenderParams = var9;

            try {
               RoundedRectShader.drawGlowRectCorners(var0, var1, var2, var3, var4, var5);
            } finally {
               iconRenderParams = var10;
            }
         }
      }
   }

   public static void storePendingBounds(ItemStackRenderState var0) {
      if (iconRenderParams != null) {
         renderParamsCache.put(var0, iconRenderParams);
      }
   }

   public static final class IconRenderParams {
      private float textureV0;
      private final float y;
      private float textureV1;
      private float textureU1;
      private GpuTextureView textureView;
      private final float size;
      private final float opacity;
      private final float x;
      private float textureU0;

      private IconRenderParams(float var1, float var2, float var3, float var4) {
         this.x = var1;
         this.y = var2;
         this.size = var3;
         this.opacity = var4;
         RenderTaskQueue.runTaskLists(this::renderCapturedIcon);
      }

      private void renderCapturedIcon() {
         try {
            if (this.textureView != null) {
               RoundedRectShader.drawGlowRectCorners(
                  this.textureView, this.x, this.y, this.size, this.size, this.textureU0, this.textureV0, this.textureU1, this.textureV1, this.opacity
               );
            }
         } finally {
            this.textureView = null;
         }
      }

      public boolean captureTextureRegion(GpuTextureView var1, float var2, float var3, float var4, float var5) {
         if (var1 != null
            && !var1.isClosed()
            && !var1.texture().isClosed()
            && Float.isFinite(var2)
            && Float.isFinite(var3)
            && Float.isFinite(var4)
            && Float.isFinite(var5)
            && !(var2 < 0.0F)
            && !(var4 > 1.0F)
            && !(var5 < 0.0F)
            && !(var3 > 1.0F)
            && !(var4 <= var2)
            && !(var3 <= var5)) {
            this.textureView = var1;
            this.textureU0 = var2;
            this.textureV0 = var3;
            this.textureU1 = var4;
            this.textureV1 = var5;
            return true;
         } else {
            return false;
         }
      }
   }
}
