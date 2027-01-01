package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class CosmeticBrowserWidget implements MinecraftAccess {
   private static final float BLUR_ALPHA_FACTOR = 0.72F;
   private final Map<Integer, Animation> previewAnimations;
   private float maxScroll;
   private static final float MAX_PREVIEW_SCALE = 25.0F;
   private float x;
   private final Animation fadeAnimation;
   private float width;
   private float targetScroll;
   private float y;
   private static final float SCROLL_STEP = 38.0F;
   private static final float PREVIEW_OFFSET_Y = 3.0F;
   private final Animation scrollAnimation;
   private static final float ENTITY_Y_OFFSET = 0.04F;
   private static final float PREVIEW_WIDTH_SCALE = 0.48F;
   private final Map<Integer, Animation> cardAnimations;
   private static final float PREVIEW_HEIGHT_SCALE = 0.46F;
   private static final float PREVIEW_OFFSET_X = 8.0F;
   private final CosmeticPreviewCache previewCache = new CosmeticPreviewCache();
   private static final float PREVIEW_BODY_ROTATION = 205.0F;
   private static final float DEFAULT_ROTATION = 0.0F;
   private float height;
   private final List<CosmeticBrowserWidget.CosmeticCardBounds> slotBounds;
   private final CosmeticManager cosmeticManager;

   public CosmeticBrowserWidget(CosmeticManager var1) {
      this.scrollAnimation = new Animation(0.0F, 10.0F, Easing.easeOutCubic);
      this.fadeAnimation = new Animation(1.0F, 4.5F, Easing.easeOutSine);
      this.cardAnimations = new HashMap<>();
      this.previewAnimations = new HashMap<>();
      this.slotBounds = new ArrayList<>();
      this.cosmeticManager = var1;
   }

   public void resetScroll() {
      this.targetScroll = 0.0F;
      this.scrollAnimation.snapTo(0.0F);
   }

   private void renderCard(GuiGraphicsExtractor var1, CosmeticEntry var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      boolean var9 = this.isHovered(var6, var7) && HoverUtil.isHovered(var6, var7, var3, var4, var5, 66.0F);
      boolean var10 = this.cosmeticManager.isEquipped(var2);
      Animation var11 = this.cardAnimations.computeIfAbsent(var2.getId(), var0 -> new Animation(0.0F, 5.0F, Easing.easeOutSine));
      Animation var12 = this.previewAnimations.computeIfAbsent(var2.getId(), var1x -> new Animation(var10 ? 1.0F : 0.0F, 4.5F, Easing.easeOutSine));
      var11.update(var9 ? 1.0F : 0.0F);
      var12.update(var10 ? 1.0F : 0.0F);
      float var13 = var11.getValue();
      float var14 = var12.getValue();
      GuiTheme.getPanelBackground(var3, var4, var5, 66.0F, 4.5F, 0.0F, var8);
      RoundedRectShader.drawGlowRectCorners(var3, var4, var5, 66.0F, 5.0F, 0.65F, GuiTheme.drawBackground(), var8 * Math.max(var14, var13 * 0.28F));
      float var15 = Math.min(48.0F, var5 - 10.0F);
      float var16 = var3 + (var5 - var15) / 2.0F;
      this.renderCard(var1, var2, var16, var4 + 4.0F, var15, 48.0F, var8);
      String var17 = renderCard(var2.getName(), var5 - 8.0F);
      float var18 = var3 + var5 / 2.0F - FontManager.semiboldFont[12].getStringWidth(var17) / 2.0F;
      FontManager.semiboldFont[12].drawComponent(var1, var17, var18, var4 + 53.0F, ColorUtil.applyAlphaFactor(GuiTheme.getInactiveText(), var8));
      FontManager.semiboldFont[12]
         .drawComponent(var1, var17, var18, var4 + 53.0F, ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var8 * Math.max(var13, var14 * 0.88F)));
      this.slotBounds.add(new CosmeticBrowserWidget.CosmeticCardBounds(var2, var3, var4, var5, 66.0F, var8));
      CursorManager.setHandCursor(var9);
   }

   public void close() {
      this.previewCache.close();
   }

   public void scroll(double var1) {
      this.targetScroll = Math.max(0.0F, Math.min(this.maxScroll, this.targetScroll - (float)var1 * 38.0F));
   }

   private void renderCard(GuiGraphicsExtractor var1, CosmeticEntry var2, float var3, float var4, float var5, float var6, float var7) {
      if (var2.getCategory() == CosmeticCategory.SWORD) {
         ItemStack var8_2 = new ItemStack(Items.DIAMOND_SWORD);
         var8_2.set(DataComponents.ITEM_MODEL, var2.getItemModel());
         float var9 = Math.min(48.0F, Math.min(var5, var6));
         ItemIconRenderer.renderIcon(var1, var8_2, var3 + (var5 - var9) / 2.0F, var4 + (var6 - var9) / 2.0F, var9, var7);
      } else if (mc.player != null) {
         float var8 = var3 - 8.0F;
         float var9 = var4 - 3.0F;
         float var10 = var5 + 16.0F;
         float var11 = var6 + 6.0F;
         int var12 = var2.getId();
         if (!this.previewCache.render(var12, var8, var9, var10, var11, var7)) {
            EntityRenderState var13 = mc.getEntityRenderDispatcher().extractEntity(mc.player, 1.0F);
            var13.lightCoords = 15728880;
            var13.shadowPieces.clear();
            var13.outlineColor = 0;
            if (var13 instanceof LivingEntityRenderState var14) {
               var14.bodyRot = var2.getCategory() != CosmeticCategory.BODYWEAR && var2.getCategory() != CosmeticCategory.CAPE ? 205.0F : 0.0F;
               var14.yRot = 0.0F;
               var14.xRot = 0.0F;
               var14.boundingBoxWidth = var14.boundingBoxWidth / var14.scale;
               var14.boundingBoxHeight = var14.boundingBoxHeight / var14.scale;
               var14.scale = 1.0F;
               EntityRenderDataCache.getEntry(var14, var2);
            }

            float var14_2 = GuiScaleHelper.getScaleRatio();
            int var15 = Math.round((var3 - 8.0F) * var14_2);
            int var16 = Math.round((var4 - 3.0F) * var14_2);
            int var17 = Math.round((var3 + var5 + 8.0F) * var14_2);
            int var18 = Math.round((var4 + var6 + 3.0F) * var14_2);
            float var19 = Math.min(25.0F, Math.min(var5 * 0.48F, var6 * 0.46F)) * var14_2;
            CosmeticPipCache.captureSnapshot(var13, var7, var12, this.previewCache);
            var1.entity(
               var13,
               var19,
               new Vector3f(0.0F, var13.boundingBoxHeight / 2.0F + 0.04F, 0.0F),
               new Quaternionf().rotateZ((float) Math.PI),
               null,
               var15,
               var16,
               var17,
               var18
            );
         }
      }
   }

   private List<CosmeticEntry> renderCard(CosmeticCategory var1, String var2) {
      String var3 = var2.trim().toLowerCase(Locale.ROOT);
      return this.cosmeticManager
         .getEntries()
         .stream()
         .filter(var1x -> var1x.getCategory() == var1)
         .filter(var1x -> var3.isEmpty() || var1x.getName().toLowerCase(Locale.ROOT).contains(var3))
         .toList();
   }

   public CosmeticEntry renderCard(float var1, float var2) {
      if (!this.isHovered(var1, var2)) {
         return null;
      }

      for (CosmeticBrowserWidget.CosmeticCardBounds var4 : this.slotBounds) {
         float var5 = Math.max(this.x, var4.x);
         float var6 = Math.max(this.y, var4.y);
         float var7 = Math.min(this.x + this.width, var4.x + var4.width);
         float var8 = Math.min(this.y + this.height, var4.y + var4.height);
         if (var4.alpha > 0.12F && var7 > var5 && var8 > var6 && HoverUtil.isHovered(var1, var2, var5, var6, var7 - var5, var8 - var6)) {
            return var4.entry;
         }
      }

      return null;
   }

   public void resetAnimations() {
      this.resetScroll();
      this.fadeAnimation.snapTo(0.0F);
   }

   private static String renderCard(String var0, float var1) {
      if (FontManager.semiboldFont[12].getStringWidth(var0) <= var1) {
         return var0;
      }

      String var2 = var0;

      while (!var2.isEmpty() && FontManager.semiboldFont[12].getStringWidth(var2 + "...") > var1) {
         var2 = var2.substring(0, var2.length() - 1);
      }

      return var2 + "...";
   }

   public boolean isHovered(float var1, float var2) {
      return HoverUtil.isHovered(var1, var2, this.x, this.y, this.width, this.height);
   }

   public void renderCard(GuiGraphicsExtractor var1, float var2, float var3, CosmeticCategory var4, String var5, float var6) {
      List<CosmeticEntry> var7 = this.renderCard(var4, var5);
      int var8 = Math.max(2, (int)((this.width + 5.0F) / 67.0F));
      float var9 = (this.width - (var8 - 1) * 5.0F) / var8;
      int var10 = (var7.size() + var8 - 1) / var8;
      this.maxScroll = Math.max(0.0F, var10 * 66.0F + Math.max(0, var10 - 1) * 5.0F - this.height);
      this.targetScroll = Math.max(0.0F, Math.min(this.targetScroll, this.maxScroll));
      this.scrollAnimation.update(this.targetScroll);
      this.fadeAnimation.update(1.0F);
      float var11 = this.fadeAnimation.getValue();
      float var12 = this.scrollAnimation.getValue();
      this.slotBounds.clear();
      ScissorStack.push(this.x, this.y - 7.5F, this.width, this.height + 15.0F - 1.0F);
      float var13 = GuiScaleHelper.getScaleRatio();
      var1.enableScissor(
         Math.round(this.x * var13),
         Math.round(this.y * var13 - 7.5F),
         Math.round((this.x + this.width) * var13),
         Math.round((this.y + this.height + 7.5F) * var13)
      );

      for (int var14_2 = 0; var14_2 < var7.size(); var14_2++) {
         int var15 = var14_2 / var8;
         int var16 = var14_2 % var8;
         float var17 = this.x + var16 * (var9 + 5.0F);
         float var18 = this.y + var15 * 71.0F - var12;
         if (!(var18 + 66.0F < this.y) && !(var18 > this.y + this.height)) {
            float var19 = Math.min(var14_2, 5) * 0.035F;
            float var20 = Math.max(0.0F, Math.min(1.0F, (var11 - var19) / (1.0F - var19)));
            this.renderCard(var1, var7.get(var14_2), var17, var18, var9, var2, var3, var6 * var20);
         }
      }

      float var14 = 1.0F - var11;
      if (var14 > 0.01F) {
         RoundedRectShader.drawBlurRectUniformDefault(
            this.x, this.y, this.width, this.height, 4.5F, ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), var6 * var14 * 0.72F)
         );
      }

      var1.disableScissor();
      ScissorStack.pop();
   }

   public void setBounds(float var1, float var2, float var3, float var4) {
      this.x = var1;
      this.y = var2;
      this.width = var3;
      this.height = var4;
   }

   private record CosmeticCardBounds(CosmeticEntry entry, float x, float y, float width, float height, float alpha) {
   }
}
