package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class CosmeticPreviewWidget implements MinecraftAccess {
   private static final int constant = 0;
   private static final String SELECTED_COSMETICS = "ВЫБРАННАЯ КОСМЕТИКА";
   private static final float PANEL_CORNER_RADIUS = 4.0F;
   private static final int FONT_SIZE_SUBHEADER = 12;
   private static final float PREVIEW_HEIGHT_SCALE = 0.46F;
   private float rotationYaw;
   private float height;
   private static final float PADDING_X = 8.0F;
   private static final float BODY_ROTATION_OFFSET = 180.0F;
   private static final float TITLE_OFFSET_Y = 7.0F;
   private final CosmeticPreviewCache cosmeticPreviewCache = new CosmeticPreviewCache();
   private static final float ENTITY_LIFT = 0.04F;
   private float width;
   private static final float HEADER_SEPARATOR_HEIGHT = 0.6F;
   private float lastMouseX;
   private static final String HOLD_LMB_TO_ROTATE = "Зажми ЛКМ для вращения";
   private static final int FONT_SIZE_FOOTER = 13;
   private static final int FONT_SIZE_TITLE = 14;
   private static final float PREVIEW_WIDTH_SCALE = 0.58F;
   private static final float FOOTER_SEPARATOR_HEIGHT = 0.4F;
   private static final float halfTurnRadians = (float) Math.PI;
   private static final float ROTATION_SPEED = 2.2F;
   private static final float PREVIEW_BOTTOM_PADDING = 70.0F;
   private static final float NAME_OFFSET_Y = 29.0F;
   private static final float HEADER_SEPARATOR_Y = 20.0F;
   private static final float PREVIEW_OFFSET_Y = 43.0F;
   private static final float FOOTER_TEXT_OFFSET_Y = 15.0F;
   private static final int PACKED_LIGHT_COORDS = 15728880;
   private boolean rotating;
   private static final float MAX_PREVIEW_SIZE = 64.0F;
   private static final float FOOTER_SEPARATOR_Y = 20.0F;
   private float panelX;
   private float panelY;

   public void close() {
      this.cosmeticPreviewCache.close();
   }

   private void renderEntityPreview(GuiGraphicsExtractor var1, float var2, float var3, float var4, float var5, float var6) {
      if (mc.player != null) {
         EntityRenderState var7 = mc.getEntityRenderDispatcher().extractEntity(mc.player, 1.0F);
         var7.lightCoords = 15728880;
         var7.shadowPieces.clear();
         var7.outlineColor = 0;
         if (var7 instanceof LivingEntityRenderState var8_2) {
            var8_2.bodyRot = 180.0F + this.rotationYaw;
            var8_2.yRot = 0.0F;
            var8_2.xRot = 0.0F;
            var8_2.boundingBoxWidth = var8_2.boundingBoxWidth / var8_2.scale;
            var8_2.boundingBoxHeight = var8_2.boundingBoxHeight / var8_2.scale;
            var8_2.scale = 1.0F;
         }

         float var8 = GuiScaleHelper.getScaleRatio();
         float var9 = Math.min(64.0F, Math.min(var4 * 0.58F, var5 * 0.46F)) * var8;
         CosmeticPipCache.captureSnapshot(var7, var6, 0, this.cosmeticPreviewCache);
         var1.entity(
            var7,
            var9,
            new Vector3f(0.0F, var7.boundingBoxHeight / 2.0F + 0.04F, 0.0F),
            new Quaternionf().rotateZ(halfTurnRadians),
            null,
            Math.round(var2 * var8),
            Math.round(var3 * var8),
            Math.round((var2 + var4) * var8),
            Math.round((var3 + var5) * var8)
         );
      }
   }

   public boolean renderEntityPreview(float var1) {
      if (!this.rotating) {
         return false;
      }

      this.rotationYaw = (this.rotationYaw - (var1 - this.lastMouseX) * 2.2F) % 360.0F;
      if (this.rotationYaw < 0.0F) {
         this.rotationYaw += 360.0F;
      }

      this.lastMouseX = var1;
      return true;
   }

   private static String trimStringToWidth(String var0, float var1) {
      if (FontManager.semiboldFont[14].getStringWidth(var0) <= var1) {
         return var0;
      }

      String var2 = var0;

      while (!var2.isEmpty() && FontManager.semiboldFont[14].getStringWidth(var2 + "...") > var1) {
         var2 = var2.substring(0, var2.length() - 1);
      }

      return var2 + "...";
   }

   private boolean isOverPreview(float var1, float var2) {
      return HoverUtil.isHovered(var1, var2, this.panelX + 8.0F, this.panelY + 43.0F, this.width - 16.0F, this.height - 70.0F);
   }

   public boolean startRotation(float var1, float var2) {
      if (!this.isOverPreview(var1, var2)) {
         return false;
      }

      this.rotating = true;
      this.lastMouseX = var1;
      return true;
   }

   public boolean stopRotation() {
      if (!this.rotating) {
         return false;
      }

      this.rotating = false;
      return true;
   }

   public void setBounds(float var1, float var2, float var3, float var4) {
      this.panelX = var1;
      this.panelY = var2;
      this.width = var3;
      this.height = var4;
   }

   public void renderEntityPreview(GuiGraphicsExtractor var1, float var2, float var3, CosmeticEntry var4, float var5) {
      RoundedRectShader.drawBlurRectUniformDefault(
         this.panelX, this.panelY, this.width, this.height, 4.0F, ColorUtil.applyAlphaFactor(GuiTheme.getPanelBackground(), var5)
      );
      RoundedRectShader.drawGlowRectCorners(this.panelX, this.panelY, this.width, this.height, 4.0F, 0.5F, GuiTheme.getBorder(), var5 * 0.7F);
      RoundedRectShader.drawBlurRectUniformDefault(this.panelX, this.panelY + 20.0F, this.width, 0.6F, ColorUtil.applyAlphaFactor(GuiTheme.getOutline(), var5));
      FontManager.semiboldFont[12]
         .drawComponent(
            var1,
            SELECTED_COSMETICS,
            this.panelX + this.width / 2.0F - FontManager.semiboldFont[12].getStringWidth(SELECTED_COSMETICS) / 2.0F,
            this.panelY + 7.0F,
            ColorUtil.applyAlphaFactor(GuiTheme.getInactiveText(), var5)
         );
      if (var4 != null) {
         float var6 = this.width - 16.0F;
         FontManager.semiboldFont[14]
            .drawComponent(
               var1,
               trimStringToWidth(var4.getName(), var6),
               this.panelX + 8.0F,
               this.panelY + 29.0F,
               ColorUtil.applyAlphaFactor(GuiTheme.getHeaderText(), var5)
            );
         this.renderEntityPreview(var1, this.panelX + 8.0F, this.panelY + 43.0F, var6, this.height - 70.0F, var5);
         RoundedRectShader.drawBlurRectUniformDefault(
            this.panelX, this.panelY + this.height - 20.0F, this.width, 0.4F, ColorUtil.applyAlphaFactor(GuiTheme.getOutline(), var5)
         );
         FontManager.semiboldFont[13]
            .drawComponent(
               var1,
               HOLD_LMB_TO_ROTATE,
               this.panelX + this.width / 2.0F - FontManager.semiboldFont[13].getStringWidth(HOLD_LMB_TO_ROTATE) / 2.0F,
               this.panelY + this.height - 15.0F,
               ColorUtil.applyAlphaFactor(GuiTheme.getInactiveText(), var5)
            );
         CursorManager.requestHorizontalResize(this.isOverPreview(var2, var3) || this.rotating);
      }
   }
}
